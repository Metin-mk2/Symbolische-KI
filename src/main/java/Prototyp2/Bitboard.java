package Prototyp2;


import java.util.Arrays;
import java.util.Random;
import java.util.Scanner;

public class Bitboard {


//Blau werden im ersten und rot im zweiten Array gespeichert
//Index 0 Guards und dann aufsteigend die Tower

    public static final int BG = 0, B1 = 1, B2 = 2, B3 = 3, B4 = 4, B5 = 5, B6 = 6, B7 = 7;
    public static final int RG = 8, R1 = 9, R2 = 10, R3 = 11, R4 = 12, R5 = 13, R6 = 14, R7 = 15;

    // Blau(0-7) Rot(8-15)
    public final long[] bitboard = new long[16];
    public final int[] positions = new int[16];

    public long occB;// Blaue Figuren
    public long occR;     // Rote Figuren
    public long occAll;// Alle Figuren

    public boolean blauAmZug = true;
    public boolean blueWon;
    public boolean gameOver = false;

    public int blueGuardPos;
    public int redGuardPos;


    private static final int[] POSITION_WEIGHTS = {
            1, 1, 1, 1, 1, 1, 1,
            1, 3, 3, 3, 3, 3, 1,
            1, 3, 5, 5, 5, 3, 1,
            1, 3, 5, 7, 5, 3, 1,
            1, 3, 5, 5, 5, 3, 1,
            1, 3, 3, 3, 3, 3, 1,
            1, 1, 1, 1, 1, 1, 1
    };

    public Bitboard deepCopy() {
        Bitboard b = new Bitboard();
        System.arraycopy(this.bitboard, 0, b.bitboard, 0, this.bitboard.length);
        System.arraycopy(this.positions, 0, b.positions, 0, this.positions.length);
        b.occB = this.occB;
        b.occR = this.occR;
        b.occAll = this.occAll;
        b.blauAmZug = this.blauAmZug;
        b.blueWon = this.blueWon;
        b.gameOver = this.gameOver;
        b.blueGuardPos = this.blueGuardPos;
        b.redGuardPos = this.redGuardPos;


        return b;
    }

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////                              Hilfsfunktionen                                          ////////////
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////


    /**
     * erzeugt einen 64-Bit-Wert, in dem genau das Bit an Position i gesetzt ist (und alle anderen Bits 0 sind).
     */
    private long bit(int i) {
        return 1L << i;
    }

    /**
     * Prüft, ob im long-Wert an Bit-Position pos eine 1 steht.
     */
    public boolean isBit1AtPosition(long i, int pos) {
        return ((i >>> pos) & 1L) != 0L;
    }

    /**
     * setzt ein Bit auf 1 bei einer Position
     */
    public void setPieceAt(int piece, int pos) {
        // Bit setzen:
        bitboard[piece] |= (1L << pos);

        updateOccupancies();
        updatePositions();
    }

    /**
     * setzt ein Bit auf 0 bei einer Position
     */
    public void clearPieceAt(int piece, int pos) {
        long mask = ~(1L << pos);
        bitboard[piece] &= mask;
        updateOccupancies();
        updatePositions();
    }

    /**
     * Prüft, ob am Feld 'pos' ein eigener Turm steht.
     */
    private boolean isSameColorTowerAt(boolean blau, int pos) {
        for (int h = 1; h <= 7; h++) {
            int idx = blau ? (B1 + (h - 1)) : (R1 + (h - 1));
            if (((bitboard[idx] >>> pos) & 1) != 0) return true;
        }
        return false;
    }

    /**
     * Hilft: liefert true, wenn auf 'sq' eine eigene Figur steht.
     */
    private boolean isSameColorAt(boolean blau, int sq) {
        return blau ? isBluePiece(sq) : isRedPiece(sq);
    }

    /**
     * Hilft: liefert true, wenn auf 'sq' eine Gegnerfigur steht.
     */
    private boolean isOpponentAt(boolean blau, int sq) {
        return blau ? isRedPiece(sq) : isBluePiece(sq);
    }

    /**
     * Liest die Turmhöhe der eigenen Farbe an Feld sq, oder 0 sonst.
     */
    private int getTowerHeightAt(boolean blau, int sq) {
        int start = blau ? B1 : R1;
        for (int h = 1; h <= 7; h++) {
            if ((bitboard[start + (h - 1)] & (1L << sq)) != 0) return h;
        }
        return 0;
    }

    /**
     * Prüft, ob auf einem Feld ein Guard beliebiger Farbe ist
     */
    private boolean isGuardAt(boolean blau, int idx) {
        int guardIdx = blau ? BG : RG;
        return ((bitboard[guardIdx] >>> idx) & 1) != 0;
    }

    /**
     * Prüft, ob auf einem Feld eine blaue Figur steht.
     */
    public boolean isBluePiece(int pos) {
        return ((occB >>> pos) & 1) != 0;
    }

    /**
     * Prüft, ob auf einem Feld eine rote Figur steht.
     */
    public boolean isRedPiece(int pos) {
        return ((occR >>> pos) & 1) != 0;
    }

    public boolean isPieceColor(int pos, boolean isBlue) {
        if (isBlue) {
            return ((occB >>> pos) & 1) != 0;
        } else {
            return ((occR >>> pos) & 1) != 0;
        }
    }


    public int countPieces(){
        int counter =0;
        for (int pos : positions){
            if (pos>=0){
                counter++;
            }
        }
        return counter;
    }
    /**
     * Prüft, ob ein Feld leer ist
     */
    public boolean isCellEmpty(int pos) {
        return ((occAll >>> pos) & 1L) == 0L;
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


    public int getGuard(boolean blau) {
        if (blau) {
            long bg = bitboard[BG];
            return Long.numberOfTrailingZeros(bg);
        } else {
            long rg = bitboard[RG];
            return Long.numberOfTrailingZeros(rg);
        }
    }


    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////                          Update & Startaufstellung                                    ////////////
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////


    /**
     * Updated nach jedem Spielzug alle Bitboards und Spielstände
     */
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

        //Wurde blauer guard geschlagen oder ist roter Guard beim Castle
        if (bitboard[BG] == 0L || positions[BG] == 45) {
            blueWon = false;
            gameOver = true;
        }


        //Wurde roter guard geschlagen
        if (bitboard[RG] == 0L || positions[RG] == 3) {
            blueWon = true;
            gameOver = true;
        }


        // Alle Figuren
        occAll = occB | occR;
    }

    /**
     * Updated nach jedem Spielzug alle Positionen basierend auf Bitboards und Spielstände
     */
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


    /**
     * Erzeugt Startaufstellung des Spiels
     */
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

    /**
     * Erzeugt ein Bitboard basierend auf validen FEN-String
     */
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
                case "b" -> blauAmZug = true;
                case "r" -> blauAmZug = false;
            }

            pos += 1;  // Weiter zum nächsten Feld
            i += 1;    // Da immer zwei Zeichen gelesen werden
        }
        updatePositions();
        updateOccupancies();
        gameOver = false;
    }


    /// ////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// /////////                              Moves                                                    ////////////
    /// ////////////////////////////////////////////////////////////////////////////////////////////////////////////

    public int[] getAllMoves(boolean blau) {
        int startIndex = blau ? B1 : R1;

        //Array für maximale Anzahl an möglichen moves mit 8 Figuren die sich max 4 Felder bewegen können
        int[] allMoves = new int[88];
        for (int i = 0; i < 88; i++) {
            allMoves[i] = -1;
        }

        //Trage Guard Moves ein
        if (blau) {
            int[] guardMoves = getGuardMoves(true, positions[BG]);
            allMoves[0] = guardMoves[0];
            allMoves[1] = guardMoves[1];
            allMoves[2] = guardMoves[2];
            allMoves[3] = guardMoves[3];
        } else {
            int[] guardMoves = getGuardMoves(false, positions[RG]);
            allMoves[0] = guardMoves[0];
            allMoves[1] = guardMoves[1];
            allMoves[2] = guardMoves[2];
            allMoves[3] = guardMoves[3];
        }

        boolean[] seen = new boolean[49];
        int moveIndex = 4;
        for (int i = startIndex; i <= startIndex + 6; i++) {
            int towerPosition = positions[i];
            //Lebt tower noch?
            if (towerPosition == -1) {
                moveIndex += 12;
                continue;
            }
            //Schon gesehen
            if (seen[towerPosition]) {
                moveIndex += 12;
                continue;
            }
            seen[towerPosition] = true;

            int towerHeight = getTowerHeightAt(blau, towerPosition);
            int[] towerMoves = getTowerMoves(blau, towerPosition, towerHeight);

            for (int move : towerMoves) {
                //System.out.println(moveIndex);
                allMoves[moveIndex++] = move;
            }
        }


        return allMoves;
    }

    public int[] getTowerMoves(boolean blau, int from, int height) {
        int[] movesTo = {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1};


        int current = 0;
        //Bewegung Osten
        for (int i = 1; i <= height; i++) {
            if (from / 7 != (from + i) / 7 || from + i > 48) break;
            if (canTowerMoveToPosition(blau, from + i, i)) {
                movesTo[current++] = from + i;
                if (!isCellEmpty(from + i)) break;
            } else {
                break;
            }
        }

        //Bewegung Westen
        for (int i = 1; i <= height; i++) {
            if (from / 7 != (from - i) / 7 || from - i < 0) break;
            if (canTowerMoveToPosition(blau, from - i, i)) {
                movesTo[current++] = from - i;
                if (!isCellEmpty(from - i)) break;
            } else {
                break;
            }

        }

        //Bewegung Norden
        for (int i = 1; i <= height; i++) {
            if (from + 7 * i > 48) break;
            if (canTowerMoveToPosition(blau, from + i * 7, i)) {
                movesTo[current++] = from + (i * 7);
                if (!isCellEmpty(from + i * 7)) break;
            } else {
                break;
            }

        }

        //Figur kann laufen, wenn:
        //
        //Bewegung Süden
        for (int i = 1; i <= height; i++) {
            if (from - 7 * i < 0) break;
            if (canTowerMoveToPosition(blau, from - i * 7, i)) {
                movesTo[current++] = from - (i * 7);
                if (!isCellEmpty(from - i * 7)) break;
            } else {
                break;
            }

        }


        return movesTo;
    }

    public boolean canTowerMoveToPosition(boolean blau, int to, int heightAmZiel) {
        if (blau) {
            return isCellEmpty(to) || isGuardAt(false, to) || (isBluePiece(to) && !isGuardAt(true, to)) || (getTowerHeightAt(false, to) <= heightAmZiel && !isBluePiece(to));
        } else {
            return isCellEmpty(to) || isGuardAt(true, to) || (isRedPiece(to) && !isGuardAt(false, to)) || (getTowerHeightAt(true, to) <= heightAmZiel && !isRedPiece(to));
        }
    }


    public int[] getGuardMoves(boolean blau, int from) {
        int[] movesTo = {-1, -1, -1, -1};

        //Bewegung Osten
        if (from / 7 == (from + 1) / 7 && canGuardMoveToPosition(blau, from + 1)) {
            movesTo[0] = from + 1;
        }

        //Bewegung Westen
        if (from / 7 == (from - 1) / 7 && canGuardMoveToPosition(blau, from - 1)) {
            movesTo[1] = from - 1;
        }

        //Bewegung Norden
        if (from + 7 < 48 && canGuardMoveToPosition(blau, from + 7)) {
            movesTo[2] = from + 7;
        }

        //Bewegung Süden
        if (from - 7 > 0 && canGuardMoveToPosition(blau, from - 7)) {
            movesTo[3] = from - 7;
        }

        return movesTo;
    }

    public boolean canGuardMoveToPosition(boolean blau, int to) {
        if (blau) {
            return isCellEmpty(to) || isGuardAt(false, to) || isRedPiece(to);
        } else {
            return isCellEmpty(to) || isGuardAt(true, to) || isBluePiece(to);
        }
    }


    public int[] selectMove(boolean blau, int[] moves) {
        int guardIndex = blau ? 0 : 8;     // BG = 0, RG = 8
        int baseIndex = blau ? 1 : 9;      // Startindex für Tower-Figuren
        int[] move = new int[3];

        Scanner scanner = new Scanner(System.in);

        //System.out.println("Lääääääääääänge: "+moves.length);
        // Moves anzeigen
        System.out.println("Please enter the number of moves you would like to move: ");
        printAllZugNotation(blau, getAllMoves(blau));
        int choice;
        do {
            System.out.print("Bitte Zahl eingeben (1-" + moves.length + "): ");
            if (scanner.hasNextInt()) {
                choice = scanner.nextInt();
            } else {
                scanner.next(); // Ungültige Eingabe überspringen
                choice = -1;
            }
        } while (choice < 0 || choice > moves.length || moves[choice] == -1);

        boolean isGuard = choice <= 3;
        if (isGuard) {
            move[0] = positions[guardIndex];
            move[1] = moves[choice];
            move[2] = -1;
        } else {
            int from = positions[baseIndex + (choice - 4) / 12];
            int to = moves[choice];
            int heightAmZiel = getHeightAmZiel(from, to);
            move[0] = from;
            move[1] = to;
            move[2] = heightAmZiel;
        }

        //return moves[choice-1]; // -1 weil Liste bei 0 beginnt
        return move;
    }

    public int[] selectMoveOhneTerminal(boolean blau, int[] moves, int choice) {
        int guardIndex = blau ? 0 : 8;     // BG = 0, RG = 8
        int baseIndex = blau ? 1 : 9;      // Startindex für Tower-Figuren
        int[] move = new int[3];


        boolean isGuard = choice <= 3;
        if (isGuard) {
            move[0] = positions[guardIndex];
            move[1] = moves[choice];
            move[2] = -1;
        } else {
            int from = positions[baseIndex + (choice - 4) / 12];
            int to = moves[choice];
            int heightAmZiel = getHeightAmZiel(from, to);
            move[0] = from;
            move[1] = to;
            move[2] = heightAmZiel;
        }

        //return moves[choice-1]; // -1 weil Liste bei 0 beginnt
        return move;
    }


    public int getHeightAmZiel(int from, int to) {
        int heightAmZiel;
        if (from / 7 == to / 7) {
            if (from - to < 0) {
                heightAmZiel = to - from;
            } else {
                heightAmZiel = from - to;
            }
        } else {
            if (from - to < 0) {
                heightAmZiel = (to - from) / 7;
            } else {
                heightAmZiel = (from - to) / 7;
            }
        }
        return heightAmZiel;
    }

    /**@return array länge 3 mit:
     * [0] from
     * [1] to
     * [2] moved -> Höhe des Turms auf Ziel ohne Betrachtung freundlicher Türme
     * Falls Guard, dann [2]=-1
     * */
    public int[] getMove(boolean blau, int[] moves, int choice) {
        int[] move = {-1, -1, -1};
        int guardIndex = blau ? 0 : 8;     // BG = 0, RG = 8
        int baseIndex = blau ? 1 : 9;      // Startindex für Tower-Figuren


        boolean isGuard = choice <= 3;
        if (isGuard) {
            move[0] = positions[guardIndex];
            move[1] = moves[choice];
            move[2] = -1;
        } else {
            int from = positions[baseIndex + (choice - 4) / 12];
            int to = moves[choice];
            int heightAmZiel = getHeightAmZiel(from, to);
            move[0] = from;
            move[1] = to;
            move[2] = heightAmZiel;
        }

        return move;
    }


    public void makeMove2(int[] move) {
        int from = move[0];
        int to = move[1];
        int moved = move[2];        // Anzahl der zu ziehenden Türme
        boolean isBlau = isBluePiece(from);
        boolean fromIsGuard = isGuardAt(isBlau, from);

        int baseIdx = isBlau ? B1 : R1;    // erster Tower-Index
        int guardIdx = isBlau ? BG : RG;    // Guard-Index
        int oppBaseIdx = isBlau ? R1 : B1;
        int oppGuardIdx = isBlau ? RG : BG;

        if (fromIsGuard) {
            // ——— Guard zieht ———

            if (isCellEmpty(to)) {
                //Guard dort setzen
                setPieceAt(guardIdx, to);
                //Alten guard löschen
                clearPieceAt(guardIdx, from);
            } else {
                int oppPiece = getPieceAt(!isBlau, to);
                //Löschen Piece am ziel:
                clearPieceAt(oppPiece, to);
                //Guard dort setzen
                setPieceAt(guardIdx, to);
                //Alten guard löschen
                clearPieceAt(guardIdx, from);
            }


        } else {
            // ——— Türme bewegen ———
            int fromHeight = getTowerHeightAt(isBlau, from);
            int leftHeight = fromHeight - moved;

            // a) Entferne genau den Turm-Layer am "from"
            bitboard[baseIdx + (fromHeight - 1)] &= ~(1L << from);
            //positions[baseIdx + (fromHeight - 1)] = -1;

            // b) Wenn nach dem Ziehen noch Scheiben übrig bleiben,
            //    baue den Rest-Turm am "from" neu auf
            if (leftHeight > 0) {
                bitboard[baseIdx + (leftHeight - 1)] |= (1L << from);
                //positions[baseIdx + (fromHeight - 1)] = from;
            }

            // c) Gegnerische Figuren am Ziel entfernen
            if (isOpponentAt(isBlau, to)) {
                for (int i = 0; i < 7; i++) {
                    if (((bitboard[oppBaseIdx + i] >>> to) & 1L) != 0) {
                        bitboard[oppBaseIdx + i] &= ~(1L << to);
                        //positions[oppBaseIdx + i] = -1;
                    }
                }
                if (((bitboard[oppGuardIdx] >>> to) & 1L) != 0) {
                    bitboard[oppGuardIdx] &= ~(1L << to);
                    //positions[oppGuardIdx] = -1;
                }
            }

            // d) Falls eigener Turm am Ziel: kombinieren
            if (isSameColorAt(isBlau, to)) {
                int oldHeight = getTowerHeightAt(isBlau, to);
                bitboard[baseIdx + (oldHeight - 1)] &= ~(1L << to);
                //positions[baseIdx + (oldHeight - 1)] = to;
                moved += oldHeight;
            }

            // e) Setze den neuen (ggf. kombinierten) Turm am Ziel
            bitboard[baseIdx + (moved - 1)] |= (1L << to);


        }

        // ——— Zug beenden ———
        blauAmZug = !blauAmZug;
        updateOccupancies();
        updatePositions();
    }








    // Zobrist-Zufallszahlen für jede Figur an jeder Position (49 Felder × 16 Figurentypen)
    private static final long[][] ZOBRIST_TABLE = new long[49][16];
    // Zufallszahl für den Spieler am Zug
    private static final long ZOBRIST_SIDE_TO_MOVE;

    // Statischer Initialisierer für die Zobrist-Tabelle
    static {
        Random rnd = new Random(0xDEADBEEF); // Fester Seed für Reproduzierbarkeit
        for (int i = 0; i < 49; i++) {
            for (int j = 0; j < 16; j++) {
                ZOBRIST_TABLE[i][j] = rnd.nextLong();
            }
        }
        ZOBRIST_SIDE_TO_MOVE = rnd.nextLong();
    }

    /**
     * Berechnet den Zobrist-Hash für die aktuelle Stellung
     * @param isBlueToMove true wenn Blau am Zug ist
     * @return 64-bit Hash-Wert der Stellung
     */
    public long getZobristHash(boolean isBlueToMove) {
        long hash = 0;

        // XOR über alle besetzten Felder mit ihren Figurentypen
        for (int figure = 0; figure < 16; figure++) {
            int pos = positions[figure];
            if (pos != -1) { // Nur besetzte Felder berücksichtigen
                hash ^= ZOBRIST_TABLE[pos][figure];
            }
        }

        // Spieler am Zug einbeziehen
        if (isBlueToMove) {
            hash ^= ZOBRIST_SIDE_TO_MOVE;
        }

        return hash;
    }

    /**
     * Aktualisiert einen vorhandenen Hash für einen Zug (effizienter als Neuberechnung)
     * @param currentHash Der aktuelle Hash-Wert
     * @param move Der durchgeführte Zug [from, to, capturedPiece?]
     * @param blue Wer ist am Zug
     * @return Der aktualisierte Hash
     */
    public long updateZobristHash(long currentHash, int[] move, boolean blue) {
        // Alte Position entfernen (from)
        int from = move[0];
        int piece = getPieceAt(blue, from);
        currentHash ^= ZOBRIST_TABLE[from][piece];

        // Neue Position hinzufügen (to)
        int to = move[1];
        currentHash ^= ZOBRIST_TABLE[to][piece];

        // Geschlagene Figur entfernen (falls vorhanden)
        if (move.length > 2 && move[2] != -1) {
            currentHash ^= ZOBRIST_TABLE[to][move[2]];
        }

        // Spieler am Zug wechseln
        currentHash ^= ZOBRIST_SIDE_TO_MOVE;

        return currentHash;
    }


    /// ////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// /////////                              Spielbewertung                                           ////////////
    /// ////////////////////////////////////////////////////////////////////////////////////////////////////////////


    public int evaluateBoard(boolean blau) {
        int blauBewertung = materialBewertung(true) + turmPotenzBewertung(true)
                + positionBewertung(true) + distanzZumGuardBewertung(true) + turmLinienBonus(true) + guardZielDistanzBonus(true);

        int redBewertung =  materialBewertung(false) + turmPotenzBewertung(false)
                +positionBewertung(false) + distanzZumGuardBewertung(false) + turmLinienBonus(false) + guardZielDistanzBonus(false);

        int res = blau ? blauBewertung - redBewertung : redBewertung - blauBewertung;
        return res;
    }


    /** Material Bewertungen
     * 1. Anzahl der Soldaten
     * 1. Grundwert für Wächter
     * 2. Höhe der Turmstape (h^2)
     * */
    public int materialBewertung(boolean blau) {
        int score = 0;

        if (blau) {
            for (int i = 1; i <= 7; i++) { // Soldat Wert
                if (positions[i] >= 0) {
                    score += 10;
                }
            }
            if (positions[BG] >= 0) { // General Wert
                score += 100000;
            }

        } else {
            for (int i = 9; i <= 15; i++) {
                if (positions[i] >= 0) {
                    score += 10;
                }
            }
            if (positions[RG] >= 0) {
                score += 10000;
            }
        }

        return score;
    }

    public int turmPotenzBewertung(boolean blau) {
        int score = 0;
        int base = blau ? B1 : R1; // B1/R1 sind die Indizes der Höhe-1-Stapel im bitboard

        for (int h = 2; h <= 4; h++) {
            long layer = bitboard[base + (h - 1)]; // Zugriff auf Höhe h
            int count = Long.bitCount(layer);      // Anzahl der Türme mit Höhe h
            score += count * h * h * 10;        // Potenz: h²
        }

        return score;
    }


    /** Position Bewertungen
     * 1. Figuren die näher am Zentrum des Spielbretts sind haben mehr Kontrolle.
     * 2. Je näher die Spielsteine zum gegnerischen oder eigenen Guard, desto besser (Manhattan-Distanz).
     * 3. Turm auf gleicher Spalte oder Linie des gegnerischen Wächters steht
     * 4. Nähe des Wächters zum Zielfeld
     * */
    public int positionBewertung(boolean blau) { // Zentrumsbesitz
        long towers = blau ? occB : occR;
        int score = 0;

        while (towers != 0) {
            int pos = Long.numberOfTrailingZeros(towers);
            score += POSITION_WEIGHTS[pos] * 3;
            towers &= towers - 1; // Entfernt niedrigstes gesetztes Bit
        }

        return score;
    }

    public int distanzZumGuardBewertung(boolean blau) { // Manhattan Distance
        int enemyGuardPosition = blau ? positions[RG] : positions[BG];
        int score = 0;

        //Falls blau loop
        if (blau) {
            for (int i = 1; i <= 7; i++) {
                if (positions[i] < 0) continue;
                switch (getDistance(positions[i], enemyGuardPosition)) {
                    case 1 -> score += 10;
                    case 2 -> score += 6;
                    case 3 -> score += 5;
                    case 4 -> score += 2;
                    default -> score += 1;
                }
            }
        } else {
            for (int i = 9; i <= 15; i++) {
                if (positions[i] < 0) continue;
                switch (getDistance(positions[i], enemyGuardPosition)) {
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
    public int getDistance(int pos, int target) {
        int xDistance = Math.abs(target % 7 - pos % 7);
        int yDistance = Math.abs(pos - target) / 7;
        return xDistance + yDistance;
    }

    public int turmLinienBonus(boolean blau) {
        int score = 0;
        int enemyGuardPos = blau ? positions[RG] : positions[BG];
        int guardX = enemyGuardPos % 7;
        int guardY = enemyGuardPos / 7;

        long towers = blau ? occB : occR;

        // General ignorieren (BG oder RG entfernen)
        int generalIndex = blau ? BG : RG;
        int generalPos = positions[generalIndex];
        if (generalPos >= 0) {
            towers &= ~(1L << generalPos); // Bit für General-Position löschen
        }

        // Alle Türme durchgehen
        while (towers != 0) {
            int pos = Long.numberOfTrailingZeros(towers);
            int x = pos % 7;
            int y = pos / 7;

            if (x == guardX || y == guardY) {
                score += 5; // Bonus für Linie oder Spalte
            }

            towers &= towers - 1; // Nächstes gesetztes Bit
        }

        return score;
    }

    public int guardZielDistanzBonus(boolean blau) {
        int guardPos = blau ? positions[BG] : positions[RG];
        if (guardPos < 0) return 0; // Wächter ist tot

        int ziel = blau ? 45 : 3;

        if (guardPos == ziel) {
            return 100000; // Ziel erreicht → Maximaler Bonus
        }

        int guardX = guardPos % 7;
        int guardY = guardPos / 7;

        int zielX = ziel % 7;
        int zielY = ziel / 7;

        int distanz = Math.abs(guardX - zielX) + Math.abs(guardY - zielY); // Manhattan-Distanz

        // Bonus: Je näher der Wächter am Ziel, desto höher der Bonus
        int bonus = Math.max(0, 40 / distanz);

        return bonus;
    }





    /// ////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// /////////                              Moves Ausgabe                                                ////////////
    /// ////////////////////////////////////////////////////////////////////////////////////////////////////////////

    public String getZugNotation(boolean isGuard, int from, int to) {
        if (isGuard) {
            return indexToNotation(from) + "-" + indexToNotation(to);
        } else {
            int heightAmZiel = getHeightAmZiel(from, to);
            return indexToNotation(from) + "-" + indexToNotation(to) + "-" + heightAmZiel;
        }
    }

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
                System.out.println(i + ". " + getZugNotation(true, positions[guardIndex], allMoves[i]));
            } else {
                // Tower-Züge
                int figIndex = baseIndex + (i - 4) / 12;
                System.out.println(i + ". " + getZugNotation(false, positions[figIndex], allMoves[i]));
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
            case BG:
                return "BG";
            case RG:
                return "RG";

            case B1:
                return "B1";
            case R1:
                return "R1";

            case B2:
                return "B2";
            case R2:
                return "R2";

            case B3:
                return "B3";
            case R3:
                return "R3";

            case B4:
                return "B4";
            case R4:
                return "R4";

            case B5:
                return "B5";
            case R5:
                return "R5";

            case B6:
                return "B6";
            case R6:
                return "R6";

            case B7:
                return "B7";
            case R7:
                return "R7";

            default:
                return "?";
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



}

