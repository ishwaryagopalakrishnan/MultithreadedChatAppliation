import java.io.*;
import java.net.*;

public class ChatClient {

    private static final String SERVER_ADDRESS = "localhost";
    private static final int PORT = 1234;

    public static void main(String[] args) {

        try (
            Socket socket = new Socket(SERVER_ADDRESS, PORT);
            BufferedReader input = new BufferedReader(new InputStreamReader(System.in));
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {

            // Thread to read messages from server
            new Thread(() -> {
                String msg;
                try {
                    while ((msg = in.readLine()) != null) {
                        System.out.println(msg);
                    }
                } catch (IOException e) {
                    System.out.println("⚠ Disconnected from server.");
                }
            }).start();

            // Send messages to server
            String userInput;
            while ((userInput = input.readLine()) != null) {
                out.println(userInput);

                if (userInput.equalsIgnoreCase("/exit")) break;
            }

        } catch (IOException e) {
            System.out.println("❌ Unable to connect to server.");
        }
    }
}
