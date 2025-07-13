package Prototyp2;

import Prototyp2.Bitboard;

import java.lang.reflect.Method;
import java.util.*;

/**
 * AlphaBetaNew implementiert minimax mit Alpha-Beta-Pruning,
 * iterativem Deepening, Quiescence-Search, Null-Move-Pruning,
 * Killer-Moves, Transposition Table und verbesserter Vermeidung
 * von Zugwiederholungen (erkennt auch umgekehrte Züge und längere Sequenzen).
 */
public class AlphaBetaNew {
    private final int maxDepth;            // Maximale Suchtiefe
    private final boolean rootColor;       // Startspieler-Farbe (true=blau)
    private long nodesEvaluated;           // Zähler für besuchte Knoten

    private static final int NULL_MOVE_REDUCTION  = 2;
    private static final int MAX_QUIESCENCE_DEPTH = 8;

    // Transposition Table
    private final Map<Long, TTEntry> tt = new HashMap<>();
    // Killer-Moves pro Tiefe
    private final int[][] killers;
    // Reflection-Felder für Quiescence-Capture-Methoden
    private Method captureMethod;
    private Boolean hasCaptureMethod;

    // Globale Zug-Historie für Wiederholungserkennung (statisch, da über KI)
    private  final LinkedList<Integer> recentMoves = new LinkedList<>();
    private static final int MAX_HISTORY_SIZE = 10;

    public AlphaBetaNew(int maxDepth, boolean rootColor) {
        this.maxDepth  = maxDepth;
        this.rootColor = rootColor;
        this.killers   = new int[maxDepth + 2][2];
        for (int i = 0; i < maxDepth + 2; i++) {
            killers[i][0] = killers[i][1] = -1;
        }
    }

    /** Wrapper ohne Zeitlimit */
    public int[] findBestMove(Bitboard board) {
        return findBestMove(board, 0L);
    }



    /**
     * Findet den besten Zug mit verbesserter Wiederholungserkennung:
     * - Speichert letzten 10 Züge global
     * - Blockt Züge, die bereits 2x in den letzten 10 Zügen vorkamen
     * - Berücksichtigt sowohl direkte Züge als auch die Umkehrungen
     */
    public int[] findBestMove(Bitboard board, long remainingNs) {
        long deadline = remainingNs > 0
                ? System.nanoTime() + remainingNs - 50_000_000L
                : 0L;

        // Reset vor jeder Suche
        nodesEvaluated = 0;
        tt.clear();

        // 1. Alle legalen Züge sammeln und bewerten
        int[] moves = board.getAllMoves(rootColor);
        List<Candidate> candidates = new ArrayList<>();
        for (int idx = 0; idx < moves.length; idx++) {
            if (moves[idx] < 0) continue;
            if (deadline > 0 && System.nanoTime() >= deadline) break;

            Bitboard child = board.deepCopy();
            int[] mv = child.getMove(rootColor, moves, idx);
            child.makeMove2(mv);

            int score = alphabeta(child,
                    maxDepth - 1,
                    Integer.MIN_VALUE,
                    Integer.MAX_VALUE,
                    false,
                    1,
                    deadline);
            candidates.add(new Candidate(mv, score));
        }

        // 2. Sortiere nach Score (hoch → niedrig)
        candidates.sort((a, b) -> Integer.compare(b.score, a.score));

        // 3. Auswahl: verhindere Züge, die in letzter Zeit zu oft aufgetreten sind
        int[] chosen = null;
        int chosenKey = 0;
        for (Candidate c : candidates) {
            int key = c.move[0] * 64 + c.move[1];
            int reverseKey = (key % 64) * 64 + (key / 64);  // Umgekehrter Zug

            // Zähle Vorkommen in den letzten Zügen (auch Umkehrungen)
            int count = 0;
            for (int move : recentMoves) {
                if (move == key || move == reverseKey) {
                    count++;
                }
            }

            // Überspringe Zug bei 2+ Wiederholungen in den letzten MAX_HISTORY_SIZE Zügen
            if (count >= 2) {
                continue;
            }

            chosen = c.move;
            chosenKey = key;
            break;
        }

        // Fallback: bestes Candidate, wenn alle übersprungen wurden
        if (chosen == null && !candidates.isEmpty()) {
            chosen = candidates.get(0).move;
            chosenKey = chosen[0] * 64 + chosen[1];
        }

        // 4. Füge Zug zur globalen Historie hinzu
        recentMoves.addLast(chosenKey);
        if (recentMoves.size() > MAX_HISTORY_SIZE) {
            recentMoves.removeFirst();
        }

        //System.out.println("Nodes evaluated: " + nodesEvaluated);
        return chosen != null ? chosen : new int[0];
    }

    /**
     * Rekursive Alpha-Beta-Suche mit:
     * - Transposition Table
     * - Null-Move-Pruning
     * - Killer-Move-Heuristik
     * - Quiescence Search bei depth==0
     */
    private int alphabeta(Bitboard board,
                          int depth,
                          int alpha,
                          int beta,
                          boolean maxPlayer,
                          int ply,
                          long deadline) {
        nodesEvaluated++;

        // Abbruch: Zeitlimit oder Endstellung
        if ((deadline > 0 && System.nanoTime() >= deadline) || board.gameOver) {
            return board.evaluateBoard(rootColor);
        }

        long key = board.getZobristHash(board.blauAmZug);
        TTEntry entry = tt.get(key);
        if (entry != null && entry.depth >= depth) {
            if (entry.flag == TTEntry.EXACT)  return entry.value;
            if (entry.flag == TTEntry.LOWER)  alpha = Math.max(alpha, entry.value);
            if (entry.flag == TTEntry.UPPER)  beta  = Math.min(beta, entry.value);
            if (alpha >= beta)               return entry.value;
        }

        if (depth == 0) {
            int q = quiescence(board, alpha, beta, maxPlayer, 0, deadline);
            storeTT(key, depth, q, alpha, beta);
            return q;
        }

        boolean color = maxPlayer ? rootColor : !rootColor;
        // Null-Move-Pruning
        if (depth > NULL_MOVE_REDUCTION + 1 && canUseNullMove(board, color)) {
            int nm = alphabeta(board,
                    depth - 1 - NULL_MOVE_REDUCTION,
                    alpha, beta,
                    !maxPlayer,
                    ply + 1,
                    deadline);
            if (maxPlayer && nm >= beta)  return beta;
            if (!maxPlayer && nm <= alpha) return alpha;
        }

        // Zug-Generierung & -Ordnung (Killer-Moves zuerst)
        int[] moves = board.getAllMoves(color);
        List<Integer> order = orderMoves(moves, ply);

        int value = maxPlayer ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        int a = alpha, b = beta;

        if (maxPlayer) {
            for (int idx : order) {
                if (moves[idx] < 0) continue;
                if (deadline > 0 && System.nanoTime() >= deadline) break;

                Bitboard child = board.deepCopy();
                int[] mv = child.getMove(color, moves, idx);
                child.makeMove2(mv);

                int score = alphabeta(child, depth - 1, a, b, false, ply + 1, deadline);
                value = Math.max(value, score);
                a     = Math.max(a, value);
                if (a >= b) {
                    recordKiller(moves[idx], ply);
                    break;
                }
            }
        } else {
            for (int idx : order) {
                if (moves[idx] < 0) continue;
                if (deadline > 0 && System.nanoTime() >= deadline) break;

                Bitboard child = board.deepCopy();
                int[] mv = child.getMove(color, moves, idx);
                child.makeMove2(mv);

                int score = alphabeta(child, depth - 1, a, b, true, ply + 1, deadline);
                value = Math.min(value, score);
                b     = Math.min(b, value);
                if (a >= b) {
                    recordKiller(moves[idx], ply);
                    break;
                }
            }
        }

        storeTT(key, depth, value, alpha, beta);
        return value;
    }

    /**
     * Quiescence-Search Sortierung durch Reflection.
     */
    private int quiescence(Bitboard board,
                           int alpha, int beta,
                           boolean maxPlayer,
                           int qDepth,
                           long deadline) {
        nodesEvaluated++;
        if (qDepth >= MAX_QUIESCENCE_DEPTH
                || (deadline > 0 && System.nanoTime() >= deadline)
                || board.gameOver) {
            return board.evaluateBoard(rootColor);
        }

        int stand = board.evaluateBoard(rootColor);
        if (maxPlayer) {
            if (stand >= beta) return beta;
            alpha = Math.max(alpha, stand);
        } else {
            if (stand <= alpha) return alpha;
            beta = Math.min(beta, stand);
        }

        if (hasCaptureMethod == null) {
            try {
                captureMethod = board.getClass()
                        .getMethod("getAllCaptureMoves", boolean.class);
                hasCaptureMethod = true;
            } catch (NoSuchMethodException e) {
                hasCaptureMethod = false;
            }
        }
        int[] caps = new int[0];
        if (hasCaptureMethod) {
            try {
                caps = (int[]) captureMethod.invoke(board, maxPlayer ? rootColor : !rootColor);
            } catch (Exception ignored) { }
        }
        if (caps.length == 0) return stand;

        for (int m : caps) {
            if (m < 0) continue;
            if (deadline > 0 && System.nanoTime() >= deadline) break;

            Bitboard child = board.deepCopy();
            int[] mv = child.getMove(rootColor, caps, indexOf(caps, m));
            child.makeMove2(mv);

            int score = quiescence(child, alpha, beta, !maxPlayer, qDepth + 1, deadline);
            if (maxPlayer) {
                alpha = Math.max(alpha, score);
                if (alpha >= beta) return beta;
            } else {
                beta = Math.min(beta, score);
                if (beta <= alpha) return alpha;
            }
        }
        return maxPlayer ? alpha : beta;
    }

    /** Sortiert Züge: zuerst Killer-Moves, dann Rest */
    private List<Integer> orderMoves(int[] moves, int ply) {
        List<Integer> out = new ArrayList<>();
        for (int k = 0; k < 2; k++) {
            int km = killers[ply][k];
            if (km >= 0) {
                for (int i = 0; i < moves.length; i++) {
                    if (moves[i] == km) out.add(i);
                }
            }
        }
        for (int i = 0; i < moves.length; i++) {
            if (moves[i] >= 0
                    && moves[i] != killers[ply][0]
                    && moves[i] != killers[ply][1]) {
                out.add(i);
            }
        }
        return out;
    }

    /** Speichert Killer-Move für Tiefe ply */
    private void recordKiller(int move, int ply) {
        if (killers[ply][0] != move) {
            killers[ply][1] = killers[ply][0];
            killers[ply][0] = move;
        }
    }

    /** Legt Eintrag in Transposition Table ab */
    private void storeTT(long key, int depth, int value, int alpha, int beta) {
        byte flag;
        if      (value <= alpha) flag = TTEntry.UPPER;
        else if (value >= beta)  flag = TTEntry.LOWER;
        else                     flag = TTEntry.EXACT;
        tt.put(key, new TTEntry(depth, value, flag));
    }

    /**
     * Prüft, ob Null-Move-Pruning erlaubt ist:
     * - Nicht im Schach
     * - Mindestens 3 eigene Figuren
     */
    private boolean canUseNullMove(Bitboard board, boolean color) {
        try {
            if ((Boolean) board.getClass()
                    .getMethod("isInCheck", boolean.class)
                    .invoke(board, color)) {
                return false;
            }
            int count = 0;
            for (int p = 0; p < 64; p++) {
                if ((Boolean) board.getClass()
                        .getMethod("isOwnPieceAt", boolean.class, int.class)
                        .invoke(board, color, p)) {
                    if (++count >= 3) return true;
                }
            }
            return false;
        } catch (Exception e) {
            return true;
        }
    }

    /** Hilfsmethode: Index eines Werts in einem Array */
    private int indexOf(int[] arr, int v) {
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] == v) return i;
        }
        return -1;
    }

    /** Anzahl der evaluierten Knoten abrufen */
    public long getNodesEvaluated() {
        return nodesEvaluated;
    }

    /** Eintrag in der Transposition Table */
    private static class TTEntry {
        static final byte EXACT = 0, LOWER = 1, UPPER = 2;
        final int depth, value;
        final byte flag;
        TTEntry(int depth, int value, byte flag) {
            this.depth = depth;
            this.value = value;
            this.flag  = flag;
        }
    }

    /** Hilfsklasse für Zug-Kandidaten mit Score */
    private static class Candidate {
        final int[] move;
        final int score;
        Candidate(int[] move, int score) {
            this.move  = move;
            this.score = score;
        }
    }
}