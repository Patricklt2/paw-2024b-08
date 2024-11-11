<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<link rel="stylesheet" href="${pageContext.request.contextPath}/css/components/article.css">

<article class="article-container">
    <div class="${articleLocation == "articleList" ? 'article-header' : 'article-header-view'}">
        <h2 class="${articleLocation == "articleList" ? 'article-title' : 'article-headline'}">
            <c:choose>
                <c:when test="${param.linked}">
                    <a href="<c:out value='${pageContext.request.contextPath}/community/${param.community}/articles/${param.id}' />" class="title-link">
                        <c:out value="${param.title}" />
                    </a>
                </c:when>
                <c:otherwise>
                    <span><c:out value="${param.title}" /></span>
                </c:otherwise>
            </c:choose>
        </h2>
        <c:if test="${articleLocation == 'articleView'}">
            <div class="article-options">
                <button class="options-button" aria-label="Options">&#x22EE;</button>
                <div class="options-menu">
                    <button class="options-menu-button" onclick="openReportModal('<c:out value='${pageContext.request.contextPath}/community/${param.community}/articles/${param.id}/report' />')">
                        <spring:message code="community.thread.report"/>
                    </button>
                    <c:choose>
                        <c:when test="${param.owner}">
                            <button class="options-menu-button" onclick="openDeletePopup()">
                                <spring:message code="community.thread.delete"/>
                            </button>
                        </c:when>
                    </c:choose>
                </div>
            </div>
        </c:if>
    </div>

    <p class="${articleLocation == "articleList" ? 'article-content' : 'article-text'}"><c:out value="${param.body}" /></p>
    <c:if test="${articleLocation == 'articleView'}">
        <div class="attachments">
            <c:if test="${!param.hidden}">
                <c:forEach var="id" items="${requestScope.article_attachments}">
                    <img src="<c:out value='${pageContext.request.contextPath}/api/images/${id}' />" alt="attachment" class="attachment" />
                </c:forEach>
            </c:if>
        </div>
    </c:if>
    <div class="thread-tags-container">
        <c:forEach var="tag" items="${requestScope.article_tags}">
            <a href="<c:out value='${pageContext.request.contextPath}/tags?t=${tag.tag}' />" class="tag">
                #<spring:message code="tags.value.${tag.tag}" htmlEscape="true" />
            </a>
        </c:forEach>
    </div>
    <div class="article-footer">
        <a class="name-profile-pic" href="<c:out value='${pageContext.request.contextPath}/user/${param.username}' />">
            <c:out value="${param.username}"/>

            <div class="profile-picture">
                <c:choose>
                    <c:when test="${param.ranking == 1}">
                        <img src="<c:out value='${pageContext.request.contextPath}/resources/gold_laurel.png' />" alt="Gold Laurel" class="laurel-overlay-article">
                    </c:when>
                    <c:when test="${param.ranking == 2}">
                        <img src="<c:out value='${pageContext.request.contextPath}/resources/silver_laurel.png' />" alt="Silver Laurel" class="laurel-overlay-article">
                    </c:when>
                    <c:when test="${param.ranking == 3}">
                        <img src="<c:out value='${pageContext.request.contextPath}/resources/bronze_laurel.png' />" alt="Bronze Laurel" class="laurel-overlay-article">
                    </c:when>
                </c:choose>
                <c:choose>
                    <c:when test="${param.profilePicture != 0}">
                        <img class="${articleLocation == "articleList" ? 'profile-picture-thread-resize' : 'profile-picture-thread-resize-article'}"
                             src="<c:out value='${pageContext.request.contextPath}/api/images/${param.profilePicture}' />" alt="Profile Picture" />
                    </c:when>
                    <c:otherwise>
                        <span class="${articleLocation == "articleList" ? 'initial-list' : 'initial-article'}" data-initial="<c:out value='${param.username.substring(0, 1).toUpperCase()}' />">
                            <c:out value="${param.username.substring(0, 1).toUpperCase()}" />
                        </span>
                    </c:otherwise>
                </c:choose>
            </div>
        </a>
        <div id="date-container-<c:out value='${param.id}' />" data-date="<c:out value='${param.createdAt}' />"></div>
    </div>
</article>

<script>
    document.addEventListener("DOMContentLoaded", function () {
        const dateContainer = document.querySelectorAll("#date-container-<c:out value='${param.id}' />");

        dateContainer.forEach(e => {
            const dateStr = e.getAttribute("data-date");
            const date = new Date(dateStr);

            const options = {year: 'numeric', month: 'short', day: 'numeric'};
            const formattedDate = date.toLocaleDateString('en-US', options);

            e.innerHTML = formattedDate;
        });

        document.querySelectorAll(".initial-list").forEach(element => {
            const initial = element.getAttribute("data-initial");
            if (initial) {
                element.style.backgroundColor = getColorByInitial(initial);
                element.style.color = "#FFFFFF";
            }
        });

        document.querySelectorAll(".initial-article").forEach(element => {
            const initial = element.getAttribute("data-initial");
            if (initial) {
                element.style.backgroundColor = getColorByInitial(initial);
                element.style.color = "#FFFFFF";
            }
        });
    });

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

    function getColorByInitial(initial) {
        const colorsByInitial = {
            A: '#AA47BD', B: '#7D57C1', C: '#7B1FA4', D: '#79929E',
            E: '#455A65', F: '#EC417A', G: '#C1175C', H: '#5D6AC0',
            I: '#0388D2', J: '#0098A9', K: '#00897B', L: '#004D40',
            M: '#68A039', N: '#34691E', O: '#8C6E63', P: '#5D4138',
            Q: '#EF6C00', R: '#F6511E', S: '#BD360B', T: '#5D6AC0',
            U: '#0388D2', V: '#0098A9', W: '#AA47BD', X: '#7D57C1',
            Y: '#7B1FA4', Z: '#79929E'
        };

        return colorsByInitial[initial.toUpperCase()] || '#455A65';
    }
</script>
