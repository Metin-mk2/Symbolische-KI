package Prototyp2;

public class Benchmarks{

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
}
