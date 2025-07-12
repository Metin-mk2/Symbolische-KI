package Prototyp2;

import java.lang.reflect.Method;

public class AlphaBetaNew {
    private final int maxDepth;
    private final boolean rootColor;
    private long nodesEvaluated;
    private final int nullMoveReduction = 2;
    private static final int MAX_QUIESCENCE_DEPTH = 8;
    private Boolean hasCaptureMethod = null;

    public AlphaBetaNew(int maxDepth, boolean blau) {
        this.maxDepth = maxDepth;
        this.rootColor = blau;
        this.nodesEvaluated = 0;
    }

    public int[] findBestMove(Bitboard board) {
        return findBestMoveInternal(board, 0);
    }

    public int[] findBestMove(Bitboard board, long remainingNs) {
        long deadline = System.nanoTime() + remainingNs - 500_000_000L;
        return findBestMoveInternal(board, deadline);
    }

    private int[] findBestMoveInternal(Bitboard board, long deadline) {
        nodesEvaluated = 0;
        int[] bestMove = {};
        int bestValue = Integer.MIN_VALUE;
        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;

        int[] moves = board.getAllMoves(rootColor);
        for (int i = 0; i < moves.length; i++) {
            if (moves[i] == -1) continue;
            if (deadline > 0 && System.nanoTime() >= deadline) break;

            Bitboard child = board.deepCopy();
            int[] move = child.getMove(rootColor, moves, i);
            child.makeMove2(move);

            int value = alphabeta(child, maxDepth - 1, alpha, beta, false, deadline);
            if (value > bestValue) {
                bestValue = value;
                bestMove = move;
            }
            alpha = Math.max(alpha, bestValue);
        }
        //System.out.println("Nodes evaluated: " + nodesEvaluated);
        return bestMove;
    }

    private int alphabeta(Bitboard board, int depth, int alpha, int beta,
                          boolean maximizingPlayer, long deadline) {
        nodesEvaluated++;

        if ((deadline > 0 && System.nanoTime() >= deadline) || board.gameOver) {
            return board.evaluateBoard(rootColor);
        }

        if (depth == 0) {
            return quiescence(board, depth, alpha, beta, maximizingPlayer, deadline, 0);
        }

        boolean currentColor = maximizingPlayer ? rootColor : !rootColor;

        if (depth >= (nullMoveReduction + 1) && canUseNullMove(board, currentColor)) {
            int nullValue = alphabeta(board, depth - 1 - nullMoveReduction,
                    alpha, beta, !maximizingPlayer, deadline);

            if (maximizingPlayer && nullValue >= beta) return beta;
            if (!maximizingPlayer && nullValue <= alpha) return alpha;
        }

        int[] moves = board.getAllMoves(currentColor);
        if (maximizingPlayer) {
            int value = Integer.MIN_VALUE;
            for (int i = 0; i < moves.length; i++) {
                if (moves[i] == -1) continue;
                if (deadline > 0 && System.nanoTime() >= deadline) break;

                Bitboard child = board.deepCopy();
                child.makeMove2(child.getMove(currentColor, moves, i));
                value = Math.max(value, alphabeta(child, depth - 1, alpha, beta, false, deadline));
                alpha = Math.max(alpha, value);
                if (beta <= alpha) break;
            }
            return value;
        } else {
            int value = Integer.MAX_VALUE;
            for (int i = 0; i < moves.length; i++) {
                if (moves[i] == -1) continue;
                if (deadline > 0 && System.nanoTime() >= deadline) break;

                Bitboard child = board.deepCopy();
                child.makeMove2(child.getMove(currentColor, moves, i));
                value = Math.min(value, alphabeta(child, depth - 1, alpha, beta, true, deadline));
                beta = Math.min(beta, value);
                if (beta <= alpha) break;
            }
            return value;
        }
    }

    private int quiescence(Bitboard board, int depth, int alpha, int beta,
                           boolean maximizingPlayer, long deadline, int qDepth) {
        nodesEvaluated++;

        if ((deadline > 0 && System.nanoTime() >= deadline) ||
                qDepth >= MAX_QUIESCENCE_DEPTH ||
                board.gameOver) {
            return board.evaluateBoard(rootColor);
        }

        int standPat = board.evaluateBoard(rootColor);

        if (maximizingPlayer) {
            if (standPat >= beta) return beta;
            alpha = Math.max(alpha, standPat);
        } else {
            if (standPat <= alpha) return alpha;
            beta = Math.min(beta, standPat);
        }

        if (hasCaptureMethod == null) {
            try {
                board.getClass().getMethod("getAllCaptureMoves", boolean.class);
                hasCaptureMethod = true;
            } catch (NoSuchMethodException e) {
                hasCaptureMethod = false;
            }
        }

        int[] captures;
        if (hasCaptureMethod) {
            try {
                Method method = board.getClass().getMethod("getAllCaptureMoves", boolean.class);
                captures = (int[]) method.invoke(board, maximizingPlayer ? rootColor : !rootColor);
            } catch (Exception e) {
                captures = new int[0];
            }
        } else {
            captures = new int[0];
        }

        if (captures.length == 0) {
            return standPat;
        }

        if (maximizingPlayer) {
            int value = standPat;
            for (int i = 0; i < captures.length; i++) {
                if (captures[i] == -1) continue;
                if (deadline > 0 && System.nanoTime() >= deadline) break;

                Bitboard child = board.deepCopy();
                int[] move = child.getMove(rootColor, captures, i);
                child.makeMove2(move);

                int score = quiescence(child, depth, alpha, beta, false, deadline, qDepth + 1);
                value = Math.max(value, score);
                alpha = Math.max(alpha, value);
                if (alpha >= beta) break;
            }
            return value;
        } else {
            int value = standPat;
            for (int i = 0; i < captures.length; i++) {
                if (captures[i] == -1) continue;
                if (deadline > 0 && System.nanoTime() >= deadline) break;

                Bitboard child = board.deepCopy();
                int[] move = child.getMove(!rootColor, captures, i);
                child.makeMove2(move);

                int score = quiescence(child, depth, alpha, beta, true, deadline, qDepth + 1);
                value = Math.min(value, score);
                beta = Math.min(beta, value);
                if (beta <= alpha) break;
            }
            return value;
        }
    }

    private boolean canUseNullMove(Bitboard board, boolean color) {
        try {
            if ((Boolean) board.getClass().getMethod("isInCheck", boolean.class).invoke(board, color)) {
                return false;
            }

            int pieceCount = 0;
            for (int pos = 0; pos < 64; pos++) {
                if ((Boolean) board.getClass().getMethod("isOwnPieceAt", boolean.class, int.class)
                        .invoke(board, color, pos)) {
                    pieceCount++;
                    if (pieceCount >= 3) break;
                }
            }
            return pieceCount >= 3;
        } catch (Exception e) {
            return true;
        }
    }

    public void printNodesPerDepth(Bitboard board) {
        System.out.println("Depth\tNodes");
        for (int depth = 1; depth <= maxDepth; depth++) {
            nodesEvaluated = 0;
            findBestMoveInternal(board, 0);
            System.out.println(depth + "\t" + nodesEvaluated);
        }
    }

    public long perft(Bitboard board, int depth, boolean color) {
        if (depth == 0 || board.gameOver) return 1;
        long nodes = 0;
        int[] moves = board.getAllMoves(color);
        for (int i = 0; i < moves.length; i++) {
            if (moves[i] == -1) continue;
            Bitboard child = board.deepCopy();
            child.makeMove2(child.getMove(color, moves, i));
            nodes += perft(child, depth - 1, !color);
        }
        return nodes;
    }

    public long getNodesEvaluated() {
        return nodesEvaluated;
    }
}