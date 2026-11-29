/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.poo.ilustragestor.excepciones;

import java.util.List;

/**
 *
 * @author Grogu
 */
public class FormatoNoPermitidoException extends Exception {

    private final String formato;

    public FormatoNoPermitidoException(String formato, List<String> permitidos) {
        super("Formato no permitido: " + formato + ". Permitidos: " + permitidos);
        this.formato = formato;
    }

    public String getFormato() {
        return formato;
    }
}