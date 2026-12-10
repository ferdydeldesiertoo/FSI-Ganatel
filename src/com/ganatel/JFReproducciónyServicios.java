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
public class JFReproducciónyServicios extends javax.swing.JFrame {

    public DatePicker calend;
    Conexion2 cnx = new Conexion2();
    int idtecnico;

    public JFReproducciónyServicios(int idtecnico) {
        initComponents();
        this.idtecnico = idtecnico;
        setTitle("Reproducción Y Servicios");
        setSize(1105, 720);
        setLocationRelativeTo(null);
        
        Conexion2.aplicarIconoApp(this);
        confCalendario1();
        
        //meterle los datos al combox predefinidos
        CBTservicio.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"MONTA_NATURAL", "INSEMINACION_ARTIFICIAL"}));
        
        if (cnx.conectar("localhost", "ganatel", "root", "") == 1) {
           cargarDatosTecnico();
           cargarRanchosAsignados();
            filtrarPorRancho();
            limpiar();

        } else {
            JOptionPane.showMessageDialog(this, "Sin acceso a la BD");
            System.exit(0);
        }

    }
    
    private void cargarDatosTecnico() {
        String nombreTecnico = cnx.buscarDato("usuarios", "nombre", "id_usuario", String.valueOf(idtecnico));
        LIdTecnico.setText(nombreTecnico != null ? nombreTecnico.trim() : "");
    }
    
    private void cargarRanchosAsignados() {
        CBRancho.removeAllItems();
        String sqlRanchos = "SELECT r.nombre FROM ranchos r "
                + "INNER JOIN usuario_rancho ur ON r.id_rancho = ur.id_rancho "
                + "WHERE ur.id_usuario = " + idtecnico;
        cnx.seleccionar(sqlRanchos, CBRancho);
    }
    //Metodo para el calendario
    public void confCalendario1() {
        calend = new DatePicker();
        calend.setColor(Color.blue);
        calend.setForeground(Color.black);
        calend.setCloseAfterSelected(true);// una ves que seleccione una fecha, se cierra
        calend.setDateFormat("yyyy-MM-dd");
        calend.setDateSelectionAble(date -> !date.isAfter(LocalDate.now()));//parametro para que no deje sellecionar fecha despues de la actual
        //compara la fecha de hoy si la fecha despues que no deje seleccionar
        calend.setEditor(FTFechaS);
        calend.setSelectedDate(LocalDate.now());//para seleccionar fecha de hoy
    }

    public void filtrarPorRancho() {
        //validar la seleccion no sea nua
        if (CBRancho.getSelectedItem() == null) {
            return;
        }

        String nameRancho = CBRancho.getSelectedItem().toString();
        String idRancho = cnx.buscarDato("ranchos", "id_rancho", "nombre", nameRancho);
        // remover opciones para despues actualizarse 
        CBHembra.removeAllItems();
        CBSemental.removeAllItems();

        cnx.seleccionar("SELECT CONCAT(numero_arete, ' - ', nombre) FROM animales "
                + "WHERE sexo = 'HEMBRA' AND estado_reproductivo IN ('VACIA', 'LACTANDO') AND id_rancho = " + idRancho, CBHembra);

        cnx.seleccionar("SELECT CONCAT(numero_arete, ' - ', nombre) FROM animales "
                + "WHERE sexo = 'MACHO' AND estado_reproductivo = 'SEMENTAL' AND id_rancho = " + idRancho, CBSemental);

        // Cargar tabla filtrada por rancho
        String consult = "SELECT id_servicio AS ID, "
                + "DATE(fecha_servicio) AS FECHA, "
                + "CONCAT(arete_hembra, ' - ', nombre_hembra) AS HEMBRA, "
                + "tipo_servicio AS TIPO_SERVICIO, "
                + "IFNULL(CONCAT(arete_semental, ' - ', nombre_semental), codigo_pajilla) AS SEMENTAL, "
                + "fecha_probable_parto AS PROB_PARTO "
                + "FROM seguimiento_reproductivo "
                + "WHERE id_rancho = " + idRancho + " "
                + "ORDER BY id_servicio";

        cnx.entablar(consult, TServicios, 5, 15, 22, 30, 20, 13);
    }

    // Sacar el id_animal a partir del numero de arete y nombre del animal ejempl "AG-002 - Estrella"
    public String obtenerIdAnimal(javax.swing.JComboBox combo) {
        if (combo.getSelectedItem() == null) {
            return null;
        }
        String arete = combo.getSelectedItem().toString().split(" - ")[0];
        return cnx.buscarDato("animales", "id_animal", "numero_arete", arete);
    }

    // limpiar el formulario después de cada acción del CRUD
    public void limpiar() {
        CBTservicio.setSelectedIndex(0);
        TFPajilla.setText("");
        TFPajilla.setEnabled(false);
        CBSemental.setEnabled(true);
        calend.setSelectedDate(LocalDate.now());
        TAObservaciones.setText("");
        TServicios.clearSelection();

        if (CBHembra.getItemCount() > 0) {
            CBHembra.setSelectedIndex(0);
            cargarFoto(CBHembra.getSelectedItem().toString(), LImgHembra);
        } else {
            cargarFoto(null, LImgHembra);
        }

        BRegistrar.setEnabled(true);  // Registrar
        BActualizar.setEnabled(false); // Actualizar
        BEliminar.setEnabled(false); // Eliminar
        CBHembra.setEnabled(true);
    }

    public void cargarFoto(String itemCombo, JLabel lblFoto) {
        // Si es inseminación o no hay animal seleccionado, limpia el cuadro
        if (itemCombo == null || itemCombo.isEmpty() || !itemCombo.contains(" - ")) {
            lblFoto.setIcon(null);
            lblFoto.setText("");
            return;
        }

        String arete = itemCombo.split(" - ")[0];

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

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        CBRancho = new javax.swing.JComboBox<>();
        BDiagnosticos = new javax.swing.JButton();
        LIdTecnico = new javax.swing.JLabel();
        BSalir = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        CBHembra = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        CBTservicio = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        CBSemental = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        TAObservaciones = new javax.swing.JTextArea();
        FTFechaS = new javax.swing.JFormattedTextField();
        BRegistrar = new javax.swing.JButton();
        BActualizar = new javax.swing.JButton();
        BEliminar = new javax.swing.JButton();
        TFPajilla = new javax.swing.JTextField();
        jPanel3 = new javax.swing.JPanel();
        LSemental = new javax.swing.JLabel();
        LImgSemental = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        LHembra = new javax.swing.JLabel();
        LImgHembra = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        TServicios = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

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
        BDiagnosticos.setText("Diagnosticos");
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

        BSalir.setText("Salir");
        BSalir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BSalirActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(CBRancho, javax.swing.GroupLayout.PREFERRED_SIZE, 199, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 372, Short.MAX_VALUE)
                .addComponent(LIdTecnico, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(101, 101, 101)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(BSalir, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(BDiagnosticos, javax.swing.GroupLayout.DEFAULT_SIZE, 116, Short.MAX_VALUE))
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
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(BSalir, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(12, Short.MAX_VALUE))
        );

        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel3.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        jLabel3.setText("Registro de Servicio:");

        jLabel4.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        jLabel4.setText("Hembra:");

        CBHembra.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        CBHembra.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        CBHembra.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                CBHembraActionPerformed(evt);
            }
        });

        jLabel5.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        jLabel5.setText("Tipo de Servicio:");

        CBTservicio.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        CBTservicio.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        CBTservicio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                CBTservicioActionPerformed(evt);
            }
        });

        jLabel6.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        jLabel6.setText("Semental:");

        CBSemental.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        CBSemental.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        CBSemental.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                CBSementalActionPerformed(evt);
            }
        });

        jLabel7.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        jLabel7.setText("Código Pajilla:");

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

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(CBHembra, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(CBTservicio, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(CBSemental, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(FTFechaS)
                    .addComponent(TFPajilla)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 377, Short.MAX_VALUE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6)
                            .addComponent(jLabel7)
                            .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 93, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(BRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(BActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(34, 34, 34)
                        .addComponent(BEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)))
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
                .addComponent(CBHembra, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(CBTservicio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(CBSemental, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel7)
                .addGap(9, 9, 9)
                .addComponent(TFPajilla, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(FTFechaS, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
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

        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        LSemental.setFont(new java.awt.Font("Times New Roman", 1, 11)); // NOI18N
        LSemental.setText("Semental ");

        LImgSemental.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(LImgSemental, javax.swing.GroupLayout.DEFAULT_SIZE, 285, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(LSemental)
                .addGap(120, 120, 120))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(LSemental)
                .addGap(18, 18, 18)
                .addComponent(LImgSemental, javax.swing.GroupLayout.DEFAULT_SIZE, 211, Short.MAX_VALUE)
                .addContainerGap())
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
                .addComponent(LImgHembra, javax.swing.GroupLayout.DEFAULT_SIZE, 285, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(123, 123, 123)
                .addComponent(LHembra, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(LHembra)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(LImgHembra, javax.swing.GroupLayout.DEFAULT_SIZE, 211, Short.MAX_VALUE)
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
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane2)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
    // Al cambiar entre MONTA_NATURAL e INSEMINACION_ARTIFICIAL
    private void CBTservicioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CBTservicioActionPerformed
        String tipo = CBTservicio.getSelectedItem().toString();
        if (tipo.equals("INSEMINACION_ARTIFICIAL")) {
            CBSemental.setEnabled(false);
            CBSemental.setSelectedIndex(-1);
            TFPajilla.setEnabled(true);
            cargarFoto(null, LImgSemental); // Deja vacío el cuadro del semental
        } else {
            CBSemental.setEnabled(true);
            CBSemental.setEnabled(true);
            if (CBSemental.getItemCount() > 0) {
                CBSemental.setSelectedIndex(0);
                cargarFoto(CBSemental.getSelectedItem().toString(), LImgSemental);
            }
            TFPajilla.setText("");
            TFPajilla.setEnabled(false);
        }
    }//GEN-LAST:event_CBTservicioActionPerformed

    private void CBHembraActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CBHembraActionPerformed
        if (CBHembra.getSelectedItem() != null) {
            cargarFoto(CBHembra.getSelectedItem().toString(), LImgHembra);
        }
    }//GEN-LAST:event_CBHembraActionPerformed

    private void CBSementalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CBSementalActionPerformed
        if (CBSemental.getSelectedItem() != null) {
            cargarFoto(CBSemental.getSelectedItem().toString(), LImgSemental);
        }
    }//GEN-LAST:event_CBSementalActionPerformed

    private void TServiciosMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_TServiciosMousePressed
        int ren = TServicios.getSelectedRow();
        if (ren < 0) {
            return;
        }

        String idServicio = TServicios.getValueAt(ren, 0).toString();
        String fechaTexto = TServicios.getValueAt(ren, 1).toString();
        String hembra = TServicios.getValueAt(ren, 2).toString();
        String tipo = TServicios.getValueAt(ren, 3).toString();
        String semOPaj = TServicios.getValueAt(ren, 4) != null ? TServicios.getValueAt(ren, 4).toString() : "";

        CBHembra.setSelectedItem(hembra);
        CBTservicio.setSelectedItem(tipo);

        // Siempre muestra la foto de la hembra de esa fila
        cargarFoto(hembra, LImgHembra);

        if (tipo.equals("MONTA_NATURAL")) {
            CBSemental.setSelectedItem(semOPaj);
            cargarFoto(semOPaj, LImgSemental);
        } else {
            TFPajilla.setText(semOPaj);
            cargarFoto(null, LImgSemental);
        }

        calend.setSelectedDate(LocalDate.parse(fechaTexto));
        TAObservaciones.setText(cnx.buscarDato("servicios", "observaciones", "id_servicio", idServicio));

        BRegistrar.setEnabled(false);
        BActualizar.setEnabled(true);
        BEliminar.setEnabled(true);
        CBHembra.setEnabled(false);
    }//GEN-LAST:event_TServiciosMousePressed

    private void BRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BRegistrarActionPerformed
        String idHembra = obtenerIdAnimal(CBHembra);
        String tipo = CBTservicio.getSelectedItem().toString();
        String idSemental = tipo.equals("MONTA_NATURAL") ? obtenerIdAnimal(CBSemental) : null;
        String pajilla = tipo.equals("INSEMINACION_ARTIFICIAL") ? TFPajilla.getText() : null;

        Object[] res = cnx.ejecutarCRUD("registrar_servicio", new Object[]{
            "I", null, idHembra, idSemental, tipo, pajilla, FTFechaS.getText(), idtecnico, TAObservaciones.getText()
        });

        JOptionPane.showMessageDialog(this, "Estado: " + res[0] + "\nMensaje: " + res[1]);
        if (Integer.parseInt(res[0].toString()) == 1) {
            filtrarPorRancho();
            limpiar();
        }
    }//GEN-LAST:event_BRegistrarActionPerformed

    private void BActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BActualizarActionPerformed
        int ren = TServicios.getSelectedRow();
        if (ren < 0) {
            return;
        }

        String idServicio = TServicios.getValueAt(ren, 0).toString();
        String tipo = CBTservicio.getSelectedItem().toString();
        String idSemental = tipo.equals("MONTA_NATURAL") ? obtenerIdAnimal(CBSemental) : null;
        String pajilla = tipo.equals("INSEMINACION_ARTIFICIAL") ? TFPajilla.getText() : null;

        Object[] res = cnx.ejecutarCRUD("registrar_servicio", new Object[]{
            "U", idServicio, null, idSemental, tipo, pajilla, FTFechaS.getText(), idtecnico, TAObservaciones.getText()
        });

        JOptionPane.showMessageDialog(this, "Estado: " + res[0] + "\nMensaje: " + res[1]);
        if (Integer.parseInt(res[0].toString()) == 1) {
            filtrarPorRancho();
            limpiar();
        }
    }//GEN-LAST:event_BActualizarActionPerformed

    private void BEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BEliminarActionPerformed
        int ren = TServicios.getSelectedRow();
        if (ren < 0) {
            return;
        }

        String idServicio = TServicios.getValueAt(ren, 0).toString();
        Object[] res = cnx.ejecutarCRUD("registrar_servicio", new Object[]{
            "D", idServicio, null, null, null, null, null, null, null
        });

        JOptionPane.showMessageDialog(this, "Estado: " + res[0] + "\nMensaje: " + res[1]);
        if (Integer.parseInt(res[0].toString()) == 1) {
            filtrarPorRancho();
            limpiar();
        }
    }//GEN-LAST:event_BEliminarActionPerformed

    private void BDiagnosticosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BDiagnosticosActionPerformed
        new JFDiagnosticos(idtecnico).setVisible(true);
        this.dispose();
    }//GEN-LAST:event_BDiagnosticosActionPerformed

    private void BSalirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BSalirActionPerformed
        new FAcceso().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_BSalirActionPerformed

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
                new JFReproducciónyServicios(3).setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BActualizar;
    private javax.swing.JButton BDiagnosticos;
    private javax.swing.JButton BEliminar;
    private javax.swing.JButton BRegistrar;
    private javax.swing.JButton BSalir;
    private javax.swing.JComboBox<String> CBHembra;
    private javax.swing.JComboBox<String> CBRancho;
    private javax.swing.JComboBox<String> CBSemental;
    private javax.swing.JComboBox<String> CBTservicio;
    private javax.swing.JFormattedTextField FTFechaS;
    private javax.swing.JLabel LHembra;
    private javax.swing.JLabel LIdTecnico;
    private javax.swing.JLabel LImgHembra;
    private javax.swing.JLabel LImgSemental;
    private javax.swing.JLabel LSemental;
    private javax.swing.JTextArea TAObservaciones;
    private javax.swing.JTextField TFPajilla;
    private javax.swing.JTable TServicios;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    // End of variables declaration//GEN-END:variables
}
