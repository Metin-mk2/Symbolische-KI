package Gameserver;

import Prototyp2.AlphaBeta;
import Prototyp2.Bitboard;
import org.json.JSONObject;
import java.util.Scanner;

public class AIClient {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        while (scanner.hasNextLine()) {
            try {
                String input = scanner.nextLine();
                JSONObject json = new JSONObject(input);

                String boardStr = json.getString("board");
                int time = json.getInt("time");
                int player = json.getInt("player");
                boolean isBlue = (player == 1);

                Bitboard board = new Bitboard();
                board.buildBoard(boardStr);

                AlphaBeta ab = new AlphaBeta(4, isBlue);
                long remainingNs = (long) time * 1_000_000;
                int[] bestMove = ab.findBestMove(board, remainingNs);

                String moveStr = board.getZugNotation(false,bestMove[0],bestMove[1]);
                System.out.println(moveStr);
                System.out.flush();

            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("A1-A1-1"); // Fallback-Zug
                System.out.flush();
            }
        }
    }


}