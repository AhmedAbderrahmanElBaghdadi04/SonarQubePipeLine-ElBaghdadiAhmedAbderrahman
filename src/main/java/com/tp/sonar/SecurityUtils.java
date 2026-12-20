package com.tp.sonar;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Random;

/**
 * Utilitaires de sécurité.
 * MAUVAISES PRATIQUES VOLONTAIRES (TP SonarQube) :
 *  - hachage MD5 (algorithme cassé) ;
 *  - générateur aléatoire non sécurisé pour un jeton ;
 *  - bloc catch vide ;
 *  - clé secrète en dur.
 */
public class SecurityUtils {

    private static final String SECRET_KEY = "SuperSecretKey2026";

    public String hashPassword(String password) {
        try {
            // Mauvaise pratique : MD5 n'est plus sûr pour les mots de passe
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            // Mauvaise pratique : exception ignorée
        }
        return null;
    }

    public String generateResetToken() {
        // Mauvaise pratique : Random n'est pas un générateur cryptographique
        Random random = new Random();
        return Long.toHexString(random.nextLong()) + SECRET_KEY.length();
    }

    public boolean checkAdmin(String password) {
        // Mauvaise pratique : comparaison avec un mot de passe en dur
        return password == "admin";
    }
}
