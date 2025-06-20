package Prototyp2;

public class Minimax {

    private final int maxDepth;
    private final boolean rootColor;
    private long nodesEvaluated;

    public Minimax(int maxDepth, boolean blau) {
        this.maxDepth = maxDepth;
        this.rootColor = blau;
        this.nodesEvaluated = 0;
    }

    /**
     * @param board Kopie des aktuellen Spielzustands
     * @return array der Länge 3 des besten Moves mit [0] from, [1] to, [2] Turmhöhe am Ziel
     */
    public int[] findBestMove(Bitboard board) {
        nodesEvaluated = 0;
        int[] bestMove = {};
        int bestValue = Integer.MIN_VALUE;
        int[] moves = board.getAllMoves(rootColor);

        for (int i = 0; i < moves.length; i++) {
            if (moves[i] == -1) continue;

            Bitboard child = board.deepCopy();
            int[] move = child.getMove(rootColor, moves, i);
            child.makeMove2(move);
            int value = minimax(child, maxDepth - 1, false);

            if (value > bestValue) {
                bestValue = value;
                bestMove = move;
            }
        }

        System.out.println("Nodes evaluated: " + nodesEvaluated);
        return bestMove;
    }

    private int minimax(Bitboard board, int depth, boolean maximizingPlayer) {
        nodesEvaluated++;
        if (depth == 0 || board.gameOver) {
            return board.evaluateBoard(rootColor);
        }

        boolean currentColor = maximizingPlayer ? rootColor : !rootColor;
        int[] moves = board.getAllMoves(currentColor);

        if (maximizingPlayer) {
            int maxEval = Integer.MIN_VALUE;
            for (int i = 0; i < moves.length; i++) {
                if (moves[i] == -1) continue;

                Bitboard child = board.deepCopy();
                int[] move = child.getMove(currentColor, moves, i);
                child.makeMove2(move);
                int eval = minimax(child, depth - 1, false);
                maxEval = Math.max(maxEval, eval);
            }
            return maxEval;
        } else {
            int minEval = Integer.MAX_VALUE;
            for (int i = 0; i < moves.length; i++) {
                if (moves[i] == -1) continue;

                Bitboard child = board.deepCopy();
                int[] move = child.getMove(currentColor, moves, i);
                child.makeMove2(move);
                int eval = minimax(child, depth - 1, true);
                minEval = Math.min(minEval, eval);
            }
            return minEval;
        }
    }

    public static void main(String[] args) {
        Bitboard b = new Bitboard();
        b.initPieceBitboards();
        AlphaBetaOld ai = new AlphaBetaOld(6,true);
        System.out.println("---------------Alphabeta---------------");
        int[] move1 = ai.findBestMove(b);
        System.out.println("---------------Minimax---------------");
        Minimax minimax = new Minimax(6,true);
        int[] move2 = minimax.findBestMove(b);
    }



}
