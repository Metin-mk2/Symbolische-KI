package Gameserver;
import java.io.*;
import java.net.*;

import Prototyp2.AlphaBetaOld;
import Prototyp2.Bitboard;
import org.json.JSONObject;

public class JavaServerOld {
    public static void main(String[] args) {
        int port = 5002;

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server läuft auf Port " + port);

            while (true) {
                try (Socket clientSocket = serverSocket.accept();
                     BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                     BufferedWriter out = new BufferedWriter(new OutputStreamWriter(clientSocket.getOutputStream()))) {

                    System.out.println("Client verbunden: " + clientSocket.getInetAddress());

                    String line = in.readLine(); // JSON erwartet in einer Zeile
                    JSONObject received = new JSONObject(line);
                    System.out.println("Empfangen: " + received.toString());

                    // Beispiel: Zugriff auf das Board
                    String board = received.optString("board");
                    String turn = received.optString("turn");
                    //boolean bothConnected = received.optBoolean("bothConnected");
                    long time = received.optLong("time");

                    boolean blue = turn.equals("b");
                    AlphaBetaOld ai = new AlphaBetaOld(8,blue);
                    Bitboard bitboard = new Bitboard();
                    bitboard.buildBoard(board);
                    int[] moveArr = ai.findBestMove(bitboard,time*1_000_000);
                    String move = bitboard.getZugNotation(false,moveArr[0],moveArr[1]);
                    System.out.println("Board: " + board);
                    System.out.println("Turn: " + turn);
                    System.out.println("MOVE: "+ move);
                    System.out.println("BLAU: "+blue);

                    // Dummy-Antwort
                    JSONObject response = new JSONObject();
                    response.put("move", move);


                    out.write(response.toString());
                    out.newLine(); // wichtig für Python's readLine()
                    out.flush();
                }
            }


        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
