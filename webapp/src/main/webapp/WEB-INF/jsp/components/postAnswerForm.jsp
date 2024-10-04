<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<link href="${pageContext.request.contextPath}/css/components/postAnswerForm.css" rel="stylesheet"/>

<form:form action="${pageContext.request.contextPath}/thread/${threadId}/postAnswer" method="post" modelAttribute="postAnswer" enctype="multipart/form-data">
    <h2 class="form-title"><spring:message code="components.answer.title" /></h2>
    <a class="field-titles">
        <spring:message code='components.answer.placeholder' var='placeholder'/>
        <form:textarea cssClass="textarea" name="body" id="body" path="body"
                       placeholder="${placeholder}" />
    </a>
    <form:errors path="body" element="p" cssStyle="color:red"/>

    <form:label path="attachments"><spring:message code="components.answer.images" /></form:label>
    <a class="field-titles">
        <form:input type="file" multiple="true" accept="image/png,image/jpeg" id="attachments" path="attachments" name="attachments[]" />
    </a>
    <form:errors path="attachments" element="p" cssStyle="color:red"/>

    <br /><br />
    <button class="submit-answer-button" type="submit"><spring:message code="components.answer.submit" /></button>

    <%-- Really big chances the user will see its reply at the top after creating it --%>
    <input type="hidden" name="page" value="1" />
    <input type="hidden" name="order" value="asc" />
    <input type="hidden" name="argument" value="creation" />
</form:form>
