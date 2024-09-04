<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Add a new answer</title>
</head>
<body>

<h2>Add a new answer</h2>

<form action="postAnswer" method="post">
    <%--@declare id="tags"--%>
<label for="body">Answer:</label><br>
<input type="text" id="body" name="body" required><br><br>

<input type="submit" value="Post Answer">

</form>

</body>
</html>