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

<c:url var="baseUrl" value="/${param.urlPath}?" />

<div class="paging-container" data-url="<c:out value='${pageContext.request.contextPath}/${param.urlPath}' />">
    <c:if test="${param.totalPages > 1}">
        <button onclick="updatePage(1)" class="${cpg != 1 ? "" : "disabled"}">
            <spring:message code="components.paging.first" />
        </button>

        <%-- Ugh, looks like React :puah: --%>
        <button onclick="updatePage(<c:out value='${cpg - 1}' />)" class="${cpg > 1 ? "" : "disabled"}">
            <spring:message code="components.paging.previous" />
        </button>
        
        <button onclick="updatePage(<c:out value='${cpg}' />)" class="current-page">
            <c:out value="${cpg}" />
        </button>

        <button onclick="updatePage(<c:out value='${cpg + 1}' />)" class="${cpg + 1 <= param.totalPages ? "" : "disabled"}">
            <spring:message code="components.paging.next" />
        </button>

        <button onclick="updatePage(<c:out value='${param.totalPages}' />)" class="${cpg != param.totalPages ? "" : "disabled"}">
            <spring:message code="components.paging.last" />
        </button>
    </c:if>
</div>

<script>
    const url = new URL(window.location.origin + "<c:out value='${baseUrl}' />");
    const searchParams = new URLSearchParams(window.location.search);
    const pageParam = "<c:out value='${param.searchParam}' />";

    function updatePage(page) {
        // Unfortunatelly, there's no (worthy) way to assign all searchParams at once
        searchParams.forEach((value, key) => {
            // Who was the brain-dead that decided to make the variables order reversed?
            url.searchParams.append(key, value);
        });

        // Overwrite the page param
        url.searchParams.set(pageParam, page);
        window.location.href = url.toString();
    }
</script>
