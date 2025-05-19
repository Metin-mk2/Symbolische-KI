package Prototyp2;

public class Benchmarks{

///////////////////////////////////////////////////////////////////////////////////////////////////////////////
////////////                              Benchmarks                                              ////////////
///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    static final String midGame="7/2r4RG3/3r13/7/7/2b11b32/1b21BG3 b";
    static final String endGame = "3RG1r1r1/2r14/3r43/7/7/2b34/1b21BG1b21 r";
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

    public static void benchmarkMinimaxStart(){
        Bitboard b = new Bitboard();
        b.initPieceBitboards();
        b.printBoard();
        boolean blau = true; // oder false für rote KI
        long startTime = System.nanoTime();
        int maxDepth = 5;
        AlphaBeta ai = new AlphaBeta(maxDepth, blau);
        int[] bestMove = ai.findBestMove(b);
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
        int[] bestMove = ai.findBestMove(b);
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
        int[] bestMove = ai.findBestMove(b);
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

    public static void testAI(String board){
        Bitboard b = new Bitboard();
        b.buildBoard(board);
        b.printBoard();
        boolean blau = board.charAt(board.length()-1)=='b'; // oder false für rote KI
        int maxDepth = 1;
        AlphaBeta ai = new AlphaBeta(maxDepth, blau);
        int[] bestMove = ai.findBestMove(b);
        System.out.println("Bester move: "+b.getZugNotation(false,bestMove[0],bestMove[1]));


    }

    public static void getMoveTime(){
        Bitboard b = new Bitboard();
        b.buildBoard("3RG1r1r1/2r14/3r43/7/7/2b34/1b21BG1b21 r");
        b.printBoard();
        boolean blau = true; // oder false für rote KI
        int maxDepth = 5;
        AlphaBeta ai = new AlphaBeta(maxDepth, blau);
        int[] bestMove = ai.findBestMove(b);
        long startTime = System.nanoTime();
        b.makeMove2(bestMove);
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
                int[] bestMove = ai.findBestMove(b);
                System.out.println("Gewählter Move: " + b.getZugNotation(false,bestMove[0],bestMove[1]));
                b.makeMove2(bestMove);


            }else {
                System.out.println("Rot ist am Zug");
                AlphaBeta ai = new AlphaBeta(7, false);
                int[] bestMove = ai.findBestMove(b);
                System.out.println("Gewählter Move: " + b.getZugNotation(false,bestMove[0],bestMove[1]));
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

    public static void getPerftCustomBoard(String board, int depth){
        Bitboard b = new Bitboard();
        b.buildBoard(board);
        b.printBoard();
        boolean blau = board.charAt(board.length()-1)=='b'; // oder false für rote KI
        AlphaBeta ai = new AlphaBeta(depth, blau);
        ai.runPerft(b,depth,blau);
        int[] move = ai.findBestMove(b);
        System.out.println("Bester Zug: "+b.getZugNotation(false,move[0],move[1]));
    }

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

    public static void getPerft(int depth){
        Bitboard b = new Bitboard();
        b.initPieceBitboards();
        b.printBoard();
        boolean blau = true; // oder false für rote KI

        AlphaBeta ai = new AlphaBeta(depth, blau);
        ai.runPerft(b,6,blau);
    }

    //Gleich wie Gruppe U
    public static void main(String[] args) {
        //getPerftCustomBoard("r1r11RG1r1r1/2r11r12/3r13/3b13/7/2b11b12/b1b11BG1b1b1 r");
        //getPerftCustomBoard("RG2b22r1/2r11r12/3r33/7/b22b13/2b11b12/3BG3 r");
        //getPerft();
        //getPerftCustomBoard("r1r11RG1r1r1/2r11r12/3r13/7/3b13/2b11b12/b1b11BG1b1b1 r",5);
//        getPerftCustomBoard("7/7/4b22/7/2RGr1r12/4BG2/7 b",5);
//        getPerftCustomBoard("3RG1r21/4r32/7/r22b13/7/3b23/1b21BGb12 b",5);
//        Bitboard b = new Bitboard();
//        b.buildBoard("RG3r12/7/3r41b22/7/b1b1b11BGb1/b16/7 r");
//        b.printBoard();
//
//        String boardFEN = "RG3r12/7/3r41b22/7/b1b1b11BGb1/b16/7 r";
//        getPerftCustomBoard(boardFEN,5);

        benchmarkEvaluateBoardStart();
        benchmarkEvaluateBoardMidGame();
        benchmarkEvaluateBoardEndGame();
        KiVsKi();


}

}







