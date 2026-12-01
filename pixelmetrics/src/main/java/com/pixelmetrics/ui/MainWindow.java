package com.pixelmetrics.ui;

import com.pixelmetrics.model.AnalysisReport;
import com.pixelmetrics.model.DatasetSummary;
import com.pixelmetrics.model.GameRecord;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

public class MainWindow extends JFrame {

    public MainWindow(DatasetSummary summary, List<GameRecord> records, AnalysisReport report) {
        setTitle("PixelMetrics — Video Game Sales & Ratings Analytics");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 760);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null); // Center on screen
        setLayout(new BorderLayout(10, 10));

        // Top Header + KPI Summary Cards
        add(createTopPanel(summary, report), BorderLayout.NORTH);

        // Center Tabbed Chart Dashboard
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 13));

        tabbedPane.addTab("1. Sales by Genre", wrapChart(ChartBuilder.createGenreSalesChart(report)));
        tabbedPane.addTab("2. Regional Market Share", wrapChart(ChartBuilder.createRegionalSalesChart(report)));
        tabbedPane.addTab("3. Top Publishers", wrapChart(ChartBuilder.createTopPublishersChart(report)));
        tabbedPane.addTab("4. Critic Score vs. Sales",
                wrapChart(ChartBuilder.createCriticVsSalesScatterChart(records, report.getCriticSalesCorrelation())));
        tabbedPane.addTab("5. ESRB Rating Performance", wrapChart(ChartBuilder.createEsrbPerformanceChart(report)));

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createTopPanel(DatasetSummary summary, AnalysisReport report) {
        JPanel topContainer = new JPanel(new BorderLayout(8, 8));
        topContainer.setBorder(BorderFactory.createEmptyBorder(12, 16, 4, 16));
        topContainer.setBackground(new Color(245, 247, 250));

        // Title & Dataset Subtitle
        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.setOpaque(false);

        JLabel titleLabel = new JLabel("PixelMetrics Analytics Dashboard");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLabel.setForeground(new Color(28, 37, 54));

        JLabel subtitleLabel = new JLabel(summary.toString());
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(90, 102, 120));

        titlePanel.add(titleLabel);
        titlePanel.add(subtitleLabel);
        topContainer.add(titlePanel, BorderLayout.NORTH);

        // KPI Strip (4 cards)
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 12, 0));
        kpiGrid.setOpaque(false);

        String topGenre = report.getGlobalSalesByGenre().isEmpty()
                ? "N/A"
                : report.getGlobalSalesByGenre().keySet().iterator().next();

        String topPublisher = report.getTopPublishers().isEmpty()
                ? "N/A"
                : report.getTopPublishers().get(0).getPublisher();

        kpiGrid.add(createKpiCard("Top Genre", topGenre));
        kpiGrid.add(createKpiCard("Top Publisher (10+ Games)", topPublisher));
        kpiGrid.add(createKpiCard("Critic vs. Sales Correlation",
                String.format("r = %.3f", report.getCriticSalesCorrelation())));
        kpiGrid.add(createKpiCard("User vs. Sales Correlation",
                String.format("r = %.3f", report.getUserSalesCorrelation())));

        topContainer.add(kpiGrid, BorderLayout.SOUTH);
        return topContainer;
    }

    private JPanel createKpiCard(String label, String value) {
        JPanel card = new JPanel(new GridLayout(2, 1, 2, 2));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 235), 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        JLabel titleLbl = new JLabel(label, SwingConstants.LEFT);
        titleLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        titleLbl.setForeground(new Color(108, 117, 125));

        JLabel valueLbl = new JLabel(value, SwingConstants.LEFT);
        valueLbl.setFont(new Font("SansSerif", Font.BOLD, 16));
        valueLbl.setForeground(new Color(33, 37, 41));

        card.add(titleLbl);
        card.add(valueLbl);
        return card;
    }

    private ChartPanel wrapChart(JFreeChart chart) {
        ChartPanel panel = new ChartPanel(chart);
        panel.setMouseWheelEnabled(true);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return panel;
    }
}
