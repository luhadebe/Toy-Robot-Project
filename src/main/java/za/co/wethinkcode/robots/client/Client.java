package za.co.wethinkcode.robots.client;
import java.net.*;
import java.io.*;


public class Client {
    /** The Client class is responsible for establishing a connection to a server, sending a message
     * (in the form of a JSON string), and receiving a response from the server. It uses standard socket
     * communication to interact with the server running on localhost at port 5020.
     */

    public static void sendMessageToServer(String jsonString) {
        /**
         * Sends a JSON string message to a server and prints the server's response to the console.
         * The method connects to the server on "localhost" at port "5020", sends the provided
         * JSON string, and waits for the server to respond. Once a response is received, it is printed to
         * the console. This is typically used to facilitate communication between a client application and a
         * server application, where the server processes the request and returns a result.
         *
         * @param jsonString the JSON string to be sent to the server.
         */

        try (
                Socket socket = new Socket("localhost", 5020);
                PrintStream out = new PrintStream(socket.getOutputStream()); // Sets a stream to send data to the server
                BufferedReader in = new BufferedReader(new InputStreamReader( // Sets up a stream to read data from the server
                        socket.getInputStream()));
        )
        {
            out.println(jsonString); // Communication with the server. (sends hello server to the server.)
            out.flush(); // Forces any buffered output to be sent immediately
            String response = in.readLine();
            System.out.println("Response: " + response);

        } catch (IOException e) {
            e.printStackTrace();

        }
    }
}

