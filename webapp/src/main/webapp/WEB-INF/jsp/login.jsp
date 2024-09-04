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

<form action="${pageContext.request.contextPath}/login" method="post">
    <%--@declare id="tags"--%>

        <label for="email">Email: </label><br>
        <input type="text" id="email" name="email" required><br><br>

        <label for="password">Password: </label><br>
        <input type="password" id="password" name="password" required><br><br>

        <p><a href="${pageContext.request.contextPath}/register">Don't have an account?</a></p>

        <input type="submit" value="Login">
</form>

</body>
</html>