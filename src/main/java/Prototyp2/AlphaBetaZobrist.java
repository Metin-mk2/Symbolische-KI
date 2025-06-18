package Prototyp2;

import java.util.*;

/**
 * Diese Klasse implementiert eine erweiterte Alpha-Beta-Suche
 * mit Iterativer Vertiefung (Iterative Deepening), Principal Variation Search (PVS),
 * Ruhesuche (Quiescence Search) und Zeitlimitierung.
 */
public class AlphaBetaZobrist {
    private final int maxDepth; // Maximale Suchtiefe für die Hauptsuche
    private boolean rootColor; // Spielerfarbe der KI (true = Blau, false = Rot)
    private long nodesEvaluated; // Zähler für bewertete Knoten
    private long startTimeLimit; // Startzeit für Zeitlimitierung
    private long timeLimitNanos; // Maximale erlaubte Zeit (in Nanosekunden)

    // Hashmap zur Speicherung der Stellungen und ihrer Häufigkeit
    private HashMap<Long, Integer> positionCounts = new HashMap<>();

    // Maximale Tiefe für die Ruhesuche
    // Vermeidung von Endlosschleifen in schlagreichen Stellungen
    private final int MAX_QUIESCENCE_DEPTH = 5;

    // Speichert den besten Zug (Principal Variation Move) aus der vorherigen Iteration
    private int[] pvMove = null;

    public AlphaBetaZobrist(int maxDepth) {
        this.maxDepth = maxDepth;
        this.nodesEvaluated = 0;
    }

    /**
     * Fügt die aktuelle Stellung zur Position-Count-Hashmap hinzu und prüft auf 3-Fold Repetition
     */
    private boolean checkAndUpdatePositionCount(Bitboard board, boolean currentPlayer) {
        // Erstelle einen Hash für die aktuelle Stellung inkl. Spieler am Zug
        long positionHash = board.getZobristHash(currentPlayer);

        // Erhöhe den Zähler für diese Stellung
        int count = positionCounts.getOrDefault(positionHash, 0) + 1;
        positionCounts.put(positionHash, count);

        // Wenn die Stellung dreimal aufgetreten ist, ist es ein Remis
        return count >= 3;
    }

    /**
     * Entfernt die letzte Stellung von der Position-Count-Hashmap (wird nach dem Backtracking aufgerufen)
     */
    private void decrementPositionCount(Bitboard board, boolean currentPlayer) {
        long positionHash = board.getZobristHash(currentPlayer);
        int count = positionCounts.getOrDefault(positionHash, 0);
        if (count > 0) {
            positionCounts.put(positionHash, count - 1);
        }
    }

    /**
     * Finde besten Zug ohne Zeitlimit (Aufruf von außen z.B. KI gegen Mensch).
     */
    public int[] findBestMove(Bitboard board, boolean blue) {
        rootColor = blue;
        return findBestMove(board, blue, Long.MAX_VALUE); // Unbegrenzte Zeit
    }

    /**
     * Zeitlimitierte Suche nach dem besten Zug (für KI vs KI-Spiele) mittels Iterativer Vertiefung.
     */
    public int[] findBestMove(Bitboard board, boolean blue, long timeLimitNanos) {
        rootColor = blue;
        this.timeLimitNanos = timeLimitNanos;
        this.pvMove = null; // Setze den Principal Variation Move für jede neue Hauptsuche zurück
        this.positionCounts.clear(); // Zurücksetzen der Positionszähler für neue Suche

        int[] currentBestMove = null; // Bester Zug der aktuellsten, vollständig beendeten Iteration

        // Iterative Vertiefung: Suche von Tiefe 1 bis maxDepth
        for (int currentDepth = 1; currentDepth <= maxDepth; currentDepth++) {
            this.nodesEvaluated = 0; // Setze Knotenzähler für jede Iteration zurück
            this.startTimeLimit = System.nanoTime(); // Startzeit für diese Iteration

            int alpha = Integer.MIN_VALUE;
            int beta = Integer.MAX_VALUE;
            int[] moves = board.getAllMoves(rootColor);

            // Sonderfall: Kein Zug möglich oder Spiel ist vorbei
            if (board.gameOver || moves.length == 0 ||
                    (moves.length == 4 && moves[0] == -1 && board.positions[rootColor ? Bitboard.B1 : Bitboard.R1] == -1)) {
                return null;
            }

            // Zugliste für Sortierung vorbereiten
            ArrayList<int[]> sortedMovesList = new ArrayList<>();
            for (int i = 0; i < moves.length; i++) {
                if (moves[i] != -1) {
                    sortedMovesList.add(board.getMove(rootColor, moves, i));
                }
            }

            // Sortiere die Züge: PV-Zug zuerst. Keine weitere tiefe Sortierung hier, um deepCopy zu vermeiden.
            sortMovesPVOnly(sortedMovesList, pvMove);

            int iterationBestValue = Integer.MIN_VALUE; // Bester Wert dieser Iteration
            int[] iterationBestMove = null;           // Bester Zug dieser Iteration

            // --- Hauptschleife der Iteration: Alpha-Beta mit PVS ---
            for (int[] move : sortedMovesList) {
                // Zeitlimit-Check vor jedem Hauptzug
                if (System.nanoTime() - startTimeLimit >= timeLimitNanos) {
                    // Zeitlimit erreicht: Aktuelle Iteration abbrechen.
                    // Gebe den besten Zug der letzten *vollständigen* Iteration zurück.
                    return currentBestMove;
                }

                Bitboard child = board.deepCopy();
                child.makeMove2(move);

                // Rekursiver Aufruf der Alpha-Beta-Suche
                int value = -alphaBeta(child, currentDepth - 1, -beta, -alpha, !rootColor);

                if (value > iterationBestValue) {
                    iterationBestValue = value;
                    iterationBestMove = move;
                }
                alpha = Math.max(alpha, value);

                // Beta-Cutoff: keine weiteren Züge nötig
                if (alpha >= beta) break;
            }

            // Nur aktualisieren, wenn die Iteration vollständig beendet wurde
            if (System.nanoTime() - startTimeLimit < timeLimitNanos) {
                currentBestMove = iterationBestMove; // Aktualisiere den besten Zug
                pvMove = currentBestMove; // Setze den Principal Variation Move für die nächste Iteration
            } else {
                // Die aktuelle Iteration wurde nicht vollständig abgeschlossen.
                // Gebe den besten Zug der vorherigen, vollständigen Iteration zurück.
                return currentBestMove;
            }
        }
        return currentBestMove; // Rückgabe des besten Zuges nach allen Iterationen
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

        // Prüfe auf 3-Fold Repetition
        if (checkAndUpdatePositionCount(board, isMaximizingPlayer)) {
            decrementPositionCount(board, isMaximizingPlayer); // Rückgängig machen bevor return
            return 0; // Remis durch Stellungswiederholung
        }

        // Terminale Spielsituation
        if (board.gameOver) {
            decrementPositionCount(board, isMaximizingPlayer); // Rückgängig machen bevor return
            if (board.blueWon == rootColor) return Integer.MAX_VALUE;
            if (board.blueWon != rootColor) return Integer.MIN_VALUE;
            return 0; // Remis
        }

        // Übergang zur Ruhesuche, wenn die reguläre Tiefe erreicht ist
        if (depth == 0) {
            int score = quiescenceSearch(board, alpha, beta, isMaximizingPlayer, MAX_QUIESCENCE_DEPTH);
            decrementPositionCount(board, isMaximizingPlayer); // Rückgängig machen bevor return
            return score;
        }

        int[] moves = board.getAllMoves(isMaximizingPlayer);
        // Prüfe auf Pattsituation (keine gültigen Züge, aber nicht Schachmatt)
        if (moves.length == 0 || (moves.length == 4 && moves[0] == -1 && board.positions[isMaximizingPlayer ? Bitboard.B1 : Bitboard.R1] == -1)) {
            int score = board.evaluateBoard(rootColor); // Keine Züge → Stellung bewerten
            decrementPositionCount(board, isMaximizingPlayer); // Rückgängig machen bevor return
            return score;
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
            if (alpha >= beta) {
                decrementPositionCount(board, isMaximizingPlayer); // Rückgängig machen bevor Cutoff
                break; // Beta-Cutoff
            }
        }

        decrementPositionCount(board, isMaximizingPlayer); // Rückgängig machen bevor return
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

        // Prüfe auf 3-Fold Repetition in der Ruhesuche
        if (checkAndUpdatePositionCount(board, isMaximizingPlayer)) {
            decrementPositionCount(board, isMaximizingPlayer); // Rückgängig machen bevor return
            return 0; // Remis durch Stellungswiederholung
        }

        if (board.gameOver) {
            decrementPositionCount(board, isMaximizingPlayer); // Rückgängig machen bevor return
            if (board.blueWon == rootColor) return Integer.MAX_VALUE;
            if (board.blueWon != rootColor) return Integer.MIN_VALUE;
            return 0; // Remis
        }

        // "Stand-Pat"-Bewertung: Bewertung der aktuellen Stellung ohne weitere Züge
        // Wenn diese Bewertung bereits über Beta liegt, können wir abschneiden (Fail-Soft)
        int standPat = board.evaluateBoard(rootColor);
        if (standPat >= beta) {
            decrementPositionCount(board, isMaximizingPlayer); // Rückgängig machen bevor return
            return beta;
        }
        alpha = Math.max(alpha, standPat);

        // Abbruchkriterium Ruhesuche: Maximale Tiefe erreicht
        if (currentQuiescenceDepth == 0) {
            decrementPositionCount(board, isMaximizingPlayer); // Rückgängig machen bevor return
            return standPat;
        }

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
        if (hotMovesList.isEmpty()) {
            decrementPositionCount(board, isMaximizingPlayer); // Rückgängig machen bevor return
            return standPat;
        }

        // === Verarbeitung der heißen Züge ===
        for (int[] move : hotMovesList) {
            Bitboard child = board.deepCopy();
            child.makeMove2(move);

            // Rekursiver Aufruf der Ruhesuche
            int score = -quiescenceSearch(child, -beta, -alpha, !isMaximizingPlayer, currentQuiescenceDepth - 1);
            alpha = Math.max(alpha, score);

            if (alpha >= beta) {
                decrementPositionCount(board, isMaximizingPlayer); // Rückgängig machen bevor Cutoff
                return beta; // Cutoff
            }
        }

        decrementPositionCount(board, isMaximizingPlayer); // Rückgängig machen bevor return
        return alpha;
    }

    /**
     * Hilfsmethode zum Sortieren von Zügen, die nur den Principal Variation Move berücksichtigt.
     * Der PV-Move wird an den Anfang der Liste gestellt. Andere Züge bleiben in ihrer relativen Reihenfolge.
     * Dies vermeidet die teure deepCopy-Operation, die für eine detailliertere Sortierung nötig wäre.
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
        // Wenn kein PV-Zug oder nicht gefunden, bleibt die Liste unsortiert (Reihenfolge von getAllMoves)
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