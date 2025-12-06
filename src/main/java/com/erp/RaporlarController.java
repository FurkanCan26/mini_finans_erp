package com.erp;

import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class RaporlarController {

    @FXML private Label lblToplamCari;
    @FXML private Label lblToplamBakiye;
    @FXML private Label lblToplamTahsilat;
    @FXML private Label lblToplamFatura;

    @FXML private PieChart pieChartIslemler;
    @FXML private LineChart<String, Number> lineChartAylik;

    @FXML
    public void initialize() {
        loadDashboardStats();   // kutular
        loadPieChart();         // fatura vs tahsilat
        loadAylikLineChart();   // aylık trend
    }


    private void loadDashboardStats() {
        try (Connection conn = Database.getConnection()) {


            PreparedStatement ps1 = conn.prepareStatement("SELECT COUNT(*) FROM cariler");
            ResultSet rs1 = ps1.executeQuery();
            if (rs1.next()) lblToplamCari.setText(String.valueOf(rs1.getInt(1)));


            PreparedStatement ps2 = conn.prepareStatement("SELECT SUM(bakiye) FROM cariler");
            ResultSet rs2 = ps2.executeQuery();
            if (rs2.next()) lblToplamBakiye.setText(rs2.getDouble(1) + "₺");

            PreparedStatement ps3 = conn.prepareStatement(
                    "SELECT SUM(amount) FROM cari_transactions WHERE type = 'TAHSILAT'"
            );
            ResultSet rs3 = ps3.executeQuery();
            if (rs3.next()) lblToplamTahsilat.setText(rs3.getDouble(1) + "₺");


            PreparedStatement ps4 = conn.prepareStatement(
                    "SELECT SUM(amount) FROM cari_transactions WHERE type = 'FATURA'"
            );
            ResultSet rs4 = ps4.executeQuery();
            if (rs4.next()) lblToplamFatura.setText(rs4.getDouble(1) + "₺");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadPieChart() {
        pieChartIslemler.getData().clear();

        try (Connection conn = Database.getConnection()) {

            double toplamFatura = 0;
            double toplamTahsilat = 0;

            PreparedStatement ps1 = conn.prepareStatement(
                    "SELECT SUM(amount) FROM cari_transactions WHERE type='FATURA'"
            );
            ResultSet rs1 = ps1.executeQuery();
            if (rs1.next()) toplamFatura = rs1.getDouble(1);

            PreparedStatement ps2 = conn.prepareStatement(
                    "SELECT SUM(amount) FROM cari_transactions WHERE type='TAHSILAT'"
            );
            ResultSet rs2 = ps2.executeQuery();
            if (rs2.next()) toplamTahsilat = rs2.getDouble(1);

            pieChartIslemler.getData().add(new PieChart.Data("Fatura", toplamFatura));
            pieChartIslemler.getData().add(new PieChart.Data("Tahsilat", toplamTahsilat));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void loadAylikLineChart() {
        lineChartAylik.getData().clear();

        XYChart.Series<String, Number> seriTahsilat = new XYChart.Series<>();
        seriTahsilat.setName("Tahsilat");

        XYChart.Series<String, Number> seriFatura = new XYChart.Series<>();
        seriFatura.setName("Fatura");

        try (Connection conn = Database.getConnection()) {


            PreparedStatement ps1 = conn.prepareStatement(
                    "SELECT DATE_FORMAT(date, '%Y-%m') AS ay, SUM(amount) AS toplam " +
                            "FROM cari_transactions " +
                            "WHERE type='TAHSILAT' AND date >= DATE_SUB(CURDATE(), INTERVAL 6 MONTH) " +
                            "GROUP BY ay ORDER BY ay"
            );
            ResultSet rs1 = ps1.executeQuery();
            while (rs1.next()) {
                seriTahsilat.getData().add(new XYChart.Data<>(
                        rs1.getString("ay"), rs1.getDouble("toplam")
                ));
            }


            PreparedStatement ps2 = conn.prepareStatement(
                    "SELECT DATE_FORMAT(date, '%Y-%m') AS ay, SUM(amount) AS toplam " +
                            "FROM cari_transactions " +
                            "WHERE type='FATURA' AND date >= DATE_SUB(CURDATE(), INTERVAL 6 MONTH) " +
                            "GROUP BY ay ORDER BY ay"
            );
            ResultSet rs2 = ps2.executeQuery();
            while (rs2.next()) {
                seriFatura.getData().add(new XYChart.Data<>(
                        rs2.getString("ay"), rs2.getDouble("toplam")
                ));
            }

            lineChartAylik.getData().addAll(seriFatura, seriTahsilat);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
