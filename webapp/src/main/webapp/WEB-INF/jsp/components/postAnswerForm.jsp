<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<link href="${pageContext.request.contextPath}/css/components/postAnswerForm.css" rel="stylesheet"/>

<form:form action="<c:out value='${pageContext.request.contextPath}/thread/${threadId}/postAnswer' />" method="post" modelAttribute="postAnswer">
    <h2 class="form-title"><spring:message code="components.answer.title" /></h2>
    <a class="field-titles">
        <spring:message code='components.answer.placeholder' var='placeholder'/>
        <form:textarea cssClass="textarea" name="body" id="body" path="body"
                       placeholder="${placeholder}" />
    </a>
    <form:errors path="body" element="p" cssStyle="color:red"/>
    <button class="submit-answer-button" type="submit"><spring:message code="components.answer.submit" /></button>
</form:form>
