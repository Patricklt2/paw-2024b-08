<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<!DOCTYPE html>
<html lang="<spring:message code='misc.language.code' />">
<head>
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <link href="${pageContext.request.contextPath}/css/userProfile.css" rel="stylesheet"/>
    <title><spring:message code="page.profile.title" /></title>
    <script src="${pageContext.request.contextPath}/js/forms.js" defer></script>
</head>
<body>
<jsp:include page="components/navbar.jsp"/>

<c:choose>
    <c:when test="${isCurrentUsersProfile}">
        <h1 class="profile-title"><spring:message code="page.profile.my.welcome" /></h1>
    </c:when>
    <c:otherwise>
        <h1 class="profile-title"><spring:message code="page.profile.welcome" arguments="${user.username}" htmlEscape="true" /></h1>
    </c:otherwise>
</c:choose>
<main>
    <div class="user-box">
        <form:form class="user-left" action="${pageContext.request.contextPath}/user/${user.username}" method="post" modelAttribute="pfp_form" enctype="multipart/form-data">
            <c:if test="${isCurrentUsersProfile}">
                <form:input
                    type="file"
                    accept="image/png,image/jpeg"
                    id="pfp"
                    path="attachments"
                    name="attachments[]"
                    cssStyle="display: none"
                    onchange="this.form.submit()"
                />
                <form:errors path="attachments" element="p" cssStyle="color:red"/>
            </c:if>
            <div class="profile-picture ${isCurrentUsersProfile ? 'can-edit' : ''}" id="profile-picture" onclick="document.querySelector('input#pfp')?.click()">

                <c:choose>
                    <c:when test="${user.position == 1}">
                        <img src="<c:out value='${pageContext.request.contextPath}/resources/gold_laurel.png' />" alt="Gold Laurel" class="laurel-overlay">
                    </c:when>
                    <c:when test="${user.position == 2}">
                        <img src="<c:out value='${pageContext.request.contextPath}/resources/silver_laurel.png' />" alt="Silver Laurel" class="laurel-overlay">
                    </c:when>
                    <c:when test="${user.position == 3}">
                        <img src="<c:out value='${pageContext.request.contextPath}/resources/bronze_laurel.png' />" alt="Bronze Laurel" class="laurel-overlay">
                    </c:when>
                </c:choose>

                <c:choose>
                    <c:when test="${user.profilePicture != null}">
                        <img class="pfp-image" src="<c:out value='${pageContext.request.contextPath}/api/images/${user.profilePicture}' />" alt="<spring:message code='page.profile.pfp' />">
                    </c:when>
                    <c:otherwise>
                        <span class="initial"><c:out value="${user.username.substring(0, 1).toUpperCase()}" /></span>
                    </c:otherwise>
                </c:choose>

                <c:if test="${isCurrentUsersProfile}">
                    <div class="edit-overlay">
                        <i class="material-icons">edit</i>
                        <span><spring:message code="page.profile.pfp.edit" /></span>
                    </div>
                </c:if>
            </div>

            <p class="username"><c:out value="${user.username}" /></p>
        </form:form>

        <div class="user-right">
            <div class="section">
                <p class="section-title"><spring:message code="page.profile.my.info" /></p>
                <div class="user-info">
                    <p><strong><spring:message code="page.profile.email" />:</strong> <c:out value="${user.email}" /></p>
                    <p>
                        <strong><spring:message code="page.profile.language" />:</strong>
                        <c:out value="${user.language.extendedLanguage}" />
                        <c:if test="${isCurrentUsersProfile}">
                            <button type="button" onclick="openLanguageModal()" class="change-language-btn">
                                <spring:message code="page.profile.language.change" />
                            </button>
                        </c:if>
                    </p>
                </div>
            </div>

            <div class="section">
                <p class="section-title">
                    <spring:message code="page.profile.my.content" />
                </p>
                <div class="user-content">
                    <a href="<c:out value='${pageContext.request.contextPath}/user/${user.username}/threads' />">
                        <spring:message code="page.profile.my.threads" />
                    </a>
                    <%--button type="button">My Answers</button--%>
                </div>
            </div>
        </div>
    </div>

</main>

<div id="languageModal" class="modal">
    <div class="modal-content">
        <h3><spring:message code="page.profile.language.select" /></h3>
        <form:form
                id="languageForm"
                action="${pageContext.request.contextPath}/user/${user.username}/change-language"
                method="post"
                modelAttribute="lang_form"
        >
            <form:radiobuttons items="${languages}" itemLabel="extendedLanguage" itemValue="language" path="language" />

            <div class="modal-footer">
                <form:errors path="language" element="p" cssStyle="color:red"/>
                <button type="submit" id="applyButton" class="modal-apply-btn" disabled>
                    <spring:message code="page.profile.apply.changes" />
                </button>
            </div>
        </form:form>
    </div>
</div>

<jsp:include page="components/footer.jsp"/>

</body>
<script>
    function getColorByInitial(initial) {
        const colorsByInitial = {
            A: '#AA47BD', B: '#7D57C1', C: '#7B1FA4', D: '#79929E',
            E: '#455A65', F: '#EC417A', G: '#C1175C', H: '#5D6AC0',
            I: '#0388D2', J: '#0098A9', K: '#00897B', L: '#004D40',
            M: '#68A039', N: '#34691E', O: '#8C6E63', P: '#5D4138',
            Q: '#EF6C00', R: '#F6511E', S: '#BD360B', T: '#5D6AC0',
            U: '#0388D2', V: '#0098A9', W: '#AA47BD', X: '#7D57C1',
            Y: '#7B1FA4', Z: '#79929E'
        };

        return colorsByInitial[initial.toUpperCase()] || '#455A65';
    }

    window.onload = function() {
        const profilePicture = document.getElementById('profile-picture');
        const usernameInitial = document.querySelector('.initial').innerText.trim().charAt(0);
        profilePicture.style.backgroundColor = getColorByInitial(usernameInitial);
    }

    function applyLanguageChange() {
        document.getElementById("languageForm").submit();
    }

    function openLanguageModal() {
        document.getElementById("languageModal").style.display = "flex";
    }

    window.onclick = function(event) {
        const modal = document.getElementById("languageModal");
        if (event.target == modal) {
            modal.style.display = "none";
        }
    }

    document.addEventListener("DOMContentLoaded", function () {
        const applyButton = document.getElementById("applyButton");
        const radioButtons = document.querySelectorAll("input[name='language']");

        radioButtons.forEach(radio => {
            radio.addEventListener("change", function () {
                applyButton.disabled = !Array.from(radioButtons).some(r => r.checked);
            });
        });
    });

</script>
</html>
