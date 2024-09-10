<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<form:form action="${pageContext.request.contextPath}/thread/${threadId}/postAnswer" method="post" enctype="multipart/form-data" modelAttribute="postAnswer">
    <h2 class="form-title">Add a new answer</h2>
    <a class="field-titles">
        <form:textarea name="body" id="body" placeholder="Type your answer here..." path="body"/>
    </a>
    <form:errors path="body" element="p" cssStyle="color:red"/>

    <form:label path="attachments">Imágenes:</form:label>
    <a class="field-titles">
        <form:input type="file" multiple="true" accept="image/png,image/jpeg" id="attachments" path="attachments" name="attachments[]" />
    </a>
    <form:errors path="attachments" element="p" cssStyle="color:red"/>

    <br /><br />
    <button type="submit">Post Answer</button>
</form:form>
