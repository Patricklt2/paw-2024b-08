<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<form:form action="${pageContext.request.contextPath}/thread/${threadId}/postAnswer" method="post" modelAttribute="postAnswer">
    <h2 class="form-title">Add a new answer</h2>
    <a class="field-titles">
        <form:textarea name="body" id="body" placeholder="Type your answer here..." path="body"/>
    </a>
    <form:errors path="body" element="p" cssStyle="color:red"/>
    <button type="submit">Post Answer</button>
</form:form>
