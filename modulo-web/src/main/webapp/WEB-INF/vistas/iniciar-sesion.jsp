<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Iniciar sesión · Biblioteca Digital</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilo.css">
</head>
<body>
<%@ include file="fragmentos/encabezado.jspf" %>
<main>
    <h1>Iniciar sesión</h1>
    <%@ include file="fragmentos/mensajes.jspf" %>
    <c:if test="${not empty error}"><p class="aviso error" role="alert"><c:out value="${error}"/></p></c:if>

    <form class="formulario" action="${pageContext.request.contextPath}/sesion" method="post">
        <label for="email">Correo electrónico</label>
        <input type="email" id="email" name="email" value="<c:out value='${email}'/>" required autofocus>

        <label for="clave">Contraseña</label>
        <input type="password" id="clave" name="clave" required autocomplete="current-password">

        <p><button type="submit">Entrar</button></p>
        <p>¿No tienes cuenta? <a href="<c:url value='/usuarios?accion=nuevo'/>">Regístrate</a></p>
    </form>
</main>
<%@ include file="fragmentos/pie.jspf" %>
</body>
</html>
