package ua.edu.nuos.paral_lab5.client;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import ua.edu.nuos.paral_lab5.shared.Request;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class Client implements AutoCloseable {
    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;
    private final Gson gson = new Gson();

    public Client(String host, int port) throws IOException {
        socket = new Socket(host, port);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true);
    }

    public JsonObject sendRequest(Request operation, JsonObject params) throws IOException {
        JsonObject request = new JsonObject();
        request.addProperty("operation", operation.name());
        request.add("params", params);
        return sendRequest(request);
    }

    private JsonObject sendRequest(JsonObject request) throws IOException {
        out.println(gson.toJson(request));
        String response = in.readLine();
        if (response == null) {
            throw new IOException("Сервер закрив з'єднання");
        }
        JsonObject res = gson.fromJson(response, JsonObject.class);
        if (!res.get("success").getAsBoolean()) {
            throw new IOException("Помилка: " + res.get("message").getAsString());
        }
        return res;
    }

    @Override
    public void close() throws IOException {
        socket.close();
    }
}
