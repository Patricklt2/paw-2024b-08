<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html lang="<spring:message code='misc.language.code' />">

<head>
    <meta charset="UTF-8">
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <title><spring:message code="page.login.title" /></title>
    <link href="${pageContext.request.contextPath}/css/loginregister.css" rel="stylesheet" />
    <script src="${pageContext.request.contextPath}/js/forms.js" defer></script>
</head>

<body>
<article>
    <a href="${pageContext.request.contextPath}/">
        <img class="img" src="${pageContext.request.contextPath}/resources/logo.png" alt="<spring:message code='misc.app.name'/>">
    </a>
    <form action="${pageContext.request.contextPath}/login" method="post">
        <h2 class="form-title"><spring:message code="page.login.title" /></h2>

        <a class="field-titles"><label for="email"><spring:message code="page.login.email" />: </label></a>
        <input type="email" name="email" id="email" class="form-input"/>

        <a class="field-titles"><label for="password"><spring:message code="page.login.password" />: </label></a>
        <input name="password" type="password" id="password" class="form-input"/>

        <div style="display: flex; justify-content: space-between;">
            <a class="field-titles"><label path="remember_me"><spring:message code="page.login.remember" /></label></a>
            <input type="checkbox" name="remember_me" id="remember_me" />
        </div>

        <c:if test="${param.error != null}">
            <p style="color:red"><spring:message code="page.login.error" /></p>
        </c:if>

        <p><a href="${pageContext.request.contextPath}/register" class="redirect"><spring:message code="page.login.register" /></a></p>

        <button type="submit"><spring:message code="page.login.submit" /></button>
    </form>
</article>
</body>
</html>
