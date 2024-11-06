<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<!DOCTYPE html>
<html lang="<spring:message code='misc.language.code' />">
<head>
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <link href="${pageContext.request.contextPath}/css/community.css" rel="stylesheet"/>
    <title><spring:message code="page.profile.title" /></title>
    <script src="${pageContext.request.contextPath}/js/forms.js" defer></script>
</head>
<body>
<jsp:include page="components/navbar.jsp">
    <jsp:param name="current" value="community"/>
</jsp:include>
<main>
    <div class="community-card">
        <a href="${pageContext.request.contextPath}/community/${community.community}">
            <img src="<c:out value="${pageContext.request.contextPath}/api/images/${community.communityPicture}"/>"
                 alt="<c:out value="${community.community}"/>"
                 class="community-logo"/>
        </a>
        <div class="community-details">
            <div class="community-card-top">
                <div class="community-info">
                    <a class="${community.community.length() > 46 ?  'extra-large-community-header' :
                        (community.community.length() > 38 ?  'bigger-community-header' :
                        (community.community.length() > 26 ? 'big-community-header' : 'normal-community-header'))}"
                        href="${pageContext.request.contextPath}/community/${community.community}">
                        <c:out value="${community.community}"/>
                    </a>
                    <div class="follow-count">
                        <span>${community.followerCount} followers</span>
                    </div>
                    <div class="post-count">
                        <span>${community.postsCount} posts</span>
                    </div>
                </div>

                <c:choose>
                    <c:when test="${user.isInCommunity(community)}">
                        <button class="following-button" onclick="window.location.href='${pageContext.request.contextPath}/community/${community.community}/unfollow';">Following &#10003;</button>
                    </c:when>
                    <c:otherwise>
                        <button class="follow-button" onclick="window.location.href='${pageContext.request.contextPath}/community/${community.community}/follow';">Follow &#43;</button>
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
                            <spring:message code="page.landing.ask" />
                        </button>
                    </a>
                </c:when>
                <c:when test="${hasUserRole}">
                    <a href="${pageContext.request.contextPath}/community/${community.community}/create">
                        <button class="community-question-button"><spring:message code="community.create.article" /></button>
                    </a>
                </c:when>
            </c:choose>
        </div>
    </c:if>

</main>
</body>
</html>
