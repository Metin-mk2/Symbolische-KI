import Prototyp1.AlphaBeta;
import Prototyp1.Bitboard;
import Prototyp1.Move;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import org.junit.jupiter.api.Test;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.fail;
public class BitBoardTest {

    @Test
    public void gruppeA() {
        testGeneratedMoves1(
                "7/2r4RG3/3r13/7/7/2b11b32/1b21BG3 b",
                "B1-B2-1, B1-B3-2, B1-C1-1, B1-A1-1, D1-D2, D1-E1, D1-C1, C2-C3-1, C2-C1-1, C2-D2-1, C2-B2-1, E2-E3-1, E2-E4-2, E2-E5-3, E2-E1-1, E2-F2-1, E2-G2-2, E2-D2-1,E2-C2-2"
        );

        testGeneratedMoves1(
                "1r1b3RGr12/3r13/3r13/7/3r21b21/3b13/3BG3 b",
                "D1-C1, D1-E1, D2-C2-1, D2-E2-1, F3-E3-1, F3-D3-2, F3-F2-1, F3-F1-2, F3-G3-1, F3-F4-1, F3-F5-2, C7-B7-1,C7-D7-1, C7-C6-1, C7-C5-2, C7-C4-3"
        );

        testGeneratedMoves2(
                "7/2r4RG3/3r13/7/7/2b11b32/1b21BG3 b",
                "B1-B2-1, B1-B3-2, B1-C1-1, B1-A1-1, D1-D2, D1-E1, D1-C1, C2-C3-1, C2-C1-1, C2-D2-1, C2-B2-1, E2-E3-1, E2-E4-2, E2-E5-3, E2-E1-1, E2-F2-1, E2-G2-2, E2-D2-1,E2-C2-2"
        );

        testGeneratedMoves2(
                "1r1b3RGr12/3r13/3r13/7/3r21b21/3b13/3BG3 b",
                "D1-C1, D1-E1, D2-C2-1, D2-E2-1, F3-E3-1, F3-D3-2, F3-F2-1, F3-F1-2, F3-G3-1, F3-F4-1, F3-F5-2, C7-B7-1,C7-D7-1, C7-C6-1, C7-C5-2, C7-C4-3"
        );

        testGeneratedMoves3(
                "7/2r4RG3/3r13/7/7/2b11b32/1b21BG3 b",
                "B1-B2-1, B1-B3-2, B1-C1-1, B1-A1-1, D1-D2, D1-E1, D1-C1, C2-C3-1, C2-C1-1, C2-D2-1, C2-B2-1, E2-E3-1, E2-E4-2, E2-E5-3, E2-E1-1, E2-F2-1, E2-G2-2, E2-D2-1,E2-C2-2"
        );

        testGeneratedMoves3(
                "1r1b3RGr12/3r13/3r13/7/3r21b21/3b13/3BG3 b",
                "D1-C1, D1-E1, D2-C2-1, D2-E2-1, F3-E3-1, F3-D3-2, F3-F2-1, F3-F1-2, F3-G3-1, F3-F4-1, F3-F5-2, C7-B7-1,C7-D7-1, C7-C6-1, C7-C5-2, C7-C4-3"
        );


    }


    @Test
    public void gruppeM() {
        testGeneratedMoves1(
                "7/7/7/7/3b13/2b6RG3/3BGr72 r",
                "D2-C2, D2-D1, D2-D3, D2-E2, E1-D1-1, E1-E2-1, E1-E3-2, E1-E4-3, E1-E5-4, E1-E6-5, E1-E7-6, E1-F1-1, E1-G1-2 ");

        testGeneratedMoves1(
                "1r1b3RGr12/3r13/3r13/7/3r21b21/3b13/3BG3 b",
                "D1-C1, D1-E1, D2-C2-1, D2-E2-1, F3-E3-1, F3-D3-2, F3-F2-1, F3-F1-2, F3-G3-1, F3-F4-1, F3-F5-2, C7-B7-1,C7-D7-1, C7-C6-1, C7-C5-2, C7-C4-3");
        testGeneratedMoves2(
                "7/7/7/7/3b13/2b6RG3/3BGr72 r",
                "D2-C2, D2-D1, D2-D3, D2-E2, E1-D1-1, E1-E2-1, E1-E3-2, E1-E4-3, E1-E5-4, E1-E6-5, E1-E7-6, E1-F1-1, E1-G1-2 ");

        testGeneratedMoves2(
                "1r1b3RGr12/3r13/3r13/7/3r21b21/3b13/3BG3 b",
                "D1-C1, D1-E1, D2-C2-1, D2-E2-1, F3-E3-1, F3-D3-2, F3-F2-1, F3-F1-2, F3-G3-1, F3-F4-1, F3-F5-2, C7-B7-1,C7-D7-1, C7-C6-1, C7-C5-2, C7-C4-3");


        testGeneratedMoves3(
                "7/7/7/7/3b13/2b6RG3/3BGr72 r",
                "D2-C2, D2-D1, D2-D3, D2-E2, E1-D1-1, E1-E2-1, E1-E3-2, E1-E4-3, E1-E5-4, E1-E6-5, E1-E7-6, E1-F1-1, E1-G1-2 ");

        testGeneratedMoves3(
                "1r1b3RGr12/3r13/3r13/7/3r21b21/3b13/3BG3 b",
                "D1-C1, D1-E1, D2-C2-1, D2-E2-1, F3-E3-1, F3-D3-2, F3-F2-1, F3-F1-2, F3-G3-1, F3-F4-1, F3-F5-2, C7-B7-1,C7-D7-1, C7-C6-1, C7-C5-2, C7-C4-3");


    }


    @Test
    public void gruppeS() {
        testGeneratedMoves1(
                "7/1BG5/7/3r73/7/5RG1/7 r",
                "D4-A4-3, D4-B4-2, D4-C4-1, D4-D1-3, D4-D2-2, D4-D3-1, D4-D5-1, D4-D6-2, D4-D7-3, D4-E4-1, D4-F4-2, D4-G4-3, F2-E2, F2-F1, F2-F3, F2-G2");

        testGeneratedMoves1(
                "7/1BG5/3b13/2b1r7b12/3b13/5RG1/7 r",
                "D4-C4-1, D4-D3-1, D4-D5-1, D4-E4-1, F2-E2, F2-F1, F2-F3, F2-G2");

        testGeneratedMoves2(
                "7/1BG5/7/3r73/7/5RG1/7 r",
                "D4-A4-3, D4-B4-2, D4-C4-1, D4-D1-3, D4-D2-2, D4-D3-1, D4-D5-1, D4-D6-2, D4-D7-3, D4-E4-1, D4-F4-2, D4-G4-3, F2-E2, F2-F1, F2-F3, F2-G2");

        testGeneratedMoves2(
                "7/1BG5/3b13/2b1r7b12/3b13/5RG1/7 r",
                "D4-C4-1, D4-D3-1, D4-D5-1, D4-E4-1, F2-E2, F2-F1, F2-F3, F2-G2");


        testGeneratedMoves3(
                "7/1BG5/7/3r73/7/5RG1/7 r",
                "D4-A4-3, D4-B4-2, D4-C4-1, D4-D1-3, D4-D2-2, D4-D3-1, D4-D5-1, D4-D6-2, D4-D7-3, D4-E4-1, D4-F4-2, D4-G4-3, F2-E2, F2-F1, F2-F3, F2-G2");

        testGeneratedMoves3(
                "7/1BG5/3b13/2b1r7b12/3b13/5RG1/7 r",
                "D4-C4-1, D4-D3-1, D4-D5-1, D4-E4-1, F2-E2, F2-F1, F2-F3, F2-G2");



    }

    @Test
    public void gruppeQ() {
        testGeneratedMoves1(
                "3RG3/2r11r12/1r21r11r21/7/3b33/2b11b12/1b21BG3 b",
                "B1-C1-1/B1-A1-1/B1-B2-1/B1-B3-2/C2-C1-1/C2-D2-1/C2-B2-1/C2-C3-1/E2-E1-1/E2-F2-1/E2-D2-1/E2-E3-1/D3-D2-1/D3-E3-1/D3-D4-1/D3-C3-1/D3-F3-2/D3-G3-3/D3-D5-2/D3-B3-2/D3-A3-3/D1-E1/D1-C1/D1-D2");

        testGeneratedMoves1(
                "3RG3/4r12/3r43/7/3b33/3b23/3BG3 r",
                "D7-C7/D7-D6/D7-E7/E6-E7-1/E6-D6-1/E6-E5-1/E6-F6-1/D5-D6-1/D5-C5-1/D5-B5-2/D5-A5-3/D5-D4-1/D5-E5-1/D5-F5-2/D5-G5-3");

        testGeneratedMoves2(
                "3RG3/2r11r12/1r21r11r21/7/3b33/2b11b12/1b21BG3 b",
                "B1-C1-1/B1-A1-1/B1-B2-1/B1-B3-2/C2-C1-1/C2-D2-1/C2-B2-1/C2-C3-1/E2-E1-1/E2-F2-1/E2-D2-1/E2-E3-1/D3-D2-1/D3-E3-1/D3-D4-1/D3-C3-1/D3-F3-2/D3-G3-3/D3-D5-2/D3-B3-2/D3-A3-3/D1-E1/D1-C1/D1-D2");

        testGeneratedMoves2(
                "3RG3/4r12/3r43/7/3b33/3b23/3BG3 r",
                "D7-C7/D7-D6/D7-E7/E6-E7-1/E6-D6-1/E6-E5-1/E6-F6-1/D5-D6-1/D5-C5-1/D5-B5-2/D5-A5-3/D5-D4-1/D5-E5-1/D5-F5-2/D5-G5-3");



        testGeneratedMoves3(
                "3RG3/2r11r12/1r21r11r21/7/3b33/2b11b12/1b21BG3 b",
                "B1-C1-1/B1-A1-1/B1-B2-1/B1-B3-2/C2-C1-1/C2-D2-1/C2-B2-1/C2-C3-1/E2-E1-1/E2-F2-1/E2-D2-1/E2-E3-1/D3-D2-1/D3-E3-1/D3-D4-1/D3-C3-1/D3-F3-2/D3-G3-3/D3-D5-2/D3-B3-2/D3-A3-3/D1-E1/D1-C1/D1-D2");

        testGeneratedMoves3(
                "3RG3/4r12/3r43/7/3b33/3b23/3BG3 r",
                "D7-C7/D7-D6/D7-E7/E6-E7-1/E6-D6-1/E6-E5-1/E6-F6-1/D5-D6-1/D5-C5-1/D5-B5-2/D5-A5-3/D5-D4-1/D5-E5-1/D5-F5-2/D5-G5-3");



    }
//src/main/java/Prototyp2/test_daten.xlsx
    @Test
    public void testFromExcel() {
        try (InputStream inp = new FileInputStream("src/main/java/Prototyp2/test_daten.xlsx")) {
            Workbook workbook = WorkbookFactory.create(inp);
            Sheet sheet = workbook.getSheetAt(0);
            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue;  // Kopfzeile überspringen

                Cell fenCell = row.getCell(3, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                Cell movesCell = row.getCell(5, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                if (fenCell == null || movesCell == null) continue;

                String fen = fenCell.getStringCellValue().trim();
                String movesString = movesCell.getStringCellValue().trim();

                // Board initialisieren
                Prototyp2.Bitboard board = new Prototyp2.Bitboard();
                board.buildBoard(fen);

                // Test und im Fehlerfall Board ausgeben
                try {
                    testGeneratedMoves2(fen, movesString);
                } catch (AssertionError e) {
                    System.out.println("Fehler bei FEN: " + fen);
                    board.printBoard();
                    throw e;
                }
            }
        } catch (IOException e) {
            fail("Fehler beim Lesen der Excel-Datei: " + e.getMessage());
        } catch (Exception e) {
            fail("Unerwarteter Fehler: " + e.toString());
        }
    }

    @Test
    public void zuggenerator1() {
        Bitboard board = new Bitboard();
        board.initPieceBitboards();

        AlphaBeta ai = new AlphaBeta(5, true);
        Move bestMove = ai.findBestMove(board);
        Move  expected= new Move(false,11,18,1);
        Assertions.assertEquals(expected.from, bestMove.from);
        Assertions.assertEquals(expected.to, bestMove.to);
        Assertions.assertEquals(expected.moved, bestMove.moved);
        Assertions.assertEquals(expected.is_Guard, bestMove.is_Guard);
    }

    @Test
    public void zuggenerator2() {
        Bitboard board = new Bitboard();
        board.buildBoard("7/2r4RG3/3r13/7/7/2b11b32/1b21BG3 b");

        AlphaBeta ai = new AlphaBeta(2, true);
        Move bestMove = ai.findBestMove(board);
        Move  expected= new Move(false,11,32,3);
        Assertions.assertEquals(expected.from, bestMove.from);
        Assertions.assertEquals(expected.to, bestMove.to);
        Assertions.assertEquals(expected.moved, bestMove.moved);
        Assertions.assertEquals(expected.is_Guard, bestMove.is_Guard);
    }

    private static void testGeneratedMoves1(String fen, String expectedMovesString) {
        Bitboard board = new Bitboard();
        board.buildBoard(fen);
        boolean is_BlauAmZug = fen.charAt(fen.length() - 1) =='b';

        List<Move> moves = board.getAllMoves(is_BlauAmZug); // Blau ist immer am Zug
        Set<String> actualMoveSet = moves.stream().map(Move::toString).collect(Collectors.toSet());
        Set<String> expectedMoveSet = parseMovesToSet(expectedMovesString);

        if (!expectedMoveSet.equals(actualMoveSet)) {
            board.printBoard(); // Optional

            Set<String> missing = new HashSet<>(expectedMoveSet);
            missing.removeAll(actualMoveSet);

            Set<String> unexpected = new HashSet<>(actualMoveSet);
            unexpected.removeAll(expectedMoveSet);

            StringBuilder errorMessage = new StringBuilder("Fehler im Move-Set:\n");
            if (!missing.isEmpty()) {
                errorMessage.append("Fehlende Moves: ").append(missing).append("\n");
            }
            if (!unexpected.isEmpty()) {
                errorMessage.append("Unerwartete Moves: ").append(unexpected).append("\n");
            }
            fail(errorMessage.toString());
        }
        board.printBoard();
        System.out.println(actualMoveSet);
    }

    private static void testGeneratedMoves2(String fen, String expectedMovesString) {
        Prototyp2.Bitboard board = new Prototyp2.Bitboard();
        board.buildBoard(fen);
        boolean is_BlauAmZug = fen.charAt(fen.length() - 1) =='b';
        //String amZugString = is_BlauAmZug ? "Blau ist am Zug" : "Rot ist am Zug";
        //System.out.println(amZugString);
        int[] moves = board.getAllMoves2(is_BlauAmZug); // Blau ist immer am Zug
        //board.printAllZugNotation(is_BlauAmZug, moves);
        ArrayList<Move> movesArrL= getAllZuegeArrayList(board,is_BlauAmZug,moves);
//        System.out.println(movesArrL);
//        System.out.println(movesArrL.size());
        Set<String> actualMoveSet = movesArrL.stream().map(Move::toString).collect(Collectors.toSet());
        Set<String> expectedMoveSet = parseMovesToSet(expectedMovesString);

        if (!expectedMoveSet.equals(actualMoveSet)) {
            board.printBoard(); // Optional

            Set<String> missing = new HashSet<>(expectedMoveSet);
            missing.removeAll(actualMoveSet);

            Set<String> unexpected = new HashSet<>(actualMoveSet);
            unexpected.removeAll(expectedMoveSet);

            StringBuilder errorMessage = new StringBuilder("Fehler im Move-Set:\n");
            if (!missing.isEmpty()) {
                errorMessage.append("Fehlende Moves: ").append(missing).append("\n");
            }
            if (!unexpected.isEmpty()) {
                errorMessage.append("Unerwartete Moves: ").append(unexpected).append("\n");
            }
            fail(errorMessage.toString());
        }
    }

    private static void testGeneratedMoves3(String fen, String expectedMovesString) {
        Prototyp3.Bitboard board = new Prototyp3.Bitboard();
        board.buildBoard(fen);
        boolean is_BlauAmZug = fen.charAt(fen.length() - 1) =='b';
        String amZugString = is_BlauAmZug ? "Blau ist am Zug" : "Rot ist am Zug";
        System.out.println(amZugString);
        int[][] moves = board.getAllMoves3(is_BlauAmZug); // Blau ist immer am Zug
        ArrayList<Move> movesArrL= getAllZuegeArrayList3(board,is_BlauAmZug,moves);
        System.out.println(movesArrL);
        System.out.println(movesArrL.size());
        Set<String> actualMoveSet = movesArrL.stream().map(Move::toString).collect(Collectors.toSet());
        Set<String> expectedMoveSet = parseMovesToSet(expectedMovesString);

        if (!expectedMoveSet.equals(actualMoveSet)) {
            board.printBoard(); // Optional

            Set<String> missing = new HashSet<>(expectedMoveSet);
            missing.removeAll(actualMoveSet);

            Set<String> unexpected = new HashSet<>(actualMoveSet);
            unexpected.removeAll(expectedMoveSet);

            StringBuilder errorMessage = new StringBuilder("Fehler im Move-Set:\n");
            if (!missing.isEmpty()) {
                errorMessage.append("Fehlende Moves: ").append(missing).append("\n");
            }
            if (!unexpected.isEmpty()) {
                errorMessage.append("Unerwartete Moves: ").append(unexpected).append("\n");
            }
            fail(errorMessage.toString());
        }
    }



    private static Set<String> parseMovesToSet(String moves) {
        return Arrays.stream(moves.replace(" ", "").split("[,/]+")) // Trenne sowohl bei ',' als auch '/'
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
    }


    public static int getHeightAmZiel(int from, int to) {
        int heightAmZiel;
        if (from/7==to/7){
            if (from-to<0){
                heightAmZiel = to-from;
            }else {
                heightAmZiel = from-to;
            }
        }else {
            if (from - to < 0) {
                heightAmZiel = (to - from) / 7;
            } else {
                heightAmZiel = (from - to) / 7;
            }
        }
        return heightAmZiel;
    }


    public static ArrayList<Move> getAllZuegeArrayList3(Prototyp3.Bitboard board, boolean blau, int[][] allMoves) {
        ArrayList<Move> moves = new ArrayList<>();


        for (int i = 0; i < allMoves.length; i++) {
            if (allMoves[i][0] == -1) continue;

            //Guard
            if (allMoves[i][2] == 0){
                int from = allMoves[i][0];
                int to = allMoves[i][1];
                moves.add(new Move(true,from,to,0));
            }else {
                int from = allMoves[i][0];
                int to = allMoves[i][1];
                int heightAmZiel = allMoves[i][2];
                moves.add(new Move(false,from,to,heightAmZiel));
            }

        }

        System.out.println(moves);
        return moves;
    }


    public static ArrayList<Move> getAllZuegeArrayList(Prototyp2.Bitboard board, boolean blau, int[] allMoves) {
        int size = 0;
        int guardIndex = blau ? 0 : 8;     // BG = 0, RG = 8
        int baseIndex = blau ? 1 : 9;      // Startindex für Tower-Figuren
        ArrayList<Move> moves = new ArrayList<>();


        for (int i = 0; i < allMoves.length; i++) {
            if (allMoves[i] == -1) continue;

            if (i < 4) {
                // Guard-Züge
                moves.add(new Move(true,board.positions[guardIndex],allMoves[i],0));
            } else {
                // Tower-Züge
                int figIndex = baseIndex + (i - 4) / 12;
                int from = board.positions[figIndex];
                int to =allMoves[i];
                int moved = getHeightAmZiel(from,to);
                moves.add(new Move(false,from,to,moved));

            }
            size++;
        }

        return moves;
    }
}
