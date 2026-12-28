# External Software and Licenses

The versions are from `pom.xml` and the packaged v0.2.0 application, which contains 62 libraries. The licenses of the Java libraries are the ones written in their Maven files, checked on 28 December 2026.

## Main libraries in the application

| Software | Version | Use | License |
|---|---|---|---|
| Spring Boot | 3.3.13 | Application framework | Apache License 2.0 |
| Spring Framework | 6.1.21 | Web, transactions, dependency injection | Apache License 2.0 |
| Spring Data JPA | 3.3.13 | Database access | Apache License 2.0 |
| Hibernate ORM | 6.5.3 | Database mapping | LGPL 2.1 or later |
| Hibernate Validator | 8.0.2 | Input checks | Apache License 2.0 |
| Apache Tomcat (embedded) | 10.1.42 | Web server | Apache License 2.0 |
| Jackson | 2.17.3 | JSON | Apache License 2.0 |
| HikariCP | 5.1.0 | Database connections | Apache License 2.0 |
| PostgreSQL JDBC driver | 42.7.7 | Database driver | BSD 2-Clause |
| Logback | 1.5.18 | Logs | EPL 1.0 or LGPL |
| SLF4J | 2.0.17 | Logs | MIT |

The other packaged libraries come with these. They have Apache, MIT, BSD, EPL or EDL licenses. Two of them, the Jakarta annotation and transaction APIs, have the EPL 2.0 or the GPL 2 with the Classpath Exception.

## Only for build and tests

| Software | Version | Use | License |
|---|---|---|---|
| JUnit 5 | 5.10.5 | Tests | EPL 2.0 |
| AssertJ | 3.25.3 | Test checks | Apache License 2.0 |
| H2 | 2.2.224 | Test database | MPL 2.0 or EPL 1.0 |
| GraalJS | 24.1.2 | Runs the dashboard script in tests | UPL 1.0 and MIT |
| JaCoCo | 0.8.12 | Line coverage | EPL 2.0 |

## Container images

| Image | Use |
|---|---|
| `maven:3.9-eclipse-temurin-21` | Builds the application |
| `eclipse-temurin:21-jre-alpine` | Runs the application |
| `postgres:16-alpine` | Database, PostgreSQL License |

The images contain more software with its own licenses. We did not list it here.

## External services

The program does not call any external service when it runs. GitHub is used for the repository, the board and CI. The repository has no license file, so no permission to reuse our own code is given.
