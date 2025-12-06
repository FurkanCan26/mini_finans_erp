package com.erp;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class Database {

    private static final String URL  = "jdbc:mysql://localhost:3306/mini_finans_erp?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "Furkan26.";

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


    public static List<Cari> getCariler() {
        List<Cari> list = new ArrayList<>();

        String sql = "SELECT id, adsoyad, telefon, bakiye, son_islem FROM cariler";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cari c = new Cari(
                        rs.getInt("id"),
                        rs.getString("adsoyad"),
                        rs.getString("telefon"),
                        rs.getDouble("bakiye"),
                        rs.getString("son_islem")
                );
                list.add(c);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
}
