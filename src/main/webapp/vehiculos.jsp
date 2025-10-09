<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Gestión de Vehículos</title>
</head>
<body>

<h2>Gestión de Vehículos</h2>

<!-- Mostrar mensajes de error -->
<!-- ✅ NUEVO: Mostrar mensajes de éxito -->
<c:if test="${not empty mensajeExito}">
    <div class="alert alert-success">
        ${mensajeExito}
    </div>
</c:if>

<!-- Mostrar mensajes de error -->
<c:if test="${not empty error}">
    <div class="alert alert-danger">
        ${error}
    </div>
</c:if>

<!-- Formulario para agregar vehículo -->
<form action="vehiculos" method="post">
    <input type="hidden" name="accion" value="agregar">
    Placa: <input type="text" name="placa" required><br>
    Marca: <input type="text" name="marca" required><br>
    Modelo: <input type="text" name="modelo" required><br>
    Color: <input type="text" name="color" required><br>
    Propietario: <input type="text" name="propietario" required><br>
    <button type="submit">Agregar</button>
</form>

<hr>

<!-- Tabla de vehículos -->
<table border="1" cellpadding="5">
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
            <td>${v.id}</td>
            <td>${v.placa}</td>
            <td>${v.marca}</td>
            <td>${v.modelo}</td>
            <td>${v.color}</td>
            <td>${v.propietario}</td>
            <td>
                <!-- Formulario eliminar -->
                <form action="vehiculos" method="post" style="display:inline;">
                    <input type="hidden" name="accion" value="eliminar">
                    <input type="hidden" name="id" value="${v.id}">
                    <button type="submit">Eliminar</button>
                </form>

                <!-- Formulario actualizar -->
                <form action="vehiculos" method="post" style="display:inline;">
                    <input type="hidden" name="accion" value="actualizar">
                    <input type="hidden" name="id" value="${v.id}">
                    Placa: <input type="text" name="placa" value="${v.placa}">
                    Marca: <input type="text" name="marca" value="${v.marca}">
                    Modelo: <input type="text" name="modelo" value="${v.modelo}">
                    Color: <input type="text" name="color" value="${v.color}">
                    Propietario: <input type="text" name="propietario" value="${v.propietario}">
                    <button type="submit">Actualizar</button>
                </form>
            </td>
        </tr>
    </c:forEach>
</table>

</body>
</html>
