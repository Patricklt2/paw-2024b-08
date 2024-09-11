
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Error 403</title>
    <link href="${pageContext.request.contextPath}/css/error403.css" rel="stylesheet"/>
</head>
<body>
<jsp:include page="components/navbar.jsp"/>
<h1 class="error-header">Error 403</h1>
<section class="page_403">
    <div>
        <div class="error-403-gif">

        </div>
        <div class="message-403">
            <h3>Whoops! Looks like our dog tried to fetch the wrong page and ran into a 403!</h3>
            <p>You don’t have permission to access this page. Head back to the homepage to keep the tail wagging!</p>
            <a href="${pageContext.request.contextPath}/" class="button-403">Go to Homepage</a>
        </div>
    </div>
</section>
</body>
</html>
