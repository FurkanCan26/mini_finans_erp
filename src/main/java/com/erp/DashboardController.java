package com.erp;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;

public class DashboardController {

    @FXML
    private AnchorPane contentArea;


    private void setContent(String fxml) {
        try {
            Node node = FXMLLoader.load(getClass().getResource("/fxml/" + fxml));
            contentArea.getChildren().clear();
            contentArea.getChildren().add(node);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void initialize() {

    }

    @FXML
    private void btnCariClicked() {
        setContent("cari_listesi.fxml");
    }

    @FXML
    private void btnTahsilatClicked() {
        setContent("tahsilat_ekle.fxml");

    }
    @FXML
    private void btnRaporClicked() {
        setContent("raporlar.fxml");
    }


    @FXML
    private void btnAyarClicked() {

    }
}
