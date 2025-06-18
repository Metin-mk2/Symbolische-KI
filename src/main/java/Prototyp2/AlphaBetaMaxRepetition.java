package Prototyp2;

import java.util.*;

/**
 * Diese Klasse implementiert eine erweiterte Alpha-Beta-Suche
 * mit Iterativer Vertiefung (Iterative Deepening), Principal Variation Search (PVS),
 * Ruhesuche (Quiescence Search) und Zeitlimitierung.
 */
public class AlphaBetaMaxRepetition {
    private final int maxDepth; // Maximale Suchtiefe für die Hauptsuche
    private long nodesEvaluated; // Zähler für bewertete Knoten
    private long startTimeLimit; // Startzeit für Zeitlimitierung
    private long timeLimitNanos; // Maximale erlaubte Zeit (in Nanosekunden)

    // Maximale Tiefe für die Ruhesuche
    // Vermeidung von Endlosschleifen in schlagreichen Stellungen
    private final int MAX_QUIESCENCE_DEPTH = 5;

    // Speichert den besten Zug (Principal Variation Move) aus der vorherigen Iteration
    private int[] pvMove = null;

    public AlphaBetaMaxRepetition(int maxDepth) {
        this.maxDepth = maxDepth;
        this.nodesEvaluated = 0;
    }

    // Maximal erlaubte Wiederholungen desselben Zuges in derselben Position
    private static final int MAX_REPETITIONS = 3;

    // Transpositionstabellen für beide Spieler
    private final Map<Long, TranspositionEntry> transpositionTableBlue = new HashMap<>();
    private final Map<Long, TranspositionEntry> transpositionTableRed = new HashMap<>();

    private static class TranspositionEntry {
        int[] bestMove;
        int counter;
        long bitboard;
        Map<String, Integer> moveCounts = new HashMap<>(); // Speichert wie oft jeder Zug gemacht wurde

        TranspositionEntry(long bitboard, int[] bestMove) {
            this.bitboard = bitboard;
            this.bestMove = bestMove;
            this.counter = 1;
            this.moveCounts.put(Arrays.toString(bestMove), 1);
        }

        void incrementMoveCount(int[] move) {
            String moveKey = Arrays.toString(move);
            moveCounts.put(moveKey, moveCounts.getOrDefault(moveKey, 0) + 1);
        }

        boolean isMoveAllowed(int[] move) {
            String moveKey = Arrays.toString(move);
            return moveCounts.getOrDefault(moveKey, 0) < MAX_REPETITIONS;
        }
    }

    /**
     * Finde besten Zug ohne Zeitlimit (Aufruf von außen z.B. KI gegen Mensch).
     */
    public int[] findBestMove(Bitboard board, boolean rootColor) {
        return findBestMove(board, rootColor, Long.MAX_VALUE); // Unbegrenzte Zeit
    }

    /**
     * Zeitlimitierte Suche nach dem besten Zug (für KI vs KI-Spiele) mittels Iterativer Vertiefung.
     */
    public int[] findBestMove(Bitboard board, boolean rootColor, long timeLimitNanos) {
        this.timeLimitNanos = timeLimitNanos;
        this.pvMove = null;

        int[] currentBestMove = null;
        long currentBitboard = board.getZobristHash(rootColor);
        Map<Long, TranspositionEntry> currentTransTable = rootColor ? transpositionTableBlue : transpositionTableRed;

        for (int currentDepth = 1; currentDepth <= maxDepth; currentDepth++) {
            this.nodesEvaluated = 0;
            this.startTimeLimit = System.nanoTime();

            int alpha = Integer.MIN_VALUE;
            int beta = Integer.MAX_VALUE;
            int[] moves = board.getAllMoves(rootColor);

            if (board.gameOver || moves.length == 0 ||
                    (moves.length == 4 && moves[0] == -1 && board.positions[rootColor ? Bitboard.B1 : Bitboard.R1] == -1)) {
                return null;
            }

            ArrayList<int[]> sortedMovesList = new ArrayList<>();
            for (int i = 0; i < moves.length; i++) {
                if (moves[i] != -1) {
                    int[] move = board.getMove(rootColor, moves, i);
                    // Nur erlaubte Züge hinzufügen
                    if (!currentTransTable.containsKey(currentBitboard) ||
                            currentTransTable.get(currentBitboard).isMoveAllowed(move)) {
                        sortedMovesList.add(move);
                    }
                }
            }

            // Falls alle Züge verboten sind (weil sie alle 3x gemacht wurden), erlaube alle
            if (sortedMovesList.isEmpty()) {
                for (int i = 0; i < moves.length; i++) {
                    if (moves[i] != -1) {
                        sortedMovesList.add(board.getMove(rootColor, moves, i));
                    }
                }
            }

            // Sortiere die erlaubten Züge
            if (currentTransTable.containsKey(currentBitboard)) {
                sortMovesPVOnly(sortedMovesList, currentTransTable.get(currentBitboard).bestMove);
            } else {
                sortMovesPVOnly(sortedMovesList, pvMove);
            }

            int iterationBestValue = Integer.MIN_VALUE;
            int[] iterationBestMove = null;

            for (int[] move : sortedMovesList) {
                if (System.nanoTime() - startTimeLimit >= timeLimitNanos) {
                    return currentBestMove;
                }

                // Überprüfe ob dieser Zug erlaubt ist (nicht mehr als 3x gemacht)
                boolean moveAllowed = !currentTransTable.containsKey(currentBitboard) ||
                        currentTransTable.get(currentBitboard).isMoveAllowed(move);

                if (!moveAllowed) {
                    continue; // Überspringe diesen Zug
                }

                Bitboard child = board.deepCopy();
                child.makeMove2(move);

                int value = -alphaBeta(child, currentDepth - 1, -beta, -alpha, !rootColor);

                if (value > iterationBestValue) {
                    iterationBestValue = value;
                    iterationBestMove = move;
                }
                alpha = Math.max(alpha, value);

                if (alpha >= beta) break;
            }

            if (System.nanoTime() - startTimeLimit < timeLimitNanos) {
                if (iterationBestMove != null) {
                    currentBestMove = iterationBestMove;
                    pvMove = currentBestMove;

                    // Aktualisiere die Transpositionstabelle
                    if (!currentTransTable.containsKey(currentBitboard)) {
                        currentTransTable.put(currentBitboard, new TranspositionEntry(currentBitboard, currentBestMove));
                    } else {
                        TranspositionEntry entry = currentTransTable.get(currentBitboard);
                        entry.incrementMoveCount(currentBestMove);
                        if (Arrays.equals(entry.bestMove, currentBestMove)) {
                            entry.counter++;
                        }
                    }
                }
            } else {
                return currentBestMove;
            }
        }
        return currentBestMove;
    }

    /**
     * Hauptfunktion für rekursive Alpha-Beta-Suche.
     * Enthält Principal Variation Search (PVS) und Übergang zur Ruhesuche.
     */
    private int alphaBeta(Bitboard board, int depth, int alpha, int beta, boolean isMaximizingPlayer) {
        nodesEvaluated++;

        // Abbruch bei Zeitlimit
        if (System.nanoTime() - startTimeLimit >= timeLimitNanos) {
            return 0; // Rückgabewert bei Zeitlimit - kann angepasst werden (z.B. aktuelle Bewertung)
        }

        // Terminale Spielsituation
        if (board.gameOver) {
            if (board.blueWon == isMaximizingPlayer) return Integer.MAX_VALUE;
            if (board.blueWon != isMaximizingPlayer) return Integer.MIN_VALUE;
            return 0; // Remis
        }

        // Übergang zur Ruhesuche, wenn die reguläre Tiefe erreicht ist
        if (depth == 0) {
            return quiescenceSearch(board, alpha, beta, isMaximizingPlayer, MAX_QUIESCENCE_DEPTH);
        }

        int[] moves = board.getAllMoves(isMaximizingPlayer);
        // Prüfe auf Pattsituation (keine gültigen Züge, aber nicht Schachmatt)
        if (moves.length == 0 || (moves.length == 4 && moves[0] == -1 && board.positions[isMaximizingPlayer ? Bitboard.B1 : Bitboard.R1] == -1)) {
            return board.evaluateBoard(isMaximizingPlayer); // Keine Züge → Stellung bewerten
        }

        // --- Zugliste für PVS vorbereiten (keine tiefe Sortierung hier) ---
        ArrayList<int[]> currentMovesList = new ArrayList<>();
        for (int i = 0; i < moves.length; i++) {
            if (moves[i] != -1) {
                currentMovesList.add(board.getMove(isMaximizingPlayer, moves, i));
            }
        }

        // === Principal Variation Search (PVS) ===
        for (int i = 0; i < currentMovesList.size(); i++) {
            int[] move = currentMovesList.get(i);

            Bitboard child = board.deepCopy();
            child.makeMove2(move);

            int value;
            if (i == 0) {
                // Erster Zug: volle Alpha-Beta-Suche
                value = -alphaBeta(child, depth - 1, -beta, -alpha, !isMaximizingPlayer);
            } else {
                // Nullfenster-Suche (PVS-Technik) für die verbleibenden Züge
                value = -alphaBeta(child, depth - 1, -alpha - 1, -alpha, !isMaximizingPlayer);
                // Falls das Null-Fenster nicht geschnitten hat und die Wertung innerhalb des Alpha-Beta-Fensters liegt:
                // Vollständige Alpha-Beta-Suche durchführen
                if (value > alpha && value < beta) {
                    value = -alphaBeta(child, depth - 1, -beta, -alpha, !isMaximizingPlayer);
                }
            }

            alpha = Math.max(alpha, value);
            if (alpha >= beta) break; // Beta-Cutoff
        }
        return alpha;
    }

    /**
     * Erweiterung der Suche am Randbereich (bei depth == 0).
     * Prüft nur "heiße" Züge, z.B. Schlagzüge, um den Horizont-Effekt zu vermeiden.
     */
    private int quiescenceSearch(Bitboard board, int alpha, int beta, boolean isMaximizingPlayer, int currentQuiescenceDepth) {
        nodesEvaluated++;

        if (System.nanoTime() - startTimeLimit >= timeLimitNanos) {
            return 0; // Rückgabe bei Zeitlimit
        }

        if (board.gameOver) {
            if (board.blueWon == isMaximizingPlayer) return Integer.MAX_VALUE;
            if (board.blueWon != isMaximizingPlayer) return Integer.MIN_VALUE;
            return 0; // Remis
        }

        // "Stand-Pat"-Bewertung: Bewertung der aktuellen Stellung ohne weitere Züge
        // Wenn diese Bewertung bereits über Beta liegt, können wir abschneiden (Fail-Soft)
        int standPat = board.evaluateBoard(isMaximizingPlayer);
        if (standPat >= beta) return beta;
        alpha = Math.max(alpha, standPat);

        // Abbruchkriterium Ruhesuche: Maximale Tiefe erreicht
        if (currentQuiescenceDepth == 0) return standPat;

        // === Ermitteln der "heißen" Züge (Schlagzüge) ===
        ArrayList<int[]> hotMovesList = new ArrayList<>();
        int[] allMoves = board.getAllMoves(isMaximizingPlayer);

        for (int i = 0; i < allMoves.length; i++) {
            if (allMoves[i] == -1) continue;

            Bitboard temp = board.deepCopy();
            int[] move = temp.getMove(isMaximizingPlayer, allMoves, i);

            long opponentPiecesBefore = isMaximizingPlayer ? temp.occR : temp.occB;
            temp.makeMove2(move);
            long opponentPiecesAfter = isMaximizingPlayer ? temp.occR : temp.occB;

            if (Long.bitCount(opponentPiecesBefore) > Long.bitCount(opponentPiecesAfter)) {
                hotMovesList.add(move); // Schlag erkannt
            }
        }

        // Wenn keine "heißen" Züge gefunden wurden, ist die Stellung ruhig
        if (hotMovesList.isEmpty()) return standPat;

        // === Verarbeitung der heißen Züge ===
        for (int[] move : hotMovesList) {
            Bitboard child = board.deepCopy();
            child.makeMove2(move);

            // Rekursiver Aufruf der Ruhesuche
            int score = -quiescenceSearch(child, -beta, -alpha, !isMaximizingPlayer, currentQuiescenceDepth - 1);
            alpha = Math.max(alpha, score);

            if (alpha >= beta) return beta; // Cutoff
        }

        return alpha;
    }

    /**
     * Hilfsmethode zum Sortieren von Zügen, die nur den Principal Variation Move berücksichtigt.
     */
    private void sortMovesPVOnly(ArrayList<int[]> movesList, int[] pvMove) {
        if (pvMove != null) {
            for (int i = 0; i < movesList.size(); i++) {
                if (Arrays.equals(movesList.get(i), pvMove)) {
                    Collections.swap(movesList, i, 0); // PV-Zug an Index 0 tauschen
                    return; // PV-Zug gefunden und platziert, Funktion beenden
                }
            }
        }
    }

    public long getNodesEvaluated() {
        return nodesEvaluated;
    }

    /**
     * Performance Test: Zählt alle möglichen Positionen bis zur Tiefe.
     */
    public long perft(Bitboard board, int depth, boolean color) {
        if (board.gameOver || depth == 0) return 1;

        long nodes = 0;
        int[] moves = board.getAllMoves(color);
        if (moves.length == 0 || (moves.length == 4 && moves[0] == -1 && board.positions[color ? Bitboard.B1 : Bitboard.R1] == -1)) {
            return 1;
        }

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
            this.nodesEvaluated = 0;
            long nodes = perft(board, depth, color);
            System.out.println(depth + "\t" + nodes);
        }
    }
}