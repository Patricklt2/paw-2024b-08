<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html lang="<spring:message code='misc.language.code' />">
<head>
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <link href="${pageContext.request.contextPath}/css/userAdmin.css" rel="stylesheet"/>
    <link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined" rel="stylesheet">
    <title><spring:message code="page.profile.tab.title" /></title>
    <script src="${pageContext.request.contextPath}/js/forms.js" defer></script>
</head>
<body>
<jsp:include page="components/navbar.jsp">
    <jsp:param name="current" value="admin"/>
</jsp:include>

<h1 class="profile-title"><spring:message code="page.admin.profile.title" /></h1>
<main>

    <div class="admin-container">
        <div class="admin-menu">
            <ul>
                <li id="users" onclick="location.href='${pageContext.request.contextPath}/admin/users';" style="cursor: pointer;" class="${current_view == 'users' ? 'menu-item selected' : 'menu-item not-selected'}"><a class="admin-menu-options" ><spring:message code="page.admin.users"/></a></li>
                <li id="blocked-users" onclick="location.href='${pageContext.request.contextPath}/admin/blockedUsers';" class="${current_view == 'blockedUsers' ? 'menu-item selected' : 'menu-item not-selected'}"><a class="admin-menu-options"><spring:message code="page.admin.blockedUsers"/></a></li>
                <li id="reports" onclick="location.href='${pageContext.request.contextPath}/admin/reports/threads';" class="${(current_view == 'threads' || current_view == 'answers') ? 'menu-item selected' : 'menu-item not-selected'}"><a class="admin-menu-options"><spring:message code="page.admin.reports"/></a></li>
            </ul>
        </div>

        <c:choose>

        <c:when test="${current_view.equals('users')}">

        <div class="content-area">
            <form action="${pageContext.request.contextPath}/admin/users?userQuery={userQuery}" method="get">
                <input class="user-search-tab" type="text" name="userQuery" placeholder="Search for a user" required />
                <button type="submit" class="search-user-button">Search</button>
            </form>
            <div id="blocked-users-list" class="content-block">
                <div class="blocked-users-table">
                    <c:choose>
<<<<<<< Updated upstream
                        <c:when test="${user != null}">
                            <span class="user-name">${user.username}</span>
                            <c:if test="${isBlocked}">
                            <span class="blocked-status">Blocked</span>
                            </c:if>
                            <c:if test="${isAdmin}">
                                <span class="admin-label">Admin <span class="material-symbols-outlined">shield_person</span></span>
                            </c:if>

                            <div class="user-status">
                                <c:if test="${isBlocked}">
                                    <form action="${pageContext.request.contextPath}/admin/blockedUsers/unblock?id=${user.id}" method="post" style="display: inline;">
=======
                        <c:when test="${userMatch != null}">
                            <span class="user-name">${userMatch.username}</span>
                            <c:if test="${isMatchAdmin}">
                                <span class="admin-label">Admin</span>
                            </c:if>

                            <div class="user-status">
                                <c:if test="${isMatchBlocked}">
                                    <span class="blocked-status">Blocked</span>
                                    <form action="${pageContext.request.contextPath}/admin/blockedUsers/unblock?id=${userMatch.id}" method="post" style="display: inline;">
>>>>>>> Stashed changes
                                        <button type="submit" class="unblock-button">Unblock</button>
                                    </form>
                                </c:if>
                                <c:if test="${!isMatchBlocked}">
                                    <form action="${pageContext.request.contextPath}/admin/users/block?id=${userMatch.id}" method="post" style="display: inline;">
                                        <button type="submit" class="block-button">Block</button>
                                    </form>
                                </c:if>

                                <div class="admin-buttons">
                                    <c:choose>
<<<<<<< Updated upstream
                                        <c:when test="${isCurrentUserRootAdmin}">
                                            <c:choose>
                                                <c:when test="${isAdmin && !isRootAdmin}">
                                                    <form action="${pageContext.request.contextPath}/admin/users/removeAdmin?id=${user.id}" method="post" style="display: inline;">
                                                        <button type="submit" class="remove-admin-button">Remove Admin</button>
                                                    </form>
                                                </c:when>
                                                <c:otherwise>
                                                    <form action="${pageContext.request.contextPath}/admin/users/makeAdmin?id=${user.id}" method="post" style="display: inline;">
                                                        <button type="submit" class="make-admin-button">Make Admin</button>
                                                    </form>
                                                </c:otherwise>
                                            </c:choose>
                                        </c:when>
=======
                                        <c:when test="${isMatchAdmin && !isMatchRootAdmin}">
                                            <form action="${pageContext.request.contextPath}/admin/users/removeAdmin?id=${userMatch.id}" method="post" style="display: inline;">
                                                <button type="submit">Remove Admin</button>
                                            </form>
                                        </c:when>
                                        <c:otherwise>
                                            <form action="${pageContext.request.contextPath}/admin/users/makeAdmin?id=${userMatch.id}" method="post" style="display: inline;">
                                                <button type="submit">Make Admin</button>
                                            </form>
                                        </c:otherwise>
>>>>>>> Stashed changes
                                    </c:choose>
                                </div>
                            </div>
                        </c:when>
                    </c:choose>
                </div>
            </div>
        </c:when>

        <c:when test="${current_view.equals('blockedUsers')}">
        <div class="content-area">
            <div id="blocked-users-list" class="content-block">
                <h3 class="admin-section-titles">
                    <spring:message code="page.admin.blockedUsers"/>
                </h3>
                <div class="blocked-users-table-busec">
                    <c:forEach var="user" items="${blocked_users}">
                        <div class="blocked-user-row-busec">
                <span class="user-name">
                    <c:out value="${userMatch.username}"/>
                </span>
                            <form action="${pageContext.request.contextPath}/admin/blockedUsers/unblock?id=${userMatch.id}" method="POST" style="display: inline;">
                                <button type="submit" class="unblock-button">
                                    <spring:message code="page.admin.blockedUsers.unblock"/>
                                </button>
                            </form>
                        </div>
                    </c:forEach>
                </div>
            </div>


            <jsp:include page="components/paging.jsp" >
                <jsp:param name="urlPath" value="admin/blockedUsers" />
                <jsp:param name="totalPages" value="${pagination.totalPages}" />
                <jsp:param name="searchParam" value="page" />
            </jsp:include>
            </c:when>
            <c:when test="${current_view == 'threads' || current_view == 'answers'}">
            <div class="content-area">
                <div id="reports-list" class="content-block" style="display: block;">
                    <h3 class="admin-section-titles">Reports</h3>
                    <div class="report-buttons">
                        <button onclick="location.href='${pageContext.request.contextPath}/admin/reports/threads';"><a><spring:message code="page.admin.reports.threads"/></a></button>
                        <button onclick="location.href='${pageContext.request.contextPath}/admin/reports/answers';"><a><spring:message code="page.admin.reports.answers"/></a></button>
                    </div>
                    <c:choose>
                        <c:when test="${current_view.equals('threads')}">
                            <div id="reported-threads-list">
                                <h4>Reported Threads</h4>
                                <c:forEach var="thread_report" items="${thread_reports}">
                                    <div class="answer-report" id="${thread_report.id}">
                                        <div class="ar-body">
                                            <p><strong class="reports-titles"><spring:message code="page.admin.reports.threads.title"/>:</strong> <c:out value="${thread_report.reportedThread.title}"/></p>
                                            <p><strong class="reports-titles"><spring:message code="page.admin.reports.threads.author"/>:</strong> <c:out value="${thread_report.reportedThread.owner}"/></p>
                                            <p><strong class="reports-titles"><spring:message code="page.admin.reports.reason"/>:</strong> <c:out value="${thread_report.reportReason}"/></p>

                                            <div class="ar-footer">
                                                <form action="${pageContext.request.contextPath}/admin/reports/threads/accept?id=${thread_report.id}" method="POST" style="display: inline;">
                                                    <button type="submit" class="unblock-button"><spring:message code="page.admin.reports.accept"/></button>
                                                </form>

                                                <form action="${pageContext.request.contextPath}/admin/reports/threads/acceptAndBlock?id=${thread_report.id}" method="POST" style="display: inline;">
                                                    <button type="submit" class="accept-block-button"><spring:message code="page.admin.reports.accept.block"/></button>
                                                </form>

                                                <form action="${pageContext.request.contextPath}/admin/reports/threads/reject?id=${thread_report.id}" method="POST" style="display: inline;">
                                                    <button type="submit" class="block-button"><spring:message code="page.admin.reports.reject"/></button>
                                                </form>
                                            </div>
                                        </div>
                                    </div>
                                </c:forEach>
                                <jsp:include page="components/paging.jsp" >
                                    <jsp:param name="urlPath" value="admin/reports/threads" />
                                    <jsp:param name="totalPages" value="${pagination.totalPages}" />
                                    <jsp:param name="searchParam" value="page" />
                                </jsp:include>
                            </div>
                        </c:when>
                        <c:when test="${current_view.equals('answers')}">
                            <div id="reported-answers-list" style="display: block;">
                                <h4>Reported Answers</h4>
                                <c:forEach var="answer_report" items="${answer_reports}">
                                    <div class="answer-report" id="${answer_report.id}">
                                        <div class="ar-body">
                                            <p><strong class="reports-titles"><spring:message code="page.admin.reports.answers.author"/>:</strong> <c:out value="${answer_report.reportedAnswer.user.username}"/></p>
                                            <p><strong class="reports-titles"><spring:message code="page.admin.reports.answers.body"/>:</strong> <c:out value="${answer_report.reportedAnswer.body}"/></p>
                                            <p><strong class="reports-titles"><spring:message code="page.admin.reports.reason"/>:</strong> <c:out value="${answer_report.reportReason}"/></p>

                                            <div class="ar-footer">
                                                <form action="${pageContext.request.contextPath}/admin/reports/answers/accept?id=${answer_report.id}" method="POST" style="display: inline;">
                                                    <button type="submit"  class="unblock-button"><spring:message code="page.admin.reports.accept"/></button>
                                                </form>

                                                <form action="${pageContext.request.contextPath}/admin/reports/answers/acceptAndBlock?id=${answer_report.id}" method="POST" style="display: inline;">
                                                    <button type="submit" class="accept-block-button"><spring:message code="page.admin.reports.accept.block"/></button>
                                                </form>

                                                <form action="${pageContext.request.contextPath}/admin/reports/answers/reject?id=${answer_report.id}" method="POST" style="display: inline;">
                                                    <button type="submit" class="block-button" ><spring:message code="page.admin.reports.reject"/></button>
                                                </form>
                                            </div>
                                        </div>
                                    </div>
                                </c:forEach>
                            </div>
                            <jsp:include page="components/paging.jsp" >
                                <jsp:param name="urlPath" value="admin/reports/answers" />
                                <jsp:param name="totalPages" value="${pagination.totalPages}" />
                                <jsp:param name="searchParam" value="page" />
                            </jsp:include>
                        </c:when>
                    </c:choose>
                </div>
            </c:when>
            </c:choose>
        </div>
    </div>


</main>

<jsp:include page="components/footer.jsp"/>

</body>
</html>
