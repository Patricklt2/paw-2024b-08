<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html lang="<spring:message code='misc.language.code' />">
<head>
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <title><spring:message code="errors.408.title" /></title>
    <link href="${pageContext.request.contextPath}/css/error408.css" rel="stylesheet"/>
</head>
<body style="background-color:#284548">
<jsp:include page="components/navbar.jsp"/>
<h1 class="error-header"><spring:message code="errors.408.title" /></h1>
<section class="page_408">
    <div>
        <div class="error-408-gif">

        </div>
        <div class="message-408">
            <h3><spring:message code="errors.408.subtitle" /></h3>
            <p><spring:message code="errors.408.explain" /></p>
            <a href="${pageContext.request.contextPath}/" class="button-408"><spring:message code="errors.408.button" /></a>
        </div>
    </div>
</section>
</body>
</html>
