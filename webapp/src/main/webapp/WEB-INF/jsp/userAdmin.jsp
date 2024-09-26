<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html lang="<spring:message code='misc.language.code' />">
<head>
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <link href="${pageContext.request.contextPath}/css/userAdmin.css" rel="stylesheet"/>
    <title><spring:message code="page.profile.tab.title" /></title>
</head>
<body>
<jsp:include page="components/navbar.jsp"/>

<h1 class="profile-title"><spring:message code="page.admin.profile.title" /></h1>
<main>

    <div class="admin-container">
        <div class="admin-menu">
            <ul>
                <li id="blocked-users" class="${current_view == 'users' ? 'menu-item selected' : 'menu-item not-selected'}"><a href="${pageContext.request.contextPath}/admin/users">Show Blocked Users</a></li>
                <li id="reports" class="${(current_view == 'threads' || current_view == 'answers') ? 'menu-item selected' : 'menu-item not-selected'}"><a href="${pageContext.request.contextPath}/admin/reports/threads">Reports</a></li>
            </ul>
        </div>

        <c:choose>
        <c:when test="${current_view.equals('users')}">
        <div class="content-area">
            <div id="blocked-users-list" class="content-block">
                <h3 class="admin-section-titles">Blocked Users</h3>
                <div class="blocked-users-table">
                    <c:forEach var="user" items="${blocked_users}">
                        <div class="blocked-user-row">
                            <span class="blocked-user-name"><c:out value="${user.username}"/></span>
                            <button class="unblock-button">Unblock</button>
                        </div>
                    </c:forEach>
                </div>
            </div>
            </c:when>
            <c:when test="${current_view == 'threads' || current_view == 'answers'}">
                <div id="reports-list" class="content-block" style="display: block;">
                    <h3 class="admin-section-titles">Reports</h3>
                    <div class="report-buttons">
                        <button><a href="${pageContext.request.contextPath}/admin/reports/threads">Show Reported Threads</a></button>
                        <button><a href="${pageContext.request.contextPath}/admin/reports/answers">Show Reported Answers</a></button>
                    </div>
                    <c:choose>
                        <c:when test="${current_view.equals('threads')}">
                            <div id="reported-threads-list">
                                <h4>Reported Threads</h4>
                                <ul>
                                    <li>Thread 1 - Reason: Duplicate Question</li>
                                    <li>Thread 2 - Reason: Inappropriate Content</li>
                                    <li>Thread 3 - Reason: Off-topic</li>
                                </ul>
                            </div>
                        </c:when>
                        <c:when test="${current_view.equals('answers')}">
                            <div id="reported-answers-list" style="display: block;">
                                <h4>Reported Answers</h4>
                                <ul>
                                    <li>Answer 1 - Reason: Offensive Language</li>
                                    <li>Answer 2 - Reason: Spam</li>
                                    <li>Answer 3 - Reason: Inaccurate Information</li>
                                </ul>
                            </div>
                        </c:when>
                    </c:choose>
                </div>
            </c:when>
            </c:choose>
    </div>


</main>

<jsp:include page="components/footer.jsp"/>
</body>
</html>
