<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html lang="<spring:message code='misc.language.code' />">

<head>
    <meta charset="UTF-8">
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <title><spring:message code="page.register.title" /></title>
    <link href="${pageContext.request.contextPath}/css/loginregister.css" rel="stylesheet" />
    <script src="${pageContext.request.contextPath}/js/forms.js" defer></script>
</head>

<body>

<article>
    <a href="${pageContext.request.contextPath}/">
        <img class="img" src="${pageContext.request.contextPath}/resources/logo.png" alt="<spring:message code='misc.app.name'/>">
    </a>
    <form:form action="register" method="post" modelAttribute="register">
        <h2 class="form-title"><spring:message code="page.register.title" /></h2>

        <a class="field-titles"><form:label path="email"><spring:message code="page.register.email" />: </form:label></a>
        <form:input type="email" id="email" path="email" cssClass="form-input"/>
        <form:errors path="email" element="p" cssStyle="color:red"/>

        <a class="field-titles"><form:label path="password"><spring:message code="page.register.password" />: </form:label></a>
        <form:input type="password" id="password" path="password" cssClass="form-input"/>
        <form:errors path="password" element="p" cssStyle="color:red"/>

        <a class="field-titles"><form:label path="passwordConfirmation"><spring:message code="page.register.confirm" />: </form:label></a>
        <form:input type="password" id="passwordConfirmation" path="passwordConfirmation" cssClass="form-input"/>
        <form:errors path="passwordConfirmation" element="p" cssStyle="color:red"/>

        <p><a href="${pageContext.request.contextPath}/login" class="redirect"><spring:message code="page.register.login" /></a></p>

        <form:button type="submit"><spring:message code="page.register.submit" /></form:button>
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