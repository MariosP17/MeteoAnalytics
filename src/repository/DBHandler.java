package repository;

import model.City;
import org.sqlite.*;

import java.sql.*;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

public class DBHandler {
    private static final String ConnectionString = "jdbc:sqlite:OpenMeteo.db";

    // Helper method to get a connection with foreign keys enabled
    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(ConnectionString);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }
}