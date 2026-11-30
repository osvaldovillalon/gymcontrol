/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.util.Date;

/**
 *
 * @author osval
 */
public class Acceso {
     private int idAcceso;
    private String claveRegistro;
    private int idCliente;
    private int idSucursal;
    private int idUsuarioEntrada;
    private Integer idUsuarioSalida;
    private Date fechaEntrada;
    private Date fechaSalida;
    private String nombreCliente;
    private String usuarioEntrada;
    private String usuarioSalida;
    
    // Constructores
    public Acceso() {}
    
    public Acceso(String claveRegistro, int idCliente, int idSucursal, int idUsuarioEntrada) {
        this.claveRegistro = claveRegistro;
        this.idCliente = idCliente;
        this.idSucursal = idSucursal;
        this.idUsuarioEntrada = idUsuarioEntrada;
        this.fechaEntrada = new Date();
    }
    
    // Getters y Setters
    public int getIdAcceso() { return idAcceso; }
    public void setIdAcceso(int idAcceso) { this.idAcceso = idAcceso; }
    
    public String getClaveRegistro() { return claveRegistro; }
    public void setClaveRegistro(String claveRegistro) { this.claveRegistro = claveRegistro; }
    
    public int getIdCliente() { return idCliente; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }
    
    public int getIdSucursal() { return idSucursal; }
    public void setIdSucursal(int idSucursal) { this.idSucursal = idSucursal; }
    
    public int getIdUsuarioEntrada() { return idUsuarioEntrada; }
    public void setIdUsuarioEntrada(int idUsuarioEntrada) { this.idUsuarioEntrada = idUsuarioEntrada; }
    
    public Integer getIdUsuarioSalida() { return idUsuarioSalida; }
    public void setIdUsuarioSalida(Integer idUsuarioSalida) { this.idUsuarioSalida = idUsuarioSalida; }
    
    public Date getFechaEntrada() { return fechaEntrada; }
    public void setFechaEntrada(Date fechaEntrada) { this.fechaEntrada = fechaEntrada; }
    
    public Date getFechaSalida() { return fechaSalida; }
    public void setFechaSalida(Date fechaSalida) { this.fechaSalida = fechaSalida; }
    
    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }
    
    public String getUsuarioEntrada() { return usuarioEntrada; }
    public void setUsuarioEntrada(String usuarioEntrada) { this.usuarioEntrada = usuarioEntrada; }
    
    public String getUsuarioSalida() { return usuarioSalida; }
    public void setUsuarioSalida(String usuarioSalida) { this.usuarioSalida = usuarioSalida; }
}
