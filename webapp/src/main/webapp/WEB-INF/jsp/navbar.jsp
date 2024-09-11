<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/navbar.css">
</head>
<body>
<header class="header">
    <a href="${pageContext.request.contextPath}/">
        <img class="img" src="${pageContext.request.contextPath}/resources/logo-blanco.png" alt="<spring:message code='itbaexchange.logo'/>">
    </a>
    <nav class="nav">
        <ul>
            <li><a href="${pageContext.request.contextPath}/" class="${param.current == 'home' ? 'selected' : 'not-selected'}">Home</a></li>
            <li><a href="${pageContext.request.contextPath}/questions" class="not-selected">Questions</a></li>
            <li><a href="${pageContext.request.contextPath}/tags" class="${param.current == 'tags-search' ? 'selected' : 'not-selected'}">Tags</a></li>

        </ul>
        <div class="buttons-container">
            <a href="${pageContext.request.contextPath}/login" class="login-button">Log in</a>
            <a href="${pageContext.request.contextPath}/register" class="signup-button">Sign Up</a>
        </div>
    </nav>
</header>

