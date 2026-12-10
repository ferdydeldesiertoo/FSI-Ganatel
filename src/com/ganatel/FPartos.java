/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.ganatel;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

import raven.datetime.DatePicker;

/**
 *
 * @author ferdy
 */
public class FPartos extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FPartos.class.getName());
    private Conexion2 cnx;
    private DatePicker datePicker;
    private int idRanchoActual;
    private int idVeterinarioActual = 4;
    private ImageIcon fotoCriaSeleccionada = null;
    private int idPartoSeleccionado = 0;
    private int idCriaSeleccionada = 0;
    private int idAnimalCria = 0;
    private JComponent[] camposValidar;

    /**
     * Creates new form FPartos
     */
    public FPartos(int idVeterinarioActual) {
        initComponents();
        setLocationRelativeTo(null);
        Conexion2.aplicarIconoApp(this);
        setTitle("Gestión de Partos");
        this.idVeterinarioActual = idVeterinarioActual;
        
        camposValidar = new JComponent[]{
                comboBoxHembra,
                formattedFecha,
                comboBoxTipo,
                comboBoxSexo,
                comboBoxEstado,
                textFieldPeso,
                textFieldArete
        };

        cnx = new Conexion2();
        if (cnx.conectar("localhost", "ganatel", "root", "") == 1) {
            cargarRanchosUsuario();
            cargarTablaPartos();
            cargarEstadisticasRancho();
        } else {
            JOptionPane.showMessageDialog(this, "Error al conectar con la BD");
            System.exit(0);
        }

        cargarServiciosPendientes();
        configurarCalendario();
        configurarTabla();
    }

    private void configurarCalendario() {
        datePicker = new DatePicker();
        datePicker.setColor(new Color(30, 77, 43));
        datePicker.setForeground(Color.WHITE);
        datePicker.setCloseAfterSelected(true);
        datePicker.setDateFormat("yyyy-MM-dd");
        datePicker.setDateSelectionAble(date -> !date.isAfter(LocalDate.now()));
        datePicker.setEditor(formattedFecha);
        datePicker.setSelectedDate(LocalDate.now());
    }

    private void configurarTabla() {
        tableCrias.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tableCrias.setRowSelectionAllowed(true);
        tableCrias.setColumnSelectionAllowed(false);

        jScrollPane1.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                limpiarCampos();
                buttonParto.setText("Registrar Parto");
            }
        });
    }

    private void cargarServiciosPendientes() {
        comboBoxHembra.removeAllItems();
        String sql = "SELECT CONCAT(s.id_servicio, ' - ', a.numero_arete, ' (', a.nombre, ')') "
                + "FROM servicios s "
                + "JOIN animales a ON s.id_hembra = a.id_animal "
                + "WHERE a.id_rancho = " + idRanchoActual + " "
                + "AND a.estado_reproductivo IN ('GESTANTE', 'SERVIDA')";

        cnx.seleccionar(sql, comboBoxHembra);
    }

    private void cargarRanchosUsuario() {
        comboBoxRancho.removeAllItems();
        String sql = "SELECT CONCAT(r.id_rancho, ' - ', r.nombre) "
                + "FROM ranchos r "
                + "JOIN usuario_rancho ur ON r.id_rancho = ur.id_rancho "
                + "WHERE ur.id_usuario = " + idVeterinarioActual + " "
                + "AND r.activo = 1";

        cnx.seleccionar(sql, comboBoxRancho);

        if (comboBoxRancho.getItemCount() > 0) {
            String seleccionado = comboBoxRancho.getSelectedItem().toString();
            idRanchoActual = Integer.parseInt(seleccionado.split(" - ")[0]);
        }
    }

    private void cargarTablaPartos() {
        String sql = "SELECT id_parto AS 'ID Parto', id_cria AS 'ID Cría', id_animal_cria AS 'ID Animal', fecha_parto AS 'Fecha', "
                + "arete_madre AS 'Madre', tipo_parto AS 'Tipo', sexo_cria AS 'Sexo Cría', "
                + "peso_nacer AS 'Peso (kg)', estado_nacimiento AS 'Estado', veterinario AS 'Veterinario' "
                + "FROM historial_partos_crias "
                + "WHERE id_rancho = " + idRanchoActual + " ORDER BY fecha_parto DESC";

        cnx.entablar(sql, tableCrias);
    }

    private void cargarFotosFamilia(int idMadre, int idPadre, int idCria) {
        labelFotoMadre.setIcon(null);
        labelFotoMadre.setText("Sin foto Madre");
        labelFotoPadre.setIcon(null);
        labelFotoPadre.setText(idPadre == 0 ? "Inseminación" : "Sin foto Padre");
        labelFotoCria.setIcon(null);
        labelFotoCria.setText("Sin foto Cría");

        String sql = "SELECT id_animal, foto FROM animales WHERE id_animal IN (" + idMadre + ", " + idPadre + ", " + idCria + ")";

        try (Statement st = cnx.getCon().createStatement(); ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id_animal");
                byte[] bytes = rs.getBytes("foto");
                if (bytes == null || bytes.length == 0) {
                    continue;
                }

                ImageIcon escalada = new ImageIcon(
                        Conexion2.escalarImagen(new ImageIcon(bytes).getImage(), 146, 114)
                );

                if (id == idMadre) {
                    labelFotoMadre.setText("");
                    labelFotoMadre.setIcon(escalada);
                } else if (id == idPadre) {
                    labelFotoPadre.setText("");
                    labelFotoPadre.setIcon(escalada);
                } else if (id == idCria) {
                    labelFotoCria.setText("");
                    labelFotoCria.setIcon(escalada);
                }
            }
        } catch (Exception e) {
            System.out.println("Error al cargar fotos: " + e.getMessage());
        }
    }
    
    private void cargarEstadisticasRancho() {
        String sql = "SELECT estado_nacimiento, COUNT(*) AS total, ROUND(AVG(peso_nacer), 2) AS peso_promedio "
                   + "FROM historial_partos_crias "
                   + "WHERE id_rancho = " + idRanchoActual + " "
                   + "GROUP BY estado_nacimiento";

        ArrayList<ArrayList<String>> datos = cnx.consultar(sql);

        int vivas = 0;
        int muertas = 0;
        double sumaPesos = 0.0;

        for (int i = 1; i < datos.size(); i++) {
            String estado = datos.get(i).get(0);
            int cantidad = Integer.parseInt(datos.get(i).get(1));
            double promedio = Double.parseDouble(datos.get(i).get(2));

            if ("VIVA".equals(estado)) {
                vivas = cantidad;
            } else if ("MUERTA".equals(estado)) {
                muertas = cantidad;
            }
            sumaPesos += (cantidad * promedio);
        }

        int total = vivas + muertas;
        double promedioGeneral = (total > 0) ? (sumaPesos / total) : 0.0;
        String sentenciaViva = vivas == 1 ? " Viva" : " Vivas";
        String sentenciaMuerta = muertas == 1 ? " Muerta" : " Muertas";

        labelTotalCrias.setText(String.valueOf(total));
        labelVivasMuertas.setText(vivas + sentenciaViva + " / " + muertas + sentenciaMuerta);
        labelPesoPromedio.setText(String.format("%.2f kg", promedioGeneral));
    }

    private int registrarParto() {
        try {
            String itemServicio = comboBoxHembra.getSelectedItem().toString();
            int idServicio = Integer.parseInt(itemServicio.split(" - ")[0]);

            LocalDate fechaParto = datePicker.getSelectedDate();
            String tipoParto = comboBoxTipo.getSelectedItem().toString();
            String observaciones = textAreaObservaciones.getText().trim();
            String sexoCria = comboBoxSexo.getSelectedItem().toString();
            double pesoNacer = Double.parseDouble(textFieldPeso.getText().trim());
            String nombreCria = textFieldNombre.getText().trim();
            String estadoNac = comboBoxEstado.getSelectedItem().toString();
            String areteCria = textFieldArete.getText().trim();

            byte[] bytesFoto = null;
            if (fotoCriaSeleccionada != null) {
                bytesFoto = cnx.imagenABytes(fotoCriaSeleccionada);
            }

            Object[] parametros = {
                    "I",
                    0, //id autoincremental
                    idServicio,
                    fechaParto,
                    tipoParto,
                    idVeterinarioActual,
                    observaciones,
                    sexoCria,
                    pesoNacer,
                    estadoNac,
                    areteCria,
                    nombreCria,
                    bytesFoto
            };

            Object[] resultado = cnx.ejecutarCRUD("gestionar_parto", parametros);
            int estado = (int) resultado[0];
            String mensaje = (String) resultado[1];

            if (estado == 0) {
                JOptionPane.showMessageDialog(this, mensaje);
            }

            return estado;

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El peso debe ser un número válido (ej. 34.5).");
        }

        return 0;
    }

    private int actualizarParto() {
        Object[] parametros = {
                "U", idPartoSeleccionado, 0, datePicker.getSelectedDate(),
                comboBoxTipo.getSelectedItem().toString(), 0,
                textAreaObservaciones.getText().trim(), comboBoxSexo.getSelectedItem().toString(),
                Double.parseDouble(textFieldPeso.getText().trim()), null, null, null, null
        };
        Object[] resultado = cnx.ejecutarCRUD("gestionar_parto", parametros);
        int estado = (int) resultado[0];
        String mensaje = (String) resultado[1];

        if (estado == 0) {
            JOptionPane.showMessageDialog(this, mensaje);
        }

        return estado;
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
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        comboBoxHembra = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        formattedFecha = new javax.swing.JFormattedTextField();
        jLabel7 = new javax.swing.JLabel();
        comboBoxTipo = new javax.swing.JComboBox<>();
        jLabel8 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        textAreaObservaciones = new javax.swing.JTextArea();
        jPanel3 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        comboBoxSexo = new javax.swing.JComboBox<>();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        comboBoxEstado = new javax.swing.JComboBox<>();
        textFieldPeso = new javax.swing.JTextField();
        textFieldArete = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        textFieldNombre = new javax.swing.JTextField();
        labelFoto = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tableCrias = new javax.swing.JTable();
        labelFotoPadre = new javax.swing.JLabel();
        labelFotoMadre = new javax.swing.JLabel();
        labelFotoCria = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        comboBoxRancho = new javax.swing.JComboBox<>();
        buttonParto = new javax.swing.JButton();
        buttonEliminarParto = new javax.swing.JButton();
        panelTarjetaTotal = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        labelTotalCrias = new javax.swing.JLabel();
        panelTarjetaTotal1 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        labelVivasMuertas = new javax.swing.JLabel();
        panelTarjetaTotal2 = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        labelPesoPromedio = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel4.setText("Registro de Parto");

        jLabel5.setText("Servicio / Hembra");

        jLabel6.setText("Fecha");

        jLabel7.setText("Tipo de Parto");

        comboBoxTipo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "NORMAL", "ASISTIDO", "CESAREA" }));

        jLabel8.setText("Observaciones");

        textAreaObservaciones.setColumns(20);
        textAreaObservaciones.setRows(5);
        jScrollPane2.setViewportView(textAreaObservaciones);

        jLabel9.setText("Datos de la Cría");

        jLabel10.setText("Sexo");

        comboBoxSexo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "HEMBRA", "MACHO" }));

        jLabel11.setText("Estado Nacimiento");

        jLabel12.setText("Peso (kg)");

        jLabel13.setText("Arete Cría");

        comboBoxEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "VIVA", "MUERTA" }));
        comboBoxEstado.addActionListener(this::comboBoxEstadoActionPerformed);

        jLabel14.setText("Nombre Cría");

        labelFoto.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelFoto.setText("Foto");
        labelFoto.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        labelFoto.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        labelFoto.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                labelFotoMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(140, 140, 140)
                        .addComponent(jLabel9))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(15, 15, 15)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel11)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(comboBoxEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel10)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(comboBoxSexo, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel12)
                                .addGap(18, 18, 18)
                                .addComponent(textFieldPeso, javax.swing.GroupLayout.PREFERRED_SIZE, 197, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel13)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(textFieldArete, javax.swing.GroupLayout.PREFERRED_SIZE, 197, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel14)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addGap(6, 6, 6)
                                        .addComponent(labelFoto, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(textFieldNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 197, javax.swing.GroupLayout.PREFERRED_SIZE))))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel9)
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel10)
                    .addComponent(comboBoxSexo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(comboBoxEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel12)
                    .addComponent(textFieldPeso, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(25, 25, 25)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel13)
                    .addComponent(textFieldArete, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel14)
                    .addComponent(textFieldNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(labelFoto, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(140, 140, 140)
                                .addComponent(jLabel4))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(15, 15, 15)
                                .addComponent(jLabel8)
                                .addGap(18, 18, 18)
                                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 214, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(24, 24, 24)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel6)
                                        .addGap(18, 18, 18)
                                        .addComponent(formattedFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel5)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(comboBoxHembra, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel7)
                                        .addGap(18, 18, 18)
                                        .addComponent(comboBoxTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 188, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                        .addGap(0, 36, Short.MAX_VALUE))
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel5)
                    .addComponent(comboBoxHembra, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(formattedFecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(comboBoxTipo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(jLabel8))
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        tableCrias.setModel(new javax.swing.table.DefaultTableModel(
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
        tableCrias.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tableCriasMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tableCrias);

        labelFotoPadre.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelFotoPadre.setText("Foto Padre");
        labelFotoPadre.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));

        labelFotoMadre.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelFotoMadre.setText("Foto Madre");
        labelFotoMadre.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));

        labelFotoCria.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelFotoCria.setText("Foto Cria");
        labelFotoCria.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(labelFotoMadre, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(labelFotoPadre, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(35, 35, 35)
                        .addComponent(labelFotoCria, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 533, Short.MAX_VALUE))
                .addGap(14, 14, 14))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(labelFotoPadre, javax.swing.GroupLayout.PREFERRED_SIZE, 114, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(labelFotoCria, javax.swing.GroupLayout.PREFERRED_SIZE, 114, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(labelFotoMadre, javax.swing.GroupLayout.PREFERRED_SIZE, 114, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 373, Short.MAX_VALUE)
                .addGap(18, 18, 18))
        );

        jLabel15.setText("Rancho");

        comboBoxRancho.addActionListener(this::comboBoxRanchoActionPerformed);

        buttonParto.setText("Registrar Parto");
        buttonParto.addActionListener(this::buttonPartoActionPerformed);

        buttonEliminarParto.setText("Eliminar Parto");
        buttonEliminarParto.addActionListener(this::buttonEliminarPartoActionPerformed);

        panelTarjetaTotal.setPreferredSize(new java.awt.Dimension(146, 100));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Total Crías");

        labelTotalCrias.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        labelTotalCrias.setForeground(new java.awt.Color(27, 45, 149));
        labelTotalCrias.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        javax.swing.GroupLayout panelTarjetaTotalLayout = new javax.swing.GroupLayout(panelTarjetaTotal);
        panelTarjetaTotal.setLayout(panelTarjetaTotalLayout);
        panelTarjetaTotalLayout.setHorizontalGroup(
            panelTarjetaTotalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(labelTotalCrias, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 146, Short.MAX_VALUE)
        );
        panelTarjetaTotalLayout.setVerticalGroup(
            panelTarjetaTotalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTarjetaTotalLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addComponent(labelTotalCrias, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(25, Short.MAX_VALUE))
        );

        panelTarjetaTotal1.setPreferredSize(new java.awt.Dimension(146, 100));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("Vivas / Muertas");

        labelVivasMuertas.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        labelVivasMuertas.setForeground(new java.awt.Color(27, 45, 149));
        labelVivasMuertas.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        javax.swing.GroupLayout panelTarjetaTotal1Layout = new javax.swing.GroupLayout(panelTarjetaTotal1);
        panelTarjetaTotal1.setLayout(panelTarjetaTotal1Layout);
        panelTarjetaTotal1Layout.setHorizontalGroup(
            panelTarjetaTotal1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(labelVivasMuertas, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 146, Short.MAX_VALUE)
        );
        panelTarjetaTotal1Layout.setVerticalGroup(
            panelTarjetaTotal1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTarjetaTotal1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addGap(18, 18, 18)
                .addComponent(labelVivasMuertas, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(25, Short.MAX_VALUE))
        );

        panelTarjetaTotal2.setPreferredSize(new java.awt.Dimension(146, 100));

        jLabel17.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel17.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel17.setText("Peso Promedio");

        labelPesoPromedio.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        labelPesoPromedio.setForeground(new java.awt.Color(27, 45, 149));
        labelPesoPromedio.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        javax.swing.GroupLayout panelTarjetaTotal2Layout = new javax.swing.GroupLayout(panelTarjetaTotal2);
        panelTarjetaTotal2.setLayout(panelTarjetaTotal2Layout);
        panelTarjetaTotal2Layout.setHorizontalGroup(
            panelTarjetaTotal2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(labelPesoPromedio, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jLabel17, javax.swing.GroupLayout.DEFAULT_SIZE, 146, Short.MAX_VALUE)
        );
        panelTarjetaTotal2Layout.setVerticalGroup(
            panelTarjetaTotal2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTarjetaTotal2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel17)
                .addGap(18, 18, 18)
                .addComponent(labelPesoPromedio, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(25, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(21, 21, 21)
                                .addComponent(jLabel15)
                                .addGap(18, 18, 18)
                                .addComponent(comboBoxRancho, javax.swing.GroupLayout.PREFERRED_SIZE, 215, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addComponent(panelTarjetaTotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(panelTarjetaTotal1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(40, 40, 40)
                                .addComponent(panelTarjetaTotal2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(16, 16, 16))))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(26, 26, 26)
                        .addComponent(buttonParto)
                        .addGap(110, 110, 110)
                        .addComponent(buttonEliminarParto)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel15)
                            .addComponent(comboBoxRancho, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(14, 14, 14)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(panelTarjetaTotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(panelTarjetaTotal1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addComponent(panelTarjetaTotal2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(buttonParto)
                    .addComponent(buttonEliminarParto))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void comboBoxRanchoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comboBoxRanchoActionPerformed
        if (comboBoxRancho.getSelectedItem() != null) {
            String seleccionado = comboBoxRancho.getSelectedItem().toString();
            idRanchoActual = Integer.parseInt(seleccionado.split(" - ")[0]);

            cargarServiciosPendientes();
            cargarTablaPartos();
            cargarEstadisticasRancho();
            limpiarCampos();
        }
    }//GEN-LAST:event_comboBoxRanchoActionPerformed

    private void buttonPartoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonPartoActionPerformed
        if (!validarCampos()) return;

        if (buttonParto.getText().equals("Registrar Parto")) {
            if (registrarParto() == 1) {
                limpiarCampos();
                cargarServiciosPendientes();
                cargarTablaPartos();
            }
        } else if (buttonParto.getText().equals("Actualizar Parto")) {
            if (actualizarParto() == 1) {
                limpiarCampos();
                cargarTablaPartos();
                buttonParto.setText("Registrar Parto");
            }
        }

        cargarEstadisticasRancho();
    }//GEN-LAST:event_buttonPartoActionPerformed

    private void labelFotoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_labelFotoMouseClicked
        if(comboBoxEstado.getSelectedItem().toString().equals("MUERTA") || !labelFoto.isEnabled()) return;
        seleccionarFotoCria();
    }//GEN-LAST:event_labelFotoMouseClicked

    private void comboBoxEstadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comboBoxEstadoActionPerformed
        if (comboBoxEstado.getSelectedItem() == null) return;

        boolean estaViva = comboBoxEstado.getSelectedItem().toString().equals("VIVA");
        textFieldArete.setEnabled(estaViva);
        textFieldNombre.setEnabled(estaViva);
        labelFoto.setEnabled(estaViva);
        if (!estaViva) {
            textFieldArete.setText("");
            textFieldNombre.setText("");
            labelFoto.setIcon(null);
            labelFoto.setText("Sin foto (no aplica)");
            textFieldArete.putClientProperty("JComponent.outline", null);
            textFieldArete.setToolTipText(null);
        }
        else {
            labelFoto.setText("Foto");
        }

    }//GEN-LAST:event_comboBoxEstadoActionPerformed

    private void buttonEliminarPartoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonEliminarPartoActionPerformed
        if (idPartoSeleccionado == 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un parto de la tabla para eliminar.");
            return;
        }

        int resp = JOptionPane.showConfirmDialog(this,
                "¿Eliminar el parto #" + idPartoSeleccionado + "?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);

        if (resp == JOptionPane.YES_OPTION) {
            Object[] parametros = {
                    "D", idPartoSeleccionado, 0, null, null, 0, null, null, 0, null, null, null, null
            };

            Object[] resultado = cnx.ejecutarCRUD("gestionar_parto", parametros);
            int estado = (int) resultado[0];
            String mensaje = (String) resultado[1];

            JOptionPane.showMessageDialog(this, mensaje);

            if (estado == 1) {
                idPartoSeleccionado = 0;
                idCriaSeleccionada = 0;
                idAnimalCria = 0;
                cargarServiciosPendientes();
                limpiarCampos();
                cargarTablaPartos();
                cargarEstadisticasRancho();
                buttonParto.setText("Registrar Parto");
            }
        }
    }//GEN-LAST:event_buttonEliminarPartoActionPerformed

    private void tableCriasMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tableCriasMouseClicked
        int fila = tableCrias.getSelectedRow();

        if (fila < 0) {
            limpiarCampos();
            buttonParto.setText("Registrar Parto");
            return;
        }

        for (JComponent c : camposValidar) {
            c.putClientProperty("JComponent.outline", null);
            c.setToolTipText(null);
        }

        buttonParto.setText("Actualizar Parto");
        idPartoSeleccionado = Integer.parseInt(tableCrias.getValueAt(fila, 0).toString());
        idCriaSeleccionada = Integer.parseInt(tableCrias.getValueAt(fila, 1).toString());
        Object objIdAnimal = tableCrias.getValueAt(fila, 2);
        idAnimalCria = (objIdAnimal != null) ? Integer.parseInt(objIdAnimal.toString()) : 0;
        String fecha = tableCrias.getValueAt(fila, 3).toString();
        String tipo = tableCrias.getValueAt(fila, 5).toString();
        String sexo = tableCrias.getValueAt(fila, 6).toString();
        String peso = tableCrias.getValueAt(fila, 7).toString();
        String estado = tableCrias.getValueAt(fila, 8).toString();

        datePicker.setSelectedDate(LocalDate.parse(fecha));
        comboBoxTipo.setSelectedItem(tipo);
        comboBoxSexo.setSelectedItem(sexo);
        textFieldPeso.setText(peso);
        comboBoxEstado.setSelectedItem(estado);
        comboBoxEstado.setEnabled(false);
        labelFoto.setIcon(null);

        int idMadre = 0;
        int idPadre = 0;
        ArrayList<ArrayList<String>> datosVista = cnx.consultar(
                "SELECT observaciones, id_madre, id_padre FROM historial_partos_crias WHERE id_cria = " + idCriaSeleccionada
        );
        if (datosVista.size() > 1) {
            ArrayList<String> reg = datosVista.get(1);
            textAreaObservaciones.setText(reg.get(0) != null ? reg.get(0) : "");
            idMadre = Integer.parseInt(reg.get(1));
            idPadre = (reg.get(2) != null) ? Integer.parseInt(reg.get(2)) : 0;
        }

        if (idAnimalCria != 0) {
            ArrayList<ArrayList<String>> datosCria = cnx.consultar("SELECT numero_arete, nombre FROM animales WHERE id_animal = " + idAnimalCria);
            if (datosCria.size() > 1) {
                textFieldArete.setText(datosCria.get(1).get(0));
                textFieldNombre.setText(datosCria.get(1).get(1));
            }
        } else {
            textFieldArete.setText("");
            textFieldNombre.setText("");
        }

        setCamposInventarioHabilitados(false);
        cargarFotosFamilia(idMadre, idPadre, idAnimalCria);

    }//GEN-LAST:event_tableCriasMouseClicked

    private void seleccionarFotoCria() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Imágenes (JPG, PNG)", "jpg", "jpeg", "png"));

        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = fc.getSelectedFile().getAbsolutePath();
            ImageIcon original = new ImageIcon(ruta);
            fotoCriaSeleccionada = new ImageIcon(Conexion2.escalarImagen(original.getImage(), 150, 150));
            labelFoto.setText("");
            labelFoto.setIcon(fotoCriaSeleccionada);
        }
    }

    private void limpiarCampos() {
        tableCrias.clearSelection();
        idPartoSeleccionado = 0;
        idCriaSeleccionada = 0;
        idAnimalCria = 0;
        setCamposInventarioHabilitados(true);

        datePicker.setSelectedDate(LocalDate.now());
        comboBoxTipo.setSelectedIndex(0);
        comboBoxSexo.setSelectedIndex(0);
        comboBoxEstado.setSelectedIndex(0);
        comboBoxEstado.setEnabled(true);
        textAreaObservaciones.setText("");
        textFieldPeso.setText("");
        textFieldArete.setText("");
        textFieldNombre.setText("");
        fotoCriaSeleccionada = null;
        labelFoto.setIcon(null);
        labelFoto.setText("Foto");
        labelFotoMadre.setIcon(null);
        labelFotoMadre.setText("Madre");
        labelFotoPadre.setIcon(null);
        labelFotoPadre.setText("Padre");
        labelFotoCria.setIcon(null);
        labelFotoCria.setText("Cría");

        for (JComponent c : camposValidar) {
            c.putClientProperty("JComponent.outline", null);
            c.setToolTipText(null);
        }
    }

    private void setCamposInventarioHabilitados(boolean habilitar) {
        comboBoxHembra.setEnabled(habilitar);
        comboBoxEstado.setEnabled(habilitar);
        textFieldArete.setEnabled(habilitar);
        textFieldNombre.setEnabled(habilitar);
        labelFoto.setEnabled(habilitar);
    }

    public boolean validarCampos() {
        boolean esValido = true;

        for (JComponent component : camposValidar) {
            boolean esCampoValido = true;
            String errorMessage = "";

            // Si está deshabilitado limpiar y saltar
            if (!component.isEnabled()) {
                component.putClientProperty("JComponent.outline", null);
                component.setToolTipText(null);
                continue;
            }

            if (component instanceof JTextField textField) {
                String text = textField.getText().trim();

                if (component == formattedFecha) {
                    if (datePicker.getSelectedDate() == null || text.isEmpty()) {
                        esCampoValido = false;
                        errorMessage = "Seleccione una fecha válida en el calendario";
                    }
                } else if (text.isEmpty()) {
                    esCampoValido = false;
                    errorMessage = "Este campo es obligatorio";
                } else if (component == textFieldPeso) {
                    try {
                        double peso = Double.parseDouble(text);
                        if (peso <= 0 || peso > 100) {
                            esCampoValido = false;
                            errorMessage = "El peso debe ser mayor a 0 y menor a 100 kg";
                        }
                    } catch (NumberFormatException e) {
                        esCampoValido = false;
                        errorMessage = "Ingrese un número válido (ej. 34.5)";
                    }
                }
            } else if (component instanceof JComboBox<?> comboBox) {
                if (comboBox.getSelectedItem() == null) {
                    esCampoValido = false;
                    errorMessage = "Seleccione una opción";
                }
            }

            if (esCampoValido) {
                component.putClientProperty("JComponent.outline", null);
                component.setToolTipText(null);
            } else {
                component.putClientProperty("JComponent.outline", "error");
                component.setToolTipText(errorMessage);
                esValido = false;
            }
        }
        return esValido;
    }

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
        } catch (Exception ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new FPartos(4).setVisible(true)); //dato hardcodeado solo de prueba
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton buttonEliminarParto;
    private javax.swing.JButton buttonParto;
    private javax.swing.JComboBox<String> comboBoxEstado;
    private javax.swing.JComboBox<String> comboBoxHembra;
    private javax.swing.JComboBox<String> comboBoxRancho;
    private javax.swing.JComboBox<String> comboBoxSexo;
    private javax.swing.JComboBox<String> comboBoxTipo;
    private javax.swing.JFormattedTextField formattedFecha;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel labelFoto;
    private javax.swing.JLabel labelFotoCria;
    private javax.swing.JLabel labelFotoMadre;
    private javax.swing.JLabel labelFotoPadre;
    private javax.swing.JLabel labelPesoPromedio;
    private javax.swing.JLabel labelTotalCrias;
    private javax.swing.JLabel labelVivasMuertas;
    private javax.swing.JPanel panelTarjetaTotal;
    private javax.swing.JPanel panelTarjetaTotal1;
    private javax.swing.JPanel panelTarjetaTotal2;
    private javax.swing.JTable tableCrias;
    private javax.swing.JTextArea textAreaObservaciones;
    private javax.swing.JTextField textFieldArete;
    private javax.swing.JTextField textFieldNombre;
    private javax.swing.JTextField textFieldPeso;
    // End of variables declaration//GEN-END:variables
}
