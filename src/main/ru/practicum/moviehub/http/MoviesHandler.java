package ru.practicum.moviehub.http;

import com.google.gson.Gson;
import ru.practicum.moviehub.api.ErrorResponse;
import ru.practicum.moviehub.model.Movie;
import ru.practicum.moviehub.store.MoviesStore;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.util.List;

public class MoviesHandler extends BaseHttpHandler {
    private final MoviesStore store;
    private final Gson gson = new Gson();

    public MoviesHandler(MoviesStore store) {
        this.store = store;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();

        switch (method) {
            case "GET":
                List<Movie> movies = store.getAll();
                sendJson(ex, 200, gson.toJson(movies));
                break;
            default:
                ErrorResponse error = new ErrorResponse("Method not allowed", 405);
                sendJson(ex, 405, gson.toJson(error));
        }
    }
}
