/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.poo.ilustragestor.servicio;

import com.poo.ilustragestor.modelo.Cliente;
import com.poo.ilustragestor.modelo.Encargo;
import com.poo.ilustragestor.modelo.Ilustrador;
import java.util.List;

/**
 *
 * @author Grogu
 */
public class DatosCargados {

    private final List<Cliente> clientes;
    private final List<Ilustrador> ilustradores;
    private final List<Encargo> encargos;

    public DatosCargados(List<Cliente> clientes, List<Ilustrador> ilustradores, List<Encargo> encargos) {
        this.clientes = clientes;
        this.ilustradores = ilustradores;
        this.encargos = encargos;
    }

    public List<Cliente> clientes() {
        return clientes;
    }

    public List<Ilustrador> ilustradores() {
        return ilustradores;
    }

    public List<Encargo> encargos() {
        return encargos;
    }
}