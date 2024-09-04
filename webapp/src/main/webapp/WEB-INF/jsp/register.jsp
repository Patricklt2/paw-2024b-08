<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Register</title>
</head>
<body>

<h2>Register</h2>

<form action="register" method="post">
    <%--@declare id="tags"--%>

        <label for="email">Email: </label><br>
        <input type="text" id="email" name="email" required><br><br>

        <label for="password">Password: </label><br>
        <input type="password" id="password" name="password" required><br><br>

        <label for="passwordConfirmation">Confirm Password: </label><br>
        <input type="password" id="passwordConfirmation" name="passwordConfirmation" required><br><br>

        <p><a href="${pageContext.request.contextPath}/login">Already have an account?</a></p>

        <input type="submit" value="Register">
</form>

</body>
</html>