package com.erp;

import com.erp.dao.FaturaDAO;
import com.erp.Cari;
import com.erp.model.Fatura;
import com.erp.model.FaturaKalem;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;

public class FaturaEkleController {

    @FXML
    private Label lblCariAd;
    @FXML
    private DatePicker dpTarih;
    @FXML
    private TextField txtAciklama;

    @FXML
    private TextField txtUrunAdi;
    @FXML
    private TextField txtMiktar;
    @FXML
    private TextField txtBirimFiyat;

    @FXML
    private TableView<FaturaKalem> tblKalemler;
    @FXML
    private TableColumn<FaturaKalem, String> colUrun;
    @FXML
    private TableColumn<FaturaKalem, Integer> colMiktar;
    @FXML
    private TableColumn<FaturaKalem, Double> colBirimFiyat;
    @FXML
    private TableColumn<FaturaKalem, Double> colTutar;
    @FXML
    private TextField txtVadeSayisi;


    @FXML
    private Label lblToplam;

    private ObservableList<FaturaKalem> kalemList = FXCollections.observableArrayList();
    private FaturaDAO faturaDAO = new FaturaDAO();

    private Cari secilenCari;

    @FXML
    public void initialize() {
        colUrun.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getUrunAdi()));
        colMiktar.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getMiktar()).asObject());
        colBirimFiyat.setCellValueFactory(cellData -> new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getBirimFiyat()).asObject());
        colTutar.setCellValueFactory(cellData -> new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getTutar()).asObject());

        tblKalemler.setItems(kalemList);
        dpTarih.setValue(LocalDate.now());
        lblToplam.setText("0.00");
    }


    public void setCari(Cari cari) {
        this.secilenCari = cari;
        lblCariAd.setText(cari.getAdsoyad());
    }

    @FXML
    private void kalemEkle() {
        try {
            String urun = txtUrunAdi.getText();
            int miktar = Integer.parseInt(txtMiktar.getText());
            double birimFiyat = Double.parseDouble(txtBirimFiyat.getText());
            double tutar = miktar * birimFiyat;

            FaturaKalem k = new FaturaKalem();
            k.setUrunAdi(urun);
            k.setMiktar(miktar);
            k.setBirimFiyat(birimFiyat);
            k.setTutar(tutar);

            kalemList.add(k);
            tblKalemler.refresh();

            hesaplaToplam();

            txtUrunAdi.clear();
            txtMiktar.clear();
            txtBirimFiyat.clear();

        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Lütfen miktar ve fiyatı doğru girin.").showAndWait();
        }
    }

    private void hesaplaToplam() {
        double toplam = 0;
        for (FaturaKalem k : kalemList) {
            toplam += k.getTutar();
        }
        lblToplam.setText(String.format("%.2f", toplam));
    }

    @FXML
    private void faturaKaydet() {

        if (secilenCari == null) {
            new Alert(Alert.AlertType.WARNING, "Cari seçili değil!").showAndWait();
            return;
        }

        if (kalemList.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "En az bir kalem ekleyin!").showAndWait();
            return;
        }

        LocalDate tarih = dpTarih.getValue();
        String aciklama = txtAciklama.getText();
        double toplam = Double.parseDouble(lblToplam.getText().replace(",", "."));

        Fatura f = new Fatura();
        f.setCariId(secilenCari.getId());
        f.setTarih(tarih);
        f.setToplamTutar(toplam);
        f.setAciklama(aciklama);

        int vadeSayisi = 1;
        try {
            vadeSayisi = Integer.parseInt(txtVadeSayisi.getText());
        } catch (Exception ignored) {
            vadeSayisi = 1;
        }
        f.setVadeSayisi(vadeSayisi);

        boolean basarili = faturaDAO.faturaKaydet(f, kalemList);

        if (basarili) {


            secilenCari.setSon_islem("Fatura: " + toplam + "₺");


            int index = CariListesiController.cariListesi.indexOf(secilenCari);
            CariListesiController.cariListesi.set(index, secilenCari);

            new Alert(Alert.AlertType.INFORMATION, "Fatura kaydedildi.").showAndWait();
            pencereKapat();
        }
        else {
            new Alert(Alert.AlertType.ERROR, "Fatura kaydedilemedi.").showAndWait();
        }
    }

    @FXML
    private void iptal() {
        pencereKapat();
    }

    private void pencereKapat() {
        Stage stage = (Stage) lblCariAd.getScene().getWindow();
        stage.close();
    }
}
