<%-- Usage --%>
<%--
<jsp:include page="components/paging.jsp" >
    <jsp:param name="urlPath" value="threads" />
    <jsp:param name="totalPages" value="5" />
    <jsp:param name="searchParam" value="page" />
</jsp:include>
--%>

<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<link rel="stylesheet" href="${pageContext.request.contextPath}/css/components/paging.css">

<c:set var="cpg" value="${
    (param.page == null || param.page < 1)
        ? 1
        : param.page
}" />

<div class="paging-container">
    <c:if test="${param.totalPages > 1}">
        <a href="<c:out value='${pageContext.request.contextPath}/${param.urlPath}?${param.searchParam}=1' />" class="${cpg != 1 ? "" : "disabled"}">
            <spring:message code="components.paging.first" />
        </a>

        <a href="<c:out value='${pageContext.request.contextPath}/${param.urlPath}?${param.searchParam}=${cpg - 1}' />" class="${cpg > 1 ? "" : "disabled"}">
            <spring:message code="components.paging.previous" />
        </a>
        
        <a href="<c:out value='${pageContext.request.contextPath}/${param.urlPath}?${param.searchParam}=${cpg}' />" class="current-page">
            <c:out value="${cpg}" />
        </a>

        <a href="<c:out value='${pageContext.request.contextPath}/${param.urlPath}?${param.searchParam}=${cpg + 1}' />" class="${cpg + 1 <= param.totalPages ? "" : "disabled"}">
            <spring:message code="components.paging.next" />
        </a>

        <a href="<c:out value='${pageContext.request.contextPath}/${param.urlPath}?${param.searchParam}=${param.totalPages}' />" class="${cpg != param.totalPages ? "" : "disabled"}">
            <spring:message code="components.paging.last" />
        </a>
    </c:if>
</div>
