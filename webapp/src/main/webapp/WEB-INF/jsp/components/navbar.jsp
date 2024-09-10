<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <link rel="stylesheet" href="<c:out value='${pageContext.request.contextPath}'/>/css/navbar.css">
</head>

<header class="header">
    <a href="<c:out value='${pageContext.request.contextPath}'/>/">
        <img class="img" src="<c:out value='${pageContext.request.contextPath}'/>/resources/logo-blanco.png" alt="<spring:message code='itbaexchange.logo'/>">
    </a>
    <nav class="nav">
        <ul>
            <li><a href="<c:out value='${pageContext.request.contextPath}'/>/" class="selected">Home</a></li>
            <li><a href="<c:out value='${pageContext.request.contextPath}'/>/questions" class="not-selected">Questions</a></li>
            <li><a href="<c:out value='${pageContext.request.contextPath}'/>/tags" class="not-selected">Tags</a></li>
        </ul>
        <div class="buttons-container">
            <a href="<c:out value='${pageContext.request.contextPath}'/>/login" class="login-button">Log in</a>
            <a href="<c:out value='${pageContext.request.contextPath}'/>/register" class="signup-button">Sign Up</a>
        </div>
    </nav>
</header>
</html>