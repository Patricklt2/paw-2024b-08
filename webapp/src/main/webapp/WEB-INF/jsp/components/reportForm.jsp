<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<link href="${pageContext.request.contextPath}/css/components/reportForm.css" rel="stylesheet"/>

<form:form action="${param.postPath}" method="post" modelAttribute="reportForm" enctype="multipart/form-data">
  <h2 class="form-title"><spring:message code="components.report.title" /></h2>
  <a class="field-titles">
    <spring:message code='components.report.placeholder' var='placeholder'/>
    <form:textarea cssClass="textarea" name="reportBody" id="reportBody" path="reportBody"
                   placeholder="${placeholder}" />
  </a>
  <form:errors path="reportBody" element="p" cssStyle="color:red"/>

  <br/><br/>
  <button class="submit-report-button" type="submit"><spring:message code="components.report.submit" /></button>
</form:form>
