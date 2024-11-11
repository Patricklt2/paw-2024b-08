<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html lang="<spring:message code='misc.language.code' />">
<head>
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <link href="${pageContext.request.contextPath}/css/landing.css" rel="stylesheet"/>
    <link href="https://fonts.googleapis.com/icon?family=Material+Icons+Outlined" rel="stylesheet">
    <title><spring:message code="misc.app.name" /></title>
    <script src="${pageContext.request.contextPath}/js/forms.js" defer></script>
</head>
<body>
<jsp:include page="components/navbar.jsp">
    <jsp:param name="current" value="home"/>
</jsp:include>
<main>
    <div>
        <c:if test="${user_data != null}">
            <div class="button-position">
                <c:choose>
                    <c:when test="${user_data.isBlocked}">
                        <a href="${pageContext.request.contextPath}/banned">
                            <button class="ask-question-button blocked-user">
                                <spring:message code="page.landing.ask" />
                            </button>
                        </a>
                    </c:when>
                    <c:when test="${hasUserRole}">
                        <a href="${pageContext.request.contextPath}/createThread">
                            <button class="ask-question-button"><spring:message code="page.landing.ask" /></button>
                        </a>
                    </c:when>
                </c:choose>
            </div>
        </c:if>
        <div class="landing-separation">
            <div class="landing-question-list">
                <spring:message code="page.landing.featured" var="title" />
                <c:set var="threads" value="${userthread}" scope="request" />
                <jsp:include page="components/threadList.jsp">
                    <jsp:param name="title" value="${title}" />
                    <jsp:param name="urlPath" value="" />
                    <jsp:param name="totalPages" value="${pagination.totalPages}" />
                    <jsp:param name="searchParam" value="page" />
                    <jsp:param name="location" value="landing" />
                    <jsp:param name="postPath" value="" />
                </jsp:include>
            </div>
            <div class="landing-trending">
                <div class="top-tags">
                    <h3 class="trend-title"><spring:message code="page.landing.trendingtags" /></h3>
                    <div class="trending-tag-container">
                        <c:forEach var="tags" items="${trendingTags}">
                            <a href="<c:out value='${pageContext.request.contextPath}/tags?t=${tags.tag}' />" class="trending-tags">
                                #<spring:message code="tags.value.${tags.tag}" htmlEscape="true" />
                            </a>
                        </c:forEach>
                    </div>
                </div>
                <div class="top-users">
                    <h3 class="trend-title"><spring:message code="page.landing.usersoftheweek" /></h3>
                    <div class="podium-container">
                        <div class="podium-list">
                            <c:forEach var="users" items="${podium}">
                                <c:if test="${users.position == 1}">
                                    <div class="podium-position">
                                        <i class="first-place">workspace_premium</i>
                                        <a href="<c:out value='${pageContext.request.contextPath}/user/${users.username}' />"><c:out value="${users.username}" /></a>
                                        <a class="top-user-profile-picture" href="<c:out value='${pageContext.request.contextPath}/user/${users.username}' />">
                                            <img src="${pageContext.request.contextPath}/resources/gold_laurel.png" alt="Gold Laurel" class="top-user-laurel-overlay">
                                            <c:choose>
                                                <c:when test="${users.profilePicture != null}">
                                                    <img class="profile-picture-thread-resize" src="<c:out value='${pageContext.request.contextPath}/api/images/${users.profilePicture}' />"
                                                         alt="<spring:message code='page.profile.pfp' />"
                                                    />
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="top-user-initial" data-initial="<c:out value='${users.username.substring(0, 1).toUpperCase()}' />">
                                                            <c:out value="${users.username.substring(0, 1).toUpperCase()}" />
                                                    </span>
                                                </c:otherwise>
                                            </c:choose>
                                        </a>
                                    </div>
                                    <hr class="divider" />
                                </c:if>
                            </c:forEach>

                            <c:forEach var="users" items="${podium}">
                                <c:if test="${users.position == 2}">
                                    <div class="podium-position">
                                        <i class="second-place">workspace_premium</i>
                                        <a href="<c:out value='${pageContext.request.contextPath}/user/${users.username}' />"><c:out value="${users.username}" /></a>
                                        <a class="top-user-profile-picture" href="<c:out value='${pageContext.request.contextPath}/user/${users.username}' />">
                                            <img src="${pageContext.request.contextPath}/resources/silver_laurel.png" alt="Silver Laurel" class="top-user-laurel-overlay">
                                            <c:choose>
                                                <c:when test="${users.profilePicture != null}">
                                                    <img class="profile-picture-thread-resize" src="<c:out value='${pageContext.request.contextPath}/api/images/${users.profilePicture}' />"
                                                         alt="<spring:message code='page.profile.pfp' />"
                                                    />
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="top-user-initial" data-initial="<c:out value='${users.username.substring(0, 1).toUpperCase()}' />">
                                                            <c:out value="${users.username.substring(0, 1).toUpperCase()}" />
                                                    </span>
                                                </c:otherwise>
                                            </c:choose>
                                        </a>
                                    </div>
                                    <hr class="divider" />
                                </c:if>
                            </c:forEach>

                            <c:forEach var="users" items="${podium}">
                                <c:if test="${users.position == 3}">
                                    <div class="podium-position">
                                        <i class="third-place">workspace_premium</i>
                                        <a href="<c:out value='${pageContext.request.contextPath}/user/${users.username}' />"><c:out value="${users.username}" /></a>
                                        <a class="top-user-profile-picture" href="<c:out value='${pageContext.request.contextPath}/user/${users.username}' />">
                                            <img src="${pageContext.request.contextPath}/resources/bronze_laurel.png" alt="Bronze Laurel" class="top-user-laurel-overlay">
                                            <c:choose>
                                                <c:when test="${users.profilePicture != null}">
                                                    <img class="profile-picture-thread-resize" src="<c:out value='${pageContext.request.contextPath}/api/images/${users.profilePicture}' />"
                                                         alt="<spring:message code='page.profile.pfp' />"
                                                    />
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="top-user-initial" data-initial="<c:out value='${users.username.substring(0, 1).toUpperCase()}' />">
                                                            <c:out value="${users.username.substring(0, 1).toUpperCase()}" />
                                                    </span>
                                                </c:otherwise>
                                            </c:choose>
                                        </a>
                                    </div>
                                </c:if>
                            </c:forEach>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<jsp:include page="components/footer.jsp" />

<c:if test="${param.registered != null}">
    <spring:message code="components.toast.email" var="email" htmlEscape="true" />
    <jsp:include page="components/toast.jsp">
        <jsp:param name="color" value="white" />
        <jsp:param name="bg_color" value="#3F51B5" />
        <jsp:param name="body" value="${email}" />
    </jsp:include>
</c:if>

<c:if test="${param.verified != null}">
    <spring:message code="components.toast.verified" var="verified" htmlEscape="true" />
    <jsp:include page="components/toast.jsp">
        <jsp:param name="color" value="white" />
        <jsp:param name="bg_color" value="#4CAF50" />
        <jsp:param name="body" value="${verified}" />
    </jsp:include>
</c:if>

<c:if test="${param.deleted != null}">
    <spring:message code="components.toast.deleted" var="deleted" htmlEscape="true" />
    <jsp:include page="components/toast.jsp">
        <jsp:param name="color" value="white" />
        <jsp:param name="bg_color" value="#3F51B5" />
        <jsp:param name="body" value="${deleted}" />
    </jsp:include>
</c:if>

</body>
</html>

<script>
    document.addEventListener("DOMContentLoaded", function () {

        document.querySelectorAll(".top-user-initial").forEach(element => {
            const initial = element.getAttribute("data-initial");
            if (initial) {
                element.style.backgroundColor = getColorByInitial(initial);
                element.style.color = "#FFFFFF";
            } else {
                console.warn("No initial found for:", element);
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