<%-- Usage --%>
<%--
<jsp:include page="components/navbar.jsp" >
    <jsp:param name="current" value="home" />
</jsp:include>
--%>

<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<link rel="stylesheet" href="${pageContext.request.contextPath}/css/components/navbar.css">

<header class="header">
    <a href="${pageContext.request.contextPath}/">
        <img class="img" src="${pageContext.request.contextPath}/resources/logo-blanco.png" alt="<spring:message code='misc.app.name'/>">
    </a>
    <nav class="nav">
        <ul>
            <li><a href="${pageContext.request.contextPath}/" class="${param.current == 'home' ? 'selected' : 'not-selected'}"><spring:message code="components.navbar.home" /></a></li>
            <li><a href="${pageContext.request.contextPath}/tags" class="${param.current == 'tags-search' ? 'selected' : 'not-selected'}"><spring:message code="components.navbar.tags" /></a></li>
            <li><a href="${pageContext.request.contextPath}/community" class="${param.current == 'community' ? 'selected' : 'not-selected'}"><spring:message code="components.navbar.community" /></a></li>
            <c:choose>
                <c:when test="${isAdmin}">
                    <li><a href="${pageContext.request.contextPath}/admin/" class="${param.current == 'admin' ? 'selected' : 'not-selected'}"><spring:message code="components.navbar.admin" /></a></li>
                </c:when>
            </c:choose>
        </ul>

        <form action="${pageContext.request.contextPath}/search" method="get" id="searchForm">
            <div class="search-container">
                <spring:message code='components.navbar.search.placeholder' var='placeholder'/>
                <input type="text" name="query" id="searchQuery" placeholder="<c:out value='${placeholder}' />" class="search-input" />
                <span class="search-icon" onclick="document.getElementById('searchForm').submit()">
                    <i class="material-icons">search</i>
                </span>
            </div>
        </form>


        <div class="buttons-container">
            <c:choose>
                <c:when test="${user_data != null}">
                    <%-- Log out could be inside the TBD profile page IF the user profile id == user_data.id --%>
                    <%-- <a href="<c:out value='${pageContext.request.contextPath}/profile/${user_data.username}' />" class="profile-button">Profile</a> --%>
                    <a href="<c:out value='${pageContext.request.contextPath}/user/${user_data.username}' />" class="login-button"><spring:message code="components.navbar.userprofile" /></a>
                    <a href="${pageContext.request.contextPath}/logout" class="signup-button"><spring:message code="components.navbar.logout" /></a>
                </c:when>
                <c:otherwise>
                    <a href="${pageContext.request.contextPath}/login" class="login-button"><spring:message code="components.navbar.login" /></a>
                    <a href="${pageContext.request.contextPath}/register" class="signup-button"><spring:message code="components.navbar.register" /></a>
                </c:otherwise>
            </c:choose>
        </div>
    </nav>
</header>

<script>
    window.addEventListener('load', () => {
        const query = new URL(window.location).searchParams.get("query");
        document.getElementById('searchQuery').value = query;
    });
</script>
