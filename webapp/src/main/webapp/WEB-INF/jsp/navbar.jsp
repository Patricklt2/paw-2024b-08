<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
</head>
<body>
<header class="header">
    <img class="img" src="${pageContext.request.contextPath}/resources/logo.png" alt="<spring:message code='itbaexchange.logo'/>">
    <nav class="nav">
        <ul>
            <button class="menu-button"><li><a href="${pageContext.request.contextPath}/" class="selected">Home</a></li></button>
            <button class="menu-button"><li><a href="questions" class="not-selected">Questions</a></li></button>
            <button class="menu-button"><li><a href="tags" class="not-selected">Tags</a></li></button>
        </ul>
    </nav>
</header>

