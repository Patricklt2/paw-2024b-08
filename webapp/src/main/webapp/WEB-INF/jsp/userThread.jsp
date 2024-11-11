<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html lang="<spring:message code='misc.language.code' />">
<head>
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <link href="${pageContext.request.contextPath}/css/userthread.css" rel="stylesheet"/>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css">

    <title><c:out value="${thread.title}"/></title>
    <script src="${pageContext.request.contextPath}/js/forms.js" defer></script>
</head>
<body>
<jsp:include page="components/navbar.jsp">
    <jsp:param name="current" value="thread"/>
</jsp:include>
<main>
    <section class="questions-list">
        <div class="thread-container">
            <div class="thread-controls">
                <c:choose>
                    <c:when test="${ownsThread and !thread.isHidden}">
                        <div>
                            <div id="deletePopup" class="modal">
                                <div class="modal-content">
                                    <span class="close" onclick="closeDeletePopup()">&times;</span>
                                    <h2 style="margin:0px"><spring:message code="page.thread.delete" /></h2>
                                    <p><spring:message code="page.thread.delete.confirm" /></p>
                                    <form class="delete-content" method="post" action="<c:out value='${pageContext.request.contextPath}/thread/${thread.id}/delete'/>">
                                        <button class="close-delete-modal-button" type="submit"><spring:message code="page.thread.delete"/></button>
                                    </form>
                                    <button class="close-delete-modal-button" onclick="closeDeletePopup()"><spring:message code="page.thread.cancel"/></button>
                                </div>
                            </div>
                        </div>
                        <c:choose>
                            <c:when test="${!thread.isClosed}">
                                <div>
                                    <div id="closePopup" class="modal">
                                        <div class="modal-content">
                                            <span class="close" onclick="closeClosePopup()">&times;</span>
                                            <h2 style="margin:0px"><spring:message code="page.thread.close" /></h2>
                                            <p><spring:message code="page.thread.close.confirm" /></p>
                                            <form class="close-content" method="post" action="<c:out value='${pageContext.request.contextPath}/thread/${thread.id}/close'/>">
                                                <button class="close-delete-modal-button" type="submit"><spring:message code="page.thread.close"/></button>
                                            </form>
                                            <button class="close-delete-modal-button" onclick="closeClosePopup()"><spring:message code="page.thread.cancel"/></button>
                                        </div>
                                    </div>
                                </div>
                            </c:when>
                        </c:choose>
                    </c:when>
                </c:choose>
            </div>


        <c:set var="thread_tags" value="${thread.tags}" scope="request" />
        <c:set var="thread_attachments" value="${thread.attachments}" scope="request" />
        <jsp:include page="components/thread.jsp" >
            <jsp:param name="id" value="${thread.id}" />
            <jsp:param name="title" value="${thread.title}" />
            <jsp:param name="body" value="${thread.body}" />
            <jsp:param name="username" value="${thread.user.username}" />
            <jsp:param name="ownsThread" value="${ownsThread}" />
            <jsp:param name="closed" value="${thread.isClosed}" />
            <jsp:param name="hidden" value="${thread.isHidden}" />
            <jsp:param name="isClosed" value="${thread.isClosed}" />
            <jsp:param name="answerCount" value="${thread.answerCount}" />
            <jsp:param name="hidden" value="${thread.isHidden}" />
            <jsp:param name="showBody" value="true"/>
            <jsp:param name="linked" value="false" />
            <jsp:param name="ranking" value="${thread.user.position}" />
            <jsp:param name="answered" value="${thread.correct != null}" />
            <jsp:param name="createdAt" value="${thread.createdAt}" />
            <jsp:param name="profilePicture" value="${thread.user.profilePicture}" />
        </jsp:include>
        </div>

        <c:if test="${thread.isClosed}">
            <div class="thread-info">
                <spring:message code="page.thread.closed.info" />
            </div>
        </c:if>

        <div class="button-and-sort-container">
            <div class="button-position">
            <c:if test="${!user_replied and !thread.isHidden and !thread.isClosed and !user_data.isBlocked}">
                <a href="javascript:void(0);" class="add-answer-button" onclick="openModal()">
                    <spring:message code="page.thread.reply" />
                </a>

                <div id="answerModal" class="modal">
                    <div class="modal-content">
                        <span class="close" onclick="closeModal()">&times;</span>
                        <jsp:include page="components/postAnswerForm.jsp">
                            <jsp:param name="postPath" value="thread/${thread.id}/postAnswer"/>
                        </jsp:include>
                    </div>
                </div>
            </c:if>
            <c:if test="${user_data.isBlocked}">
                <a href="${pageContext.request.contextPath}/banned" class="add-answer-button blocked-user">
                    <spring:message code="page.thread.reply" />
                </a>
            </c:if>
            </div>
            <form id="answer-search" class="answer-search" action="<c:out value='${pageContext.request.contextPath}/thread/${thread.id}' />" method="get">
                <div class="sort-button-container">
                    <select name="order" class="sorting-button" id="sortButton" onchange="this.form.submit()">
                        <option value="newest" ${(empty param.order || param.order == 'newest') ? 'selected': ''}><spring:message code="filter.newest" /></option>
                        <option value="oldest" ${param.order == 'oldest' ? 'selected': ''}><spring:message code="filter.oldest" /></option>
                        <option value="most_votes" ${(empty param.order || param.order == 'most_votes') ? 'selected': ''}><spring:message code="filter.votes.most" /></option>
                        <option value="least_votes" ${param.order == 'least_votes' ? 'selected': ''}><spring:message code="filter.votes.least" /></option>
                    </select>
                </div>
            </form>
        </div>

        <c:forEach var="answer" items="${answers}">
            <c:set var="answerAttachments" value="${answer.attachments}" scope="request" />
            <c:set var="votesCount" value="${answer.votesCount}" scope="request" />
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
                <jsp:param name="replyCount" value="${answer.replies.size()}" />
                <jsp:param name="answerRedirectionButton" value="${true}"/>
                <jsp:param name="createdAt" value="${answer.createdAt}"/>
            </jsp:include>
        </c:forEach>

        <jsp:include page="components/paging.jsp" >
            <jsp:param name="urlPath" value="thread/${thread.id}" />
            <jsp:param name="totalPages" value="${pagination.totalPages}" />
            <jsp:param name="searchParam" value="page" />
        </jsp:include>

        <div id="reportModal" class="modal" style="display:none">
            <div class="modal-content">
                <span class="close" onclick="closeReportModal()">&times;</span>
                <jsp:include page="components/reportForm.jsp">
                    <jsp:param name="postPath" value="${param.postPath}"/>
                </jsp:include>
            </div>
        </div>
    </section>
</main>
<jsp:include page="components/footer.jsp" />
</body>

<script>
    function openModal() {
        document.getElementById("answerModal").style.display = "block";
    }

    function closeModal() {
        document.getElementById("answerModal").style.display = "none";
    }

    function openDeletePopup() {
        document.getElementById("deletePopup").style.display = "block";
    }

    function closeDeletePopup() {
        document.getElementById("deletePopup").style.display = "none";
    }

    function openClosePopup() {
        document.getElementById("closePopup").style.display = "block";
    }

    function closeClosePopup() {
        document.getElementById("closePopup").style.display = "none";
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
</html>
