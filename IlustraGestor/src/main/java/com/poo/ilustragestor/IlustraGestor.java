/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.poo.ilustragestor;

import com.poo.ilustragestor.excepciones.EstadoInvalidoException;
import com.poo.ilustragestor.excepciones.FormatoNoPermitidoException;
import com.poo.ilustragestor.excepciones.PersistenciaException;
import com.poo.ilustragestor.interfaces.Facturable;
import com.poo.ilustragestor.interfaces.Notificable;
import com.poo.ilustragestor.interfaces.Persistible;
import com.poo.ilustragestor.modelo.*;
import com.poo.ilustragestor.servicio.DatosCargados;
import com.poo.ilustragestor.servicio.DemoConcurrencia;
import com.poo.ilustragestor.servicio.DemoLigadura;
import com.poo.ilustragestor.servicio.GestorEstudio;
import com.poo.ilustragestor.servicio.RepositorioArchivos;
import com.poo.ilustragestor.vista.MenuConsola;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

/**
 *
 * @author Grogu
 */
public class IlustraGestor {

    public static void main(String[] args) {
    GestorEstudio gestor = new GestorEstudio(new RepositorioArchivos(Path.of("datos", "estudio.csv")));
    new MenuConsola(gestor).iniciar();
}

public static void demostracion() {

        System.out.println("--- 1. Instanciación ---");
        Ilustrador ilustradorVacio = new Ilustrador();
        Ilustrador mika = new Ilustrador(1, "Mika Torres", "Anime y chibi", 2);
        Cliente andrea = new Cliente(10, "Andrea Pérez", "andrea@correo.com", "3001234567");
        ClienteEmpresa nami = new ClienteEmpresa(11, "Studio Nami", "contacto@nami.co", "6055550000", "900123456-7");
        System.out.println(ilustradorVacio);
        System.out.println(mika);

        System.out.println("\n--- 2. Polimorfismo ---");
        List<Persona> personas = new ArrayList<>();
        personas.add(mika);
        personas.add(andrea);
        personas.add(nami);
        for (Persona p : personas) {
            System.out.println(p.descripcion());
        }

        System.out.println("\n--- 3. Sobrecarga ---");
        andrea.actualizarDatosContacto("andrea.nuevo@correo.com");
        andrea.actualizarDatosContacto("andrea.nuevo@correo.com", "3109998888");
        System.out.println(andrea.getCorreo() + " / " + andrea.getTelefono());

        System.out.println("\n--- 4. Encargos ---");
        LocalDate entrega = LocalDate.now().plusDays(10);
        Encargo retrato = new EncargoRetrato(100, andrea, entrega, "Retrato estilo anime", 50000, 2, true);
        Encargo diseno = new EncargoDisenoPersonaje(101, nami, entrega, "Mascota del estudio", 120000, 4, true);
        System.out.println(retrato + " -> $" + retrato.calcularPrecio());
        System.out.println(diseno + " -> $" + diseno.calcularPrecio());
        System.out.println("Retrato con 20% de descuento -> $" + retrato.calcularPrecio(0.20));

        System.out.println("\n--- 5. Flujo y composición ---");
        retrato.asignarIlustrador(mika);
        retrato.cambiarEstado(EstadoEncargo.EN_PROCESO);
        try {
        retrato.subirVersion("boceto.png", "PNG");
         retrato.subirVersion("final.psd");
         retrato.subirVersion("virus.exe");
        } catch (FormatoNoPermitidoException e) {
        System.out.println("Error: " + e.getMessage());
        } finally {
        System.out.println("Versiones subidas al encargo: " + retrato.getIlustraciones().size());
        }
        retrato.marcarVersionFinal(2);
        retrato.cambiarEstado(EstadoEncargo.ENTREGADO);
        for (Ilustracion i : retrato.getIlustraciones()) {
            System.out.println(i);
        }
        System.out.println(retrato);

        System.out.println("\n--- 6. Factura ---");
        Factura factura = new Factura(500);
        factura.agregarEncargo(retrato);
        System.out.println(factura.generarFactura());

        System.out.println("\n--- 7. Restricciones ---");
        try {
            factura.agregarEncargo(diseno);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
        try {
        retrato.cambiarEstado(EstadoEncargo.EN_PROCESO);
        } catch (EstadoInvalidoException e) {
        System.out.println("Error: " + e.getMessage());
        }
        
        System.out.println("\n--- 8. Interfaces y herencia múltiple ---");
        List<Notificable> destinatarios = List.of(andrea, nami);
        for (Notificable n : destinatarios) {
            n.notificar("Su encargo fue entregado.");
        }

        List<Facturable> cobrables = List.of(retrato, diseno);
        for (Facturable f : cobrables) {
            System.out.println(f.resumenFactura());
        }

        List<Persistible> guardables = List.of(andrea, nami, mika, retrato, diseno);
        for (Persistible p : guardables) {
            System.out.println(p.aLinea());
        }
        
        System.out.println("\n--- 9. Archivos ---");
        Path ruta = Path.of("datos", "demo.csv");
        RepositorioArchivos repositorio = new RepositorioArchivos(ruta);
        try {
            repositorio.guardar(guardables);
            System.out.println("Guardados " + guardables.size() + " registros en " + ruta);
            DatosCargados datos = repositorio.cargar();
            System.out.println("Cargados: " + datos.clientes().size() + " clientes, "
                    + datos.ilustradores().size() + " ilustradores, " + datos.encargos().size() + " encargos");
            for (Encargo e : datos.encargos()) {
                System.out.println(e + " | ilustrador: "
                        + (e.getIlustrador() == null ? "ninguno" : e.getIlustrador().getNombre()));
            }
            Files.writeString(Path.of("datos", "corrupto.txt"), "CLIENTE;abc;Fulano\n");
            new RepositorioArchivos(Path.of("datos", "corrupto.txt")).cargar();
        } catch (PersistenciaException | IOException e) {
            System.out.println("Error de archivo: " + e.getMessage());
        }
        
        System.out.println("\n--- 10. Ligadura estática y dinámica ---");
        DemoLigadura.ejecutar();
        
        System.out.println("\n--- 11. Concurrencia: facturación masiva ---");
        DemoConcurrencia.ejecutar();
        
        try {
            andrea.setCorreo("sin-arroba");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
