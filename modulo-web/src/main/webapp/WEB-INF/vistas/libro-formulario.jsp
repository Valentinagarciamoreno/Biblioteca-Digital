<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${libro.idLibro == 0 ? 'Registrar libro' : 'Editar libro'}"/> · Biblioteca Digital</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilo.css">
</head>
<body>
<%@ include file="fragmentos/encabezado.jspf" %>
<main>
    <h1><c:out value="${libro.idLibro == 0 ? 'Registrar libro' : 'Editar libro'}"/></h1>
    <%@ include file="fragmentos/mensajes.jspf" %>

    <form class="formulario" action="${pageContext.request.contextPath}/libros" method="post">
        <input type="hidden" name="accion" value="guardar">
        <input type="hidden" name="id" value="${libro.idLibro}">

        <label for="titulo">Título *</label>
        <input type="text" id="titulo" name="titulo" value="<c:out value='${libro.titulo}'/>" maxlength="150" required>

        <label for="autor">Autor *</label>
        <input type="text" id="autor" name="autor" value="<c:out value='${libro.autor}'/>" maxlength="100" required>

        <label for="isbn">ISBN (opcional)</label>
        <input type="text" id="isbn" name="isbn" value="<c:out value='${libro.isbn}'/>" maxlength="17"
               pattern="[0-9Xx\-]{10,17}" title="Números, guiones y X (10 a 17 caracteres)">

        <label for="estado">Estado</label>
        <select id="estado" name="estado">
            <c:forEach var="op" items="Disponible,Prestado,No disponible">
                <option value="${op}" ${libro.estado == op ? 'selected' : ''}><c:out value="${op}"/></option>
            </c:forEach>
        </select>

        <label for="valoracion">Valoración (1 a 5)</label>
        <input type="number" id="valoracion" name="valoracion" min="1" max="5" value="${libro.valoracion}" required>

        <div class="fila">
            <div><label for="colorPortadaA">Color de portada A</label>
                <input type="color" id="colorPortadaA" name="colorPortadaA" value="${libro.colorPortadaA}"></div>
            <div><label for="colorPortadaB">Color de portada B</label>
                <input type="color" id="colorPortadaB" name="colorPortadaB" value="${libro.colorPortadaB}"></div>
        </div>

        <p><button type="submit">Guardar</button>
           <a class="boton secundario" href="<c:url value='/libros'/>">Cancelar</a></p>
    </form>
</main>
<%@ include file="fragmentos/pie.jspf" %>
</body>
</html>
