/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import models.Acceso;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import database.DatabaseConnection;

/**
 *
 * @author osval
 */
public class AccesoDAO {
    private Connection connection;
    
    public AccesoDAO() {
        try {
            this.connection = DatabaseConnection.getConnection();
        } catch (SQLException e) {
            System.err.println("Error al obtener conexión: " + e.getMessage());
            e.printStackTrace();
        }
    }

     public Map<String, Object> obtenerInfoCliente(String claveRegistro) {
    Map<String, Object> resultado = new HashMap<>();
    
    String sql = "SELECT c.nombre_completo, c.estatus, " +
                 "EXISTS (SELECT 1 FROM periodos_membresia pm " +
                 "WHERE pm.id_cliente = c.id_cliente " +
                 "AND pm.estatus = 'Activa' " +
                 "AND CURDATE() BETWEEN pm.fecha_inicio AND pm.fecha_fin) AS tiene_membresia_activa " +
                 "FROM clientes c " +
                 "WHERE c.clave_registro = ?";
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
        pstmt.setString(1, claveRegistro);
        ResultSet rs = pstmt.executeQuery();
        
        if (rs.next()) {
            resultado.put("encontrado", true);
            resultado.put("nombre_completo", rs.getString("nombre_completo"));
            resultado.put("estatus", rs.getString("estatus"));
            resultado.put("tiene_membresia_activa", rs.getBoolean("tiene_membresia_activa"));
            resultado.put("mensaje", "Cliente encontrado");
        } else {
            resultado.put("encontrado", false);
            resultado.put("mensaje", "Cliente no encontrado con clave: " + claveRegistro);
        }
        
    } catch (SQLException e) {
        e.printStackTrace();
        resultado.put("encontrado", false);
        resultado.put("mensaje", "Error en la consulta: " + e.getMessage());
    }
    
    return resultado;
}

    public Map<String, Object> registrarAcceso(String claveRegistro, int idSucursal, int idUsuario) {
        Map<String, Object> resultado = new HashMap<>();
        
        try {
            // Primero obtener el id_cliente
            String sqlCliente = "SELECT id_cliente FROM clientes WHERE clave_registro = ?";
            PreparedStatement pstmtCliente = connection.prepareStatement(sqlCliente);
            pstmtCliente.setString(1, claveRegistro);
            ResultSet rsCliente = pstmtCliente.executeQuery();
            
            if (!rsCliente.next()) {
                resultado.put("exito", false);
                resultado.put("mensaje", "Cliente no encontrado");
                return resultado;
            }
            
            int idCliente = rsCliente.getInt("id_cliente");
            rsCliente.close();
            pstmtCliente.close();
            
            // Registrar el acceso
            String sql = "INSERT INTO accesos (id_cliente, id_sucursal, id_usuario_registro, tipo_acceso) " +
             "SELECT id_cliente, ?, ?, 'entrada' FROM clientes WHERE clave_registro = ?";
            
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setString(1, claveRegistro);
            pstmt.setInt(2, idCliente);
            pstmt.setInt(3, idSucursal);
            pstmt.setInt(4, idUsuario);
            
            int filasAfectadas = pstmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                resultado.put("exito", true);
                resultado.put("mensaje", "Acceso registrado correctamente");
            } else {
                resultado.put("exito", false);
                resultado.put("mensaje", "No se pudo registrar el acceso");
            }
            
            pstmt.close();
        } catch (SQLException e) {
            resultado.put("exito", false);
            resultado.put("mensaje", "Error al registrar acceso: " + e.getMessage());
        }
        
        return resultado;
    }

    public Map<String, Object> verificarSalidaPendiente(String claveRegistro) {
        Map<String, Object> resultado = new HashMap<>();
        
        try {
            String sql = "SELECT COUNT(*) as pendientes FROM accesos " +
             "WHERE id_cliente = (SELECT id_cliente FROM clientes WHERE clave_registro = ?) " +
             "AND fecha_salida IS NULL";
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setString(1, claveRegistro);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                int count = rs.getInt("count");
                resultado.put("tiene_entrada_sin_salida", count > 0);
                resultado.put("mensaje", count > 0 ? "Tiene entrada pendiente" : "No tiene entrada pendiente");
                resultado.put("cantidad_pendientes", count);
            }
            
            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            resultado.put("tiene_entrada_sin_salida", false);
            resultado.put("mensaje", "Error al verificar salida pendiente: " + e.getMessage());
        }
        
        return resultado;
    }

    public Map<String, Object> registrarSalida(String claveRegistro, int idSucursal, int idUsuario) {
        Map<String, Object> resultado = new HashMap<>();
        
        try {
            String sql = "UPDATE accesos SET fecha_salida = NOW(), tipo_acceso = 'salida' " +
             "WHERE id_cliente = (SELECT id_cliente FROM clientes WHERE clave_registro = ?) " +
             "AND fecha_salida IS NULL " +
             "ORDER BY fecha_entrada DESC LIMIT 1";
            
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setInt(1, idUsuario);
            pstmt.setString(2, claveRegistro);
            pstmt.setInt(3, idSucursal);
            
            int filasAfectadas = pstmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                resultado.put("exito", true);
                resultado.put("mensaje", "Salida registrada exitosamente");
            } else {
                resultado.put("exito", false);
                resultado.put("mensaje", "No se pudo registrar la salida. Verifique que el cliente tenga una entrada pendiente en esta sucursal.");
            }
            
            pstmt.close();
        } catch (SQLException e) {
            resultado.put("exito", false);
            resultado.put("mensaje", "Error al registrar salida: " + e.getMessage());
        }
        
        return resultado;
    }

    public List<Acceso> obtenerAccesosPorCliente(String claveRegistro) {
        List<Acceso> accesos = new ArrayList<>();
        
        try {
            String sql = "SELECT a.*, c.nombre, c.apellido_paterno, c.apellido_materno " +
                        "FROM accesos a " +
                        "JOIN clientes c ON a.id_cliente = c.id_cliente " +
                        "WHERE a.clave_registro = ? " +
                        "ORDER BY a.fecha_entrada DESC";
            
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setString(1, claveRegistro);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Acceso acceso = new Acceso();
                acceso.setIdAcceso(rs.getInt("id_acceso"));
                acceso.setClaveRegistro(rs.getString("clave_registro"));
                acceso.setIdCliente(rs.getInt("id_cliente"));
                acceso.setIdSucursal(rs.getInt("id_sucursal"));
                acceso.setIdUsuarioEntrada(rs.getInt("id_usuario_entrada"));
                acceso.setIdUsuarioSalida(rs.getInt("id_usuario_salida"));
                acceso.setFechaEntrada(rs.getTimestamp("fecha_entrada"));
                acceso.setFechaSalida(rs.getTimestamp("fecha_salida"));
                acceso.setNombreCliente(rs.getString("nombre") + " " + 
                                      rs.getString("apellido_paterno") + " " + 
                                      rs.getString("apellido_materno"));
                
                accesos.add(acceso);
            }
            
            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return accesos;
    }

    public List<Acceso> obtenerAccesosDelDia(int idSucursal) {
        List<Acceso> accesos = new ArrayList<>();
        
        try {
            String sql = "SELECT a.*, c.nombre, c.apellido_paterno, c.apellido_materno, " +
                        "u_entrada.nombre as usuario_entrada, u_salida.nombre as usuario_salida " +
                        "FROM accesos a " +
                        "JOIN clientes c ON a.id_cliente = c.id_cliente " +
                        "LEFT JOIN usuarios u_entrada ON a.id_usuario_entrada = u_entrada.id_usuario " +
                        "LEFT JOIN usuarios u_salida ON a.id_usuario_salida = u_salida.id_usuario " +
                        "WHERE a.id_sucursal = ? AND DATE(a.fecha_entrada) = CURDATE() " +
                        "ORDER BY a.fecha_entrada DESC";
            
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setInt(1, idSucursal);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Acceso acceso = new Acceso();
                acceso.setIdAcceso(rs.getInt("id_acceso"));
                acceso.setClaveRegistro(rs.getString("clave_registro"));
                acceso.setIdCliente(rs.getInt("id_cliente"));
                acceso.setIdSucursal(rs.getInt("id_sucursal"));
                acceso.setIdUsuarioEntrada(rs.getInt("id_usuario_entrada"));
                acceso.setIdUsuarioSalida(rs.getInt("id_usuario_salida"));
                acceso.setFechaEntrada(rs.getTimestamp("fecha_entrada"));
                acceso.setFechaSalida(rs.getTimestamp("fecha_salida"));
                acceso.setNombreCliente(rs.getString("nombre") + " " + 
                                      rs.getString("apellido_paterno") + " " + 
                                      rs.getString("apellido_materno"));
                acceso.setUsuarioEntrada(rs.getString("usuario_entrada"));
                acceso.setUsuarioSalida(rs.getString("usuario_salida"));
                
                accesos.add(acceso);
            }
            
            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return accesos;
    }

    public Map<String, Object> obtenerEstadisticasDelDia(int idSucursal) {
        Map<String, Object> estadisticas = new HashMap<>();
        
        try {
            // Total de accesos del día
            String sqlTotal = "SELECT COUNT(*) as total FROM accesos " +
                             "WHERE id_sucursal = ? AND DATE(fecha_entrada) = CURDATE()";
            
            PreparedStatement pstmtTotal = connection.prepareStatement(sqlTotal);
            pstmtTotal.setInt(1, idSucursal);
            ResultSet rsTotal = pstmtTotal.executeQuery();
            
            if (rsTotal.next()) {
                estadisticas.put("total_accesos", rsTotal.getInt("total"));
            }
            rsTotal.close();
            pstmtTotal.close();
            
            // Accesos activos (sin salida)
            String sqlActivos = "SELECT COUNT(*) as activos FROM accesos " +
                               "WHERE id_sucursal = ? AND DATE(fecha_entrada) = CURDATE() " +
                               "AND fecha_salida IS NULL";
            
            PreparedStatement pstmtActivos = connection.prepareStatement(sqlActivos);
            pstmtActivos.setInt(1, idSucursal);
            ResultSet rsActivos = pstmtActivos.executeQuery();
            
            if (rsActivos.next()) {
                estadisticas.put("accesos_activos", rsActivos.getInt("activos"));
            }
            rsActivos.close();
            pstmtActivos.close();
            
            // Accesos completados (con salida)
            String sqlCompletados = "SELECT COUNT(*) as completados FROM accesos " +
                                   "WHERE id_sucursal = ? AND DATE(fecha_entrada) = CURDATE() " +
                                   "AND fecha_salida IS NOT NULL";
            
            PreparedStatement pstmtCompletados = connection.prepareStatement(sqlCompletados);
            pstmtCompletados.setInt(1, idSucursal);
            ResultSet rsCompletados = pstmtCompletados.executeQuery();
            
            if (rsCompletados.next()) {
                estadisticas.put("accesos_completados", rsCompletados.getInt("completados"));
            }
            rsCompletados.close();
            pstmtCompletados.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return estadisticas;
    }

    public boolean cerrarConexion() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
