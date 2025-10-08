package com.garage.facade;

import com.garage.model.Vehiculo;
import com.garage.persistence.VehiculoDAO;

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
    public void agregar(Vehiculo v) throws SQLException {
        try (Connection con = getConnection()) {
            VehiculoDAO dao = new VehiculoDAO(con);
            dao.agregar(v);
        }
    }

    /**
     * Actualiza los datos de un vehículo existente.
     * @param v objeto Vehiculo
     * @throws SQLException si ocurre un error al actualizar
     */
    public void actualizar(Vehiculo v) throws SQLException {
        try (Connection con = getConnection()) {
            VehiculoDAO dao = new VehiculoDAO(con);
            dao.actualizar(v);
        }
    }

    /**
     * Elimina un vehículo por id.
     * @param id identificador del vehículo
     * @throws SQLException si ocurre un error al eliminar
     */
    public void eliminar(int id) throws SQLException {
        try (Connection con = getConnection()) {
            VehiculoDAO dao = new VehiculoDAO(con);
            dao.eliminar(id);
        }
    }
}
