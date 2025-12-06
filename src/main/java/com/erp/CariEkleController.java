package com.erp;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class CariEkleController {

    @FXML
    private TextField txtAdSoyad;

    @FXML
    private TextField txtTelefon;

    @FXML
    private void kaydetClicked() {

        String adSoyad = txtAdSoyad.getText();
        String telefon = txtTelefon.getText();

        if (adSoyad.isEmpty()) {
            showError("Ad Soyad boş olamaz!");
            return;
        }

        try (Connection conn = Database.getConnection()) {

            String sql = "INSERT INTO cariler (adsoyad, telefon, bakiye, son_islem) " +
                    "VALUES (?, ?, 0, 'Yeni cari oluşturuldu')";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, adSoyad);
            ps.setString(2, telefon);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Hata: " + e.getMessage());
            return;
        }

        showInfo("Cari başarıyla eklendi!");


        Stage stage = (Stage) txtAdSoyad.getScene().getWindow();
        stage.close();


        CariListesiController.listeyiYenile();
    }

    @FXML
    private void iptalClicked() {
        Stage stage = (Stage) txtAdSoyad.getScene().getWindow();
        stage.close();
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    private void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
    private CariListesiController parent;

    public void setParentController(CariListesiController p) {
        this.parent = p;
    }

}
