<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html lang="<spring:message code='misc.language.code' />">
<head>
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <link href="${pageContext.request.contextPath}/css/createThread.css" rel="stylesheet"/>
    <meta charset="UTF-8">
    <title><spring:message code="page.create.title" /></title>
</head>
<body>
<jsp:include page="components/navbar.jsp" />

<form:form action="${pageContext.request.contextPath}/createThread" method="post" modelAttribute="createThread" enctype="multipart/form-data" class="create-thread">
    <h2 class="form-title"><spring:message code="page.create.title" /></h2>

    <a class="field-titles"><form:label path="title"><spring:message code="page.create.form.title" />:</form:label></a>
    <form:input type="text" id="title" path="title"/>
    <form:errors path="title" element="p" cssStyle="color:red"/>

    <a class="field-titles"><form:label path="body"><spring:message code="page.create.form.description" />:</form:label></a>
    <form:textarea id="body" rows="10" cols="50" path="body"/>
    <form:errors path="body" element="p" cssStyle="color:red"/>

    <a class="field-titles"><label for="tag_search"><spring:message code="page.create.form.tags" />:</label></a>
    <div class="wrap">
        <div class="js-sayt sayt">
            <input type="text" id="tag_search" class="sayt__input">
            <span class="js-sayt-suggestion sayt__suggestion"></span>
            <span class="js-sayt-text-dump sayt__text-dump"></span>
        </div>
    </div>
    <div class="tags-container">
        <c:forEach var="tag" items="${tagList}">
            <form:checkbox path="tags" id="T-${tag.id}" value="${tag.tag}" style="display:none;" />
            <form:label for="T-${tag.id}" class="tag" path="tags">
                <spring:message code="tags.value.${tag.tag}" htmlEscape="true" />
            </form:label>
        </c:forEach>
    </div>

    <form:errors path="tags" element="p" cssStyle="color:red"/>

    <a class="field-titles"><form:label path="attachments"><spring:message code="page.create.form.images" /></form:label></a>
    <form:input type="file" multiple="true" accept="image/png,image/jpeg" id="attachments" path="attachments" name="attachments[]" cssStyle="background:white"/>
    <form:errors path="attachments" element="p" cssStyle="color:red"/>

    <button type="submit" class="submit-button"><spring:message code="page.create.form.submit" /></button>
</form:form>

<jsp:include page="components/footer.jsp" />
</body>

<script>
    let curr = null;
    let dictionary = [];

    function closest(query) {
        return dictionary.find(e => {
            if (e.el.classList.contains('clicked')) return false;
            const normalized = query.normalize('NFD').replace(/\p{Diacritic}/gu, '').toLowerCase();
            return e.name.toLowerCase().startsWith(normalized);
        }) ?? null;
    }

    document.addEventListener('DOMContentLoaded', function() {
        const tags = document.querySelectorAll('.tag');

        tags.forEach(function(tag) {
            tag.addEventListener('click', function() {
                if (tag.classList.contains('clicked')) {
                    tag.classList.remove('clicked');
                } else {
                    tag.classList.add('clicked');
                }
            });
        });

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
