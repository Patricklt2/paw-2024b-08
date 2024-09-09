<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

<head>
    <meta charset="UTF-8">
    <title><c:out value="Register"/></title>
    <link href="<c:out value='${pageContext.request.contextPath}'/>/css/loginregister.css" rel="stylesheet" />
</head>

<body>

<article>
    <img class="img" src="<c:out value='${pageContext.request.contextPath}'/>/resources/logo.png" alt="<spring:message code='itbaexchange.logo'/>">

    <form:form action="register" method="post" modelAttribute="register">
        <h2 class="form-title"><c:out value="Register"/></h2>

        <a class="field-titles"><form:label path="email">Email: </form:label></a>
        <form:input type="email" id="email" path="email" cssClass="form-input"/>
        <form:errors path="email" element="p" cssStyle="color:red"/>

        <a class="field-titles"><form:label path="password">Password: </form:label></a>
        <form:input type="password" id="password" path="password" cssClass="form-input"/>
        <form:errors path="password" element="p" cssStyle="color:red"/>

        <a class="field-titles"><form:label path="passwordConfirmation">Confirm password: </form:label></a>
        <form:input type="password" id="passwordConfirmation" path="passwordConfirmation" cssClass="form-input"/>
        <form:errors path="passwordConfirmation" element="p" cssStyle="color:red"/>

        <!-- Escape href for the login link -->
        <p><a href="<c:out value='${pageContext.request.contextPath}'/>/login" class="redirect">Already have an account?</a></p>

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