package GameAnalysis;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.io.*;
import java.util.*;
import java.util.List;

import org.jfree.chart.*;
import org.jfree.chart.plot.*;
import org.jfree.data.category.*;
import org.jfree.data.statistics.*;
import org.jfree.data.xy.DefaultXYDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

public class GameAnalysis {
    private static final String CSV_FILE = "simulation_results.csv";

    public static void main(String[] args) {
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
        int moves;
        double blueTime;
        int blueStartEval;

        public GameRecord(int gameId, String winner, int moves, double blueTime, int blueStartEval) {
            this.gameId = gameId;
            this.winner = winner;
            this.moves = moves;
            this.blueTime = blueTime;
            this.blueStartEval = blueStartEval;
        }
    }

    private static List<GameRecord> loadGameData() {
        List<GameRecord> records = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(CSV_FILE))) {
            String line;
            boolean firstLine = true;

            while ((line = br.readLine()) != null) {
                if (firstLine || line.startsWith("Game,Winner")) {
                    firstLine = false;
                    continue;
                }

                String[] values = line.split(",");
                if (values.length >= 5) {
                    try {
                        int gameId = Integer.parseInt(values[0].trim());
                        String winner = values[1].trim();
                        int moves = Integer.parseInt(values[2].trim());
                        double blueTime = Double.parseDouble(values[3].trim());
                        int blueEval = Integer.parseInt(values[4].trim());

                        records.add(new GameRecord(gameId, winner, moves, blueTime, blueEval));
                    } catch (NumberFormatException e) {
                        System.err.println("Fehler beim Parsen: " + line);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return records;
    }

    private static void printBasicStats(List<GameRecord> records) {
        if (records.isEmpty()) return;

        long blueWins = records.stream().filter(r -> r.winner.equalsIgnoreCase("Blue")).count();
        long redWins = records.size() - blueWins;

        double avgMoves = records.stream().mapToInt(r -> r.moves).average().orElse(0);
        double avgBlueTime = records.stream().mapToDouble(r -> r.blueTime).average().orElse(0);
        double avgEval = records.stream().mapToInt(r -> r.blueStartEval).average().orElse(0);

        System.out.printf("Anzahl Spiele: %d\n", records.size());
        System.out.printf("Blau Siege: %d (%.1f%%)\n", blueWins, 100.0 * blueWins / records.size());
        System.out.printf("Rot Siege: %d (%.1f%%)\n", redWins, 100.0 * redWins / records.size());
        System.out.printf("Durchschn. Züge: %.1f\n", avgMoves);
        System.out.printf("Durchschn. Blau Zeit: %.1fs\n", avgBlueTime);
        System.out.printf("Durchschn. Startbewertung: %.1f\n", avgEval);

        System.out.println("\nTop 5 längste Spiele:");
        records.stream()
                .sorted((a,b) -> Integer.compare(b.moves, a.moves))
                .limit(5)
                .forEach(r -> System.out.printf("Spiel %d: %d Züge (%s gewinnt)\n",
                        r.gameId, r.moves, r.winner));
    }

    private static void analyzeWinCorrelation(List<GameRecord> records) {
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
    }

    private static void createCharts(List<GameRecord> records) {
        createWinDistributionChart(records);
        createMovesHistogram(records);
        createEvalScatterPlot(records);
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
        double[] movesData = records.stream().mapToDouble(r -> r.moves).toArray();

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
        records.stream()
                .filter(r -> r.winner.equalsIgnoreCase("Blue"))
                .forEach(r -> blueWins.add(r.blueStartEval, r.moves));

        XYSeries redWins = new XYSeries("Rot Siege");
        records.stream()
                .filter(r -> r.winner.equalsIgnoreCase("Red"))
                .forEach(r -> redWins.add(r.blueStartEval, r.moves));

        dataset.addSeries(blueWins);
        dataset.addSeries(redWins);

        JFreeChart chart = ChartFactory.createScatterPlot(
                "Startbewertung vs. Zuganzahl",
                "Startbewertung Blau",
                "Zuganzahl",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        // Styling für bessere Sichtbarkeit
        XYPlot plot = chart.getXYPlot();
        plot.getRenderer().setSeriesPaint(0, Color.BLUE);
        plot.getRenderer().setSeriesPaint(1, Color.RED);
        plot.getRenderer().setSeriesShape(0, new Ellipse2D.Double(-3, -3, 6, 6));
        plot.getRenderer().setSeriesShape(1, new Ellipse2D.Double(-3, -3, 6, 6));

        saveChart(chart, "eval_scatter.png");
    }

    private static void saveChart(JFreeChart chart, String filename) {
        try {
            ChartUtils.saveChartAsPNG(new File(filename), chart, 800, 600);
            System.out.println("Diagramm gespeichert als: " + filename);
        } catch (IOException e) {
            System.err.println("Fehler beim Speichern des Diagramms: " + e.getMessage());
        }
    }
}