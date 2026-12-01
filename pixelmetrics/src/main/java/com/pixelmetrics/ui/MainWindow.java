package com.pixelmetrics.ui;

import com.pixelmetrics.analysis.SalesAndRatingsAnalyzer;
import com.pixelmetrics.io.CsvExporter;
import com.pixelmetrics.model.AnalysisReport;
import com.pixelmetrics.model.AnalysisReport.EsrbPerformance;
import com.pixelmetrics.model.AnalysisReport.PublisherPerformance;
import com.pixelmetrics.model.DatasetSummary;
import com.pixelmetrics.model.GameRecord;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class MainWindow extends JFrame {

    private final DatasetSummary summary;
    private final List<GameRecord> allRecords;
    private final SalesAndRatingsAnalyzer analyzer;
    private final CsvExporter csvExporter;

    // Top controls
    private JComboBox<String> questionCombo;
    private JComboBox<String> platformCombo;
    private JComboBox<String> genreCombo;
    private JComboBox<String> scoreTypeCombo;
    private JSpinner topKSpinner;
    private JSpinner minGamesSpinner;
    private JTextField minYearField;
    private JTextField maxYearField;

    // Results display
    private JTable resultsTable;
    private DefaultTableModel tableModel;
    private JPanel chartContainer;
    private JLabel observationLabel;

    // Current state for CSV export
    private List<String> currentHeaders = Collections.emptyList();
    private List<List<String>> currentRows = Collections.emptyList();

    private static final String[] QUESTIONS = {
            "RQ1: Global Sales by Genre (Filter by Platform & Years)",
            "RQ2: Regional Market Share (Filter by Genre & Platform)",
            "RQ3: Top-K Publishers by Sales (User-Selected K, Min Games & Tie Handling)",
            "RQ4: Review Score vs. Sales Correlation (Critic/User & Genre Filter)",
            "RQ5: ESRB Rating Performance (Filter by Platform & Min Games)"
    };

    public MainWindow(DatasetSummary summary, List<GameRecord> records, AnalysisReport initialReport) {
        this.summary = summary;
        this.allRecords = records;
        this.analyzer = new SalesAndRatingsAnalyzer();
        this.csvExporter = new CsvExporter();

        setTitle("PixelMetrics — Interactive Video Game Sales & Ratings Analyzer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 800);
        setMinimumSize(new Dimension(980, 650));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        add(buildHeaderAndControlsPanel(), BorderLayout.NORTH);
        add(buildCenterSplitPane(), BorderLayout.CENTER);
        add(buildBottomStatusBar(), BorderLayout.SOUTH);

        updateParameterVisibility();
        runSelectedAnalysis();
    }

    private JPanel buildHeaderAndControlsPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(6, 6));
        wrapper.setBorder(BorderFactory.createEmptyBorder(10, 14, 6, 14));
        wrapper.setBackground(new Color(245, 247, 250));

        // Top Bar: Title + Dataset Overview + Export CSV
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);

        JPanel titleText = new JPanel(new GridLayout(2, 1));
        titleText.setOpaque(false);
        JLabel title = new JLabel("PixelMetrics Interactive Analytics");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        JLabel subtitle = new JLabel(summary.toString());
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(new Color(85, 95, 110));
        titleText.add(title);
        titleText.add(subtitle);

        JPanel actionButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionButtons.setOpaque(false);

        JButton overviewBtn = new JButton("Dataset Overview");
        overviewBtn.addActionListener(e -> showDatasetOverviewDialog());

        JButton exportBtn = new JButton("Export Results to CSV");
        exportBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        exportBtn.addActionListener(e -> exportCurrentResults());

        actionButtons.add(overviewBtn);
        actionButtons.add(exportBtn);

        titleRow.add(titleText, BorderLayout.WEST);
        titleRow.add(actionButtons, BorderLayout.EAST);

        // Control Bar: Question Selector + Parameters + Run / Reset
        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        controlsPanel.setBackground(Color.WHITE);
        controlsPanel.setBorder(BorderFactory.createLineBorder(new Color(215, 222, 232)));

        controlsPanel.add(new JLabel("Research Question:"));
        questionCombo = new JComboBox<>(QUESTIONS);
        questionCombo.addActionListener(e -> {
            updateParameterVisibility();
            runSelectedAnalysis();
        });
        controlsPanel.add(questionCombo);

        controlsPanel.add(new JLabel("Platform:"));
        platformCombo = new JComboBox<>(buildDistinctOptions(
                allRecords.stream().map(GameRecord::getPlatform).collect(Collectors.toList())));
        controlsPanel.add(platformCombo);

        controlsPanel.add(new JLabel("Genre:"));
        genreCombo = new JComboBox<>(buildDistinctOptions(
                allRecords.stream().map(GameRecord::getGenre).collect(Collectors.toList())));
        controlsPanel.add(genreCombo);

        controlsPanel.add(new JLabel("Score Type:"));
        scoreTypeCombo = new JComboBox<>(new String[]{"Critic Score (0-100)", "User Score (0-10)"});
        controlsPanel.add(scoreTypeCombo);

        controlsPanel.add(new JLabel("Top K:"));
        topKSpinner = new JSpinner(new SpinnerNumberModel(10, 1, 50, 1));
        controlsPanel.add(topKSpinner);

        controlsPanel.add(new JLabel("Min Games:"));
        minGamesSpinner = new JSpinner(new SpinnerNumberModel(10, 1, 200, 1));
        controlsPanel.add(minGamesSpinner);

        controlsPanel.add(new JLabel("Years:"));
        minYearField = new JTextField("1980", 4);
        maxYearField = new JTextField("2016", 4);
        controlsPanel.add(minYearField);
        controlsPanel.add(new JLabel("-"));
        controlsPanel.add(maxYearField);

        JButton runBtn = new JButton("Run Analysis");
        runBtn.setBackground(new Color(52, 118, 209));
        runBtn.setForeground(Color.WHITE);
        runBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        runBtn.addActionListener(e -> runSelectedAnalysis());

        JButton resetBtn = new JButton("Reset");
        resetBtn.addActionListener(e -> resetParameters());

        controlsPanel.add(runBtn);
        controlsPanel.add(resetBtn);

        wrapper.add(titleRow, BorderLayout.NORTH);
        wrapper.add(controlsPanel, BorderLayout.SOUTH);
        return wrapper;
    }

    private JSplitPane buildCenterSplitPane() {
        tableModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        resultsTable = new JTable(tableModel);
        resultsTable.setRowHeight(24);
        resultsTable.setFont(new Font("SansSerif", Font.PLAIN, 12));
        resultsTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        JScrollPane tableScroll = new JScrollPane(resultsTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Computed Numerical & Tabular Results"));

        chartContainer = new JPanel(new BorderLayout());
        chartContainer.setBackground(Color.WHITE);
        chartContainer.setBorder(BorderFactory.createTitledBorder("Interactive Visualization"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScroll, chartContainer);
        splitPane.setDividerLocation(460);
        splitPane.setResizeWeight(0.38);
        return splitPane;
    }

    private JPanel buildBottomStatusBar() {
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(BorderFactory.createEmptyBorder(6, 14, 10, 14));
        bottom.setBackground(new Color(245, 247, 250));

        observationLabel = new JLabel("Select parameters and click Run Analysis.");
        observationLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        observationLabel.setForeground(new Color(45, 55, 72));
        bottom.add(observationLabel, BorderLayout.CENTER);
        return bottom;
    }

    private void updateParameterVisibility() {
        int idx = questionCombo.getSelectedIndex();
        platformCombo.setEnabled(idx == 0 || idx == 1 || idx == 4);
        genreCombo.setEnabled(idx == 1 || idx == 3);
        scoreTypeCombo.setEnabled(idx == 3);
        topKSpinner.setEnabled(idx == 2);
        minGamesSpinner.setEnabled(idx == 2 || idx == 4);
        minYearField.setEnabled(idx == 0);
        maxYearField.setEnabled(idx == 0);
    }

    private void resetParameters() {
        platformCombo.setSelectedIndex(0);
        genreCombo.setSelectedIndex(0);
        scoreTypeCombo.setSelectedIndex(0);
        topKSpinner.setValue(10);
        minGamesSpinner.setValue(10);
        minYearField.setText("1980");
        maxYearField.setText("2016");
        runSelectedAnalysis();
    }

    private void runSelectedAnalysis() {
        int idx = questionCombo.getSelectedIndex();
        String platform = (String) platformCombo.getSelectedItem();
        String genre = (String) genreCombo.getSelectedItem();
        int topK = (Integer) topKSpinner.getValue();
        int minGames = (Integer) minGamesSpinner.getValue();

        Integer minYear = null;
        Integer maxYear = null;
        if (idx == 0) {
            try {
                minYear = Integer.parseInt(minYearField.getText().trim());
                maxYear = Integer.parseInt(maxYearField.getText().trim());
                if (minYear > maxYear) {
                    JOptionPane.showMessageDialog(this, "Start year cannot be greater than end year.",
                            "Invalid Year Range", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid integer years (e.g., 1995 and 2016).",
                        "Invalid Input", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        List<String> headers = new ArrayList<>();
        List<List<String>> rows = new ArrayList<>();
        JFreeChart chart;
        String observation;

        switch (idx) {
            case 0: { // RQ1: Genre Sales
                List<GameRecord> filtered = analyzer.filterRecords(allRecords, platform, "All", minYear, maxYear);
                Map<String, Double> genreSales = analyzer.computeGlobalSalesByGenre(filtered);
                double total = genreSales.values().stream().mapToDouble(Double::doubleValue).sum();

                headers = Arrays.asList("Rank", "Genre", "Global Sales (M)", "Market Share (%)");
                int rank = 1;
                for (Map.Entry<String, Double> e : genreSales.entrySet()) {
                    double share = total > 0 ? (e.getValue() / total) * 100.0 : 0.0;
                    rows.add(Arrays.asList(
                            String.valueOf(rank++),
                            e.getKey(),
                            String.format("%.2f", e.getValue()),
                            String.format("%.1f%%", share)
                    ));
                }

                AnalysisReport tempReport = new AnalysisReport(
                        genreSales, Collections.emptyMap(), Collections.emptyList(), 0, 0, Collections.emptyList());
                chart = ChartBuilder.createGenreSalesChart(tempReport);
                observation = String.format("Filtered %d games (Platform: %s, Years: %d-%d). Top genre: %s.",
                        filtered.size(), platform, minYear, maxYear,
                        genreSales.isEmpty() ? "None" : genreSales.keySet().iterator().next());
                break;
            }
            case 1: { // RQ2: Regional Sales Breakdown
                List<GameRecord> filtered = analyzer.filterRecords(allRecords, platform, genre, null, null);
                Map<String, Double> regional = analyzer.computeRegionalSalesBreakdown(filtered);
                double total = regional.values().stream().mapToDouble(Double::doubleValue).sum();

                headers = Arrays.asList("Region", "Total Sales (M)", "Share (%)");
                for (Map.Entry<String, Double> e : regional.entrySet()) {
                    double share = total > 0 ? (e.getValue() / total) * 100.0 : 0.0;
                    rows.add(Arrays.asList(
                            e.getKey(),
                            String.format("%.2f", e.getValue()),
                            String.format("%.1f%%", share)
                    ));
                }

                AnalysisReport tempReport = new AnalysisReport(
                        Collections.emptyMap(), regional, Collections.emptyList(), 0, 0, Collections.emptyList());
                chart = ChartBuilder.createRegionalSalesChart(tempReport);
                observation = String.format("Regional breakdown across %d matching games (Genre: %s, Platform: %s).",
                        filtered.size(), genre, platform);
                break;
            }
            case 2: { // RQ3: Top-K Publishers with Tie Handling
                List<PublisherPerformance> topPubs = analyzer.computeTopPublishersWithTies(allRecords, topK, minGames);

                headers = Arrays.asList("Rank", "Publisher", "Games", "Total Sales (M)", "Avg Critic Score");
                int displayRank = 1;
                for (int i = 0; i < topPubs.size(); i++) {
                    PublisherPerformance p = topPubs.get(i);
                    if (i > 0 && Math.abs(p.getTotalGlobalSales() - topPubs.get(i - 1).getTotalGlobalSales()) >= 0.0001) {
                        displayRank = i + 1;
                    }
                    String rankStr = (i > 0 && displayRank != i + 1) ? displayRank + " (Tie)" : String.valueOf(displayRank);
                    rows.add(Arrays.asList(
                            rankStr,
                            p.getPublisher(),
                            String.valueOf(p.getGameCount()),
                            String.format("%.2f", p.getTotalGlobalSales()),
                            p.getAverageCriticScore() == null ? "N/A" : String.format("%.1f", p.getAverageCriticScore())
                    ));
                }

                AnalysisReport tempReport = new AnalysisReport(
                        Collections.emptyMap(), Collections.emptyMap(), topPubs, 0, 0, Collections.emptyList());
                chart = ChartBuilder.createTopPublishersChart(tempReport);
                observation = String.format("Showing Top %d publishers (with ties) having at least %d released games (%d returned).",
                        topK, minGames, topPubs.size());
                break;
            }
            case 3: { // RQ4: Score vs Sales Correlation
                List<GameRecord> filtered = analyzer.filterRecords(allRecords, "All", genre, null, null);
                boolean useUser = scoreTypeCombo.getSelectedIndex() == 1;
                double r = useUser
                        ? analyzer.computeUserScoreSalesCorrelation(filtered)
                        : analyzer.computeCriticScoreSalesCorrelation(filtered);

                long validCount = filtered.stream()
                        .filter(g -> g.getGlobalSales() > 0 && (useUser ? g.hasUserScore() : g.hasCriticScore()))
                        .count();

                headers = Arrays.asList("Metric", "Value");
                rows.add(Arrays.asList("Genre Filter", genre));
                rows.add(Arrays.asList("Score Type", useUser ? "User Score (0-10)" : "Critic Score (0-100)"));
                rows.add(Arrays.asList("Valid Scored Games", String.valueOf(validCount)));
                rows.add(Arrays.asList("Pearson Correlation (r)", String.format("%.4f", r)));
                rows.add(Arrays.asList("Strength Interpretation", interpretCorrelation(r)));

                chart = ChartBuilder.createScoreVsSalesScatterChart(filtered, r, useUser, genre);
                observation = String.format("Pearson r = %.4f (%s) across %d scored games in genre '%s'.",
                        r, interpretCorrelation(r), validCount, genre);
                break;
            }
            default: { // RQ5: ESRB Rating Performance
                List<GameRecord> filtered = analyzer.filterRecords(allRecords, platform, "All", null, null);
                List<EsrbPerformance> esrbList = analyzer.computeEsrbPerformance(filtered).stream()
                        .filter(e -> e.getGameCount() >= minGames)
                        .collect(Collectors.toList());

                headers = Arrays.asList("ESRB Rating", "Game Count", "Avg Global Sales (M)", "Avg Critic Score");
                for (EsrbPerformance e : esrbList) {
                    rows.add(Arrays.asList(
                            e.getRating(),
                            String.valueOf(e.getGameCount()),
                            String.format("%.3f", e.getAverageGlobalSales()),
                            e.getAverageCriticScore() == null ? "N/A" : String.format("%.1f", e.getAverageCriticScore())
                    ));
                }

                AnalysisReport tempReport = new AnalysisReport(
                        Collections.emptyMap(), Collections.emptyMap(), Collections.emptyList(), 0, 0, esrbList);
                chart = ChartBuilder.createEsrbPerformanceChart(tempReport);
                observation = String.format("ESRB performance on Platform '%s' (min %d games per rating).", platform, minGames);
                break;
            }
        }

        if (rows.isEmpty()) {
            observation = "No records matched the selected filter parameters. Try broadening your criteria.";
        }

        updateTableAndChart(headers, rows, chart, observation);
    }

    private void updateTableAndChart(List<String> headers, List<List<String>> rows, JFreeChart chart, String observation) {
        this.currentHeaders = headers;
        this.currentRows = rows;

        tableModel.setColumnIdentifiers(headers.toArray());
        tableModel.setRowCount(0);
        for (List<String> row : rows) {
            tableModel.addRow(row.toArray());
        }

        chartContainer.removeAll();
        ChartPanel panel = new ChartPanel(chart);
        panel.setMouseWheelEnabled(true);
        chartContainer.add(panel, BorderLayout.CENTER);
        chartContainer.revalidate();
        chartContainer.repaint();

        observationLabel.setText(observation);
    }

    private void showDatasetOverviewDialog() {
        String overviewText = analyzer.buildDatasetOverviewReport(summary, allRecords);
        JTextArea textArea = new JTextArea(overviewText);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textArea.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(820, 520));

        JOptionPane.showMessageDialog(this, scrollPane,
                "Dataset Overview & Metadata (Section 1)", JOptionPane.INFORMATION_MESSAGE);
    }

    private void exportCurrentResults() {
        if (currentRows == null || currentRows.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No computed results available to export.",
                    "Export Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Computed Analysis Results to CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        chooser.setSelectedFile(new File("pixelmetrics_analysis_results.csv"));

        int userChoice = chooser.showSaveDialog(this);
        if (userChoice != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }

        if (file.exists()) {
            int overwrite = JOptionPane.showConfirmDialog(
                    this,
                    "File '" + file.getName() + "' already exists. Do you want to overwrite it?",
                    "Confirm Overwrite",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (overwrite != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {
            csvExporter.exportToCsv(file, currentHeaders, currentRows);
            JOptionPane.showMessageDialog(this,
                    "Successfully exported " + currentRows.size() + " rows to:\n" + file.getAbsolutePath(),
                    "Export Complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to export CSV file:\n" + ex.getMessage(),
                    "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String[] buildDistinctOptions(List<String> values) {
        Set<String> distinct = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (String v : values) {
            if (v != null && !v.isBlank() && !"Unknown".equalsIgnoreCase(v)) {
                distinct.add(v.trim());
            }
        }
        List<String> options = new ArrayList<>();
        options.add("All");
        options.addAll(distinct);
        return options.toArray(new String[0]);
    }

    private String interpretCorrelation(double r) {
        double abs = Math.abs(r);
        String dir = r >= 0 ? "Positive" : "Negative";
        if (abs < 0.1) return "Negligible / No Linear Correlation";
        if (abs < 0.3) return "Weak " + dir;
        if (abs < 0.5) return "Moderate " + dir;
        return "Strong " + dir;
    }
}
