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
    private static final String CSV_FILE = "simulation_results.csv";
    private static final String OUTPUT_FOLDER = "Analysis Results";

    public static void main(String[] args) {
        new File(OUTPUT_FOLDER).mkdirs();

        List<GameRecord> records = loadGameData();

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
        //Game,Winner,BlueMoves,RedMoves,BlueTime_s,RedTime_s,BlueStartEval,BlueNodes,RedNodes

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
        final int MAX_MOVES = 30000; // Maximale Anzahl an Zügen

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

                        // Filtere Spiele mit mehr als MAX_MOVES Zügen heraus
                        int totalMoves = blueMoves + redMoves;
                        if (totalMoves > MAX_MOVES) {
                            continue; // Überspringe diesen Datensatz
                        }

                        double blueTime = Double.parseDouble(values[4].trim());
                        double redTime = Double.parseDouble(values[5].trim());
                        int blueEval = Integer.parseInt(values[6].trim());

                        // Nodes aus den zusätzlichen Spalten lesen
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
                        e.printStackTrace();
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Fehler beim Lesen der CSV-Datei: " + e.getMessage());
            e.printStackTrace();
        }

        return records;
    }

    private static void printBasicStats(List<GameRecord> records) {
        if (records.isEmpty()) return;

        long blueWins = records.stream().filter(r -> r.winner.equalsIgnoreCase("Blue")).count();
        long redWins = records.size() - blueWins;

        // Change moves to getTotalMoves()
        double avgMoves = records.stream().mapToInt(r -> r.getTotalMoves()).average().orElse(0);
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
        // Calculate blueWins here
        long blueWins = records.stream().filter(r -> r.winner.equalsIgnoreCase("Blue")).count();

        double blueWinEvalAvg = records.stream()
                .filter(r -> r.winner.equalsIgnoreCase("Blue"))
                .mapToInt(r -> r.blueStartEval)
                .average().orElse(0);

        double redWinEvalAvg = records.stream()
                .filter(r -> r.winner.equalsIgnoreCase("Red"))
                .mapToInt(r -> r.blueStartEval)
                .average().orElse(0);

        System.out.printf("\nDurchschn. Startbewertung bei Blau-Siegen: %.1f\n", blueWinEvalAvg);
        System.out.printf("Durchschn. Startbewertung bei Rot-Siegen: %.1f\n", redWinEvalAvg);
        System.out.printf("Bewertungsdifferenz: %.1f\n", blueWinEvalAvg - redWinEvalAvg);


        System.out.printf("\nDurchschn. Startbewertung bei Blau-Siegen: %.1f\n", blueWinEvalAvg);
        System.out.printf("Durchschn. Startbewertung bei Rot-Siegen: %.1f\n", redWinEvalAvg);
        System.out.printf("Bewertungsdifferenz: %.1f\n", blueWinEvalAvg - redWinEvalAvg);

        // Korrelationskoeffizient
        double evalSum = records.stream().mapToInt(r -> r.blueStartEval).sum();
        double winSum = records.stream().mapToInt(r -> r.winner.equalsIgnoreCase("Blue") ? 1 : 0).sum();
        double n = records.size();

        double numerator = n * records.stream()
                .mapToDouble(r -> r.blueStartEval * (r.winner.equalsIgnoreCase("Blue") ? 1 : 0))
                .sum() - evalSum * winSum;

        double denominator = Math.sqrt(
                (n * records.stream().mapToDouble(r -> Math.pow(r.blueStartEval, 2)).sum() - Math.pow(evalSum, 2)) *
                        (n * winSum - Math.pow(winSum, 2))
        );

        double correlation = numerator / denominator;
        System.out.printf("Korrelation Startbewertung-Gewinn: %.2f\n", correlation);

        // Neue Korrelationsanalysen
        double blueWinNodesAvg = records.stream()
                .filter(r -> r.winner.equalsIgnoreCase("Blue"))
                .mapToLong(r -> r.blueNodes)
                .average().orElse(0);

        double redWinNodesAvg = records.stream()
                .filter(r -> r.winner.equalsIgnoreCase("Red"))
                .mapToLong(r -> r.blueNodes)
                .average().orElse(0);

        System.out.printf("\nDurchschn. Blau Knoten bei Siegen: %.1f Mio\n", blueWinNodesAvg/1_000_000);
        System.out.printf("Durchschn. Blau Knoten bei Niederlagen: %.1f Mio\n", redWinNodesAvg/1_000_000);

        // Korrelation zwischen Knotenanzahl und Gewinn
        double nodesSum = records.stream().mapToLong(r -> r.blueNodes).sum();

        double nodesNumerator = records.size() * records.stream()
                .mapToDouble(r -> r.blueNodes * (r.winner.equalsIgnoreCase("Blue") ? 1 : 0))
                .sum() - nodesSum * blueWins;

        double nodesDenominator = Math.sqrt(
                (records.size() * records.stream().mapToDouble(r -> Math.pow(r.blueNodes, 2)).sum() - Math.pow(nodesSum, 2)) *
                        (records.size() * blueWins - Math.pow(blueWins, 2))
        );

        double nodesCorrelation = nodesNumerator / nodesDenominator;
        System.out.printf("Korrelation Blau-Knoten-Gewinn: %.2f\n", nodesCorrelation);
    }

    private static void createCharts(List<GameRecord> records) {
        createWinDistributionChart(records);
        createMovesHistogram(records);
        createEvalScatterPlot(records);
        createTimeUsageChart(records);
        createNodesComparisonChart(records);
        createNodesOverTimeChart(records);
        createEvalWinRateChart(records);
        createNodesWinCorrelationChart(records);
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

    private static void createNodesOverTimeChart(List<GameRecord> records) {
        XYSeriesCollection dataset = new XYSeriesCollection();

        XYSeries blueSeries = new XYSeries("Blau");
        XYSeries redSeries = new XYSeries("Rot");

        records.stream()
                .sorted(Comparator.comparingInt(r -> r.gameId))
                .forEach(r -> {
                    blueSeries.add(r.gameId, r.blueNodes);
                    redSeries.add(r.gameId, r.redNodes);
                });

        dataset.addSeries(blueSeries);
        dataset.addSeries(redSeries);

        JFreeChart chart = ChartFactory.createXYLineChart(
                "Evaluierte Knoten über die Spiele",
                "Spiel-ID",
                "Anzahl Knoten",
                dataset
        );

        saveChart(chart, "nodes_over_time.png");
    }

    private static void createEvalWinRateChart(List<GameRecord> records) {
        // Gruppiere die Startbewertungen in Bereiche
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

        // Farben explizit setzen
        CategoryPlot plot = chart.getCategoryPlot();
        plot.getRenderer().setSeriesPaint(0, Color.BLUE);  // Erste Serie (Blau Siege) wird blau
        plot.getRenderer().setSeriesPaint(1, Color.RED);   // Zweite Serie (Rot Siege) wird rot

        saveChart(chart, "eval_winrate.png");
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
        // Change to getTotalMoves()
        double[] movesData = records.stream().mapToDouble(r -> r.getTotalMoves()).toArray();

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
                blueWins.add(r.blueStartEval, Math.max(1, r.getTotalMoves())); // min 1 für log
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

        // Logarithmische Y-Achse
        LogarithmicAxis logAxis = new LogarithmicAxis("Zuganzahl (log)");
        logAxis.setAllowNegativesFlag(false);
        logAxis.setAutoRangeIncludesZero(false);
        plot.setRangeAxis(logAxis);

        // Styling
        plot.getRenderer().setSeriesPaint(0, new Color(0, 0, 255, 100)); // Blau
        plot.getRenderer().setSeriesPaint(1, new Color(255, 0, 0, 100)); // Rot
        plot.getRenderer().setSeriesShape(0, new Ellipse2D.Double(-2, -2, 4, 4));
        plot.getRenderer().setSeriesShape(1, new Ellipse2D.Double(-2, -2, 4, 4));

        saveChart(chart, "eval_scatter_log.png");
    }


    private static JFreeChart createScatterChart(XYSeriesCollection dataset, String title) {
        JFreeChart chart = ChartFactory.createScatterPlot(
                title + " - Startbewertung vs. Zuganzahl",
                "Startbewertung Blau",
                "Zuganzahl",
                dataset
        );
        // Styling wie oben...
        return chart;
    }

    private static void createNodesWinCorrelationChart(List<GameRecord> records) {
        // Gruppiere die Knotenanzahlen in Bereiche (in Millionen)
        Map<Integer, Double[]> nodesRanges = new TreeMap<>();
        int step = 5; // Schrittweite in Millionen Knoten

        // Finde maximale Knotenanzahl für die Skalierung
        long maxNodes = records.stream()
                .mapToLong(r -> Math.max(r.blueNodes, r.redNodes))
                .max()
                .orElse(100_000_000);
        int maxRange = (int)(maxNodes / 1_000_000) + step;

        for (int i = 0; i <= maxRange; i += step) {
            final long min = i * 1_000_000L;
            final long max = (i + step) * 1_000_000L;

            List<GameRecord> inRange = records.stream()
                    .filter(r -> r.blueNodes >= min && r.blueNodes < max)
                    .toList();

            if (!inRange.isEmpty()) {
                double blueWinRate = inRange.stream()
                        .filter(r -> r.winner.equalsIgnoreCase("Blue"))
                        .count() / (double) inRange.size();

                nodesRanges.put(i, new Double[]{blueWinRate * 100, (1 - blueWinRate) * 100});
            }
        }

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        nodesRanges.forEach((range, rates) -> {
            String rangeLabel = range + "-" + (range + step) + "M";
            dataset.addValue(rates[0], "Blau Siege", rangeLabel);
            dataset.addValue(rates[1], "Rot Siege", rangeLabel);
        });

        JFreeChart chart = ChartFactory.createStackedBarChart(
                "Gewinnrate nach evaluierten Knoten (Blau)",
                "Evaluierte Knoten (in Millionen)",
                "Gewinnrate (%)",
                dataset
        );

        // Farben anpassen für bessere Lesbarkeit
        CategoryPlot plot = chart.getCategoryPlot();
        plot.getRenderer().setSeriesPaint(0, Color.BLUE);
        plot.getRenderer().setSeriesPaint(1, Color.RED);

        saveChart(chart, "nodes_win_correlation.png");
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