<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Usuarios · Biblioteca Digital</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilo.css">
</head>
<body>
<%@ include file="fragmentos/encabezado.jspf" %>
<main>
    <h1>Usuarios registrados</h1>
    <%@ include file="fragmentos/mensajes.jspf" %>
    <p><a class="boton" href="<c:url value='/usuarios?accion=nuevo'/>">+ Registrar usuario</a></p>
    <c:choose>
        <c:when test="${empty usuarios}"><p class="vacio">Todavía no hay usuarios.</p></c:when>
        <c:otherwise>
            <table>
                <thead><tr><th>Id</th><th>Nombre</th><th>Correo</th><th>Membresía</th><th>Máx. préstamos</th><th>Acciones</th></tr></thead>
                <tbody>
                <c:forEach var="u" items="${usuarios}">
                    <tr>
                        <td><c:out value="${u.id}"/></td>
                        <td><c:out value="${u.nombre}"/></td>
                        <td><c:out value="${u.email}"/></td>
                        <td><c:out value="${u.tipoMembresia}"/></td>
                        <td><c:out value="${u.maxPrestamos}"/></td>
                        <td class="acciones">
                            <a href="<c:url value='/usuarios'><c:param name='accion' value='editar'/><c:param name='id' value='${u.id}'/></c:url>">Editar</a>
                            <form action="${pageContext.request.contextPath}/usuarios" method="post"
                                  onsubmit="return confirm('¿Eliminar este usuario?');">
                                <input type="hidden" name="accion" value="eliminar">
                                <input type="hidden" name="id" value="${u.id}">
                                <button type="submit" class="peligro">Eliminar</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</main>
<%@ include file="fragmentos/pie.jspf" %>
</body>
</html>
