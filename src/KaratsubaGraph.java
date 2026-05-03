import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;
import org.knowm.xchart.XYSeries;
import org.knowm.xchart.BitmapEncoder;
import org.knowm.xchart.BitmapEncoder.BitmapFormat;
import org.knowm.xchart.style.Styler.LegendPosition;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class KaratsubaGraph {

    public static void main(String[] args) {
        String csvFile = "karatsuba_results.csv"; // Ensure this matches your file name
        String line;
        String csvSplitBy = ",";

        // Lists to dynamically hold the data read from the CSV
        List<Double> nData = new ArrayList<>();
        List<Double> opsData = new ArrayList<>();

        System.out.println("Reading data from CSV file...");

        // --- CSV READING SECTION ---
        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            // Read the header line first and ignore it
            br.readLine();

            // Read the rest of the file line by line
            while ((line = br.readLine()) != null) {
                // Split the row by commas
                String[] data = line.split(csvSplitBy);

                // data[0] is n (digits), data[1] is Primitive Operations, data[2] is Time (ms)
                double n = Double.parseDouble(data[0]);
                double operations = Double.parseDouble(data[1]);

                nData.add(n);
                opsData.add(operations);
            }
            System.out.println("Successfully loaded " + nData.size() + " data points.");

        } catch (IOException e) {
            System.err.println("Error reading the CSV file. Make sure 'karatsuba_results.csv' is in your project folder.");
            System.err.println(e.getMessage());
            return; // Stop execution if file reading fails
        }

        // --- GRAPH PLOTTING SECTION ---
        System.out.println("Building graph...");

        // Create the Chart
        XYChart chart = new XYChartBuilder()
                .width(800)
                .height(600)
                .title("Karatsuba Algorithm Complexity: Operations vs. Digits (n)")
                .xAxisTitle("Number of Digits (n)")
                .yAxisTitle("Primitive Operations")
                .build();

        // Style the chart
        chart.getStyler().setLegendPosition(LegendPosition.InsideNW);
        chart.getStyler().setPlotGridLinesVisible(true);

        // Add the data to the chart
        XYSeries series = chart.addSeries("Karatsuba O(n^1.58)", nData, opsData);
        series.setMarker(org.knowm.xchart.style.markers.SeriesMarkers.DIAMOND);
        series.setLineColor(java.awt.Color.BLUE);
        series.setMarkerColor(java.awt.Color.BLUE);

        // Save it as an image
        try {
            BitmapEncoder.saveBitmap(chart, "./KaratsubaComplexity_FromCSV", BitmapFormat.PNG);
            System.out.println("\nSuccess! Graph saved to your project folder as 'KaratsubaComplexity_FromCSV.png'");
        } catch (IOException e) {
            System.err.println("Error saving chart: " + e.getMessage());
        }
    }
}