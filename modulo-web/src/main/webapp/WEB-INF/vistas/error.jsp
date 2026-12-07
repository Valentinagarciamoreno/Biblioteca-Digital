<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Error · Biblioteca Digital</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilo.css">
</head>
<body>
<%@ include file="fragmentos/encabezado.jspf" %>
<main>
    <h1>Algo salió mal</h1>
    <p class="aviso error">No pudimos completar la operación. Revisa que MySQL esté encendido y que
       <code>db.properties</code> tenga los datos correctos.</p>
    <p><a class="boton" href="<c:url value='/'/>">Volver al inicio</a></p>
</main>
<%@ include file="fragmentos/pie.jspf" %>
</body>
</html>
