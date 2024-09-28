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
                <li id="blocked-users" class="${current_view == 'blockedUsers' ? 'menu-item selected' : 'menu-item not-selected'}"><a href="${pageContext.request.contextPath}/admin/blockedUsers"><spring:message code="page.admin.blockedUsers"/></a></li>
                <li id="reports" class="${(current_view == 'threads' || current_view == 'answers') ? 'menu-item selected' : 'menu-item not-selected'}"><a href="${pageContext.request.contextPath}/admin/reports/threads"><spring:message code="page.admin.reports"/></a></li>
            </ul>
        </div>

        <c:choose>
        <c:when test="${current_view.equals('blockedUsers')}">
        <div class="content-area">
            <div id="blocked-users-list" class="content-block">
                <h3 class="admin-section-titles"><spring:message code="page.admin.blockedUsers"/></h3>
                <div class="blocked-users-table">
                    <c:forEach var="user" items="${blocked_users}">
                        <div class="blocked-user-row">
                            <span class="blocked-user-name"><c:out value="${user.username}"/></span>
                            <form action="${pageContext.request.contextPath}/admin/blockedUsers/unblock?id=${user.id}" method="POST" style="display: inline;">
                                <button type="submit"><spring:message code="page.admin.blockedUsers.unblock"/></button>
                            </form>
                        </div>
                    </c:forEach>
                </div>
            </div>
            </c:when>
            <c:when test="${current_view == 'threads' || current_view == 'answers'}">
                <div id="reports-list" class="content-block" style="display: block;">
                    <h3 class="admin-section-titles">Reports</h3>
                    <div class="report-buttons">
                        <button><a href="${pageContext.request.contextPath}/admin/reports/threads"><spring:message code="page.admin.reports.threads"/></a></button>
                        <button><a href="${pageContext.request.contextPath}/admin/reports/answers"><spring:message code="page.admin.reports.answers"/></a></button>
                    </div>
                    <c:choose>
                        <c:when test="${current_view.equals('threads')}">
                            <div id="reported-threads-list">
                                <h4>Reported Threads</h4>
                                <c:forEach var="thread_report" items="${thread_reports}">
                                    <div class="answer-report" id="${thread_report.id}">
                                        <div class="ar-body">
                                            <p><strong><spring:message code="page.admin.reports.threads.title"/>:</strong> <c:out value="${thread_report.reportedThread.title}"/></p>
                                            <p><strong><spring:message code="page.admin.reports.threads.body"/>:</strong> <c:out value="${thread_report.reportedThread.body}"/></p>
                                            <p><strong><spring:message code="page.admin.reports.reason"/>:</strong> <c:out value="${thread_report.reportReason}"/></p>

                                            <div class="ar-footer">
                                                <form action="${pageContext.request.contextPath}/admin/reports/thread/accept?id=${thread_report.id}" method="POST" style="display: inline;">
                                                    <button type="submit"><spring:message code="page.admin.reports.accept"/></button>
                                                </form>

                                                <form action="${pageContext.request.contextPath}/admin/reports/thread/acceptAndBlock?id=${thread_report.id}" method="POST" style="display: inline;">
                                                    <button type="submit"><spring:message code="page.admin.reports.accept.block"/></button>
                                                </form>

                                                <form action="${pageContext.request.contextPath}/admin/reports/thread/reject?id=${thread_report.id}" method="POST" style="display: inline;">
                                                    <button type="submit"><spring:message code="page.admin.reports.reject"/></button>
                                                </form>
                                            </div>
                                        </div>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:when>
                        <c:when test="${current_view.equals('answers')}">
                            <div id="reported-answers-list" style="display: block;">
                                <h4>Reported Answers</h4>
                                <c:forEach var="answer_report" items="${answer_reports}">
                                    <div class="answer-report" id="${answer_report.id}">
                                        <div class="ar-body">
                                            <p><strong><spring:message code="page.admin.reports.answers.body"/>:</strong> <c:out value="${answer_report.reportedAnswer.body}"/></p>
                                            <p><strong><spring:message code="page.admin.reports.reason"/>:</strong> <c:out value="${answer_report.reportReason}"/></p>

                                            <div class="ar-footer">
                                                <form action="${pageContext.request.contextPath}/admin/reports/answers/accept?id=${answer_report.id}" method="POST" style="display: inline;">
                                                    <button type="submit"><spring:message code="page.admin.reports.accept"/></button>
                                                </form>

                                                <form action="${pageContext.request.contextPath}/admin/reports/answers/acceptAndBlock?id=${answer_report.id}" method="POST" style="display: inline;">
                                                    <button type="submit"><spring:message code="page.admin.reports.accept.block"/></button>
                                                </form>

                                                <form action="${pageContext.request.contextPath}/admin/reports/answers/reject?id=${answer_report.id}" method="POST" style="display: inline;">
                                                    <button type="submit"><spring:message code="page.admin.reports.reject"/></button>
                                                </form>
                                            </div>
                                        </div>
                                    </div>
                                </c:forEach>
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
