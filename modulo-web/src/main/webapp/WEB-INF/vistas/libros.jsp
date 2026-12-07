<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Libros · Biblioteca Digital</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilo.css">
</head>
<body>
<%@ include file="fragmentos/encabezado.jspf" %>
<main>
    <h1>Catálogo de libros</h1>
    <%@ include file="fragmentos/mensajes.jspf" %>

    <%-- Formulario con método GET: la búsqueda viaja en la URL (?q=...) y se puede compartir. --%>
    <form class="busqueda" action="${pageContext.request.contextPath}/libros" method="get">
        <label for="q">Buscar por título, autor o ISBN</label>
        <input type="search" id="q" name="q" value="<c:out value='${q}'/>" maxlength="100">
        <button type="submit">Buscar</button>
        <c:if test="${not empty q}"><a class="boton secundario" href="<c:url value='/libros'/>">Quitar filtro</a></c:if>
    </form>

    <c:if test="${not empty sessionScope.usuarioSesion}">
        <p><a class="boton" href="<c:url value='/libros?accion=nuevo'/>">+ Registrar libro</a></p>
    </c:if>

    <c:choose>
        <c:when test="${empty libros}">
            <p class="vacio">No se encontraron libros.</p>
        </c:when>
        <c:otherwise>
            <p><c:out value="${fn:length(libros)}"/> libro(s)</p>
            <table>
                <thead>
                    <tr><th>Portada</th><th>Título</th><th>Autor</th><th>ISBN</th><th>Estado</th><th>Valoración</th>
                        <c:if test="${not empty sessionScope.usuarioSesion}"><th>Acciones</th></c:if></tr>
                </thead>
                <tbody>
                <c:forEach var="l" items="${libros}">
                    <tr>
                        <td><span class="portada" style="background:linear-gradient(135deg,<c:out value='${l.colorPortadaA}'/>,<c:out value='${l.colorPortadaB}'/>)"></span></td>
                        <td><c:out value="${l.titulo}"/></td>
                        <td><c:out value="${l.autor}"/></td>
                        <td><c:out value="${empty l.isbn ? '—' : l.isbn}"/></td>
                        <td><span class="estado ${l.validarDisponibilidad() ? 'libre' : 'ocupado'}"><c:out value="${l.estado}"/></span></td>
                        <td><span aria-label="${l.valoracion} de 5"><c:forEach begin="1" end="${l.valoracion}">★</c:forEach></span></td>
                        <c:if test="${not empty sessionScope.usuarioSesion}">
                            <td class="acciones">
                                <a href="<c:url value='/libros'><c:param name='accion' value='editar'/><c:param name='id' value='${l.idLibro}'/></c:url>">Editar</a>
                                <%-- Formulario con método POST: borrar cambia datos, por eso no va por GET. --%>
                                <form action="${pageContext.request.contextPath}/libros" method="post"
                                      onsubmit="return confirm('¿Eliminar este libro?');">
                                    <input type="hidden" name="accion" value="eliminar">
                                    <input type="hidden" name="id" value="${l.idLibro}">
                                    <button type="submit" class="peligro">Eliminar</button>
                                </form>
                            </td>
                        </c:if>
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
