package com.garage.controller;

import com.garage.facade.VehiculoFacade;
import com.garage.model.Vehiculo;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Controlador web para la gestión de vehículos. Usa un solo JSP (vehiculos.jsp)
 * para mostrar y manejar todas las operaciones.
 */
@WebServlet("/vehiculos")
public class VehiculoServlet extends HttpServlet {

    private final VehiculoFacade facade = new VehiculoFacade();

    /**
     * Maneja solicitudes GET (listar vehículos).
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            // ✅ NUEVO: Recuperar mensaje de éxito de la sesión
            String mensajeExito = (String) request.getSession().getAttribute("mensajeExito");
            if (mensajeExito != null) {
                request.setAttribute("mensajeExito", mensajeExito);
                request.getSession().removeAttribute("mensajeExito"); // Limpiar después de usar
            }

            // Permitir cargar lista aunque no venga "accion=listar"
            String accion = request.getParameter("accion");
            if (accion == null || accion.equals("listar")) {
                List<Vehiculo> lista = facade.listar();
                request.setAttribute("vehiculos", lista);
            }
            request.getRequestDispatcher("vehiculos.jsp").forward(request, response);

        } catch (Exception e) {
            request.setAttribute("error", "⚠️ Error al listar vehículos: " + e.getMessage());
            request.getRequestDispatcher("vehiculos.jsp").forward(request, response);
        }
    }

    /**
     * Maneja solicitudes POST (agregar, actualizar o eliminar vehículos).
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");

        try {
            if ("agregar".equals(accion)) {
                Vehiculo v = construirVehiculo(request);
                facade.agregar(v);

                // ✅ NUEVO: Verificar si es Ferrari para mensaje especial
                if (v.getMarca().equalsIgnoreCase("Ferrari")) {
                    request.getSession().setAttribute("mensajeExito",
                            "✅ Vehículo registrado exitosamente. ¡ATENCIÓN: Se ha registrado un Ferrari!");
                } else {
                    request.getSession().setAttribute("mensajeExito", "✅ Vehículo registrado exitosamente.");
                }

            } else if ("actualizar".equals(accion)) {
                Vehiculo v = construirVehiculo(request);
                v.setId(Integer.parseInt(request.getParameter("id")));
                facade.actualizar(v);
                request.getSession().setAttribute("mensajeExito", "✅ Vehículo actualizado exitosamente.");

            } else if ("eliminar".equals(accion)) {
                int id = Integer.parseInt(request.getParameter("id"));
                facade.eliminar(id);
                request.getSession().setAttribute("mensajeExito", "✅ Vehículo eliminado exitosamente.");
            }
            // Redirige para listar todo nuevamente
            response.sendRedirect("vehiculos");

        } catch (IllegalArgumentException ex) {
            try {
                List<Vehiculo> lista = facade.listar();
                request.setAttribute("vehiculos", lista);
            } catch (SQLException ignore) {
            }
            request.setAttribute("error", "❌ Regla de negocio: " + ex.getMessage());
            request.getRequestDispatcher("vehiculos.jsp").forward(request, response);

        } catch (SQLException ex) {
            try {
                List<Vehiculo> lista = facade.listar();
                request.setAttribute("vehiculos", lista);
            } catch (SQLException ignore) {
            }
            request.setAttribute("error", "💾 Error de base de datos: " + ex.getMessage());
            request.getRequestDispatcher("vehiculos.jsp").forward(request, response);

        } catch (Exception ex) {
            try {
                List<Vehiculo> lista = facade.listar();
                request.setAttribute("vehiculos", lista);
            } catch (SQLException ignore) {
            }
            request.setAttribute("error", "⚠️ Error inesperado: " + ex.getMessage());
            request.getRequestDispatcher("vehiculos.jsp").forward(request, response);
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
