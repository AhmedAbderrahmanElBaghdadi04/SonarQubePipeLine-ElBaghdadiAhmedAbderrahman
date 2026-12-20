package com.tp.sonar;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Affiche un commentaire envoyé par l'utilisateur.
 * VULNÉRABILITÉ VOLONTAIRE (TP SonarQube) : XSS réfléchi,
 * le paramètre est renvoyé dans la page HTML sans échappement.
 */
public class CommentServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String comment = request.getParameter("comment");
        String author = request.getParameter("author");
        response.setContentType("text/html");
        // Vulnérabilité : XSS (entrée utilisateur écrite telle quelle dans le HTML)
        response.getWriter().write("<html><body><h2>Commentaire de " + author + "</h2><p>"
                + comment + "</p></body></html>");
    }
}
