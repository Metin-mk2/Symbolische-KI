package Prototyp2;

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
     * @param board Kopie des aktuellen Spielzustands
     * @return array der länge 3 des besten Moves mit [0] from [1] to [2] Turmhöhe am Ziel
     * Keine Zeitbegrenzung!
     * */
    public int[] findBestMove(Bitboard board) {
        nodesEvaluated = 0;
        int[] bestMove = {};
        int bestValue = Integer.MIN_VALUE;
        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;
        int[] moves = board.getAllMoves(rootColor);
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
        int[] moves = board.getAllMoves(currentColor);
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


    /**
     * @param board Kopie des aktuellen Spielzustands
     * @param remainingNs verbleibende Zeit in Nanosekunden
     * @return array der länge 3 des besten Moves mit [0] from [1] to [2] Turmhöhe am Ziel
     * Keine Zeitbegrenzung!
     * */
    public int[] findBestMove(Bitboard board, long remainingNs) {
        nodesEvaluated = 0;
        int[] bestMove = {};
        int bestValue = Integer.MIN_VALUE;

        // Schätzung: wie viele Züge noch ungefähr zu spielen sind
        int totalPieces = board.countPieces(); // diese Methode musst du ggf. in Bitboard implementieren
        int estimatedRemainingMoves;
        if (totalPieces > 11) {
            estimatedRemainingMoves = 40; // Eröffnung
        } else if (totalPieces > 6) {
            estimatedRemainingMoves = 25; // Mittelspiel
        } else {
            estimatedRemainingMoves = 12; // Endspiel
        }

        long buffer = 500_000_000L; // 0.5 Sekunde Puffer
        long usableTime = Math.max(remainingNs - buffer, 50_000_000); // mindestens 50ms

        // Optional: dynamische Anpassung anhand Zuganzahl
        int[] allMoves = board.getAllMoves(rootColor);
        int moveCount = 0;
        for (int move : allMoves) {
            if (move != -1) moveCount++;
        }

        if (moveCount < 10) {
            usableTime *= 1.5; // kritische Stellung
        } else if (moveCount > 30) {
            usableTime *= 0.8; // sehr offene Stellung
        }

        long timeForThisMove = usableTime / estimatedRemainingMoves;
        long deadlineNs = System.nanoTime() + timeForThisMove;

        // Iterative Deepening
        for (int depth = 1; depth <= maxDepth; depth++) {
            int[] currentBestMove = {};
            int currentBestValue = Integer.MIN_VALUE;
            int alpha = Integer.MIN_VALUE;
            int beta = Integer.MAX_VALUE;
            int[] moves = board.getAllMoves(rootColor);

            for (int i = 0; i < moves.length; i++) {
                if (moves[i] == -1) continue;
                if (System.nanoTime() >= deadlineNs) break;

                Bitboard child = board.deepCopy();
                int[] move = child.getMove(rootColor, moves, i);
                child.makeMove2(move);
                int value = alphabeta(child, depth - 1, alpha, beta, false, deadlineNs);
                if (value > currentBestValue) {
                    currentBestValue = value;
                    currentBestMove = move;
                }
                alpha = Math.max(alpha, currentBestValue);
            }

            if (System.nanoTime() < deadlineNs) {
                bestMove = currentBestMove;
                bestValue = currentBestValue;
            } else {
                break; // Zeit überschritten, letzte gute Tiefe verwenden
            }
        }

        System.out.println("Nodes evaluated: " + nodesEvaluated);
        return bestMove;
    }

    private int alphabeta(Bitboard board, int depth, int alpha, int beta, boolean blau, long remainingNs) {
        nodesEvaluated++;
        if (System.nanoTime() >= remainingNs) {
            return board.evaluateBoard(rootColor);
        }

        if (depth == 0 || board.gameOver) {
            return board.evaluateBoard(rootColor);
        }

        boolean currentColor = blau ? rootColor : !rootColor;
        int[] moves = board.getAllMoves(currentColor);

        if (blau) {
            int maxEval = Integer.MIN_VALUE;
            for (int i = 0; i < moves.length; i++) {
                if (moves[i] == -1) continue;
                if (System.nanoTime() >= remainingNs) break;

                Bitboard child = board.deepCopy();
                int[] move = child.getMove(currentColor, moves, i);
                child.makeMove2(move);
                int eval = alphabeta(child, depth - 1, alpha, beta, false, remainingNs);
                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);
                if (beta <= alpha) break;
            }
            return maxEval;
        } else {
            int minEval = Integer.MAX_VALUE;
            for (int i = 0; i < moves.length; i++) {
                if (moves[i] == -1) continue;
                if (System.nanoTime() >= remainingNs) break;

                Bitboard child = board.deepCopy();
                int[] move = child.getMove(currentColor, moves, i);
                child.makeMove2(move);
                int eval = alphabeta(child, depth - 1, alpha, beta, true, remainingNs);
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
        // Max Tiefe erreicht
        if (depth == 0) {
            return 1;
        }

        long nodes = 0;
        int[] moves = board.getAllMoves(color);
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
