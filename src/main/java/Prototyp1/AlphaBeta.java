package Prototyp1;

import java.util.List;

public class AlphaBeta {
    private final int maxDepth;
    private final boolean rootColor;
    private long nodesEvaluated;

    public AlphaBeta(int maxDepth, boolean blau) {
        this.maxDepth = maxDepth;
        this.rootColor = blau;
        this.nodesEvaluated = 0;
    }

    /**
     * Findet den besten Zug mittels Minimax mit Alpha-Beta.
     * Zählt dabei die insgesamt untersuchten Positionen.
     */
    public Move findBestMove(Bitboard board) {
        nodesEvaluated = 0;
        Move bestMove = null;
        int bestValue = Integer.MIN_VALUE;
        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;

        List<Move> moves = board.getAllMoves(rootColor);
        for (Move move : moves) {
            Bitboard child = board.deepCopy();
            child.makeMove(move);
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
        List<Move> moves = board.getAllMoves(currentColor);
        if (moves.isEmpty()) {
            return board.evaluateBoard(rootColor);
        }

        if (blau) {
            int maxEval = Integer.MIN_VALUE;
            for (Move move : moves) {
                Bitboard child = board.deepCopy();
                child.makeMove(move);
                int eval = alphabeta(child, depth - 1, alpha, beta, false);
                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);
                if (beta <= alpha) break;
            }
            return maxEval;
        } else {
            int minEval = Integer.MAX_VALUE;
            for (Move move : moves) {
                Bitboard child = board.deepCopy();
                child.makeMove(move);
                int eval = alphabeta(child, depth - 1, alpha, beta, true);
                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);
                if (beta <= alpha) break;
            }
            return minEval;
        }
    }

    /**
     * Liefert die Anzahl der im letzten Suchlauf evaluierten Knoten.
     */
    public long getNodesEvaluated() {
        return nodesEvaluated;
    }

}
