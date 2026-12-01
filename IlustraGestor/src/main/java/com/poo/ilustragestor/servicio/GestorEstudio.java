/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.poo.ilustragestor.servicio;

import com.poo.ilustragestor.excepciones.EstadoInvalidoException;
import com.poo.ilustragestor.excepciones.FormatoNoPermitidoException;
import com.poo.ilustragestor.excepciones.PersistenciaException;
import com.poo.ilustragestor.interfaces.Notificable;
import com.poo.ilustragestor.interfaces.Persistible;
import com.poo.ilustragestor.modelo.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
/**
 *
 * @author Grogu
 */
public class GestorEstudio {

    private final RepositorioArchivos repositorio;
    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Ilustrador> ilustradores = new ArrayList<>();
    private final List<Encargo> encargos = new ArrayList<>();
    private final ProcesadorFacturas procesador = new ProcesadorFacturas(300);

    public GestorEstudio(RepositorioArchivos repositorio) {
        this.repositorio = repositorio;
    }

    // ---------- Persistencia ----------

    public void cargar() throws PersistenciaException {
        DatosCargados datos = repositorio.cargar();
        clientes.clear();
        ilustradores.clear();
        encargos.clear();
        clientes.addAll(datos.clientes());
        ilustradores.addAll(datos.ilustradores());
        encargos.addAll(datos.encargos());
    }

    public void guardar() throws PersistenciaException {
        List<Persistible> todo = new ArrayList<>();
        todo.addAll(clientes);
        todo.addAll(ilustradores);
        todo.addAll(encargos);
        repositorio.guardar(todo);
    }

    // ---------- Clientes ----------

    public Cliente registrarCliente(String nombre, String correo, String telefono) {
        Cliente c = new Cliente(siguienteIdPersona(clientes), nombre, correo, telefono);
        clientes.add(c);
        return c;
    }

    public ClienteEmpresa registrarClienteEmpresa(String nombre, String correo, String telefono, String nit) {
        ClienteEmpresa c = new ClienteEmpresa(siguienteIdPersona(clientes), nombre, correo, telefono, nit);
        clientes.add(c);
        return c;
    }

    public Cliente buscarCliente(int id) {
        for (Cliente c : clientes) {
            if (c.getId() == id) {
                return c;
            }
        }
        throw new IllegalArgumentException("No existe un cliente con id " + id);
    }

    public void modificarContacto(int id, String correo, String telefono) {
        buscarCliente(id).actualizarDatosContacto(correo, telefono);
    }

    public void eliminarCliente(int id) {
        Cliente c = buscarCliente(id);
        if (!c.consultarHistorialEncargos().isEmpty()) {
            throw new EstadoInvalidoException("No se puede eliminar a " + c.getNombre() + ": tiene encargos registrados.");
        }
        clientes.remove(c);
    }

    // ---------- Ilustradores ----------

    public Ilustrador registrarIlustrador(String nombre, String especialidad, int maxEncargos) {
        Ilustrador i = new Ilustrador(siguienteIdPersona(ilustradores), nombre, especialidad, maxEncargos);
        ilustradores.add(i);
        return i;
    }

    public Ilustrador buscarIlustrador(int id) {
        for (Ilustrador i : ilustradores) {
            if (i.getId() == id) {
                return i;
            }
        }
        throw new IllegalArgumentException("No existe un ilustrador con id " + id);
    }

    public void eliminarIlustrador(int id) {
        Ilustrador i = buscarIlustrador(id);
        if (!i.getEncargosAsignados().isEmpty()) {
            throw new EstadoInvalidoException("No se puede eliminar a " + i.getNombre() + ": tiene encargos asignados.");
        }
        ilustradores.remove(i);
    }

    // ---------- Encargos ----------

    public Encargo crearEncargoRetrato(int clienteId, LocalDate entrega, String especificaciones,
                                       double precioBase, int personajes, boolean fondo) {
        Encargo e = new EncargoRetrato(siguienteIdEncargo(), buscarCliente(clienteId), entrega,
                especificaciones, precioBase, personajes, fondo);
        encargos.add(e);
        return e;
    }

    public Encargo crearEncargoDiseno(int clienteId, LocalDate entrega, String especificaciones,
                                      double precioBase, int expresiones, boolean hojaReferencia) {
        Encargo e = new EncargoDisenoPersonaje(siguienteIdEncargo(), buscarCliente(clienteId), entrega,
                especificaciones, precioBase, expresiones, hojaReferencia);
        encargos.add(e);
        return e;
    }

    public Encargo buscarEncargo(int id) {
        for (Encargo e : encargos) {
            if (e.getId() == id) {
                return e;
            }
        }
        throw new IllegalArgumentException("No existe un encargo con id " + id);
    }

    public void asignarIlustrador(int encargoId, int ilustradorId) {
        buscarEncargo(encargoId).asignarIlustrador(buscarIlustrador(ilustradorId));
    }

    public void cambiarEstado(int encargoId, EstadoEncargo nuevoEstado) {
        Encargo e = buscarEncargo(encargoId);
        e.cambiarEstado(nuevoEstado);
        if (nuevoEstado == EstadoEncargo.ENTREGADO) {
            Notificable destinatario = e.getCliente();
            destinatario.notificar("Su encargo #" + e.getId() + " fue entregado.");
        }
    }

    public Ilustracion subirVersion(int encargoId, String rutaArchivo) throws FormatoNoPermitidoException {
        return buscarEncargo(encargoId).subirVersion(rutaArchivo);
    }

    public void marcarVersionFinal(int encargoId, int version) {
        buscarEncargo(encargoId).marcarVersionFinal(version);
    }

    public void cancelarEncargo(int encargoId) {
        buscarEncargo(encargoId).cancelarEncargo();
    }

    // ---------- Consultas ----------

    public List<Cliente> getClientes() {
        return Collections.unmodifiableList(clientes);
    }

    public List<Ilustrador> getIlustradores() {
        return Collections.unmodifiableList(ilustradores);
    }

    public List<Encargo> getEncargos() {
        return Collections.unmodifiableList(encargos);
    }

    private int siguienteIdPersona(List<? extends Persona> lista) {
        int max = 0;
        for (Persona p : lista) {
            if (p.getId() > max) {
                max = p.getId();
            }
        }
        return max + 1;
    }

    private int siguienteIdEncargo() {
        int max = 0;
        for (Encargo e : encargos) {
            if (e.getId() > max) {
                max = e.getId();
            }
        }
        return max + 1;
    }
    
    // ---------- Facturación ----------

    public List<Factura> facturarSecuencial() {
        return procesador.facturarSecuencial(clientes);
}

    public List<Factura> facturarConcurrente(int hilos) throws InterruptedException {
        return procesador.facturarEnParalelo(clientes, hilos);
}

    public RegistroFacturacion getRegistroFacturacion() {
        return procesador.getRegistro();
}
}