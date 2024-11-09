<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html lang="<spring:message code='misc.language.code' />">
<head>
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <link href="${pageContext.request.contextPath}/css/communityTab.css" rel="stylesheet"/>
    <meta charset="UTF-8">
    <title><spring:message code="page.community.title" /></title>
    <script src="${pageContext.request.contextPath}/js/tags.js" defer></script>
    <script src="${pageContext.request.contextPath}/js/forms.js" defer></script>
</head>
<body>
<jsp:include page="components/navbar.jsp" >
    <jsp:param name="current" value="community"/>
</jsp:include>
<h2 class="community-page-title"><spring:message code="page.community.title" /></h2>
<main>
    <c:if test="${user != null}">
        <div class="button-position">
            <c:choose>
                <c:when test="${user.isBlocked}">
                    <a href="${pageContext.request.contextPath}/banned">
                        <button class="create-community-button blocked-user">
                            <spring:message code="page.landing.ask" />
                        </button>
                    </a>
                </c:when>
                <c:when test="${hasUserRole}">
                    <a href="${pageContext.request.contextPath}/community/create">
                        <button class="create-community-button"><spring:message code="community.create.ask" /></button>
                    </a>
                </c:when>
            </c:choose>
        </div>
    </c:if>
    <div class="community-cards-container">
        <c:forEach var="community" items="${communities.content}">
            <div class="community-card">
                <a href="${pageContext.request.contextPath}/community/${community.community}">
                <img src="<c:out value="${pageContext.request.contextPath}/api/images/${community.communityPicture}"/>"
                     alt="<c:out value="${community.community}"/>"
                     class="community-logo"/>
                </a>
                <div class="community-details">
                    <div class="community-card-top">
                        <div class="community-info">
                            <a href="${pageContext.request.contextPath}/community/${community.community}"
                               class="${community.community.length() > 46 ?  'extra-large-community-header' :
                               (community.community.length() > 38 ?  'bigger-community-header' :
                               (community.community.length() > 26 ? 'big-community-header' : 'normal-community-header'))}">
                                <c:out value="${community.community}"/>
                            </a>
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
                    <div class="community-description truncate-multiline">
                        <c:out value="${community.description}" />
                    </div>
                </div>
            </div>
        </c:forEach>

    </div>
</main>
<jsp:include page="components/footer.jsp" />
</body>

</html>



