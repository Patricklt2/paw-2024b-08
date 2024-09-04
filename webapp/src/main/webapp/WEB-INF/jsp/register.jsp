<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Register</title>
</head>
<body>

<h2>Register</h2>

<form:form action="register" method="post" modelAttribute="register">
    <%--@declare id="tags"--%>

        <form:label path="email">Email: </form:label><br>
        <form:input type="text" id="email" path="email"/><br><br>
        <form:errors path="email" element="p" cssStyle="color:red"/>
        <form:label path="password">Password: </form:label><br>
        <form:input type="password" id="password" path="password"/><br><br>
        <form:errors path="password" element="p" cssStyle="color:red"/>
        <form:label path="passwordConfirmation">Confirm password: </form:label><br>
        <form:input type="password" id="passwordConfirmation" path="passwordConfirmation"/><br><br>
        <form:errors path="passwordConfirmation" element="p" cssStyle="color:red"/>
        <form:errors path="" element="p" cssStyle="color:red"/>
        <p><a href="${pageContext.request.contextPath}/login">Already have an account?</a></p>

    <form:button type="submit">Register</form:button>
</form:form>

</body>
</html>