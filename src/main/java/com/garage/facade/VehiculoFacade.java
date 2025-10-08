package com.garage.facade;

import com.garage.model.Vehiculo;
import com.garage.persistence.VehiculoDAO;

import java.util.Arrays;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

/**
 * Fachada para operaciones sobre vehículos.
 * Aquí se aplican las reglas de negocio antes de acceder al DAO.
 */
public class VehiculoFacade {

    // Datos de conexión (ajusta según tu base de datos)
    private static final String URL = "jdbc:mysql://localhost:3306/garaje";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    /**
     * Crea una conexión a la base de datos MySQL.
     * @return conexión JDBC
     * @throws SQLException si ocurre un error al conectar
     */
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Lista todos los vehículos.
     * @return lista de Vehiculo
     * @throws SQLException si ocurre un error de conexión
     */
    public List<Vehiculo> listar() throws SQLException {
        try (Connection con = getConnection()) {
            VehiculoDAO dao = new VehiculoDAO(con);
            return dao.listar();
        }
    }

    /**
     * Busca un vehículo por id.
     * @param id identificador único
     * @return objeto Vehiculo o null
     * @throws SQLException si ocurre un error de conexión
     */
    public Vehiculo buscarPorId(int id) throws SQLException {
        try (Connection con = getConnection()) {
            VehiculoDAO dao = new VehiculoDAO(con);
            return dao.buscarPorId(id);
        }
    }

    /**
     * Agrega un vehículo (reglas de negocio se agregan luego).
     * @param v objeto Vehiculo
     * @throws SQLException si ocurre un error al insertar
     */
/**
 * Agrega un vehículo con validaciones de negocio.
 * @param v objeto Vehiculo
 * @throws SQLException si ocurre un error al insertar
 * @throws IllegalArgumentException si alguna regla de negocio falla
 */
public void agregar(Vehiculo v) throws SQLException {
    validarVehiculo(v);

    try (Connection con = getConnection()) {
        VehiculoDAO dao = new VehiculoDAO(con);

        // Validar placa duplicada
        if (dao.existePlaca(v.getPlaca())) {
            throw new IllegalArgumentException("La placa ya existe en el sistema.");
        }

        // Simular notificación si la marca es Ferrari
        if (v.getMarca().equalsIgnoreCase("Ferrari")) {
            System.out.println("⚠️ Notificación: Se ha registrado un Ferrari en el sistema.");
        }

        dao.agregar(v);
    }
}

/**
 * Actualiza los datos de un vehículo existente (solo si existe).
 */
public void actualizar(Vehiculo v) throws SQLException {
    validarVehiculo(v);

    try (Connection con = getConnection()) {
        VehiculoDAO dao = new VehiculoDAO(con);

        Vehiculo existente = dao.buscarPorId(v.getId());
        if (existente == null) {
            throw new IllegalArgumentException("No se puede actualizar: el vehículo no existe.");
        }

        dao.actualizar(v);
    }
}

/**
 * Elimina un vehículo por id (no permite eliminar si propietario = Administrador).
 */
public void eliminar(int id) throws SQLException {
    try (Connection con = getConnection()) {
        VehiculoDAO dao = new VehiculoDAO(con);
        Vehiculo v = dao.buscarPorId(id);

        if (v == null) {
            throw new IllegalArgumentException("El vehículo no existe.");
        }

        if ("Administrador".equalsIgnoreCase(v.getPropietario())) {
            throw new IllegalArgumentException("No se puede eliminar un vehículo del Administrador.");
        }

        dao.eliminar(id);
    }
}

/**
 * Valida las reglas básicas de negocio para un vehículo.
 */
private void validarVehiculo(Vehiculo v) {
    if (v.getPropietario() == null || v.getPropietario().trim().length() < 5) {
        throw new IllegalArgumentException("El propietario debe tener al menos 5 caracteres.");
    }

    if (v.getMarca() == null || v.getMarca().trim().length() < 3) {
        throw new IllegalArgumentException("La marca debe tener al menos 3 caracteres.");
    }

    if (v.getModelo() == null || v.getModelo().trim().length() < 3) {
        throw new IllegalArgumentException("El modelo debe tener al menos 3 caracteres.");
    }

    if (v.getPlaca() == null || v.getPlaca().trim().length() < 3) {
        throw new IllegalArgumentException("La placa debe tener al menos 3 caracteres.");
    }

    // Validar color permitido
    List<String> coloresPermitidos = Arrays.asList("Rojo", "Blanco", "Negro", "Azul", "Gris");
    if (!coloresPermitidos.contains(v.getColor())) {
        throw new IllegalArgumentException("Color no permitido. Solo: Rojo, Blanco, Negro, Azul o Gris.");
    }

    // Validar antigüedad (año modelo máximo 20 años)
    try {
        int anioActual = java.time.Year.now().getValue();
        int anioModelo = Integer.parseInt(v.getModelo());
        if (anioModelo < anioActual - 20) {
            throw new IllegalArgumentException("El vehículo tiene más de 20 años de antigüedad.");
        }
    } catch (NumberFormatException e) {
        // si el modelo no es un año, se ignora esta validación
    }
}
}
