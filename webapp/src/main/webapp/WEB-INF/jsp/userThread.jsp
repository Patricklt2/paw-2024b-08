<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<jsp:include page="components/navbar.jsp" />
<html>
<head>
    <link href="<c:out value='${pageContext.request.contextPath}'/>/css/userthread.css" rel="stylesheet"/>
</head>
<body>
<title><c:out value="${thread.title}"/></title>
<main>
    <section class="questions-list">
        <article class="question">
            <div class="left-side">
                <img class="tick" src="<c:out value='${pageContext.request.contextPath}'/>/resources/in-progress-tick.png" alt="tick">
            </div>
            <div class="right-side">
                <h2><a><c:out value="${thread.title}"/></a></h2>
                <p><c:out value="${thread.body}"/></p>
                <div class="meta-info">
                    <span>Asked by <c:out value="${thread.user.username}"/></span>
                </div>
                <div class="tags-container">
                    <c:forEach var="tag" items="${thread.tags}">
                        <span class="tag">#<c:out value="${tag.tag}"/></span>
                    </c:forEach>
                </div>
            </div>
        </article>

        <c:forEach var="answer" items="${answers}">
            <article class="answer">
                <div class="answer-content">
                    <p><c:out value="${answer.body}"/></p>
                </div>
                <div class="answer-meta">
                    <c:choose>
                        <c:when test="${thread.correct == answer.id}">
                            <img height="32px" width="32px" src="<c:out value='${pageContext.request.contextPath}'/>/resources/tick.png"/>
                        </c:when>
                        <c:otherwise>
                            <form method="post" action="<c:out value='${pageContext.request.contextPath}'/>/thread/<c:out value='${thread.id}'/>">
                                <input type="hidden" value="<c:out value='${answer.id}'/>" name="selectedAnswer"/>
                                <button class="answer-button">Mark as correct</button>
                            </form>
                        </c:otherwise>
                    </c:choose>
                    <div class="meta-info">
                        <span>Asked by <c:out value="${answer.user.username}"/></span>
                    </div>
                </div>
            </article>
        </c:forEach>

        <div class="button-position">
            <a href="javascript:void(0);" class="add-answer-button" onclick="openModal()">Add answer</a>
        </div>
        <div id="answerModal" class="modal">
            <div class="modal-content">
                <span class="close" onclick="closeModal()">&times;</span>
                <jsp:include page="components/postAnswerForm.jsp">
                    <jsp:param name="threadId" value="<c:out value='${thread.id}'/>"/>
                </jsp:include>
            </div>
        </div>
    </section>
</main>
<jsp:include page="components/footer.jsp" />
</body>
</html>

<script>
    function openModal() {
        document.getElementById("answerModal").style.display = "block";
    }

    function closeModal() {
        document.getElementById("answerModal").style.display = "none";
    }

    // Close the modal if clicked outside of it
    window.onclick = function(event) {
        const modal = document.getElementById("answerModal");
        if (event.target == modal) {
            modal.style.display = "none";
        }
    }

    window.onload = function() {
        const showModal = '<c:out value="${showModal}"/>';
        if (showModal === 'true') {
            openModal();
        }
    }
</script>