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

        public GameResult(int gameNumber, Bitboard startBoard, Bitboard endBoard,
                          boolean blueWon, boolean timeout,
                          long blueTimeUsed, long redTimeUsed,
                          int moveCount) {
            this.gameNumber = gameNumber;
            this.startBoard = startBoard;
            this.endBoard = endBoard;
            this.blueWon = blueWon;
            this.timeout = timeout;
            this.blueTimeUsed = blueTimeUsed;
            this.redTimeUsed = redTimeUsed;
            this.moveCount = moveCount;
        }
    }

    public static void main(String[] args) {
        int numGames = 10000; // Anzahl der Spiele
        int maxDepth = 5;   // KI-Suchtiefe
        int threads = Runtime.getRuntime().availableProcessors(); // Nutze alle Kerne

        try (BufferedWriter bw =
                     Files.newBufferedWriter(CSV_PATH, CREATE, WRITE, APPEND)) {

            if (headerWritten.compareAndSet(false, true)) {
                bw.write("Game,Winner,Moves,BlueTime_s,BlueStartEval\n");
            }

        } catch (IOException e) {
            System.err.println("Fehler beim Anlegen der CSV-Datei: " + e.getMessage());
            return;   // ggf. Programm abbrechen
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

        while (!board.gameOver && !timeout) {
            boolean isBlueTurn = board.blauAmZug;
            AlphaBetaNew engine = new AlphaBetaNew(maxDepth, isBlueTurn);

            long startTime = System.nanoTime();
            int[] move = engine.findBestMove(board,
                    isBlueTurn ? blueTimeLeft : redTimeLeft);
            long timeTaken = System.nanoTime() - startTime;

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
                moveCount);

        /* ———  sofort nach Beendigung in CSV schreiben ——— */
        int blueStartEval = startBoard.evaluateBoard(true);
        writeCsvLine(res, blueStartEval);

        return res;
    }
    /** Schreibe eine Zeile im CSV‑Format. Thread‑safe durch Files.newBufferedWriter(… APPEND) */
    private static void writeCsvLine(GameResult r, int blueStartEval) {
        try (BufferedWriter bw = Files.newBufferedWriter(
                CSV_PATH, CREATE, WRITE, APPEND)) {

            bw.write(String.format(Locale.US,
                    "%d,%s,%d,%.3f,%d%n",
                    r.gameNumber,
                    r.blueWon ? "Blue" : "Red",
                    r.moveCount,
                    r.blueTimeUsed / 1_000_000_000.0,
                    blueStartEval));
        } catch (IOException e) {
            System.err.println("CSV‑Schreibfehler: " + e.getMessage());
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
            // Berechne initiale Bewertungen
            int blueStartEval = result.startBoard.evaluateBoard(true);
            int redStartEval = result.startBoard.evaluateBoard(false);

            totalBlueStartEval += blueStartEval;
            totalRedStartEval += redStartEval;

            if (result.timeout) timeouts++;
            if (result.blueWon) blueWins++; else redWins++;

            totalMoves += result.moveCount;
            totalBlueTime += result.blueTimeUsed;
            totalRedTime += result.redTimeUsed;

            System.out.printf("\nSpiel %d: %s gewinnt %s (Züge: %d)\n" +
                            "  Startbewertung - Blau: %d, Rot: %d\n" +
                            "  Zeit - Blau: %.1fs, Rot: %.1fs",
                    result.gameNumber,
                    result.blueWon ? "Blau" : "Rot",
                    result.timeout ? "(Zeit)" : "",
                    result.moveCount,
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
        System.out.printf("  Blau Zeit: %.1fs\n", (totalBlueTime / results.size()) / 1_000_000_000.0);
        System.out.printf("  Rot Zeit: %.1fs\n", (totalRedTime / results.size()) / 1_000_000_000.0);
    }

    private static Bitboard createValidStartBoard() {
        while (true) {
            Bitboard board = new Bitboard();

            // Guards platzieren
            placeGuard(board, true);
            placeGuard(board, false);

            // Türme platzieren (3-5 pro Spieler)
            placeTowers(board, true, 3 + random.nextInt(3));
            placeTowers(board, false, 3 + random.nextInt(3));

            board.updateOccupancies();
            board.updatePositions();

            // Bewertung prüfen
            int blueEval = board.evaluateBoard(true);
            int evalDiff = Math.abs(blueEval);
            board.gameOver=false;

            if (evalDiff <= 200) {
                return board;
            }

            //System.out.printf("Verworfenes Board - Bewertungsdiff %d > 200. Neuversuch...\n", evalDiff);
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

/*
=== GESAMTERGEBNISSE ===
92 Spiele durchgeführt

Spiel 1: Blau gewinnt  (Züge: 2704)
  Startbewertung - Blau: 242, Rot: -242
  Zeit - Blau: 119,5s, Rot: 69,8s
Spiel 2: Blau gewinnt  (Züge: 11)
  Startbewertung - Blau: 132, Rot: -132
  Zeit - Blau: 0,6s, Rot: 0,3s
Spiel 3: Blau gewinnt  (Züge: 9300)
  Startbewertung - Blau: -41, Rot: 41
  Zeit - Blau: 119,5s, Rot: 16,0s
Spiel 4: Blau gewinnt  (Züge: 1)
  Startbewertung - Blau: 10336, Rot: -10336
  Zeit - Blau: 0,0s, Rot: 0,0s
Spiel 6: Blau gewinnt  (Züge: 7952)
  Startbewertung - Blau: 280, Rot: -280
  Zeit - Blau: 119,5s, Rot: 107,8s
Spiel 7: Blau gewinnt  (Züge: 1)
  Startbewertung - Blau: 9969, Rot: -9969
  Zeit - Blau: 0,0s, Rot: 0,0s
Spiel 8: Rot gewinnt  (Züge: 28)
  Startbewertung - Blau: -208, Rot: 208
  Zeit - Blau: 0,3s, Rot: 0,5s
Spiel 9: Rot gewinnt  (Züge: 28)
  Startbewertung - Blau: 81, Rot: -81
  Zeit - Blau: 1,2s, Rot: 1,2s
Spiel 10: Rot gewinnt  (Züge: 22)
  Startbewertung - Blau: -57, Rot: 57
  Zeit - Blau: 1,0s, Rot: 0,7s
Spiel 11: Rot gewinnt  (Züge: 34)
  Startbewertung - Blau: -11, Rot: 11
  Zeit - Blau: 1,1s, Rot: 1,0s
Spiel 12: Rot gewinnt  (Züge: 34)
  Startbewertung - Blau: -71, Rot: 71
  Zeit - Blau: 1,3s, Rot: 1,9s
Spiel 13: Blau gewinnt  (Züge: 1)
  Startbewertung - Blau: 10037, Rot: -10037
  Zeit - Blau: 0,0s, Rot: 0,0s
Spiel 14: Rot gewinnt  (Züge: 64)
  Startbewertung - Blau: -46, Rot: 46
  Zeit - Blau: 9,7s, Rot: 11,5s
Spiel 15: Blau gewinnt  (Züge: 25)
  Startbewertung - Blau: -84, Rot: 84
  Zeit - Blau: 0,5s, Rot: 0,8s
Spiel 16: Blau gewinnt  (Züge: 15)
  Startbewertung - Blau: 37, Rot: -37
  Zeit - Blau: 1,3s, Rot: 0,6s
Spiel 17: Blau gewinnt  (Züge: 19)
  Startbewertung - Blau: 87, Rot: -87
  Zeit - Blau: 2,2s, Rot: 1,7s
Spiel 18: Blau gewinnt  (Züge: 1)
  Startbewertung - Blau: 9986, Rot: -9986
  Zeit - Blau: 0,0s, Rot: 0,0s
Spiel 19: Rot gewinnt  (Züge: 16)
  Startbewertung - Blau: -25, Rot: 25
  Zeit - Blau: 0,2s, Rot: 0,3s
Spiel 20: Blau gewinnt  (Züge: 7652)
  Startbewertung - Blau: -16, Rot: 16
  Zeit - Blau: 119,5s, Rot: 118,3s
Spiel 21: Rot gewinnt  (Züge: 41)
  Startbewertung - Blau: 50, Rot: -50
  Zeit - Blau: 1,2s, Rot: 0,7s
Spiel 22: Rot gewinnt  (Züge: 16)
  Startbewertung - Blau: 61, Rot: -61
  Zeit - Blau: 0,8s, Rot: 0,4s
Spiel 23: Blau gewinnt  (Züge: 31)
  Startbewertung - Blau: 202, Rot: -202
  Zeit - Blau: 3,0s, Rot: 1,4s
Spiel 24: Blau gewinnt  (Züge: 1)
  Startbewertung - Blau: 10241, Rot: -10241
  Zeit - Blau: 0,0s, Rot: 0,0s
Spiel 26: Blau gewinnt  (Züge: 1401)
  Startbewertung - Blau: 40, Rot: -40
  Zeit - Blau: 64,9s, Rot: 119,5s
Spiel 27: Rot gewinnt  (Züge: 32)
  Startbewertung - Blau: 46, Rot: -46
  Zeit - Blau: 1,4s, Rot: 1,4s
Spiel 28: Blau gewinnt  (Züge: 2294)
  Startbewertung - Blau: -36, Rot: 36
  Zeit - Blau: 119,5s, Rot: 104,7s
Spiel 29: Rot gewinnt  (Züge: 16)
  Startbewertung - Blau: -208, Rot: 208
  Zeit - Blau: 0,4s, Rot: 0,9s
Spiel 30: Blau gewinnt  (Züge: 1)
  Startbewertung - Blau: 9732, Rot: -9732
  Zeit - Blau: 0,0s, Rot: 0,0s
Spiel 31: Blau gewinnt  (Züge: 1)
  Startbewertung - Blau: 10138, Rot: -10138
  Zeit - Blau: 0,0s, Rot: 0,0s
Spiel 32: Rot gewinnt  (Züge: 16)
  Startbewertung - Blau: 63, Rot: -63
  Zeit - Blau: 2,1s, Rot: 2,0s
Spiel 33: Rot gewinnt  (Züge: 18)
  Startbewertung - Blau: -29, Rot: 29
  Zeit - Blau: 0,6s, Rot: 0,9s
Spiel 34: Blau gewinnt  (Züge: 1)
  Startbewertung - Blau: 10131, Rot: -10131
  Zeit - Blau: 0,0s, Rot: 0,0s
Spiel 36: Rot gewinnt  (Züge: 34)
  Startbewertung - Blau: -49, Rot: 49
  Zeit - Blau: 1,3s, Rot: 2,5s
Spiel 37: Blau gewinnt  (Züge: 1)
  Startbewertung - Blau: 10026, Rot: -10026
  Zeit - Blau: 0,0s, Rot: 0,0s
Spiel 38: Blau gewinnt  (Züge: 17)
  Startbewertung - Blau: 159, Rot: -159
  Zeit - Blau: 2,7s, Rot: 1,6s
Spiel 39: Blau gewinnt  (Züge: 27)
  Startbewertung - Blau: 3, Rot: -3
  Zeit - Blau: 3,0s, Rot: 3,1s
Spiel 40: Rot gewinnt  (Züge: 34)
  Startbewertung - Blau: -333, Rot: 333
  Zeit - Blau: 0,4s, Rot: 0,9s
Spiel 42: Rot gewinnt  (Züge: 10)
  Startbewertung - Blau: -72, Rot: 72
  Zeit - Blau: 0,6s, Rot: 0,6s
Spiel 44: Rot gewinnt  (Züge: 30)
  Startbewertung - Blau: -110, Rot: 110
  Zeit - Blau: 0,7s, Rot: 1,2s
Spiel 45: Blau gewinnt  (Züge: 1)
  Startbewertung - Blau: 10170, Rot: -10170
  Zeit - Blau: 0,0s, Rot: 0,0s
Spiel 46: Blau gewinnt  (Züge: 1)
  Startbewertung - Blau: 10243, Rot: -10243
  Zeit - Blau: 0,0s, Rot: 0,0s
Spiel 47: Rot gewinnt  (Züge: 22)
  Startbewertung - Blau: -10, Rot: 10
  Zeit - Blau: 1,6s, Rot: 1,8s
Spiel 48: Blau gewinnt  (Züge: 3388)
  Startbewertung - Blau: -33, Rot: 33
  Zeit - Blau: 119,5s, Rot: 40,0s
Spiel 49: Rot gewinnt  (Züge: 28)
  Startbewertung - Blau: -111, Rot: 111
  Zeit - Blau: 3,3s, Rot: 4,9s
Spiel 50: Rot gewinnt  (Züge: 10)
  Startbewertung - Blau: 47, Rot: -47
  Zeit - Blau: 0,5s, Rot: 0,4s
Spiel 51: Blau gewinnt  (Züge: 41)
  Startbewertung - Blau: -58, Rot: 58
  Zeit - Blau: 2,2s, Rot: 2,8s
Spiel 52: Rot gewinnt  (Züge: 14)
  Startbewertung - Blau: -178, Rot: 178
  Zeit - Blau: 0,6s, Rot: 1,2s
Spiel 53: Blau gewinnt  (Züge: 1)
  Startbewertung - Blau: 10139, Rot: -10139
  Zeit - Blau: 0,0s, Rot: 0,0s
Spiel 54: Rot gewinnt  (Züge: 22)
  Startbewertung - Blau: -164, Rot: 164
  Zeit - Blau: 0,4s, Rot: 1,1s
Spiel 55: Blau gewinnt  (Züge: 15)
  Startbewertung - Blau: 43, Rot: -43
  Zeit - Blau: 0,6s, Rot: 0,9s
Spiel 56: Rot gewinnt  (Züge: 22)
  Startbewertung - Blau: 17, Rot: -17
  Zeit - Blau: 1,8s, Rot: 1,9s
Spiel 57: Rot gewinnt  (Züge: 40)
  Startbewertung - Blau: -140, Rot: 140
  Zeit - Blau: 1,9s, Rot: 2,3s
Spiel 58: Blau gewinnt  (Züge: 23)
  Startbewertung - Blau: 74, Rot: -74
  Zeit - Blau: 3,8s, Rot: 1,9s
Spiel 59: Blau gewinnt  (Züge: 25)
  Startbewertung - Blau: 205, Rot: -205
  Zeit - Blau: 0,8s, Rot: 0,3s
Spiel 60: Rot gewinnt  (Züge: 6)
  Startbewertung - Blau: -87, Rot: 87
  Zeit - Blau: 0,5s, Rot: 0,5s
Spiel 61: Blau gewinnt  (Züge: 15)
  Startbewertung - Blau: 138, Rot: -138
  Zeit - Blau: 0,6s, Rot: 0,1s
Spiel 62: Rot gewinnt  (Züge: 10)
  Startbewertung - Blau: -77, Rot: 77
  Zeit - Blau: 0,4s, Rot: 0,5s
Spiel 63: Blau gewinnt  (Züge: 3237)
  Startbewertung - Blau: -26, Rot: 26
  Zeit - Blau: 47,3s, Rot: 119,5s
Spiel 64: Blau gewinnt  (Züge: 17)
  Startbewertung - Blau: 66, Rot: -66
  Zeit - Blau: 1,1s, Rot: 0,6s
Spiel 65: Rot gewinnt  (Züge: 30)
  Startbewertung - Blau: 20, Rot: -20
  Zeit - Blau: 5,8s, Rot: 5,1s
Spiel 66: Blau gewinnt  (Züge: 53)
  Startbewertung - Blau: 34, Rot: -34
  Zeit - Blau: 3,3s, Rot: 1,2s
Spiel 67: Rot gewinnt  (Züge: 12)
  Startbewertung - Blau: -137, Rot: 137
  Zeit - Blau: 0,4s, Rot: 0,4s
Spiel 68: Rot gewinnt  (Züge: 8)
  Startbewertung - Blau: 72, Rot: -72
  Zeit - Blau: 0,8s, Rot: 0,4s
Spiel 69: Rot gewinnt  (Züge: 8)
  Startbewertung - Blau: -105, Rot: 105
  Zeit - Blau: 1,6s, Rot: 3,1s
Spiel 70: Blau gewinnt  (Züge: 1)
  Startbewertung - Blau: 9925, Rot: -9925
  Zeit - Blau: 0,0s, Rot: 0,0s
Spiel 71: Blau gewinnt  (Züge: 17)
  Startbewertung - Blau: 30, Rot: -30
  Zeit - Blau: 0,5s, Rot: 0,3s
Spiel 72: Blau gewinnt  (Züge: 25)
  Startbewertung - Blau: 118, Rot: -118
  Zeit - Blau: 1,2s, Rot: 0,7s
Spiel 73: Blau gewinnt  (Züge: 1)
  Startbewertung - Blau: 9983, Rot: -9983
  Zeit - Blau: 0,0s, Rot: 0,0s
Spiel 74: Blau gewinnt  (Züge: 6591)
  Startbewertung - Blau: 14, Rot: -14
  Zeit - Blau: 105,2s, Rot: 119,5s
Spiel 75: Rot gewinnt  (Züge: 30)
  Startbewertung - Blau: -103, Rot: 103
  Zeit - Blau: 2,1s, Rot: 2,5s
Spiel 77: Rot gewinnt  (Züge: 20)
  Startbewertung - Blau: -73, Rot: 73
  Zeit - Blau: 0,3s, Rot: 0,5s
Spiel 78: Blau gewinnt  (Züge: 11)
  Startbewertung - Blau: 173, Rot: -173
  Zeit - Blau: 1,7s, Rot: 0,2s
Spiel 79: Blau gewinnt  (Züge: 1)
  Startbewertung - Blau: 10086, Rot: -10086
  Zeit - Blau: 0,0s, Rot: 0,0s
Spiel 80: Blau gewinnt  (Züge: 3308)
  Startbewertung - Blau: 12, Rot: -12
  Zeit - Blau: 119,5s, Rot: 73,1s
Spiel 81: Rot gewinnt  (Züge: 14)
  Startbewertung - Blau: -3, Rot: 3
  Zeit - Blau: 0,6s, Rot: 0,4s
Spiel 82: Blau gewinnt  (Züge: 1)
  Startbewertung - Blau: 10135, Rot: -10135
  Zeit - Blau: 0,0s, Rot: 0,0s
Spiel 83: Rot gewinnt  (Züge: 24)
  Startbewertung - Blau: -75, Rot: 75
  Zeit - Blau: 1,4s, Rot: 1,6s
Spiel 84: Blau gewinnt  (Züge: 1)
  Startbewertung - Blau: 9920, Rot: -9920
  Zeit - Blau: 0,0s, Rot: 0,0s
Spiel 85: Blau gewinnt  (Züge: 1)
  Startbewertung - Blau: 10121, Rot: -10121
  Zeit - Blau: 0,0s, Rot: 0,0s
Spiel 86: Blau gewinnt  (Züge: 13)
  Startbewertung - Blau: 29, Rot: -29
  Zeit - Blau: 1,0s, Rot: 0,7s
Spiel 88: Rot gewinnt  (Züge: 20)
  Startbewertung - Blau: 65, Rot: -65
  Zeit - Blau: 0,9s, Rot: 0,8s
Spiel 90: Rot gewinnt  (Züge: 52)
  Startbewertung - Blau: -45, Rot: 45
  Zeit - Blau: 2,2s, Rot: 3,1s
Spiel 91: Blau gewinnt  (Züge: 27)
  Startbewertung - Blau: -57, Rot: 57
  Zeit - Blau: 0,5s, Rot: 0,6s
Spiel 92: Rot gewinnt  (Züge: 46)
  Startbewertung - Blau: -113, Rot: 113
  Zeit - Blau: 1,8s, Rot: 5,0s
Spiel 93: Rot gewinnt  (Züge: 16)
  Startbewertung - Blau: -212, Rot: 212
  Zeit - Blau: 0,7s, Rot: 0,9s
Spiel 94: Blau gewinnt  (Züge: 24439)
  Startbewertung - Blau: -99, Rot: 99
  Zeit - Blau: 26,8s, Rot: 119,5s
Spiel 95: Rot gewinnt  (Züge: 40)
  Startbewertung - Blau: 6, Rot: -6
  Zeit - Blau: 1,5s, Rot: 1,0s
Spiel 96: Blau gewinnt  (Züge: 5103)
  Startbewertung - Blau: -89, Rot: 89
  Zeit - Blau: 57,5s, Rot: 119,5s
Spiel 97: Blau gewinnt  (Züge: 1)
  Startbewertung - Blau: 10144, Rot: -10144
  Zeit - Blau: 0,0s, Rot: 0,0s
Spiel 98: Blau gewinnt  (Züge: 1)
  Startbewertung - Blau: 10002, Rot: -10002
  Zeit - Blau: 0,0s, Rot: 0,0s
Spiel 99: Rot gewinnt  (Züge: 6)
  Startbewertung - Blau: -168, Rot: 168
  Zeit - Blau: 0,1s, Rot: 0,2s
Spiel 100: Blau gewinnt  (Züge: 7496)
  Startbewertung - Blau: 77, Rot: -77
  Zeit - Blau: 119,5s, Rot: 49,3s

=== ZUSAMMENFASSUNG ===
Blau Siege: 52 (56,5%)
Rot Siege: 40 (43,5%)
Zeitüberschreitungen: 0

Durchschnittliche Startbewertungen:
  Blau: 2180,7
  Rot: -2180,7
  Differenz (Blau-Rot): 4361,5

Durchschnittliche Spielstatistiken:
  Züge/Spiel: 937,9
  Blau Zeit: 14,6s
  Rot Zeit: 13,8s

=== GESAMTERGEBNISSE ===
94 Spiele durchgeführt

Spiel 1: Blau gewinnt  (Züge: 17)
  Startbewertung - Blau: -22, Rot: 22
  Zeit - Blau: 0,5s, Rot: 0,5s
Spiel 2: Blau gewinnt  (Züge: 29)
  Startbewertung - Blau: -92, Rot: 92
  Zeit - Blau: 0,6s, Rot: 0,5s
Spiel 3: Rot gewinnt  (Züge: 16)
  Startbewertung - Blau: -144, Rot: 144
  Zeit - Blau: 0,3s, Rot: 0,4s
Spiel 4: Blau gewinnt  (Züge: 17)
  Startbewertung - Blau: 176, Rot: -176
  Zeit - Blau: 0,9s, Rot: 0,4s
Spiel 5: Rot gewinnt  (Züge: 18)
  Startbewertung - Blau: -112, Rot: 112
  Zeit - Blau: 0,5s, Rot: 0,3s
Spiel 6: Blau gewinnt  (Züge: 4425)
  Startbewertung - Blau: -46, Rot: 46
  Zeit - Blau: 101,1s, Rot: 119,5s
Spiel 7: Blau gewinnt  (Züge: 35472)
  Startbewertung - Blau: -39, Rot: 39
  Zeit - Blau: 119,5s, Rot: 81,5s
Spiel 8: Blau gewinnt  (Züge: 29)
  Startbewertung - Blau: 36, Rot: -36
  Zeit - Blau: 1,3s, Rot: 0,9s
Spiel 9: Blau gewinnt  (Züge: 7398)
  Startbewertung - Blau: 41, Rot: -41
  Zeit - Blau: 119,5s, Rot: 108,7s
Spiel 10: Blau gewinnt  (Züge: 15)
  Startbewertung - Blau: 130, Rot: -130
  Zeit - Blau: 1,3s, Rot: 0,8s
Spiel 11: Blau gewinnt  (Züge: 21)
  Startbewertung - Blau: 183, Rot: -183
  Zeit - Blau: 0,4s, Rot: 0,2s
Spiel 12: Blau gewinnt  (Züge: 39)
  Startbewertung - Blau: 177, Rot: -177
  Zeit - Blau: 1,9s, Rot: 0,7s
Spiel 13: Blau gewinnt  (Züge: 23)
  Startbewertung - Blau: 180, Rot: -180
  Zeit - Blau: 0,6s, Rot: 0,3s
Spiel 14: Rot gewinnt  (Züge: 18)
  Startbewertung - Blau: -193, Rot: 193
  Zeit - Blau: 0,5s, Rot: 0,9s
Spiel 16: Rot gewinnt  (Züge: 28)
  Startbewertung - Blau: -118, Rot: 118
  Zeit - Blau: 0,6s, Rot: 0,9s
Spiel 17: Blau gewinnt  (Züge: 9)
  Startbewertung - Blau: -68, Rot: 68
  Zeit - Blau: 0,6s, Rot: 0,4s
Spiel 18: Blau gewinnt  (Züge: 5292)
  Startbewertung - Blau: 42, Rot: -42
  Zeit - Blau: 119,5s, Rot: 44,2s
Spiel 19: Rot gewinnt  (Züge: 38)
  Startbewertung - Blau: 2, Rot: -2
  Zeit - Blau: 6,7s, Rot: 3,0s
Spiel 20: Rot gewinnt  (Züge: 44)
  Startbewertung - Blau: 45, Rot: -45
  Zeit - Blau: 0,6s, Rot: 0,5s
Spiel 21: Blau gewinnt  (Züge: 1638)
  Startbewertung - Blau: 43, Rot: -43
  Zeit - Blau: 119,5s, Rot: 93,5s
Spiel 22: Rot gewinnt  (Züge: 10)
  Startbewertung - Blau: -29, Rot: 29
  Zeit - Blau: 1,0s, Rot: 0,6s
Spiel 23: Blau gewinnt  (Züge: 21)
  Startbewertung - Blau: 168, Rot: -168
  Zeit - Blau: 1,4s, Rot: 1,4s
Spiel 24: Blau gewinnt  (Züge: 4308)
  Startbewertung - Blau: 193, Rot: -193
  Zeit - Blau: 119,5s, Rot: 47,2s
Spiel 25: Rot gewinnt  (Züge: 16)
  Startbewertung - Blau: -78, Rot: 78
  Zeit - Blau: 1,1s, Rot: 1,6s
Spiel 26: Rot gewinnt  (Züge: 8)
  Startbewertung - Blau: 50, Rot: -50
  Zeit - Blau: 1,3s, Rot: 0,7s
Spiel 28: Blau gewinnt  (Züge: 49)
  Startbewertung - Blau: -106, Rot: 106
  Zeit - Blau: 6,3s, Rot: 4,3s
Spiel 29: Blau gewinnt  (Züge: 9)
  Startbewertung - Blau: -69, Rot: 69
  Zeit - Blau: 1,1s, Rot: 0,8s
Spiel 30: Blau gewinnt  (Züge: 27)
  Startbewertung - Blau: -3, Rot: 3
  Zeit - Blau: 0,9s, Rot: 1,3s
Spiel 31: Blau gewinnt  (Züge: 19)
  Startbewertung - Blau: 114, Rot: -114
  Zeit - Blau: 0,8s, Rot: 0,4s
Spiel 32: Blau gewinnt  (Züge: 9)
  Startbewertung - Blau: -41, Rot: 41
  Zeit - Blau: 0,4s, Rot: 0,2s
Spiel 33: Rot gewinnt  (Züge: 24)
  Startbewertung - Blau: -148, Rot: 148
  Zeit - Blau: 1,2s, Rot: 1,6s
Spiel 34: Rot gewinnt  (Züge: 34)
  Startbewertung - Blau: 169, Rot: -169
  Zeit - Blau: 2,3s, Rot: 0,9s
Spiel 36: Blau gewinnt  (Züge: 1183)
  Startbewertung - Blau: -170, Rot: 170
  Zeit - Blau: 39,5s, Rot: 119,5s
Spiel 37: Rot gewinnt  (Züge: 22)
  Startbewertung - Blau: -169, Rot: 169
  Zeit - Blau: 1,0s, Rot: 2,0s
Spiel 38: Rot gewinnt  (Züge: 32)
  Startbewertung - Blau: -15, Rot: 15
  Zeit - Blau: 2,8s, Rot: 1,7s
Spiel 39: Blau gewinnt  (Züge: 15)
  Startbewertung - Blau: 6, Rot: -6
  Zeit - Blau: 0,8s, Rot: 0,5s
Spiel 40: Blau gewinnt  (Züge: 19)
  Startbewertung - Blau: -79, Rot: 79
  Zeit - Blau: 1,5s, Rot: 1,5s
Spiel 41: Rot gewinnt  (Züge: 30)
  Startbewertung - Blau: -102, Rot: 102
  Zeit - Blau: 0,7s, Rot: 1,3s
Spiel 42: Blau gewinnt  (Züge: 1216)
  Startbewertung - Blau: 114, Rot: -114
  Zeit - Blau: 119,5s, Rot: 59,9s
Spiel 43: Rot gewinnt  (Züge: 14)
  Startbewertung - Blau: -189, Rot: 189
  Zeit - Blau: 0,8s, Rot: 1,9s
Spiel 44: Blau gewinnt  (Züge: 1756)
  Startbewertung - Blau: -104, Rot: 104
  Zeit - Blau: 119,5s, Rot: 77,3s
Spiel 45: Blau gewinnt  (Züge: 13)
  Startbewertung - Blau: -23, Rot: 23
  Zeit - Blau: 0,7s, Rot: 0,6s
Spiel 46: Blau gewinnt  (Züge: 23)
  Startbewertung - Blau: -5, Rot: 5
  Zeit - Blau: 0,9s, Rot: 0,8s
Spiel 47: Blau gewinnt  (Züge: 1725)
  Startbewertung - Blau: -102, Rot: 102
  Zeit - Blau: 33,7s, Rot: 119,5s
Spiel 48: Rot gewinnt  (Züge: 46)
  Startbewertung - Blau: -180, Rot: 180
  Zeit - Blau: 1,3s, Rot: 2,3s
Spiel 49: Blau gewinnt  (Züge: 21)
  Startbewertung - Blau: 96, Rot: -96
  Zeit - Blau: 1,7s, Rot: 1,1s
Spiel 50: Rot gewinnt  (Züge: 38)
  Startbewertung - Blau: 16, Rot: -16
  Zeit - Blau: 2,2s, Rot: 1,9s
Spiel 51: Blau gewinnt  (Züge: 4856)
  Startbewertung - Blau: -40, Rot: 40
  Zeit - Blau: 119,5s, Rot: 85,1s
Spiel 52: Rot gewinnt  (Züge: 16)
  Startbewertung - Blau: -49, Rot: 49
  Zeit - Blau: 1,1s, Rot: 2,2s
Spiel 53: Blau gewinnt  (Züge: 17)
  Startbewertung - Blau: 74, Rot: -74
  Zeit - Blau: 1,5s, Rot: 1,1s
Spiel 54: Rot gewinnt  (Züge: 20)
  Startbewertung - Blau: 61, Rot: -61
  Zeit - Blau: 2,8s, Rot: 2,1s
Spiel 55: Rot gewinnt  (Züge: 26)
  Startbewertung - Blau: -190, Rot: 190
  Zeit - Blau: 0,7s, Rot: 0,8s
Spiel 56: Blau gewinnt  (Züge: 23)
  Startbewertung - Blau: -151, Rot: 151
  Zeit - Blau: 0,7s, Rot: 0,8s
Spiel 57: Rot gewinnt  (Züge: 14)
  Startbewertung - Blau: -161, Rot: 161
  Zeit - Blau: 1,1s, Rot: 0,8s
Spiel 58: Blau gewinnt  (Züge: 35)
  Startbewertung - Blau: -7, Rot: 7
  Zeit - Blau: 2,2s, Rot: 1,3s
Spiel 59: Rot gewinnt  (Züge: 26)
  Startbewertung - Blau: 72, Rot: -72
  Zeit - Blau: 1,3s, Rot: 0,7s
Spiel 60: Rot gewinnt  (Züge: 28)
  Startbewertung - Blau: -50, Rot: 50
  Zeit - Blau: 1,8s, Rot: 3,3s
Spiel 61: Rot gewinnt  (Züge: 32)
  Startbewertung - Blau: -154, Rot: 154
  Zeit - Blau: 0,5s, Rot: 1,0s
Spiel 62: Blau gewinnt  (Züge: 11796)
  Startbewertung - Blau: -68, Rot: 68
  Zeit - Blau: 119,5s, Rot: 79,7s
Spiel 63: Blau gewinnt  (Züge: 27)
  Startbewertung - Blau: -81, Rot: 81
  Zeit - Blau: 1,6s, Rot: 1,5s
Spiel 64: Blau gewinnt  (Züge: 13)
  Startbewertung - Blau: 82, Rot: -82
  Zeit - Blau: 1,0s, Rot: 0,3s
Spiel 66: Rot gewinnt  (Züge: 24)
  Startbewertung - Blau: -138, Rot: 138
  Zeit - Blau: 1,6s, Rot: 2,4s
Spiel 67: Blau gewinnt  (Züge: 2132)
  Startbewertung - Blau: 26, Rot: -26
  Zeit - Blau: 119,5s, Rot: 56,1s
Spiel 68: Blau gewinnt  (Züge: 17)
  Startbewertung - Blau: 191, Rot: -191
  Zeit - Blau: 1,1s, Rot: 0,5s
Spiel 69: Blau gewinnt  (Züge: 5745)
  Startbewertung - Blau: -91, Rot: 91
  Zeit - Blau: 60,4s, Rot: 119,5s
Spiel 70: Rot gewinnt  (Züge: 14)
  Startbewertung - Blau: -83, Rot: 83
  Zeit - Blau: 1,0s, Rot: 0,9s
Spiel 71: Blau gewinnt  (Züge: 45)
  Startbewertung - Blau: 43, Rot: -43
  Zeit - Blau: 1,5s, Rot: 0,7s
Spiel 72: Blau gewinnt  (Züge: 12147)
  Startbewertung - Blau: -96, Rot: 96
  Zeit - Blau: 63,0s, Rot: 119,5s
Spiel 73: Blau gewinnt  (Züge: 19)
  Startbewertung - Blau: 146, Rot: -146
  Zeit - Blau: 1,1s, Rot: 0,8s
Spiel 74: Rot gewinnt  (Züge: 22)
  Startbewertung - Blau: 60, Rot: -60
  Zeit - Blau: 1,3s, Rot: 1,3s
Spiel 75: Blau gewinnt  (Züge: 5442)
  Startbewertung - Blau: 99, Rot: -99
  Zeit - Blau: 119,5s, Rot: 38,6s
Spiel 76: Blau gewinnt  (Züge: 25)
  Startbewertung - Blau: -138, Rot: 138
  Zeit - Blau: 0,9s, Rot: 1,7s
Spiel 77: Blau gewinnt  (Züge: 9)
  Startbewertung - Blau: 33, Rot: -33
  Zeit - Blau: 0,3s, Rot: 0,3s
Spiel 78: Rot gewinnt  (Züge: 5140)
  Startbewertung - Blau: 189, Rot: -189
  Zeit - Blau: 119,5s, Rot: 24,6s
Spiel 80: Blau gewinnt  (Züge: 15)
  Startbewertung - Blau: 51, Rot: -51
  Zeit - Blau: 0,4s, Rot: 0,3s
Spiel 81: Blau gewinnt  (Züge: 36668)
  Startbewertung - Blau: 113, Rot: -113
  Zeit - Blau: 119,5s, Rot: 93,9s
Spiel 82: Rot gewinnt  (Züge: 18)
  Startbewertung - Blau: -25, Rot: 25
  Zeit - Blau: 0,9s, Rot: 0,7s
Spiel 83: Blau gewinnt  (Züge: 4986)
  Startbewertung - Blau: 192, Rot: -192
  Zeit - Blau: 119,5s, Rot: 25,9s
Spiel 84: Blau gewinnt  (Züge: 17)
  Startbewertung - Blau: 125, Rot: -125
  Zeit - Blau: 1,9s, Rot: 0,7s
Spiel 85: Rot gewinnt  (Züge: 24)
  Startbewertung - Blau: -9, Rot: 9
  Zeit - Blau: 1,9s, Rot: 2,1s
Spiel 86: Rot gewinnt  (Züge: 18)
  Startbewertung - Blau: -60, Rot: 60
  Zeit - Blau: 2,1s, Rot: 1,6s
Spiel 87: Blau gewinnt  (Züge: 17523)
  Startbewertung - Blau: 60, Rot: -60
  Zeit - Blau: 87,6s, Rot: 119,5s
Spiel 88: Rot gewinnt  (Züge: 22)
  Startbewertung - Blau: -176, Rot: 176
  Zeit - Blau: 0,3s, Rot: 0,7s
Spiel 89: Blau gewinnt  (Züge: 33)
  Startbewertung - Blau: 192, Rot: -192
  Zeit - Blau: 1,2s, Rot: 0,2s
Spiel 90: Blau gewinnt  (Züge: 37)
  Startbewertung - Blau: 112, Rot: -112
  Zeit - Blau: 0,5s, Rot: 0,1s
Spiel 91: Rot gewinnt  (Züge: 20)
  Startbewertung - Blau: -84, Rot: 84
  Zeit - Blau: 0,4s, Rot: 0,5s
Spiel 92: Blau gewinnt  (Züge: 17)
  Startbewertung - Blau: 0, Rot: 0
  Zeit - Blau: 1,0s, Rot: 1,1s
Spiel 93: Blau gewinnt  (Züge: 31)
  Startbewertung - Blau: 15, Rot: -15
  Zeit - Blau: 3,6s, Rot: 1,5s
Spiel 94: Blau gewinnt  (Züge: 25)
  Startbewertung - Blau: -8, Rot: 8
  Zeit - Blau: 2,8s, Rot: 2,3s
Spiel 95: Rot gewinnt  (Züge: 37)
  Startbewertung - Blau: 167, Rot: -167
  Zeit - Blau: 1,6s, Rot: 0,7s
Spiel 96: Rot gewinnt  (Züge: 8)
  Startbewertung - Blau: 30, Rot: -30
  Zeit - Blau: 0,7s, Rot: 0,6s
Spiel 97: Blau gewinnt  (Züge: 21)
  Startbewertung - Blau: 53, Rot: -53
  Zeit - Blau: 1,1s, Rot: 0,7s
Spiel 98: Rot gewinnt  (Züge: 24)
  Startbewertung - Blau: 34, Rot: -34
  Zeit - Blau: 0,8s, Rot: 1,0s
Spiel 100: Rot gewinnt  (Züge: 18)
  Startbewertung - Blau: -57, Rot: 57
  Zeit - Blau: 0,4s, Rot: 0,6s

=== ZUSAMMENFASSUNG ===
Blau Siege: 57 (60,6%)
Rot Siege: 37 (39,4%)
Zeitüberschreitungen: 0

Durchschnittliche Startbewertungen:
  Blau: -1,7
  Rot: 1,7
  Differenz (Blau-Rot): -3,4

Durchschnittliche Spielstatistiken:
  Züge/Spiel: 1835,6
  Blau Zeit: 22,9s
  Rot Zeit: 18,2s

 */