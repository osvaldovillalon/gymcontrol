/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package viewsAccesos;

import dao.AccesoDAO;
import models.Usuario;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import javax.swing.JOptionPane;
/**
 *
 * @author osval
 */
public class ControlAcceso extends javax.swing.JFrame {

    private AccesoDAO accesoDAO;
    private Usuario usuario;
    
    /**
     * Creates new form ControlAcceso
     */
    public ControlAcceso() {
        initComponents();
        accesoDAO = new AccesoDAO();
        setLocationRelativeTo(null);
    }
    
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    private void registrarEntrada() {
        String claveRegistro = txtClaveRegistro.getText().trim();
        
        if (claveRegistro.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Por favor, ingrese la clave de registro del cliente", 
                "Advertencia", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Primero verificar información del cliente
        Map<String, Object> infoCliente = accesoDAO.obtenerInfoCliente(claveRegistro);
        
        if (!(Boolean) infoCliente.get("encontrado")) {
            JOptionPane.showMessageDialog(this, 
                infoCliente.get("mensaje"), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Verificar estatus del cliente
        if (!"Activo".equals(infoCliente.get("estatus"))) {
            JOptionPane.showMessageDialog(this, 
                "Cliente no activo. Estatus: " + infoCliente.get("estatus"), 
                "Acceso Denegado", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Verificar membresía activa
        if (!(Boolean) infoCliente.get("tiene_membresia_activa")) {
            JOptionPane.showMessageDialog(this, 
                "El cliente no tiene una membresía activa", 
                "Acceso Denegado", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Registrar acceso
        Map<String, Object> resultado = accesoDAO.registrarAcceso(
            claveRegistro, 
            usuario.getIdSucursal(), 
            usuario.getIdUsuario()
        );
        
        if ((Boolean) resultado.get("exito")) {
            String mensaje = "✅ ENTRADA REGISTRADA\n" +
                           "Cliente: " + infoCliente.get("nombre_completo") + "\n" +
                           "Hora: " + new SimpleDateFormat("HH:mm:ss").format(new Date()) + "\n" +
                           resultado.get("mensaje");
            
            agregarLog(mensaje);
            txtClaveRegistro.setText("");
            txtClaveRegistro.requestFocus();
        } else {
            JOptionPane.showMessageDialog(this, 
                resultado.get("mensaje"), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void registrarSalida() {
        String claveRegistro = txtClaveRegistro.getText().trim();
        
        if (claveRegistro.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Por favor, ingrese la clave de registro del cliente", 
                "Advertencia", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Primero verificar información del cliente
        Map<String, Object> infoCliente = accesoDAO.obtenerInfoCliente(claveRegistro);
        
        if (!(Boolean) infoCliente.get("encontrado")) {
            JOptionPane.showMessageDialog(this, 
                infoCliente.get("mensaje"), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Verificar si el cliente tiene una entrada registrada sin salida
        Map<String, Object> verificacionSalida = accesoDAO.verificarSalidaPendiente(claveRegistro);
        
        if (!(Boolean) verificacionSalida.get("tiene_entrada_sin_salida")) {
            JOptionPane.showMessageDialog(this, 
                "El cliente no tiene una entrada registrada pendiente de salida", 
                "Salida No Disponible", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Registrar salida
        Map<String, Object> resultado = accesoDAO.registrarSalida(
            claveRegistro, 
            usuario.getIdSucursal(), 
            usuario.getIdUsuario()
        );
        
        if ((Boolean) resultado.get("exito")) {
            String mensaje = "🚪 SALIDA REGISTRADA\n" +
                           "Cliente: " + infoCliente.get("nombre_completo") + "\n" +
                           "Hora: " + new SimpleDateFormat("HH:mm:ss").format(new Date()) + "\n" +
                           resultado.get("mensaje");
            
            agregarLog(mensaje);
            txtClaveRegistro.setText("");
            txtClaveRegistro.requestFocus();
        } else {
            JOptionPane.showMessageDialog(this, 
                resultado.get("mensaje"), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void agregarLog(String mensaje) {
        String timestamp = new SimpleDateFormat("HH:mm:ss").format(new Date());
        String logEntry = "[" + timestamp + "] " + mensaje + "\n";
        txtLog.append(logEntry);
    }

    private void limpiarLog() {
        txtLog.setText("");
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        txtClaveRegistro = new javax.swing.JTextField();
        btnRegistrarEntrada = new javax.swing.JButton();
        btnRegistrarSalida = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtLog = new javax.swing.JTextArea();
        jPanel3 = new javax.swing.JPanel();
        btnLimpiar = new javax.swing.JButton();
        btnCerrar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(0, 51, 102));
        jPanel1.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Control de Acceso");
        jPanel1.add(jLabel1);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Control de Acceso", javax.swing.border.TitledBorder.LEFT, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 14))); // NOI18N
        jPanel2.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setText("Clave de Registro:");
        jPanel2.add(jLabel2);

        txtClaveRegistro.setColumns(15);
        txtClaveRegistro.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jPanel2.add(txtClaveRegistro);

        btnRegistrarEntrada.setBackground(new java.awt.Color(0, 102, 0));
        btnRegistrarEntrada.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnRegistrarEntrada.setForeground(new java.awt.Color(255, 255, 255));
        btnRegistrarEntrada.setText("Registrar Entrada");
        btnRegistrarEntrada.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarEntradaActionPerformed(evt);
            }
        });
        jPanel2.add(btnRegistrarEntrada);

        btnRegistrarSalida.setBackground(new java.awt.Color(204, 102, 0));
        btnRegistrarSalida.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnRegistrarSalida.setForeground(new java.awt.Color(255, 255, 255));
        btnRegistrarSalida.setText("Registrar Salida");
        btnRegistrarSalida.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarSalidaActionPerformed(evt);
            }
        });
        jPanel2.add(btnRegistrarSalida);

        txtLog.setEditable(false);
        txtLog.setBackground(new java.awt.Color(240, 240, 240));
        txtLog.setColumns(50);
        txtLog.setFont(new java.awt.Font("Monospaced", 0, 12)); // NOI18N
        txtLog.setRows(15);
        jScrollPane1.setViewportView(txtLog);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));

        btnLimpiar.setBackground(new java.awt.Color(102, 204, 0));
        btnLimpiar.setText("Limpiar Log");
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });

        btnCerrar.setBackground(new java.awt.Color(204, 0, 0));
        btnCerrar.setText("Cerrar");
        btnCerrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCerrarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(156, 156, 156)
                .addComponent(btnLimpiar)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnCerrar)
                .addGap(174, 174, 174))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnLimpiar)
                    .addComponent(btnCerrar))
                .addContainerGap(22, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, 688, Short.MAX_VALUE)
                    .addComponent(jScrollPane1)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(16, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnRegistrarEntradaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarEntradaActionPerformed
        // TODO add your handling code here:
        registrarEntrada();
    }//GEN-LAST:event_btnRegistrarEntradaActionPerformed

    private void btnRegistrarSalidaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarSalidaActionPerformed
        // TODO add your handling code here:
        registrarSalida();
    }//GEN-LAST:event_btnRegistrarSalidaActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        // TODO add your handling code here:
        limpiarLog();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnCerrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarActionPerformed
        // TODO add your handling code here:
        dispose();
    }//GEN-LAST:event_btnCerrarActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(ControlAcceso.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ControlAcceso.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ControlAcceso.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ControlAcceso.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ControlAcceso().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCerrar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnRegistrarEntrada;
    private javax.swing.JButton btnRegistrarSalida;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField txtClaveRegistro;
    private javax.swing.JTextArea txtLog;
    // End of variables declaration//GEN-END:variables
}
