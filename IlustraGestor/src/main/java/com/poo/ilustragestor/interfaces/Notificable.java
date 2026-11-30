/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.poo.ilustragestor.interfaces;

/**
 *
 * @author Grogu
 */
public interface Notificable {
    String getCorreo();

    default void notificar(String mensaje) {
        System.out.println("[correo a " + getCorreo() + "] " + mensaje);
    }
}
