package com.erp;

public class Cari {

    private int id;
    private String adsoyad;   // MySQL kolon adıyla birebir aynı
    private String telefon;
    private double bakiye;
    private String son_islem; // MySQL kolon adıyla aynı

    public Cari(int id, String adsoyad, String telefon, double bakiye, String son_islem) {
        this.id = id;
        this.adsoyad = adsoyad;
        this.telefon = telefon;
        this.bakiye = bakiye;
        this.son_islem = son_islem;
    }

    public int getId() { return id; }
    public String getAdsoyad() { return adsoyad; }
    public String getTelefon() { return telefon; }
    public double getBakiye() { return bakiye; }
    public String getSon_islem() { return son_islem; }

    public void setBakiye(double bakiye) {
        this.bakiye = bakiye;
    }

    public void setSon_islem(String son_islem) {
        this.son_islem = son_islem;
    }

    @Override
    public String toString() {
        return adsoyad;
    }
}
