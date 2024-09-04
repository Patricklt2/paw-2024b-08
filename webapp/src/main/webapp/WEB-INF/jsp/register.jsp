<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

<head>
    <meta charset="UTF-8">
    <title>Register</title>
    <link href="${pageContext.request.contextPath}/css/register.css" rel="stylesheet" />
</head>

<body>

    <article>
        <form:form action="register" method="post" modelAttribute="register">
            <%--@declare id="tags"--%>
            <h2>Register</h2>

            <form:label path="email">Email: </form:label>
            <form:input type="email" id="email" path="email" /><br>
            <form:errors path="email" element="p" cssStyle="color:red" />
            <form:label path="password">Password: </form:label>
            <form:input type="password" id="password" path="password" /><br>
            <form:errors path="password" element="p" cssStyle="color:red" />
            <form:label path="passwordConfirmation">Confirm password: </form:label>
            <form:input type="password" id="passwordConfirmation" path="passwordConfirmation" /><br>
            <form:errors path="passwordConfirmation" element="p" cssStyle="color:red" />
            <form:errors path="" element="p" cssStyle="color:red" />
            <p><a href="${pageContext.request.contextPath}/login">Already have an account?</a></p>

            <form:button type="submit">Register</form:button>
        </form:form>
    </article>
</body>

<script defer>
    const password = document.getElementById("password");
    const passwordConfirmation = document.getElementById("passwordConfirmation");

    function validatePassword() {
        if (passwordConfirmation.value && password.value !== passwordConfirmation.value) {
            passwordConfirmation.setCustomValidity("Passwords don't match");
        } else {
            passwordConfirmation.setCustomValidity("");
        }
    }

    password.onchange = validatePassword;
    passwordConfirmation.onkeyup = validatePassword;
</script>

</html>
