<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<link rel="stylesheet" href="${pageContext.request.contextPath}/css/components/answer.css">

<article class="answer">
    <div class="answer-content">
        <div class="${param.userData != null ? "meta-info" : "meta-info-padded"}">
            <div id="date-container-<c:out value='${param.id}' />" data-date="<c:out value='${param.createdAt}' />"></div>
            <a href="<c:out value='${pageContext.request.contextPath}/user/${param.username}' />">
                <spring:message code="page.thread.answerer" arguments="${param.username}" htmlEscape="true" />
            </a>
            <br/>
            <span>
                <spring:message code="page.thread.votecount" arguments="${requestScope.votesCount}" htmlEscape="true"/>
            </span>
        </div>
        <p>
            <c:out value="${param.body}" />
        </p>
    </div>
    <div class="answer-meta">
        <div class="answer-right-side">
            <div class="answer-options">
                <button class="options-button" aria-label="Options">
                    &#x22EE;
                </button>
                <div class="options-menu">
                    <button class="report-answer-button" onclick="openReportModal('${pageContext.request.contextPath}/thread/${param.threadId}/answer/${param.id}/reportAnswer')"> <spring:message code="page.answer.report"/></button>
                </div>
            </div>
        </div>
        <c:choose>
            <c:when test="${param.isCorrect}">
                <img class="correct-answer" height="32px" width="32px" src="${pageContext.request.contextPath}/resources/tick.png"/>
            </c:when>
            <c:when test="${param.userData != null && param.threadOwner == param.userDataId && param.level == 0}">
                <form method="post" action="<c:out value='${pageContext.request.contextPath}/thread/${param.threadId}/answer/${param.id}' />">
                    <input type="hidden" value="<c:out value='${param.id}' />" name="selectedAnswer"/>
                    <button class="answer-button">
                        <spring:message code="page.thread.correct" />
                    </button>
                </form>
            </c:when>
        </c:choose>
        <div class="answer-bottom-right">
        <c:choose>
            <c:when test='${param.isUpvoted}'>
                <form method="post" action="<c:out value='${pageContext.request.contextPath}/thread/${param.threadId}/remove-upvote/${param.id}'/>">
                    <input type="hidden"/>
                    <button class="${param.answerRedirectionButton ? "icon-button" : "icon-button-reply"}">
                        <i class="fas fa-thumbs-up"></i>
                    </button>
                </form>
            </c:when>
            <c:otherwise>
                <form method="post" action="<c:out value='${pageContext.request.contextPath}/thread/${param.threadId}/upvote/${param.id}'/>">
                    <input type="hidden"/>
                    <button class="${param.answerRedirectionButton ? "icon-button" : "icon-button-reply"}">
                        <i class="far fa-thumbs-up"></i>
                    </button>
                </form>
            </c:otherwise>
        </c:choose>
        <c:choose>
            <c:when test="${param.answerRedirectionButton}">
                <div class="comment-section">
                    <a href="<c:out value='${pageContext.request.contextPath}/thread/${param.threadId}/answer/${param.id}' />">
                        <img class="comment" src="${pageContext.request.contextPath}/resources/comment.png" alt="comment" />
                    </a>
                    <p class="comment-count-answer"><c:out value="${param.replyCount}"/></p>
                </div>
            </c:when>
        </c:choose>
    </div>
    </div>
    <div class="attachments">
        <c:forEach var="id" items="${requestScope.answerAttachments}">
            <img src="<c:out value='${pageContext.request.contextPath}/api/images/${id}' />" alt="attachment" class="attachment" />
        </c:forEach>
    </div>
</article>

<script>
    document.addEventListener("DOMContentLoaded", function() {
        const dateContainer = document.querySelectorAll("#date-container-<c:out value='${param.id}' />");

        dateContainer.forEach(e => {
            const dateStr = e.getAttribute("data-date");
            const date = new Date(dateStr);

            const options = { year: 'numeric', month: 'short', day: 'numeric' };
            const formattedDate = date.toLocaleDateString('en-US', options);

            e.innerHTML = formattedDate;
        });
    });
</script>

