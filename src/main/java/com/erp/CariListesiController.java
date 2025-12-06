package com.erp;

import com.erp.dao.TransactionDAO;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class CariListesiController {

    @FXML private TableView<Cari> tblCari;

    @FXML private TableColumn<Cari, Integer> colId;
    @FXML private TableColumn<Cari, String>  colAdSoyad;
    @FXML private TableColumn<Cari, String>  colTelefon;
    @FXML private TableColumn<Cari, Double>  colBakiye;
    @FXML private TableColumn<Cari, String>  colSonIslem;

    public static List<Cari> cariListesi;
    public static TableView<Cari> tableRef;

    @FXML
    public void initialize() {

        tableRef = tblCari;

        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()).asObject());
        colAdSoyad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAdsoyad()));
        colTelefon.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefon()));


        colBakiye.setCellValueFactory(c ->
                new SimpleDoubleProperty(
                        TransactionDAO.hesaplaCariBakiyesiFromTransactions(c.getValue().getId())
                ).asObject()
        );

        colSonIslem.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSon_islem()));

        listeyiYenile();
    }

    @FXML
    private void btnCariEkle() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/cari_ekle.fxml"));
            Parent root = loader.load();

            CariEkleController controller = loader.getController();
            controller.setParentController(this);

            Stage stage = new Stage();
            stage.setTitle("Yeni Cari");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            listeyiYenile();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void rowDoubleClick() {
        Cari secilen = tblCari.getSelectionModel().getSelectedItem();
        if (secilen == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/cari_detay.fxml"));
            Parent root = loader.load();

            CariDetayController controller = loader.getController();
            controller.setCari(secilen);

            Stage stage = new Stage();
            stage.setTitle("Cari Detay");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            listeyiYenile();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void listeyiYenile() {


        cariListesi = Database.getCariler();


        for (Cari c : cariListesi) {
            double yeniBakiye = TransactionDAO.hesaplaCariBakiyesiFromTransactions(c.getId());
            c.setBakiye(yeniBakiye);
        }


        if (tableRef != null) {
            tableRef.getItems().setAll(cariListesi);
            tableRef.refresh();
        }
    }
}
