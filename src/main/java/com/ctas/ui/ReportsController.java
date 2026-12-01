package com.ctas.ui;

import com.ctas.service.Report;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;

import java.util.ArrayList;
import java.util.List;

public class ReportsController {

    @FXML private Label totalLabel;
    @FXML private Label bookedLabel;
    @FXML private Label completedLabel;
    @FXML private Label cancelledLabel;
    @FXML private Label missedLabel;
    @FXML private Label percentLabel;
    @FXML private PieChart chart;

    @FXML
    private void initialize() {
        AppContext.onChange(this::refresh);
        refresh();
    }

    private void refresh() {
        Dialogs.guard(() -> {
            Report r = AppContext.service().report();
            totalLabel.setText(String.valueOf(r.total()));
            bookedLabel.setText(String.valueOf(r.booked()));
            completedLabel.setText(String.valueOf(r.completed()));
            cancelledLabel.setText(String.valueOf(r.cancelled()));
            missedLabel.setText(String.valueOf(r.missed()));
            percentLabel.setText(String.format("%.1f%%", r.completedPercent()));

            List<PieChart.Data> slices = new ArrayList<>();
            if (r.booked() > 0)    slices.add(new PieChart.Data("Booked (" + r.booked() + ")", r.booked()));
            if (r.completed() > 0) slices.add(new PieChart.Data("Completed (" + r.completed() + ")", r.completed()));
            if (r.cancelled() > 0) slices.add(new PieChart.Data("Cancelled (" + r.cancelled() + ")", r.cancelled()));
            if (r.missed() > 0)    slices.add(new PieChart.Data("Missed (" + r.missed() + ")", r.missed()));
            chart.setData(FXCollections.observableArrayList(slices));
        });
    }
}
