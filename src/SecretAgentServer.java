
import java.io.*;
import java.net.*;

public class SecretAgentServer {

    private static final int PORT = 1236;

    public static void main(String[] args) {

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println("Server started on port " + PORT);

            while (true) {

                try (
                    Socket socket = serverSocket.accept();

                    BufferedReader input = new BufferedReader(
                        new InputStreamReader(socket.getInputStream())
                    );

                    PrintWriter output = new PrintWriter(
                        socket.getOutputStream(), true
                    )
                ) {

                    String message = input.readLine();

                    if (message == null) {
                        continue;
                    }

                    if (message.equalsIgnoreCase("shutdown")) {
                        output.println("Server shutting down...");
                        break;
                    }

                    String decryptedMessage = decrypt(message);

                    output.println(decryptedMessage);

                } catch (IOException e) {
                    System.out.println(e.getMessage());
                }
            }

        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    public static String decrypt(String message) {

        StringBuilder decrypted = new StringBuilder();

        for (int i = 0; i < message.length(); i++) {

            char character = message.charAt(i);

            decrypted.append((char) (character + 10));
        }

        return decrypted.toString();
    }
}
