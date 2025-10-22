package com.veterinaria.util;

import io.github.cdimascio.dotenv.Dotenv;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utilidad pequeña para probar la conexión JDBC usando las propiedades del sistema
 * o (si faltan) leyendo el archivo .env del proyecto.
 * Ejecuta desde IntelliJ como aplicación Java: run JdbcTester.main()
 */
public class JdbcTester {

    public static void main(String[] args) {
        // Intenta obtener desde System properties
        String url = System.getProperty("DB_URL");
        String user = System.getProperty("DB_USERNAME");
        String pass = System.getProperty("DB_PASSWORD");

        // Si falta alguna propiedad, intenta cargar .env (misma lógica que VeterinariaApplication)
        if (url == null || user == null || pass == null) {
            System.out.println("[jdbc-tester] Algunas propiedades no están definidas como -D. Intentando cargar .env...");
            try {
                Dotenv dotenv = Dotenv.configure()
                        .ignoreIfMissing()
                        .ignoreIfMalformed()
                        .load();
                if (url == null) url = dotenv.get("DB_URL");
                if (user == null) user = dotenv.get("DB_USERNAME");
                if (pass == null) pass = dotenv.get("DB_PASSWORD");
            } catch (Exception ex) {
                System.out.println("[jdbc-tester] Error al leer .env: " + ex.getMessage());
            }
        }

        System.out.println("[jdbc-tester] DB_URL=" + (url != null ? url : "(not-set)"));
        System.out.println("[jdbc-tester] DB_USERNAME=" + (user != null ? user : "(not-set)"));
        System.out.println("[jdbc-tester] DB_PASSWORD present=" + (pass != null && !pass.isEmpty()));

        if (url == null || user == null || pass == null) {
            System.out.println("[jdbc-tester] ERROR: faltan datos de conexión. Define las propiedades del sistema o añade un archivo .env con DB_URL, DB_USERNAME y DB_PASSWORD.");
            System.exit(2);
        }

        System.out.println("[jdbc-tester] Intentando conectar...");
        try (Connection c = DriverManager.getConnection(url, user, pass)) {
            System.out.println("[jdbc-tester] Conexión OK. AutoCommit=" + c.getAutoCommit());
            System.exit(0);
        } catch (SQLException e) {
            System.out.println("[jdbc-tester] Error al conectar: " + e.getMessage());
            e.printStackTrace(System.out);
            System.exit(3);
        }
    }
}
