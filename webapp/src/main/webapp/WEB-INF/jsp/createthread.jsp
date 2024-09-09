<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<jsp:include page="navbar.jsp" />
<!DOCTYPE html>
<html>
<head>
    <link href="${pageContext.request.contextPath}/css/createthread.css" rel="stylesheet"/>
    <meta charset="UTF-8">
    <title>Create New Post</title>
</head>
<body>

<h2 class="form-title">Create a New Post</h2>

<form action="createThread" method="post">
    <%--@declare id="tags"--%>
    <label for="title" class="field-titles">Title:</label>
    <input type="text" id="title" name="title" required>

    <label for="body" class="field-titles">Description:</label>
    <textarea id="body" name="body" rows="10" cols="50" required></textarea>

    <label for="tags">Tags:</label>
        <div class="tags-container">
            <c:forEach var="tag" items="${tagList}">
                <input type="checkbox" id="${tag.id}" name="tags" value="${tag.tag}" class="tag-checkbox" style="display:none;">
                <label for="${tag.id}" class="tag">${tag.tag}</label>
            </c:forEach>
        </div>

    <input class="button" type="submit" value="Open Thread">

</form>

</body>
<jsp:include page="footer.jsp" />
</html>
