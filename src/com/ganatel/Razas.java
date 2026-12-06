
package com.ganatel;

import java.sql.Connection;
import java.sql.PreparedStatement;


public class Razas {
   private String id, nombre, diasG;

    public Razas(String id, String nombre, String diasG) {
        this.id = id;
        this.nombre = nombre;
        this.diasG = diasG;
    }

    public Razas() { }

    public int insertar(Connection con) {
        String sql = "INSERT INTO razas (nombre, dias_gestacion) VALUES (?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setInt(2, Integer.parseInt(diasG));
            return ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error al insertar: " + e.getMessage());
            return 0;
        }
    }

    public int actualizar(Connection con) {
        String sql = "UPDATE razas SET nombre = ?, dias_gestacion = ? WHERE id_raza = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setInt(2, Integer.parseInt(diasG));
            ps.setInt(3, Integer.parseInt(id));
            return ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error al actualizar: " + e.getMessage());
            return 0;
        }
    }

    public int borrar(Connection con) {
        String sql = "DELETE FROM razas WHERE id_raza = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(id));
            return ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error al borrar: " + e.getMessage());
            return 0;
        }
    }
}
