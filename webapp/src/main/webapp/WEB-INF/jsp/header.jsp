<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
</head>
<body>
<header class="header">
    <h1>ITBA Exchange</h1>
    <nav class="nav">
        <ul>
            <li><a href="${pageContext.request.contextPath}/">Home</a></li>
            <li><a href="questions">Questions</a></li>
            <li><a href="tags">Tags</a></li>
        </ul>
        <a href="#" class="ask-question-button">Ask Question</a>
    </nav>
</header>

