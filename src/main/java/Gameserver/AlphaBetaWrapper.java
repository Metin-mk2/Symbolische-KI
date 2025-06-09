package Gameserver;

import Prototyp2.AlphaBeta;
import Prototyp2.Bitboard;

import java.util.Scanner;

public class AlphaBetaWrapper {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String boardString = scanner.nextLine();  // oder args[0] wenn per Argument
        String turnColor = scanner.nextLine();    // "r" oder "b"
        long remainingTime = Long.parseLong(scanner.nextLine());

        boolean blau = turnColor.equals("b");
        Bitboard board = new Bitboard();
        board.buildBoard(boardString);
        AlphaBeta ai = new AlphaBeta(4, blau);

        int[] move = ai.findBestMove(board, remainingTime);
        String result = board.getZugNotation(false,move[0],move[1]); //  "E7-F7-1"
        System.out.println(result);
    }
}