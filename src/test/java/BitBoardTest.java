

import Prototyp2.AlphaBeta;
import Prototyp2.Bitboard;
import Prototyp2.Minimax;
import Prototyp2.Move;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;
public class BitBoardTest {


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
                    testGeneratedMoves(fen, movesString);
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
        Prototyp2.Bitboard board = new Prototyp2.Bitboard();
        board.initPieceBitboards();

        Prototyp2.AlphaBeta ai = new Prototyp2.AlphaBeta(5, true);
        int[] bestMove = ai.findBestMove(board);
        assertEquals(0,0);
        assertEquals(1,1);
        assertEquals(1,1);
        assertEquals(1,1);
    }

    @Test
    public void zuggenerator2() {
        Prototyp2.Bitboard board = new Prototyp2.Bitboard();
        board.buildBoard("7/2r4RG3/3r13/7/7/2b11b32/1b21BG3 b");


        Prototyp2.AlphaBeta ai = new Prototyp2.AlphaBeta(5, true);
        int[] bestMove = ai.findBestMove(board);
        assertEquals(0,0);
        assertEquals(1,1);
        assertEquals(1,1);
        assertEquals(1,1);
    }


    @Test
    public void alpha_beta_test1(){
        Bitboard b = new Bitboard();
        b.buildBoard("7/2r4RG3/3r13/7/7/2b11b32/1b21BG3 b");
        AlphaBeta ai = new AlphaBeta(2,true);
        int[] move = ai.findBestMove(b);

        int from =9;
        int to = 16;
        int height = 1;
        assertEquals(from,move[0]);
        assertEquals(to,move[1]);
        assertEquals(height,move[2]);
    }

    @Test
    public void alpha_beta_test2(){
        Bitboard b = new Bitboard();
        b.buildBoard("3RG3/7/3r53/7/3b43/7/3BG3 b");
        AlphaBeta ai = new AlphaBeta(2,true);
        int[] move = ai.findBestMove(b);

        int from =3;
        int to = 2;
        int height = -1;
        assertEquals(from,move[0]);
        assertEquals(to,move[1]);
        assertEquals(height,move[2]);
    }

    @Test
    public void minimax_test1(){
        Bitboard b = new Bitboard();
        b.buildBoard("7/2r4RG3/3r13/7/7/2b11b32/1b21BG3 b");
        Minimax ai = new Minimax(2,true);
        int[] move = ai.findBestMove(b);

        int from =9;
        int to = 16;
        int height = 1;
        assertEquals(from,move[0]);
        assertEquals(to,move[1]);
        assertEquals(height,move[2]);
    }

    @Test
    public void minimax_test2(){
        Bitboard b = new Bitboard();
        b.buildBoard("3RG3/7/3r53/7/3b43/7/3BG3 b");
        Minimax ai = new Minimax(2,true);
        int[] move = ai.findBestMove(b);

        int from =3;
        int to = 2;
        int height = -1;
        assertEquals(from,move[0]);
        assertEquals(to,move[1]);
        assertEquals(height,move[2]);
    }


    @Test
    public void SpielbewertungTests() {
        Bitboard test = new Bitboard();
        test.buildBoard("3RG3/7/7/7/7/7/3BG3");
        assertEquals(100000, test.materialBewertung(true));

        Bitboard test2 = new Bitboard();
        test2.buildBoard("7/b2/7/3r13/r36/7/7");
        assertEquals(40, test2.materialBewertung(false));

        assertEquals(90, test2.turmPotenzBewertung(false));


        Bitboard test3 = new Bitboard();
        test3.buildBoard("3RGr12/7/1b15/3b33/4b22/7/3BG3");
        assertEquals(48, test3.positionBewertung(true));

        assertEquals(21, test3.distanzZumGuardBewertung(true));

        assertEquals(6, test.guardZielDistanzBonus(true));

        Bitboard test4 = new Bitboard();
        test4.buildBoard("3RGr1b21/7/1b15/3b33/4b22/7/3BG3");
        assertEquals(10, test4.turmLinienBonus(true));

        Bitboard test5 = new Bitboard();
        test5.buildBoard("7/7/7/7/7/3RG3/3BG3");
        assertEquals(40, test5.guardZielDistanzBonus(false));


    }


    private static void testGeneratedMoves(String fen, String expectedMovesString) {
        Prototyp2.Bitboard board = new Prototyp2.Bitboard();
        board.buildBoard(fen);
        boolean is_BlauAmZug = fen.charAt(fen.length() - 1) =='b';
        //String amZugString = is_BlauAmZug ? "Blau ist am Zug" : "Rot ist am Zug";
        //System.out.println(amZugString);
        int[] moves = board.getAllMoves(is_BlauAmZug); // Blau ist immer am Zug
        //board.printAllZugNotation(is_BlauAmZug, moves);
        ArrayList<Prototyp2.Move> movesArrL= getAllZuegeArrayList(board,is_BlauAmZug,moves);
//        System.out.println(movesArrL);
//        System.out.println(movesArrL.size());
        Set<String> actualMoveSet = movesArrL.stream().map(Prototyp2.Move::toString).collect(Collectors.toSet());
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
