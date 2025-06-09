package Gameserver;


import Prototyp2.Bitboard;
import org.json.JSONObject;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class GameClient {
    private static final String HOST = "127.0.0.1";
    private static final int PORT = 5555;

    public static void main(String[] args) {
        new GameClient().run();
        new GameClient().run();
    }

    private void run() {
        try (
                Socket socket = new Socket(HOST, PORT);
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8)
                );
                PrintWriter writer = new PrintWriter(
                        new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8),
                        true
                );
                Scanner console = new Scanner(System.in, "UTF-8");
        ) {
            System.out.println("iuhapusfib");
            // 1) Spieler-ID abholen
            String idLine = reader.readLine();
            int playerId = Integer.parseInt(idLine.trim());
            System.out.println("You are player " + playerId);

            // 2) Bitboard initialisieren (deine Spiellogik)
            Bitboard board = new Bitboard();
            board.initPieceBitboards();

            // 3) Game‑Loop
            boolean running = true;
            while (running) {
                // a) Server nach aktuellem State fragen
                writer.println("\"get\"");

                // b) Antwort empfangen (eine Zeile JSON)
                String resp = reader.readLine();
                if (resp == null) {
                    System.out.println("Server closed connection");
                    break;
                }

                // c) JSON parsen
                JSONObject game = new JSONObject(resp);
                boolean both = game.getBoolean("bothConnected");
                boolean end  = game.getBoolean("end");
                String turn  = game.getString("turn");  // "r" oder "b"
                String boardStr = game.getString("board");
                long timeLeft = game.getLong("time");

                // d) Status ausgeben
                System.out.println("Board: " + boardStr);
                System.out.println("Turn: " + turn + " | Time left: " + timeLeft + "ms | bothConnected: " + both);

                // e) Spielende?
                if (end) {
                    System.out.println("Game ended");
                    break;
                }

                // f) Nur eingreifen, wenn beide verbunden sind und
                //    es gerade dein Zug ist (r für Player0, b für Player1)
                boolean myTurn = (playerId == 0 && "r".equals(turn)) ||
                        (playerId == 1 && "b".equals(turn));
                if (both && myTurn) {
                    // Optional: Board in deiner Bitboard‑Struktur aktualisieren
                    // board.loadFromFen(boardStr);
                    board.printBoard();

                    // ### Variante A: User‑Eingabe ###
                    System.out.print("Gib deinen Zug an (z.B. A7-A6-1): ");
                    String userMove = console.nextLine().trim();

                    // ### Variante B: AI‑Move ###
                    // int[] move = board.selectMove(playerId == 0, board.getAllMoves(playerId == 0));
                    // String aiMove = board.getZugNotation(playerId == 0, move[0], move[1]);

                    // hier kannst du userMove oder aiMove verwenden:
                    String moveToSend = userMove;
                    System.out.println("Sending move: " + moveToSend);

                    // g) Als JSON‑String‑Literal senden
                    String quoted = JSONObject.quote(moveToSend);
                    writer.println(quoted);
                }

                // h) Kurz schlafen, um nicht zu schnell zu poll’en
                try { Thread.sleep(100); } catch (InterruptedException ignored) {}
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println("Client beendet");
    }
}
