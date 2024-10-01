<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html lang="<spring:message code='misc.language.code' />">
<head>
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <link href="${pageContext.request.contextPath}/css/landing.css" rel="stylesheet"/>
    <title><spring:message code="misc.app.name" /></title>
</head>
<body>
<jsp:include page="components/navbar.jsp">
    <jsp:param name="current" value="home"/>
</jsp:include>
<main>
    <div>
        <c:if test="${user_data != null}">
            <div class="button-position">
                <c:choose>
                    <c:when test="${hasUserRole}">
                        <a href="${pageContext.request.contextPath}/createThread">
                            <button class="ask-question-button"><spring:message code="page.landing.ask" /></button>
                        </a>
                    </c:when>
                </c:choose>
            </div>
        </c:if>

        <section class="questions-list">
            <h2 class="featured"><spring:message code="page.landing.featured" /></h2>

            <c:forEach var="thread" items="${userthread}">
                <c:set var="thread_tags" value="${thread.tags}" scope="request" />
                <jsp:include page="components/thread.jsp" >
                    <jsp:param name="id" value="${thread.id}" />
                    <jsp:param name="title" value="${thread.title}" />
                    <jsp:param name="body" value="${thread.body}" />
                    <jsp:param name="username" value="${thread.user.username}" />
                    <jsp:param name="closed" value="${thread.isClosed}" />
                    <jsp:param name="answerCount" value="${thread.answerCount}" />
                    <jsp:param name="createdAt" value="${thread.createdAt}" />
                    <jsp:param name="showBody" value="false"/>
                    <jsp:param name="linked" value="true" />
                    <jsp:param name="answered" value="${thread.correct != null}" />
                </jsp:include>
            </c:forEach>

            <br>

            <jsp:include page="components/paging.jsp" >
                <jsp:param name="urlPath" value="" />
                <jsp:param name="totalPages" value="${pagination.totalPages}" />
                <jsp:param name="searchParam" value="page" />
            </jsp:include>
        </section>
    </div>

</main>

<jsp:include page="components/footer.jsp" />

<c:if test="${param.registered != null}">
    <spring:message code="components.toast.email" var="email" htmlEscape="true" />
    <jsp:include page="components/toast.jsp">
        <jsp:param name="color" value="white" />
        <jsp:param name="bg_color" value="#3F51B5" />
        <jsp:param name="body" value="${email}" />
    </jsp:include>
</c:if>

<c:if test="${param.verified != null}">
    <spring:message code="components.toast.verified" var="verified" htmlEscape="true" />
    <jsp:include page="components/toast.jsp">
        <jsp:param name="color" value="white" />
        <jsp:param name="bg_color" value="#4CAF50" />
        <jsp:param name="body" value="${verified}" />
    </jsp:include>
</c:if>

<c:if test="${param.deleted != null}">
    <spring:message code="components.toast.deleted" var="deleted" htmlEscape="true" />
    <jsp:include page="components/toast.jsp">
        <jsp:param name="color" value="white" />
        <jsp:param name="bg_color" value="#3F51B5" />
        <jsp:param name="body" value="${deleted}" />
    </jsp:include>
</c:if>

</body>
</html>
