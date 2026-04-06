import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class ChatServer {

    private static final int PORT = 1234;
    private static ConcurrentHashMap<String, ClientHandler> clients = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        System.out.println("🚀 Chat Server Started...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            while (true) {
                Socket socket = serverSocket.accept();
                new Thread(new ClientHandler(socket)).start();
            }

        } catch (IOException e) {
            System.out.println("❌ Server error: " + e.getMessage());
        }
    }

    static class ClientHandler implements Runnable {
        private Socket socket;
        private BufferedReader in;
        private PrintWriter out;
        private String username;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                out.println("Enter your username:");
                username = in.readLine();

                if (username == null || username.trim().isEmpty() || clients.containsKey(username)) {
                    out.println("❌ Invalid or duplicate username!");
                    socket.close();
                    return;
                }

                clients.put(username, this);
                broadcast("🔔 " + username + " joined the chat.");

                String message;
                while ((message = in.readLine()) != null) {

                    if (message.equalsIgnoreCase("/exit")) break;

                    if (message.equalsIgnoreCase("/list")) {
                        out.println("👥 Online Users: " + clients.keySet());
                        continue;
                    }

                    // Private message
                    if (message.startsWith("@")) {
                        String[] parts = message.split(" ", 2);
                        String targetUser = parts[0].substring(1);

                        if (clients.containsKey(targetUser)) {
                            clients.get(targetUser).out.println("📩 (Private) " + username + ": " + parts[1]);
                        } else {
                            out.println("❌ User not found!");
                        }
                    } else {
                        broadcast("[" + username + "]: " + message);
                    }
                }

            } catch (IOException e) {
                System.out.println("⚠ Connection error: " + e.getMessage());
            } finally {
                try {
                    clients.remove(username);
                    broadcast("❌ " + username + " left the chat.");
                    socket.close();
                } catch (IOException ignored) {}
            }
        }

        private void broadcast(String msg) {
            for (ClientHandler client : clients.values()) {
                client.out.println(msg);
            }
        }
    }
}
