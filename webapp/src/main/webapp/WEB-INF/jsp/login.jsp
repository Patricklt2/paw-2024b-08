<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

<head>
    <meta charset="UTF-8">
    <title>Login</title>
    <link href="<c:out value='${pageContext.request.contextPath}/css/loginregister.css' />" rel="stylesheet" />
</head>

<body>
<article>
    <img class="img" src="<c:out value='${pageContext.request.contextPath}/resources/logo.png' />" alt="<spring:message code='itbaexchange.logo'/>">

    <form action="<c:out value='${pageContext.request.contextPath}/login' />" method="post">
        <h2 class="form-title">Login</h2>

        <a class="field-titles"><label for="email">Email: </label></a>
        <input type="email" name="email" id="email" class="form-input"/>

        <a class="field-titles"><label for="password">Password: </label></a>
        <input name="password" type="password" id="password" class="form-input"/>

        <div style="display: flex; justify-content: space-between;">
            <a class="field-titles"><label for="remember_me">Mantener sesión abierta</label></a>
            <input type="checkbox" name="remember_me" id="remember_me" />
        </div>

        <c:if test="${param.error != null}">
            <p style="color:red"><c:out value='Jaja, nop' /></p>
        </c:if>

        <p><a href="<c:out value='${pageContext.request.contextPath}/register' />" class="redirect">Don't have an account?</a></p>

        <button type="submit">Log in</button>
    </form>
</article>
</body>
</html>