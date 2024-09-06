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

    <section class="questions-list">
        <article class="question">
            <div class="left-side">
                <img class="tick" src="${pageContext.request.contextPath}/resources/tick.png" alt="tick">
            </div>
            <div class="right-side">
                <h2><a>${thread.title}</a></h2>
                <p>${thread.body}</p>
                <div class="meta-info">
                    <span>Asked by ${thread.user.username}</span>
                </div>
                <div class="tags-container">
                    <c:forEach var="tag" items="${thread.tags}">
                        <span class="tag">#${tag.tag}</span>
                    </c:forEach>
                </div>
            </div>
        </article>
        <div class="button-position">
            <a href="#answerModal" class="add-answer-button">Add answer</a>
        </div>
        <div id="answerModal" class="modal">
            <div class="modal-content">
                <a href="#" class="close">&times;</a>
                <form method="post" action="${pageContext.request.contextPath}/thread/${thread.id}/postAnswer">
                    <label>
                        <textarea name="body" id="body" placeholder="Type your answer here..." required></textarea>
                    </label>
                    <button type="submit" class="submit-answer-button">Submit</button>
                </form>
            </div>
        </div>
        <c:forEach var="answer" items="${answers}">
            <article class="answer">
                <div class="answer-content">
                    <p>${answer.body}</p>
                </div>
                <div class="answer-meta">
                    <c:choose>
                        <c:when test="${thread.correct == answer.id}">
                            <img height="42px" width="42px" src="${pageContext.request.contextPath}/resources/tick.png"/>
                        </c:when>
                        <c:otherwise>
                            <form method="post" action="${pageContext.request.contextPath}/thread/${thread.id}">
                                <input type="hidden" value="${answer.id}" name="selectedAnswer"/>
                                <button class="answer-button">Mark as correct</button>
                            </form>
                        </c:otherwise>
                    </c:choose>
                    <div class="meta-info">
                        <span>Asked by ${answer.user.username}</span>
                    </div>
                </div>
            </article>
        </c:forEach>
    </section>
</main>
<jsp:include page="footer.jsp" />
</body>
</html>



