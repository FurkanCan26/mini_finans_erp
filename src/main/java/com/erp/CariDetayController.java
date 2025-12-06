package com.erp;

import com.erp.dao.TaksitDAO;
import com.erp.dao.TransactionDAO;
import com.erp.model.Taksit;
import com.erp.model.Transaction;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class CariDetayController {

    @FXML private Label lblAdSoyad;
    @FXML private Label lblTelefon;
    @FXML private Label lblBakiye;
    @FXML private Label lblSonIslem;

    private Cari secilenCari;


    @FXML private TableView<Transaction> transactionTable;
    @FXML private TableColumn<Transaction, String>  colType;
    @FXML private TableColumn<Transaction, Double>  colAmount;
    @FXML private TableColumn<Transaction, String>  colDescription;
    @FXML private TableColumn<Transaction, String>  colDate;


    @FXML private LineChart<String, Number> balanceChart;

    @FXML private TableView<Taksit> tblTaksitler;
    @FXML private TableColumn<Taksit, Integer> colFaturaNo;
    @FXML private TableColumn<Taksit, Integer> colTaksitNo;
    @FXML private TableColumn<Taksit, Double>  colTutar;
    @FXML private TableColumn<Taksit, String>  colSonTarih;
    @FXML private TableColumn<Taksit, String>  colDurum;
    @FXML private TableColumn<Taksit, Void>    colOde;


    public void setCari(Cari cari) {

        this.secilenCari = cari;

        lblAdSoyad.setText(cari.getAdsoyad());
        lblTelefon.setText(cari.getTelefon());
        lblSonIslem.setText(cari.getSon_islem());


        double guncel = TransactionDAO.hesaplaCariBakiyesiFromTransactions(cari.getId());
        lblBakiye.setText(String.valueOf(guncel));
        secilenCari.setBakiye(guncel);

        loadTransactions(cari.getId());
        loadBalanceChart(cari.getId());
        loadTaksitler(cari.getId());
    }


    private void loadTransactions(int cariId) {
        colType.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getType()));
        colAmount.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getAmount()).asObject());
        colDescription.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescription()));
        colDate.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDate()));

        transactionTable.getItems().setAll(
                TransactionDAO.getTransactionsByCariId(cariId)
        );
    }


    private void loadBalanceChart(int cariId) {

        balanceChart.getData().clear();
        List<Transaction> list = TransactionDAO.getTransactionsByCariId(cariId);

        XYChart.Series<String, Number> s = new XYChart.Series<>();
        s.setName("Bakiye");

        double bakiye = 0;

        for (Transaction t : list) {

            switch (t.getType()) {
                case "FATURA":
                    bakiye += t.getAmount();
                    break;
                case "TAHSILAT":
                case "TAKSIT":
                    bakiye -= t.getAmount();
                    break;
            }

            s.getData().add(new XYChart.Data<>(t.getDate(), bakiye));
        }

        balanceChart.getData().add(s);
    }


    private void loadTaksitler(int cariId) {

        List<Taksit> taksitler = TaksitDAO.getTaksitlerByCariId(cariId);

        colFaturaNo.setCellValueFactory(t -> new SimpleIntegerProperty(t.getValue().getFaturaId()).asObject());
        colTaksitNo.setCellValueFactory(t -> new SimpleIntegerProperty(t.getValue().getTaksitNo()).asObject());
        colTutar   .setCellValueFactory(t -> new SimpleDoubleProperty(t.getValue().getTutar()).asObject());
        colSonTarih.setCellValueFactory(t -> new SimpleStringProperty(t.getValue().getSonOdemeTarihi().toString()));
        colDurum   .setCellValueFactory(t -> new SimpleStringProperty(t.getValue().isOdendi() ? "Ödendi" : "Bekliyor"));

        colOde.setCellFactory(col -> new TableCell<>() {

            private final Button btn = new Button("Öde");

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);

                if (empty) {
                    setGraphic(null);
                    return;
                }

                Taksit t = getTableView().getItems().get(getIndex());

                if (t.isOdendi()) {
                    setGraphic(new Label("✓"));
                    return;
                }

                btn.setOnAction(e -> taksitOde(t));
                setGraphic(btn);
            }
        });

        tblTaksitler.getItems().setAll(taksitler);
    }

    private void taksitOde(Taksit t) {

        boolean ok = TaksitDAO.taksitOde(t.getId());

        if (ok) {


            TransactionDAO.addTaksitTransaction(
                    t.getCariId(),
                    t.getTutar(),
                    t.getTaksitNo(),
                    t.getFaturaId()
            );


            loadTaksitler(t.getCariId());
            loadTransactions(t.getCariId());
            loadBalanceChart(t.getCariId());

            double yeni = TransactionDAO.hesaplaCariBakiyesiFromTransactions(t.getCariId());
            lblBakiye.setText(String.valueOf(yeni));
            secilenCari.setBakiye(yeni);


            int idx = CariListesiController.cariListesi.indexOf(secilenCari);
            if (idx >= 0) {
                CariListesiController.cariListesi.set(idx, secilenCari);
            }


            if (CariListesiController.tableRef != null) {
                CariListesiController.tableRef.getItems().setAll(CariListesiController.cariListesi);
                CariListesiController.tableRef.refresh();
            }

            new Alert(Alert.AlertType.INFORMATION, "Taksit ödendi!").showAndWait();
        }
    }


    @FXML
    private void yeniFaturaAc() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/fatura_ekle.fxml"));
            Parent root = loader.load();

            FaturaEkleController c = loader.getController();
            c.setCari(secilenCari);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            loadTransactions(secilenCari.getId());
            loadBalanceChart(secilenCari.getId());
            loadTaksitler(secilenCari.getId());
            lblBakiye.setText(String.valueOf(secilenCari.getBakiye()));

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void kapat() {
        ((Stage) lblAdSoyad.getScene().getWindow()).close();
    }
}
