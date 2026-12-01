/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.poo.ilustragestor.vista;

import com.poo.ilustragestor.IlustraGestor;
import com.poo.ilustragestor.excepciones.EstadoInvalidoException;
import com.poo.ilustragestor.excepciones.FormatoNoPermitidoException;
import com.poo.ilustragestor.excepciones.PersistenciaException;
import com.poo.ilustragestor.modelo.*;
import com.poo.ilustragestor.servicio.GestorEstudio;
import java.time.LocalDate;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.List;
/**
 *
 * @author Grogu
 */
public class MenuConsola {

    private final GestorEstudio gestor;
    private final Scanner entrada = new Scanner(System.in);

    public MenuConsola(GestorEstudio gestor) {
        this.gestor = gestor;
    }

    public void iniciar() {
        try {
            gestor.cargar();
            System.out.println("Datos cargados: " + gestor.getClientes().size() + " clientes, "
                    + gestor.getIlustradores().size() + " ilustradores, " + gestor.getEncargos().size() + " encargos.");
        } catch (PersistenciaException e) {
            System.out.println("No se pudieron cargar los datos: " + e.getMessage());
        }

        int opcion = -1;
        try {
            while (opcion != 0) {
                mostrarMenu();
                try {
                    opcion = Integer.parseInt(entrada.nextLine().trim());
                    ejecutarOpcion(opcion);
                } catch (NumberFormatException e) {
                    System.out.println("Error: debes escribir un número válido.");
                } catch (EstadoInvalidoException | IllegalArgumentException e) {
                    System.out.println("No se pudo completar la operación: " + e.getMessage());
                } catch (FormatoNoPermitidoException e) {
                    System.out.println("Archivo rechazado: " + e.getMessage());
                } catch (PersistenciaException e) {
                    System.out.println("Error de archivo: " + e.getMessage());
                } 
                 catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println("La operación fue interrumpida.");
                }
                catch (NoSuchElementException e) {
                    opcion = 0;
                }
            }
        } finally {
            guardarAlSalir();
        }
    }

    private void mostrarMenu() {
        System.out.println("\n===== ILUSTRAGESTOR =====");
        System.out.println(" CLIENTES");
        System.out.println("  1. Registrar cliente");
        System.out.println("  2. Listar clientes");
        System.out.println("  3. Modificar contacto de un cliente");
        System.out.println("  4. Eliminar cliente");
        System.out.println(" ILUSTRADORES");
        System.out.println("  5. Registrar ilustrador");
        System.out.println("  6. Listar ilustradores");
        System.out.println("  7. Eliminar ilustrador");
        System.out.println(" ENCARGOS");
        System.out.println("  8. Crear encargo");
        System.out.println("  9. Listar encargos");
        System.out.println(" 10. Asignar ilustrador a un encargo");
        System.out.println(" 11. Cambiar estado de un encargo");
        System.out.println(" 12. Subir versión de ilustración");
        System.out.println(" 13. Marcar versión final");
        System.out.println(" 14. Cancelar encargo");
        System.out.println(" OTROS");
        System.out.println(" 15. Ver demostraciones de POO");
        System.out.println(" FACTURACIÓN");
        System.out.println(" 16. Facturar encargos entregados (secuencial vs concurrente)");
        System.out.println("  0. Salir (guarda los datos)");
        System.out.print("Opción: ");
    }

    private void ejecutarOpcion(int opcion)
        throws FormatoNoPermitidoException, PersistenciaException, InterruptedException {
        switch (opcion) {
            case 1 -> registrarCliente();
            case 2 -> listarClientes();
            case 3 -> modificarContacto();
            case 4 -> {
                gestor.eliminarCliente(leerEntero("Id del cliente a eliminar"));
                System.out.println("Cliente eliminado.");
            }
            case 5 -> registrarIlustrador();
            case 6 -> listarIlustradores();
            case 7 -> {
                gestor.eliminarIlustrador(leerEntero("Id del ilustrador a eliminar"));
                System.out.println("Ilustrador eliminado.");
            }
            case 8 -> crearEncargo();
            case 9 -> listarEncargos();
            case 10 -> {
                gestor.asignarIlustrador(leerEntero("Id del encargo"), leerEntero("Id del ilustrador"));
                System.out.println("Ilustrador asignado.");
            }
            case 11 -> cambiarEstado();
            case 12 -> {
                Ilustracion i = gestor.subirVersion(leerEntero("Id del encargo"),
                        leerTexto("Ruta del archivo (ej. boceto.png)"));
                System.out.println("Versión subida: " + i);
            }
            case 13 -> {
                gestor.marcarVersionFinal(leerEntero("Id del encargo"), leerEntero("Número de versión final"));
                System.out.println("Versión marcada como final.");
            }
            case 14 -> {
                gestor.cancelarEncargo(leerEntero("Id del encargo a cancelar"));
                System.out.println("Encargo cancelado.");
            }
            case 15 -> IlustraGestor.demostracion();
            case 16 -> facturarEntregados();
            case 0 -> System.out.println("Hasta pronto.");
            default -> System.out.println("Opción no válida.");
        }
    }

    // ---------- Clientes ----------

    private void registrarCliente() {
        String nombre = leerTexto("Nombre");
        String correo = leerTexto("Correo");
        String telefono = leerTexto("Teléfono");
        Cliente c;
        if (leerSiNo("¿Es una empresa?")) {
            c = gestor.registrarClienteEmpresa(nombre, correo, telefono, leerTexto("NIT"));
        } else {
            c = gestor.registrarCliente(nombre, correo, telefono);
        }
        System.out.println("Cliente registrado con id " + c.getId() + ": " + c.obtenerRol());
    }

    private void listarClientes() {
        if (gestor.getClientes().isEmpty()) {
            System.out.println("No hay clientes registrados.");
        }
        for (Cliente c : gestor.getClientes()) {
            System.out.println("#" + c.getId() + " " + c.getNombre() + " <" + c.getCorreo() + "> "
                    + c.obtenerRol() + " | encargos: " + c.consultarHistorialEncargos().size());
        }
    }

    private void modificarContacto() {
        int id = leerEntero("Id del cliente");
        String correo = leerTexto("Nuevo correo");
        String telefono = leerTexto("Nuevo teléfono");
        gestor.modificarContacto(id, correo, telefono);
        System.out.println("Datos de contacto actualizados.");
    }

    // ---------- Ilustradores ----------

    private void registrarIlustrador() {
        Ilustrador i = gestor.registrarIlustrador(leerTexto("Nombre"), leerTexto("Especialidad"),
                leerEntero("Máximo de encargos simultáneos"));
        System.out.println("Ilustrador registrado con id " + i.getId());
    }

    private void listarIlustradores() {
        if (gestor.getIlustradores().isEmpty()) {
            System.out.println("No hay ilustradores registrados.");
        }
        for (Ilustrador i : gestor.getIlustradores()) {
            System.out.println("#" + i.getId() + " " + i.getNombre() + " - " + i.obtenerRol()
                    + " | asignados: " + i.getEncargosAsignados().size() + "/" + i.getMaxEncargosSimultaneos()
                    + " | disponible: " + (i.isDisponible() ? "sí" : "no"));
        }
    }

    // ---------- Encargos ----------

    private void crearEncargo() {
        int clienteId = leerEntero("Id del cliente");
        int tipo = leerEntero("Tipo (1 = Retrato, 2 = Diseño de personaje)");
        LocalDate entrega = LocalDate.now().plusDays(leerEntero("¿En cuántos días se entrega?"));
        double precio = leerDecimal("Precio base");
        String especificaciones = leerTexto("Especificaciones");
        Encargo e;
        if (tipo == 1) {
            e = gestor.crearEncargoRetrato(clienteId, entrega, especificaciones, precio,
                    leerEntero("Número de personajes"), leerSiNo("¿Incluye fondo?"));
        } else if (tipo == 2) {
            e = gestor.crearEncargoDiseno(clienteId, entrega, especificaciones, precio,
                    leerEntero("Número de expresiones"), leerSiNo("¿Incluye hoja de referencia?"));
        } else {
            System.out.println("Tipo de encargo no válido.");
            return;
        }
        System.out.println("Encargo creado: " + e + " | precio final: $" + String.format("%,.0f", e.calcularPrecio()));
    }

    private void listarEncargos() {
        if (gestor.getEncargos().isEmpty()) {
            System.out.println("No hay encargos registrados.");
        }
        for (Encargo e : gestor.getEncargos()) {
            String ilustrador = e.getIlustrador() == null ? "sin asignar" : e.getIlustrador().getNombre();
            System.out.println(e + " | " + e.resumenFactura() + " | ilustrador: " + ilustrador
                    + " | versiones: " + e.getIlustraciones().size());
        }
    }

    private void cambiarEstado() {
        int id = leerEntero("Id del encargo");
        String texto = leerTexto("Nuevo estado (EN_PROCESO o ENTREGADO)").toUpperCase();
        if (!texto.equals("EN_PROCESO") && !texto.equals("ENTREGADO")) {
            System.out.println("Estado no válido. Para cancelar usa la opción 14.");
            return;
        }
        gestor.cambiarEstado(id, EstadoEncargo.valueOf(texto));
        System.out.println("Estado actualizado.");
    }

    // ---------- Facturación ----------

    private void facturarEntregados() throws InterruptedException {
        System.out.println("\n>> Facturación SECUENCIAL");
        long inicio = System.nanoTime();
        List<Factura> secuencial = gestor.facturarSecuencial();
        long msSecuencial = (System.nanoTime() - inicio) / 1_000_000;
        if (secuencial.isEmpty()) {
            System.out.println("No hay encargos ENTREGADOS para facturar.");
            return;
        }
        double totalSecuencial = gestor.getRegistroFacturacion().getTotalFacturado();

        System.out.println("\n>> Facturación CONCURRENTE (4 hilos)");
        inicio = System.nanoTime();
        List<Factura> facturas = gestor.facturarConcurrente(4);
        long msConcurrente = (System.nanoTime() - inicio) / 1_000_000;
        double totalConcurrente = gestor.getRegistroFacturacion().getTotalFacturado();

        System.out.println("\n--- Facturas emitidas ---");
        for (Factura f : facturas) {
            System.out.println(f.generarFactura());
        }
        System.out.println("\n--- Resultados ---");
        System.out.println("Facturas emitidas: " + facturas.size());
        System.out.println("Tiempo secuencial: " + msSecuencial + " ms | concurrente: " + msConcurrente + " ms");
        System.out.println(String.format("Total secuencial: $%,.0f | Total concurrente: $%,.0f | coinciden: %s",
                totalSecuencial, totalConcurrente, Math.abs(totalSecuencial - totalConcurrente) < 0.01));
    }

    // ---------- Lectura de datos ----------

    private String leerTexto(String mensaje) {
        System.out.print(mensaje + ": ");
        return entrada.nextLine().trim();
    }

    private int leerEntero(String mensaje) {
        return Integer.parseInt(leerTexto(mensaje));
    }

    private double leerDecimal(String mensaje) {
        return Double.parseDouble(leerTexto(mensaje));
    }

    private boolean leerSiNo(String mensaje) {
        return leerTexto(mensaje + " (s/n)").equalsIgnoreCase("s");
    }

    private void guardarAlSalir() {
        try {
            gestor.guardar();
            System.out.println("Datos guardados.");
        } catch (PersistenciaException e) {
            System.out.println("ATENCIÓN: no se pudieron guardar los datos: " + e.getMessage());
        }
    }
}
