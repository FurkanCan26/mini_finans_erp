package com.erp.dao;

import com.erp.Database;
import com.erp.model.Taksit;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TaksitDAO {


    public static List<Taksit> getTaksitlerByCariId(int cariId) {
        List<Taksit> list = new ArrayList<>();

        String sql = "SELECT * FROM taksitler WHERE cari_id = ? ORDER BY taksit_no ASC";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, cariId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Taksit(
                        rs.getInt("id"),
                        rs.getInt("fatura_id"),
                        rs.getInt("cari_id"),
                        rs.getInt("taksit_no"),
                        rs.getDouble("tutar"),
                        rs.getDate("son_odeme_tarihi").toLocalDate(),
                        rs.getBoolean("odendi")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }


    public static boolean taksitOde(int taksitId) {

        String sql = "UPDATE taksitler SET odendi = 1 WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, taksitId);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }


    public static void bakiyeDus(int cariId, double tutar) {

        String sql = "UPDATE cariler SET bakiye = bakiye - ? WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, tutar);
            ps.setInt(2, cariId);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
