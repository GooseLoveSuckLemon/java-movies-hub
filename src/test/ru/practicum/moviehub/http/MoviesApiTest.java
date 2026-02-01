package ru.practicum.moviehub.http;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import ru.practicum.moviehub.store.MoviesStore;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;


import static org.junit.jupiter.api.Assertions.assertEquals;

public class MoviesApiTest {

    private static final int SERVER_PORT = 8080;
    private static final String BASE = "http://localhost:" + SERVER_PORT;
    private static MoviesServer server;
    private static HttpClient client;

    @BeforeAll
    static void beforeAll() throws Exception {
        MoviesStore store = new MoviesStore();
        server = new MoviesServer(store, SERVER_PORT);
        server.start();

        client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    @AfterAll
    static void afterAll() {
        if (server != null) {
            server.stop();
        }
    }

    @Test
    void getMovies_whenEmpty_returnsEmptyArray() throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/movies"))
                .GET()
                .build();

        HttpResponse<String> resp = client.send(
                req,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
        );

        assertEquals(200, resp.statusCode());
        assertEquals("application/json; charset=UTF-8",
                resp.headers().firstValue("Content-Type").orElse(""));
        assertEquals("[]", resp.body());
    }

    private static void waitForServerReady() throws Exception {
        HttpClient tempClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

        while (true) {
            try {
                HttpResponse<?> response = tempClient.send(
                        HttpRequest.newBuilder()
                                .uri(URI.create(BASE + "/movies"))
                                .GET()
                                .build(),
                        HttpResponse.BodyHandlers.discarding()
                );
                if (response.statusCode() == 200) {
                    return;
                }
            } catch (IOException | InterruptedException ignored) {
            }
            Thread.sleep(100);
        }
    }
}
