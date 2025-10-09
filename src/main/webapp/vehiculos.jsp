<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Gestión de Vehículos</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 30px; background: #f4f4f4; }
        table { width: 100%; border-collapse: collapse; background: white; }
        th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }
        th { background-color: #2e7d32; color: white; }
        form { display: inline; }
        input[type=text] { width: 100px; padding: 4px; margin: 2px; }
        input[type=submit] { background-color: #2e7d32; color: white; border: none; padding: 6px 12px; cursor: pointer; border-radius: 4px; }
        input[type=submit]:hover { background-color: #1b5e20; }
        h1 { color: #2e7d32; }
        .nuevo { background: white; padding: 15px; margin-top: 20px; border-radius: 8px; }
    </style>
</head>
<body>
    <h1>🚗 Gestión de Vehículos</h1>

    <c:if test="${not empty vehiculos}">
        <table>
            <tr>
                <th>ID</th>
                <th>Placa</th>
                <th>Marca</th>
                <th>Modelo</th>
                <th>Color</th>
                <th>Propietario</th>
                <th>Acciones</th>
            </tr>
            <c:forEach var="v" items="${vehiculos}">
                <tr>
                    <form action="vehiculos" method="post">
                        <input type="hidden" name="id" value="${v.id}">
                        <td>${v.id}</td>
                        <td><input type="text" name="placa" value="${v.placa}"></td>
                        <td><input type="text" name="marca" value="${v.marca}"></td>
                        <td><input type="text" name="modelo" value="${v.modelo}"></td>
                        <td><input type="text" name="color" value="${v.color}"></td>
                        <td><input type="text" name="propietario" value="${v.propietario}"></td>
                        <td>
                            <input type="hidden" name="accion" value="actualizar">
                            <input type="submit" value="Editar">
                        </form>
                        <form action="vehiculos" method="post" style="display:inline;">
                            <input type="hidden" name="accion" value="eliminar">
                            <input type="hidden" name="id" value="${v.id}">
                            <input type="submit" value="Eliminar">
                        </form>
                        </td>
                </tr>
            </c:forEach>
        </table>
    </c:if>

    <div class="nuevo">
        <h3>➕ Agregar Nuevo Vehículo</h3>
        <form action="vehiculos" method="post">
            <input type="hidden" name="accion" value="agregar">
            <input type="text" name="placa" placeholder="Placa" required>
            <input type="text" name="marca" placeholder="Marca" required>
            <input type="text" name="modelo" placeholder="Modelo" required>
            <input type="text" name="color" placeholder="Color" required>
            <input type="text" name="propietario" placeholder="Propietario" required>
            <input type="submit" value="Agregar">
        </form>
    </div>
</body>
</html>
