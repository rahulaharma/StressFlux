package org.example.reportGeneration;

import org.example.metricsCollection.MetricsCollector;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.ui.GradientPaintTransformType;
import org.jfree.chart.ui.StandardGradientPaintTransformer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.chart.ui.RectangleEdge;

import java.awt.Color;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public class ReportGenerator {
    public void generateReport(MetricsCollector collector){
        Map<String, Map<String, Double>> avgResponseTimes = collector.getAvgResponseTimes();
        //Create a dataset for JFreeChart
        DefaultCategoryDataset dataset=new DefaultCategoryDataset();
        Set<String> requestTypes = new LinkedHashSet<>();
        for(String userId:avgResponseTimes.keySet()){
            Map<String,Double> userResponseTimes=avgResponseTimes.get(userId);
            for(String requestType:userResponseTimes.keySet()){
                double avgTime=userResponseTimes.get(requestType);
                dataset.addValue(avgTime, requestType, userId +"-"+ requestType);
                requestTypes.add(requestType);
            }
        }
        //Creating a chart with JFreeChart
        JFreeChart chart = ChartFactory.createBarChart(
                "Load Test Report",    // Chart title
                "User - Request Type", // X-axis label
                "Value",               // Y-axis label
                dataset
        );
        chart.getLegend().setPosition(RectangleEdge.BOTTOM);

        applyRequestTypeColors(dataset, requestTypes, chart);

        //Save the chart as a PNG image
        try (FileOutputStream chartOutputStream = new FileOutputStream("load_test_chart.png")) {
            ChartUtils.writeChartAsPNG(chartOutputStream, chart, 800, 600);
            System.out.println("Chart image generated: load_test_chart.png");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void applyRequestTypeColors(DefaultCategoryDataset dataset,
                                        Set<String> requestTypes,
                                        JFreeChart chart) {
        Map<String, Color> palette = new LinkedHashMap<>();
        palette.put("GET", new Color(66, 135, 245));   // blue
        palette.put("POST", new Color(240, 126, 58));  // orange

        CategoryPlot plot = chart.getCategoryPlot();
        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setBarPainter(new org.jfree.chart.renderer.category.StandardBarPainter());
        renderer.setGradientPaintTransformer(
                new StandardGradientPaintTransformer(GradientPaintTransformType.HORIZONTAL));

        int fallbackHue = 0;
        for (String requestType : requestTypes) {
            int row = dataset.getRowIndex(requestType);
            if (row < 0) {
                continue;
            }
            Color color = palette.get(requestType);
            if (color == null) {
                // generate distinct-ish fallback colors for unexpected methods
                color = Color.getHSBColor((fallbackHue % 360) / 360f, 0.6f, 0.8f);
                fallbackHue += 60;
            }
            renderer.setSeriesPaint(row, color);
        }
    }
}
