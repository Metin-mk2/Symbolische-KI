package Prototyp2;

public class Benchmarks{

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////                              Benchmarks                                              ////////////
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    static final String midGame="7/2r4RG3/3r13/7/7/2b11b32/1b21BG3 b";
    static final String endGame = "3RG1r1r1/2r14/3r43/7/7/2b34/1b21BG1b21 r";

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////                              Move-Benchmarks                                         ////////////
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
        b.printBoard();

        long startTime = System.nanoTime();
        b.getAllMoves(false);
        long endTime = System.nanoTime(); // Endzeit
        long duration = endTime - startTime; // Dauer in Nanosekunden

        System.out.println("------------------------GetAllMovesEndGame------------------------");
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

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////                              Alpha-Beta-Benchmarks                                    ////////////
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////
    public static void benchmarkAlphaBetaStart(int depth){
        Bitboard b = new Bitboard();
        b.initPieceBitboards();
        b.printBoard();
        boolean blau = true; // oder false für rote KI


        System.out.println("------------------------MinimaxStart------------------------");


        for (int i=1;i<=depth;i++){
            for (int v =0; v<100;v++){
                v++;
            }
            long startTime = System.nanoTime();
            AlphaBetaOld ai = new AlphaBetaOld(i, blau);
            int[] bestMove = ai.findBestMove(b);
            long endTime = System.nanoTime(); // Endzeit
            long duration = endTime - startTime; // Dauer in Nanosekunden
            System.out.println("Dauer Minimax, mit Tiefe "+i+" : " + duration + " Nanosekunden");
            System.out.println("Dauer zur Findung des besten Moves: " + (duration / 1_000_000) + " Millisekunden");
            System.out.println("Best Move: " + bestMove);
            System.out.println("Knoten ausgewertet: " + ai.getNodesEvaluated());
            System.out.println();
            System.out.println();
        }

        System.out.println("----------------------------------------------------------------");
        System.out.println();
    }

    public static void benchmarkAlphaBetaMidGame(int depth){
        Bitboard b = new Bitboard();
        b.buildBoard("7/2r4RG3/3r13/7/7/2b11b32/1b21BG3 b");
        b.printBoard();
        boolean blau = true; // oder false für rote KI


        System.out.println("------------------------MinimaxMidGame------------------------");


        for (int i=1;i<=depth;i++){
            long startTime = System.nanoTime();
            AlphaBetaOld ai = new AlphaBetaOld(i, blau);
            int[] bestMove = ai.findBestMove(b);
            long endTime = System.nanoTime(); // Endzeit
            long duration = endTime - startTime; // Dauer in Nanosekunden
            System.out.println("Dauer Minimax, mit Tiefe "+i+" : " + duration + " Nanosekunden");
            System.out.println("Dauer zur Findung des besten Moves: " + (duration / 1_000_000) + " Millisekunden");
            System.out.println("Best Move: " + bestMove);
            System.out.println("Knoten ausgewertet: " + ai.getNodesEvaluated());
            System.out.println();
            System.out.println();
        }

        System.out.println("----------------------------------------------------------------");
        System.out.println();

    }

    public static void benchmarkAlphaBetaOldEndGame(){
        Bitboard b = new Bitboard();
        b.buildBoard("3RG1r1r1/2r14/3r43/7/7/2b34/1b21BG1b21 r");
        b.printBoard();
        boolean blau = true; // oder false für rote KI
        long startTime = System.nanoTime();
        int maxDepth = 7;
        AlphaBetaOld ai = new AlphaBetaOld(maxDepth, blau);
        int[] bestMove = ai.findBestMove(b);
        long endTime = System.nanoTime(); // Endzeit
        long duration = endTime - startTime; // Dauer in Nanosekunden
        System.out.println("------------------------benchmarkAlphaBetaOldEndGame------------------------");
        System.out.println("Dauer Minimax, mit Tiefe "+maxDepth+" : " + duration + " Nanosekunden");
        System.out.println("Dauer zur Findung des besten Moves: " + (duration / 1_000_000) + " Millisekunden");
        System.out.println("Best Move: " + b.getZugNotation(false,bestMove[0],bestMove[1]));
        System.out.println("Knoten ausgewertet: " + ai.getNodesEvaluated());
        System.out.println("----------------------------------------------------------------");
        System.out.println();
    }

    public static void benchmarkAlphaBetaNewEndGame(){
        Bitboard b = new Bitboard();
        b.buildBoard("3RG1r1r1/2r14/3r43/7/7/2b34/1b21BG1b21 r");
        b.printBoard();
        boolean blau = true; // oder false für rote KI
        long startTime = System.nanoTime();
        int maxDepth = 7;
        AlphaBetaNew ai = new AlphaBetaNew(maxDepth, blau);
        int[] bestMove = ai.findBestMove(b);
        long endTime = System.nanoTime(); // Endzeit
        long duration = endTime - startTime; // Dauer in Nanosekunden
        System.out.println("------------------------benchmarkAlphaBetaNewEndGame------------------------");
        System.out.println("Dauer Minimax, mit Tiefe "+maxDepth+" : " + duration + " Nanosekunden");
        System.out.println("Dauer zur Findung des besten Moves: " + (duration / 1_000_000) + " Millisekunden");
        System.out.println("Best Move: " + b.getZugNotation(false,bestMove[0],bestMove[1]));
        System.out.println("Knoten ausgewertet: " + ai.getNodesEvaluated());
        System.out.println("----------------------------------------------------------------");
        System.out.println();
    }

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////                              Evaluate-Board-Benchmarks                                ////////////
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////
    public static void benchmarkEvaluateBoardStart(){
        Bitboard b = new Bitboard();
        b.initPieceBitboards();

        long startTime = System.nanoTime();
        b.evaluateBoard(true);
        long endTime = System.nanoTime(); // Endzeit
        long duration = endTime - startTime; // Dauer in Nanosekunden

        System.out.println("------------------------BenchmarkEvaluateBoardStart------------------------");
        System.out.println("Dauer zur Findung aller möglichen Moves: " + duration + " Nanosekunden");
        System.out.println("Dauer zur Findung aller möglichen Moves: " + (duration / 1_000_000) + " Millisekunden");
        System.out.println("---------------------------------------------------------------------------");
        System.out.println();
    }

    public static void benchmarkEvaluateBoardMidGame(){
        Bitboard b = new Bitboard();
        b.buildBoard(midGame);

        long startTime = System.nanoTime();
        b.evaluateBoard(true);
        long endTime = System.nanoTime(); // Endzeit
        long duration = endTime - startTime; // Dauer in Nanosekunden

        System.out.println("------------------------BenchmarkEvaluateBoardMidGame------------------------");
        System.out.println("Dauer zur Findung aller möglichen Moves: " + duration + " Nanosekunden");
        System.out.println("Dauer zur Findung aller möglichen Moves: " + (duration / 1_000_000) + " Millisekunden");
        System.out.println("---------------------------------------------------------------------------");
        System.out.println();
    }

    public static void benchmarkEvaluateBoardEndGame(){
        Bitboard b = new Bitboard();
        b.buildBoard(endGame);

        long startTime = System.nanoTime();
        b.evaluateBoard(false);
        long endTime = System.nanoTime(); // Endzeit
        long duration = endTime - startTime; // Dauer in Nanosekunden

        System.out.println("------------------------BenchmarkEvaluateBoardMidGame------------------------");
        System.out.println("Dauer zur Findung aller möglichen Moves: " + duration + " Nanosekunden");
        System.out.println("Dauer zur Findung aller möglichen Moves: " + (duration / 1_000_000) + " Millisekunden");
        System.out.println("---------------------------------------------------------------------------");
        System.out.println();
    }


///////////////////////////////////////////////////////////////////////////////////////////////////////////////
////////////                              KI-Matches                                               ////////////
///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    /**
     * Beide Spieler sind KI
     * Keine Zeitbegrenzung
     * */
    public static void KiVsKi(){
        Bitboard b = new Bitboard();
        b.initPieceBitboards();

        while (!b.gameOver){
            b.printBoard();
            System.out.println();
            System.out.println();
            if (b.blauAmZug){
                System.out.println("Blau ist am Zug");
                AlphaBetaOld ai = new AlphaBetaOld(7, true);
                int[] bestMove = ai.findBestMove(b);
                System.out.println("Gewählter Move: " + b.getZugNotation(false,bestMove[0],bestMove[1]));
                System.out.println("Nodes evaluated: "+ai.getNodesEvaluated());
                b.makeMove2(bestMove);


            }else {
                System.out.println("Rot ist am Zug");
                AlphaBetaOld ai = new AlphaBetaOld(7, false);
                int[] bestMove = ai.findBestMove(b);
                System.out.println("Gewählter Move: " + b.getZugNotation(false,bestMove[0],bestMove[1]));
                System.out.println("Nodes evaluated: "+ai.getNodesEvaluated());
                b.makeMove2(bestMove);
            }

        }
        b.printBoard();
        if (b.blueWon){
            System.out.println("Blau hat Gewonnen");
        }else {
            System.out.println("Rot hat Gewonnen");
        }
    }


    public static void OldKiVSNewKI(){
        Bitboard b = new Bitboard();
        b.initPieceBitboards();

        while (!b.gameOver){
            b.printBoard();
            System.out.println();
            System.out.println();
            if (b.blauAmZug){
                System.out.println("Alte KI ist am Zug");
                AlphaBetaOld ai = new AlphaBetaOld(7,true);
                int[] bestMove = ai.findBestMove(b);
                System.out.println("Gewählter Move: " + b.getZugNotation(false,bestMove[0],bestMove[1]));
                b.makeMove2(bestMove);


            }else {
                System.out.println("Neue KI ist am Zug");
                AlphaBetaNew ai = new AlphaBetaNew(7,false);
                int[] bestMove = ai.findBestMove(b);
                System.out.println("Gewählter Move: " + b.getZugNotation(false,bestMove[0],bestMove[1]));
                b.makeMove2(bestMove);
            }

        }
        b.printBoard();
        if (b.blueWon){
            System.out.println("Alte KI hat Gewonnen");
        }else {
            System.out.println("Neue KI hat Gewonnen");
        }
    }

    /**
     * Beide Spieler sind KI
     * Zeitbegrenzung auf 2min jeweils pro Spieler
     * */
    public static void KiVsKiTimeControlled() {
        Bitboard b = new Bitboard();
        b.initPieceBitboards();

        long totalTimePerSide = 120_000_000_000L; // 2 Minuten in Nanosekunden
        long blueTimeLeft = totalTimePerSide;
        long redTimeLeft = totalTimePerSide;

        while (!b.gameOver) {
            b.printBoard();
            System.out.println();

            if (b.blauAmZug) {
                System.out.println("Blau ist am Zug. Verbleibende Zeit: " + (blueTimeLeft / 1_000_000_000) + " s");
                AlphaBetaOld ai = new AlphaBetaOld(7, true);

                long startTime = System.nanoTime();
                int[] bestMove = ai.findBestMove(b, blueTimeLeft);
                long timeTaken = System.nanoTime() - startTime;
                blueTimeLeft -= timeTaken;

                if (blueTimeLeft <= 0) {
                    System.out.println("Blau ist die Zeit ausgegangen. Rot gewinnt!");
                    break;
                }

                System.out.println("Gewählter Move: " + b.getZugNotation(false, bestMove[0], bestMove[1]));
                b.makeMove2(bestMove);

            } else {
                System.out.println("Rot ist am Zug. Verbleibende Zeit: " + (redTimeLeft / 1_000_000_000) + " s");
                AlphaBetaOld ai = new AlphaBetaOld(7, false);

                long startTime = System.nanoTime();
                int[] bestMove = ai.findBestMove(b, redTimeLeft);
                long timeTaken = System.nanoTime() - startTime;
                redTimeLeft -= timeTaken;

                if (redTimeLeft <= 0) {
                    System.out.println("Rot ist die Zeit ausgegangen. Blau gewinnt!");
                    break;
                }

                System.out.println("Gewählter Move: " + b.getZugNotation(false, bestMove[0], bestMove[1]));
                b.makeMove2(bestMove);
            }
        }

        b.printBoard();
        if (!b.gameOver) return; // Partie wurde durch Zeitabbruch beendet

        if (b.blueWon) {
            System.out.println("Blau hat gewonnen");
        } else {
            System.out.println("Rot hat gewonnen");
        }
    }


    /**
     * Beide Spieler sind KI
     * Zeitbegrenzung auf 2min jeweils pro Spieler
     * */
    public static void NewKiVSNewKiTimeControlled() {
        Bitboard b = new Bitboard();
        b.initPieceBitboards();

        long totalTimePerSide = 120_000_000_000L; // 2 Minuten in Nanosekunden
        long blueTimeLeft = totalTimePerSide;
        long redTimeLeft = totalTimePerSide;

        while (!b.gameOver) {
            b.printBoard();
            System.out.println();

            if (b.blauAmZug) {
                System.out.println("Blau ist am Zug. Verbleibende Zeit: " + (blueTimeLeft / 1_000_000_000) + " s");
                AlphaBetaNew ai = new AlphaBetaNew(8, true);

                long startTime = System.nanoTime();
                int[] bestMove = ai.findBestMove(b, blueTimeLeft);
                long timeTaken = System.nanoTime() - startTime;
                blueTimeLeft -= timeTaken;

                if (blueTimeLeft <= 0) {
                    System.out.println("Blau ist die Zeit ausgegangen. Rot gewinnt!");
                    break;
                }

                System.out.println("Gewählter Move: " + b.getZugNotation(false, bestMove[0], bestMove[1]));
                b.makeMove2(bestMove);

            } else {
                System.out.println("Rot ist am Zug. Verbleibende Zeit: " + (redTimeLeft / 1_000_000_000) + " s");
                AlphaBetaNew ai = new AlphaBetaNew(8, false);

                long startTime = System.nanoTime();
                int[] bestMove = ai.findBestMove(b, redTimeLeft);
                long timeTaken = System.nanoTime() - startTime;
                redTimeLeft -= timeTaken;

                if (redTimeLeft <= 0) {
                    System.out.println("Rot ist die Zeit ausgegangen. Blau gewinnt!");
                    break;
                }

                System.out.println("Gewählter Move: " + b.getZugNotation(false, bestMove[0], bestMove[1]));
                b.makeMove2(bestMove);
            }
        }

        b.printBoard();
        if (!b.gameOver) return; // Partie wurde durch Zeitabbruch beendet

        if (b.blueWon) {
            System.out.println("Blau hat gewonnen");
        } else {
            System.out.println("Rot hat gewonnen");
        }
    }
    /**
     * KI gegen Client mit User-input
     * Zeitbegrenzung auf 2min jeweils pro Spieler
     * */
    public static void KiVsHumanTimeControlled() {
        Bitboard b = new Bitboard();
        b.initPieceBitboards();

        long totalTimePerSide = 120_000_000_000L; // 2 Minuten in Nanosekunden
        long blueTimeLeft = totalTimePerSide;
        long redTimeLeft = totalTimePerSide;

        while (!b.gameOver) {
            b.printBoard();
            System.out.println();

            if (b.blauAmZug) {
                System.out.println("Blau ist am Zug. Verbleibende Zeit: " + (blueTimeLeft / 1_000_000_000) + " s");


                long startTime = System.nanoTime();
                int[] bestMove = b.selectMove(true,b.getAllMoves(true));
                long timeTaken = System.nanoTime() - startTime;
                blueTimeLeft -= timeTaken;

                if (blueTimeLeft <= 0) {
                    System.out.println("Blau ist die Zeit ausgegangen. Rot gewinnt!");
                    break;
                }

                System.out.println("Gewählter Move: " + b.getZugNotation(false, bestMove[0], bestMove[1]));
                b.makeMove2(bestMove);

            } else {
                System.out.println("Rot ist am Zug. Verbleibende Zeit: " + (redTimeLeft / 1_000_000_000) + " s");
                AlphaBetaOld ai = new AlphaBetaOld(7, false);

                long startTime = System.nanoTime();
                int[] bestMove = ai.findBestMove(b, redTimeLeft);
                long timeTaken = System.nanoTime() - startTime;
                redTimeLeft -= timeTaken;

                if (redTimeLeft <= 0) {
                    System.out.println("Rot ist die Zeit ausgegangen. Blau gewinnt!");
                    break;
                }

                System.out.println("Gewählter Move: " + b.getZugNotation(false, bestMove[0], bestMove[1]));
                b.makeMove2(bestMove);
            }
        }

        b.printBoard();
        if (!b.gameOver) return; // Partie wurde durch Zeitabbruch beendet

        if (b.blueWon) {
            System.out.println("Blau hat gewonnen");
        } else {
            System.out.println("Rot hat gewonnen");
        }
    }

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////                              Kleine Benchmarks                                        ////////////
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////
    public static void testAI(String board){
        Bitboard b = new Bitboard();
        b.buildBoard(board);
        b.printBoard();
        boolean blau = board.charAt(board.length()-1)=='b'; // oder false für rote KI
        int maxDepth = 1;
        AlphaBetaOld ai = new AlphaBetaOld(maxDepth, blau);
        int[] bestMove = ai.findBestMove(b);
        System.out.println("Bester move: "+b.getZugNotation(false,bestMove[0],bestMove[1]));
    }

    public static void getMoveTime(){
        Bitboard b = new Bitboard();
        b.initPieceBitboards();
        b.printBoard();
        boolean blau = true; // oder false für rote KI
        int maxDepth = 6;
        AlphaBetaNew ai = new AlphaBetaNew(maxDepth, blau);
        int[] bestMove = ai.findBestMove(b);

        long startTime = System.nanoTime();
        ai = new AlphaBetaNew(maxDepth, blau);
        bestMove = ai.findBestMove(b);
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

    public static void getPerftCustomBoard(String board, int depth){
        Bitboard b = new Bitboard();
        b.buildBoard(board);
        b.printBoard();
        boolean blau = board.charAt(board.length()-1)=='b'; // oder false für rote KI
        AlphaBetaOld ai = new AlphaBetaOld(depth, blau);
        ai.runPerft(b,depth,blau);
        int[] move = ai.findBestMove(b);
        System.out.println("Bester Zug: "+b.getZugNotation(false,move[0],move[1]));
    }

    public static void getPerft(int depth){
        Bitboard b = new Bitboard();
        b.initPieceBitboards();
        b.printBoard();
        boolean blau = true; // oder false für rote KI

        AlphaBetaOld ai = new AlphaBetaOld(depth, blau);
        ai.runPerft(b,6,blau);
    }



    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////                              Main                                                     ////////////
    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////
    public static void main(String[] args) {
        //NewKiVSNewKiTimeControlled();


        Bitboard b = new Bitboard();
        b.initPieceBitboards();
        b.printBoard();
    }

}






