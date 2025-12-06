package com.erp.dao;

import com.erp.model.Transaction;
import com.erp.Database;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {


    public static List<Transaction> getTransactionsByCariId(int cariId) {
        List<Transaction> list = new ArrayList<>();

        String sql = "SELECT * FROM cari_transactions WHERE cari_id = ? ORDER BY date ASC";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, cariId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Transaction(
                        rs.getInt("id"),
                        rs.getInt("cari_id"),
                        rs.getString("type"),
                        rs.getDouble("amount"),
                        rs.getString("description"),
                        rs.getString("date")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public static void addTransaction(int cariId, String type, double tutar, String description) {

        String sql = "INSERT INTO cari_transactions (cari_id, type, amount, description,date) VALUES (?, ?, ?, ?,?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, cariId);
            ps.setString(2, type);          // FATURA / TAHSILAT
            ps.setDouble(3, tutar);         // DAİMA POZİTİF
            ps.setString(4, description);
            ps.setDate(5, java.sql.Date.valueOf(java.time.LocalDate.now()));


            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void addTaksitTransaction(int cariId, double tutar, int taksitNo, int faturaId) {

        String sql = "INSERT INTO cari_transactions (cari_id, type, amount, description, date) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, cariId);
            ps.setString(2, "TAKSIT");     // 🔥 TAKSİTLERİN TYPE'I BU OLMALI
            ps.setDouble(3, tutar);        // DAİMA POZİTİF
            ps.setString(4, "Fatura " + faturaId + " - Taksit " + taksitNo + " Ödemesi");
            ps.setDate(5, java.sql.Date.valueOf(java.time.LocalDate.now()));

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static double hesaplaCariBakiyesiFromTransactions(int cariId) {

        String sql = """
                SELECT IFNULL(SUM(
                    CASE 
                        WHEN type = 'FATURA' THEN amount
                        WHEN type IN ('TAHSILAT', 'TAKSIT') THEN -amount
                        ELSE 0
                    END
                ), 0) AS bakiye
                FROM cari_transactions
                WHERE cari_id = ?
                """;

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, cariId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getDouble("bakiye");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0.0;
    }
}
