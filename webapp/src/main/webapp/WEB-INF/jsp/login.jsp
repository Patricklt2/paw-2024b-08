<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Login</title>
</head>
<body>

<h2>Login</h2>

<form:form action="${pageContext.request.contextPath}/login" method="post" modelAttribute="login">
        <%--@declare id="tags"--%>

        <form:label path="email">Email: </form:label><br>
        <form:input type="text" id="email" path="email"/><br><br>
        <form:errors path="email" element="p" cssStyle="color:red"/>
        <form:label path="password">Password: </form:label><br>
        <form:input type="password" id="password" path="password"/><br><br>
        <form:errors path="password" element="p" cssStyle="color:red"/>
        <p><a href="${pageContext.request.contextPath}/register">Don't have an account?</a></p>

        <button type="submit">Log in</button>
</form:form>


</body>
</html>