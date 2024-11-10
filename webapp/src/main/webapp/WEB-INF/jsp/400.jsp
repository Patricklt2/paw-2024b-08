<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html lang="<spring:message code='misc.language.code' />">
<head>
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <title><spring:message code="errors.400.title" /></title>
    <link href="${pageContext.request.contextPath}/css/400.css" rel="stylesheet"/>
</head>
<body>
<jsp:include page="components/navbar.jsp"/>
<h1 class="error-header"><spring:message code="errors.400.title" /></h1>
<section class="page_400">
    <div>
        <div class="error-400-gif">

        </div>
        <div class="message-400">
            <h3><spring:message code="errors.400.subtitle" /></h3>
            <p><spring:message code="errors.400.explain" /></p>
            <a href="${pageContext.request.contextPath}/" class="button-400"><spring:message code="errors.400.button" /></a>
        </div>
    </div>
</section>
</body>
</html>
