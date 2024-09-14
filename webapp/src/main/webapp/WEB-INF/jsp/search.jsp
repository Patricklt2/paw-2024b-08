<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html>
<head>
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <link href="${pageContext.request.contextPath}/css/landing.css" rel="stylesheet"/>
    <title>ITBA Exchange</title>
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

        <section class="questions-list">
            <h2 class="featured"><spring:message code="page.search.text.results" /></h2>

            <c:forEach var="thread" items="${threads}">
                <c:set var="thread_tags" value="placeholder" scope="request" />
                <jsp:include page="components/thread.jsp" >
                    <jsp:param name="id" value="${thread.thread.id}" />
                    <jsp:param name="title" value="${thread.thread.title}" />
                    <jsp:param name="body" value="${thread.thread.body}" />
                    <jsp:param name="username" value="${thread.thread.user.username}" />
                    <jsp:param name="closed" value="${thread.thread.isClosed}" />
                    <jsp:param name="answerCount" value="${thread.thread.answerCount}" />
                    <jsp:param name="showBody" value="false"/>
                    <jsp:param name="linked" value="true" />
                    <jsp:param name="answered" value="${thread.thread.correct != 0}" />
                </jsp:include>
            </c:forEach>

            <br>

            <jsp:include page="components/paging.jsp" >
                <jsp:param name="urlPath" value="" />
                <jsp:param name="totalPages" value="${totalPages}" />
            </jsp:include>
        </section>
    </div>

</main>

<jsp:include page="components/footer.jsp" />

</body>
</html>