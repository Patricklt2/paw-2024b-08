<%--
  Created by IntelliJ IDEA.
  User: Santi
  Date: 9/1/2024
  Time: 3:11 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Title</title>
</head>
<body>
<%@ include file="header.jsp" %>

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

<%@ include file="footer.jsp" %>
</body>
</html>
