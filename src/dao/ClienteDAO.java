/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import database.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import models.Cliente;
/**
 *
 * @author osval
 */
public class ClienteDAO {
    public Map<String, Object> registrarCliente(Map<String, Object> clienteData) {
        Map<String, Object> resultado = new HashMap<>();
        String sql = "CALL alta_cliente_completo(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            
            cstmt.setString(1, (String) clienteData.get("nombre_completo"));
            cstmt.setString(2, (String) clienteData.get("email"));
            cstmt.setString(3, (String) clienteData.get("numero_celular"));
            cstmt.setDate(4, Date.valueOf((String) clienteData.get("fecha_nacimiento")));
            cstmt.setString(5, (String) clienteData.get("genero"));
            cstmt.setString(6, (String) clienteData.get("contacto_emergencia_nombre"));
            cstmt.setString(7, (String) clienteData.get("contacto_emergencia_telefono"));
            cstmt.setString(8, (String) clienteData.get("contacto_emergencia_parentesco"));
            cstmt.setString(9, (String) clienteData.get("direccion"));
            cstmt.setInt(10, (Integer) clienteData.get("id_sucursal"));
            cstmt.setString(11, (String) clienteData.get("observaciones"));
            
            ResultSet rs = cstmt.executeQuery();
            if (rs.next()) {
                resultado.put("exito", true);
                resultado.put("clave_asignada", rs.getString("clave_asignada"));
                resultado.put("id_cliente", rs.getInt("id_cliente"));
                resultado.put("mensaje", "Cliente registrado exitosamente con clave: " + rs.getString("clave_asignada"));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            resultado.put("exito", false);
            resultado.put("mensaje", "Error al registrar cliente: " + e.getMessage());
        }
        
        return resultado;
    }
    
    // Método de búsqueda mejorado
    public List<Map<String, Object>> buscarClientes(String criterio, String valor) {
        List<Map<String, Object>> clientes = new ArrayList<>();
        String sql = "";
        
        switch (criterio) {
            case "Nombre":
                sql = "SELECT id_cliente, clave_registro, nombre_completo, email, numero_celular, estatus, fecha_ultima_visita " +
                      "FROM clientes WHERE nombre_completo LIKE ? ORDER BY nombre_completo";
                break;
            case "Clave Registro":
                sql = "SELECT id_cliente, clave_registro, nombre_completo, email, numero_celular, estatus, fecha_ultima_visita " +
                      "FROM clientes WHERE clave_registro = ?";
                break;
            case "Email":
                sql = "SELECT id_cliente, clave_registro, nombre_completo, email, numero_celular, estatus, fecha_ultima_visita " +
                      "FROM clientes WHERE email LIKE ? ORDER BY nombre_completo";
                break;
            case "Celular":
                sql = "SELECT id_cliente, clave_registro, nombre_completo, email, numero_celular, estatus, fecha_ultima_visita " +
                      "FROM clientes WHERE numero_celular LIKE ? ORDER BY nombre_completo";
                break;
            default:
                sql = "SELECT id_cliente, clave_registro, nombre_completo, email, numero_celular, estatus, fecha_ultima_visita " +
                      "FROM clientes WHERE nombre_completo LIKE ? OR clave_registro LIKE ? ORDER BY nombre_completo";
                break;
        }
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            if (criterio.equals("Nombre") || criterio.equals("Email") || criterio.equals("Celular")) {
                pstmt.setString(1, "%" + valor + "%");
            } else if (criterio.equals("Clave Registro")) {
                pstmt.setString(1, valor);
            } else {
                pstmt.setString(1, "%" + valor + "%");
                pstmt.setString(2, "%" + valor + "%");
            }
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> cliente = new HashMap<>();
                cliente.put("id_cliente", rs.getInt("id_cliente"));
                cliente.put("clave_registro", rs.getString("clave_registro"));
                cliente.put("nombre_completo", rs.getString("nombre_completo"));
                cliente.put("email", rs.getString("email"));
                cliente.put("numero_celular", rs.getString("numero_celular"));
                cliente.put("estatus", rs.getString("estatus"));
                cliente.put("fecha_ultima_visita", rs.getTimestamp("fecha_ultima_visita"));
                clientes.add(cliente);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return clientes;
    }
    
    // Método simplificado para búsqueda general (usado por GestionCliente)
    public List<Map<String, Object>> buscarClientes(String criterio) {
        return buscarClientes("Nombre", criterio);
    }
    
    // Obtener todos los clientes
    public List<Map<String, Object>> obtenerTodosClientes() {
        List<Map<String, Object>> clientes = new ArrayList<>();
        
        String sql = "SELECT * FROM clientes ORDER BY nombre_completo";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Map<String, Object> cliente = new HashMap<>();
                cliente.put("id_cliente", rs.getInt("id_cliente"));
                cliente.put("clave_registro", rs.getString("clave_registro"));
                cliente.put("nombre_completo", rs.getString("nombre_completo"));
                cliente.put("email", rs.getString("email"));
                cliente.put("numero_celular", rs.getString("numero_celular"));
                cliente.put("estatus", rs.getString("estatus"));
                cliente.put("fecha_ultima_visita", rs.getTimestamp("fecha_ultima_visita"));
                cliente.put("fecha_registro", rs.getTimestamp("fecha_registro"));
                
                clientes.add(cliente);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return clientes;
    }

    // Insertar nuevo cliente - Versión simplificada para GestionCliente
    public boolean insertarCliente(String nombre, String email, String telefono, String direccion) {
        String sql = "INSERT INTO clientes (clave_registro, nombre_completo, email, numero_celular, direccion, id_sucursal, estatus) " +
                     "VALUES (?, ?, ?, ?, ?, 1, 'Activo')";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Generar clave temporal
            String claveTemporal = "TEMP" + System.currentTimeMillis();
            
            stmt.setString(1, claveTemporal);
            stmt.setString(2, nombre);
            stmt.setString(3, email);
            stmt.setString(4, telefono);
            stmt.setString(5, direccion);
            
            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Insertar nuevo cliente - Versión completa con objeto Cliente
    public boolean insertarCliente(Cliente cliente) {
        String sql = "INSERT INTO clientes (clave_registro, nombre_completo, email, numero_celular, " +
                    "fecha_nacimiento, genero, contacto_emergencia_nombre, contacto_emergencia_telefono, " +
                    "contacto_emergencia_parentesco, direccion, id_sucursal, observaciones) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String claveTemporal = "TEMP" + System.currentTimeMillis();
            
            stmt.setString(1, claveTemporal);
            stmt.setString(2, cliente.getNombreCompleto());
            stmt.setString(3, cliente.getEmail());
            stmt.setString(4, cliente.getNumeroCelular());
            stmt.setDate(5, new java.sql.Date(cliente.getFechaNacimiento().getTime()));
            stmt.setString(6, cliente.getGenero());
            stmt.setString(7, cliente.getContactoEmergenciaNombre());
            stmt.setString(8, cliente.getContactoEmergenciaTelefono());
            stmt.setString(9, cliente.getContactoEmergenciaParentesco());
            stmt.setString(10, cliente.getDireccion());
            stmt.setInt(11, cliente.getIdSucursal());
            stmt.setString(12, cliente.getObservaciones());
            
            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Actualizar cliente - Versión simplificada para GestionCliente
    public boolean actualizarCliente(int idCliente, String nombre, String email, String telefono, String direccion) {
        String sql = "UPDATE clientes SET nombre_completo = ?, email = ?, numero_celular = ?, direccion = ? WHERE id_cliente = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nombre);
            stmt.setString(2, email);
            stmt.setString(3, telefono);
            stmt.setString(4, direccion);
            stmt.setInt(5, idCliente);
            
            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Actualizar cliente - Versión completa con objeto Cliente
    public boolean actualizarCliente(Cliente cliente) {
        String sql = "UPDATE clientes SET nombre_completo = ?, email = ?, numero_celular = ?, " +
                    "fecha_nacimiento = ?, genero = ?, contacto_emergencia_nombre = ?, " +
                    "contacto_emergencia_telefono = ?, contacto_emergencia_parentesco = ?, " +
                    "direccion = ?, id_sucursal = ?, estatus = ?, observaciones = ? " +
                    "WHERE id_cliente = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, cliente.getNombreCompleto());
            stmt.setString(2, cliente.getEmail());
            stmt.setString(3, cliente.getNumeroCelular());
            stmt.setDate(4, new java.sql.Date(cliente.getFechaNacimiento().getTime()));
            stmt.setString(5, cliente.getGenero());
            stmt.setString(6, cliente.getContactoEmergenciaNombre());
            stmt.setString(7, cliente.getContactoEmergenciaTelefono());
            stmt.setString(8, cliente.getContactoEmergenciaParentesco());
            stmt.setString(9, cliente.getDireccion());
            stmt.setInt(10, cliente.getIdSucursal());
            stmt.setString(11, cliente.getEstatus());
            stmt.setString(12, cliente.getObservaciones());
            stmt.setInt(13, cliente.getIdCliente());
            
            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Eliminar cliente
    public boolean eliminarCliente(int idCliente) {
        String sql = "DELETE FROM clientes WHERE id_cliente = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idCliente);
            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Obtener estadísticas
    public Map<String, Object> obtenerEstadisticasClientes() {
        Map<String, Object> estadisticas = new HashMap<>();
        
        String sqlTotal = "SELECT COUNT(*) as total FROM clientes";
        String sqlActivos = "SELECT COUNT(*) as activos FROM clientes WHERE estatus = 'Activo'";
        String sqlMembresias = "SELECT COUNT(*) as membresias FROM periodos_membresia WHERE estatus = 'Activa' AND CURDATE() BETWEEN fecha_inicio AND fecha_fin";
        String sqlVisitantes = "SELECT COUNT(DISTINCT id_cliente) as visitantes FROM accesos WHERE DATE(fecha_entrada) = CURDATE()";
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            
            // Total clientes
            try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sqlTotal)) {
                if (rs.next()) estadisticas.put("total_clientes", rs.getInt("total"));
            }
            
            // Clientes activos
            try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sqlActivos)) {
                if (rs.next()) estadisticas.put("clientes_activos", rs.getInt("activos"));
            }
            
            // Membresías activas
            try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sqlMembresias)) {
                if (rs.next()) estadisticas.put("membresias_activas", rs.getInt("membresias"));
            }
            
            // Visitantes hoy
            try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sqlVisitantes)) {
                if (rs.next()) estadisticas.put("visitantes_hoy", rs.getInt("visitantes"));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            // Valores por defecto en caso de error
            estadisticas.put("total_clientes", 0);
            estadisticas.put("clientes_activos", 0);
            estadisticas.put("membresias_activas", 0);
            estadisticas.put("visitantes_hoy", 0);
        }
        
        return estadisticas;
    }
}