<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<jsp:include page="navbar.jsp" />
<html>
<head>
    <link href="${pageContext.request.contextPath}/css/userthread.css" rel="stylesheet"/>
</head>
<body>
<title>${thread.title}</title>
<main>
    <div class="button-position">
        <a href="${pageContext.request.contextPath}/thread/${thread.id}/postAnswer">
            <button class="add-answer-button"> Add answer </button>
        </a>
    </div>
    <section class="questions-list">
        <article class="question">
            <div class="left-side">
                <img class="tick" src="${pageContext.request.contextPath}/resources/tick.png" alt="tick">
            </div>
            <div class="right-side">
                <h2><a>${thread.title}</a></h2>
                <p>${thread.body}</p>
                <div class="meta-info">
                    <span>Asked by ${thread.userId}</span>
                </div>
                <div class="tags-container">
                    <c:forEach var="tag" items="${thread.tags}">
                        <span class="tag">#${tag.tag}</span>
                    </c:forEach>
                </div>
            </div>
        </article>
        <c:forEach var="answer" items="${answers}">
            <article class="answer">
                <div class="answer-content">
                    <p>${answer.body}</p>
                </div>
                <div class="answer-meta">
                    <a href="#" class="answer-button">Mark as correct</a>
                    <div class="meta-info">
                        <span>Answer by ${answer.userId}</span>
                    </div>
                </div>
            </article>
        </c:forEach>
    </section>
</main>
<jsp:include page="footer.jsp" />
</body>
</html>



