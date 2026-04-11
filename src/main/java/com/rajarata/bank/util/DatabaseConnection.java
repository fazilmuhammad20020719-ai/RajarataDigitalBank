package com.rajarata.bank.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    
    // Database Credentials
    private static final String HOST = "localhost";
    private static final String PORT = "3306";
    private static final String DATABASE = "rajarata_bank";
    private static final String USER = "root";
    
    // குறிப்பு: நீங்கள் XAMPP அல்லது WAMP பயன்படுத்துவதால் பெரும்பாலும் Password இருக்காது (""). 
    // ஒருவேளை நீங்கள் Password செட் செய்திருந்தால் இங்கு கொடுக்கவும்.
    private static final String PASSWORD = ""; 

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE;

    // டேட்டாபேஸ் இணைப்பை ஏற்படுத்தும் Method
    public static Connection getConnection() throws SQLException {
        try {
            // MySQL Driver-ஐ லோட் செய்தல்
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL Driver கிடைக்கவில்லை! pom.xml-ல் MySQL Dependency உள்ளதா என சரிபார்க்கவும்.");
            e.printStackTrace();
            throw new SQLException("Database Driver not found.");
        }
    }
}