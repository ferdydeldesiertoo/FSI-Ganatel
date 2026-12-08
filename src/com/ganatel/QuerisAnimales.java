package com.ganatel;

public class QuerisAnimales {
    //la variables son static para no crear un objeto de cada texto
    static String columnas = "SELECT id_animal, id_rancho, numero_arete, nombre, raza, "
            + "id_madre, arete_madre, nombre_madre, "
            + "id_padre, arete_padre, nombre_padre "
            + "FROM vista_inventario_ganado ";
    
    static String todos = columnas + "WHERE id_rancho IN (1, 2, 3, 4, 5) "
            + "ORDER BY id_animal, id_rancho "
            + "AND estado_reproductivo <> 'INACTIVO'";
    
    //columnas + "WHERE id_rancho = '%s' ORDER BY id_animal"
    static String por_rancho = columnas + "WHERE id_rancho = '%s' ORDER BY id_animal";
    
    static String por_arete = columnas + "WHERE numero_arete = '%s' ORDER BY id_rancho";
    
    static String ranchos = "SELECT id_rancho FROM ranchos ORDER BY id_rancho";
    
    static String aretes = "SELECT DISTINCT numero_arete FROM vista_inventario_ganado "
            + "ORDER BY numero_arete";
    
    static String aretes_rancho = "SELECT numero_arete FROM vista_inventario_ganado "
            + "WHERE id_rancho = '%s' ORDER BY numero_arete";
}
