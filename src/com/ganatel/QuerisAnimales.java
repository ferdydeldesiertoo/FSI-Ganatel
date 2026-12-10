package com.ganatel;

public class QuerisAnimales {
    //la variables son static para no crear un objeto de cada texto
    static String columnas = "SELECT id_animal, id_rancho, numero_arete, nombre, raza, "
            + "id_madre, arete_madre, nombre_madre, "
            + "id_padre, arete_padre, nombre_padre "
            + "FROM vista_inventario_ganado ";
    
    static String todos = columnas + "WHERE id_rancho IN (%s) "
            + "ORDER BY id_rancho, id_animal";
    
    static String ranchos_usuario = "SELECT GROUP_CONCAT(id_rancho) FROM ("
        + "SELECT id_rancho FROM usuario_rancho WHERE id_usuario = %s "
        + "UNION SELECT id_rancho FROM ranchos WHERE id_propietario = %s) AS permitidos";
    
    //columnas + "WHERE id_rancho = '%s' ORDER BY id_animal"
    static String por_rancho = columnas + "WHERE id_rancho = '%s' ORDER BY id_animal";
    
    static String por_arete = columnas + "WHERE numero_arete = '%s' AND id_rancho IN (%s) ORDER BY id_rancho";
    
    static String ranchos = "SELECT CONCAT(id_rancho, '-', nombre) FROM ranchos WHERE id_rancho IN (%s) ORDER BY id_rancho";
    
    static String aretes = "SELECT DISTINCT numero_arete FROM vista_inventario_ganado "
            + "WHERE id_rancho IN (%s) ORDER BY numero_arete";
    
    static String aretes_rancho = "SELECT numero_arete FROM vista_inventario_ganado "
            + "WHERE id_rancho = '%s' ORDER BY numero_arete";
}
