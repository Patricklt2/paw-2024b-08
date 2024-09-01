<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:include page="navbar.jsp" />
<!DOCTYPE html>
<html lang="en">
<head>
    <link href="${pageContext.request.contextPath}/css/styles.css" rel="stylesheet"/>
</head>
<body>
<main>
    <div>
        <div class="button-position">
            <button class="ask-question-button"> Ask question </button>
        </div>
        <section class="questions-list">
        <h1 class="featured">Featured Questions</h1>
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
    </div>
</main>

<footer>
    <p>&copy; 2024 ITBA Exchange. All rights reserved.</p>
</footer>

</body>
</html>

