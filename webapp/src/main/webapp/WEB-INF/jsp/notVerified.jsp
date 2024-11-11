<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html lang="<spring:message code='misc.language.code' />">
<head>
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <title><spring:message code="errors.not.verified.title" /></title>
    <link href="${pageContext.request.contextPath}/css/notVerified.css" rel="stylesheet"/>
</head>
<body>
<jsp:include page="components/navbar.jsp"/>
<h1 class="not-verified-header"><spring:message code="errors.not.verified.title" /></h1>
<section class="not-verified">
    <div>
        <div class="not-verified-img">

        </div>
        <div class="message-not-verified">
            <h3><spring:message code="errors.not.verified.steps" /></h3>
            <a href="${pageContext.request.contextPath}/" class="not-verified-button"><spring:message code="errors.not.verified.button" /></a>
        </div>
    </div>
</section>
</body>
</html>