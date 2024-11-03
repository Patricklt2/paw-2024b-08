<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html lang="<spring:message code='misc.language.code' />">
<head>
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <link href="${pageContext.request.contextPath}/css/createThread.css" rel="stylesheet"/>
    <meta charset="UTF-8">
    <title><spring:message code="community.create.title" /></title>
    <script src="${pageContext.request.contextPath}/js/tags.js" defer></script>
    <script src="${pageContext.request.contextPath}/js/forms.js" defer></script>
</head>
<body>
<jsp:include page="components/navbar.jsp" />

<form:form action="${pageContext.request.contextPath}/community/create" method="post" modelAttribute="createCommunity" enctype="multipart/form-data" class="create-thread">
    <h2 class="form-title"><spring:message code="community.create.title" /></h2>

    <a class="field-titles"><form:label path="name"><spring:message code="community.create.form.title" />:</form:label></a>
    <form:input type="text" id="name" path="name"/>
    <form:errors path="name" element="p" cssStyle="color:red"/>

    <a class="field-titles"><form:label path="description"><spring:message code="community.create.form.description" />:</form:label></a>
    <form:textarea id="description" rows="10" cols="50" path="description"/>
    <form:errors path="description" element="p" cssStyle="color:red"/>

    <a class="field-titles"><label for="tag_search"><spring:message code="community.create.form.tags" />:</label></a>
    <div class="wrap">
        <div class="js-sayt sayt">
            <input type="text" id="tag_search" class="sayt__input">
            <span class="js-sayt-suggestion sayt__suggestion"></span>
            <span class="js-sayt-text-dump sayt__text-dump"></span>
        </div>
    </div>
    <div class="tags-container">
        <c:forEach var="tag" items="${tagList}">
            <form:checkbox path="tags" id="T-${tag.id}" value="${tag.tag}" style="display:none;" />
            <form:label for="T-${tag.id}" class="tag" path="tags">
                <span><spring:message code="tags.value.${tag.tag}" htmlEscape="true" /></span>
            </form:label>
        </c:forEach>
    </div>

    <form:errors path="tags" element="p" cssStyle="color:red"/>

    <a class="field-titles"><form:label path="attachments"><spring:message code="community.create.form.images" /></form:label></a>
    <form:input type="file" accept="image/png,image/jpeg" id="attachments" path="attachments" name="attachments[]" cssStyle="background:white"/>
    <form:errors path="attachments" element="p" cssStyle="color:red"/>

    <button type="submit" class="submit-button"><spring:message code="community.create.form.submit" /></button>
</form:form>

<jsp:include page="components/footer.jsp" />
</body>

<script>
    document.addEventListener('DOMContentLoaded', function () {
        const tags = document.querySelectorAll('.tag');

        tags.forEach(function (tag) {
            tag.addEventListener('click', function () {
                if (tag.classList.contains('clicked')) {
                    tag.classList.remove('clicked');
                } else {
                    tag.classList.add('clicked');
                }
            });
        });
    });
</script>
</html>
