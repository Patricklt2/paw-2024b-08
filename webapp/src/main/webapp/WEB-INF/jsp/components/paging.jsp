<%-- Usage --%>
<%--
<jsp:include page="components/paging.jsp" >
    <jsp:param name="urlPath" value="threads" />
    <jsp:param name="totalPages" value="5" />
</jsp:include>
--%>

<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<link rel="stylesheet" href="<c:out value='${pageContext.request.contextPath}/css/components/paging.css' />">

<c:set var="cpg" value="${param.page == null || param.page < 1 ? 1 : param.page}" />

<div class="paging-container">
    <c:if test="${cpg - 4 > 0 && param.totalPages - cpg < 2}">
        <a href="<c:out value='${pageContext.request.contextPath}/${param.urlPath}?page=${cpg - 4}' />">
            <c:out value="${cpg - 4}" />
        </a>
    </c:if>
    <c:if test="${cpg - 3 > 0 && param.totalPages - cpg < 1}">
        <a href="<c:out value='${pageContext.request.contextPath}/${param.urlPath}?page=${cpg - 3}' />">
            <c:out value="${cpg - 3}" />
        </a>
    </c:if>
    <c:if test="${cpg - 2 > 0}">
        <a href="<c:out value='${pageContext.request.contextPath}/${param.urlPath}?page=${cpg - 2}' />">
            <c:out value="${cpg - 2}" />
        </a>
    </c:if>
    <c:if test="${cpg - 1 > 0}">
        <a href="<c:out value='${pageContext.request.contextPath}/${param.urlPath}?page=${cpg - 1}' />">
            <c:out value="${cpg - 1}" />
        </a>
    </c:if>
    <c:if test="${param.totalPages > 1}">
        <a href="<c:out value='${pageContext.request.contextPath}/${param.urlPath}?page=${cpg}' />" class="current-page">
            <c:out value="${cpg}" />
        </a>
    </c:if>
    <c:if test="${cpg + 1 <= param.totalPages}">
        <a href="<c:out value='${pageContext.request.contextPath}/${param.urlPath}?page=${cpg + 1}' />">
            <c:out value="${cpg + 1}" />
        </a>
    </c:if>
    <c:if test="${cpg + 2 <= param.totalPages}">
        <a href="<c:out value='${pageContext.request.contextPath}/${param.urlPath}?page=${cpg + 2}' />">
            <c:out value="${cpg + 2}" />
        </a>
    </c:if>
    <c:if test="${cpg + 3 <= param.totalPages && cpg < 3}">
        <a href="<c:out value='${pageContext.request.contextPath}/${param.urlPath}?page=${cpg + 3}' />">
            <c:out value="${cpg + 3}" />
        </a>
    </c:if>
    <c:if test="${cpg + 4 <= param.totalPages && cpg < 2}">
        <a href="<c:out value='${pageContext.request.contextPath}/${param.urlPath}?page=${cpg + 4}' />">
            <c:out value="${cpg + 4}" />
        </a>
    </c:if>
</div>