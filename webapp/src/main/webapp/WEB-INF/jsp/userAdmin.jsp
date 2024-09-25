<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html lang="<spring:message code='misc.language.code' />">
<head>
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <link href="${pageContext.request.contextPath}/css/userAdmin.css" rel="stylesheet"/>
    <title><spring:message code="page.profile.title" /></title>
</head>
<body>
<jsp:include page="components/navbar.jsp"/>

<h1 class="profile-title"><spring:message code="page.profile.welcome" />, <c:out value="${user.username}" />!</h1>
<main>
    <div class="admin-container">
        <div class="admin-menu">
            <ul>
                <li id="blocked-users" class="menu-item selected" onclick="showBlockedUsers()">Blocked Users</li>
                <li id="reports" class="menu-item not-selected" onclick="showReports()">Reports</li>
            </ul>
        </div>
        <div class="content-area">
            <div id="blocked-users-list" class="content-block">
                <h3 class="admin-section-titles">Blocked Users</h3>
                <div class="blocked-users-table">
                    <div class="blocked-user-row">
                        <span class="blocked-user-name">User 1 - Reason: Offensive Language</span>
                        <button class="unblock-button">Unblock</button>
                    </div>
                    <div class="blocked-user-row">
                        <span class="blocked-user-name">User 2 - Reason: Spam</span>
                        <button class="unblock-button">Unblock</button>
                    </div>
                    <div class="blocked-user-row">
                        <span class="blocked-user-name">User 3 - Reason: Offensive Language</span>
                        <button class="unblock-button">Unblock</button>
                    </div>
                    <div class="blocked-user-row">
                        <span class="blocked-user-name">User 4 - Reason: Inappropriate content</span>
                        <button class="unblock-button">Unblock</button>
                    </div>
                </div>
            </div>
            <div id="reports-list" class="content-block" style="display: none;">
                <h3 class="admin-section-titles">Reports</h3>
                <div class="report-buttons">
                    <button onclick="showReportedThreads()">Show Reported Threads</button>
                    <button onclick="showReportedAnswers()">Show Reported Answers</button>
                </div>
                <div id="reported-threads-list">
                    <h4>Reported Threads</h4>
                    <ul>
                        <li>Thread 1 - Reason: Duplicate Question</li>
                        <li>Thread 2 - Reason: Inappropriate Content</li>
                        <li>Thread 3 - Reason: Off-topic</li>
                    </ul>
                </div>
                <div id="reported-answers-list" style="display: none;">
                    <h4>Reported Answers</h4>
                    <ul>
                        <li>Answer 1 - Reason: Offensive Language</li>
                        <li>Answer 2 - Reason: Spam</li>
                        <li>Answer 3 - Reason: Inaccurate Information</li>
                    </ul>
                </div>
            </div>
        </div>
    </div>



</main>

<jsp:include page="components/footer.jsp"/>
</body>

<script>
    function showBlockedUsers() {
        document.getElementById('blocked-users-list').style.display = 'block';
        document.getElementById('reports-list').style.display = 'none';
        document.getElementById('blocked-users').classList.remove('not-selected');
        document.getElementById('blocked-users').classList.add('selected');
        document.getElementById('reports').classList.remove('selected');
        document.getElementById('reports').classList.add('not-selected');
    }

    function showReports() {
        document.getElementById('blocked-users-list').style.display = 'none';
        document.getElementById('reports-list').style.display = 'block';
        document.getElementById('reports').classList.remove('not-selected');
        document.getElementById('reports').classList.add('selected');
        document.getElementById('blocked-users').classList.remove('selected');
        document.getElementById('blocked-users').classList.add('not-selected');
    }

    function showReportedThreads() {
        document.getElementById('reported-threads-list').style.display = 'block';
        document.getElementById('reported-answers-list').style.display = 'none';
    }

    function showReportedAnswers() {
        document.getElementById('reported-threads-list').style.display = 'none';
        document.getElementById('reported-answers-list').style.display = 'block';
    }

</script>
</html>
