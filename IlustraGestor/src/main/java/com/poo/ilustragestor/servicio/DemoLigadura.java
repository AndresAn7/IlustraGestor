/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.poo.ilustragestor.servicio;

import com.poo.ilustragestor.interfaces.Facturable;
import com.poo.ilustragestor.modelo.*;
import java.time.LocalDate;
import java.util.List;
/**
 *
 * @author Grogu
 */
public class DemoLigadura {

    private static String presentar(Persona p) {
        return "presentar(Persona)  -> " + p.obtenerRol();
    }

    private static String presentar(Cliente c) {
        return "presentar(Cliente)  -> " + c.obtenerRol();
    }

    public static void ejecutar() {
        Cliente andrea = new Cliente(10, "Andrea Pérez", "andrea@correo.com", "3001234567");
        ClienteEmpresa nami = new ClienteEmpresa(11, "Studio Nami", "contacto@nami.co", "6055550000", "900123456-7");
        Ilustrador mika = new Ilustrador(1, "Mika Torres", "Anime y chibi", 2);
        LocalDate entrega = LocalDate.now().plusDays(10);
        Encargo retrato = new EncargoRetrato(100, andrea, entrega, "Retrato estilo anime", 50000, 2, true);
        Encargo diseno = new EncargoDisenoPersonaje(101, nami, entrega, "Mascota del estudio", 120000, 4, true);

        System.out.println("== LIGADURA ESTÁTICA (la decide el compilador) ==");
        Cliente comoCliente = nami;
        Persona comoPersona = nami;
        System.out.println("Tipo declarado Cliente, objeto real ClienteEmpresa: " + presentar(comoCliente));
        System.out.println("Tipo declarado Persona, objeto real ClienteEmpresa: " + presentar(comoPersona));
        System.out.println("Sobrecarga por parámetros: calcularPrecio() = " + retrato.calcularPrecio()
                + " | calcularPrecio(0.10) = " + retrato.calcularPrecio(0.10));
        andrea.actualizarDatosContacto("andrea.nuevo@correo.com");
        andrea.actualizarDatosContacto("andrea.nuevo@correo.com", "3109998888");
        System.out.println("actualizarDatosContacto con 1 y con 2 argumentos: elegido al compilar según los parámetros");

        System.out.println("\n== LIGADURA DINÁMICA (la decide la JVM al ejecutar) ==");
        List<Persona> personas = List.of(andrea, nami, mika);
        for (Persona p : personas) {
            System.out.println("Declarada Persona, real " + p.getClass().getSimpleName() + " -> " + p.obtenerRol());
        }
        List<Cliente> clientes = List.of(andrea, nami);
        for (Cliente c : clientes) {
            System.out.println("Declarada Cliente, real " + c.getClass().getSimpleName()
                    + " -> descuento " + c.calcularDescuento());
        }
        List<Facturable> cobrables = List.of(retrato, diseno);
        for (Facturable f : cobrables) {
            System.out.println("Declarada Facturable, real " + f.getClass().getSimpleName()
                    + " -> " + f.resumenFactura());
        }

        System.out.println("\n== Ambas a la vez ==");
        System.out.println("Dentro de presentar(Persona) el método se eligió al compilar, "
                + "pero obtenerRol() se eligió al ejecutar: devolvió el rol de ClienteEmpresa.");
        if (comoPersona instanceof Cliente) {
            Cliente c = (Cliente) comoPersona;
            System.out.println("Con instanceof + cast sí se accede a lo propio de Cliente: "
                    + c.consultarHistorialEncargos().size() + " encargo(s) en su historial");
        }
    }
} 