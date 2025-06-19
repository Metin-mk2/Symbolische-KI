package Gameserver;

import Prototyp2.AlphaBeta;
import Prototyp2.AlphaBetaKian;
import Prototyp2.Bitboard;
import org.json.JSONObject;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class JavaServerKian {
    public static void main(String[] args) {
        int port = 5001;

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
                    AlphaBetaKian ai = new AlphaBetaKian(7,blue);
                    Bitboard bitboard = new Bitboard();
                    bitboard.buildBoard(board);
                    try {
                        int[] moveArr = ai.findBestMove(bitboard,time*1_000_000);
                        if (moveArr==null){
                            moveArr[0]=0;
                            moveArr[1]=1;
                            moveArr[2]=1;
                        }
                        String move = bitboard.getZugNotation(false,moveArr[0],moveArr[1]);
                        System.out.println("Board: " + board);
                        System.out.println("Turn: " + turn);
                        System.out.println("MOVE: "+ move);
                        System.out.println("BLAU: "+blue);

                        bitboard.printBoard();
                        // Dummy-Antwort
                        JSONObject response = new JSONObject();
                        response.put("move", move);


                        out.write(response.toString());
                        out.newLine(); // wichtig für Python's readLine()
                        out.flush();
                    } catch (Exception e) {
                        e.printStackTrace();
                        JSONObject errorResponse = new JSONObject();
                        errorResponse.put("error", e.getMessage());
                        out.write(errorResponse.toString());
                        out.newLine();
                        out.flush();
                    }

                }
            }


        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
