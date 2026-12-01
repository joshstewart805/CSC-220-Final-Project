package com.pixelmetrics;

import com.pixelmetrics.analysis.SalesAndRatingsAnalyzer;
import com.pixelmetrics.io.CsvDatasetLoader;
import com.pixelmetrics.io.CsvDatasetLoader.LoadResult;
import com.pixelmetrics.model.AnalysisReport;
import com.pixelmetrics.ui.MainWindow;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

                CsvDatasetLoader loader = new CsvDatasetLoader();
                LoadResult result = loader.loadFromResource("/data/Video_Game_Sales_as_of_Jan_2017.csv");

                SalesAndRatingsAnalyzer analyzer = new SalesAndRatingsAnalyzer();
                AnalysisReport report = analyzer.generateFullReport(result.getRecords(), 10, 10);

                MainWindow window = new MainWindow(result.getSummary(), result.getRecords(), report);
                window.setVisible(true);

            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(
                        null,
                        "Failed to start PixelMetrics:\n" + e.getMessage(),
                        "Startup Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
