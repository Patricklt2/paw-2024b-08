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
                        <jsp:param name="answered" value="${thread.correct != 0}" />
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
    let curr = null;
    let dictionary = [];

    function closest(query) {
        return dictionary.find(e => {
            console.log(e.el);
            if (e.el.classList.contains('clicked')) return false;
            const normalized = query.normalize('NFD').replace(/\p{Diacritic}/gu, '').toLowerCase();
            return e.name.toLowerCase().startsWith(normalized);
        }) ?? null;
    }

    document.addEventListener('DOMContentLoaded', function() {
        const tags = document.querySelectorAll('.tag');

        // https://codepen.io/dwidomski/pen/OWOBdr but with some tweaks :)
        dictionary = [...tags].map(tag => ({
            el: tag,
            name: tag.innerText.trim().normalize('NFD').replace(/\p{Diacritic}/gu, '')
        })).sort((a, b) => a.name.localeCompare(b.name));

        const sayt = document.querySelector('.js-sayt');
        const suggestionOutput = document.querySelector('.js-sayt-suggestion');

        function displaySuggestion(inputValue, suggestionText) {
            if (!suggestionText) {
                suggestionOutput.innerText = "";
                return;
            }

            const remainingSuggestion = suggestionText.substring(inputValue.length);

            suggestionOutput.innerText = inputValue + remainingSuggestion;
        }

        sayt.addEventListener('keydown', event => {
            if (event.key === 'Tab' && curr) {
                event.preventDefault();

                event.target.value = curr.name;
                displaySuggestion("");
            }

            if (event.key === 'Enter') {
                event.preventDefault();

                if (curr) {
                    curr.el.click();
                    curr = null;

                    event.target.value = "";
                    displaySuggestion("");
                }
            }
        });

        sayt.addEventListener('input', event => {
            const input = event.target;
            const value = input.value;

            curr = value.length ? closest(value) : null;
            displaySuggestion(value, curr?.name);
        });
    });
</script>
</html>
