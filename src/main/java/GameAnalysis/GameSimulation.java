package GameAnalysis;

import Prototyp2.AlphaBetaNew;
import Prototyp2.Bitboard;

import java.util.*;
import java.util.concurrent.*;
import java.io.*;
import java.nio.file.*;
import java.util.concurrent.atomic.AtomicBoolean;
import static java.nio.file.StandardOpenOption.*;

public class GameSimulation {

    private static final Path CSV_PATH = Paths.get("simulation_results.csv");
    private static final AtomicBoolean headerWritten = new AtomicBoolean(false);

    private static final long TOTAL_TIME_PER_PLAYER_NS = 120_000_000_000L; // 2 Minuten
    private static final Random random = new Random();

    static class GameResult {
        final int gameNumber;
        final Bitboard startBoard;
        final Bitboard endBoard;
        final boolean blueWon;
        final boolean timeout;
        final long blueTimeUsed;
        final long redTimeUsed;
        final int moveCount;
        final long blueNodesEvaluated; // Neu
        final long redNodesEvaluated;  // Neu
        //Game,Winner,BlueMoves,RedMoves,BlueTime_s,RedTime_s,BlueStartEval,BlueNodes,RedNodes
        public GameResult(int gameNumber, Bitboard startBoard, Bitboard endBoard,
                          boolean blueWon, boolean timeout,
                          long blueTimeUsed, long redTimeUsed,
                          int moveCount,
                          long blueNodesEvaluated, long redNodesEvaluated) { // Neu
            this.gameNumber = gameNumber;
            this.startBoard = startBoard;
            this.endBoard = endBoard;
            this.blueWon = blueWon;
            this.timeout = timeout;
            this.blueTimeUsed = blueTimeUsed;
            this.redTimeUsed = redTimeUsed;
            this.moveCount = moveCount;
            this.blueNodesEvaluated = blueNodesEvaluated;
            this.redNodesEvaluated = redNodesEvaluated;
        }
    }

    public static void main(String[] args) {
        int numGames = 10000; // Anzahl der Spiele
        int maxDepth = 5;   // KI-Suchtiefe
        int threads = Runtime.getRuntime().availableProcessors(); // Nutze alle Kerne

        try (BufferedWriter bw =
                     Files.newBufferedWriter(CSV_PATH, CREATE, WRITE, APPEND)) {

            // Header-Zeile anpassen:
            if (headerWritten.compareAndSet(false, true)) {
                bw.write("Game,Winner,BlueMoves,RedMoves,BlueTime_s,RedTime_s,BlueStartEval,BlueNodes,RedNodes\n");
            }

        } catch (IOException e) {
            System.err.println("Fehler beim Anlegen der CSV-Datei: " + e.getMessage());
            return;
        }

        ExecutorService executor = Executors.newFixedThreadPool(threads);
        List<Future<GameResult>> futures = new ArrayList<>();

        // Starte alle Spiele parallel
        for (int i = 0; i < numGames; i++) {
            final int gameNum = i + 1;
            futures.add(executor.submit(() -> playGame(gameNum, maxDepth)));
        }

        // Sammle Ergebnisse
        List<GameResult> results = new ArrayList<>();
        for (Future<GameResult> future : futures) {
            try {
                results.add(future.get());
            } catch (Exception e) {
                System.err.println("Spiel fehlgeschlagen: " + e.getMessage());
            }
        }

        executor.shutdown();

        // Analysiere und zeige Ergebnisse
        analyzeResults(results);
    }

    private static GameResult playGame(int gameNumber, int maxDepth) {
        Bitboard board = createValidStartBoard();
        Bitboard startBoard = board.deepCopy();

        long blueTimeLeft = TOTAL_TIME_PER_PLAYER_NS;
        long redTimeLeft = TOTAL_TIME_PER_PLAYER_NS;
        int moveCount = 0;
        boolean timeout = false;
        long totalBlueNodes = 0; // Neu
        long totalRedNodes = 0;  // Neu

        while (!board.gameOver && !timeout) {
            boolean isBlueTurn = board.blauAmZug;
            AlphaBetaNew engine = new AlphaBetaNew(maxDepth, isBlueTurn);

            long startTime = System.nanoTime();
            int[] move = engine.findBestMove(board,
                    isBlueTurn ? blueTimeLeft : redTimeLeft);
            long timeTaken = System.nanoTime() - startTime;

            // Nodes zählen
            if (isBlueTurn) {
                totalBlueNodes += engine.getNodesEvaluated();
            } else {
                totalRedNodes += engine.getNodesEvaluated();
            }

            if (move == null || move.length < 2) break;

            // Zeit aktualisieren
            if (isBlueTurn) {
                blueTimeLeft -= timeTaken;
                if (blueTimeLeft <= 0) {
                    timeout = true;
                    board.blueWon = false;
                    break;
                }
            } else {
                redTimeLeft -= timeTaken;
                if (redTimeLeft <= 0) {
                    timeout = true;
                    board.blueWon = true;
                    break;
                }
            }

            board.makeMove2(move);
            moveCount++;
        }

        GameResult res = new GameResult(
                gameNumber,
                startBoard, board,
                board.blueWon, timeout,
                TOTAL_TIME_PER_PLAYER_NS - blueTimeLeft,
                TOTAL_TIME_PER_PLAYER_NS - redTimeLeft,
                moveCount,
                totalBlueNodes, totalRedNodes); // Neu

        int blueStartEval = startBoard.evaluateBoard(true);
        writeCsvLine(res, blueStartEval);

        return res;
    }

    private static void writeCsvLine(GameResult r, int blueStartEval) {
        try (BufferedWriter bw = Files.newBufferedWriter(
                CSV_PATH, CREATE, WRITE, APPEND)) {

            int blueMoves = (r.moveCount + 1) / 2;
            int redMoves = r.moveCount / 2;

            bw.write(String.format(Locale.US,
                    "%d,%s,%d,%d,%.3f,%.3f,%d,%d,%d%n", // Neu: Nodes hinzugefügt
                    r.gameNumber,
                    r.blueWon ? "Blue" : "Red",
                    blueMoves,
                    redMoves,
                    r.blueTimeUsed / 1_000_000_000.0,
                    r.redTimeUsed / 1_000_000_000.0,
                    blueStartEval,
                    r.blueNodesEvaluated,  // Neu
                    r.redNodesEvaluated)); // Neu
        } catch (IOException e) {
            System.err.println("CSV-Schreibfehler: " + e.getMessage());
        }
    }

    private static void analyzeResults(List<GameResult> results) {
        int blueWins = 0;
        int redWins = 0;
        int timeouts = 0;
        int totalMoves = 0;
        long totalBlueTime = 0;
        long totalRedTime = 0;
        double totalBlueStartEval = 0;
        double totalRedStartEval = 0;

        System.out.println("\n=== GESAMTERGEBNISSE ===");
        System.out.printf("%d Spiele durchgeführt\n", results.size());

        for (GameResult result : results) {
            int blueStartEval = result.startBoard.evaluateBoard(true);
            int redStartEval = result.startBoard.evaluateBoard(false);

            totalBlueStartEval += blueStartEval;
            totalRedStartEval += redStartEval;

            if (result.timeout) timeouts++;
            if (result.blueWon) blueWins++; else redWins++;

            totalMoves += result.moveCount;
            totalBlueTime += result.blueTimeUsed;
            totalRedTime += result.redTimeUsed;

            System.out.printf("\nSpiel %d: %s gewinnt %s (Züge: Blau %d, Rot %d)\n" +
                            "  Startbewertung - Blau: %d, Rot: %d\n" +
                            "  Zeit - Blau: %.1fs, Rot: %.1fs",
                    result.gameNumber,
                    result.blueWon ? "Blau" : "Rot",
                    result.timeout ? "(Zeit)" : "",
                    (result.moveCount + 1) / 2,
                    result.moveCount / 2,
                    blueStartEval,
                    redStartEval,
                    result.blueTimeUsed / 1_000_000_000.0,
                    result.redTimeUsed / 1_000_000_000.0);
        }

        System.out.println("\n\n=== ZUSAMMENFASSUNG ===");
        System.out.printf("Blau Siege: %d (%.1f%%)\n", blueWins, 100.0 * blueWins / results.size());
        System.out.printf("Rot Siege: %d (%.1f%%)\n", redWins, 100.0 * redWins / results.size());
        System.out.printf("Zeitüberschreitungen: %d\n", timeouts);

        System.out.printf("\nDurchschnittliche Startbewertungen:\n");
        System.out.printf("  Blau: %.1f\n", totalBlueStartEval / results.size());
        System.out.printf("  Rot: %.1f\n", totalRedStartEval / results.size());
        System.out.printf("  Differenz (Blau-Rot): %.1f\n",
                (totalBlueStartEval - totalRedStartEval) / results.size());

        System.out.printf("\nDurchschnittliche Spielstatistiken:\n");
        System.out.printf("  Züge/Spiel: %.1f\n", (double)totalMoves / results.size());
        System.out.printf("  Blau Züge/Spiel: %.1f\n", ((double)totalMoves + results.size()) / (2 * results.size()));
        System.out.printf("  Rot Züge/Spiel: %.1f\n", (double)totalMoves / (2 * results.size()));
        System.out.printf("  Blau Zeit: %.1fs\n", (totalBlueTime / results.size()) / 1_000_000_000.0);
        System.out.printf("  Rot Zeit: %.1fs\n", (totalRedTime / results.size()) / 1_000_000_000.0);
    }

    private static Bitboard createValidStartBoard() {
        while (true) {
            Bitboard board = new Bitboard();

            placeGuard(board, true);
            placeGuard(board, false);

            placeTowers(board, true, 3 + random.nextInt(3));
            placeTowers(board, false, 3 + random.nextInt(3));

            board.updateOccupancies();
            board.updatePositions();

            int blueEval = board.evaluateBoard(true);
            int evalDiff = Math.abs(blueEval);
            board.gameOver=false;

            if (evalDiff <= 200) {
                return board;
            }
        }
    }

    private static void placeGuard(Bitboard board, boolean isBlue) {
        int guardIdx = isBlue ? Bitboard.BG : Bitboard.RG;
        int[] positions = isBlue ?
                new int[]{3, 10, 17, 4, 11, 18} :
                new int[]{45, 38, 31, 46, 39, 32};

        for (int pos : positions) {
            if (board.isCellEmpty(pos)) {
                board.setPieceAt(guardIdx, pos);
                return;
            }
        }

        // Fallback
        for (int pos = 0; pos < 49; pos++) {
            if (board.isCellEmpty(pos)) {
                board.setPieceAt(guardIdx, pos);
                return;
            }
        }
        throw new IllegalStateException("Guard konnte nicht platziert werden");
    }

    private static void placeTowers(Bitboard board, boolean isBlue, int count) {
        int baseIndex = isBlue ? Bitboard.B1 : Bitboard.R1;
        int[] safeZone = getSafeZone(isBlue);
        int placed = 0;

        while (placed < count) {
            int pos = safeZone[random.nextInt(safeZone.length)];
            int height = 1 + random.nextInt(3);

            if (board.isCellEmpty(pos)) {
                board.setPieceAt(baseIndex + (height - 1), pos);
                placed++;
            } else if (board.isSameColorAt(isBlue, pos)) {
                int existingHeight = board.getTowerHeightAt(isBlue, pos);
                if (existingHeight < 4) {
                    board.clearPieceAt(baseIndex + (existingHeight - 1), pos);
                    board.setPieceAt(baseIndex + existingHeight, pos);
                    placed++;
                }
            }
        }
    }

    private static int[] getSafeZone(boolean isBlue) {
        return isBlue ?
                new int[]{0,1,2,5,6,7,8,9,12,13,14,15,16,19,20,21,22} :
                new int[]{47,48,45,44,41,40,37,36,33,32,29,28,25,24,21,20,17};
    }
}