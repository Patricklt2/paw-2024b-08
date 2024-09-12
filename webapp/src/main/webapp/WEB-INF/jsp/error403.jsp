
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
            <h3>Beep-boop! Our robot launched but got denied access to this page</h3>
            <p>Looks like this page is off-limits, even for high-flying bots. Head back to the homepage to continue your journey!</p>
            <a href="${pageContext.request.contextPath}/" class="button-403">Go to Homepage</a>
        </div>
    </div>
</section>
</body>
</html>
