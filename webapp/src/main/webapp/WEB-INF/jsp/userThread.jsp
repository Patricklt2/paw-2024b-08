<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!DOCTYPE html>
<html>
<head>
    <link href="<c:out value='${pageContext.request.contextPath}/css/userthread.css' />" rel="stylesheet"/>
    <title><c:out value="${thread.title}"/></title>
</head>
<body>
<jsp:include page="components/navbar.jsp">
    <jsp:param name="current" value="home"/>
</jsp:include>
<main>
    <jsp:include page="components/navbar.jsp">
        <jsp:param name="current" value="thread"/>
    </jsp:include>
    <section class="questions-list">
        <c:set var="thread_tags" value="${thread.tags}" scope="request" />
        <jsp:include page="components/thread.jsp" >
            <jsp:param name="id" value="<c:out value='${thread.id}' />" />
            <jsp:param name="title" value="<c:out value='${thread.title}' />" />
            <jsp:param name="body" value="<c:out value='${thread.body}' />" />
            <jsp:param name="username" value="<c:out value='${thread.user.username}' />" />

            <jsp:param name="linked" value="false" />
            <jsp:param name="answered" value="<c:out value='${thread.correct != 0}' />" />
        </jsp:include>

        <c:forEach var="answer" items="${answers}">
            <article class="answer">
                <div class="answer-content">
                    <div class="meta-info">
                        <span>Answer by <c:out value="${answer.user.username}" />:</span>
                    </div>
                    <p><c:out value="${answer.body}" /></p>
                </div>
                <div class="answer-meta">
                    <c:choose>
                        <c:when test="${thread.correct == answer.id}">
                            <img height="32px" width="32px" src="<c:out value='${pageContext.request.contextPath}/resources/tick.png' />"/>
                        </c:when>
                        <c:when test="${user_data != null && thread.user.id == user_data.id}">
                            <form method="post" action="<c:out value='${pageContext.request.contextPath}/thread/${thread.id}' />">
                                <input type="hidden" value="<c:out value='${answer.id}' />" name="selectedAnswer"/>
                                <button class="answer-button">Mark as correct</button>
                            </form>
                        </c:when>
                    </c:choose>
                </div>
            </article>
        </c:forEach>

        <c:if test="${!user_replied}">
            <div class="button-position">
                <a href="javascript:void(0);" class="add-answer-button" onclick="openModal()">Add answer</a>
            </div>

            <div id="answerModal" class="modal">
                <div class="modal-content">
                    <span class="close" onclick="closeModal()">&times;</span>
                    <jsp:include page="components/postAnswerForm.jsp">
                        <jsp:param name="threadId" value="<c:out value='${thread.id}' />"/>
                    </jsp:include>
                </div>
            </div>
        </c:if>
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