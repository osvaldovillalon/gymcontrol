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
/**
 *
 * @author osval
 */
public class MembresiaDAO {
    public List<Map<String, Object>> obtenerTiposMembresia() {
        List<Map<String, Object>> tipos = new ArrayList<>();
        String sql = "SELECT id_tipo_membresia, nombre, precio, precio_inscripcion, duracion_dias " +
                    "FROM tipos_membresia WHERE activa = 1 ORDER BY duracion_dias";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                Map<String, Object> tipo = new HashMap<>();
                tipo.put("id_tipo_membresia", rs.getInt("id_tipo_membresia"));
                tipo.put("nombre", rs.getString("nombre"));
                tipo.put("precio", rs.getDouble("precio"));
                tipo.put("precio_inscripcion", rs.getDouble("precio_inscripcion"));
                tipo.put("duracion_dias", rs.getInt("duracion_dias"));
                tipos.add(tipo);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return tipos;
    }
    
    public Map<String, Object> obtenerClientePorClave(String claveRegistro) {
        Map<String, Object> cliente = new HashMap<>();
        String sql = "SELECT id_cliente, nombre_completo, estatus FROM clientes WHERE clave_registro = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, claveRegistro);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                cliente.put("id_cliente", rs.getInt("id_cliente"));
                cliente.put("nombre_completo", rs.getString("nombre_completo"));
                cliente.put("estatus", rs.getString("estatus"));
                cliente.put("encontrado", true);
            } else {
                cliente.put("encontrado", false);
                cliente.put("mensaje", "Cliente no encontrado");
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            cliente.put("encontrado", false);
            cliente.put("mensaje", "Error: " + e.getMessage());
        }
        
        return cliente;
    }
    
    public Map<String, Object> registrarPago(Map<String, Object> pagoData) {
        Map<String, Object> resultado = new HashMap<>();
        String sql = "CALL registrar_pago_completo(?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            
            cstmt.setString(1, (String) pagoData.get("clave_registro"));
            cstmt.setInt(2, (Integer) pagoData.get("id_tipo_membresia"));
            cstmt.setString(3, (String) pagoData.get("tipo_pago"));
            cstmt.setString(4, (String) pagoData.get("metodo_pago"));
            cstmt.setString(5, (String) pagoData.get("referencia_pago"));
            cstmt.setInt(6, (Integer) pagoData.get("id_usuario_registro"));
            cstmt.setString(7, (String) pagoData.get("observaciones"));
            cstmt.setNull(8, Types.INTEGER); // aplicar_promocion (null por ahora)
            
            ResultSet rs = cstmt.executeQuery();
            if (rs.next()) {
                resultado.put("exito", true);
                resultado.put("folio", rs.getString("folio"));
                resultado.put("total_pagado", rs.getDouble("total_pagado"));
                resultado.put("vigencia_hasta", rs.getDate("vigencia_hasta"));
                resultado.put("mensaje", rs.getString("mensaje"));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            resultado.put("exito", false);
            resultado.put("mensaje", "Error al registrar pago: " + e.getMessage());
        }
        
        return resultado;
    }
}
