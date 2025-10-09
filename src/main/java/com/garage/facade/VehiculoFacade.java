package com.garage.facade;

import com.garage.model.Vehiculo;
import com.garage.persistence.VehiculoDAO;

import java.util.Arrays;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

/**
 * Fachada para operaciones sobre vehículos. Aplica las reglas de negocio antes
 * de acceder al DAO.
 */
public class VehiculoFacade {

    private DataSource dataSource;

    public VehiculoFacade() {
        try {
            Context ctx = new InitialContext();
            // ✅ Usa el nombre del recurso correcto configurado en GlassFish
            dataSource = (DataSource) ctx.lookup("jdbc/garageDB");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    private Connection getConnection() throws SQLException {
        if (dataSource == null) {
            throw new SQLException("❌ No se pudo inicializar el DataSource (jdbc/garageDB).");
        }
        return dataSource.getConnection();
    }

    /**
     * Lista todos los vehículos.
     *
     * @return
     * @throws java.sql.SQLException
     */
    public List<Vehiculo> listar() throws SQLException {
        try ( Connection con = getConnection()) {
            VehiculoDAO dao = new VehiculoDAO(con);
            return dao.listar();
        }
    }

    /**
     * Busca un vehículo por id.
     *
     * @param id
     * @return
     * @throws java.sql.SQLException
     */
    public Vehiculo buscarPorId(int id) throws SQLException {
        try ( Connection con = getConnection()) {
            VehiculoDAO dao = new VehiculoDAO(con);
            return dao.buscarPorId(id);
        }
    }

    /**
     * Agrega un vehículo con validaciones de negocio.
     *
     * @param v
     * @throws java.sql.SQLException
     */
    public void agregar(Vehiculo v) throws SQLException {
        validarVehiculo(v);
        try ( Connection con = getConnection()) {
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
     *
     * @param v
     * @throws java.sql.SQLException
     */
    public void actualizar(Vehiculo v) throws SQLException {
        validarVehiculo(v);
        try ( Connection con = getConnection()) {
            VehiculoDAO dao = new VehiculoDAO(con);

            Vehiculo existente = dao.buscarPorId(v.getId());
            if (existente == null) {
                throw new IllegalArgumentException("No se puede actualizar: el vehículo no existe.");
            }

            dao.actualizar(v);
        }
    }

    /**
     * Elimina un vehículo por id (no permite eliminar si propietario =
     * Administrador).
     *
     * @param id
     * @throws java.sql.SQLException
     */
    public void eliminar(int id) throws SQLException {
        try ( Connection con = getConnection()) {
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
