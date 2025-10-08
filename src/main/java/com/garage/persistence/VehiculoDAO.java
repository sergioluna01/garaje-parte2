package com.garage.persistence;

import com.garage.model.Vehiculo;
import java.sql.*;
import java.util.*;

/**
 * DAO para la gestión de vehículos en la base de datos.
 * Realiza las operaciones CRUD sobre la tabla vehiculos.
 */
public class VehiculoDAO {

    private final Connection con;

    /**
     * Inicializa el DAO con una conexión JDBC activa.
     * @param con conexión abierta a la base de datos MySQL
     */
    public VehiculoDAO(Connection con) {
        this.con = con;
    }

    /**
     * Lista todos los vehículos de la base de datos.
     * @return lista de vehículos o vacía si no hay registros
     * @throws SQLException si ocurre un error en la consulta
     */
    public List<Vehiculo> listar() throws SQLException {
        List<Vehiculo> lista = new ArrayList<>();
        String sql = "SELECT * FROM vehiculos";
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Vehiculo v = new Vehiculo(
                        rs.getInt("id"),
                        rs.getString("placa"),
                        rs.getString("marca"),
                        rs.getString("modelo"),
                        rs.getString("color"),
                        rs.getString("propietario")
                );
                lista.add(v);
            }
        } catch (SQLException ex) {
            System.err.println("Error al listar vehículos: " + ex.getMessage());
            throw ex;
        }
        return lista;
    }

    /**
     * Busca un vehículo por su id.
     * @param id identificador único
     * @return objeto Vehiculo o null si no se encuentra
     * @throws SQLException si ocurre un error en la consulta
     */
    public Vehiculo buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM vehiculos WHERE id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Vehiculo(
                        rs.getInt("id"),
                        rs.getString("placa"),
                        rs.getString("marca"),
                        rs.getString("modelo"),
                        rs.getString("color"),
                        rs.getString("propietario")
                );
            }
        } catch (SQLException ex) {
            System.err.println("Error al buscar vehículo: " + ex.getMessage());
            throw ex;
        }
        return null;
    }

    /**
     * Verifica si una placa ya existe en la base de datos.
     * @param placa placa a verificar
     * @return true si existe, false si no
     * @throws SQLException si ocurre un error en la consulta
     */
    public boolean existePlaca(String placa) throws SQLException {
        String sql = "SELECT COUNT(*) FROM vehiculos WHERE placa=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, placa);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            System.err.println("Error al verificar placa: " + ex.getMessage());
            throw ex;
        }
        return false;
    }

    /**
     * Agrega un nuevo vehículo a la base de datos.
     * @param v objeto Vehiculo a registrar
     * @throws SQLException si ocurre un error al insertar
     */
    public void agregar(Vehiculo v) throws SQLException {
        String sql = "INSERT INTO vehiculos (placa, marca, modelo, color, propietario) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, v.getPlaca());
            ps.setString(2, v.getMarca());
            ps.setString(3, v.getModelo());
            ps.setString(4, v.getColor());
            ps.setString(5, v.getPropietario());
            ps.executeUpdate();
        } catch (SQLException ex) {
            System.err.println("Error al agregar vehículo: " + ex.getMessage());
            throw ex;
        }
    }

    /**
     * Actualiza los datos de un vehículo existente.
     * @param v objeto Vehiculo con los datos actualizados
     * @throws SQLException si ocurre un error al actualizar
     */
    public void actualizar(Vehiculo v) throws SQLException {
        String sql = "UPDATE vehiculos SET placa=?, marca=?, modelo=?, color=?, propietario=? WHERE id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, v.getPlaca());
            ps.setString(2, v.getMarca());
            ps.setString(3, v.getModelo());
            ps.setString(4, v.getColor());
            ps.setString(5, v.getPropietario());
            ps.setInt(6, v.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            System.err.println("Error al actualizar vehículo: " + ex.getMessage());
            throw ex;
        }
    }

    /**
     * Elimina un vehículo por su id.
     * @param id identificador del vehículo
     * @throws SQLException si ocurre un error al eliminar
     */
    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM vehiculos WHERE id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            System.err.println("Error al eliminar vehículo: " + ex.getMessage());
            throw ex;
        }
    }
}

