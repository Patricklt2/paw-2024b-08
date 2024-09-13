<%-- Usage --%>
<%--
<c:set var="thread_tags" value="${thread.tags}" scope="request" />
<jsp:include page="components/thread.jsp" >
    <jsp:param name="id" value="123" />
    <jsp:param name="title" value="La pregunta del año" />
    <jsp:param name="body" value="Necesito saber cuál es la pregunta del año" />
    <jsp:param name="username" value="ITBA" />

    <jsp:param name="linked" value="true" />
    <!-- ${thread.complete != 0}, for some JSP reason it isn't null -->
    <jsp:param name="answered" value="false" />
</jsp:include>
--%>

<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>

<link rel="stylesheet" href="<c:out value='${pageContext.request.contextPath}/css/components/thread.css' />">

<article class="question">
    <div class="left-side">
        <c:choose>
            <c:when test="${param.answered}">
                <img class="tick" src="<c:out value='${pageContext.request.contextPath}/resources/tick.png' />" alt="tick" />
            </c:when>
            <c:otherwise>
                <img class="tick-progress" src="<c:out value='${pageContext.request.contextPath}/resources/in-progress-tick.png' />" alt="tick-in-progress" />
            </c:otherwise>
        </c:choose>
        <c:choose>
            <c:when test="${param.current == 'home'}">
                <img class="comment" src="${pageContext.request.contextPath}/resources/comment.png" alt="tick" />
                <p class="comment-count">8</p>
            </c:when>
            <c:otherwise>
                <img class="comment-alternate" src="${pageContext.request.contextPath}/resources/comment.png" alt="tick" />
                <p class="comment-count">8</p>
            </c:otherwise>
        </c:choose>
    </div>
    <div class="right-side">
        <h2 class="thread-title-grid">
            <c:choose>
                <c:when test="${param.linked}">
                    <a href="<c:out value='${pageContext.request.contextPath}/thread/${param.id}' />" class="q-title linked">
                        <c:out value="${param.title}" />
                    </a>
                </c:when>
                <c:otherwise>
                    <a class="q-title">
                        <c:out value="${param.title}" />
                    </a>
                </c:otherwise>
            </c:choose>
        </h2>
        <c:choose>
            <c:when test="${param.current == 'home'}">
            </c:when>
            <c:otherwise>
                <p class="question-content">
                    <c:out value="${param.body}" />
                </p>
            </c:otherwise>
        </c:choose>
        <div class="thread-tags-container">
            <c:forEach var="tag" items="${requestScope.thread_tags}">
                <a href="<c:out value='${pageContext.request.contextPath}/tags?t=${tag.tag}' />" class="tag">
                    #<c:out value="${tag.tag}" />
                </a>
            </c:forEach>
        </div>
    </div>
    <c:choose>
        <c:when test="${param.current == 'home'}">
            <div class="right-info">
                <span>Asked by</span>
                <span><c:out value="${param.username}" /></span>
            </div>
        </c:when>
        <c:otherwise>
            <div class="right-info-alternate">
                <span>Asked by</span>
                <span><c:out value="${param.username}" /></span>
            </div>
        </c:otherwise>
    </c:choose>

</article>


<%-- <article class="question">
    <div class="left-side">
        <img class="tick" src="${pageContext.request.contextPath}/resources/tick.png" alt="tick">
        <img class="comment" src="${pageContext.request.contextPath}/resources/comment.png" alt="comment">
    </div>
    <div class="right-side">
        <h2>
            <a href="${pageContext.request.contextPath}/thread/${thread.id}" class="q-title">
                <c:out value="${thread.title}" />
            </a>
        </h2>
        <p><c:out value="${thread.body}" /></p>
        <div class="meta-info">
            <span>Asked by <c:out value="${param.username}" /></span>
        </div>
    </div>
</article> --%>
