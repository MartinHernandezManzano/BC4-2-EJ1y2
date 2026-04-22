package org.example;

import java.sql.*;
import java.util.Scanner;

public class Ejercicio1 {
    /*
    Try exterioir con la Connection y dentro varios try anidados, segun la consulta
    */
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try (Connection conn = Conexion.getConnection()) {
        /*
        Consulta para mostrar todos los ciclistas
         */
            // CONSULTA SQL
            String sqlTodos = "SELECT C.ID_CICLISTA, C.NOMBRE, C.NACIONALIDAD, C.EDAD, E.NOMBRE " +
                    "FROM CICLISTA C JOIN EQUIPO E ON C.ID_EQUIPO = E.ID_EQUIPO";

            try (PreparedStatement ps = conn.prepareStatement(sqlTodos);
                 ResultSet rs = ps.executeQuery()) {

                System.out.println("--- TODOS LOS CICLISTAS ---");
                while (rs.next()) {
                    System.out.println(
                            rs.getInt("ID_CICLISTA")     + " - " +
                                    rs.getString(2)              + " - " +
                                    rs.getString("NACIONALIDAD") + " - " +
                                    rs.getInt("EDAD")            + " - " +
                                    rs.getString(5)
                    );
                }
            }

            /*
            Consulta que filtra por equipo
             */
            System.out.print("\nPaís del equipo: ");
            String pais = sc.nextLine().trim();

            if (pais.isEmpty() || pais.matches(".*\\d.*")) {
                System.out.println("Error: introduce un nombre de país válido (sin números).");
                return;
            }
            //CONSULTA SQL
            String sqlPais = "SELECT C.ID_CICLISTA, C.NOMBRE, C.NACIONALIDAD, C.EDAD, E.NOMBRE " +
                    "FROM CICLISTA C JOIN EQUIPO E ON C.ID_EQUIPO = E.ID_EQUIPO " +
                    "WHERE UPPER(E.PAIS) = UPPER(?)";

            try (PreparedStatement ps = conn.prepareStatement(sqlPais)) {
                ps.setString(1, pais);
                try (ResultSet rs = ps.executeQuery()) {
                    System.out.println("\n--- CICLISTAS DE " + pais.toUpperCase() + " ---");
                    boolean encontrado = false;
                    /*
                    Procesamos el RS
                     */
                    while (rs.next()) {
                        encontrado = true;
                        System.out.println(
                                rs.getInt("ID_CICLISTA")     + " - " +
                                        rs.getString(2)              + " - " +
                                        rs.getString("NACIONALIDAD") + " - " +
                                        rs.getInt("EDAD")            + " - " +
                                        rs.getString(5)
                        );
                    }
                    if (!encontrado) {
                        System.out.println("No se encontraron ciclistas para: " + pais);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error SQL: " + e.getMessage());
        }
    }
}