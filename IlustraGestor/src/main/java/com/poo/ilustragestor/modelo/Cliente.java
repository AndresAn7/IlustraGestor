/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.poo.ilustragestor.modelo;

import com.poo.ilustragestor.interfaces.Notificable;
import com.poo.ilustragestor.interfaces.Persistible;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 *
 * @author Grogu
 */
public class Cliente extends Persona implements Notificable, Persistible {
    
    private String correo;
    private String telefono;
    private final List<Encargo> encargos = new ArrayList<>();
    
    public Cliente() {
        super();
        this.correo = "sin-correo@ejemplo.com";
        this.telefono = "";
    }

    public Cliente(int id, String nombre, String correo, String telefono) {
        super(id, nombre);
        setCorreo(correo);
        this.telefono = telefono;
    }

    @Override
    public String obtenerRol() {
        return "Cliente";
    }

    public double calcularDescuento() {
        return 0.0;
    }

    public void actualizarDatosContacto(String correo) {
        setCorreo(correo);
    }

    public void actualizarDatosContacto(String correo, String telefono) {
        setCorreo(correo);
        this.telefono = telefono;
    }

    void agregarEncargo(Encargo encargo) {
        if (!encargos.contains(encargo)) {
            encargos.add(encargo);
        }
    }

    public List<Encargo> consultarHistorialEncargos() {
        return Collections.unmodifiableList(encargos);
    }

    @Override
    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || !correo.contains("@")) {
            throw new IllegalArgumentException("Correo electrónico no válido: " + correo);
        }
        this.correo = correo;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    @Override
    public String aLinea() {
        return String.join(SEPARADOR,
            "CLIENTE",
            String.valueOf(getId()),
            Persistible.limpiar(getNombre()),
            correo,
            Persistible.limpiar(telefono));
}
}
