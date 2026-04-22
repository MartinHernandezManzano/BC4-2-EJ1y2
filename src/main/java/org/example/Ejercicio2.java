package org.example;
import java.sql.*;
import java.util.*;

public class Ejercicio2 {
    /*
    Antes del main, voy a definir los métodos para insertar, actualizar y eliminar.
    El main constará de un do-while con un switch anidado para el menú interactivo y según las opciones ejecutará los métodos oportunos.
    Toddo ello dentro de un try-with-resources para comunnicarse con el SGBD.
     */

    /*
    Empezamos con el métod para insertar.
    Funciona así:
        -Pide los parámetros a insertar por escáner
        -Verifica con una consulta SELECT 1 y procesa con un if en lugar de un while ya que solo devuelve un elemento.
        -Obtiene el ID máximo mediante una consulta SELECT MAX(ID) + 1
        -Completa la consulta del INSERT con lo introducido
     */
    static void insertar(Connection conn, Scanner sc) throws SQLException {

        System.out.print("Nombre: ");
        String nombre = sc.nextLine();
        System.out.print("Nacionalidad: ");
        String nacionalidad = sc.nextLine();
        System.out.print("Edad: ");
        int edad = sc.nextInt();
        sc.nextLine();
        System.out.print("ID equipo: ");
        int idEquipo = sc.nextInt();
        sc.nextLine();

        // Verificar que el equipo existe
        String sqlCheck = "SELECT 1 FROM EQUIPO WHERE ID_EQUIPO = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlCheck)) {
            ps.setInt(1, idEquipo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("El equipo " + idEquipo + " no existe.");
                    return;
                }
            }
        }

        // Obtener nuevo ID
        int nuevoId;
        String sqlMax = "SELECT MAX(ID_CICLISTA) + 1 FROM CICLISTA";
        try (PreparedStatement ps = conn.prepareStatement(sqlMax);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            nuevoId = rs.getInt(1);
        }

        // Insertar
        String sqlInsert = "INSERT INTO CICLISTA (ID_CICLISTA, NOMBRE, NACIONALIDAD, EDAD, ID_EQUIPO) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
            ps.setInt(1, nuevoId);
            ps.setString(2, nombre);
            ps.setString(3, nacionalidad);
            ps.setInt(4, edad);
            ps.setInt(5, idEquipo);
            ps.executeUpdate();
            System.out.println("Ciclista insertado con ID: " + nuevoId);
        }
    }

    /*
    Ahora el métod de actualizar edad y equipo.
    Funciopna asi:
        -Pide el ID del ciclista
        -Verifica que el ciclista existe usado if(!rs.next)
        -Pide el nuevo equipo y la nueva edad
        -Verifica que el nuevo equipo existe con la misma lógica de if (en lugar de while)
        -Completa la consulta UPDATE con los parámetros introducidos
     */
    static void actualizar(Connection conn, Scanner sc) throws SQLException {

        System.out.print("ID del ciclista a actualizar: ");
        int idCiclista = sc.nextInt();
        sc.nextLine();

        // Verificar que el ciclista existe
        String sqlCheckCiclista = "SELECT 1 FROM CICLISTA WHERE ID_CICLISTA = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlCheckCiclista)) {
            ps.setInt(1, idCiclista);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("El ciclista " + idCiclista + " no existe.");
                    return;
                }
            }
        }

        System.out.print("Nueva edad: ");
        int nuevaEdad = sc.nextInt();
        sc.nextLine();
        System.out.print("Nuevo ID equipo: ");
        int nuevoIdEquipo = sc.nextInt();
        sc.nextLine();

        // Verificar que el nuevo equipo existe
        String sqlCheckEquipo = "SELECT 1 FROM EQUIPO WHERE ID_EQUIPO = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlCheckEquipo)) {
            ps.setInt(1, nuevoIdEquipo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("El equipo " + nuevoIdEquipo + " no existe.");
                    return;
                }
            }
        }

        // Actualizar
        String sqlUpdate = "UPDATE CICLISTA SET EDAD = ?, ID_EQUIPO = ? WHERE ID_CICLISTA = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
            ps.setInt(1, nuevaEdad);
            ps.setInt(2, nuevoIdEquipo);
            ps.setInt(3, idCiclista);
            ps.executeUpdate();
            System.out.println("Ciclista " + idCiclista + " actualizado correctamente.");
        }
    }

    /*
    Por último, el de eliminar.
    Funciona así:
        -Solicita el ID del ciclista a eliminar
        -Verifica su existencia
        -Confirma que queremos eliminarlo
        -Por última, elimina mediante una transacción la presencia del ciclista en la tabla participación y después elimina al ciclista.
            Al acabar, restaura el autocommit para el resto del programa.
     */
    static void eliminar(Connection conn, Scanner sc) throws SQLException {

        System.out.print("ID del ciclista a eliminar: ");
        int idCiclista = sc.nextInt();
        sc.nextLine();

        // Verificar que el ciclista existe
        String sqlCheck = "SELECT 1 FROM CICLISTA WHERE ID_CICLISTA = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlCheck)) {
            ps.setInt(1, idCiclista);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("El ciclista " + idCiclista + " no existe.");
                    return;
                }
            }
        }

        // Confirmar eliminación
        System.out.print("¿Seguro que quieres eliminar al ciclista " + idCiclista + "? (s/n): ");
        String confirmacion = sc.nextLine();
        if (!confirmacion.equalsIgnoreCase("s")) {
            System.out.println("Eliminación cancelada.");
            return;
        }

        // Transacción: primero participacion, luego ciclista
        conn.setAutoCommit(false);
        try {
            String sqlDeleteParticipacion = "DELETE FROM PARTICIPACION WHERE ID_CICLISTA = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlDeleteParticipacion)) {
                ps.setInt(1, idCiclista);
                ps.executeUpdate();
            }

            String sqlDeleteCiclista = "DELETE FROM CICLISTA WHERE ID_CICLISTA = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlDeleteCiclista)) {
                ps.setInt(1, idCiclista);
                ps.executeUpdate();
            }

            conn.commit();
            System.out.println("Ciclista " + idCiclista + " eliminado correctamente.");

        } catch (SQLException e) {
            conn.rollback();
            System.out.println("Error durante la eliminación, operación revertida: " + e.getMessage());
        } finally {
            conn.setAutoCommit(true); // restaurar para el resto del programa
        }
    }

    /*
    Aquí tenemos el main, que llama a los métodos que acabamos de definir
     */
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try (Connection conn = Conexion.getConnection()) {

            int opcion;
            do {
                System.out.println("\n--- MENÚ ---");
                System.out.println("1. Insertar ciclista");
                System.out.println("2. Actualizar ciclista");
                System.out.println("3. Eliminar ciclista");
                System.out.println("0. Salir");
                System.out.print("Opción: ");
                opcion = sc.nextInt();
                sc.nextLine(); // limpiar buffer

                switch (opcion) {
                    case 1: insertar(conn, sc); break;
                    case 2: actualizar(conn, sc); break;
                    case 3: eliminar(conn, sc); break;
                    case 0: System.out.println("Hasta luego."); break;
                    default: System.out.println("Opción no válida.");
                }

            } while (opcion != 0);

        } catch (SQLException e) {
            System.out.println("Error SQL: " + e.getMessage());
        }
    }
}
