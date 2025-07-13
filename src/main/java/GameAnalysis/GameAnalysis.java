package GameAnalysis;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.io.*;
import java.util.*;
import java.util.List;

import org.jfree.chart.*;
import org.jfree.chart.axis.LogarithmicAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.*;
import org.jfree.data.category.*;
import org.jfree.data.statistics.*;
import org.jfree.data.xy.DefaultXYDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

public class GameAnalysis {
    private static String CSV_FILE;
    private static String OUTPUT_FOLDER;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Wähle den zu analysierenden Modus:");
        System.out.println("1. Alte KI (Blau) vs Neue KI (Rot)");
        System.out.println("2. Neue KI (Blau) vs Neue KI (Rot)");
        System.out.print("Auswahl (1/2): ");
        int choice = scanner.nextInt();

        String modeFolder = (choice == 1) ? "OldVsNew" : "NewVsNew";
        CSV_FILE = modeFolder + "/simulation_results.csv";
        OUTPUT_FOLDER = modeFolder + "/Analytische Results";

        new File(OUTPUT_FOLDER).mkdirs();
        List<GameRecord> records = loadGameData();

        System.out.println("\nAnalysiere Daten aus: " + CSV_FILE);
        System.out.println("Speichere Ergebnisse in: " + OUTPUT_FOLDER + "\n");

        System.out.println("=== Grundstatistiken ===");
        printBasicStats(records);

        System.out.println("\n=== Erweiterte Analyse ===");
        analyzeWinCorrelation(records);

        createCharts(records);
    }

    static class GameRecord {
        int gameId;
        String winner;
        int blueMoves;
        int redMoves;
        double blueTime;
        double redTime;
        int blueStartEval;
        long blueNodes;
        long redNodes;

        public GameRecord(int gameId, String winner, int blueMoves, int redMoves,
                          double blueTime, double redTime, int blueStartEval,
                          long blueNodes, long redNodes) {
            this.gameId = gameId;
            this.winner = winner;
            this.blueMoves = blueMoves;
            this.redMoves = redMoves;
            this.blueTime = blueTime;
            this.redTime = redTime;
            this.blueStartEval = blueStartEval;
            this.blueNodes = blueNodes;
            this.redNodes = redNodes;
        }

        public int getTotalMoves() {
            return blueMoves + redMoves;
        }
    }

    private static List<GameRecord> loadGameData() {
        List<GameRecord> records = new ArrayList<>();
        final int MAX_MOVES = 30000;

        try (BufferedReader br = new BufferedReader(new FileReader(CSV_FILE))) {
            String line;
            boolean firstLine = true;

            while ((line = br.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }

                String[] values = line.split(",");
                if (values.length >= 7) {
                    try {
                        int gameId = Integer.parseInt(values[0].trim());
                        String winner = values[1].trim();
                        int blueMoves = Integer.parseInt(values[2].trim());
                        int redMoves = Integer.parseInt(values[3].trim());

                        int totalMoves = blueMoves + redMoves;
                        if (totalMoves > MAX_MOVES) continue;

                        double blueTime = Double.parseDouble(values[4].trim());
                        double redTime = Double.parseDouble(values[5].trim());
                        int blueEval = Integer.parseInt(values[6].trim());

                        long blueNodes = values.length > 7 ? Long.parseLong(values[7].trim()) : 0;
                        long redNodes = values.length > 8 ? Long.parseLong(values[8].trim()) : 0;

                        records.add(new GameRecord(
                                gameId, winner,
                                blueMoves, redMoves,
                                blueTime, redTime,
                                blueEval,
                                blueNodes, redNodes));
                    } catch (NumberFormatException e) {
                        System.err.println("Fehler beim Parsen: " + line);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Fehler beim Lesen der CSV-Datei: " + e.getMessage());
        }

        return records;
    }

    private static void printBasicStats(List<GameRecord> records) {
        if (records.isEmpty()) return;

        long blueWins = records.stream().filter(r -> r.winner.equalsIgnoreCase("Blue")).count();
        long redWins = records.size() - blueWins;

        double avgMoves = records.stream().mapToInt(GameRecord::getTotalMoves).average().orElse(0);
        double avgBlueTime = records.stream().mapToDouble(r -> r.blueTime).average().orElse(0);
        double avgRedTime = records.stream().mapToDouble(r -> r.redTime).average().orElse(0);
        double avgEval = records.stream().mapToInt(r -> r.blueStartEval).average().orElse(0);
        double avgBlueNodes = records.stream().mapToLong(r -> r.blueNodes).average().orElse(0);
        double avgRedNodes = records.stream().mapToLong(r -> r.redNodes).average().orElse(0);

        System.out.printf("Anzahl Spiele: %d\n", records.size());
        System.out.printf("Blau Siege: %d (%.1f%%)\n", blueWins, 100.0 * blueWins / records.size());
        System.out.printf("Rot Siege: %d (%.1f%%)\n", redWins, 100.0 * redWins / records.size());
        System.out.printf("Durchschn. Züge: %.1f\n", avgMoves);
        System.out.printf("Durchschn. Blau Zeit: %.1fs\n", avgBlueTime);
        System.out.printf("Durchschn. Rot Zeit: %.1fs\n", avgRedTime);
        System.out.printf("Durchschn. Startbewertung: %.1f\n", avgEval);
        System.out.printf("Durchschn. Blau Knoten: %.1f Mio\n", avgBlueNodes/1_000_000);
        System.out.printf("Durchschn. Rot Knoten: %.1f Mio\n", avgRedNodes/1_000_000);

        System.out.println("\nTop 5 längste Spiele:");
        records.stream()
                .sorted((a,b) -> Integer.compare(b.getTotalMoves(), a.getTotalMoves()))
                .limit(5)
                .forEach(r -> System.out.printf("Spiel %d: %d Züge (%s gewinnt, Blau: %.1fs, Rot: %.1fs)\n",
                        r.gameId, r.getTotalMoves(), r.winner, r.blueTime, r.redTime));
    }

    private static void analyzeWinCorrelation(List<GameRecord> records) {
        if (records.isEmpty()) return;

        long blueWins = records.stream().filter(r -> r.winner.equalsIgnoreCase("Blue")).count();
        long redWins = records.size() - blueWins;

        // Startbewertungsanalyse für beide Seiten
        System.out.println("\n=== Startbewertungsanalyse ===");

        // Für Blau-Siege vs Blau-Niederlagen
        double blueWinEvalAvg = records.stream()
                .filter(r -> r.winner.equalsIgnoreCase("Blue"))
                .mapToInt(r -> r.blueStartEval)
                .average().orElse(0);

        double blueLoseEvalAvg = records.stream()
                .filter(r -> r.winner.equalsIgnoreCase("Red"))
                .mapToInt(r -> r.blueStartEval)
                .average().orElse(0);

        System.out.printf("Blau - Startbewertung bei Siegen: %.1f\n", blueWinEvalAvg);
        System.out.printf("Blau - Startbewertung bei Niederlagen: %.1f\n", blueLoseEvalAvg);
        System.out.printf("Differenz: %.1f\n", blueWinEvalAvg - blueLoseEvalAvg);

        // Für Rot-Siege vs Rot-Niederlagen (umgekehrte Perspektive)
        double redWinEvalAvg = records.stream()
                .filter(r -> r.winner.equalsIgnoreCase("Red"))
                .mapToInt(r -> -r.blueStartEval) // Rot-Perspektive ist inverse Bewertung
                .average().orElse(0);

        double redLoseEvalAvg = records.stream()
                .filter(r -> r.winner.equalsIgnoreCase("Blue"))
                .mapToInt(r -> -r.blueStartEval)
                .average().orElse(0);

        System.out.printf("\nRot - Startbewertung bei Siegen: %.1f\n", redWinEvalAvg);
        System.out.printf("Rot - Startbewertung bei Niederlagen: %.1f\n", redLoseEvalAvg);
        System.out.printf("Differenz: %.1f\n", redWinEvalAvg - redLoseEvalAvg);

        // Korrelation zwischen Startbewertung und Gewinn für Blau
        double evalSum = records.stream().mapToInt(r -> r.blueStartEval).sum();
        double winSum = blueWins;
        double n = records.size();

        double numerator = n * records.stream()
                .mapToDouble(r -> r.blueStartEval * (r.winner.equalsIgnoreCase("Blue") ? 1 : 0))
                .sum() - evalSum * winSum;

        double denominator = Math.sqrt(
                (n * records.stream().mapToDouble(r -> Math.pow(r.blueStartEval, 2)).sum() - Math.pow(evalSum, 2)) *
                        (n * winSum - Math.pow(winSum, 2))
        );

        double correlation = denominator != 0 ? numerator / denominator : 0;
        System.out.printf("\nKorrelation Startbewertung-Gewinn (Blau): %.2f\n", correlation);

        // Knotenanalyse für beide Spieler
        System.out.println("\n=== Knotenanalyse ===");

        // Blau Knoten
        double blueWinNodesAvg = records.stream()
                .filter(r -> r.winner.equalsIgnoreCase("Blue"))
                .mapToLong(r -> r.blueNodes)
                .average().orElse(0);

        double blueLoseNodesAvg = records.stream()
                .filter(r -> r.winner.equalsIgnoreCase("Red"))
                .mapToLong(r -> r.blueNodes)
                .average().orElse(0);

        System.out.printf("Blau - Knoten bei Siegen: %.1f Mio\n", blueWinNodesAvg/1_000_000);
        System.out.printf("Blau - Knoten bei Niederlagen: %.1f Mio\n", blueLoseNodesAvg/1_000_000);
        System.out.printf("Differenz: %.1f Mio\n", (blueWinNodesAvg - blueLoseNodesAvg)/1_000_000);

        // Rot Knoten
        double redWinNodesAvg = records.stream()
                .filter(r -> r.winner.equalsIgnoreCase("Red"))
                .mapToLong(r -> r.redNodes)
                .average().orElse(0);

        double redLoseNodesAvg = records.stream()
                .filter(r -> r.winner.equalsIgnoreCase("Blue"))
                .mapToLong(r -> r.redNodes)
                .average().orElse(0);

        System.out.printf("\nRot - Knoten bei Siegen: %.1f Mio\n", redWinNodesAvg/1_000_000);
        System.out.printf("Rot - Knoten bei Niederlagen: %.1f Mio\n", redLoseNodesAvg/1_000_000);
        System.out.printf("Differenz: %.1f Mio\n", (redWinNodesAvg - redLoseNodesAvg)/1_000_000);

        // Zeitanalyse für beide Spieler
        System.out.println("\n=== Zeitanalyse ===");

        // Blau Zeit
        double blueWinTimeAvg = records.stream()
                .filter(r -> r.winner.equalsIgnoreCase("Blue"))
                .mapToDouble(r -> r.blueTime)
                .average().orElse(0);

        double blueLoseTimeAvg = records.stream()
                .filter(r -> r.winner.equalsIgnoreCase("Red"))
                .mapToDouble(r -> r.blueTime)
                .average().orElse(0);

        System.out.printf("Blau - Zeit bei Siegen: %.1fs\n", blueWinTimeAvg);
        System.out.printf("Blau - Zeit bei Niederlagen: %.1fs\n", blueLoseTimeAvg);
        System.out.printf("Differenz: %.1fs\n", blueWinTimeAvg - blueLoseTimeAvg);

        // Rot Zeit
        double redWinTimeAvg = records.stream()
                .filter(r -> r.winner.equalsIgnoreCase("Red"))
                .mapToDouble(r -> r.redTime)
                .average().orElse(0);

        double redLoseTimeAvg = records.stream()
                .filter(r -> r.winner.equalsIgnoreCase("Blue"))
                .mapToDouble(r -> r.redTime)
                .average().orElse(0);

        System.out.printf("\nRot - Zeit bei Siegen: %.1fs\n", redWinTimeAvg);
        System.out.printf("Rot - Zeit bei Niederlagen: %.1fs\n", redLoseTimeAvg);
        System.out.printf("Differenz: %.1fs\n", redWinTimeAvg - redLoseTimeAvg);
    }

    private static void createCharts(List<GameRecord> records) {
        createWinDistributionChart(records);
        createMovesHistogram(records);
        createEvalScatterPlot(records);
        createTimeUsageChart(records);
        createNodesComparisonChart(records);
        createEvalWinRateChart(records);
    }

    private static void createWinDistributionChart(List<GameRecord> records) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        long blueWins = records.stream().filter(r -> r.winner.equalsIgnoreCase("Blue")).count();
        long redWins = records.size() - blueWins;

        dataset.addValue(blueWins, "Siege", "Blau");
        dataset.addValue(redWins, "Siege", "Rot");

        JFreeChart chart = ChartFactory.createBarChart(
                "Siegesverteilung",
                "Farbe",
                "Anzahl Siege",
                dataset
        );

        saveChart(chart, "win_distribution.png");
    }

    private static void createMovesHistogram(List<GameRecord> records) {
        HistogramDataset dataset = new HistogramDataset();
        double[] movesData = records.stream().mapToDouble(GameRecord::getTotalMoves).toArray();

        dataset.addSeries("Zuganzahl", movesData, 20);

        JFreeChart chart = ChartFactory.createHistogram(
                "Verteilung der Zuganzahlen",
                "Züge pro Spiel",
                "Häufigkeit",
                dataset
        );

        saveChart(chart, "moves_histogram.png");
    }

    private static void createEvalScatterPlot(List<GameRecord> records) {
        XYSeriesCollection dataset = new XYSeriesCollection();

        XYSeries blueWins = new XYSeries("Blau Siege");
        XYSeries redWins = new XYSeries("Rot Siege");

        records.forEach(r -> {
            if (r.winner.equalsIgnoreCase("Blue")) {
                blueWins.add(r.blueStartEval, Math.max(1, r.getTotalMoves()));
            } else {
                redWins.add(r.blueStartEval, Math.max(1, r.getTotalMoves()));
            }
        });

        dataset.addSeries(blueWins);
        dataset.addSeries(redWins);

        JFreeChart chart = ChartFactory.createScatterPlot(
                "Startbewertung vs. Zuganzahl (logarithmisch)",
                "Startbewertung Blau",
                "Zuganzahl (logarithmisch)",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        XYPlot plot = chart.getXYPlot();
        LogarithmicAxis logAxis = new LogarithmicAxis("Zuganzahl (log)");
        logAxis.setAllowNegativesFlag(false);
        logAxis.setAutoRangeIncludesZero(false);
        plot.setRangeAxis(logAxis);

        plot.getRenderer().setSeriesPaint(0, new Color(0, 0, 255, 100));
        plot.getRenderer().setSeriesPaint(1, new Color(255, 0, 0, 100));
        plot.getRenderer().setSeriesShape(0, new Ellipse2D.Double(-2, -2, 4, 4));
        plot.getRenderer().setSeriesShape(1, new Ellipse2D.Double(-2, -2, 4, 4));

        saveChart(chart, "eval_scatter_log.png");
    }

    private static void createTimeUsageChart(List<GameRecord> records) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        double avgBlueTime = records.stream().mapToDouble(r -> r.blueTime).average().orElse(0);
        double avgRedTime = records.stream().mapToDouble(r -> r.redTime).average().orElse(0);

        dataset.addValue(avgBlueTime, "Durchschnitt", "Blau");
        dataset.addValue(avgRedTime, "Durchschnitt", "Rot");

        JFreeChart chart = ChartFactory.createBarChart(
                "Durchschnittliche Zeitnutzung pro Spieler",
                "Spieler",
                "Zeit (Sekunden)",
                dataset
        );

        saveChart(chart, "time_usage.png");
    }

    private static void createNodesComparisonChart(List<GameRecord> records) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        double avgBlueNodes = records.stream().mapToLong(r -> r.blueNodes).average().orElse(0);
        double avgRedNodes = records.stream().mapToLong(r -> r.redNodes).average().orElse(0);

        dataset.addValue(avgBlueNodes/1_000_000, "Durchschnitt", "Blau (Mio)");
        dataset.addValue(avgRedNodes/1_000_000, "Durchschnitt", "Rot (Mio)");

        JFreeChart chart = ChartFactory.createBarChart(
                "Durchschnittlich evaluierte Knoten",
                "Spieler",
                "Anzahl Knoten (in Millionen)",
                dataset
        );

        saveChart(chart, "nodes_comparison.png");
    }

    private static void createEvalWinRateChart(List<GameRecord> records) {
        Map<Integer, Double[]> evalRanges = new TreeMap<>();
        int step = 50;

        for (int i = -500; i <= 500; i += step) {
            final int min = i;
            final int max = i + step;

            List<GameRecord> inRange = records.stream()
                    .filter(r -> r.blueStartEval >= min && r.blueStartEval < max)
                    .toList();

            if (!inRange.isEmpty()) {
                double blueWinRate = inRange.stream()
                        .filter(r -> r.winner.equalsIgnoreCase("Blue"))
                        .count() / (double) inRange.size();

                evalRanges.put(i, new Double[]{blueWinRate * 100, (1 - blueWinRate) * 100});
            }
        }

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        evalRanges.forEach((range, rates) -> {
            dataset.addValue(rates[0], "Blau Siege", range + "-" + (range + step));
            dataset.addValue(rates[1], "Rot Siege", range + "-" + (range + step));
        });

        JFreeChart chart = ChartFactory.createStackedBarChart(
                "Gewinnrate nach Startbewertung",
                "Startbewertung (Blau)",
                "Gewinnrate (%)",
                dataset
        );

        CategoryPlot plot = chart.getCategoryPlot();
        plot.getRenderer().setSeriesPaint(0, Color.BLUE);
        plot.getRenderer().setSeriesPaint(1, Color.RED);

        saveChart(chart, "eval_winrate.png");
    }



    private static void saveChart(JFreeChart chart, String filename) {
        try {
            File outputFile = new File(OUTPUT_FOLDER, filename);
            ChartUtils.saveChartAsPNG(outputFile, chart, 800, 600);
            System.out.println("Diagramm gespeichert als: " + outputFile.getPath());
        } catch (IOException e) {
            System.err.println("Fehler beim Speichern des Diagramms: " + e.getMessage());
        }
    }
}