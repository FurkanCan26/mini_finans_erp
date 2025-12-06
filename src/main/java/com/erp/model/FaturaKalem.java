package com.erp.model;

public class FaturaKalem {
    private int id;
    private int faturaId;
    private String urunAdi;
    private int miktar;
    private double birimFiyat;
    private double tutar;

    public FaturaKalem() {}

    public FaturaKalem(int id, int faturaId, String urunAdi, int miktar, double birimFiyat, double tutar) {
        this.id = id;
        this.faturaId = faturaId;
        this.urunAdi = urunAdi;
        this.miktar = miktar;
        this.birimFiyat = birimFiyat;
        this.tutar = tutar;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getFaturaId() { return faturaId; }
    public void setFaturaId(int faturaId) { this.faturaId = faturaId; }

    public String getUrunAdi() { return urunAdi; }
    public void setUrunAdi(String urunAdi) { this.urunAdi = urunAdi; }

    public int getMiktar() { return miktar; }
    public void setMiktar(int miktar) { this.miktar = miktar; }

    public double getBirimFiyat() { return birimFiyat; }
    public void setBirimFiyat(double birimFiyat) { this.birimFiyat = birimFiyat; }

    public double getTutar() { return tutar; }
    public void setTutar(double tutar) { this.tutar = tutar; }
}
