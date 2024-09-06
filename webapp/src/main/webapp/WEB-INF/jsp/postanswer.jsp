<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<jsp:include page="navbar.jsp" />
<!DOCTYPE html>
<html>
<head>
    <link href="${pageContext.request.contextPath}/css/postanswer.css" rel="stylesheet"/>
    <meta charset="UTF-8">
    <title>Add a new answer</title>
</head>
<body>
<main>
<h2>Add a new answer</h2>

<form action="postAnswer" method="post">
<label for="body">Answer:</label><br>
<input type="text" id="body" name="body" required><br><br>

<input type="submit" value="Post Answer">

</form>
<jsp:include page="footer.jsp" />
</main>
</body>
</html>