<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Biblioteca Digital</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilo.css">
</head>
<body>
<%@ include file="/WEB-INF/vistas/fragmentos/encabezado.jspf" %>
<main>
    <h1>Biblioteca Digital</h1>
    <p>Módulo web de administración: catálogo de libros y usuarios, hecho con servlets, JSP y MySQL.</p>
    <ul class="tarjetas">
        <li><a href="<c:url value='/libros'/>"><strong>Ver el catálogo</strong><br>Buscar, registrar, editar y eliminar libros.</a></li>
        <li><a href="<c:url value='/sesion'/>"><strong>Iniciar sesión</strong><br>Necesaria para modificar datos.</a></li>
        <li><a href="<c:url value='/usuarios?accion=nuevo'/>"><strong>Crear cuenta</strong><br>Registro de un nuevo usuario.</a></li>
    </ul>
    <p class="nota">Hora del servidor: <%= new java.util.Date() %></p>
</main>
<%@ include file="/WEB-INF/vistas/fragmentos/pie.jspf" %>
</body>
</html>
