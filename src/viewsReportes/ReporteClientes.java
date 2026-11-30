/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package viewsReportes;

import dao.ClienteDAO;
import utils.PDFGenerator;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author osval
 */
public class ReporteClientes extends javax.swing.JFrame {

    private ClienteDAO clienteDAO;
    private DefaultTableModel modeloTabla;
    
    /**
     * Creates new form ReporteClientes
     */
    public ReporteClientes() {
        initComponents();
        clienteDAO = new ClienteDAO();
        setLocationRelativeTo(null);
        inicializarTabla();
        cargarEstadisticas();
        configurarListeners();
    }
    
    private void inicializarTabla() {
        modeloTabla = (DefaultTableModel) jTable1.getModel();
    }
    
    private void configurarListeners() {
        jButton1.addActionListener(evt -> generarReporte());
        jButton2.addActionListener(evt -> exportarPDF());
    }

    private void cargarEstadisticas() {
        try {
            Map<String, Object> estadisticas = clienteDAO.obtenerEstadisticasClientes();
            
            lblTotalClientes.setText("Total Clientes: " + estadisticas.get("total_clientes"));
            lblClientesActivos.setText("Clientes Activos: " + estadisticas.get("clientes_activos"));
            lblMembresiasActivas.setText("Membresias Activas: " + estadisticas.get("membresias_activas"));
            lblVisitantesHoy.setText("Visitantes Hoy: " + estadisticas.get("visitantes_hoy"));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar estadísticas: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            // Valores por defecto
            lblTotalClientes.setText("Total Clientes: 0");
            lblClientesActivos.setText("Clientes Activos: 0");
            lblMembresiasActivas.setText("Membresias Activas: 0");
            lblVisitantesHoy.setText("Visitantes Hoy: 0");
        }
    }


    private void generarReporte() {
        try {
            String filtro = jComboBox1.getSelectedItem().toString();
            
            // Limpiar tabla
            modeloTabla.setRowCount(0);
            
            List<Map<String, Object>> clientes = clienteDAO.obtenerTodosClientes();
            
            // Aplicar filtro si es necesario
            if (!filtro.equals("Todos los Clientes")) {
                clientes.removeIf(cliente -> {
                    switch (filtro) {
                        case "Clientes Activos":
                            return !"Activo".equals(cliente.get("estatus"));
                        case "Clientes Inactivos":
                            return "Activo".equals(cliente.get("estatus"));
                        case "Clientes Suspendidos":
                            return !"Suspendido".equals(cliente.get("estatus"));
                        case "Clientes con Membresia Activa":
                            // Por simplicidad, asumimos que todos los activos tienen membresía
                            return !"Activo".equals(cliente.get("estatus"));
                        default:
                            return false;
                    }
                });
            }
            
            for (Map<String, Object> cliente : clientes) {
                Object fechaUltimaVisita = cliente.get("fecha_ultima_visita");
                String fechaStr = (fechaUltimaVisita != null) ? fechaUltimaVisita.toString() : "Nunca";
                
                modeloTabla.addRow(new Object[]{
                    cliente.get("id_cliente"),
                    cliente.get("clave_registro"),
                    cliente.get("nombre_completo"),
                    cliente.get("email"),
                    cliente.get("numero_celular"),
                    cliente.get("estatus"),
                    "Membresía Básica", // Esto se podría mejorar consultando la membresía real
                    "30 días", // Esto se podría mejorar consultando la vigencia real
                    fechaStr
                });
            }
            
            JOptionPane.showMessageDialog(this, 
                "Reporte generado: " + clientes.size() + " clientes encontrados", 
                "Reporte Generado", 
                JOptionPane.INFORMATION_MESSAGE);
                
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al generar reporte: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportarPDF() {
        try {
            String filtro = jComboBox1.getSelectedItem().toString();
            List<Map<String, Object>> clientes = clienteDAO.obtenerTodosClientes();
            
            // Aplicar filtro si es necesario
            if (!filtro.equals("Todos los Clientes")) {
                clientes.removeIf(cliente -> {
                    switch (filtro) {
                        case "Clientes Activos":
                            return !"Activo".equals(cliente.get("estatus"));
                        case "Clientes Inactivos":
                            return "Activo".equals(cliente.get("estatus"));
                        case "Clientes Suspendidos":
                            return !"Suspendido".equals(cliente.get("estatus"));
                        case "Clientes con Membresia Activa":
                            return !"Activo".equals(cliente.get("estatus"));
                        default:
                            return false;
                    }
                });
            }
            
            PDFGenerator.generarReporteClientesPDF(clientes, "Reporte de Clientes - " + filtro);
            
            JOptionPane.showMessageDialog(this, 
                "PDF exportado exitosamente - " + clientes.size() + " clientes", 
                "Exportación Exitosa", 
                JOptionPane.INFORMATION_MESSAGE);
                
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al exportar PDF: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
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
        jComboBox1 = new javax.swing.JComboBox<>();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jPanel3 = new javax.swing.JPanel();
        lblTotalClientes = new javax.swing.JLabel();
        lblClientesActivos = new javax.swing.JLabel();
        lblMembresiasActivas = new javax.swing.JLabel();
        lblVisitantesHoy = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(0, 51, 102));
        jPanel1.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Reporte de Clientes");
        jPanel1.add(jLabel1);

        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Configuracion del Reporte", javax.swing.border.TitledBorder.LEFT, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 18))); // NOI18N
        jPanel2.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setText("Filtrar por:");
        jPanel2.add(jLabel2);

        jComboBox1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos los Clientes", "Clientes Activos", "Clientes Inactivos", "Clientes con Membresia Activa", "Clientes Suspendidos" }));
        jPanel2.add(jComboBox1);

        jButton1.setBackground(new java.awt.Color(0, 51, 204));
        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Generar Reporte");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        jPanel2.add(jButton1);

        jButton2.setBackground(new java.awt.Color(0, 204, 102));
        jButton2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton2.setForeground(new java.awt.Color(255, 255, 255));
        jButton2.setText("Exportar a PDF");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });
        jPanel2.add(jButton2);

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Clave", "Nombre", "Email", "Celular", "Estatus", "Membresía", "Vigencia", "Última Visita"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(jTable1);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Estadisticas", javax.swing.border.TitledBorder.LEFT, javax.swing.border.TitledBorder.TOP, new java.awt.Font("Segoe UI", 1, 18))); // NOI18N

        lblTotalClientes.setText("Total Clientes:");

        lblClientesActivos.setText("Clientes Activos:");

        lblMembresiasActivas.setText("Membresias Activas:");

        lblVisitantesHoy.setText("Visitantes Hoy:");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblVisitantesHoy, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblMembresiasActivas, javax.swing.GroupLayout.DEFAULT_SIZE, 160, Short.MAX_VALUE)
                    .addComponent(lblClientesActivos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblTotalClientes, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTotalClientes, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblClientesActivos, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblMembresiasActivas, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblVisitantesHoy, javax.swing.GroupLayout.DEFAULT_SIZE, 29, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, 888, Short.MAX_VALUE)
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
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(32, 32, 32)
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
        generarReporte();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
        exportarPDF();
    }//GEN-LAST:event_jButton2ActionPerformed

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
            java.util.logging.Logger.getLogger(ReporteClientes.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ReporteClientes.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ReporteClientes.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ReporteClientes.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ReporteClientes().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JLabel lblClientesActivos;
    private javax.swing.JLabel lblMembresiasActivas;
    private javax.swing.JLabel lblTotalClientes;
    private javax.swing.JLabel lblVisitantesHoy;
    // End of variables declaration//GEN-END:variables
}
