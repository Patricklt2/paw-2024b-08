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
        <h1 class="profile-title"><spring:message code="page.profile.welcome" arguments="${user.username}" /></h1>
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
            <div class="profile-picture" id="profile-picture" onclick="document.querySelector('input#pfp')?.click()">
                <c:choose>
                    <c:when test="${user.profilePicture != null}">
                        <img
                            src="<c:out value='${pageContext.request.contextPath}/api/images/${user.profilePicture}' />"
                            alt="<spring:message code='page.profile.pfp' />"
                        />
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
                    <p><strong><spring:message code="page.profile.language" />:</strong> <spring:message code="misc.language.name" /></p>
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

<jsp:include page="components/footer.jsp"/>
</body>
<script>
    function getRandomColor() {
        const colors = [
            '#AA47BD',
            '#7D57C1',
            '#7B1FA4',
            '#79929E',
            '#455A65',
            '#EC417A',
            '#C1175C',
            '#5D6AC0',
            '#0388D2',
            '#0098A9',
            '#00897B',
            '#004D40',
            '#68A039',
            '#34691E',
            '#8C6E63',
            '#5D4138',
            '#EF6C00',
            '#F6511E',
            '#BD360B'
        ];

        const randomIndex = Math.floor(Math.random() * colors.length);
        return colors[randomIndex];
    }


    window.onload = function() {
        const profilePicture = document.getElementById('profile-picture');
        profilePicture.style.backgroundColor = getRandomColor();
    }
</script>

</html>