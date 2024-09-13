<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html>
<head>
    <link rel="icon" href="<c:out value='${pageContext.request.contextPath}/resources/favicon.ico' />" type="image/x-icon"/>
    <link href="<c:out value='${pageContext.request.contextPath}/css/landing.css' />" rel="stylesheet"/>
    <title><c:out value="${query}"/></title>
</head>
<body>
<jsp:include page="components/navbar.jsp">
    <jsp:param name="current" value="home"/>
</jsp:include>
<main>
    <div>
        <c:if test="${user_data != null}">
            <div class="button-position">
                <a href="<c:out value='${pageContext.request.contextPath}/createThread' />">
                    <button class="ask-question-button">Ask question</button>
                </a>
            </div>
        </c:if>

        <section class="questions-list">
            <h2 class="featured"><c:out value="${query}"/></h2>

            <c:forEach var="thread" items="${threads}">
                <c:set var="thread_tags" value="placeholder" scope="request" />
                <jsp:include page="components/thread.jsp" >
                    <jsp:param name="id" value="${thread.id}" />
                    <jsp:param name="title" value="${thread.title}" />
                    <jsp:param name="body" value="${thread.body}" />
                    <jsp:param name="username" value="${thread.user.username}" />
                    <jsp:param name="linked" value="true" />
                    <jsp:param name="answered" value="${thread.correct != 0}" />
                </jsp:include>
            </c:forEach>

            <br>

            <jsp:include page="components/paging.jsp" >
                <jsp:param name="urlPath" value="" />
                <jsp:param name="totalPages" value="<c:out value='${totalPages}' />" />
            </jsp:include>
        </section>
    </div>

</main>

<jsp:include page="components/footer.jsp" />

</body>
</html>