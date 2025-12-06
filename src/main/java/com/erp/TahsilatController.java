package com.erp;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;

import com.erp.dao.TransactionDAO;
import com.erp.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class TahsilatController {

    @FXML
    private ComboBox<Cari> cmbCari;

    @FXML
    private TextField txtTutar;

    @FXML
    private TextField txtAciklama;


    @FXML
    public void initialize() {
        cmbCari.getItems().clear();
        cmbCari.getItems().addAll(CariListesiController.cariListesi);
    }


    @FXML
    private void btnKaydetClicked() {

        try {
            Cari secilen = cmbCari.getValue();
            double tutar = Double.parseDouble(txtTutar.getText());
            String aciklama = txtAciklama.getText();

            if (secilen == null) {
                showError("Lütfen bir cari seçin!");
                return;
            }


            String sqlInsert = "INSERT INTO tahsilatlar (cari_id, tutar, aciklama) VALUES (?, ?, ?)";

            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sqlInsert)) {

                ps.setInt(1, secilen.getId());
                ps.setDouble(2, tutar);
                ps.setString(3, aciklama);
                ps.executeUpdate();
            }


            TransactionDAO.addTransaction(
                    secilen.getId(),
                    "TAHSILAT",
                    tutar,
                    aciklama
            );


            String sqlUpdate = "UPDATE cariler SET bakiye = bakiye - ?, son_islem = ? WHERE id = ?";

            try (Connection conn = Database.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {

                ps.setDouble(1, tutar);
                ps.setString(2, "Tahsilat: " + tutar + "₺ - " + aciklama);
                ps.setInt(3, secilen.getId());
                ps.executeUpdate();
            }


            secilen.setBakiye(secilen.getBakiye() - tutar);
            secilen.setSon_islem("Tahsilat: " + tutar + "₺ - " + aciklama);


            CariListesiController.cariListesi.set(
                    CariListesiController.cariListesi.indexOf(secilen),
                    secilen
            );


            showInfo("Tahsilat başarıyla kaydedildi!");

            txtTutar.clear();
            txtAciklama.clear();
            cmbCari.getSelectionModel().clearSelection();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Bir hata oluştu: " + e.getMessage());
        }
    }



    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Hata");
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    private void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Başarılı");
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
