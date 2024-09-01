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
            <li><a href="${pageContext.request.contextPath}/">Home</a></li>
            <li><a href="questions">Questions</a></li>
            <li><a href="tags">Tags</a></li>
        </ul>
    </nav>
</header>

