/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.poo.ilustragestor.servicio;

import com.poo.ilustragestor.excepciones.PersistenciaException;
import com.poo.ilustragestor.interfaces.Persistible;
import com.poo.ilustragestor.modelo.*;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author Grogu
 */
public class RepositorioArchivos {

    private final Path archivo;

    public RepositorioArchivos(Path archivo) {
        this.archivo = archivo;
    }

    public void guardar(List<? extends Persistible> elementos) throws PersistenciaException {
        try {
            Path carpeta = archivo.toAbsolutePath().getParent();
            if (carpeta != null) {
                Files.createDirectories(carpeta);
            }
            try (BufferedWriter escritor = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
                for (Persistible p : elementos) {
                    escritor.write(p.aLinea());
                    escritor.newLine();
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar el archivo " + archivo, e);
        }
    }

    public DatosCargados cargar() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        List<Ilustrador> ilustradores = new ArrayList<>();
        List<Encargo> encargos = new ArrayList<>();
        if (!Files.exists(archivo)) {
            return new DatosCargados(clientes, ilustradores, encargos);
        }

        List<String> lineas = leerLineas();
        Map<Integer, Cliente> clientesPorId = new HashMap<>();
        Map<Integer, Ilustrador> ilustradoresPorId = new HashMap<>();

        for (int i = 0; i < lineas.size(); i++) {
            String[] c = lineas.get(i).split(Persistible.SEPARADOR, -1);
            try {
                switch (c[0]) {
                    case "CLIENTE" -> {
                        Cliente cl = new Cliente(Integer.parseInt(c[1]), c[2], c[3], c[4]);
                        clientes.add(cl);
                        clientesPorId.put(cl.getId(), cl);
                    }
                    case "EMPRESA" -> {
                        ClienteEmpresa ce = new ClienteEmpresa(Integer.parseInt(c[1]), c[2], c[3], c[4], c[5]);
                        clientes.add(ce);
                        clientesPorId.put(ce.getId(), ce);
                    }
                    case "ILUSTRADOR" -> {
                        Ilustrador il = new Ilustrador(Integer.parseInt(c[1]), c[2], c[3], Integer.parseInt(c[4]));
                        il.registrarDisponibilidad(Boolean.parseBoolean(c[5]));
                        ilustradores.add(il);
                        ilustradoresPorId.put(il.getId(), il);
                    }
                    default -> { }
                }
            } catch (RuntimeException e) {
                throw errorLinea(i + 1, lineas.get(i), e);
            }
        }
        for (int i = 0; i < lineas.size(); i++) {
            String[] c = lineas.get(i).split(Persistible.SEPARADOR, -1);
            try {
                Encargo e = switch (c[0]) {
                    case "RETRATO" -> new EncargoRetrato(Integer.parseInt(c[1]), buscarCliente(clientesPorId, c[2]),
                            LocalDate.now().plusDays(1), c[7], Double.parseDouble(c[6]),
                            Integer.parseInt(c[9]), Boolean.parseBoolean(c[10]));
                    case "DISENO" -> new EncargoDisenoPersonaje(Integer.parseInt(c[1]), buscarCliente(clientesPorId, c[2]),
                            LocalDate.now().plusDays(1), c[7], Double.parseDouble(c[6]),
                            Integer.parseInt(c[9]), Boolean.parseBoolean(c[10]));
                    default -> null;
                };
                if (e != null) {
                    Ilustrador il = ilustradoresPorId.get(Integer.parseInt(c[8]));
                    e.restaurarDatos(LocalDate.parse(c[4]), LocalDate.parse(c[5]), EstadoEncargo.valueOf(c[3]), il);
                    encargos.add(e);
                }
            } catch (RuntimeException ex) {
                throw errorLinea(i + 1, lineas.get(i), ex);
            }
        }
        return new DatosCargados(clientes, ilustradores, encargos);
    }

    private List<String> leerLineas() throws PersistenciaException {
        List<String> lineas = new ArrayList<>();
        try (BufferedReader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                if (!linea.isBlank()) {
                    lineas.add(linea);
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer el archivo " + archivo, e);
        }
        return lineas;
    }

    private Cliente buscarCliente(Map<Integer, Cliente> clientes, String id) {
        Cliente c = clientes.get(Integer.parseInt(id));
        if (c == null) {
            throw new IllegalArgumentException("No existe el cliente " + id);
        }
        return c;
    }

    private PersistenciaException errorLinea(int numero, String linea, RuntimeException causa) {
        return new PersistenciaException("Línea " + numero + " inválida (" + linea + "): " + causa.getMessage(), causa);
    }
}