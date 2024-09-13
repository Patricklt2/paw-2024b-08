<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<jsp:include page="components/navbar.jsp" />
<!DOCTYPE html>
<html>
<head>
    <link href="<c:out value='${pageContext.request.contextPath}/css/createThread.css' />" rel="stylesheet"/>
    <meta charset="UTF-8">
    <title>Create New Thread</title>
</head>
<body>

<form:form action="<c:out value='${pageContext.request.contextPath}/createThread' />" method="post" modelAttribute="createThread">
    <h2 class="form-title">Create a New Post</h2>

    <a class="field-titles"><form:label path="title">Title:</form:label></a>
    <form:input type="text" id="title" path="title"/>
    <form:errors path="title" element="p" cssStyle="color:red"/>

    <a class="field-titles"><form:label path="body">Description:</form:label></a>
    <form:textarea id="body" rows="10" cols="50" path="body"/>
    <form:errors path="body" element="p" cssStyle="color:red"/>

    <a class="field-titles"><form:label path="tags">Tags:</form:label></a>
    <div class="tags-container">
        <c:forEach var="tag" items="${tagList}">
            <form:checkbox path="tags" id="<c:out value='${tag.id}' />" value="<c:out value='${tag.tag}' />"  style="display:none;" />
            <form:label for="<c:out value='${tag.id}' />" class="tag" path="tags">
                <c:out value="${tag.tag}"/>
            </form:label>
        </c:forEach>
    </div>

    <form:errors path="tags" element="p" cssStyle="color:red"/>

    <button type="submit">Post Thread</button>
</form:form>

</body>
<jsp:include page="components/footer.jsp" />
</html>

<script>
    document.addEventListener('DOMContentLoaded', function() {
        const tags = document.querySelectorAll('.tag');

        tags.forEach(function(tag) {
            tag.addEventListener('click', function() {
                if (tag.classList.contains('clicked')) {
                    tag.classList.remove('clicked');
                } else {
                    tag.classList.add('clicked');
                }
            });
        });
    });
</script>
