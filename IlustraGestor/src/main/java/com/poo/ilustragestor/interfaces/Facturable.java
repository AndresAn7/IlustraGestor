/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.poo.ilustragestor.interfaces;

/**
 *
 * @author Grogu
 */
public interface Facturable {
    double calcularPrecio();
    String getTipo();

    default String resumenFactura() {
        return getTipo() + " - $" + String.format("%,.0f", calcularPrecio());
    }
}