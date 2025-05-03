package Prototyp3;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Scanner;
import java.util.Set;

public class Bitboard {


//Blau werden im ersten und rot im zweiten Array gespeichert
//Index 0 Guards und dann aufsteigend die Tower

    public static final int BG=0,B1=1,B2=2,B3=3,B4=4,B5=5,B6=6,B7=7;
    public static final int RG=8,R1=9,R2=10,R3=11,R4=12,R5=13,R6=14,R7=15;

    // Blau(0-7) Rot(8-15)
    public final long[] bitboard = new long[16];
    public final int[] positions = new int[16];

    public long occB;// Blaue Figuren
    public long occR;     // Rote Figuren
    public long occAll;// Alle Figuren

    public boolean blauAmZug=true;
    public boolean blueWon;
    public boolean gameOver = false;

    public int blueGuardPos;
    public int redGuardPos;
    int validMovesCounter =0;


    private static final int[] POSITION_WEIGHTS = {
            1,1,1,1,1,1,1,
            1,3,3,3,3,3,1,
            1,3,5,5,5,3,1,
            1,3,5,7,5,3,1,
            1,3,5,5,5,3,1,
            1,3,3,3,3,3,1,
            1,1,1,1,1,1,1
    };




    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////                              Hilfsfunktionen                                          ////////////
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////


    /** erzeugt einen 64-Bit-Wert, in dem genau das Bit an Position i gesetzt ist (und alle anderen Bits 0 sind). */
    private long bit(int i) {
        return 1L << i;
    }

    /** Prüft, ob im long-Wert an Bit-Position pos eine 1 steht. */
    public boolean isBit1AtPosition(long i, int pos) {
        return ((i >>> pos) & 1L) != 0L;
    }

    /** setzt ein Bit auf 1 bei einer Position */
    public void setPieceAt(int piece, int pos) {
        // Bit setzen:
        bitboard[piece] |= (1L << pos);

        updateOccupancies();
        updatePositions();
    }

    /** setzt ein Bit auf 0 bei einer Position */
    public void clearPieceAt(int piece, int pos) {
        long mask = ~(1L << pos);
        bitboard[piece] &= mask;
        updateOccupancies();
        updatePositions();
    }

    /** Prüft, ob am Feld 'pos' ein eigener Turm steht. */
    private boolean isSameColorTowerAt(boolean blau, int pos) {
        for (int h = 1; h <= 7; h++) {
            int idx = blau ? (B1 + (h - 1)) : (R1 + (h - 1));
            if (((bitboard[idx] >>> pos) & 1) != 0) return true;
        }
        return false;
    }

    /** Hilft: liefert true, wenn auf 'sq' eine eigene Figur steht. */
    private boolean isSameColorAt(boolean blau, int sq) {
        return blau ? isBluePiece(sq) : isRedPiece(sq);
    }

    /** Hilft: liefert true, wenn auf 'sq' eine Gegnerfigur steht. */
    private boolean isOpponentAt(boolean blau, int sq) {
        return blau ? isRedPiece(sq) : isBluePiece(sq);
    }

    /** Liest die Turmhöhe der eigenen Farbe an Feld sq, oder 0 sonst. */
    private int getTowerHeightAt(boolean blau, int sq) {
        int start = blau ? B1 : R1;
        for (int h=1; h<=7; h++) {
            if ((bitboard[start+(h-1)] & (1L<<sq)) != 0) return h;
        }
        return 0;
    }

    /** Prüft, ob auf einem Feld ein Guard beliebiger Farbe ist*/
    private boolean isGuardAt(boolean blau, int idx) {
        int guardIdx = blau ? BG : RG;
        return ((bitboard[guardIdx] >>> idx) & 1) != 0;
    }

    /** Prüft, ob auf einem Feld eine blaue Figur steht. */
    public boolean isBluePiece(int pos) {
        return ((occB >>> pos) & 1) != 0;
    }

    /** Prüft, ob auf einem Feld eine rote Figur steht. */
    public boolean isRedPiece(int pos) {
        return ((occR >>> pos) & 1) != 0;
    }

    /**Prüft, ob ein Feld leer ist*/
    public boolean isCellEmpty(int pos) {
        return ((occAll>>> pos) & 1L) == 0L;
    }

    public int getPieceAt(boolean blau, int pos) {
        int guardIndex = blau ? BG : RG;
        if (((bitboard[guardIndex] >>> pos) & 1L) != 0) {
            return guardIndex;
        }

        int start = blau ? B1 : R1;
        for (int h = 1; h <= 7; h++) {
            int idx = start + (h - 1); // B1 + 0 bis B1 + 6 oder R1 + 0 bis R1 + 6
            if (((bitboard[idx] >>> pos) & 1L) != 0) {
                return idx;
            }
        }

        return -1; // Keine Figur der Farbe an der Position
    }

    public int getBlueGuard() {
        long bg = bitboard[BG];
        return Long.numberOfTrailingZeros(bg);
    }

    public int getRedGuard() {
        long rg = bitboard[RG];
        return Long.numberOfTrailingZeros(rg);
    }




    public static void printArrsInt(int[] arr, String text) {
        System.out.println(text);
        for (int i = 0; i < arr.length; i++) {
            System.out.print(arr[i] + " ");
        }
        System.out.println();
    }
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////                          Update & Startaufstellung                                    ////////////
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////


    /** Updated nach jedem Spielzug alle Bitboards und Spielstände*/
    public void updateOccupancies() {
        occB = 0L;
        occR = 0L;
        // Blaue Figuren
        for (int i = BG; i <= B7; i++) {
            occB |= bitboard[i];
        }
        // Rote Figuren
        for (int i = RG; i <= R7; i++) {
            occR |= bitboard[i];
        }
        if (bitboard[BG] == 0L) {
            blueWon = false;
            gameOver = true;
        }

        if (bitboard[RG] == 0L) {
            blueWon = true;
            gameOver = true;
        }


        // Alle Figuren
        occAll = occB | occR;
    }


    public void updatePositions() {

        // 1) Manual fill mit -1
        for (int i = 0; i < positions.length; i++) {
            positions[i] = -1;
        }

        // 2) Blauer Guard (Index 0)
        long bb = bitboard[BG];
        if (bb != 0L) {
            positions[0] = Long.numberOfTrailingZeros(bb);
        }

        // 3) Blaue Türme (B1…B7 → pos[1…7])
        int writeIdx = 1;
        blueLoop:
        for (int level = 1; level <= 7; level++) {
            long layer = bitboard[level];  // B1..B7 sind Indizes 1..7
            while (layer != 0L) {
                int p = Long.numberOfTrailingZeros(layer);
                int count = level;          // so oft eintragen, wie Ebenen-Höhe
                while (count-- > 0 && writeIdx <= 7) {
                    positions[writeIdx++] = p;
                }
                if (writeIdx > 7) break blueLoop;
                layer &= layer - 1;         // nächstes Bit
            }
        }

        // 4) Roter Guard (Index 8)
        bb = bitboard[RG];
        if (bb != 0L) {
            positions[8] = Long.numberOfTrailingZeros(bb);
        }

        // 5) Rote Türme (R1…R7 → pos[9…15])
        writeIdx = 9;
        redLoop:
        for (int level = 1; level <= 7; level++) {
            long layer = bitboard[RG + level];  // R1..R7 sind Indizes 9..15
            while (layer != 0L) {
                int p = Long.numberOfTrailingZeros(layer);
                int count = level;
                while (count-- > 0 && writeIdx <= 15) {
                    positions[writeIdx++] = p;
                }
                if (writeIdx > 15) break redLoop;
                layer &= layer - 1;
            }
        }

    }


    /** Erzeugt Startaufstellung des Spiels */
    public void initPieceBitboards() {
        // Alle pieceBB auf 0 zurücksetzen
        for (int i = 0; i < bitboard.length; i++) {
            bitboard[i] = 0L;
        }

        bitboard[BG] = bit(3);
        blueGuardPos = 3;
        bitboard[B1] = bit(0) | bit(1) | bit(5) | bit(6) | bit(9) | bit(11) | bit(17);
        positions[BG] = 3;
        positions[B1] = 0;
        positions[B2] = 1;
        positions[B3] = 5;
        positions[B4] = 6;
        positions[B5] = 9;
        positions[B6] = 11;
        positions[B7] = 17;

        bitboard[RG] = bit(45);
        redGuardPos = 45;
        bitboard[R1] = bit(42) | bit(43) | bit(47) | bit(48) | bit(37) | bit(39) | bit(31);
        positions[RG] = 45;
        positions[R1] = 42;
        positions[R2] = 43;
        positions[R3] = 47;
        positions[R4] = 48;
        positions[R5] = 37;
        positions[R6] = 39;
        positions[R7] = 31;



        // Occupancy-Boards aktualisieren
        updateOccupancies();
        updatePositions();
    }

    /** Erzeugt ein Bitboard basierend auf validen FEN-String*/
    public void buildBoard(String fen) {

        int pos = 42;  // Start bei A7
        for (int i = 0; i < fen.length(); i++) {
            char current = fen.charAt(i);

            if (current == '/') {
                pos -= 14; // 2x7: am Ende jeder Zeile springt man eine Zeile runter
                continue;
            }
            if (Character.isDigit(current)) {
                pos += Character.getNumericValue(current);
                continue;
            }

            // Jetzt wird ein Spielfeld besetzt
            String pieceCode = fen.substring(i, i + 2);

            switch (pieceCode) {
                case "BG" -> setPieceAt(BG, pos);
                case "b1" -> setPieceAt(B1, pos);
                case "b2" -> setPieceAt(B2, pos);
                case "b3" -> setPieceAt(B3, pos);
                case "b4" -> setPieceAt(B4, pos);
                case "b5" -> setPieceAt(B5, pos);
                case "b6" -> setPieceAt(B6, pos);
                case "b7" -> setPieceAt(B7, pos);
                case "RG" -> setPieceAt(RG, pos);
                case "r1" -> setPieceAt(R1, pos);
                case "r2" -> setPieceAt(R2, pos);
                case "r3" -> setPieceAt(R3, pos);
                case "r4" -> setPieceAt(R4, pos);
                case "r5" -> setPieceAt(R5, pos);
                case "r6" -> setPieceAt(R6, pos);
                case "r7" -> setPieceAt(R7, pos);
                case "b" -> blauAmZug=true;
                case "r" -> blauAmZug=false;
            }

            pos += 1;  // Weiter zum nächsten Feld
            i += 1;    // Da immer zwei Zeichen gelesen werden
        }
        updatePositions();
        updateOccupancies();
        gameOver = false;
    }


    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////                              Moves new                                                ////////////
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////


    public int[][] getAllMoves3(boolean blau) {
        // Maximal: 4 Guard-Moves + 7 Türme × bis zu 12 Moves = 88
        int[][] allMoves = new int[88][3];
        validMovesCounter=0;
        for (int i = 0; i < 88; i++) {
            allMoves[i][0] = allMoves[i][1] = allMoves[i][2] = -1;
        }

        // 1) Guard-Moves eintragen
        int guardPos = blau ? positions[BG] : positions[RG];
        int[] guardMoves = getGuardMoves2(blau, guardPos);  // liefert max 4 `to`-Indizes
        int idx = 0;
        for (int to : guardMoves) {
            if (to < 0) continue;
            validMovesCounter++;
            allMoves[idx][0] = guardPos;
            allMoves[idx][1] = to;
            allMoves[idx][2] = 0;      // Höhe für Guards = 0
            idx++;
        }

        // 2) Tower-Moves
        boolean[] seen = new boolean[49];
        int startIndex = blau ? B1 : R1;   // B1..B7 oder R1..R7
        for (int i = startIndex; i <= startIndex + 6; i++) {
            int towerPos = positions[i];
            if (towerPos==-1 ||seen[towerPos]) continue;
            int height   = getTowerHeightAt(blau, towerPos);
            // Holt ein 12×3-Array mit {from, to, heightAmZiel}
            int[][] towerMoves = getTowerMoves3(blau, height, towerPos);

            for (int[] move : towerMoves) {
                int from = move[0];
                if (from < 0) break;  // keine weiteren Moves für diesen Turm
                allMoves[idx][0] = from;
                allMoves[idx][1] = move[1];
                allMoves[idx][2] = move[2];
                idx++;
                validMovesCounter++;
            }
            // Sobald wir 88 Einträge haben, können wir abbrechen
            if (idx >= 88) break;
        }

        return allMoves;
    }

    public int[][] getAllMoves3NoDuplicates(boolean blau){
        int[][] allMoves = getAllMoves3(blau);
        int[][] noDuplicates = new int[validMovesCounter][3];

        for (int i = 0; i < allMoves.length; i++) {
            if (allMoves[i][0] == -1) continue;
            noDuplicates[i][0] = allMoves[i][0];
            noDuplicates[i][1] = allMoves[i][1];
            noDuplicates[i][2] = allMoves[i][2];
        }
        return noDuplicates;
    }

    public int[][] getAllMoves3NoDuplicatesFast(boolean blau) {
        int[][] rawMoves = getAllMoves3(blau);

        Set<Integer> seen = new HashSet<>(88);
        int[][] result = new int[88][3];
        int count = 0;

        for (int[] move : rawMoves) {
            int from = move[0];
            if (from == -1) continue;
            int to = move[1];
            int height = move[2];
            int code = (from << 14) | (to << 7) | height;

            if (seen.add(code)) {
                result[count][0] = from;
                result[count][1] = to;
                result[count][2] = height;
                count++;
            }
        }

        // Optional: copy exact result array
        return Arrays.copyOf(result, count);
    }


    public int[] getGuardMoves2(boolean blau, int from) {
        int[] movesTo   = {-1,-1,-1,-1};

        //Bewegung Osten
        if (from/7==(from+1)/7 && canGuardMoveToPosition(blau, from+1)) {
            movesTo[0] = from+1;
        }

        //Bewegung Westen
        if (from/7==(from-1)/7 && canGuardMoveToPosition(blau, from-1)) {
            movesTo[1] = from-1;
        }

        //Bewegung Norden
        if (from+7<48 && canGuardMoveToPosition(blau, from+7)) {
            movesTo[2] = from+7;
        }

        //Bewegung Süden
        if (from-7>0 && canGuardMoveToPosition(blau, from+1)) {
            movesTo[3] = from-7;
        }

        return movesTo;
    }

    public boolean canGuardMoveToPosition(boolean blau,  int to){
        if (blau) {
            return isCellEmpty(to) || isGuardAt(false, to) || isRedPiece(to);
        }else {
            return isCellEmpty(to) || isGuardAt(true, to) || isBluePiece(to);
        }
    }





    public int getHeightAmZiel(int from, int to) {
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

    public boolean canTowerMoveToPosition(boolean blau, int to, int heightAmZiel) {
        if (blau) {
            return isCellEmpty(to) || isGuardAt(false, to)|| (isBluePiece(to) && !isGuardAt(true, to))  || (getTowerHeightAt(false, to)<=heightAmZiel && !isBluePiece(to));
        }else {
            return isCellEmpty(to) || isGuardAt(true, to) || (isRedPiece(to) && !isGuardAt(false, to)) || (getTowerHeightAt(true, to)<=heightAmZiel && !isRedPiece(to));
        }
    }



    /**
     * @param blau   true, wenn Blau am Zug ist
     * @param height Höhe des ziehenden Turms (1–7)
     * @param from   Ausgangs-Feldindex (0–48)
     * @return int[12][3] mit je {from, to, heightAmZiel}, nicht genutzte Einträge sind {-1,-1,-1}
     */
    public int[][] getTowerMoves3(boolean blau, int height, int from) {
        int[][] moves = new int[12][3];
        // Zähler für gültige Moves
        int moveCount = 0;
        // vier orthogonale Richtungen: +1 = Ost, -1 = West, +7 = Nord, -7 = Süd
        int[] dirs = {+1, -1, +7, -7};

        for (int dir : dirs) {
            for (int step = 1; step <= height; step++) {
                int to = from + dir * step;

                // 1) Prüfe, ob innerhalb des Boards
                if (to < 0 || to >= 49) break;
                // 2) Bei horizontalen Zügen: keine Zeilenüberschreitung
                if ((dir == +1 || dir == -1) && (from / 7 != to / 7)) break;
                int heightAmZiel= getHeightAmZiel(from, to);
                // 3) Schauen, ob der Tower überhaupt dort hinkann (Fang‐Regeln, Guard-Regeln etc.)
                if (!canTowerMoveToPosition(blau, to, heightAmZiel))  {
                    break;
                }

                // 4) Zug als gültig aufnehmen
                moves[moveCount][0] = from;
                moves[moveCount][1] = to;
                moves[moveCount][2] = step;
                moveCount++;

                // 5) Wenn am Zielfeld ein Stein steht, dann darf man nicht weiter „drüber“ ziehen
                if (!isCellEmpty(to)) {
                    break;
                }
                // Wenn moveCount schon 12 erreicht, können wir abkürzen
                if (moveCount == 12) return moves;
            }
        }

        // Alle übriggebliebenen Einträge auf -1 setzen
        for (int i = moveCount; i < 12; i++) {
            moves[i][0] = moves[i][1] = moves[i][2] = -1;
        }
        return moves;
    }


    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////                              Spielbewertung                                           ////////////
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    public int evaluateBoard(boolean blau) {
        int blauBewertung = positionBewertung(true)+distanzZumGuardBewertung(true)+towerCountBewertung(true);
        int redBewertung =  positionBewertung(false)+distanzZumGuardBewertung(false)+towerCountBewertung(false);
        int res = blau ? blauBewertung-redBewertung : redBewertung-blauBewertung;
        return res;
    }

    public int positionBewertung(boolean blau) {
        long towers = blau ? occB : occR;
        int score = 0;

        while (towers != 0) {
            int pos = Long.numberOfTrailingZeros(towers);
            score += POSITION_WEIGHTS[pos];
            towers &= towers - 1; // Entfernt niedrigstes gesetztes Bit
        }

        return score;
    }


    public int distanzZumGuardBewertung(boolean blau) {
        int enemyGuardPosition = blau ? positions[RG] : positions[BG];
        int score =0;

        //Falls blau loop
        if (blau) {
            for (int i=1; i <= 7; i++) {
                if (positions[i]<0) continue;
                switch (distanceBetweenFields(positions[i],enemyGuardPosition)){
                    case 1 -> score += 10;
                    case 2 -> score += 6;
                    case 3 -> score += 5;
                    case 4 -> score += 2;
                    default -> score += 1;
                }
            }
        }else {
            for (int i=9; i <= 15; i++) {
                if (positions[i]<0) continue;
                switch (distanceBetweenFields(positions[i],enemyGuardPosition)){
                    case 1 -> score += 10;
                    case 2 -> score += 6;
                    case 3 -> score += 5;
                    case 4 -> score += 2;
                    default -> score += 1;
                }
            }
        }

        return score;
    }

    public int distanceBetweenFields(int pos, int target){
        int xDistance = Math.abs(target%7-pos%7);
        int yDistance = Math.abs(pos-target)/7;
        return xDistance+yDistance;
    }

    public int towerCountBewertung(boolean blau){
        int score=0;
        if (blau) {
            for (int i=1; i <= 7; i++) {
                score += Long.bitCount(bitboard[i])*(i);
            }
        }else {
            for (int i=9; i <= 15; i++) {
                score += Long.bitCount(bitboard[i])*(i-8);
            }
        }
        return score;
    }



    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////                              Moves Ausgabe                                                ////////////
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    public String getZugNotation(boolean isGuard, int from, int to) {
        if (isGuard) {
            return indexToNotation(from) + "-" + indexToNotation(to);
        }else {
            int heightAmZiel = getHeightAmZiel(from, to);
            return indexToNotation(from) + "-" + indexToNotation(to) + "-" + heightAmZiel;
        }
    }


    /** Hilfsmethode zur Umrechnung von Index (0–48) in Schachnotation*/
    private String indexToNotation(int index) {
        int row = index / 7;          // Zeile (0 bis 6)
        int col = index % 7;          // Spalte (0 bis 6)
        char file = (char) ('A' + col);  // Spalte zu Buchstabe ('A'–'G')
        int rank = row + 1;           // Zeile zu Zahl (1–7)
        return "" + file + rank;
    }

    public void printAllZugNotation(boolean blau, int[] allMoves) {
        int size = 0;
        int guardIndex = blau ? 0 : 8;     // BG = 0, RG = 8
        int baseIndex = blau ? 1 : 9;      // Startindex für Tower-Figuren

        for (int i = 0; i < allMoves.length; i++) {
            if (allMoves[i] == -1) continue;

            if (i < 4) {
                // Guard-Züge
                System.out.println(i+". "+ getZugNotation(true, positions[guardIndex], allMoves[i]));
            } else {
                // Tower-Züge
                int figIndex = baseIndex + (i - 4) / 12;
                System.out.println(i+". "+ getZugNotation(false, positions[figIndex], allMoves[i]));
            }
            size++;
        }

        System.out.println(size);
    }

    /**
     * Liefert das Zeichen für einen pieceBB-Index.
     */
    private String pieceChar(int pieceIndex) {
        switch (pieceIndex) {
            case BG: return "BG";
            case RG: return "RG";

            case B1: return "B1";
            case R1: return "R1";

            case B2: return "B2";
            case R2: return "R2";

            case B3: return "B3";
            case R3: return "R3";

            case B4: return "B4";
            case R4: return "R4";

            case B5: return "B5";
            case R5: return "R5";

            case B6: return "B6";
            case R6: return "R6";

            case B7: return "B7";
            case R7: return "R7";

            default:  return "?";
        }
    }


    /**
     * Gibt das komplette 7×7-Board mit Figuren aus.
     * Leeres Feld = '.', B-Gruppe Großbuchstaben, R-Gruppe Kleinbuchstaben.
     */
    public void printBoard() {
        String[][] board = new String[7][7];
        // Init leere Felder
        for (int r = 0; r < 7; r++) {
            for (int f = 0; f < 7; f++) {
                board[r][f] = ". ";
            }
        }
        // Belegung setzen
        for (int p = 0; p < bitboard.length; p++) {
            long bb = bitboard[p];
            while (bb != 0L) {
                int sq = Long.numberOfTrailingZeros(bb);
                int rank = sq / 7;
                int file = sq % 7;
                board[rank][file] = pieceChar(p);
                bb &= bb - 1; // clear LS1B
            }
        }
        // Ausgabe
        System.out.println("  A  B  C  D  E  F  G");
        for (int r = 6; r >= 0; r--) {
            System.out.print((r + 1) + " ");
            for (int f = 0; f < 7; f++) {
                System.out.print(board[r][f] + " ");
            }
            System.out.println((r + 1));
        }
        System.out.println("  A  B  C  D  E  F  G");
    }




    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////                              Benchmarks                                              ////////////
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    public static void benchmarkGetAllMovesStart(){
        Prototyp3.Bitboard b = new Prototyp3.Bitboard();
        b.initPieceBitboards();

        long startTime = System.nanoTime();
        b.getAllMoves3(true);
        long endTime = System.nanoTime(); // Endzeit
        long duration = endTime - startTime; // Dauer in Nanosekunden

        System.out.println("------------------------GetAllMovesStart------------------------");
        System.out.println("Dauer zur Findung aller möglichen Moves: " + duration + " Nanosekunden");
        System.out.println("Dauer zur Findung aller möglichen Moves: " + (duration / 1_000_000) + " Millisekunden");


        startTime = System.nanoTime();
        for (int i=1; i <= 10_000; i++) {
            b.getAllMoves3(true);
        }
        endTime = System.nanoTime(); // Endzeit
        duration = endTime - startTime; // Dauer in Nanosekunden
        System.out.println("Dauer zur Findung aller möglichen Moves, 10.000 Ausführungen: " + (duration / 1_000_000) + " Millisekunden");
        System.out.println("----------------------------------------------------------------");
        System.out.println();

    }

    public static void benchmarkGetAllMovesMidGame(){
        Prototyp3.Bitboard b = new Prototyp3.Bitboard();
        b.buildBoard("7/2r4RG3/3r13/7/7/2b11b32/1b21BG3 b");

        long startTime = System.nanoTime();
        b.getAllMoves3(true);
        long endTime = System.nanoTime(); // Endzeit
        long duration = endTime - startTime; // Dauer in Nanosekunden

        System.out.println("------------------------GetAllMovesMidGame------------------------");
        System.out.println("Dauer zur Findung aller möglichen Moves: " + duration + " Nanosekunden");
        System.out.println("Dauer zur Findung aller möglichen Moves: " + (duration / 1_000_000) + " Millisekunden");

        startTime = System.nanoTime();
        for (int i=1; i <= 10_000; i++) {
            b.getAllMoves3(true);
        }
        endTime = System.nanoTime(); // Endzeit
        duration = endTime - startTime; // Dauer in Nanosekunden
        System.out.println("Dauer zur Findung aller möglichen Moves, 10.000 Ausführungen: " + (duration / 1_000_000) + " Millisekunden");
        System.out.println("----------------------------------------------------------------");
        System.out.println();
    }

    public static void benchmarkGetAllMovesEndGame(){
        Prototyp3.Bitboard b = new Prototyp3.Bitboard();
        b.buildBoard("3RG1r1r1/2r14/3r43/7/7/2b34/1b21BG1b21 r");
        b.printBoard();

        long startTime = System.nanoTime();
        b.getAllMoves3(false);
        long endTime = System.nanoTime(); // Endzeit
        long duration = endTime - startTime; // Dauer in Nanosekunden

        System.out.println("------------------------GetAllMovesEndGame------------------------");
        System.out.println("Dauer zur Findung aller möglichen Moves: " + duration + " Nanosekunden");
        System.out.println("Dauer zur Findung aller möglichen Moves: " + (duration / 1_000_000) + " Millisekunden");

        startTime = System.nanoTime();
        for (int i=1; i <= 10_000; i++) {
            b.getAllMoves3(false);
        }
        endTime = System.nanoTime(); // Endzeit
        duration = endTime - startTime; // Dauer in Nanosekunden
        System.out.println("Dauer zur Findung aller möglichen Moves, 10.000 Ausführungen: " + (duration / 1_000_000) + " Millisekunden");
        System.out.println("----------------------------------------------------------------");
        System.out.println();
    }



    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////                                 Main                                                  ////////////
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////


    public static void main(String[] args) {
        benchmarkGetAllMovesStart();
        benchmarkGetAllMovesMidGame();
        benchmarkGetAllMovesEndGame();
    }
}

