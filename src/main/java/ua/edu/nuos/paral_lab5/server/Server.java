package ua.edu.nuos.paral_lab5.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {
    static void main(String[] args) {
        System.out.println("Запуск сервера...");
        new Server().run();
    }

    private void run() {
        System.out.println("Сервер запущено");
        ExecutorService service = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
        try (ServerSocket serverSocket = new ServerSocket(8080)) {
            while (!serverSocket.isClosed()) {
                Socket socket = serverSocket.accept();
                service.execute(new ServerThread(socket));
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            service.shutdown();
        }
    }
}