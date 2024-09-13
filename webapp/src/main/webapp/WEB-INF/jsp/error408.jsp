
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Error 408</title>
    <link href="${pageContext.request.contextPath}/css/error408.css" rel="stylesheet"/>
</head>
<body style="background-color:#284548">
<jsp:include page="components/navbar.jsp"/>
<h1 class="error-header">Error 408 Request Timeout</h1>
<section class="page_408">
    <div>
        <div class="error-408-gif">

        </div>
        <div class="message-408">
            <h3>Uh-oh! Looks like Grogu grew into Yoda waiting for the server to respond...</h3>
            <p>Patience you must have, but not THIS much. Time to retreat to the homepage before your hair turns gray too!</p>
            <a href="${pageContext.request.contextPath}/" class="button-408">Go to Homepage</a>
        </div>
    </div>
</section>
</body>
</html>
