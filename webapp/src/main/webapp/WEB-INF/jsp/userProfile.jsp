<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html lang="<spring:message code='misc.language.code' />">
<head>
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <link href="${pageContext.request.contextPath}/css/userProfile.css" rel="stylesheet"/>
    <title><spring:message code="page.profile.title" /></title>
</head>
<body>
<jsp:include page="components/navbar.jsp"/>

<h1 class="profile-title"><spring:message code="page.profile.welcome" />, <c:out value="${user.username}" />!</h1>
<main>
    <div class="user-box">

        <div class="user-left">
            <img src="https://www.rollingstone.com/wp-content/uploads/2021/11/Many-faces-of-Duo.jpg?w=1581&h=1054&crop=1" alt="Profile Picture" class="profile-picture"/>
            <p class="username"><c:out value="${user.username}" /></p>
        </div>

        <div class="user-right">
            <div class="section">
                <p class="section-title"><spring:message code="page.profile.my.info" /></p>
                <div class="user-info">
                    <p><strong><spring:message code="page.profile.email" />:</strong> <c:out value="${user.email}" /></p>
                    <p><strong><spring:message code="page.profile.language" />:</strong> English</p>
                </div>
            </div>


            <div class="section">
                <p class="section-title"><spring:message code="page.profile.my.content" /></p>
                <div class="user-content">
                    <button onclick="window.location.href='${pageContext.request.contextPath}/myThreads';" type="button"><spring:message code="page.profile.my.threads" /></button>
                    <%--button type="button">My Answers</button--%>
                </div>
            </div>
        </div>
    </div>

</main>

<jsp:include page="components/footer.jsp"/>
</body>
</html>
