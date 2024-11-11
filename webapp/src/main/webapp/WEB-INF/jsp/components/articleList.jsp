<%-- Usage --%>
<%--
<c:set var="threads" value="${userthreads}" scope="request" />
<jsp:include page="components/thread.jsp" >
    <jsp:param name="title" value="User threads" />
    <jsp:param name="urlPath" value="user/${username}/threads" />
    <jsp:param name="totalPages" value="5" />
    <jsp:param name="searchParam" value="page" />
</jsp:include>
--%>

<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<link rel="stylesheet" href="${pageContext.request.contextPath}/css/components/threadList.css">

<section class="questions-list">
  <c:if test="${not empty param.title}">
    <h2 class="featured">
      <c:out value="${param.title}" />
    </h2>
  </c:if>

  <c:if test="${param.current != 'tags-search'}">
    <form id="thread-filter" class="thread-filter" action="<c:out value='${pageContext.request.contextPath}/${param.postPath}' />" method="get">
      <div class="sort-button-container">
        <select name="order" class="sorting-button" id="sortButton" onchange="this.form.submit()">
          <option value="newest" ${(empty param.order || param.order == 'newest') ? 'selected': ''}><spring:message code="filter.newest" /></option>
          <option value="oldest" ${param.order == 'oldest' ? 'selected': ''}><spring:message code="filter.oldest" /></option>
          <option value="most_answers" ${param.order == 'most_answers' ? 'selected': ''}><spring:message code="filter.answers.most" /></option>
          <option value="least_answers" ${param.order == 'least_answers' ? 'selected': ''}><spring:message code="filter.answers.least" /></option>
        </select>
      </div>
    </form>
  </c:if>

  <c:if test="${!empty articles}">
    <c:forEach var="article" items="${articles}">
      <c:set var="article_tags" value="${article.tags}" scope="request" />
      <jsp:include page="article.jsp">
        <jsp:param name="title" value="${article.title}" />
        <jsp:param name="body" value="${article.body}" />
        <jsp:param name="username" value="${article.user.username}" />
        <jsp:param name="ranking" value="${article.user.position}" />
        <jsp:param name="createdAt" value="${article.createdAt}" />
        <jsp:param name="id" value="${article.id}" />
        <jsp:param name="profilePicture" value="${article.user.profilePicture}" />
        <jsp:param name="linked" value="true" />
        <jsp:param name="community" value="${param.community}" />
        <jsp:param name="attachment" value="${article.attachments}"/>
      </jsp:include>
    </c:forEach>
  </c:if>
  <c:if test="${empty articles}">
    <div class="error">
      <h1>
        <spring:message code="components.articleList.empty" />
      </h1>
      <img
              src="https://cdn.dribbble.com/users/331307/screenshots/4688503/robot-drib.gif"
              class="empty-list-gif"
              alt="No results found" />
    </div>
  </c:if>

  <br>
  <c:choose>
    <c:when test="${param.location == 'landing'}">
      <div class="landing-pagination">
        <jsp:include page="paging.jsp" >
          <jsp:param name="urlPath" value="${param.urlPath}" />
          <jsp:param name="totalPages" value="${param.totalPages}" />
          <jsp:param name="searchParam" value="${param.searchParam}" />
        </jsp:include>
      </div>
    </c:when>
    <c:otherwise>
      <jsp:include page="paging.jsp" >
        <jsp:param name="urlPath" value="${param.urlPath}" />
        <jsp:param name="totalPages" value="${param.totalPages}" />
        <jsp:param name="searchParam" value="${param.searchParam}" />
      </jsp:include>
    </c:otherwise>
  </c:choose>
</section>
