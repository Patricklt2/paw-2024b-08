<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="navbar.jsp" />
<!DOCTYPE html>
<html lang="en">
<head>
    <link href="${pageContext.request.contextPath}/css/styles.css" rel="stylesheet"/>
</head>
<body>
<main>
    <div>
        <div class="button-position">
            <a href="${pageContext.request.contextPath}/createThread">
            <button class="ask-question-button"> Ask question </button>
            </a>
        </div>
        <section class="questions-list">
        <h1 class="featured">Featured Questions</h1>
        <c:forEach var="thread" items="${userthread}">

            <article class="question">
                <div class="question-header">
                    <img class="tick" src="${pageContext.request.contextPath}/resources/tick.png" alt="tick">
                    <h2><a>${thread.title}</a></h2>
                </div>
                <div class="comment-section">
                    <img class="comment" src="${pageContext.request.contextPath}/resources/comment.png" alt="comment">
                    <p>${thread.body}</p>
                </div>
                <div class="meta-info">
                    <span>Asked by ${thread.userId}</span>
                </div>
            </article>

        </c:forEach>
    </section>
    </div>
</main>

<footer>
    <p>&copy; 2024 ITBA Exchange. All rights reserved.</p>
</footer>

</body>
</html>
