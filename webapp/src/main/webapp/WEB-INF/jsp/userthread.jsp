<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>${thread.title}</title>
</head>
<body>
<div>
    <section class="questions-list">
        <article class="question">
            <div class="left-side">
                <img class="tick" src="${pageContext.request.contextPath}/resources/tick.png" alt="tick">
            </div>
            <div class="right-side">
                <h2><a>${thread.title}</a></h2>
                <p>${thread.body}</p>
                <div class="meta-info">
                    <span>Asked by ${thread.user.username}</span>
                </div>
            </div>
        </article>
        <c:forEach var="answer" items="${answers}">

            <article class="question">
                <div class="right-side">
                    <p>${answer.body}</p>
                    <div class="meta-info">
                        <span>Asked by ${answer.user.username}</span>
                    </div>
                </div>
            </article>

        </c:forEach>
    </section>
</div>
</body>
</html>
