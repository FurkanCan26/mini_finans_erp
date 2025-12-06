package com.erp.dao;

import com.erp.DBConnection;
import com.erp.model.Fatura;
import com.erp.model.FaturaKalem;

import java.sql.*;
import java.time.LocalDate;
import java.util.List;

public class FaturaDAO {

    private Connection conn;

    public FaturaDAO() {
        this.conn = DBConnection.getConnection();
    }


    public int yeniFaturaOlustur(Fatura fatura) {
        String sql = "INSERT INTO faturalar (cari_id, tarih, toplam_tutar, aciklama, vade_sayisi) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, fatura.getCariId());
            ps.setDate(2, Date.valueOf(fatura.getTarih()));
            ps.setDouble(3, fatura.getToplamTutar());
            ps.setString(4, fatura.getAciklama());
            ps.setInt(5, fatura.getVadeSayisi());

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }


    public void kalemEkle(FaturaKalem kalem) {
        String sql = "INSERT INTO fatura_kalemleri (fatura_id, urun_adi, miktar, birim_fiyat, tutar) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kalem.getFaturaId());
            ps.setString(2, kalem.getUrunAdi());
            ps.setInt(3, kalem.getMiktar());
            ps.setDouble(4, kalem.getBirimFiyat());
            ps.setDouble(5, kalem.getTutar());
            ps.executeUpdate();
        }
        catch (SQLException e) { e.printStackTrace(); }
    }


    private void taksitOlustur(int faturaId, Fatura fatura) throws SQLException {

        int vade = fatura.getVadeSayisi();

        if (vade <= 1) {
            return;
        }

        double aylikTutar = fatura.getToplamTutar() / vade;

        String sql = "INSERT INTO taksitler (fatura_id, cari_id, taksit_no, tutar, son_odeme_tarihi, odendi) " +
                "VALUES (?, ?, ?, ?, ?, 0)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            for (int i = 1; i <= vade; i++) {

                LocalDate sonTarih = fatura.getTarih().plusMonths(i);

                ps.setInt(1, faturaId);
                ps.setInt(2, fatura.getCariId());
                ps.setInt(3, i);
                ps.setDouble(4, aylikTutar);
                ps.setDate(5, Date.valueOf(sonTarih));

                ps.addBatch();
            }

            ps.executeBatch();
        }
    }


    public boolean faturaKaydet(Fatura fatura, List<FaturaKalem> kalemler) {
        try {
            conn.setAutoCommit(false);

            int faturaId = yeniFaturaOlustur(fatura);
            if (faturaId <= 0) {
                conn.rollback();
                conn.setAutoCommit(true);
                return false;
            }

            for (FaturaKalem k : kalemler) {
                k.setFaturaId(faturaId);
                kalemEkle(k);
            }

            taksitOlustur(faturaId, fatura);

            cariBakiyesiArtir(fatura.getCariId(), fatura.getToplamTutar());


            String sql = "INSERT INTO cari_transactions (cari_id, type, amount, description, date) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, fatura.getCariId());
            ps.setString(2, "FATURA");
            ps.setDouble(3, fatura.getToplamTutar());
            ps.setString(4, fatura.getAciklama() != null ? fatura.getAciklama() : "Satış Faturası");
            ps.setDate(5, java.sql.Date.valueOf(LocalDate.now()));
            ps.executeUpdate();

            conn.commit();
            conn.setAutoCommit(true);

            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            try { conn.rollback(); } catch (SQLException ignored) {}
            return false;
        }
    }


    private void cariBakiyesiArtir(int cariId, double tutar) throws SQLException {
        String sql = "UPDATE cariler SET bakiye = bakiye + ? WHERE id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, tutar);
            ps.setInt(2, cariId);
            ps.executeUpdate();
        }
    }
}
