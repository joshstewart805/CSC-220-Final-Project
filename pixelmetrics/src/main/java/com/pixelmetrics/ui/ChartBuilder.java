package com.pixelmetrics.ui;

import com.pixelmetrics.model.AnalysisReport;
import com.pixelmetrics.model.AnalysisReport.EsrbPerformance;
import com.pixelmetrics.model.AnalysisReport.PublisherPerformance;
import com.pixelmetrics.model.GameRecord;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import java.awt.Color;
import java.awt.Font;
import java.awt.geom.Ellipse2D;
import java.util.List;
import java.util.Map;

public final class ChartBuilder {

    private static final Color PRIMARY_BLUE = new Color(52, 118, 209);
    private static final Color TEAL_ACCENT = new Color(34, 166, 153);
    private static final Color CORAL_ACCENT = new Color(224, 92, 92);
    private static final Color BG_WHITE = Color.WHITE;
    private static final Color GRID_GRAY = new Color(230, 234, 240);

    private ChartBuilder() {
        // Utility class
    }

    /** RQ1: Global Sales by Genre (Vertical Bar Chart) */
    public static JFreeChart createGenreSalesChart(AnalysisReport report) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Map.Entry<String, Double> entry : report.getGlobalSalesByGenre().entrySet()) {
            dataset.addValue(entry.getValue(), "Global Sales (M)", entry.getKey());
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Total Global Sales by Genre",
                "Genre",
                "Global Sales (Millions)",
                dataset,
                PlotOrientation.VERTICAL,
                false, true, false
        );

        styleCategoryChart(chart, PRIMARY_BLUE, true);
        return chart;
    }

    /** RQ2: Regional Sales Breakdown (Pie Chart) */
    public static JFreeChart createRegionalSalesChart(AnalysisReport report) {
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        for (Map.Entry<String, Double> entry : report.getRegionalSalesBreakdown().entrySet()) {
            dataset.setValue(entry.getKey(), entry.getValue());
        }

        JFreeChart chart = ChartFactory.createPieChart(
                "Regional Market Share (Total Sales in Millions)",
                dataset,
                true, true, false
        );

        chart.setBackgroundPaint(BG_WHITE);
        chart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 16));

        @SuppressWarnings("unchecked")
        PiePlot<String> plot = (PiePlot<String>) chart.getPlot();
        plot.setBackgroundPaint(BG_WHITE);
        plot.setOutlineVisible(false);
        plot.setLabelFont(new Font("SansSerif", Font.PLAIN, 12));
        plot.setSectionPaint("North America", new Color(52, 118, 209));
        plot.setSectionPaint("Europe", new Color(34, 166, 153));
        plot.setSectionPaint("Japan", new Color(242, 153, 74));
        plot.setSectionPaint("Other", new Color(155, 81, 224));

        return chart;
    }

    /** RQ3: Top Publishers by Global Sales (Horizontal Bar Chart) */
    public static JFreeChart createTopPublishersChart(AnalysisReport report) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (PublisherPerformance pub : report.getTopPublishers()) {
            String label = String.format("%s (%d games)", pub.getPublisher(), pub.getGameCount());
            dataset.addValue(pub.getTotalGlobalSales(), "Global Sales (M)", label);
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Top Publishers by Global Sales",
                "Publisher",
                "Global Sales (Millions)",
                dataset,
                PlotOrientation.HORIZONTAL,
                false, true, false
        );

        styleCategoryChart(chart, TEAL_ACCENT, false);
        return chart;
    }

    /** RQ4: Critic or User Score vs. Global Sales (Scatter Plot) */
    public static JFreeChart createScoreVsSalesScatterChart(
            List<GameRecord> records, double correlation, boolean useUserScore, String genreFilter) {
        XYSeries series = new XYSeries("Games");
        for (GameRecord g : records) {
            if (g.getGlobalSales() <= 0) continue;
            if (useUserScore && g.hasUserScore()) {
                series.add(g.getUserScore().doubleValue(), g.getGlobalSales());
            } else if (!useUserScore && g.hasCriticScore()) {
                series.add(g.getCriticScore().doubleValue(), g.getGlobalSales());
            }
        }

        String scoreType = useUserScore ? "User Score (0 - 10)" : "Critic Score (0 - 100)";
        String title = String.format("%s vs. Global Sales [%s] (r = %.3f)",
                useUserScore ? "User Score" : "Critic Score", genreFilter, correlation);

        XYSeriesCollection dataset = new XYSeriesCollection(series);
        JFreeChart chart = ChartFactory.createScatterPlot(
                title,
                scoreType,
                "Global Sales (Millions)",
                dataset,
                PlotOrientation.VERTICAL,
                false, true, false
        );

        chart.setBackgroundPaint(BG_WHITE);
        chart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 15));

        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(BG_WHITE);
        plot.setDomainGridlinePaint(GRID_GRAY);
        plot.setRangeGridlinePaint(GRID_GRAY);
        plot.setOutlineVisible(false);

        XYItemRenderer renderer = plot.getRenderer();
        renderer.setSeriesPaint(0, useUserScore ? new Color(34, 166, 153, 120) : new Color(52, 118, 209, 110));
        renderer.setSeriesShape(0, new Ellipse2D.Double(-2.5, -2.5, 5.0, 5.0));

        return chart;
    }

    /** RQ5: Average Global Sales by ESRB Rating (Vertical Bar Chart) */
    public static JFreeChart createEsrbPerformanceChart(AnalysisReport report) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (EsrbPerformance esrb : report.getEsrbBreakdown()) {
            String label = String.format("%s (%d)", esrb.getRating(), esrb.getGameCount());
            dataset.addValue(esrb.getAverageGlobalSales(), "Avg Sales per Game (M)", label);
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Average Global Sales per Game by ESRB Rating",
                "ESRB Rating (Game Count)",
                "Average Global Sales (Millions)",
                dataset,
                PlotOrientation.VERTICAL,
                false, true, false
        );

        styleCategoryChart(chart, CORAL_ACCENT, false);
        return chart;
    }

    private static void styleCategoryChart(JFreeChart chart, Color barColor, boolean rotateXLabels) {
        chart.setBackgroundPaint(BG_WHITE);
        chart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 16));

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(BG_WHITE);
        plot.setDomainGridlinePaint(GRID_GRAY);
        plot.setRangeGridlinePaint(GRID_GRAY);
        plot.setOutlineVisible(false);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setSeriesPaint(0, barColor);
        renderer.setShadowVisible(false);

        if (rotateXLabels) {
            CategoryAxis domainAxis = plot.getDomainAxis();
            domainAxis.setCategoryLabelPositions(CategoryLabelPositions.UP_45);
        }
    }
}
