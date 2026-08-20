package service;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpsExchange;
import model.GameMatch;
import repository.GameRepository;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;

public class ApiServer {

    private final GameRepository repository;

    public ApiServer(GameRepository repository){
        this.repository = repository;
    }

    public void start(int port) throws IOException{
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/games", this::handleGamesEndpoint);

        server.setExecutor(null);
        server.start();
        System.out.println("API REST rodando em http://localhost:" + port + "/games");
    }

    private void handleGamesEndpoint(HttpExchange exchange) throws IOException{

        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "{\"error\": \"Metodo nao permitido\"}");
            return;
        }

        String path = exchange.getRequestURI().getPath();
        String [] segments = path.split("/");

        if (segments.length <= 2 || segments[2].isBlank()){
            handleListAllGanes(exchange);
            return;
        }

        handleGetGameById(exchange, segments[2]);
    }

    private void handleListAllGanes(HttpExchange exchange) throws  IOException{
        StringBuilder json = new StringBuilder("{\n");
        Map<Integer, GameMatch> allGames = repository.findAll();
        int count = 0;

        for (Map.Entry<Integer, GameMatch> entry : allGames.entrySet()){
            json.append(String.format("  \"game_%d\": %s", entry.getKey(), entry.getValue().toString()));
        if(++count < allGames.size()) json.append(";");
        json.append("\n");
        }
        json.append("}");
        sendResponse(exchange, 200, json.toString());
    }
    private void handleGetGameById(HttpExchange exchange, String idParam) throws IOException {
        try {
            int gameId = Integer.parseInt(idParam);

            repository.findById(gameId).ifPresentOrElse(
                    match -> sendSuccess(exchange, String.format("{\n  \"game_%d\": %s\n}", gameId, match)),
                    () -> sendError(exchange, 404, String.format("{\"error\": " +
                            "\"Partida com ID %d nao encontrada\"}", gameId))
            );

        } catch (NumberFormatException e) {
            sendResponse(exchange, 400, "{\"error\": \"ID invalido. Informe um numero inteiro.\"}");
        }
    }

    private void sendSuccess(HttpExchange exchange, String json) {
        try {
            sendResponse(exchange, 200, json);
        } catch (IOException e) {
            System.err.println("Erro ao enviar resposta: " + e.getMessage());
        }
    }

    private void sendError(HttpExchange exchange, int status, String json) {
        try {
            sendResponse(exchange, status, json);
        } catch (IOException e) {
            System.err.println("Erro ao enviar resposta de erro: " + e.getMessage());
        }
    }

    private void sendResponse(HttpExchange exchange, int statusCode, String responseText) throws IOException {
        byte[] bytes = responseText.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
