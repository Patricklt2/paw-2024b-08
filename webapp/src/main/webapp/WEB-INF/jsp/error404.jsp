
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Error 404</title>
    <link href="${pageContext.request.contextPath}/css/error404.css" rel="stylesheet"/>
</head>
<body>
<jsp:include page="components/navbar.jsp"/>
<section class="page_404">
    <div>
        <div class="error-404-gif">
            <h1>Error 404</h1>
        </div>
        <div class="message-404">
            <h3>It seems you’ve ventured off the beaten path, just like our prehistoric pal discovering electricity...</h3>
            <p>Head back to the homepage to get back on track!</p>
            <a href="${pageContext.request.contextPath}/" class="button-404">Go to Homepage</a>
        </div>
    </div>
</section>
</body>
</html>
