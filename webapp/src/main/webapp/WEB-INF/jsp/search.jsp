<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html lang="<spring:message code='misc.language.code' />">
<head>
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <link href="${pageContext.request.contextPath}/css/landing.css" rel="stylesheet"/>
    <title><spring:message code="misc.app.name" /></title>
    <script src="${pageContext.request.contextPath}/js/forms.js" defer></script>
</head>
<body>
<jsp:include page="components/navbar.jsp">
    <jsp:param name="current" value="home"/>
</jsp:include>
<main>
    <div>
        <c:if test="${user_data != null}">
            <div class="button-position">
                <a href="${pageContext.request.contextPath}/createThread">
                    <button class="ask-question-button"><spring:message code="page.landing.ask" /></button>
                </a>
            </div>
        </c:if>

        <spring:message code="page.search.text.results" var="title" />
        <c:set var="threads" value="${threads}" scope="request" />
        <jsp:include page="components/threadList.jsp">
            <jsp:param name="title" value="${title}" />
            <jsp:param name="totalPages" value="1" />
        </jsp:include>
    </div>
</main>

<jsp:include page="components/footer.jsp" />

</body>
</html>
