<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<!DOCTYPE html>
<html lang="<spring:message code='misc.language.code' />">
<head>
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <link href="${pageContext.request.contextPath}/css/community.css" rel="stylesheet"/>
    <title><c:out value="${community.community}"/></title>
    <script src="${pageContext.request.contextPath}/js/forms.js" defer></script>
</head>
<body>
<jsp:include page="components/navbar.jsp">
    <jsp:param name="current" value="community"/>
</jsp:include>
<main>
    <c:if test="${user.isAdmin && !community.isClosed}">
        <div class="close-button-position">

        </div>
    </c:if>
    <div class="community-card">
        <a href="<c:out value='${pageContext.request.contextPath}/community/${community.community}' />">
            <img src="<c:out value='${pageContext.request.contextPath}/api/images/${community.communityPicture}' />"
                 alt="<c:out value='${community.community}' />"
                 class="community-logo"/>
        </a>
        <div class="community-details">
            <div class="community-card-top">
                <div class="community-info">
                    <a class="normal-community-header"
                        href="<c:out value='${pageContext.request.contextPath}/community/${community.community}' />">
                        <c:out value="${community.community}"/>
                    </a>
                    <div class="follow-count" onclick="openFollowersModal()">
                        <span><spring:message code="community.followers" arguments="${community.followerCount}" htmlEscape="true" /></span>
                    </div>
                    <div class="post-count">
                        <a href="<c:out value='${pageContext.request.contextPath}/community/${community.community}'/>">
                            <spring:message code="community.posts" arguments="${community.postsCount}" htmlEscape="true" />
                        </a>
                    </div>
                    <div class="post-count">
                        <a href="<c:out value='${pageContext.request.contextPath}/community/${community.community}/articles'/>">
                            <spring:message code="community.articles" arguments="${community.articleCount}" htmlEscape="true" />
                        </a>
                    </div>
                </div>
                <c:if test="${user.isAdmin && !community.isClosed}">
                    <button class="close-community-button" onclick="openClosePopup()">
                        <spring:message code="community.close"/>
                    </button>
                </c:if>
                <c:choose>
                    <c:when test="${following}">
                        <form action="<c:out value='${pageContext.request.contextPath}/community/${community.community}/unfollow' />" method="POST">
                            <button class="following-button" type="submit"><spring:message code="community.following.following" /></button>
                        </form>
                    </c:when>
                    <c:otherwise>
                        <form action="<c:out value='${pageContext.request.contextPath}/community/${community.community}/follow' />" method="POST">
                            <button class="follow-button" type="submit"><spring:message code="community.following.follow" /></button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </div>
            <div class="community-description"><c:out value="${community.description}"/></div>
        </div>
    </div>
    <c:if test="${user != null}">
            <div class="button-position">
                <c:choose>
                    <c:when test="${user.isBlocked}">
                        <a href="${pageContext.request.contextPath}/banned">
                            <button class="community-question-button blocked-user">
                                <spring:message code="community.create.article" />
                            </button>
                        </a>
                    </c:when>
                    <c:when test="${hasUserRole}">
                        <a href="<c:out value='${pageContext.request.contextPath}/community/${community.community}/createThread' />">
                            <button class="community-question-button"><spring:message code="community.create.thread" /></button>
                        </a>
                    </c:when>
                </c:choose>
            </div>
    </c:if>
    <div class="section-buttons">
        <button class="section-clicked"><a><spring:message code="community.landing.threads"/></a></button>
        <button class="section-unclicked" onclick="location.href='${pageContext.request.contextPath}/community/${community.community}/articles';"><a><spring:message code="community.landing.articles"/></a></button>
    </div>

    <div class="articles-container">
        <spring:message code="community.landing.featured.threads" var="title" htmlEscape="true" />
        <c:set var="threads" value="${userthread}" scope="request" />
        <jsp:include page="components/threadList.jsp">
            <jsp:param name="title" value="${title}" />
            <jsp:param name="urlPath" value="community/${community.community}" />
            <jsp:param name="totalPages" value="${pagination.totalPages}" />
            <jsp:param name="searchParam" value="page" />
            <jsp:param name="location" value="community" />
            <jsp:param name="postPath" value="community/${community.community}" />
        </jsp:include>
    </div>

    <div id="followersModal" class="modal">
        <div class="modal-content">
            <span class="close">&times;</span>
            <h2 class="modal-title"><spring:message code="community.followers.list" /></h2>
            <ul id="followersList">
                <c:choose>
                    <c:when test="${!empty communityUsers}">
                        <c:forEach var="follower" items="${communityUsers}">
                            <a class="community-followers" href="<c:out value='${pageContext.request.contextPath}/user/${follower.username}' />">
                                <div class="profile-picture-follower">
                                    <c:choose>
                                        <c:when test="${follower.position == 1}">
                                            <img src="${pageContext.request.contextPath}/resources/gold_laurel.png" alt="Gold Laurel" class="laurel-overlay">
                                        </c:when>
                                        <c:when test="${follower.position == 2}">
                                            <img src="${pageContext.request.contextPath}/resources/silver_laurel.png" alt="Silver Laurel" class="laurel-overlay">
                                        </c:when>
                                        <c:when test="${follower.position == 3}">
                                            <img src="${pageContext.request.contextPath}/resources/bronze_laurel.png" alt="Bronze Laurel" class="laurel-overlay">
                                        </c:when>
                                    </c:choose>
                                    <c:choose>
                                        <c:when test="${follower.profilePicture != null}">
                                            <img class="profile-picture-thread-resize-follower" src="<c:out value='${pageContext.request.contextPath}/api/images/${follower.profilePicture}' />"
                                                 alt="<spring:message code='page.profile.pfp' />"
                                            />
                                        </c:when>
                                        <c:otherwise>
                                            <span class="initial" data-initial="<c:out value='${follower.username.substring(0, 1).toUpperCase()}' />">
                                                    <c:out value="${follower.username.substring(0, 1).toUpperCase()}" />
                                            </span>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                                <c:out value="${follower.username}"/>
                            </a>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <div class="no-followers">
                            <h3><spring:message code='community.followers.none' /></h3>
                            <h3><spring:message code='community.followers.follow' /></h3>
                        </div>
                    </c:otherwise>
                </c:choose>
            </ul>
        </div>
    </div>

    <c:choose>
        <c:when test="${!community.isClosed && user.isAdmin}">
            <div>
                <div id="closePopup" class="modal">
                    <div class="modal-content">
                        <span class="close" onclick="closeClosePopup()">&times;</span>
                        <h2 style="margin:0"><spring:message code="community.close" /></h2>
                        <p><spring:message code="community.close.confirm" /></p>
                        <form class="close-content" method="post" action="<c:out value='${pageContext.request.contextPath}/community/${community.community}/close'/>">
                            <button class="close-delete-modal-button" type="submit"><spring:message code="community.close"/></button>
                        </form>
                        <button class="close-delete-modal-button" onclick="closeClosePopup()"><spring:message code="community.cancel"/></button>
                    </div>
                </div>
            </div>
        </c:when>
    </c:choose>

</main>
<jsp:include page="components/footer.jsp" />
</body>
</html>
<script>
    document.addEventListener("DOMContentLoaded", function () {
        const modal = document.getElementById("followersModal");
        const closeModal = document.querySelector(".modal .close");

        function openFollowersModal() {
            modal.style.display = "block";
        }

        closeModal.addEventListener("click", function () {
            modal.style.display = "none";
        });

        window.addEventListener("click", function (event) {
            if (event.target === modal) {
                modal.style.display = "none";
            }
        });

        window.openFollowersModal = openFollowersModal;

        document.querySelectorAll(".initial").forEach(element => {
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

    function openClosePopup() {
        document.getElementById("closePopup").style.display = "block";
    }

    function closeClosePopup() {
        document.getElementById("closePopup").style.display = "none";
    }

</script>

