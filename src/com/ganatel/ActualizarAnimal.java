/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.ganatel;

import java.io.File;
import java.io.FileInputStream;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 *
 * @author xdelb
 */
public class ActualizarAnimal extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ActualizarAnimal.class.getName());

    Conexion2 cnx;
    int idRancho;
    int idAnimal;
    int idUsuario;
    File fotoArchivo = null;

    public ActualizarAnimal(int idAnimal, int idUsuario) {
        initComponents();
        this.idAnimal = idAnimal;
        setLocationRelativeTo(null);

        LID.setText("ID del animal: " + idAnimal);

        cnx = new Conexion2();

        if (cnx.conectar("localhost", "ganatel", "root", "") == 0) {
            JOptionPane.showMessageDialog(this, "Error al conectar");
            dispose();
            return;
        }
        String dato = cnx.obtenerDato("SELECT id_rancho FROM animales WHERE id_animal = " + idAnimal);
        if (dato.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No se encontró el animal");
            volver();
            return;
        }
        idRancho = Integer.parseInt(dato);

        String nombreRancho = cnx.obtenerDato("SELECT nombre FROM ranchos WHERE id_rancho = " + idRancho);
        setTitle("ACTUALIZACION DE ANIMAL -> " + nombreRancho);
        cargarCombos();
        cargarDatos();
    }

    private void cargarCombos() {
        cnx.seleccionar("SELECT nombre FROM razas ORDER BY nombre", cmbRazaAct);
        cmbSexoAct.setModel(new DefaultComboBoxModel<>(new String[]{"HEMBRA", "MACHO"}));
        cargarEstado();
        cargarPariente(cmbArPadreAct, "MACHO");
        cargarPariente(cmbArMadreAct, "HEMBRA");
    }

    private void cargarEstado() {
        String[] estados;
        if (cmbSexoAct.getSelectedItem().toString().equals("MACHO")) {
            estados = new String[]{"SEMENTAL", "CRIA", "INACTIVO"};
        } else {
            estados = new String[]{"CRIA", "VACIA", "SERVIDA", "GESTANTE", "LACTANDO", "INACTIVO"};
        }
        cmbEstadoAct.setModel(new DefaultComboBoxModel<>(estados));
    }

    private void cargarPariente(JComboBox combo, String sexo) {
        combo.removeAllItems();
        cnx.seleccionar("SELECT numero_arete FROM animales WHERE id_rancho = " + idRancho
                + " AND sexo = '" + sexo + "' AND id_animal <> " + idAnimal
                + " ORDER BY numero_arete", combo);
        combo.insertItemAt("(Ninguno)", 0);
        combo.setSelectedIndex(0);
    }

    private void mostrarPariente(JComboBox combo, JTextField tId, JTextField tNombre) {
        Object pariente = combo.getSelectedItem();
        if (pariente == null || pariente.toString().equals("(Ninguno)")) {
            tId.setText("");
            tNombre.setText("");
            return;
        }
        String filtro = " FROM animales WHERE id_rancho = " + idRancho
                + " AND numero_arete = '" + pariente + "'";
        tId.setText(cnx.obtenerDato("SELECT id_animal" + filtro));
        tNombre.setText(cnx.obtenerDato("SELECT nombre" + filtro));
    }

    private void cargarDatos() {
        ArrayList<ArrayList<String>> datos = cnx.consultar(
                "SELECT numero_arete, nombre, sexo, raza, fecha_nacimiento, peso_actual, "
                + "estado_reproductivo, arete_madre, arete_padre "
                + "FROM vista_inventario_ganado WHERE id_animal = " + idAnimal);
        if (datos.size() < 2) {
            JOptionPane.showMessageDialog(this, "No se encontró el animal");
            volver();
            return;
        }
        ArrayList<String> array = datos.get(1);

        TAreteAct.setText(array.get(0));
        TNombreAct.setText(array.get(1) == null ? "" : array.get(1));
        cmbSexoAct.setSelectedItem(array.get(2));
        cmbRazaAct.setSelectedItem(array.get(3));
        TFechaAct.setText(array.get(4));
        TPesoAct.setText(array.get(5));
        cmbEstadoAct.setSelectedItem(array.get(6));
        //es importante poner primero a la madre para que los datos no se cargen invertidos
        cmbArMadreAct.setSelectedItem(array.get(7) == null ? "(Ninguno)" : array.get(7));
        cmbArPadreAct.setSelectedItem(array.get(8) == null ? "(Ninguno)" : array.get(8));

        mostrarFotoActual();
    }

    private void mostrarFotoActual() {
        LFoto.setIcon(null);
        try (PreparedStatement ps = cnx.getCon().prepareStatement(
                "SELECT foto FROM animales WHERE id_animal = ?")) {
            ps.setInt(1, idAnimal);
            ResultSet rs = ps.executeQuery();
            if (rs.next() && rs.getBytes(1) != null) {
                ImageIcon ic = new ImageIcon(rs.getBytes(1));
                LFoto.setIcon(new ImageIcon(Conexion2.escalarImagen(ic.getImage(), 110, 120)));
            }
        } catch (Exception e) {
            System.out.println("Error al cargar la foto: " + e.getMessage());
        }
    }

    private void volver() {
        cnx.desconectar();
        new FAnimales(idUsuario).setVisible(true);
        this.dispose();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        TAreteAct = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        TNombreAct = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        cmbSexoAct = new javax.swing.JComboBox<>();
        LFoto = new javax.swing.JLabel();
        btnImagen = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();
        btnActualizar = new javax.swing.JButton();
        TPesoAct = new javax.swing.JTextField();
        TFechaAct = new javax.swing.JTextField();
        cmbRazaAct = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        TIdPadreAct = new javax.swing.JTextField();
        jLabel19 = new javax.swing.JLabel();
        cmbArPadreAct = new javax.swing.JComboBox<>();
        TNombrePadreAct = new javax.swing.JTextField();
        jLabel20 = new javax.swing.JLabel();
        jlbImagenPadre = new javax.swing.JLabel();
        jSeparator3 = new javax.swing.JSeparator();
        jLabel8 = new javax.swing.JLabel();
        cmbArMadreAct = new javax.swing.JComboBox<>();
        TNombreMadreAct = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        TIdMadreAct = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jlbImagenMadre = new javax.swing.JLabel();
        jSeparator4 = new javax.swing.JSeparator();
        jLabel10 = new javax.swing.JLabel();
        LID = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        cmbEstadoAct = new javax.swing.JComboBox<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setText("A C T U A L I Z A C I O N");
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 20, 190, 20));

        jSeparator1.setBackground(new java.awt.Color(255, 0, 0));
        jSeparator1.setForeground(new java.awt.Color(255, 0, 0));
        jSeparator1.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(255, 0, 51)));
        getContentPane().add(jSeparator1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 280, 760, 20));

        jLabel2.setText("D A T O S    D E L    A N I M A L");
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 90, 180, 20));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel3.setText("Sexo");
        getContentPane().add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 120, 110, 20));
        getContentPane().add(TAreteAct, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 150, 110, -1));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel4.setText("Numero de arete");
        getContentPane().add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 120, 110, 20));
        getContentPane().add(TNombreAct, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 150, 120, -1));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel5.setText("Nombre");
        getContentPane().add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 120, 110, 20));

        cmbSexoAct.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "MACHO", "HEMBRA" }));
        cmbSexoAct.addActionListener(this::cmbSexoActActionPerformed);
        getContentPane().add(cmbSexoAct, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 150, 100, -1));

        LFoto.setBorder(javax.swing.BorderFactory.createTitledBorder("Imagen"));
        getContentPane().add(LFoto, new org.netbeans.lib.awtextra.AbsoluteConstraints(540, 90, 120, 140));

        btnImagen.setText("Imagen");
        btnImagen.addActionListener(this::btnImagenActionPerformed);
        getContentPane().add(btnImagen, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 240, -1, -1));

        btnCancel.setText("CANCEL");
        btnCancel.addActionListener(this::btnCancelActionPerformed);
        getContentPane().add(btnCancel, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 530, -1, -1));

        btnActualizar.setText("Actualizar");
        btnActualizar.addActionListener(this::btnActualizarActionPerformed);
        getContentPane().add(btnActualizar, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 530, -1, -1));
        getContentPane().add(TPesoAct, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 220, 90, -1));

        TFechaAct.setText("yyyy-MM-dd");
        getContentPane().add(TFechaAct, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 220, 120, -1));

        cmbRazaAct.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Holstein", "Jersey", "Brahman", "Suizo Pardo", "Charolais", "Angus", "Simmental-P" }));
        getContentPane().add(cmbRazaAct, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 220, 90, -1));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel6.setText("Raza");
        getContentPane().add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 190, 95, 27));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel9.setText("Fecha Nacimiento");
        getContentPane().add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 190, 110, 20));

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel11.setText("Peso actual");
        getContentPane().add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 190, 90, 20));

        jSeparator2.setBackground(new java.awt.Color(255, 0, 0));
        jSeparator2.setForeground(new java.awt.Color(255, 0, 0));
        jSeparator2.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(255, 0, 51)));
        getContentPane().add(jSeparator2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 60, 760, 20));

        jLabel17.setText("P A D R E");
        getContentPane().add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 310, 144, 26));

        jLabel18.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel18.setText("ID Padre");
        getContentPane().add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 340, 95, 27));

        TIdPadreAct.setEditable(false);
        getContentPane().add(TIdPadreAct, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 370, -1, -1));

        jLabel19.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel19.setText("Arete Padre");
        getContentPane().add(jLabel19, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 410, 95, 27));

        cmbArPadreAct.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "AG-001", "AG-002", "AG-003", "AG-004", "AG-005" }));
        cmbArPadreAct.addActionListener(this::cmbArPadreActActionPerformed);
        getContentPane().add(cmbArPadreAct, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 440, 80, -1));

        TNombrePadreAct.setEditable(false);
        getContentPane().add(TNombrePadreAct, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 380, 90, -1));

        jLabel20.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel20.setText("Nombre");
        getContentPane().add(jLabel20, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 350, 80, 20));

        jlbImagenPadre.setBorder(javax.swing.BorderFactory.createTitledBorder("Imagen"));
        getContentPane().add(jlbImagenPadre, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 320, 120, 120));

        jSeparator3.setBackground(new java.awt.Color(255, 0, 0));
        jSeparator3.setForeground(new java.awt.Color(255, 0, 0));
        jSeparator3.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(255, 0, 0)));
        getContentPane().add(jSeparator3, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 300, 20, 200));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel8.setText("Arete Madre");
        getContentPane().add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 410, 95, 27));

        cmbArMadreAct.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "AG-001", "AG-002", "AG-003", "AG-004", "AG-005" }));
        cmbArMadreAct.addActionListener(this::cmbArMadreActActionPerformed);
        getContentPane().add(cmbArMadreAct, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 440, 80, -1));

        TNombreMadreAct.setEditable(false);
        getContentPane().add(TNombreMadreAct, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 380, 90, -1));

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel13.setText("Nombre");
        getContentPane().add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 350, 80, 20));

        TIdMadreAct.setEditable(false);
        getContentPane().add(TIdMadreAct, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 370, -1, -1));

        jLabel16.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel16.setText("ID Madre");
        getContentPane().add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 340, 95, 27));

        jLabel7.setText("M A D R E");
        getContentPane().add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 310, 144, 26));

        jlbImagenMadre.setBorder(javax.swing.BorderFactory.createTitledBorder("Imagen"));
        getContentPane().add(jlbImagenMadre, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 320, 120, 120));

        jSeparator4.setBackground(new java.awt.Color(255, 0, 0));
        jSeparator4.setForeground(new java.awt.Color(255, 51, 51));
        jSeparator4.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(255, 0, 0)));
        getContentPane().add(jSeparator4, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 500, 760, 20));

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel10.setText("ID");
        getContentPane().add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 120, 60, 20));
        getContentPane().add(LID, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 150, -1, -1));

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel12.setText("Estado");
        getContentPane().add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 190, 70, 20));

        cmbEstadoAct.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "SEMENTAL", "VACIA", "LACTANDO", "CRIA" }));
        getContentPane().add(cmbEstadoAct, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 220, -1, -1));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnImagenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnImagenActionPerformed
        JFileChooser fc = new JFileChooser(System.getProperty("user.home"));
        fc.setFileFilter(new FileNameExtensionFilter("Imagenes (jpg, png)", "jpg", "jpeg", "png"));

        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File archivo = fc.getSelectedFile();
            if (archivo.length() > 4 * 1024 * 1024) {
                JOptionPane.showMessageDialog(this, "La imagen pesa mas de 4 MB");
                return;
            }
            fotoArchivo = archivo;
            ImageIcon ic = new ImageIcon(archivo.getPath());
            LFoto.setIcon(new ImageIcon(Conexion2.escalarImagen(ic.getImage(), 140, 120)));

        }
    }//GEN-LAST:event_btnImagenActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        volver();
    }//GEN-LAST:event_btnCancelActionPerformed

    private void cmbArPadreActActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbArPadreActActionPerformed
        mostrarPariente(cmbArPadreAct, TIdPadreAct, TNombrePadreAct);
    }//GEN-LAST:event_cmbArPadreActActionPerformed

    private void cmbArMadreActActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbArMadreActActionPerformed
        mostrarPariente(cmbArMadreAct, TIdMadreAct, TNombreMadreAct);
    }//GEN-LAST:event_cmbArMadreActActionPerformed

    private void cmbSexoActActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbSexoActActionPerformed
        cargarEstado();
    }//GEN-LAST:event_cmbSexoActActionPerformed

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        String arete = TAreteAct.getText().trim();
        String nombre = TNombreAct.getText().trim();
        if (arete.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escribe el numero de arete");
            return;
        }
        if (cmbRazaAct.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "No hay una raza registrada");
            return;
        }

        LocalDate fecha;
        try {
            fecha = LocalDate.parse(TFechaAct.getText().trim());   // yyyy-MM-dd
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Fecha incorrecta, usa el formato yyyy-MM-dd");
            return;
        }

        double peso;
        try {
            peso = Double.parseDouble(TPesoAct.getText().trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "El peso debe ser un numero");
            return;
        }

        int opcion = JOptionPane.showConfirmDialog(this, "Quieres guardar los cambios del animal " + arete + "?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        int idRaza = Integer.parseInt(cnx.buscarDato("razas", "id_raza", "nombre",
                cmbRazaAct.getSelectedItem().toString()));
        Integer idMadre = TIdMadreAct.getText().isEmpty() ? null : Integer.valueOf(TIdMadreAct.getText());
        Integer idPadre = TIdPadreAct.getText().isEmpty() ? null : Integer.valueOf(TIdPadreAct.getText());

        try {
            FileInputStream foto = (fotoArchivo == null) ? null : new FileInputStream(fotoArchivo);

            Object[] obj = cnx.ejecutarCRUD("proceso_actualizar_animal", new Object[]{
                idAnimal, idRaza, idMadre, idPadre, arete,
                nombre.isEmpty() ? null : nombre,
                cmbSexoAct.getSelectedItem().toString(),
                fecha, peso,
                cmbEstadoAct.getSelectedItem().toString(),
                foto
            });

            if (foto != null) {
                foto.close();
            }

            int estado = (Integer) obj[0];
            JOptionPane.showMessageDialog(this, obj[1].toString());
            if (estado == 1) {
                volver();
            }
        } catch (java.io.IOException e) {
            JOptionPane.showMessageDialog(this, "No se pudo leer la imagen " + e.getMessage());
        }
    }//GEN-LAST:event_btnActualizarActionPerformed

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
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new ActualizarAnimal(1, 1).setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel LFoto;
    private javax.swing.JTextField LID;
    private javax.swing.JTextField TAreteAct;
    private javax.swing.JTextField TFechaAct;
    private javax.swing.JTextField TIdMadreAct;
    private javax.swing.JTextField TIdPadreAct;
    private javax.swing.JTextField TNombreAct;
    private javax.swing.JTextField TNombreMadreAct;
    private javax.swing.JTextField TNombrePadreAct;
    private javax.swing.JTextField TPesoAct;
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnImagen;
    private javax.swing.JComboBox<String> cmbArMadreAct;
    private javax.swing.JComboBox<String> cmbArPadreAct;
    private javax.swing.JComboBox<String> cmbEstadoAct;
    private javax.swing.JComboBox<String> cmbRazaAct;
    private javax.swing.JComboBox<String> cmbSexoAct;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JSeparator jSeparator3;
    private javax.swing.JSeparator jSeparator4;
    private javax.swing.JLabel jlbImagenMadre;
    private javax.swing.JLabel jlbImagenPadre;
    // End of variables declaration//GEN-END:variables
}
