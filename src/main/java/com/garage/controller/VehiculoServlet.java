package com.garage.controller;

import com.garage.facade.VehiculoFacade;
import com.garage.model.Vehiculo;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Controlador web para la gestión de vehículos.
 * Recibe peticiones HTTP y las traduce en operaciones CRUD usando VehiculoFacade.
 * Muestra mensajes claros en caso de errores de negocio.
 */
@WebServlet("/vehiculos")
public class VehiculoServlet extends HttpServlet {

    private VehiculoFacade facade = new VehiculoFacade();

    /**
     * Maneja las solicitudes GET (listar o buscar vehículos).
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String accion = request.getParameter("accion");

            if ("listar".equals(accion)) {
                List<Vehiculo> lista = facade.listar();
                request.setAttribute("vehiculos", lista);
                request.getRequestDispatcher("listarVehiculos.jsp").forward(request, response);

            } else if ("buscar".equals(accion)) {
                int id = Integer.parseInt(request.getParameter("id"));
                Vehiculo v = facade.buscarPorId(id);
                request.setAttribute("vehiculo", v);
                request.getRequestDispatcher("detalleVehiculo.jsp").forward(request, response);

            } else {
                response.sendRedirect("index.jsp");
            }

        } catch (Exception e) {
            request.setAttribute("error", "Ocurrió un error: " + e.getMessage());
            request.getRequestDispatcher("error.jsp").forward(request, response);
        }
    }

    /**
     * Maneja las solicitudes POST (crear, actualizar o eliminar vehículos).
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");

        try {
            if ("agregar".equals(accion)) {
                Vehiculo v = construirVehiculo(request);
                facade.agregar(v);
                response.sendRedirect("vehiculos?accion=listar");

            } else if ("actualizar".equals(accion)) {
                Vehiculo v = construirVehiculo(request);
                v.setId(Integer.parseInt(request.getParameter("id")));
                facade.actualizar(v);
                response.sendRedirect("vehiculos?accion=listar");

            } else if ("eliminar".equals(accion)) {
                int id = Integer.parseInt(request.getParameter("id"));
                facade.eliminar(id);
                response.sendRedirect("vehiculos?accion=listar");

            } else {
                response.sendRedirect("index.jsp");
            }

        } catch (IllegalArgumentException ex) {
            request.setAttribute("error", "Regla de negocio: " + ex.getMessage());
            request.getRequestDispatcher("error.jsp").forward(request, response);
        } catch (SQLException ex) {
            request.setAttribute("error", "Error de base de datos: " + ex.getMessage());
            request.getRequestDispatcher("error.jsp").forward(request, response);
        }
    }

    /**
     * Construye un objeto Vehiculo a partir de los parámetros del formulario.
     */
    private Vehiculo construirVehiculo(HttpServletRequest request) {
        Vehiculo v = new Vehiculo();
        v.setPlaca(request.getParameter("placa"));
        v.setMarca(request.getParameter("marca"));
        v.setModelo(request.getParameter("modelo"));
        v.setColor(request.getParameter("color"));
        v.setPropietario(request.getParameter("propietario"));
        return v;
    }
}

