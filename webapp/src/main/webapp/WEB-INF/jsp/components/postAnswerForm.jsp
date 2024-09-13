<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<link href="<c:out value='${pageContext.request.contextPath}/css/components/postAnswerForm.css' />" rel="stylesheet"/>

<form:form action="<c:out value='${pageContext.request.contextPath}/thread/${threadId}/postAnswer' />" method="post" modelAttribute="postAnswer">
    <h2 class="form-title">Add a new answer</h2>
    <a class="field-titles">
        <form:textarea cssClass="textarea" name="body" id="body" placeholder="Type your answer here..." path="body"/>
    </a>
    <form:errors path="body" element="p" cssStyle="color:red"/>
    <button class="submit-answer-button" type="submit">Post Answer</button>
</form:form>