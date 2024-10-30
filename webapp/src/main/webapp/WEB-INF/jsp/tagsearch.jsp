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
    <script src="${pageContext.request.contextPath}/js/forms.js" defer></script>
</head>
<body>
    <jsp:include page="components/navbar.jsp">
        <jsp:param name="current" value="tags-search"/>
    </jsp:include>
    <main>
        <h2 class="tagsearch-title"><spring:message code='page.search.tags.title' /></h2>
        <div class="trending-tag-list">
            <h3 class="trending-tag-title"><spring:message code='page.search.tags.trending' /></h3>
            <div class="trending-tags-container">
                <c:forEach var="tag" items="${tags}" begin="25" end="34">
                    <label class="tags" for="<c:out value='${tag.id}' />"><spring:message code='tags.value.${tag.tag}' /></label>
                </c:forEach>
            </div>
        </div>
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
                            value="<c:out value='${tag.tag}'/>"
                            ${query.contains(tag.tag) ? "checked" : ""}
                            onchange="this.form.submit()"
                        />
                        <label class="tag ${query.contains(tag.tag) ? 'clicked' : ''}" for="<c:out value='${tag.id}' />">
                            <span><spring:message code="tags.value.${tag.tag}" htmlEscape="true" /></span>
                            <a class='tag-cross'>&#10005;</a>
                        </label>
                    </c:forEach>
                </div>
                <div class="sort-button-position">
                    <select name="order" class="tag-sorting-button" id="sortButton" onchange="this.form.submit()">
                        <option value="newest" ${(empty param.order || param.order == 'newest') ? 'selected': ''}><spring:message code="filter.newest" /></option>
                        <option value="oldest" ${param.order == 'oldest' ? 'selected': ''}><spring:message code="filter.oldest" /></option>
                        <option value="most_answers" ${param.order == 'most_answers' ? 'selected': ''}><spring:message code="filter.answers.most" /></option>
                        <option value="least_answers" ${param.order == 'least_answers' ? 'selected': ''}><spring:message code="filter.answers.least" /></option>
                    </select>
                </div>
            </form>

        </div>
        <div>
            <c:if test="${empty query}">
                <p class="results"><spring:message code="page.search.tags.results.initial" /></p>
            </c:if>
            <c:if test="${!empty query}">
                <jsp:include page="components/threadList.jsp">
                    <jsp:param name="title" value="" />
                    <jsp:param name="current" value="tags-search" />
                    <jsp:param name="urlPath" value="tags" />
                    <jsp:param name="totalPages" value="${pagination.totalPages}" />
                    <jsp:param name="searchParam" value="page" />
                </jsp:include>
            </c:if>
        </div>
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
