<%-- Usage --%>
<%--
<c:set var="thread_tags" value="${thread.tags}" scope="request" />
<!-- Optional if showBody is false -->
<c:set var="thread_attachments" value="${thread.attachments}" scope="request" />
<jsp:include page="components/thread.jsp" >
    <jsp:param name="id" value="123" />
    <jsp:param name="title" value="La pregunta del año" />
    <jsp:param name="body" value="Necesito saber cuál es la pregunta del año" />
    <jsp:param name="username" value="ITBA" />
    <jsp:param name="answerCount" value="3" />
    <jsp:param name="createdAt" value="300000000" />
    <!-- Optional if showBody is false -->
    <jsp:param name="hidden" value="true" />

    <jsp:param name="showBody" value="false" />
    <jsp:param name="linked" value="true" />
    <!-- ${thread.complete != null} -->
    <jsp:param name="answered" value="false" />
</jsp:include>
--%>

<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<link rel="stylesheet" href="${pageContext.request.contextPath}/css/components/article.css">

<article class="article-container">
    <div class="article-header">
            <h2 class="article-title">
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
        </a>
    </div>

    <p class="article-content"><c:out value="${param.body}" /></p>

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
                        <img class="profile-picture-thread-resize" src="<c:out value='${pageContext.request.contextPath}/api/images/${param.profilePicture}' />" alt="Profile Picture" />
                    </c:when>
                    <c:otherwise>
                        <span class="initial" data-initial="<c:out value='${param.username.substring(0, 1).toUpperCase()}' />">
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

        document.querySelectorAll(".initial").forEach(element => {
            const initial = element.getAttribute("data-initial");
            if (initial) {
                element.style.backgroundColor = getColorByInitial(initial);
                element.style.color = "#FFFFFF";
            }
        });
    });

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
