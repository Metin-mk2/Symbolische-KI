package GameServer;


import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.Socket;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class GamerServerConnector {
    public static void main(String[] args) {
        String server = "localhost"; // oder localhost
        int port = 5555;

        try (Socket socket = new Socket(server, port);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()))) {

            Gson gson = new Gson();

            // Optional: Lies erste Nachricht vom Server (Spieler-ID oder Initialnachricht)
            String initial = in.readLine();
            System.out.println("Initial message from server: " + initial);

            // Sende erste Nachricht: {"move": "get"}
            Map<String, String> msg = new HashMap<>();
            msg.put("move", "get");

            String json = gson.toJson(msg);

            out.write(json + "\n"); // <-- WICHTIG: Zeilenumbruch!
            out.flush();

            // Lies die Antwort des Servers
            String response = in.readLine();
            System.out.println("Server response: " + response);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
