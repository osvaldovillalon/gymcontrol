/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import database.DatabaseConnection;
import models.Usuario;
import utils.SecurityUtils;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;
/**
 *
 * @author osval
 */
public class UsuarioDAO {
    public Map<String, Object> validarUsuario(String username, String password) {
        Map<String, Object> resultado = new HashMap<>();
        
        String sql = "SELECT * FROM usuarios WHERE username = ? AND password_hash = ? AND activo = 1";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            stmt.setString(2, password); // Comparación directa con texto plano
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    // Usuario autenticado correctamente
                    Usuario usuario = new Usuario();
                    usuario.setIdUsuario(rs.getInt("id_usuario"));
                    usuario.setUsername(rs.getString("username"));
                    usuario.setNombreCompleto(rs.getString("nombre_completo"));
                    usuario.setEmail(rs.getString("email"));
                    usuario.setTelefono(rs.getString("telefono"));
                    usuario.setRol(rs.getString("rol"));
                    usuario.setIdSucursal(rs.getInt("id_sucursal"));
                    usuario.setActivo(rs.getBoolean("activo"));
                    
                    resultado.put("exito", true);
                    resultado.put("usuario", usuario);
                    resultado.put("mensaje", "Inicio de sesión exitoso");
                } else {
                    resultado.put("exito", false);
                    resultado.put("mensaje", "Usuario o contraseña incorrectos");
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            resultado.put("exito", false);
            resultado.put("mensaje", "Error de conexión: " + e.getMessage());
        }
        
        return resultado;
    }
    
    private void actualizarUltimoAcceso(int idUsuario) {
        String sql = "UPDATE usuarios SET ultimo_acceso = NOW() WHERE id_usuario = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, idUsuario);
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
