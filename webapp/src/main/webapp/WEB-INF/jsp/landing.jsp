<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<!DOCTYPE html>

<html>
<head>
    <link rel="icon" href="<c:out value='${pageContext.request.contextPath}'/>/resources/favicon.ico" type="image/x-icon"/>
    <link href="<c:out value='${pageContext.request.contextPath}'/>/css/landing.css" rel="stylesheet"/>
    <title><c:out value="ITBA Exchange"/></title>
</head>
<body>
<main>
    <jsp:include page="components/navbar.jsp" />
    <div>
        <div class="button-position">
            <a href="<c:out value='${pageContext.request.contextPath}'/>/createThread">
                <button class="ask-question-button">Ask question</button>
            </a>
        </div>
        <section class="questions-list">
            <h2 class="featured"><c:out value="Recent Questions"/></h2>

            <c:forEach var="thread" items="${userthread}">
                <article class="question">
                    <div class="left-side">
                        <img class="tick" src="<c:out value='${pageContext.request.contextPath}'/>/resources/in-progress-tick.png" alt="tick">
                        <img class="comment" src="<c:out value='${pageContext.request.contextPath}'/>/resources/comment.png" alt="comment">
                    </div>
                    <div class="right-side">
                        <h2><a href="<c:out value='${pageContext.request.contextPath}'/>/thread/<c:out value='${thread.id}'/>" class="q-title">
                            <c:out value="${thread.title}"/>
                        </a></h2>
                        <p><c:out value="${thread.body}"/></p>
                        <div class="meta-info">
                            <span>Asked by <c:out value="${thread.user.username}"/></span>
                        </div>
                    </div>
                </article>
            </c:forEach>

            <jsp:include page="components/paging.jsp">
                <jsp:param name="urlPath" value="<c:out value='${urlPath}'/>"/>
                <jsp:param name="totalPages" value="<c:out value='${totalPages}'/>"/>
            </jsp:include>
        </section>
    </div>
</main>

<jsp:include page="components/footer.jsp" />

</body>
</html>