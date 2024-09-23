<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html lang="<spring:message code='misc.language.code' />">
<head>
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <title><spring:message code="errors.403.title" /></title>
    <link href="${pageContext.request.contextPath}/css/error403.css" rel="stylesheet"/>
</head>
<body>
<jsp:include page="components/navbar.jsp"/>
<h1 class="error-header"><spring:message code="errors.403.title" /></h1>
<section class="page_403">
    <div>
        <div class="error-403-gif">

        </div>
        <div class="message-403">
            <h3><spring:message code="errors.403.subtitle" /></h3>
            <p><spring:message code="errors.403.explain" /></p>
            <a href="${pageContext.request.contextPath}/" class="button-403"><spring:message code="errors.403.button" /></a>
        </div>
    </div>
</section>
</body>
</html>
