<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Create New Post</title>
</head>
<body>

<h2>Create a New Post</h2>

<form action="createPost" method="post">
    <%--@declare id="tags"--%>
    <label for="title">Title:</label><br>
    <input type="text" id="title" name="title" required><br><br>

    <label for="content">Description:</label><br>
    <textarea id="content" name="content" rows="10" cols="50" required></textarea><br><br>

    <label for="mail">Mail:</label><br>
    <input type="text" id="mail" name="mail" required><br><br>

    <label for="password">Password:</label><br>
    <input type="text" id="password" name="password" required><br><br>

    <label for="tags">Tags:</label><br>
    <c:forEach var="tag" items="${tagList}">
        <input type="checkbox" id="${tag.id}" name="tags" value="${tag.tag}">
        <label for="${tag.id}">${tag.tag}</label><br>
    </c:forEach>

    <input type="submit" value="Create Post">
</form>

</body>
</html>