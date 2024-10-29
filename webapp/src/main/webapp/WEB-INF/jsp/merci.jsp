<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html lang="<spring:message code='misc.language.code' />">

<head>
    <meta charset="UTF-8">
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <title><spring:message code="misc.app.name" /></title>
    <link href="${pageContext.request.contextPath}/css/merci.css" rel="stylesheet" />
</head>

<body>
    <jsp:include page="components/navbar.jsp"/>
    <h1><spring:message code="page.merci.title" /></h1>
    <section>
        <div>
            <h3><spring:message code="page.merci.subtitle" /></h3>
            <p><spring:message code="page.merci.explain" /></p>
            <p><spring:message code="page.merci.contact" /></p>
            <a href="mailto:tsmart@itba.edu.ar?subject=Perdoname%20Padre%20porque%20he%20pecado&body=Te%20suplico%20por%20la%20absolucion%20de%20mis%20pecados">
                <spring:message code="page.merci.beg_for_merci" />
            </a>
        </div>
    </section>
</body>
</html>
