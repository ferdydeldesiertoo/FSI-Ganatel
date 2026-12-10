/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.ganatel;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.time.LocalDate;
import javax.swing.JOptionPane;
import javax.swing.UIManager;
import raven.datetime.DatePicker;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.ImageIcon;
import javax.swing.JLabel;

/**
 *
 * @author lalo_
 */
public class JFDiagnosticos extends javax.swing.JFrame {

    public DatePicker calend;
    public DatePicker calendParto;
    Conexion2 cnx = new Conexion2();
    int idtecnico;

    public JFDiagnosticos(int idtecnico) {
        initComponents();
        this.idtecnico = idtecnico;
        setTitle("Diagnósticos de Gestación / Palpaciones");
        setSize(1105, 720);
        setLocationRelativeTo(null);
        
        Conexion2.aplicarIconoApp(this);
        confCalendario1();

        CBResultado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"POSITIVO", "NEGATIVO", "DUDOSO"}));

        if (cnx.conectar("localhost", "ganatel", "root", "") == 1) {
            LIdTecnico.setText(cnx.buscarDato("usuarios", "nombre", "id_usuario", String.valueOf(idtecnico)));

            CBRancho.removeAllItems();
            cnx.seleccionar("SELECT r.nombre FROM ranchos r "
                    + "INNER JOIN usuario_rancho ur ON r.id_rancho = ur.id_rancho "
                    + "WHERE ur.id_usuario = " + idtecnico, CBRancho);

            filtrarPorRancho();
            limpiar();
        } else {
            JOptionPane.showMessageDialog(this, "Sin acceso a la BD");
            System.exit(0);
        }

    }

    //Metodo para el calendario
    public void confCalendario1() {
        calend = new DatePicker();
        calend.setColor(Color.blue);
        calend.setForeground(Color.black);
        calend.setCloseAfterSelected(true);
        calend.setDateFormat("yyyy-MM-dd");
        calend.setDateSelectionAble(date -> !date.isAfter(LocalDate.now()));
        calend.setEditor(FTFechaD);
        calend.setSelectedDate(LocalDate.now());

        calendParto = new DatePicker();
        calendParto.setColor(Color.blue);
        calendParto.setForeground(Color.black);
        calendParto.setCloseAfterSelected(true);
        calendParto.setDateFormat("yyyy-MM-dd");
        calendParto.setEditor(FTFechaParto);
    }

    public void filtrarPorRancho() {
        if (CBRancho.getSelectedItem() == null) {
            return;
        }

        String nameRancho = CBRancho.getSelectedItem().toString();
        String idRancho = cnx.buscarDato("ranchos", "id_rancho", "nombre", nameRancho);

        CBServicio.removeAllItems();
        cnx.seleccionar("SELECT CONCAT(id_servicio, ' - ', arete_hembra, ' - ', nombre_hembra) "
                + "FROM seguimiento_reproductivo "
                + "WHERE id_rancho = " + idRancho + " "
                + "ORDER BY id_servicio DESC", CBServicio);

        String consult = "SELECT d.id_diagnostico AS ID, "
                + "d.id_servicio AS SERVICIO, "
                + "CONCAT(sr.arete_hembra, ' - ', sr.nombre_hembra) AS HEMBRA, "
                + "DATE(d.fecha_diagnostico) AS FECHA_REV, "
                + "d.resultado AS RESULTADO, "
                + "IFNULL(d.dias_gestacion, 0) AS DIAS_GEST, "
                + "IFNULL(d.fecha_probable_parto, '') AS PROB_PARTO "
                + "FROM diagnosticos d "
                + "INNER JOIN seguimiento_reproductivo sr ON d.id_servicio = sr.id_servicio "
                + "WHERE sr.id_rancho = " + idRancho + " "
                + "ORDER BY d.id_diagnostico DESC";

        cnx.entablar(consult, TServicios, 7, 10, 25, 15, 15, 13, 15);
    }

    public String obtenerIdServicio() {
        if (CBServicio.getSelectedItem() == null) {
            return null;
        }
        return CBServicio.getSelectedItem().toString().split(" - ")[0];
    }

    

    // limpiar el formulario después de cada acción del CRUD
    public void limpiar() {
        CBResultado.setSelectedIndex(0);
        TFDiasGest.setText("");
        TFDiasGest.setEnabled(true);
        FTFechaParto.setEnabled(true);
        calend.setSelectedDate(LocalDate.now());
        TAObservaciones.setText("");
        TServicios.clearSelection();

        if (CBServicio.getItemCount() > 0) {
            CBServicio.setSelectedIndex(0);
            cargarFoto(CBServicio.getSelectedItem().toString(), LImgHembra);
        } else {
            cargarFoto(null, LImgHembra);
        }

        BRegistrar.setEnabled(true);
        BActualizar.setEnabled(false);
        BEliminar.setEnabled(false);
        CBServicio.setEnabled(true);
    }

    public void cargarFoto(String itemCombo, JLabel lblFoto) {
        if (itemCombo == null || itemCombo.isEmpty() || !itemCombo.contains(" - ")) {
            lblFoto.setIcon(null);
            lblFoto.setText("");
            return;
        }

        String[] partes = itemCombo.split(" - ");
        String arete = partes.length >= 3 ? partes[1] : partes[0];

        try {
            PreparedStatement ps = cnx.getCon().prepareStatement("SELECT foto FROM animales WHERE numero_arete = ?");
            ps.setString(1, arete);
            ResultSet rs = ps.executeQuery();

            if (rs.next() && rs.getBytes("foto") != null) {
                ImageIcon icono = new ImageIcon(rs.getBytes("foto"));
                ImageIcon escalada = new ImageIcon(
                        Conexion2.escalarImagen(icono.getImage(), lblFoto.getWidth(), lblFoto.getHeight())
                );
                lblFoto.setText("");
                lblFoto.setIcon(escalada);
            } else {
                lblFoto.setIcon(null);
                lblFoto.setText("Sin foto");
            }
        } catch (Exception e) {
            lblFoto.setIcon(null);
            lblFoto.setText("");
        }
    }
    public void actualizarCalculoParto() {
        if (CBResultado.getSelectedItem() == null) return;
        String res = CBResultado.getSelectedItem().toString();

        if (res.equals("POSITIVO")) {
            TFDiasGest.setEnabled(true);
            FTFechaParto.setEnabled(true);
            String idServ = obtenerIdServicio();
            if (idServ != null) {
                String fechaServ = cnx.buscarDato("servicios", "DATE(fecha_servicio)", "id_servicio", idServ);
                if (fechaServ != null && !fechaServ.isEmpty()) {
                    LocalDate fServ = LocalDate.parse(fechaServ);
                    calendParto.setSelectedDate(fServ.plusDays(283));
                    long dias = java.time.temporal.ChronoUnit.DAYS.between(fServ, LocalDate.now());
                    if (dias >= 0) {
                        TFDiasGest.setText(String.valueOf(dias));
                    }
                }
            }
        } else if (res.equals("DUDOSO")) {
            TFDiasGest.setEnabled(true);
            FTFechaParto.setText("");
            FTFechaParto.setEnabled(false);
        } else { // NEGATIVO
            TFDiasGest.setText("");
            TFDiasGest.setEnabled(false);
            FTFechaParto.setText("");
            FTFechaParto.setEnabled(false);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        CBRancho = new javax.swing.JComboBox<>();
        BDiagnosticos = new javax.swing.JButton();
        LIdTecnico = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        CBServicio = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        CBResultado = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        TAObservaciones = new javax.swing.JTextArea();
        FTFechaD = new javax.swing.JFormattedTextField();
        BRegistrar = new javax.swing.JButton();
        BActualizar = new javax.swing.JButton();
        BEliminar = new javax.swing.JButton();
        TFDiasGest = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        FTFechaParto = new javax.swing.JFormattedTextField();
        jPanel4 = new javax.swing.JPanel();
        LHembra = new javax.swing.JLabel();
        LImgHembra = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        TServicios = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel1.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        jLabel1.setText("Rancho:");

        CBRancho.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        CBRancho.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        CBRancho.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                CBRanchoActionPerformed(evt);
            }
        });

        BDiagnosticos.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        BDiagnosticos.setText("Sevicios");
        BDiagnosticos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BDiagnosticosActionPerformed(evt);
            }
        });

        LIdTecnico.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        LIdTecnico.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LIdTecnico.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/ganatel/icono-lalo/iconouser.png"))); // NOI18N
        LIdTecnico.setText("Luis Gómez");
        LIdTecnico.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(CBRancho, javax.swing.GroupLayout.PREFERRED_SIZE, 199, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 372, Short.MAX_VALUE)
                .addComponent(LIdTecnico, javax.swing.GroupLayout.PREFERRED_SIZE, 224, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(32, 32, 32)
                .addComponent(BDiagnosticos, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(23, 23, 23))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(37, 37, 37)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(CBRancho, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(BDiagnosticos)
                    .addComponent(LIdTecnico, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(43, Short.MAX_VALUE))
        );

        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel3.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        jLabel3.setText("Registro de Diagnostico:");

        jLabel4.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        jLabel4.setText("Servicio / Hembra:");

        CBServicio.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        CBServicio.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        CBServicio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                CBServicioActionPerformed(evt);
            }
        });

        jLabel6.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        jLabel6.setText("Resultado:");

        CBResultado.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        CBResultado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        CBResultado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                CBResultadoActionPerformed(evt);
            }
        });

        jLabel7.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        jLabel7.setText("Dias de Gestacion estimados:");

        jLabel8.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        jLabel8.setText("Fecha de servicio:");

        jLabel10.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        jLabel10.setText("Observaciones:");

        TAObservaciones.setColumns(20);
        TAObservaciones.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        TAObservaciones.setRows(5);
        jScrollPane1.setViewportView(TAObservaciones);

        BRegistrar.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        BRegistrar.setText("Registrar");
        BRegistrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BRegistrarActionPerformed(evt);
            }
        });

        BActualizar.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        BActualizar.setText("Actualizar");
        BActualizar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BActualizarActionPerformed(evt);
            }
        });

        BEliminar.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        BEliminar.setText("Eliminar");
        BEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BEliminarActionPerformed(evt);
            }
        });

        jLabel9.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        jLabel9.setText("Fecha Probable del parto:");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(CBServicio, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(FTFechaD)
                    .addComponent(TFDiasGest)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 377, Short.MAX_VALUE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(BRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(BActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(34, 34, 34)
                        .addComponent(BEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(CBResultado, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel7)
                            .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 93, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6)
                            .addComponent(jLabel9))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(FTFechaParto))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addGap(18, 18, 18)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(CBServicio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(FTFechaD, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(CBResultado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addComponent(jLabel7)
                .addGap(9, 9, 9)
                .addComponent(TFDiasGest, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(FTFechaParto, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(13, 13, 13)
                .addComponent(jLabel10)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(34, 34, 34)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(BRegistrar)
                    .addComponent(BActualizar)
                    .addComponent(BEliminar))
                .addContainerGap(33, Short.MAX_VALUE))
        );

        jPanel4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        LHembra.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        LHembra.setText("Hembra ");

        LImgHembra.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(LImgHembra, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(123, 123, 123)
                .addComponent(LHembra, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(176, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(LHembra)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(LImgHembra, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        TServicios.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        TServicios.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                TServiciosMousePressed(evt);
            }
        });
        jScrollPane2.setViewportView(TServicios);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap())
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 652, Short.MAX_VALUE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(150, 150, 150))))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 239, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(113, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Al querer cambiar de rancho, recarga todo nuevamente
    private void CBRanchoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CBRanchoActionPerformed
        filtrarPorRancho();
        limpiar();
    }//GEN-LAST:event_CBRanchoActionPerformed

    private void CBServicioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CBServicioActionPerformed
        if (CBServicio.getSelectedItem() != null) {
            cargarFoto(CBServicio.getSelectedItem().toString(), LImgHembra);
            actualizarCalculoParto();
        }
    }//GEN-LAST:event_CBServicioActionPerformed

    private void CBResultadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CBResultadoActionPerformed
        actualizarCalculoParto();
    }//GEN-LAST:event_CBResultadoActionPerformed

    private void TServiciosMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_TServiciosMousePressed
        int ren = TServicios.getSelectedRow();
        if (ren < 0) {
            return;
        }

        String idDiag = TServicios.getValueAt(ren, 0).toString();
        String idServ = TServicios.getValueAt(ren, 1).toString();
        String hembra = TServicios.getValueAt(ren, 2).toString();
        String fechaRev = TServicios.getValueAt(ren, 3).toString();
        String resultado = TServicios.getValueAt(ren, 4).toString();
        String diasGest = TServicios.getValueAt(ren, 5) != null ? TServicios.getValueAt(ren, 5).toString() : "";
        String probParto = TServicios.getValueAt(ren, 6) != null ? TServicios.getValueAt(ren, 6).toString() : "";

        String itemCombo = idServ + " - " + hembra;
        CBServicio.setSelectedItem(itemCombo);
        cargarFoto(itemCombo, LImgHembra);

        calend.setSelectedDate(LocalDate.parse(fechaRev));
        CBResultado.setSelectedItem(resultado);
        TFDiasGest.setText(diasGest.equals("0") ? "" : diasGest);

        if (!probParto.isEmpty()) {
            calendParto.setSelectedDate(LocalDate.parse(probParto));
        } else {
            FTFechaParto.setText("");
        }

        String obs = cnx.buscarDato("diagnosticos", "observaciones", "id_diagnostico", idDiag);
        TAObservaciones.setText(obs != null ? obs : "");

        BRegistrar.setEnabled(false);
        BActualizar.setEnabled(true);
        BEliminar.setEnabled(true);
        CBServicio.setEnabled(false);
    }//GEN-LAST:event_TServiciosMousePressed

    private void BRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BRegistrarActionPerformed
       String idServ = obtenerIdServicio();
        String resultado = CBResultado.getSelectedItem().toString();
        String dias = TFDiasGest.getText().trim().isEmpty() ? null : TFDiasGest.getText().trim();
        String fechaParto = (resultado.equals("POSITIVO") && !FTFechaParto.getText().trim().isEmpty())
                ? FTFechaParto.getText().trim() : null;

        Object[] res = cnx.ejecutarCRUD("registrar_diagnostico", new Object[]{
            "I", null, idServ, FTFechaD.getText(), resultado, dias, fechaParto, idtecnico, TAObservaciones.getText()
        });

        JOptionPane.showMessageDialog(this, "Estado: " + res[0] + "\nMensaje: " + res[1]);
        if (Integer.parseInt(res[0].toString()) == 1) {
            filtrarPorRancho();
            limpiar();
        }
    }//GEN-LAST:event_BRegistrarActionPerformed

    private void BActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BActualizarActionPerformed
        int ren = TServicios.getSelectedRow();
        if (ren < 0) return;

        String idDiag = TServicios.getValueAt(ren, 0).toString();
        String idServ = TServicios.getValueAt(ren, 1).toString();
        String resultado = CBResultado.getSelectedItem().toString();
        String dias = TFDiasGest.getText().trim().isEmpty() ? null : TFDiasGest.getText().trim();
        String fechaParto = (resultado.equals("POSITIVO") && !FTFechaParto.getText().trim().isEmpty())
                ? FTFechaParto.getText().trim() : null;

        Object[] res = cnx.ejecutarCRUD("registrar_diagnostico", new Object[]{
            "U", idDiag, idServ, FTFechaD.getText(), resultado, dias, fechaParto, idtecnico, TAObservaciones.getText()
        });

        JOptionPane.showMessageDialog(this, "Estado: " + res[0] + "\nMensaje: " + res[1]);
        if (Integer.parseInt(res[0].toString()) == 1) {
            filtrarPorRancho();
            limpiar();
        }
    }//GEN-LAST:event_BActualizarActionPerformed

    private void BEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BEliminarActionPerformed
        int ren = TServicios.getSelectedRow();
        if (ren < 0) return;

        String idDiag = TServicios.getValueAt(ren, 0).toString();
        Object[] res = cnx.ejecutarCRUD("registrar_diagnostico", new Object[]{
            "D", idDiag, null, null, null, null, null, null, null
        });

        JOptionPane.showMessageDialog(this, "Estado: " + res[0] + "\nMensaje: " + res[1]);
        if (Integer.parseInt(res[0].toString()) == 1) {
            filtrarPorRancho();
            limpiar();
        }
    }//GEN-LAST:event_BEliminarActionPerformed

    private void BDiagnosticosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BDiagnosticosActionPerformed
        new JFReproducciónyServicios(idtecnico).setVisible(true);
        this.dispose();
    }//GEN-LAST:event_BDiagnosticosActionPerformed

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
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
            System.out.println("Error al cargar el LookAndFeel");
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new JFDiagnosticos(3).setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BActualizar;
    private javax.swing.JButton BDiagnosticos;
    private javax.swing.JButton BEliminar;
    private javax.swing.JButton BRegistrar;
    private javax.swing.JComboBox<String> CBRancho;
    private javax.swing.JComboBox<String> CBResultado;
    private javax.swing.JComboBox<String> CBServicio;
    private javax.swing.JFormattedTextField FTFechaD;
    private javax.swing.JFormattedTextField FTFechaParto;
    private javax.swing.JLabel LHembra;
    private javax.swing.JLabel LIdTecnico;
    private javax.swing.JLabel LImgHembra;
    private javax.swing.JTextArea TAObservaciones;
    private javax.swing.JTextField TFDiasGest;
    private javax.swing.JTable TServicios;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    // End of variables declaration//GEN-END:variables
}
