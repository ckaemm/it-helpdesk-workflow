package com.uni.helpdesk.controller;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.graalvm.polyglot.Context;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.core.io.ClassPathResource;

/**
 * Runs the script of the dashboard page and controls the order of the answers (REQ-07, DEF-008).
 */
class DashboardPageScriptTest {

    private Context page;

    @BeforeEach
    void openPageAndClickRefresh() throws IOException {
        page = Context.newBuilder("js").option("engine.WarnInterpreterOnly", "false").build();
        page.eval("js", read("fake-page.js"));
        String html = read("static/index.html");
        String script = html.substring(html.indexOf("<script>") + "<script>".length(), html.indexOf("</script>"));
        page.eval("js", script);
        page.eval("js", "clickRefresh()");
        assertThat(page.eval("js", "requests.length").asInt()).isEqualTo(2);
    }

    @AfterEach
    void closePage() {
        page.close();
    }

    @Test
    @DisplayName("A late answer of an older request does not replace the newer numbers")
    void ignoresLateAnswerOfOlderRequest() {
        page.eval("js", "answer(1, 2)");
        assertThat(shownNewTickets()).isEqualTo(2);

        page.eval("js", "answer(0, 0)");

        assertThat(shownNewTickets()).isEqualTo(2);
        assertThat(isHidden("message")).isTrue();
    }

    @Test
    @DisplayName("A late failure of an older request does not hide the dashboard")
    void ignoresLateFailureOfOlderRequest() {
        page.eval("js", "answer(1, 2)");

        page.eval("js", "fail(0)");

        assertThat(isHidden("content")).isFalse();
        assertThat(isHidden("message")).isTrue();
    }

    @Test
    @DisplayName("A failure of the newest request is shown")
    void showsFailureOfNewestRequest() {
        page.eval("js", "answer(0, 2)");

        page.eval("js", "fail(1)");

        assertThat(isHidden("content")).isTrue();
        assertThat(isHidden("message")).isFalse();
    }

    @ParameterizedTest
    @CsvSource({"'2026-12-21T11:00:00Z', '21 Dec 2026, 14:00'", ", No"})
    @DisplayName("The list shows when a ticket was escalated")
    void showsTheEscalationTime(String escalatedAt, String shown) {
        String time = escalatedAt == null ? "null" : "'" + escalatedAt + "'";

        page.eval("js", "answer(1, 1, [{id: 1, title: 'Projector', priority: 'CRITICAL', status: 'ASSIGNED', "
                + "slaState: 'BREACHED', escalatedAt: " + time + "}])");

        assertThat(page.eval("js", "lastUrgentCell()").asString()).isEqualTo(shown);
    }

    private int shownNewTickets() {
        return page.eval("js", "shownNewTickets()").asInt();
    }

    private boolean isHidden(String id) {
        return page.eval("js", "elements." + id + ".hidden").asBoolean();
    }

    private static String read(String path) throws IOException {
        return new ClassPathResource(path).getContentAsString(StandardCharsets.UTF_8);
    }
}
