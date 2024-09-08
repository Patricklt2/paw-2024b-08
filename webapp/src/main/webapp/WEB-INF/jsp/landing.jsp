<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<!DOCTYPE html>

<html>
<head>
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <link href="${pageContext.request.contextPath}/css/landing.css" rel="stylesheet"/>
    <title>ITBA Exchange</title>
</head>
<body>
<main>
    <jsp:include page="navbar.jsp" />
    <div>
        <div class="button-position">
            <a href="${pageContext.request.contextPath}/createThread">
            <button class="ask-question-button"> Ask question </button>
            </a>
        </div>
        <section class="questions-list">
            <h2 class="featured">Recent Questions</h2>
            <c:forEach var="thread" items="${userthread}">

                <article class="question">
                    <div class="left-side">
                        <img class="tick" src="${pageContext.request.contextPath}/resources/in-progress-tick.png" alt="tick">
                        <img class="comment" src="${pageContext.request.contextPath}/resources/comment.png" alt="comment">
                    </div>
                    <div class="right-side">
                        <h2><a href="${pageContext.request.contextPath}/thread/${thread.id}" class="q-title">${thread.title}</a></h2>
                        <p>${thread.body}</p>
                        <div class="meta-info">
                            <span>Asked by ${thread.user.username}</span>
                        </div>
                    </div>
                </article>

            </c:forEach>

            <jsp:include page="components/paging.jsp" >
                <jsp:param name="urlPath" value="" />
                <jsp:param name="totalPages" value="${totalPages}" />
            </jsp:include>
        </section>
    </div>
</main>

<jsp:include page="footer.jsp" />

</body>
</html>
