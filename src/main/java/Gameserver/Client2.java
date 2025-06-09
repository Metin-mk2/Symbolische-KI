package Gameserver;

import Prototyp2.Bitboard;
import org.json.JSONObject;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class Client2 {
    private static final String HOST = "127.0.0.1";
    private static final int PORT = 5555;

    public static void main(String[] args) {
        try (
                Socket socket = new Socket(HOST, PORT);
                BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                PrintWriter writer  = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
        ) {
            System.out.println("Verbunden mit Server");

            // 1) Spieler-ID abholen
            String idLine = reader.readLine();
            int playerId = Integer.parseInt(idLine.trim());
            System.out.println("You are player " + playerId);

            // 2) Bitboard initialisieren (deine eigene Klasse)
            Bitboard board = new Bitboard();
            board.initPieceBitboards();

            // 3) Game‑Loop
            while (true) {
                // a) Server nach aktuellem Gamestate fragen
                writer.println("\"get\"");  // send JSON‑String‑Literal "get"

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
                String turn  = game.getString("turn"); // "r" oder "b"

                // d) Optional: Board‑String anzeigen
                System.out.println("Board: " + game.getString("board"));
                System.out.println("Turn: " + turn + ", bothConnected: " + both);

                // e) Wenn Spiel vorbei → Schleife beenden
                if (end) {
                    System.out.println("Game ended");
                    break;
                }

                // f) Wenn beide verbunden sind und es mein Zug ist
                if (both && ((playerId == 0 && "r".equals(turn)) || (playerId == 1 && "b".equals(turn)))) {
                    // hier Bitboard updaten (wenn nötig)
                    board.printBoard();
                    // Zug berechnen
                    int[] move = board.selectMove(playerId == 0, board.getAllMoves(playerId == 0));
                    String moveString = board.getZugNotation(playerId == 0, move[0], move[1]);
                    System.out.println("Sending move: " + moveString);

                    // g) Zug als JSON‑String‑Literal senden
                    String quoted = JSONObject.quote(moveString);
                    writer.println(quoted);
                }

                // h) Kurze Pause, um nicht in tight‑loop zu enden
                Thread.sleep(200);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println("Client beendet");
    }
}
