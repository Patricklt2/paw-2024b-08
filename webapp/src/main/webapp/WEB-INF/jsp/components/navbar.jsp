<%-- Usage --%>
<%--
<jsp:include page="components/navbar.jsp" >
    <jsp:param name="current" value="home" />
</jsp:include>
--%>

<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<link rel="stylesheet" href="<c:out value='${pageContext.request.contextPath}/css/navbar.css' />">

<header class="header">
    <a href="<c:out value='${pageContext.request.contextPath}/' />">
        <img class="img" src="<c:out value='${pageContext.request.contextPath}/resources/logo-blanco.png' />" alt="<spring:message code='itbaexchange.logo'/>">
    </a>
    <nav class="nav">
        <ul>
            <li>
                <a href="<c:out value='${pageContext.request.contextPath}/' />" class="${param.current == 'home' ? 'selected' : 'not-selected'}">Home</a>
            </li>
            <li>
                <a href="<c:out value='${pageContext.request.contextPath}/questions' />" class="not-selected">Questions</a>
            </li>
            <li>
                <a href="<c:out value='${pageContext.request.contextPath}/tags' />" class="${param.current == 'tags-search' ? 'selected' : 'not-selected'}">Tags</a>
            </li>
        </ul>

        <form action="${pageContext.request.contextPath}/search?query={query}" method="get">
            <div class="search-container">
                <input type="text" name="query" id="searchQuery" placeholder="Search..." class="search-input"/>
                <button type="submit" class="search-button">Search</button>
            </div>
        </form>

        <div class="buttons-container">
            <c:choose>
                <c:when test="${user_data != null}">
                    <%-- Log out could be inside the TBD profile page IF the user profile id == user_data.id --%>
                    <%-- <a href="<c:out value='${pageContext.request.contextPath}/profile/${user_data.username}' />" class="profile-button">Profile</a> --%>
                    <a href="<c:out value='${pageContext.request.contextPath}/logout' />" class="login-button">Log out</a>
                </c:when>
                <c:otherwise>
                    <a href="<c:out value='${pageContext.request.contextPath}/login' />" class="login-button">Log in</a>
                    <a href="<c:out value='${pageContext.request.contextPath}/register' />" class="signup-button">Sign Up</a>
                </c:otherwise>
            </c:choose>
        </div>
    </nav>
</header>
