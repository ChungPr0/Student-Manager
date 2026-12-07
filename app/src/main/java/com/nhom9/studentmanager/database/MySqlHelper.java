package com.nhom9.studentmanager.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MySqlHelper {
    private static final String URL = "jdbc:mysql://10.0.2.2:3306/qlsv_db?useUnicode=true&characterEncoding=UTF-8&useSSL=false&connectTimeout=5000";
    private static final String USER = "app_qlsv";
    private static final String PASS = "123456";

    static {
        try {
            Class.forName("com.mysql.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
