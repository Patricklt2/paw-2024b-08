<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html lang="<spring:message code='misc.language.code' />">
<head>
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <title><spring:message code="errors.404.title" /></title>
    <link href="${pageContext.request.contextPath}/css/error404.css" rel="stylesheet"/>
</head>
<body>
<jsp:include page="components/navbar.jsp"/>
<section class="page_404">
    <div>
        <div class="error-404-gif">
            <h1><spring:message code="errors.404.title" /></h1>
        </div>
        <div class="message-404">
            <h3><spring:message code="errors.404.subtitle" /></h3>
            <p><spring:message code="errors.404.explain" /></p>
            <a href="${pageContext.request.contextPath}/" class="button-404"><spring:message code="errors.404.button" /></a>
        </div>
    </div>
</section>
</body>
</html>
