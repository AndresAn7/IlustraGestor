/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.poo.ilustragestor.interfaces;

/**
 *
 * @author Grogu
 */
public interface Persistible {
    String SEPARADOR = ";";

    String aLinea();
    
    static String limpiar(String texto) {
    if (texto == null) {
        return "";
    }
    return texto.replace(SEPARADOR, ",").replace("\r", " ").replace("\n", " ");
}
}    

