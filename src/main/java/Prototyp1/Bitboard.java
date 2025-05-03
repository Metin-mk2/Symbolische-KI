package Prototyp1;


import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Bitboard {

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////                              Variablen                                                ////////////
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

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
    ////////////                                Moves                                              ////////////
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////


    /**
     * @param blau Teamfarbe
     * @param from Indexposition des Felds (0-48)
     * @return valide Guard Moves
     */
    private List<Move> getGuardMoves(boolean blau, int from) {
        List<Move> res = new ArrayList<>();
        int guardIdx = blau ? BG : RG;
        long occupied = occAll;
        boolean isGuard = isGuardAt(blau,from);

        int[] deltas = {+1, -1, +7, -7};

        for (int d : deltas) {
            int to = from + d;
            if (to < 0 || to > 48) continue;
            if ((d == +1 || d == -1) && from / 7 != to / 7) continue;

            boolean ownTower = isSameColorTowerAt(blau, to);
            if (ownTower) continue;

            boolean capture = isOpponentAt(blau, to);
            boolean empty = ((occupied >>> to) & 1) == 0;

            if (empty || capture) {
                long[] nb = bitboard.clone();

                nb[guardIdx] &= ~(1L << from);
                if (capture) {
                    for (int pi = 0; pi < 16; pi++) {
                        if ((nb[pi] & (1L << to)) != 0) {
                            nb[pi] &= ~(1L << to);
                        }
                    }
                }
                nb[guardIdx] |= (1L << to);

                res.add(new Move(isGuard, from, to, 1));
            }
        }

        return res;
    }


    /**
     * @param blau Teamfarbe
     * @param height Höhe des ausgewählten turms
     * @param from Indexposition des Felds (0-48)
     * @return valide Guard Moves
     */
    private List<Move> getTowerMoves(boolean blau, int height, int from) {
        List<Move> moves = new ArrayList<>();
        long occ = occAll;
        int[] deltas = {+1, -1, +7, -7};
        boolean isGuard = isGuardAt(blau,from);

        // Maske für gegnerischen Guard
        long enemyGuardMask = blau ? bitboard[RG] : bitboard[BG];

        int startRow = from / 7;
        for (int delta : deltas) {
            // Bis zu 'height' Felder in diese Richtung
            for (int step = 1; step <= height; step++) {
                int to = from + delta * step;
                // Grenzen prüfen
                if (to < 0 || to >= 49) break;
                // Bei horizontaler Bewegung in derselben Zeile bleiben
                if ((delta == 1 || delta == -1) && to / 7 != startRow) break;

                int heightAmZiel = getHeightAmZiel(from,to);

                // Prüfe Pfadfreiheit
                boolean blocked = false;
                for (int mid = 1; mid < step; mid++) {
                    int midPos = from + delta * mid;
                    if (((occ >>> midPos) & 1) != 0) {
                        blocked = true;
                        break;
                    }
                }
                if (blocked) break;

                boolean empty = isCellEmpty(to);
                boolean own   = isSameColorAt(blau, to);
                boolean opp   = isOpponentAt(blau, to);
                boolean destGuard = ((enemyGuardMask >>> to) & 1) != 0;

                int oppHeightAmZiel = 0;
                if (opp && !destGuard) {
                    oppHeightAmZiel = getTowerHeightAt(!blau, to);
                }

                // Zugbedingungen
                boolean canMove = false;
                if (empty) {
                    // Feld frei
                    canMove = true;
                } else if (own) {
                    // Eigener Turm (kein Guard)
                    canMove = !isGuardAt(blau, to);
                } else if (opp) {
                    // Gegner: Guard immer, Turm nur bei >= Höhe
                    canMove = destGuard || heightAmZiel >= oppHeightAmZiel;
                }

                if (!canMove) {
                    // An besetztem Feld stoppt die Richtung
                    if (!empty) break;
                    else continue;
                }

                // Erzeuge neuen Bitboard-Zustand (Klon)
                long[] newBB = bitboard.clone();
                // Entferne Ursprungs-Turm
                int oriIdx = blau ? B1 + height - 1 : R1 + height - 1;
                newBB[oriIdx] &= ~(1L << from);
                // Resthöhe am Ursprung
                int leftover = height - step;
                if (leftover > 0) {
                    int leftIdx = blau ? B1 + leftover - 1 : R1 + leftover - 1;
                    newBB[leftIdx] |= (1L << from);
                }
                // Entferne eventuelle Figur am Ziel
                for (int pi = 0; pi < 16; pi++) {
                    newBB[pi] &= ~(1L << to);
                }
                // Neue Turmhöhe bestimmen
                int newHeight = step + (opp && !destGuard ? oppHeightAmZiel : 0);
                int newIdx = blau ? B1 + newHeight - 1 : R1 + newHeight - 1;
                newBB[newIdx] |= (1L << to);

                // Move hinzufügen
                moves.add(new Move(isGuard, from, to, step));

                // Bei Besetzung stoppt die weitere Suche
                if (!empty) break;
            }
        }
        return moves;
    }




    /**
     * Turm kann auf Feld springen, wenn:
     * 1. Feld frei ist
     * 2. Am Ziel ein feindlicher Guard ist
     * 3. Eine Figur gleicher Farbe ist, jedoch kein Guard gleicher farbe
     * 4. Ein Turm anderer Farbe, wobei height am Ziel größer gleich der Height am Ziel sein darf
     * */


    public List<Move> getAllMoves(boolean blau) {
        List<Move> moves = new ArrayList<>();
        int guardIdx = blau ? BG : RG;

        // Guard
        if (bitboard[guardIdx] != 0L) {
            int from = Long.numberOfTrailingZeros(bitboard[guardIdx]);
            moves.addAll(getGuardMoves(blau, from));
        }

        // Türme Höhe 1–7
        for (int h = 1; h <= 7; h++) {
            int pieceIdx = blau ? (B1 + (h - 1)) : (R1 + (h - 1));
            long bb = bitboard[pieceIdx];
            while (bb != 0L) {
                int from = Long.numberOfTrailingZeros(bb);
                bb &= bb - 1;
                moves.addAll(getTowerMoves(blau, h, from));
            }
        }

        return moves;
    }


    /** Wählt aus allen validen Moves einen aus */
    public Move selectMove(List<Move> moves) {
        Scanner scanner = new Scanner(System.in);

        // Moves anzeigen
        System.out.println("Wähle einen Zug:");
        for (int i = 0; i < moves.size(); i++) {
            System.out.println((i + 1) + ". " + moves.get(i));
        }

        int choice = -1;
        while (choice < 1 || choice > moves.size()) {
            System.out.print("Bitte Zahl eingeben (1-" + moves.size() + "): ");
            if (scanner.hasNextInt()) {
                choice = scanner.nextInt();
            } else {
                scanner.next(); // Ungültige Eingabe überspringen
            }
        }

        return moves.get(choice - 1); // -1 weil Liste bei 0 beginnt
    }


    /** Führt ausgewählten Move aus */
    /** Führt ausgewählten Move aus und updated positions[] */
    /** Führt ausgewählten Move aus und updated bitboard und positions[] */
    /** Führt ausgewählten Move aus und updated bitboard und positions[] */
    public void makeMove(Move move) {
        int from     = move.getFrom();
        int to       = move.getTo();
        int moved    = move.getMoved();        // Anzahl der zu ziehenden Türme
        boolean isBlau      = isBluePiece(from);
        boolean fromIsGuard = isGuardAt(isBlau, from);

        int baseIdx     = isBlau ? B1 : R1;    // erster Tower-Index
        int guardIdx    = isBlau ? BG : RG;    // Guard-Index
        int oppBaseIdx  = isBlau ? R1 : B1;
        int oppGuardIdx = isBlau ? RG : BG;

        if (fromIsGuard) {
            // ——— Guard zieht ———
            bitboard[guardIdx] &= ~(1L << from);
            bitboard[guardIdx] |=  (1L << to);

            // Guard-Position im Array anpassen
            positions[guardIdx] = to;
            if (isBlau) {
                blueGuardPos = to;
            } else {
                redGuardPos  = to;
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

//            // ——— **Neu:** alle vorhandenen Turm-Layer am Ziel in positions[] schreiben
//            for (int i = 0; i < 7; i++) {
//                if (((bitboard[baseIdx + i] >>> to) & 1L) != 0) {
//                    positions[baseIdx + i] = to;
//                }
//            }
        }

        // ——— Zug beenden ———
        blauAmZug = !blauAmZug;
        updateOccupancies();
        updatePositions();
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


    /** Hilfsmethode zur Umrechnung von Index (0–48) in Schachnotation (z. B. "A1") */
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
                bb &= bb - 1;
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

    public Bitboard deepCopy() {
        Bitboard b = new Bitboard();
        System.arraycopy(this.bitboard, 0, b.bitboard, 0, this.bitboard.length);
        System.arraycopy(this.positions, 0, b.positions, 0, this.positions.length);
        b.occB = this.occB;
        b.occR = this.occR;
        b.occAll = this.occAll;
        b.blauAmZug = this.blauAmZug;
        b.blueWon   = this.blueWon;
        b.gameOver  = this.gameOver;
        b.blueGuardPos = this.blueGuardPos;
        b.redGuardPos  = this.redGuardPos;
        return b;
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
    ////////////                              Benchmarks                                              ////////////
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    public static void benchmarkGetAllMovesStart(){
        Bitboard b = new Bitboard();
        b.initPieceBitboards();

        long startTime = System.nanoTime();
        b.getAllMoves(true);
        long endTime = System.nanoTime(); // Endzeit
        long duration = endTime - startTime; // Dauer in Nanosekunden

        System.out.println("------------------------GetAllMovesStart------------------------");
        System.out.println("Dauer zur Findung aller möglichen Moves: " + duration + " Nanosekunden");
        System.out.println("Dauer zur Findung aller möglichen Moves: " + (duration / 1_000_000) + " Millisekunden");


        startTime = System.nanoTime();
        for (int i=1; i <= 10_000; i++) {
            b.getAllMoves(true);
        }
        endTime = System.nanoTime(); // Endzeit
        duration = endTime - startTime; // Dauer in Nanosekunden
        System.out.println("Dauer zur Findung aller möglichen Moves, 10.000 Ausführungen: " + (duration / 1_000_000) + " Millisekunden");
        System.out.println("----------------------------------------------------------------");
        System.out.println();

    }

    public static void benchmarkGetAllMovesMidGame(){
        Bitboard b = new Bitboard();
        b.buildBoard("7/2r4RG3/3r13/7/7/2b11b32/1b21BG3 b");

        long startTime = System.nanoTime();
        b.getAllMoves(true);
        long endTime = System.nanoTime(); // Endzeit
        long duration = endTime - startTime; // Dauer in Nanosekunden

        System.out.println("------------------------GetAllMovesMidGame------------------------");
        System.out.println("Dauer zur Findung aller möglichen Moves: " + duration + " Nanosekunden");
        System.out.println("Dauer zur Findung aller möglichen Moves: " + (duration / 1_000_000) + " Millisekunden");

        startTime = System.nanoTime();
        for (int i=1; i <= 10_000; i++) {
            b.getAllMoves(true);
        }
        endTime = System.nanoTime(); // Endzeit
        duration = endTime - startTime; // Dauer in Nanosekunden
        System.out.println("Dauer zur Findung aller möglichen Moves, 10.000 Ausführungen: " + (duration / 1_000_000) + " Millisekunden");
        System.out.println("----------------------------------------------------------------");
        System.out.println();
    }

    public static void benchmarkGetAllMovesEndGame(){
        Bitboard b = new Bitboard();
        b.buildBoard("3RG1r1r1/2r14/3r43/7/7/2b34/1b21BG1b21 r");

        long startTime = System.nanoTime();
        b.getAllMoves(false);
        long endTime = System.nanoTime(); // Endzeit
        long duration = endTime - startTime; // Dauer in Nanosekunden

        System.out.println("------------------------GetAllMovesMidGame------------------------");
        System.out.println("Dauer zur Findung aller möglichen Moves: " + duration + " Nanosekunden");
        System.out.println("Dauer zur Findung aller möglichen Moves: " + (duration / 1_000_000) + " Millisekunden");

        startTime = System.nanoTime();
        for (int i=1; i <= 10_000; i++) {
            b.getAllMoves(false);
        }
        endTime = System.nanoTime(); // Endzeit
        duration = endTime - startTime; // Dauer in Nanosekunden
        System.out.println("Dauer zur Findung aller möglichen Moves, 10.000 Ausführungen: " + (duration / 1_000_000) + " Millisekunden");
        System.out.println("----------------------------------------------------------------");
        System.out.println();
    }


    public static void benchmarkMinimaxStart(){
        Bitboard b = new Bitboard();
        b.initPieceBitboards();
        b.printBoard();
        boolean blau = true; // oder false für rote KI
        long startTime = System.nanoTime();
        int maxDepth = 5;
        AlphaBeta ai = new AlphaBeta(maxDepth, blau);
        Move bestMove = ai.findBestMove(b);
        long endTime = System.nanoTime(); // Endzeit
        long duration = endTime - startTime; // Dauer in Nanosekunden

        System.out.println("------------------------MinimaxStart------------------------");
        System.out.println("Dauer Minimax, mit Tiefe "+maxDepth+" : " + duration + " Nanosekunden");
        System.out.println("Dauer zur Findung des besten Moves: " + (duration / 1_000_000) + " Millisekunden");
        System.out.println("Best Move: " + bestMove);
        System.out.println("Knoten ausgewertet: " + ai.getNodesEvaluated());
        System.out.println("----------------------------------------------------------------");
        System.out.println();

    }

    public static void benchmarkMinimaxMidGame(){
        Bitboard b = new Bitboard();
        b.buildBoard("7/2r4RG3/3r13/7/7/2b11b32/1b21BG3 b");
        b.printBoard();
        boolean blau = true; // oder false für rote KI
        long startTime = System.nanoTime();
        int maxDepth = 5;
        AlphaBeta ai = new AlphaBeta(maxDepth, blau);
        Move bestMove = ai.findBestMove(b);
        long endTime = System.nanoTime(); // Endzeit
        long duration = endTime - startTime; // Dauer in Nanosekunden

        System.out.println("------------------------MinimaxMidGame------------------------");
        System.out.println("Dauer Minimax, mit Tiefe "+maxDepth+" : " + duration + " Nanosekunden");
        System.out.println("Dauer zur Findung des besten Moves: " + (duration / 1_000_000) + " Millisekunden");
        System.out.println("Best Move: " + bestMove);
        System.out.println("Knoten ausgewertet: " + ai.getNodesEvaluated());
        System.out.println("----------------------------------------------------------------");
        System.out.println();

    }

    public static void benchmarkMinimaxEndGame(){
        Bitboard b = new Bitboard();
        b.buildBoard("3RG1r1r1/2r14/3r43/7/7/2b34/1b21BG1b21 r");
        b.printBoard();
        boolean blau = true; // oder false für rote KI
        long startTime = System.nanoTime();
        int maxDepth = 5;
        AlphaBeta ai = new AlphaBeta(maxDepth, blau);
        Move bestMove = ai.findBestMove(b);
        long endTime = System.nanoTime(); // Endzeit
        long duration = endTime - startTime; // Dauer in Nanosekunden

        System.out.println("------------------------MinimaxEndGame------------------------");
        System.out.println("Dauer Minimax, mit Tiefe "+maxDepth+" : " + duration + " Nanosekunden");
        System.out.println("Dauer zur Findung des besten Moves: " + (duration / 1_000_000) + " Millisekunden");
        System.out.println("Best Move: " + bestMove);
        System.out.println("Knoten ausgewertet: " + ai.getNodesEvaluated());
        System.out.println("----------------------------------------------------------------");
        System.out.println();

    }


    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////                                 Main                                                  ////////////
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    public static void startGame(){
        Bitboard b = new Bitboard();
        b.initPieceBitboards();

        while (!b.gameOver){
            b.printBoard();

            if (b.blauAmZug){
                System.out.println("Blau ist am Zug");

                List<Move> moves = b.getAllMoves(true);
                Move selectedMove = b.selectMove(moves);
                b.makeMove(selectedMove);

            }else {
                System.out.println("Rot ist am Zug");
                AlphaBeta ai = new AlphaBeta(8, false);
                Move bestMove = ai.findBestMove(b);
                b.makeMove(bestMove);

            }

        }
    }

    public static void KiVsKi(){
        Bitboard b = new Bitboard();
        b.initPieceBitboards();

        while (!b.gameOver){
            b.printBoard();
            System.out.println();
            System.out.println();
            if (b.blauAmZug){
                System.out.println("Blau ist am Zug");

                AlphaBeta ai = new AlphaBeta(7, true);
                Move bestMove = ai.findBestMove(b);
                System.out.println("Gewählter Move: " + bestMove);
                b.makeMove(bestMove);

            }else {
                System.out.println("Rot ist am Zug");
                AlphaBeta ai = new AlphaBeta(7, false);
                Move bestMove = ai.findBestMove(b);
                System.out.println("Gewählter Move: " + bestMove);
                b.makeMove(bestMove);

            }

        }
    }

    public static void main(String[] args) {
        //startGame();
        KiVsKi();

        //Benchmark: Dauer aller validen Züge zu bestimmen
        benchmarkGetAllMovesStart();
        benchmarkGetAllMovesMidGame();
        benchmarkGetAllMovesEndGame();
//        //Minimax/Alpha-Beta-KI Benchmarks
        benchmarkMinimaxStart();
        benchmarkMinimaxMidGame();
        benchmarkMinimaxEndGame();



    }


    }


