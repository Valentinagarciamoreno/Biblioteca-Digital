<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${usuario.id == 0 ? 'Registrarse' : 'Editar usuario'}"/> · Biblioteca Digital</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilo.css">
</head>
<body>
<%@ include file="fragmentos/encabezado.jspf" %>
<main>
    <c:set var="esNuevo" value="${usuario.id == 0}"/>
    <h1><c:out value="${esNuevo ? 'Crear cuenta' : 'Editar usuario'}"/></h1>
    <%@ include file="fragmentos/mensajes.jspf" %>

    <form class="formulario" action="${pageContext.request.contextPath}/usuarios" method="post">
        <input type="hidden" name="accion" value="guardar">
        <input type="hidden" name="id" value="${usuario.id}">

        <label for="nombre">Nombre *</label>
        <input type="text" id="nombre" name="nombre" value="<c:out value='${usuario.nombre}'/>" maxlength="100" required>

        <label for="email">Correo electrónico *</label>
        <input type="email" id="email" name="email" value="<c:out value='${usuario.email}'/>" maxlength="120" required>

        <label for="tipoMembresia">Membresía</label>
        <select id="tipoMembresia" name="tipoMembresia">
            <c:forEach var="op" items="Básica,Premium">
                <option value="${op}" ${usuario.tipoMembresia == op ? 'selected' : ''}><c:out value="${op}"/></option>
            </c:forEach>
        </select>

        <label for="maxPrestamos">Máximo de préstamos (0 a 20)</label>
        <input type="number" id="maxPrestamos" name="maxPrestamos" min="0" max="20" value="${usuario.maxPrestamos}" required>

        <label for="clave">Contraseña <c:out value="${esNuevo ? '*' : '(déjala vacía para no cambiarla)'}"/></label>
        <input type="password" id="clave" name="clave" minlength="6" autocomplete="new-password" ${esNuevo ? 'required' : ''}>

        <c:if test="${esNuevo}">
            <label for="clave2">Repite la contraseña *</label>
            <input type="password" id="clave2" name="clave2" minlength="6" autocomplete="new-password" required>
        </c:if>

        <p><button type="submit">Guardar</button>
           <a class="boton secundario" href="<c:url value='${esNuevo ? "/" : "/usuarios"}'/>">Cancelar</a></p>
    </form>
</main>
<%@ include file="fragmentos/pie.jspf" %>
</body>
</html>
