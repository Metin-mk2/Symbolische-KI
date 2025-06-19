package Prototyp2;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;

public class AlphaBetaKian {
    private final int maxDepth;
    private final boolean rootColor;
    private long nodesEvaluated;
    private long startTimeLimit;
    private long timeLimitNanos;
    private final long MAX_TIME_ZUG=1_500_000_000;//500ms
    private final int MAX_QUIESCENCE_DEPTH = 3;  // Reduziert für bessere Performance
    private int[] pvMove = null;

    public AlphaBetaKian(int maxDepth, boolean blau) {
        this.maxDepth = maxDepth;
        this.rootColor = blau;
        this.nodesEvaluated = 0;
    }

    public int[] findBestMove(Bitboard board) {
        return findBestMove(board, Long.MAX_VALUE);
    }

    public int[] findBestMove(Bitboard board, long timeLimitNanos) {
        this.timeLimitNanos = timeLimitNanos;
        this.pvMove = null;
        int[] currentBestMove = null;
        long startTime = System.nanoTime();
        long hardDeadline = startTime + Math.min(MAX_TIME_ZUG, timeLimitNanos); // 500ms oder timeLimitNanos, je nachdem was kleiner ist

        for (int currentDepth = 1; currentDepth <= maxDepth; currentDepth++) {
            if (System.nanoTime() >= hardDeadline) {
                break; // HARD TIMEOUT (500ms oder timeLimitNanos erreicht)
            }

            this.nodesEvaluated = 0;
            this.startTimeLimit = startTime;

            int alpha = Integer.MIN_VALUE + 1;
            int beta = Integer.MAX_VALUE;
            int[] moves = board.getAllMoves(rootColor);

            if (board.gameOver || moves.length == 0) {
                return null;
            }

            ArrayList<int[]> sortedMoves = sortMoves(board, moves, rootColor, pvMove);
            int iterationBestValue = Integer.MIN_VALUE;
            int[] iterationBestMove = sortedMoves.get(0); // Fallback: erster Zug, falls keine Zeit bleibt

            for (int[] move : sortedMoves) {
                if (System.nanoTime() >= hardDeadline) {
                    break; // Sofortiger Abbruch, falls Zeit abgelaufen
                }

                Bitboard child = board.deepCopy();
                child.makeMove2(move);

                int value;
                if (move == sortedMoves.get(0)) {
                    value = -alphaBeta(child, currentDepth - 1, -beta, -alpha, !rootColor);
                } else {
                    value = -alphaBeta(child, currentDepth - 1, -alpha - 1, -alpha, !rootColor);
                    if (value > alpha) {
                        value = -alphaBeta(child, currentDepth - 1, -beta, -alpha, !rootColor);
                    }
                }

                if (value > iterationBestValue) {
                    iterationBestValue = value;
                    iterationBestMove = move;
                    alpha = Math.max(alpha, value);
                }

                if (alpha >= beta) break;
            }

            // Speichere den besten Zug der aktuellen Iteration, falls Zeit bleibt
            if (System.nanoTime() < hardDeadline) {
                currentBestMove = iterationBestMove;
                pvMove = currentBestMove;
            }
        }
        System.out.println("Nodes evaluated: " + nodesEvaluated);
        return currentBestMove != null ? currentBestMove : pvMove; // Gib besten gespeicherten Zug zurück (oder PV-Move als Fallback)
    }

    private int alphaBeta(Bitboard board, int depth, int alpha, int beta, boolean isMaximizingPlayer) {
        nodesEvaluated++;

        if (System.nanoTime() - startTimeLimit >= timeLimitNanos) {
            return alpha;
        }

        if (board.gameOver) {
            return evaluateTerminal(board);
        }

        if (depth == 0) {
            return quiescenceSearch(board, alpha, beta, isMaximizingPlayer, 0);
        }

        int[] moves = board.getAllMoves(isMaximizingPlayer);
        if (moves.length == 0) {
            return board.evaluateBoard(rootColor);
        }

        ArrayList<int[]> sortedMoves = sortMoves(board, moves, isMaximizingPlayer, null);
        int bestValue = Integer.MIN_VALUE;

        for (int[] move : sortedMoves) {
            Bitboard child = board.deepCopy();
            child.makeMove2(move);

            int value = -alphaBeta(child, depth - 1, -beta, -alpha, !isMaximizingPlayer);
            bestValue = Math.max(bestValue, value);
            alpha = Math.max(alpha, value);

            if (alpha >= beta) break;
        }
        return bestValue;
    }

    private int quiescenceSearch(Bitboard board, int alpha, int beta, boolean isMaximizingPlayer, int depth) {
        nodesEvaluated++;

        if (depth >= MAX_QUIESCENCE_DEPTH || System.nanoTime() - startTimeLimit >= timeLimitNanos) {
            return board.evaluateBoard(rootColor);
        }

        int standPat = board.evaluateBoard(rootColor);
        if (standPat >= beta) return beta;
        alpha = Math.max(alpha, standPat);

        ArrayList<int[]> captureMoves = getCaptureMoves(board, isMaximizingPlayer);
        if (captureMoves.isEmpty()) return standPat;

        for (int[] move : captureMoves) {
            Bitboard child = board.deepCopy();
            child.makeMove2(move);

            int score = -quiescenceSearch(child, -beta, -alpha, !isMaximizingPlayer, depth + 1);
            alpha = Math.max(alpha, score);

            if (alpha >= beta) break;
        }
        return alpha;
    }

    private ArrayList<int[]> sortMoves(Bitboard board, int[] moves, boolean color, int[] pvMove) {
        ArrayList<int[]> moveList = new ArrayList<>();
        for (int i = 0; i < moves.length; i++) {
            if (moves[i] != -1) {
                moveList.add(board.getMove(color, moves, i));
            }
        }

        // PV-Move an erste Stelle setzen wenn vorhanden
        if (pvMove != null) {
            for (int i = 0; i < moveList.size(); i++) {
                if (Arrays.equals(moveList.get(i), pvMove)) {
                    Collections.swap(moveList, 0, i);
                    break;
                }
            }
        }

        // Einfache Heuristik: Schlagzüge bevorzugen
        moveList.sort((a, b) -> {
            boolean isCaptureA = isCaptureMove(board, color, a);
            boolean isCaptureB = isCaptureMove(board, color, b);
            if (isCaptureA && !isCaptureB) return -1;
            if (!isCaptureA && isCaptureB) return 1;
            return 0;
        });

        return moveList;
    }

    private ArrayList<int[]> getCaptureMoves(Bitboard board, boolean color) {
        ArrayList<int[]> captures = new ArrayList<>();
        int[] moves = board.getAllMoves(color);

        for (int i = 0; i < moves.length; i++) {
            if (moves[i] == -1) continue;

            Bitboard temp = board.deepCopy();
            int[] move = temp.getMove(color, moves, i);
            long opponentBefore = color ? temp.occR : temp.occB;
            temp.makeMove2(move);
            long opponentAfter = color ? temp.occR : temp.occB;

            if (Long.bitCount(opponentBefore) > Long.bitCount(opponentAfter)) {
                captures.add(move);
            }
        }
        return captures;
    }

    private boolean isCaptureMove(Bitboard board, boolean color, int[] move) {
        Bitboard temp = board.deepCopy();
        long opponentBefore = color ? temp.occR : temp.occB;
        temp.makeMove2(move);
        long opponentAfter = color ? temp.occR : temp.occB;
        return Long.bitCount(opponentBefore) > Long.bitCount(opponentAfter);
    }

    private int evaluateTerminal(Bitboard board) {
        if (board.blueWon == rootColor) return Integer.MAX_VALUE - 1;  // -1 um Overflow zu vermeiden
        if (board.blueWon != rootColor) return Integer.MIN_VALUE + 1;
        return 0;
    }

    public long getNodesEvaluated() {
        return nodesEvaluated;
    }
}