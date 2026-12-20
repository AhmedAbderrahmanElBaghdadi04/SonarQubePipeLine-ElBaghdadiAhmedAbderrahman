package com.tp.sonar;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Accès aux utilisateurs.
 * VULNÉRABILITÉS VOLONTAIRES (TP SonarQube) :
 *  - identifiants de base de données écrits en dur ;
 *  - requête SQL construite par concaténation (injection SQL).
 */
public class UserRepository {

    // Vulnérabilité : mot de passe en dur dans le code
    private static final String DB_URL = "jdbc:mysql://localhost:3306/app";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "admin123";

    public String findEmailByLogin(String login) {
        String email = null;
        try {
            Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            Statement statement = connection.createStatement();
            // Vulnérabilité : injection SQL (entrée utilisateur concaténée)
            String sql = "SELECT email FROM users WHERE login = '" + login + "'";
            ResultSet resultSet = statement.executeQuery(sql);
            if (resultSet.next()) {
                email = resultSet.getString("email");
            }
            // Mauvaise pratique : ressources jamais fermées
        } catch (SQLException e) {
            // Mauvaise pratique : trace affichée au lieu d'être journalisée
            e.printStackTrace();
        }
        return email;
    }

    public void deleteUser(String id) throws SQLException {
        Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        Statement statement = connection.createStatement();
        // Vulnérabilité : injection SQL
        statement.executeUpdate("DELETE FROM users WHERE id = " + id);
    }
}
