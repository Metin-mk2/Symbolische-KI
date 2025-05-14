package Prototyp2;

import java.util.List;

public class AlphaBeta {
    private final int maxDepth;
    private final boolean rootColor;
    private long nodesEvaluated;

    long counter =0;
    public AlphaBeta(int maxDepth, boolean blau) {
        this.maxDepth = maxDepth;
        this.rootColor = blau;
        this.nodesEvaluated = 0;
    }


    public int[] findBestMove(Bitboard board) {
        nodesEvaluated = 0;
        int[] bestMove = {};
        int bestValue = Integer.MIN_VALUE;
        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;
        int[] moves = board.getAllMoves2(rootColor);
        for (int i=0; i<moves.length; i++) {
            if (moves[i]==-1)continue;
            Bitboard child = board.deepCopy();
            int[] move = child.getMove(rootColor,moves,i);
            child.makeMove2(move);
            int value = alphabeta(child, maxDepth - 1, alpha, beta, false);
            if (value > bestValue) {
                bestValue = value;
                bestMove = move;
            }
            alpha = Math.max(alpha, bestValue);
        }
        System.out.println("Nodes evaluated: " + nodesEvaluated);
        return bestMove;
    }


    private int alphabeta(Bitboard board, int depth, int alpha, int beta, boolean blau) {
        nodesEvaluated++;
        if (depth == 0 || board.gameOver) {
            return board.evaluateBoard(rootColor);
        }

        boolean currentColor = blau ? rootColor : !rootColor;
        int[] moves = board.getAllMoves2(currentColor);
        if (blau) {
            int maxEval = Integer.MIN_VALUE;
            for (int i = 0; i < moves.length; i++) {
                if (moves[i] == -1) continue;
                Bitboard child = board.deepCopy();
                int[] move = child.getMove(currentColor, moves, i);
                child.makeMove2(move); // ← WICHTIG: Zug ausführen
                int eval = alphabeta(child, depth - 1, alpha, beta, false);
                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);
                if (beta <= alpha) break;
            }
            return maxEval;
        } else {
            int minEval = Integer.MAX_VALUE;
            for (int i = 0; i < moves.length; i++) {
                if (moves[i] == -1) continue;
                Bitboard child = board.deepCopy();
                int[] move = child.getMove(currentColor, moves, i);
                child.makeMove2(move); // ← WICHTIG: Zug ausführen
                int eval = alphabeta(child, depth - 1, alpha, beta, true);
                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);
                if (beta <= alpha) break;
            }
            return minEval;
        }
    }


    public void printNodesPerDepth(Bitboard board) {
        System.out.println("Depth\tNodes");
        for (int depth = 1; depth <= maxDepth; depth++) {
            AlphaBeta ab = new AlphaBeta(depth, rootColor);
            ab.findBestMove(board);
            System.out.println(depth + "\t" + ab.getNodesEvaluated());
        }
    }


    public long perft(Bitboard board, int depth, boolean color) {
        // Wenn Spiel vorbei ist, behandeln wir das als Blatt – keine weiteren Züge,
        // aber zählen diese Position einmal
        if (board.gameOver) {
            return 1;
        }
        // Und natürlich, wenn wir die Tiefe erreicht haben, ebenfalls Blatt
        if (depth == 0) {
            return 1;
        }

        long nodes = 0;
        int[] moves = board.getAllMoves2(color);
        for (int i = 0; i < moves.length; i++) {
            if (moves[i] == -1) continue;
            Bitboard child = board.deepCopy();
            int[] move = child.getMove(color, moves, i);
            child.makeMove2(move);
            nodes += perft(child, depth - 1, !color);
        }
        return nodes;
    }


    public void runPerft(Bitboard board, int maxDepth, boolean color) {
        System.out.println("Depth\tNodes");
        for (int depth = 1; depth <= maxDepth; depth++) {
            long nodes = perft(board, depth, color);
            System.out.println(depth + "\t" + nodes);
        }
    }


    public long getNodesEvaluated() {
        return nodesEvaluated;
    }

}
