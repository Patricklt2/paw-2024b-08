<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

<head>
    <meta charset="UTF-8">
    <title>Login</title>
    <link href="${pageContext.request.contextPath}/css/login.css" rel="stylesheet" />
</head>

<body>
<article>
    <form:form action="${pageContext.request.contextPath}/login" method="post" modelAttribute="login">
        <%--@declare id="tags"--%>
        <h2>Login</h2>

        <form:label path="email">Email: </form:label><br>
        <form:input type="email" id="email" path="email"/><br><br>
        <form:errors path="email" element="p" cssStyle="color:red"/>
        <form:label path="password">Password: </form:label><br>
        <form:input type="password" id="password" path="password"/><br><br>
        <form:errors path="password" element="p" cssStyle="color:red"/>
        <p><a href="${pageContext.request.contextPath}/register">Don't have an account?</a></p>

        <button type="submit">Log in</button>
    </form:form>
</article>
</body>
</html>
