package com.erp.model;

import java.time.LocalDate;

public class Taksit {

    private int id;
    private int faturaId;
    private int cariId;
    private int taksitNo;
    private double tutar;
    private LocalDate sonOdemeTarihi;
    private boolean odendi;

    public Taksit() {}

    public Taksit(int id, int faturaId, int cariId, int taksitNo, double tutar, LocalDate sonOdemeTarihi, boolean odendi) {
        this.id = id;
        this.faturaId = faturaId;
        this.cariId = cariId;
        this.taksitNo = taksitNo;
        this.tutar = tutar;
        this.sonOdemeTarihi = sonOdemeTarihi;
        this.odendi = odendi;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getFaturaId() { return faturaId; }
    public void setFaturaId(int faturaId) { this.faturaId = faturaId; }

    public int getCariId() { return cariId; }
    public void setCariId(int cariId) { this.cariId = cariId; }

    public int getTaksitNo() { return taksitNo; }
    public void setTaksitNo(int taksitNo) { this.taksitNo = taksitNo; }

    public double getTutar() { return tutar; }
    public void setTutar(double tutar) { this.tutar = tutar; }

    public LocalDate getSonOdemeTarihi() { return sonOdemeTarihi; }
    public void setSonOdemeTarihi(LocalDate sonOdemeTarihi) { this.sonOdemeTarihi = sonOdemeTarihi; }

    public boolean isOdendi() { return odendi; }
    public void setOdendi(boolean odendi) { this.odendi = odendi; }
}
