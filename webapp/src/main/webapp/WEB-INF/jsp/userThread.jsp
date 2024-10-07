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
                    <c:when test="${ownsThread}">
                        <div>
                            <a href="javascript:void(0);" class="delete-thread-button" onclick="openDeletePopup()">
                                <spring:message code="page.thread.delete" />
                            </a>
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
                            <c:when test="${!isThreadClosed}">
                                <div>
                                    <a href="javascript:void(0);" class="delete-thread-button" onclick="openClosePopup()">
                                        <spring:message code="page.thread.close" />
                                    </a>
                                    <div id="closePopup" class="modal">
                                        <div class="modal-content">
                                            <span class="close" onclick="closeClosePopup()">&times;</span>
                                            <h2 style="margin:0px"><spring:message code="page.thread.close" /></h2>
                                            <p><spring:message code="page.thread.close.confirm"></spring:message></p>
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
            <jsp:param name="isClosed" value="${thread.isClosed}" />
            <jsp:param name="answerCount" value="${thread.answerCount}" />
            <jsp:param name="hidden" value="${thread.isHidden}" />
            <jsp:param name="showBody" value="true"/>
            <jsp:param name="linked" value="false" />
            <jsp:param name="answered" value="${thread.correct != null}" />
            <jsp:param name="createdAt" value="${thread.createdAt}" />
        </jsp:include>
        </div>

        <div class="button-and-sort-container">
            <div class="button-position">
            <c:if test="${!user_replied and !isThreadClosed}">
                <a href="javascript:void(0);" class="add-answer-button" onclick="openModal()">
                    <spring:message code="page.thread.reply" />
                </a>

                <div id="answerModal" class="modal">
                    <div class="modal-content">
                        <span class="close" onclick="closeModal()">&times;</span>
                        <jsp:include page="components/postAnswerForm.jsp">
                            <jsp:param name="threadId" value="${thread.id}"/>
                        </jsp:include>
                    </div>
                </div>
            </c:if>
            </div>
            <form id="answer-search" class="answer-search" action="<c:out value='${pageContext.request.contextPath}/thread/${thread.id}' />" method="get">
                <div class="sort-button-container">
                    <select name="order" class="sorting-button" id="sortButton" onchange="this.form.submit()">
                        <option value="newest" ${(empty param.order || param.order == 'newest') ? 'selected': ''}>Newest</option>
                        <option value="oldest" ${param.order == 'oldest' ? 'selected': ''}>Oldest</option>
                    </select>
                </div>
            </form>
        </div>

        <c:forEach var="answer" items="${answers}">
            <article class="answer">
                <div class="answer-content">
                    <div class="${user_data != null ? "meta-info" : "meta-info-padded"}">
                        <span>
                            <spring:message code="page.thread.votecount" arguments="${answer.votesCount}" htmlEscape="true" />
                        </span>
                        <br />
                        <a href="${pageContext.request.contextPath}/user/${answer.user.username}">
                            <spring:message code="page.thread.answerer" arguments="${answer.user.username}" htmlEscape="true" />
                        </a>
                    </div>
                    <p>
                        <c:out value="${answer.body}" />
                    </p>
                </div>
                <div class="answer-meta">
                    <c:choose>
                        <c:when test='${upvotedAnswers.contains(answer.id)}'>
                            <form method="post" action="<c:out value='${pageContext.request.contextPath}/thread/${thread.id}/remove-upvote/${answer.id}'/>">
                                <input type="hidden"/>
                                <button class="icon-button">
                                    <i class="fas fa-thumbs-up"></i>
                                </button>
                            </form>
                        </c:when>
                        <c:otherwise>
                            <form method="post" action="<c:out value='${pageContext.request.contextPath}/thread/${thread.id}/upvote/${answer.id}'/>">
                                <input type="hidden"/>
                                <button class="icon-button">
                                    <i class="far fa-thumbs-up"></i>
                                </button>
                            </form>
                        </c:otherwise>
                    </c:choose>
                    <c:choose>
                        <c:when test="${thread.correct == answer.id}">
                            <img class="correct-answer" height="32px" width="32px" src="${pageContext.request.contextPath}/resources/tick.png"/>
                        </c:when>
                        <c:when test="${user_data != null && thread.user.id == user_data.id}">
                            <form method="post" action="<c:out value='${pageContext.request.contextPath}/thread/${thread.id}/selectAnswer' />">
                                <input type="hidden" value="<c:out value='${answer.id}' />" name="selectedAnswer"/>
                                <button class="answer-button">
                                    <spring:message code="page.thread.correct" />
                                </button>
                            </form>
                        </c:when>
                    </c:choose>
                    <div class="right-right-side">
                        <div class="answer-options">
                            <button class="options-button" aria-label="Options">
                                &#x22EE;
                            </button>
                            <div class="options-menu">
                                <button class="report-answer-button" onclick="openReportModal('${pageContext.request.contextPath}/thread/${thread.id}/answer/${answer.id}/reportAnswer')">Reportar respuesta</button>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="attachments">
                    <c:forEach var="id" items="${answer.attachments}">
                        <img src="<c:out value='${pageContext.request.contextPath}/api/images/${id}' />" alt="attachment" class="attachment" />
                    </c:forEach>
                </div>
            </article>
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
