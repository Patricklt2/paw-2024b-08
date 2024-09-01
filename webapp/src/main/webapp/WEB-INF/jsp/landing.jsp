<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <link rel="shortcut icon" type="image/x-icon" href="<c:url value='/resources/logo.png'/>">
    <link href="${pageContext.request.contextPath}/css/styles.css" rel="stylesheet"/>
</head>
<body>
<header>

    <h1>ITBA Exchange</h1>
    <nav>
        <ul>
            <li><a href="${pageContext.request.contextPath}/">Home</a></li>
            <li><a href="questions"> Questions </a></li>
            <li><a href="tags">Tags</a></li>
        </ul>
        <a href="#" class="ask-question-button">Ask Question</a>
    </nav>
</header>

<main>
    <section class="questions-list">
        <h1>Featured Questions</h1>
        <c:forEach var="question" items="${questions}">
            <article class="question">
                <h2><a href="${pageContext.request.contextPath}/question/${question.id}">${question.title}</a></h2>
                <p>${question.description}</p>
                <div class="meta-info">
                    <span>Asked by ${question.user}</span>
                    <span>${question.votes} votes</span>
                    <span>${question.answers} answers</span>
                </div>
            </article>
        </c:forEach>
    </section>
</main>

<footer>
    <p>&copy; 2024 ITBA Exchange. All rights reserved.</p>
</footer>

</body>
</html>

