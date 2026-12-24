import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Measures NFR-02 and NFR-01 of the SRS on a running application with an empty database.
 *
 * <p>Usage: java tools/LoadCheck.java [base URL] [stored tickets] [seconds]
 * The defaults are http://localhost:8080, 10000 and 300. Only use a test database, it creates many tickets.
 */
public class LoadCheck {

    private static final int USERS = 20;
    private static final Duration PAUSE = Duration.ofSeconds(1);
    private static final Pattern ID = Pattern.compile("\"id\":(\\d+)");
    private static final Pattern VERSION = Pattern.compile("\"version\":(\\d+)");
    private static final String[] PRIORITIES = {"LOW", "MEDIUM", "HIGH", "CRITICAL"};

    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private static String baseUrl;

    private record Sample(String kind, double millis, boolean failed) {
    }

    private record Answer(int status, String body, double millis) {
    }

    public static void main(String[] args) throws Exception {
        baseUrl = args.length > 0 ? args[0] : "http://localhost:8080";
        int stored = args.length > 1 ? Integer.parseInt(args[1]) : 10_000;
        int seconds = args.length > 2 ? Integer.parseInt(args[2]) : 300;

        if (!send("GET", "/api/tickets", null).body().equals("[]")) {
            throw new IllegalStateException("The database is not empty. Use a new test database.");
        }
        List<Long> ids = createStoredTickets(stored);
        System.out.println("Stored tickets: " + ids.size() + ", started " + Instant.now());

        List<Sample> dashboard = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            Answer answer = send("GET", "/api/dashboard/summary", null);
            dashboard.add(new Sample("dashboard", answer.millis(), answer.status() != 200));
        }
        report("NFR-02 dashboard", dashboard);

        Instant end = Instant.now().plusSeconds(seconds);
        List<Sample> daily = new ArrayList<>();
        for (List<Sample> samples : inParallel(user -> workUntil(end, ids))) {
            daily.addAll(samples);
        }
        report("NFR-01 all requests", daily);
        report("NFR-01 create", daily.stream().filter(sample -> sample.kind().equals("create")).toList());
        report("NFR-01 read one", daily.stream().filter(sample -> sample.kind().equals("read")).toList());
    }

    /** One user creates a ticket and reads a random stored ticket in turn, with a pause after each request. */
    private static List<Sample> workUntil(Instant end, List<Long> ids) throws Exception {
        List<Sample> samples = new ArrayList<>();
        // The users do not start in the same millisecond.
        Thread.sleep(ThreadLocalRandom.current().nextLong(PAUSE.toMillis()));
        for (boolean create = true; Instant.now().isBefore(end); create = !create) {
            if (create) {
                Answer answer = createTicket("Load test ticket");
                samples.add(new Sample("create", answer.millis(), answer.status() != 201));
            } else {
                long id = ids.get(ThreadLocalRandom.current().nextInt(ids.size()));
                Answer answer = send("GET", "/api/tickets/" + id, null);
                samples.add(new Sample("read", answer.millis(), answer.status() != 200));
            }
            Thread.sleep(PAUSE);
        }
        return samples;
    }

    /** Of every 10 tickets 1 is new, 2 are assigned, 3 are in progress, 1 is on hold and 3 are resolved. */
    private static List<Long> createStoredTickets(int count) throws Exception {
        List<Long> ids = new ArrayList<>();
        for (List<Long> part : inParallel(user -> {
            List<Long> created = new ArrayList<>();
            for (int i = user; i < count; i += USERS) {
                created.add(createStoredTicket(i / USERS + user));
            }
            return created;
        })) {
            ids.addAll(part);
        }
        return ids;
    }

    private static long createStoredTicket(int number) throws Exception {
        Answer created = createTicket("Stored ticket " + number);
        long id = number(ID, created.body());
        int kind = number % 10;
        if (kind == 0) {
            return id;
        }
        String technician = "tech-" + number % 7;
        String priority = PRIORITIES[number % 4];
        long version = number(VERSION, created.body());
        version = change(id, "classify", "{\"category\":\"HARDWARE\",\"priority\":\"" + priority
                + "\",\"version\":" + version + "}");
        version = change(id, "assign", "{\"technicianId\":\"" + technician + "\",\"version\":" + version + "}");
        if (kind > 2) {
            version = change(id, "start", "{\"version\":" + version + "}");
        }
        if (kind == 6) {
            change(id, "hold", "{\"version\":" + version + ",\"reason\":\"Waiting for parts\"}");
        } else if (kind > 6) {
            change(id, "resolve", "{\"version\":" + version + ",\"resolutionNote\":\"Repaired and tested\"}");
        }
        return id;
    }

    private static Answer createTicket(String title) throws Exception {
        return send("POST", "/api/tickets",
                "{\"title\":\"" + title + "\",\"description\":\"Synthetic data\",\"requesterId\":\"staff-1\"}");
    }

    private static long change(long id, String action, String body) throws Exception {
        Answer answer = send("PATCH", "/api/tickets/" + id + "/" + action, body);
        if (answer.status() != 200) {
            throw new IllegalStateException(action + " returned " + answer.status() + ": " + answer.body());
        }
        return number(VERSION, answer.body());
    }

    private static Answer send(String method, String path, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .header("X-User-Id", "boss")
                .header("X-User-Role", "SUPERVISOR")
                .method(method, body == null
                        ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body))
                .build();
        long start = System.nanoTime();
        int status;
        String text;
        try {
            HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            status = response.statusCode();
            text = response.body();
        } catch (java.io.IOException ex) {
            // A lost connection or a timeout counts as a failed request.
            status = 0;
            text = ex.toString();
        }
        return new Answer(status, text, (System.nanoTime() - start) / 1_000_000.0);
    }

    private static long number(Pattern pattern, String json) {
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) {
            throw new IllegalStateException("Unexpected answer: " + json);
        }
        return Long.parseLong(matcher.group(1));
    }

    private interface UserTask<T> {
        T run(int user) throws Exception;
    }

    private static <T> List<T> inParallel(UserTask<T> task) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(USERS);
        try {
            List<Callable<T>> tasks = new ArrayList<>();
            for (int i = 0; i < USERS; i++) {
                int user = i;
                tasks.add(() -> task.run(user));
            }
            List<T> results = new ArrayList<>();
            for (Future<T> future : executor.invokeAll(tasks)) {
                results.add(future.get());
            }
            return results;
        } finally {
            executor.shutdownNow();
        }
    }

    private static void report(String name, List<Sample> samples) {
        List<Double> times = new ArrayList<>(samples.stream().map(Sample::millis).toList());
        Collections.sort(times);
        long failed = samples.stream().filter(Sample::failed).count();
        // Nearest rank: 95% of the requests finished in this time or less.
        System.out.printf(Locale.ROOT, "%s: %d requests, %d failed, median %.1f ms, 95%% %.1f ms, slowest %.1f ms%n",
                name, times.size(), failed, rank(times, 0.5), rank(times, 0.95), times.get(times.size() - 1));
    }

    private static double rank(List<Double> sorted, double share) {
        return sorted.get((int) Math.ceil(share * sorted.size()) - 1);
    }
}
