
package conexionBD;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class Conexion {
    
    public static Connection conectar(){
       String baseDeDatos = "la_favorita";
        String usuario = "root";
        String password = "12345678";
        String host = "localhost";
        String puerto = "3306";
        String ConecURL = "jdbc:mysql://" + host + ":" + puerto + "/" + baseDeDatos + "?useSSL=false&serverTimezone=UTC";

        Connection cn = null;
        try {
            cn = DriverManager.getConnection(ConecURL, usuario, password);
            System.out.println("Conexión exitosa a la base de datos.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Error al conectar a la base de datos: " + ex.getMessage());
        }
        return cn;
    }
    
        public static boolean validarPreguntasSeguridad( String fechaNacimiento, String frutaFavorita) {
        String sql = "SELECT * FROM usuarios WHERE fechaNacimiento = ? AND frutaFavorita = ?";

        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            
            pstmt.setDate(1, java.sql.Date.valueOf(fechaNacimiento));
            pstmt.setString(2, frutaFavorita);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return true;
            } else {
                return false;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
        public static boolean validacionUsuario(String usuario, String contrasena) {
            
        String sql = "SELECT * FROM usuarios WHERE usuario = ? AND contraseña = ?";

        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, usuario);
            pstmt.setString(2, contrasena);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return true;
            } else {
                return false;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
        
        public static boolean codigoBarraExiste(String codigoBarra) {
        String sql = "SELECT 1 FROM productos WHERE codigoBarra = ?";

        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, codigoBarra);
            ResultSet rs = pstmt.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
        
            public static List<Object[]> obtenerProductos() {
        List<Object[]> productos = new ArrayList<>();
        String sql = "SELECT codigoBarra, nombre, cantidadProducto, precioVenta FROM productos";
        
        try (Connection conn = Conexion.conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String codigoBarra = rs.getString("codigoBarra");
                String nombre = rs.getString("nombre");
                int cantidad = rs.getInt("cantidadProducto");
                double precio = rs.getDouble("precioVenta");
                String existencia = cantidad > 0 ? "SI" : "NO";

                productos.add(new Object[]{codigoBarra, nombre, cantidad, existencia, precio});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return productos;
    }
        
      // Método para buscar un producto por código de barras
    public static String buscarProducto(String codigoBarra) {
        String sql = "SELECT nombre FROM productos WHERE codigoBarra = ?";
        
        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, codigoBarra);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getString("nombre");
            } else {
                return null;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
    
        // Método para actualizar la cantidad del producto en la base de datos
    public static boolean actualizarCantidadProducto(int id, int cantidadARestar) {
        String querySelect = "SELECT cantidadProducto FROM productos WHERE id = ?";
        String queryUpdate = "UPDATE productos SET cantidadProducto = ? WHERE id = ?";
        
        try (Connection conn = conectar();
             PreparedStatement pstmtSelect = conn.prepareStatement(querySelect);
             PreparedStatement pstmtUpdate = conn.prepareStatement(queryUpdate)) {

            // Obtener la cantidad actual del producto
            pstmtSelect.setInt(1, id);
            ResultSet rs = pstmtSelect.executeQuery();
            if (rs.next()) {
                int cantidadActual = rs.getInt("cantidadProducto");

                // Calcular la nueva cantidad
                int nuevaCantidad = cantidadActual - cantidadARestar;
                if (nuevaCantidad < 0) {
//                    System.out.println("No hay suficiente cantidad en stock.");
                    return false;
                }

                // Actualizar la cantidad en la base de datos
                pstmtUpdate.setInt(1, nuevaCantidad);
                pstmtUpdate.setInt(2, id);
                pstmtUpdate.executeUpdate();

                //System.out.println("Cantidad actualizada correctamente.");
//                JOptionPane.showMessageDialog(null, "Cantidad actualizada correctamente");
                return true;
            } else {
                JOptionPane.showMessageDialog(null, "Producto no encontrado");
                //System.out.println("Producto no encontrado.");
                return false;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al actualizar la cantidad del producto: " + e.getMessage());
           // System.err.println("Error al actualizar la cantidad del producto: " + e.getMessage());
            return false;
        }
    }
    
     // Método para agregar un registro de venta a la base de datos
    public static boolean agregarRegistroVenta(String fechaVentaStr, int productoId, int cantidad, double precio) {
        String sql = "INSERT INTO registroVentas (fechaVenta, producto_id, cantidad, precio) VALUES (?, ?, ?, ?)";
        
        // Convertir String a Date
        Date fechaVenta = Date.valueOf(fechaVentaStr);

        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDate(1, fechaVenta);
            pstmt.setInt(2, productoId);
            pstmt.setInt(3, cantidad);
            pstmt.setDouble(4, precio);

            int filasAfectadas = pstmt.executeUpdate();
            if (filasAfectadas > 0) {
                
               // System.out.println("Registro de venta agregado correctamente.");
                return true;
            } else {
                //System.out.println("No se pudo agregar el registro de venta.");
                return false;
            }
        } catch (SQLException e) {
            //System.err.println("Error al agregar el registro de venta: " + e.getMessage());
            return false;
        }
    }

    // Método para eliminar un producto por código de barras
    public static boolean eliminarProducto(String codigoBarra) {
        String sql = "DELETE FROM productos WHERE codigoBarra = ?";
        
        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, codigoBarra);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    

    public static boolean agregarProducto(String codigoBarra, String nombre, double costo, double precioVenta, int cantidadProducto, String categoria) {
        if (codigoBarra.isEmpty() || nombre.isEmpty() || categoria.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Por favor, complete todos los campos requeridos.");
            return false;
        }

        if (codigoBarraExiste(codigoBarra)) {
            JOptionPane.showMessageDialog(null, "El código de barras ya existe.");
            return false;
        }

        String sql = "INSERT INTO productos (codigoBarra, nombre, costo, precioVenta, cantidadProducto, categoria) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, codigoBarra);
            pstmt.setString(2, nombre);
            pstmt.setDouble(3, costo);
            pstmt.setDouble(4, precioVenta);
            pstmt.setInt(5, cantidadProducto);
            pstmt.setString(6, categoria);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }

    }
    
 public static boolean actualizarProducto(String codigoBarra, String nombre, double costo, double precioVenta, int cantidadProducto, String categoria) {
        if (codigoBarra.isEmpty() || nombre.isEmpty() || categoria.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Por favor, complete todos los campos requeridos.");
            return false;
        }

        if (!codigoBarraExiste(codigoBarra)) {
            JOptionPane.showMessageDialog(null, "El producto con el código de barras especificado no existe.");
            return false;
        }

        String sql = "UPDATE productos SET nombre = ?, costo = ?, precioVenta = ?, cantidadProducto = ?, categoria = ? WHERE codigoBarra = ?";

        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nombre);
            pstmt.setDouble(2, costo);
            pstmt.setDouble(3, precioVenta);
            pstmt.setInt(4, cantidadProducto);
            pstmt.setString(5, categoria);
            pstmt.setString(6, codigoBarra);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
 
  // Método para buscar la cantidad de un producto
    public static int buscarCantidadProducto(String codigoBarra) {
        String sql = "SELECT cantidadProducto FROM productos WHERE codigoBarra = ?";

        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, codigoBarra);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("cantidadProducto");
            } else {
                JOptionPane.showMessageDialog(null, "El producto con el código de barras especificado no existe.");
                return -1; // Indica que el producto no existe
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    // Método para actualizar la cantidad de un producto
    public static boolean actualizarCantidadProducto(String codigoBarra, int nuevaCantidad) {
        if (!codigoBarraExiste(codigoBarra)) {
            JOptionPane.showMessageDialog(null, "El producto con el código de barras especificado no existe.");
            return false;
        }

        String sql = "UPDATE productos SET cantidadProducto = ? WHERE codigoBarra = ?";

        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, nuevaCantidad);
            pstmt.setString(2, codigoBarra);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
     // Método para obtener todos los datos de un producto y guardarlos en un arreglo
    public static String[] datoCompletoProducto(String codigoBarra) {
        String sql = "SELECT * FROM productos WHERE codigoBarra = ?";

        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, codigoBarra);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String[] productDetails = new String[7];
                productDetails[0] = String.valueOf(rs.getInt("id"));
                productDetails[1] = rs.getString("codigoBarra");
                productDetails[2] = rs.getString("nombre");
                productDetails[3] = String.valueOf(rs.getDouble("costo"));
                productDetails[4] = String.valueOf(rs.getDouble("precioVenta"));
                productDetails[5] = String.valueOf(rs.getInt("cantidadProducto"));
                productDetails[6] = rs.getString("categoria");
                return productDetails;
            } else {
                JOptionPane.showMessageDialog(null, "El producto con el código de barras especificado no existe.");
                return null;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

        public static List<Object[]> obtenerProductosVendidos(String fechaVenta) {
        List<Object[]> productosVendidos = new ArrayList<>();
        String sql = "SELECT p.nombre, rv.cantidad, rv.precio, rv.id " +
                     "FROM registroVentas rv " +
                     "JOIN productos p ON rv.producto_id = p.id " +
                     "WHERE rv.fechaVenta = ?";
        
        try (Connection conn = Conexion.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDate(1, java.sql.Date.valueOf(fechaVenta));
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String nombre = rs.getString("nombre");
                int cantidad = rs.getInt("cantidad");
                double precio = rs.getDouble("precio");
                int folio = rs.getInt("id");

                productosVendidos.add(new Object[]{nombre, cantidad, precio, folio});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return productosVendidos;
    }

    public static double obtenerSumaPreciosPorFecha(String fechaVenta) {
        double sumaPrecios = 0.0;
        String sql = "SELECT SUM(precio) AS total FROM registroVentas WHERE fechaVenta = ?";

        try (Connection conn = Conexion.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDate(1, java.sql.Date.valueOf(fechaVenta));
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                sumaPrecios = rs.getDouble("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return sumaPrecios;
    }



     // Método para actualizar los datos de un usuario según su tipo
  // Método para actualizar los datos de un usuario según su tipo
    public static void actualizarUsuario(String nombre, int edad, String contraseña, String tipo, String fechaNacimiento, String frutaFavorita) {
        String sql = "UPDATE usuarios SET nombre = ?, edad = ?, contraseña = ?, fechaNacimiento = ?, frutaFavorita = ? WHERE usuario = ?";

        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            int index = 1;
            pstmt.setString(index++, nombre);
            pstmt.setInt(index++, edad);
            pstmt.setString(index++, contraseña);
            pstmt.setDate(index++, java.sql.Date.valueOf(fechaNacimiento));
            pstmt.setString(index++, frutaFavorita);
            pstmt.setString(index, tipo);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(null, "Los datos del usuario de tipo " + tipo + " fueron actualizados");
                //System.out.println("Los datos del usuario de tipo " + tipo + " fueron actualizados exitosamente.");
            } else {
                JOptionPane.showMessageDialog(null, "No se encontró un usuario de tipo " + tipo);
                //System.out.println("No se encontró un usuario de tipo " + tipo + ".");
            }
        } catch (SQLException e) {
           
            //System.err.println("Error al actualizar el usuario: " + e.getMessage());
        }
    }

    
}