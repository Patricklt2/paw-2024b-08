<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html lang="<spring:message code='misc.language.code' />">
<head>
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <link href="${pageContext.request.contextPath}/css/components/thread.css" rel="stylesheet"/>
    <link href="${pageContext.request.contextPath}/css/userthread.css" rel="stylesheet"/>
    <link href="${pageContext.request.contextPath}/css/userAnswer.css" rel="stylesheet"/>
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css" rel="stylesheet">
    <link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined" rel="stylesheet">
    <title><c:out value="${thread.title}"/></title>
    <script src="${pageContext.request.contextPath}/js/forms.js" defer></script>
</head>
<body>
<jsp:include page="components/navbar.jsp">
    <jsp:param name="current" value="thread"/>
</jsp:include>

<main>

    <form method="get" action="<c:out value='${pageContext.request.contextPath}/thread/${thread.id}' />">
        <button class="go-back-button" type="submit"><i class="material-icons">arrow_back</i><spring:message code="page.goBack"/></button>
    </form>

    <c:if test="${thread.isClosed}">
        <div class="thread-info">
            <spring:message code="page.thread.closed.info" />
        </div>
    </c:if>

    <div class="original-answer">
        <c:set var="answerAttachments" value="${originalAnswer.attachments}" scope="request" />
        <c:set var="votesCount" value="${originalAnswer.votesCount}" scope="request" />
        <jsp:include page="components/answer.jsp" >
            <jsp:param name="id" value="${originalAnswer.id}" />
            <jsp:param name="body" value="${originalAnswer.body}" />
            <jsp:param name="username" value="${originalAnswer.user.username}" />
            <jsp:param name="threadId" value="${thread.id}" />
            <jsp:param name="threadOwner" value="${thread.user.id}"/>
            <jsp:param name="isCorrect" value="${originalAnswer.id == thread.correct.id}"/>
            <jsp:param name="isUpvoted" value="${upvotedAnswers.contains(originalAnswer.id)}" />
            <jsp:param name="level" value="${originalAnswer.level}"/>
            <jsp:param name="userData" value="${user_data}" />
            <jsp:param name="userDataId" value="${user_data.id}" />
            <jsp:param name="thread" value="${thread}" />
            <jsp:param name="answerRedirectionButton" value="${false}"/>
            <jsp:param name="createdAt" value="${originalAnswer.createdAt}"/>
        </jsp:include>
    </div>

    <div class="answer-list">
        <c:forEach var="answer" items="${answerAnswers}">
            <div class="nested-answer">
                <c:set var="votesCount" value="${answer.votesCount}" scope="request" />
                <c:set var="answerAttachments" value="${answer.attachments}" scope="request" />
                <jsp:include page="components/answer.jsp" >
                    <jsp:param name="id" value="${answer.id}" />
                    <jsp:param name="body" value="${answer.body}" />
                    <jsp:param name="username" value="${answer.user.username}" />
                    <jsp:param name="threadId" value="${thread.id}" />
                    <jsp:param name="threadOwner" value="${thread.user.id}"/>
                    <jsp:param name="isCorrect" value="${answer.id == thread.correct.id}"/>
                    <jsp:param name="isUpvoted" value="${upvotedAnswers.contains(answer.id)}" />
                    <jsp:param name="level" value="${answer.level}"/>
                    <jsp:param name="userData" value="${user_data}" />
                    <jsp:param name="userDataId" value="${user_data.id}" />
                    <jsp:param name="thread" value="${thread}" />
                    <jsp:param name="answerRedirectionButton" value="${false}"/>
                    <jsp:param name="createdAt" value="${answer.createdAt}"/>
                </jsp:include>
            </div>
        </c:forEach>
    </div>

    <c:choose>
        <c:when test="${user != null && !user.isBlocked && !thread.isClosed}">
            <div class="button-position">
                <a href="javascript:void(0);" class="add-answer-button-answer-view" onclick="openModal()">
                    <spring:message code="page.thread.reply" />
                </a>
            </div>
        </c:when>
    </c:choose>

    <div id="reportModal" class="modal" style="display:none">
        <div class="modal-content">
            <span class="close" onclick="closeReportModal()">&times;</span>
            <jsp:include page="components/reportForm.jsp">
                <jsp:param name="postPath" value="${param.postPath}"/>
            </jsp:include>
        </div>
    </div>

    <div id="answerModal" class="modal">
        <div class="modal-content">
            <span class="close" onclick="closeModal()">&times;</span>
            <jsp:include page="components/postAnswerForm.jsp">
                <jsp:param name="postPath" value="thread/${thread.id}/answer/${originalAnswer.id}/postAnswer"/>
            </jsp:include>
        </div>
    </div>

    <jsp:include page="components/paging.jsp" >
        <jsp:param name="urlPath" value="thread/${thread.id}/answer/${originalAnswer.id}" />
        <jsp:param name="totalPages" value="${pagination.totalPages}" />
        <jsp:param name="searchParam" value="page" />
    </jsp:include>

</main>
</body>
<script>

    function openModal() {
        document.getElementById("answerModal").style.display = "block";
    }

    function closeModal() {
        document.getElementById("answerModal").style.display = "none";
    }

    function openReportModal(postPath) {
        const reportModal = document.getElementById('reportModal');

        const form = reportModal.querySelector('form');
        form.action = postPath;

        reportModal.style.display = 'block';
    }

    function closeReportModal() {
        const reportModal = document.getElementById('reportModal');

        reportModal.style.display = 'none';
    }
</script>
</html>

