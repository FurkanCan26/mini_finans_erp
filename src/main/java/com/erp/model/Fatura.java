package com.erp.model;

import java.time.LocalDate;

public class Fatura {
    private int id;
    private int cariId;
    private LocalDate tarih;
    private double toplamTutar;
    private String aciklama;
    private int vadeSayisi;

    public Fatura() {}

    public Fatura(int id, int cariId, LocalDate tarih, double toplamTutar, String aciklama) {
        this.id = id;
        this.cariId = cariId;
        this.tarih = tarih;
        this.toplamTutar = toplamTutar;
        this.aciklama = aciklama;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCariId() { return cariId; }
    public void setCariId(int cariId) { this.cariId = cariId; }

    public LocalDate getTarih() { return tarih; }
    public void setTarih(LocalDate tarih) { this.tarih = tarih; }

    public double getToplamTutar() { return toplamTutar; }
    public void setToplamTutar(double toplamTutar) { this.toplamTutar = toplamTutar; }

    public String getAciklama() { return aciklama; }
    public void setAciklama(String aciklama) { this.aciklama = aciklama; }
    public int getVadeSayisi() {
        return vadeSayisi;
    }

    public void setVadeSayisi(int vadeSayisi) {
        this.vadeSayisi = vadeSayisi;
    }

}

