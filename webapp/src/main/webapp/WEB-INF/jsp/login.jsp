<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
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
        <form action="login" method="post">
            <h2>Login</h2>
            <%--@declare id="tags"--%>
    
            <label for="email">Email: </label>
            <input type="text" id="email" name="email" required><br>
    
            <label for="password">Password: </label>
            <input type="password" id="password" name="password" required><br>
    
            <p><a href="${pageContext.request.contextPath}/register">Don't have an account?</a></p>
    
            <input type="submit" value="Login">
        </form>
    </article>
</body>
</html>
