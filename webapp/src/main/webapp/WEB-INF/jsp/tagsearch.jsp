<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html lang="<spring:message code='misc.language.code' />">
<head>
    <meta charset="UTF-8">
    <link href="${pageContext.request.contextPath}/css/tagsearch.css" rel="stylesheet"/>
    <title><spring:message code='page.search.tags.title' /></title>
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <script src="${pageContext.request.contextPath}/js/tags.js" defer></script>
</head>
<body>
    <jsp:include page="components/navbar.jsp">
        <jsp:param name="current" value="tags-search"/>
    </jsp:include>
    <main>
        <h2 class="tagsearch-title"><spring:message code='page.search.tags.title' /></h2>
        <div class="tag-list">
            <form id="tagsForm" class="tag-search" action="<c:out value='${pageContext.request.contextPath}/tags' />" method="get">
                <div class="wrap">
                    <div class="js-sayt sayt">
                        <input type="text" id="tag_search" class="sayt__input" placeholder="Tag" autofocus />
                        <span class="js-sayt-suggestion sayt__suggestion"></span>
                        <span class="js-sayt-text-dump sayt__text-dump"></span>
                    </div>
                </div>
                <div class="tags-container">
                    <c:forEach var="tag" items="${tags}">
                        <input
                            type="checkbox"
                            id="<c:out value='${tag.id}' />"
                            name="t"
                            class="tag-checkbox"
                            style="display: none;"
                            value="<c:out value='${tag.tag}' />"
                            ${query.contains(tag.tag) ? "checked" : ""}
                            onchange="this.form.submit()"
                        />
                        <label class="tag ${query.contains(tag.tag) ? 'clicked' : ''}" for="<c:out value='${tag.id}' />">
                            <spring:message code="tags.value.${tag.tag}" htmlEscape="true" />
                        </label>
                    </c:forEach>
                </div>
            </form>
            <div class="sort-button-position">
                <button class="sorting-button" id="sortButton">
        <span class="sorting-button-text">
            <i class="material-icons">sort</i> Sort by
            <i class="material-icons dropdown-arrow" id="dropdownArrow">arrow_drop_down</i>
        </span>
                </button>
                <div class="sort-dropdown" id="sortDropdown">
                    <ul>
                        <li href="#"><a >Date: Newest first</a></li>
                        <li href="#"><a>Date: Oldest first</a></li>
                        <li href="#"><a>Comments: High to Low</a></li>
                        <li href="#"><a>Comments: Low to High</a></li>
                    </ul>
                </div>
            </div>
        </div>
        <div>
            <c:if test="${!empty threads && !empty query}">
                <c:forEach var="thread" items="${threads}">
                    <c:set var="thread_tags" value="${thread.tags}" scope="request" />
                    <jsp:include page="components/thread.jsp" >
                        <jsp:param name="id" value="${thread.id}" />
                        <jsp:param name="title" value="${thread.title}" />
                        <jsp:param name="body" value="${thread.body}" />
                        <jsp:param name="username" value="${thread.user.username}" />
                        <jsp:param name="answerCount" value="${thread.answerCount}" />
                        <jsp:param name="showBody" value="false"/>
                        <jsp:param name="linked" value="true" />
                        <jsp:param name="answered" value="${thread.correct != null}" />
                        <jsp:param name="createdAt" value="${thread.createdAt}" />
                    </jsp:include>
                </c:forEach>
            </c:if>
            <c:if test="${empty threads && !empty query}">
                <p class="results"><spring:message code="page.search.tags.results.empty" /></p>
                <p class="results"><spring:message code="page.search.tags.results.empty.tip" /></p>
            </c:if>
            <c:if test="${empty query}">
                <p class="results"><spring:message code="page.search.tags.results.initial" /></p>
            </c:if>
        </div>
        <jsp:include page="components/paging.jsp" >
            <jsp:param name="urlPath" value="tags" />
            <jsp:param name="totalPages" value="${pagination.totalPages}" />
            <jsp:param name="searchParam" value="page" />
        </jsp:include>
    </main>
    <jsp:include page="components/footer.jsp" />
</body>

<script>
    document.addEventListener("DOMContentLoaded", function() {
        const sortButton = document.getElementById('sortButton');
        const sortDropdown = document.getElementById('sortDropdown');

        sortButton.addEventListener('click', function(event) {
            event.stopPropagation();
            const isOpen = sortDropdown.classList.contains('show-dropdown');

            if (isOpen) {
                sortDropdown.classList.add('dropdown-width');
                sortDropdown.classList.remove('show-dropdown');
                sortButton.classList.remove('open');

                setTimeout(() => {
                    sortDropdown.style.visibility = 'hidden';
                }, 300);
            } else {
                sortDropdown.style.visibility = 'visible';
                sortDropdown.classList.add('show-dropdown');
                sortButton.classList.add('open');
            }
        });

        document.addEventListener('click', function(event) {
            if (!sortButton.contains(event.target)) {
                sortDropdown.classList.add('dropdown-width');
                sortDropdown.classList.remove('show-dropdown');
                sortButton.classList.remove('open');

                setTimeout(() => {
                    sortDropdown.style.visibility = 'hidden';
                }, 300);
            }
        });
    });

</script>

</html>
