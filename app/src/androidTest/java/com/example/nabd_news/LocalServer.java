package com.example.nabd_news;

import java.io.BufferedReader;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/** A tiny HTTP server on the device, standing in for the news API and the news sites. */
class LocalServer implements Closeable {

    private static class Answer {
        final int code;
        final String type;
        final byte[] body;

        Answer(int code, String type, byte[] body) {
            this.code = code;
            this.type = type;
            this.body = body;
        }
    }

    private final ServerSocket socket;
    private final Map<String, Answer> answers = new ConcurrentHashMap<>();
    final List<String> requested = new CopyOnWriteArrayList<>();
    /** Body of the last request to each path. */
    final Map<String, String> bodies = new ConcurrentHashMap<>();

    LocalServer() throws IOException {
        socket = new ServerSocket(0, 50, InetAddress.getByName("127.0.0.1"));
        Thread thread = new Thread(this::serve, "LocalServer");
        thread.setDaemon(true);
        thread.start();
    }

    String url(String path) {
        return "http://127.0.0.1:" + socket.getLocalPort() + path;
    }

    /** @param path with its query to answer that one only, or without to answer all the others */
    void on(String path, int code, String type, byte[] body) {
        answers.put(path, new Answer(code, type, body));
    }

    void on(String path, int code, String type, String body) {
        on(path, code, type, body.getBytes(StandardCharsets.UTF_8));
    }

    private void serve() {
        while (!socket.isClosed()) {
            try (Socket client = socket.accept()) {
                BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
                String first = in.readLine();
                if (first == null) continue;
                int length = 0;
                for (String line; (line = in.readLine()) != null && !line.isEmpty(); ) {
                    if (line.toLowerCase().startsWith("content-length:")) {
                        length = Integer.parseInt(line.substring(15).trim());
                    }
                }
                char[] body = new char[length];
                for (int read = 0, n; read < length && (n = in.read(body, read, length - read)) != -1; ) read += n;
                String target = first.split(" ")[1];
                String path = target.split("\\?")[0];
                bodies.put(path, new String(body));
                Answer answer = answers.get(target);
                if (answer == null) answer = answers.get(path);
                if (answer == null) answer = new Answer(404, "text/html", new byte[0]);
                OutputStream out = client.getOutputStream();
                out.write(("HTTP/1.1 " + answer.code + " Test\r\nContent-Type: " + answer.type
                        + "\r\nContent-Length: " + answer.body.length
                        + "\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.UTF_8));
                out.write(answer.body);
                out.flush();
                requested.add(path);
            } catch (IOException e) {
                // client gone, or server closed: the loop condition decides
            }
        }
    }

    @Override
    public void close() throws IOException {
        socket.close();
    }
}
