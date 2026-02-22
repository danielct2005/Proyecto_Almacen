package com.ceballos.proyectoalmacen;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;

public class ConexionDB {

    // Esta es la ruta de tu base de datos. Se creará un archivo llamado "almacen.db" en la carpeta de tu proyecto.
    private static final String URL = "jdbc:sqlite:almacen.db";

    // Método para establecer la conexión
    public static Connection conectar() {
        try {
            return DriverManager.getConnection(URL);
        } catch (Exception e) {
            System.out.println("Error de conexión: " + e.getMessage());
            return null;
        }
    }

    // Método para preparar la base de datos al iniciar el programa
    public static void inicializarBaseDeDatos() {
        // 1. Creamos la tabla 'productos' si es que no existe
        String sqlCrearTabla = "CREATE TABLE IF NOT EXISTS productos ("
                + " codigo_barras TEXT PRIMARY KEY,"
                + " nombre TEXT NOT NULL,"
                + " precio INTEGER NOT NULL"
                + ");";

        try (Connection conn = conectar();
             Statement stmt = conn.createStatement()) {

            // Ejecutamos la creación de la tabla
            stmt.execute(sqlCrearTabla);
            System.out.println("Base de datos y tabla 'productos' verificadas/creadas con éxito.");

            // 2. Insertamos un par de productos de prueba para tener algo que vender
            // (Usamos INSERT OR IGNORE para que no dé error si reinicias el programa y ya existen)
            String sqlInsertar = "INSERT OR IGNORE INTO productos (codigo_barras, nombre, precio) VALUES (?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlInsertar)) {

                // Producto 1: Coca-Cola
                pstmt.setString(1, "123"); // El código de barras será "123"
                pstmt.setString(2, "Bebida Coca-Cola 2L");
                pstmt.setInt(3, 2000);
                pstmt.executeUpdate();

                // Producto 2: Pan
                pstmt.setString(1, "456"); // El código de barras será "456"
                pstmt.setString(2, "Pan Hallulla 1kg");
                pstmt.setInt(3, 1500);
                pstmt.executeUpdate();

                System.out.println("Productos de prueba inyectados.");
            }

        } catch (Exception e) {
            System.out.println("Error en la BD: " + e.getMessage());
        }
    }
    // Método para buscar un producto por su código de barras
    public static Producto buscarProductoPorCodigo(String codigo) {
        String sql = "SELECT nombre, precio FROM productos WHERE codigo_barras = ?";

        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Reemplazamos el "?" por el código que escribiste
            pstmt.setString(1, codigo);

            // Ejecutamos la consulta y guardamos el resultado
            java.sql.ResultSet rs = pstmt.executeQuery();

            // Si encontró algo, armamos el Producto y lo devolvemos
            if (rs.next()) {
                String nombre = rs.getString("nombre");
                int precio = rs.getInt("precio");
                return new Producto(nombre, precio);
            }

        } catch (Exception e) {
            System.out.println("Error al buscar: " + e.getMessage());
        }

        // Si no encontró el código, devuelve null (nada)
        return null;
    }
    // Método para guardar un nuevo producto en la base de datos
    public static boolean agregarProducto(String codigo, String nombre, int precio) {
        String sql = "INSERT INTO productos (codigo_barras, nombre, precio) VALUES (?, ?, ?)";

        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, codigo);
            pstmt.setString(2, nombre);
            pstmt.setInt(3, precio);

            // Ejecutamos la orden de inserción
            pstmt.executeUpdate();
            return true; // Retorna verdadero si se guardó con éxito

        } catch (Exception e) {
            System.out.println("Error al guardar producto: " + e.getMessage());
            return false; // Retorna falso si hubo un error (ej: el código ya existía)
        }
    }
}