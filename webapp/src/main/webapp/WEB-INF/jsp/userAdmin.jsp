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
                <li id="reports" onclick="location.href='${pageContext.request.contextPath}/admin/reports/threads';" class="${(current_view == 'threads' || current_view == 'answers' || current_view == 'articles') ? 'menu-item selected' : 'menu-item not-selected'}"><a class="admin-menu-options"><spring:message code="page.admin.reports"/></a></li>
                <li id="blocked" onclick="location.href='${pageContext.request.contextPath}/admin/blocked/threads';" class="${(current_view == 'blockedThreads' || current_view == 'blockedAnswers' || current_view == 'blockedArticles') ? 'menu-item selected' : 'menu-item not-selected'}"><a class="admin-menu-options"><spring:message code="page.admin.reports.accepted"/></a></li>
            </ul>
        </div>

        <c:choose>

        <c:when test="${current_view == 'users'}">

        <div class="content-area">
            <form action="${pageContext.request.contextPath}/admin/users?userQuery={userQuery}" method="get">
                <spring:message code='page.admin.user.search.placeholder' var='placeholder'/>
                <input class="user-search-tab" type="text" name="userQuery" placeholder="${placeholder}" />
                <button type="submit" class="search-user-button"><spring:message code="page.admin.search"/></button>
            </form>
            <div id="blocked-users-list" class="content-block">
                <div>
                    <c:choose>
                        <c:when test="${userMatches == null || !empty userMatches}">
                            <c:forEach var="userMatch" items="${userMatches != null ? userMatches : usersList.content}">
                                <div class="blocked-users-table">
                                    <a class="user-name" href="<c:out value='${pageContext.request.contextPath}/user/${userMatch.username}' />"><c:out value="${userMatch.username}"/></a>
                                    <span class="blocked-status ${!userMatch.isBlocked ? 'hidden' : ''}">
                                        <spring:message code="page.admin.blocked"/>
                                    </span>
                                    <span class="admin-label ${!userMatch.isAdmin ? 'hidden' : ''}">
                                        <spring:message code="page.admin.admin"/>
                                        <span class="material-symbols-outlined">shield_person</span>
                                    </span>

                                    <div class="user-status">
                                        <form action="<c:out value='${pageContext.request.contextPath}/admin/${userMatch.username}/reports/answers' />" method="get" style="display: inline;">
                                            <button type="submit" class="history-button"><spring:message code="page.admin.user.history"/></button>
                                        </form>
                                        <c:if test="${userMatch.username != user_data.username}">
                                            <c:if test="${userMatch.isBlocked}">
                                                <form action="<c:out value='${pageContext.request.contextPath}/admin/blockedUsers/unblock?id=${userMatch.id}' />" method="post" style="display: inline;">
                                                    <button type="submit" class="unblock-button"><spring:message code="page.admin.user.unblock"/></button>
                                                </form>
                                            </c:if>
                                            <c:if test="${!userMatch.isBlocked}">
                                                <form action="<c:out value='${pageContext.request.contextPath}/admin/users/block?id=${userMatch.id}' />" method="post" style="display: inline;">
                                                    <button type="submit" class="block-button"><spring:message code="page.admin.user.block"/></button>
                                                </form>
                                            </c:if>
                                        </c:if>
                                        <div class="admin-buttons">
                                            <c:if test="${userMatch.username != user_data.username}">
                                                <c:choose>
                                                    <c:when test="${user_data.isRootAdmin}">
                                                        <c:choose>
                                                            <c:when test="${userMatch.isAdmin && !userMatch.isRootAdmin}">
                                                                <form action="<c:out value='${pageContext.request.contextPath}/admin/users/removeAdmin?id=${userMatch.id}' />" method="post" style="display: inline;">
                                                                    <button type="submit" class="remove-admin-button"><spring:message code="page.admin.admin.remove"/></button>
                                                                </form>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <form action="<c:out value='${pageContext.request.contextPath}/admin/users/makeAdmin?id=${userMatch.id}' />" method="post" style="display: inline;">
                                                                    <button type="submit" class="make-admin-button"><spring:message code="page.admin.admin.make"/></button>
                                                                </form>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </c:when>
                                                </c:choose>
                                            </c:if>
                                        </div>
                                    </div>
                                </div>
                            </c:forEach>
                            <c:if test="${usersList != null}">
                                <jsp:include page="components/paging.jsp" >
                                    <jsp:param name="urlPath" value="admin/users" />
                                    <jsp:param name="totalPages" value="${usersList.totalPages}" />
                                    <jsp:param name="searchParam" value="page" />
                                </jsp:include>
                            </c:if>
                        </c:when>
                        <c:otherwise>
                            <!-- UN BELLO GIF QUE PONDREMOS PROXIMAMENTEEEEEEEEEEE -->
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </c:when>

            <c:when test="${current_view == 'blockedUsers'}">
            <div class="content-area">
                <div id="blocked-users-list" class="content-block">
                    <h3 class="admin-section-titles">
                        <spring:message code="page.admin.blockedUsers"/>
                    </h3>
                    <div class="blocked-users-table-busec">
                        <c:forEach var="user" items="${blocked_users}">
                            <div class="blocked-user-row-busec">
                                <a class="user-name" href="<c:out value='${pageContext.request.contextPath}/user/${user.username}' />">
                                    <span>
                                        <c:out value="${user.username}"/>
                                    </span>
                                </a>
                                <form action="<c:out value='${pageContext.request.contextPath}/admin/blockedUsers/unblock?id=${user.id}' />" method="POST" style="display: inline;">
                                    <button type="submit" class="unblock-button-blocked-user">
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
                <c:when test="${current_view == 'threads' || current_view == 'answers' || current_view == 'articles'}">
                <div class="content-area">
                    <div id="reports-list" class="content-block" style="display: block;">
                        <h3 class="admin-section-titles"><spring:message code="page.admin.reports"/></h3>
                        <div class="report-buttons">
                            <button onclick="location.href='${pageContext.request.contextPath}/admin/reports/threads';"><a><spring:message code="page.admin.reports.threads"/></a></button>
                            <button onclick="location.href='${pageContext.request.contextPath}/admin/reports/answers';"><a><spring:message code="page.admin.reports.answers"/></a></button>
                            <button onclick="location.href='${pageContext.request.contextPath}/admin/reports/articles';"><a><spring:message code="page.admin.reports.articles"/></a></button>
                        </div>
                        <c:choose>
                            <c:when test="${current_view == 'threads'}">
                                <div id="reported-threads-list">
                                    <h4><spring:message code="page.admin.reported.threads"/></h4>
                                    <div class="scrollable-container">
                                    <c:forEach var="thread_report" items="${thread_reports}">
                                        <div class="answer-report" id="<c:out value='${thread_report.id}' />">
                                            <div class="ar-body">
                                                <p class="reporting-title"><a class="report-redirect-link" href="<c:out value='${pageContext.request.contextPath}/thread/${thread_report.reportedThread.id}'/>"><strong class="reports-titles"><spring:message code="page.admin.reports.threads.title"/>:</strong> <c:out value="${thread_report.reportedThread.title}"/></a></p>
                                                <p><a class="report-redirect-link" href="<c:out value='${pageContext.request.contextPath}/user/${thread_report.reportedThread.owner}'/>"><strong class="reports-titles"><spring:message code="page.admin.reports.threads.author"/>:</strong> <c:out value="${thread_report.reportedThread.owner}"/></a></p>
                                                <p><strong class="reports-titles"><spring:message code="page.admin.reports.reason"/>:</strong> <c:out value="${thread_report.reportReason}"/></p>

                                                <div class="ar-footer">
                                                    <form action="<c:out value='${pageContext.request.contextPath}/admin/reports/threads/accept?id=${thread_report.id}' />" method="POST" style="display: inline;">
                                                        <spring:message code="page.admin.accept.confirm" var="acceptConfirm"/>
                                                        <input type="hidden" name="itemId" value="1" />
                                                        <button type="button" onclick="openConfirmationModal(this.form, '${acceptConfirm}')"
                                                                class="unblock-button">
                                                            <spring:message code="page.admin.reports.accept"/>
                                                        </button>
                                                    </form>

                                                    <form action="<c:out value='${pageContext.request.contextPath}/admin/reports/threads/acceptAndBlock?id=${thread_report.id}' />" method="POST" style="display: inline;">
                                                        <spring:message code="page.admin.accept.block.confirm" var="acceptAndBlockConfirm"/>
                                                        <input type="hidden" name="itemId" value="1" />
                                                        <button type="button" onclick="openConfirmationModal(this.form, '${acceptAndBlockConfirm}')"
                                                                class="accept-block-button"><spring:message code="page.admin.reports.accept.block"/></button>
                                                    </form>

                                                    <form action="<c:out value='${pageContext.request.contextPath}/admin/reports/threads/reject?id=${thread_report.id}' />" method="POST" style="display: inline;">
                                                        <spring:message code="page.admin.reject.confirm" var="rejectConfirm"/>
                                                        <input type="hidden" name="itemId" value="1" />
                                                        <button type="button" onclick="openConfirmationModal(this.form, '${rejectConfirm}')"
                                                                class="block-button"><spring:message
                                                                code="page.admin.reports.reject"/></button>
                                                    </form>

                                                </div>
                                            </div>
                                        </div>
                                    </c:forEach>
                                    </div>
                                    <jsp:include page="components/paging.jsp" >
                                        <jsp:param name="urlPath" value="admin/reports/threads" />
                                        <jsp:param name="totalPages" value="${pagination.totalPages}" />
                                        <jsp:param name="searchParam" value="page" />
                                    </jsp:include>
                                </div>
                            </c:when>
                            <c:when test="${current_view == 'answers'}">
                                <div id="reported-answers-list" style="display: block;">
                                    <h4><spring:message code="page.admin.reported.answers"/></h4>
                                    <div class="scrollable-container">
                                    <c:forEach var="answer_report" items="${answer_reports}">
                                        <div class="answer-report" id="<c:out value='${answer_report.id}' />">
                                            <div class="ar-body">
                                                <p class="reporting-title"><a class="report-redirect-link" href="<c:out value='${pageContext.request.contextPath}/thread/${answer_report.reportedAnswer.thread.id}/answer/${answer_report.reportedAnswer.id}'/>"><strong class="reports-titles"><spring:message code="page.admin.reports.answers.body"/>:</strong> <c:out value="${answer_report.reportedAnswer.body}"/></a></p>
                                                <p><a class="report-redirect-link" href="<c:out value='${pageContext.request.contextPath}/user/${answer_report.reportedAnswer.owner}'/>"><strong class="reports-titles"><spring:message code="page.admin.reports.answers.author"/>:</strong> <c:out value="${answer_report.reportedAnswer.owner}"/></a></p>
                                                <p><strong class="reports-titles"><spring:message code="page.admin.reports.reason"/>:</strong> <c:out value="${answer_report.reportReason}"/></p>

                                                <div class="ar-footer">
                                                    <form action="<c:out value='${pageContext.request.contextPath}/admin/reports/answers/accept?id=${answer_report.id}' />" method="POST" style="display: inline;">
                                                        <spring:message code="page.admin.accept.confirm" var="acceptConfirm"/>
                                                        <input type="hidden" name="itemId" value="1" />
                                                        <button type="button" onclick="openConfirmationModal(this.form, '${acceptConfirm}')"
                                                                class="unblock-button"><spring:message code="page.admin.reports.accept"/></button>
                                                    </form>

                                                    <form action="<c:out value='${pageContext.request.contextPath}/admin/reports/answers/acceptAndBlock?id=${answer_report.id}' />" method="POST" style="display: inline;">
                                                        <spring:message code="page.admin.accept.block.confirm" var="acceptAndBlockConfirm"/>
                                                        <input type="hidden" name="itemId" value="1" />
                                                        <button type="button" onclick="openConfirmationModal(this.form, '${acceptAndBlockConfirm}')"
                                                                class="accept-block-button"><spring:message code="page.admin.reports.accept.block"/></button>
                                                    </form>

                                                    <form action="<c:out value='${pageContext.request.contextPath}/admin/reports/answers/reject?id=${answer_report.id}' />" method="POST" style="display: inline;">
                                                        <spring:message code="page.admin.reject.confirm" var="rejectConfirm" />
                                                        <input type="hidden" name="itemId" value="1" />
                                                        <button type="button" onclick="openConfirmationModal(this.form, '${rejectConfirm}')"
                                                                class="block-button" ><spring:message code="page.admin.reports.reject"/></button>
                                                    </form>

                                                </div>
                                            </div>
                                        </div>
                                    </c:forEach>
                                    </div>
                                </div>
                                <jsp:include page="components/paging.jsp" >
                                    <jsp:param name="urlPath" value="admin/reports/answers" />
                                    <jsp:param name="totalPages" value="${pagination.totalPages}" />
                                    <jsp:param name="searchParam" value="page" />
                                </jsp:include>
                            </c:when>
                            <c:when test="${current_view == 'articles'}">
                                <div id="reported-threads-list">
                                    <h4><spring:message code="page.admin.reported.articles"/></h4>
                                    <div class="scrollable-container">
                                        <c:forEach var="article_report" items="${article_reports}">
                                            <div class="answer-report" id="<c:out value='${article_report.id}' />">
                                                <div class="ar-body">
                                                    <p class="reporting-title"><a class="report-redirect-link" href="<c:out value='${pageContext.request.contextPath}/community/${article_report.reportedArticle.community.community}/articles/${article_report.reportedArticle.id}'/>"><strong class="reports-titles"><spring:message code="page.admin.reports.articles.title"/>:</strong> <c:out value="${article_report.reportedArticle.title}"/></a></p>
                                                    <p><a class="report-redirect-link" href="<c:out value='${pageContext.request.contextPath}/user/${article_report.reportedArticle.owner}'/>"><strong class="reports-titles"><spring:message code="page.admin.reports.threads.author"/>:</strong> <c:out value="${article_report.reportedArticle.owner}"/></a></p>
                                                    <p><strong class="reports-titles"><spring:message code="page.admin.reports.reason"/>:</strong> <c:out value="${article_report.reportReason}"/></p>

                                                    <div class="ar-footer">
                                                        <form action="<c:out value='${pageContext.request.contextPath}/admin/reports/articles/accept?id=${article_report.id}' />" method="POST" style="display: inline;">
                                                            <spring:message code="page.admin.accept.confirm" var="acceptConfirm"/>
                                                            <input type="hidden" name="itemId" value="1" />
                                                            <button type="button" onclick="openConfirmationModal(this.form, '${acceptConfirm}')"
                                                                    class="unblock-button">
                                                                <spring:message code="page.admin.reports.accept"/>
                                                            </button>
                                                        </form>

                                                        <form action="<c:out value='${pageContext.request.contextPath}/admin/reports/articles/acceptAndBlock?id=${article_report.id}' />" method="POST" style="display: inline;">
                                                            <spring:message code="page.admin.accept.block.confirm" var="acceptAndBlockConfirm"/>
                                                            <input type="hidden" name="itemId" value="1" />
                                                            <button type="button" onclick="openConfirmationModal(this.form, '${acceptAndBlockConfirm}')"
                                                                    class="accept-block-button"><spring:message code="page.admin.reports.accept.block"/></button>
                                                        </form>

                                                        <form action="<c:out value='${pageContext.request.contextPath}/admin/reports/articles/reject?id=${article_report.id}' />" method="POST" style="display: inline;">
                                                            <spring:message code="page.admin.reject.confirm" var="rejectConfirm"/>
                                                            <input type="hidden" name="itemId" value="1" />
                                                            <button type="button" onclick="openConfirmationModal(this.form, '${rejectConfirm}')"
                                                                    class="block-button"><spring:message
                                                                    code="page.admin.reports.reject"/></button>
                                                        </form>

                                                    </div>
                                                </div>
                                            </div>
                                        </c:forEach>
                                    </div>
                                    <jsp:include page="components/paging.jsp" >
                                        <jsp:param name="urlPath" value="admin/reports/articles" />
                                        <jsp:param name="totalPages" value="${pagination.totalPages}" />
                                        <jsp:param name="searchParam" value="page" />
                                    </jsp:include>
                                </div>
                            </c:when>
                        </c:choose>
                    </div>
                    </c:when>
                    <c:when test="${current_view == 'blockedThreads' || current_view == 'blockedAnswers' || current_view == 'blockedArticles'}">
                    <div class="content-area">
                        <div id="reports-list" class="content-block" style="display: block;">
                            <h3 class="admin-section-titles"><spring:message code="page.admin.reports.accepted"/></h3>
                            <div class="report-buttons">
                                <button onclick="location.href='${pageContext.request.contextPath}/admin/blocked/threads';"><a><spring:message code="page.admin.blocked.threads"/></a></button>
                                <button onclick="location.href='${pageContext.request.contextPath}/admin/blocked/answers';"><a><spring:message code="page.admin.blocked.answers"/></a></button>
                                <button onclick="location.href='${pageContext.request.contextPath}/admin/blocked/articles';"><a><spring:message code="page.admin.blocked.articles"/></a></button>
                            </div>
                            <c:choose>
                                <c:when test="${current_view == 'blockedThreads'}">
                                    <div id="reported-threads-list">
                                        <h4><spring:message code="page.admin.reports.threads.accepted"/></h4>
                                        <div class="scrollable-container">
                                            <c:forEach var="thread_report" items="${thread_reports}">
                                                <div class="answer-report" id="<c:out value='${thread_report.id}' />">
                                                    <div class="ar-body">
                                                        <p class="reporting-title"><a class="report-redirect-link" href="<c:out value='${pageContext.request.contextPath}/thread/${thread_report.reportedThread.id}'/>"><strong class="reports-titles"><spring:message code="page.admin.reports.threads.title"/>:</strong> <c:out value="${thread_report.reportedThread.title}"/></a></p>
                                                        <p><a class="report-redirect-link" href="<c:out value='${pageContext.request.contextPath}/user/${thread_report.reportedThread.owner}'/>"><strong class="reports-titles"><spring:message code="page.admin.reports.threads.author"/>:</strong> <c:out value="${thread_report.reportedThread.owner}"/></a></p>
                                                        <p><strong class="reports-titles"><spring:message code="page.admin.reports.reason"/>:</strong> <c:out value="${thread_report.reportReason}"/></p>

                                                        <div class="ar-footer">
                                                            <form action="<c:out value='${pageContext.request.contextPath}/admin/blocked/threads/unblock?id=${thread_report.id}' />" method="POST" style="display: inline;">
                                                                <spring:message code="page.admin.unblock.thread.confirm" var="unblockAnswer"/>
                                                                <input type="hidden" name="itemId" value="1" />
                                                                <button type="button" onclick="openConfirmationModal(this.form, '${unblockAnswer}')"
                                                                        class="accept-block-button"><spring:message code="page.admin.blocked.unblock"/></button>
                                                            </form>
                                                        </div>
                                                    </div>
                                                </div>
                                            </c:forEach>
                                        </div>
                                        <jsp:include page="components/paging.jsp" >
                                            <jsp:param name="urlPath" value="admin/blocked/threads" />
                                            <jsp:param name="totalPages" value="${pagination.totalPages}" />
                                            <jsp:param name="searchParam" value="page" />
                                        </jsp:include>
                                    </div>
                                </c:when>
                                <c:when test="${current_view == 'blockedAnswers'}">
                                    <div id="reported-answers-list" style="display: block;">
                                        <h4><spring:message code="page.admin.reports.answers.accepted"/></h4>
                                        <div class="scrollable-container">
                                            <c:forEach var="answer_report" items="${answer_reports}">
                                                <div class="answer-report" id="<c:out value='${answer_report.id}' />">
                                                    <div class="ar-body">
                                                        <p class="reporting-title"><a class="report-redirect-link" href="<c:out value='${pageContext.request.contextPath}/thread/${answer_report.reportedAnswer.thread.id}/answer/${answer_report.reportedAnswer.id}'/>"><strong class="reports-titles"><spring:message code="page.admin.reports.answers.body"/>:</strong> <c:out value="${answer_report.reportedAnswer.body}"/></a></p>
                                                        <p><a class="report-redirect-link" href="<c:out value='${pageContext.request.contextPath}/user/${answer_report.reportedAnswer.owner}'/>"><strong class="reports-titles"><spring:message code="page.admin.reports.answers.author"/>:</strong> <c:out value="${answer_report.reportedAnswer.owner}"/></a></p>
                                                        <p><strong class="reports-titles"><spring:message code="page.admin.reports.reason"/>:</strong> <c:out value="${answer_report.reportReason}"/></p>

                                                        <div class="ar-footer">
                                                            <div class="ar-footer">
                                                                <form action="<c:out value='${pageContext.request.contextPath}/admin/blocked/answers/unblock?id=${thread_report.id}' />" method="POST" style="display: inline;">
                                                                    <spring:message code="page.admin.unblock.answer.confirm" var="unblockAnswer"/>
                                                                    <input type="hidden" name="itemId" value="1" />
                                                                    <button type="button" onclick="openConfirmationModal(this.form, '${unblockAnswer}')"
                                                                            class="accept-block-button"><spring:message code="page.admin.blocked.unblock"/></button>
                                                                </form>
                                                            </div>
                                                        </div>
                                                    </div>
                                                </div>
                                            </c:forEach>
                                        </div>
                                    </div>
                                    <jsp:include page="components/paging.jsp" >
                                        <jsp:param name="urlPath" value="admin/blocked/answers" />
                                        <jsp:param name="totalPages" value="${pagination.totalPages}" />
                                        <jsp:param name="searchParam" value="page" />
                                    </jsp:include>
                                </c:when>
                                <c:when test="${current_view == 'blockedArticles'}">
                                    <div id="reported-threads-list">
                                        <h4><spring:message code="page.admin.reports.articles.accepted"/></h4>
                                        <div class="scrollable-container">
                                            <c:forEach var="article_report" items="${article_reports}">
                                                <div class="answer-report" id="<c:out value='${article_report.id}' />">
                                                    <div class="ar-body">
                                                        <p class="reporting-title"><a class="report-redirect-link" href="<c:out value='${pageContext.request.contextPath}/community/${article_report.reportedArticle.community.community}/articles/${article_report.reportedArticle.id}'/>"><strong class="reports-titles"><spring:message code="page.admin.reports.articles.title"/>:</strong> <c:out value="${article_report.reportedArticle.title}"/></a></p>
                                                        <p><a class="report-redirect-link" href="<c:out value='${pageContext.request.contextPath}/user/${article_report.reportedArticle.owner}'/>"><strong class="reports-titles"><spring:message code="page.admin.reports.articles.author"/>:</strong> <c:out value="${article_report.reportedArticle.owner}"/></a></p>
                                                        <p><strong class="reports-titles"><spring:message code="page.admin.reports.reason"/>:</strong> <c:out value="${thread_report.reportReason}"/></p>

                                                        <div class="ar-footer">
                                                            <form action="<c:out value='${pageContext.request.contextPath}/admin/blocked/articles/unblock?id=${article_report.id}' />" method="POST" style="display: inline;">
                                                                <spring:message code="page.admin.unblock.thread.confirm" var="unblockAnswer"/>
                                                                <input type="hidden" name="itemId" value="1" />
                                                                <button type="button" onclick="openConfirmationModal(this.form, '${unblockAnswer}')"
                                                                        class="accept-block-button"><spring:message code="page.admin.blocked.unblock"/></button>
                                                            </form>
                                                        </div>
                                                    </div>
                                                </div>
                                            </c:forEach>
                                        </div>
                                        <jsp:include page="components/paging.jsp" >
                                            <jsp:param name="urlPath" value="admin/blocked/articles" />
                                            <jsp:param name="totalPages" value="${pagination.totalPages}" />
                                            <jsp:param name="searchParam" value="page" />
                                        </jsp:include>
                                    </div>
                                </c:when>
                            </c:choose>
                        </div>
                    </c:when>
                    <c:when test="${current_view == 'threadsHistory' || current_view == 'answersHistory' || current_view == 'articlesHistory'}">
                    <div class="content-area">
                        <div id="reports-list" class="content-block" style="display: block;">
                            <h3 class="admin-section-titles"><spring:message code="page.admin.reports.user" arguments="${user.username}"/></h3>
                            <div class="report-buttons">
                                <button onclick="location.href='${pageContext.request.contextPath}/admin/${user.username}/reports/threads';"><a><spring:message code="page.admin.reports.threads"/></a></button>
                                <button onclick="location.href='${pageContext.request.contextPath}/admin/${user.username}/reports/answers';"><a><spring:message code="page.admin.reports.answers"/></a></button>
                                <button onclick="location.href='${pageContext.request.contextPath}/admin/${user.username}/reports/articles';"><a><spring:message code="page.admin.reports.articles"/></a></button>
                            </div>
                            <c:choose>
                                <c:when test="${current_view == 'threadsHistory'}">
                                    <div id="reported-threads-list">
                                        <h4><spring:message code="page.admin.reported.threads"/></h4>
                                        <div class="scrollable-container">
                                            <c:forEach var="thread_report" items="${thread_reports}">
                                                <div class="answer-report" id="<c:out value='${thread_report.id}' />">
                                                    <div class="ar-body">
                                                        <p class="reporting-title"><a class="report-redirect-link" href="<c:out value='${pageContext.request.contextPath}/thread/${thread_report.reportedThread.id}'/>"><strong class="reports-titles"><spring:message code="page.admin.reports.threads.title"/>:</strong> <c:out value="${thread_report.reportedThread.title}"/></a></p>
                                                        <p><a class="report-redirect-link" href="<c:out value='${pageContext.request.contextPath}/user/${thread_report.reportedThread.owner}'/>"><strong class="reports-titles"><spring:message code="page.admin.reports.threads.author"/>:</strong> <c:out value="${thread_report.reportedThread.owner}"/></a></p>
                                                        <p><strong class="reports-titles"><spring:message code="page.admin.reports.reason"/>:</strong> <c:out value="${thread_report.reportReason}"/></p>
                                                        <p><strong class="reports-titles"><spring:message code="page.admin.reports.status"/>:</strong> <c:out value="${thread_report.reportStatus.status}"/></p>
                                                    </div>
                                                </div>
                                            </c:forEach>
                                        </div>
                                        <jsp:include page="components/paging.jsp" >
                                            <jsp:param name="urlPath" value="admin/${user.username}/reports/threads" />
                                            <jsp:param name="totalPages" value="${pagination.totalPages}" />
                                            <jsp:param name="searchParam" value="page" />
                                        </jsp:include>
                                    </div>
                                </c:when>
                                <c:when test="${current_view == 'answersHistory'}">
                                    <div id="reported-answers-list" style="display: block;">
                                        <h4><spring:message code="page.admin.reported.answers"/></h4>
                                        <div class="scrollable-container">
                                            <c:forEach var="answer_report" items="${answer_reports}">
                                                <div class="answer-report" id="<c:out value='${answer_report.id}' />">
                                                    <div class="ar-body">
                                                        <p class="reporting-title"><a class="report-redirect-link" href="<c:out value='${pageContext.request.contextPath}/thread/${answer_report.reportedAnswer.thread.id}/answer/${answer_report.reportedAnswer.id}'/>"><strong class="reports-titles"><spring:message code="page.admin.reports.answers.body"/>:</strong> <c:out value="${answer_report.reportedAnswer.body}"/></a></p>
                                                        <p><a class="report-redirect-link" href="<c:out value='${pageContext.request.contextPath}/user/${answer_report.reportedAnswer.owner}'/>"><strong class="reports-titles"><spring:message code="page.admin.reports.answers.author"/>:</strong> <c:out value="${answer_report.reportedAnswer.owner}"/></a></p>
                                                        <p><strong class="reports-titles"><spring:message code="page.admin.reports.reason"/>:</strong> <c:out value="${answer_report.reportReason}"/></p>
                                                        <p><strong class="reports-titles"><spring:message code="page.admin.reports.status"/>:</strong> <c:out value="${answer_report.reportStatus.status}"/></p>
                                                    </div>
                                                </div>
                                            </c:forEach>
                                        </div>
                                    </div>
                                    <jsp:include page="components/paging.jsp" >
                                        <jsp:param name="urlPath" value="admin/${user.username}/reports/answers" />
                                        <jsp:param name="totalPages" value="${pagination.totalPages}" />
                                        <jsp:param name="searchParam" value="page" />
                                    </jsp:include>
                                </c:when>
                                <c:when test="${current_view == 'articlesHistory'}">
                                    <div id="reported-answers-list" style="display: block;">
                                        <h4><spring:message code="page.admin.reported.articles"/></h4>
                                        <div class="scrollable-container">
                                            <c:forEach var="article_report" items="${article_reports}">
                                                <div class="answer-report" id="<c:out value='${article_report.id}' />">
                                                    <div class="ar-body">
                                                        <p class="reporting-title"><a class="report-redirect-link" href="<c:out value='${pageContext.request.contextPath}/community/${article_report.reportedArticle.community.community}/articles/${article_report.reportedArticle.id}'/>"><strong class="reports-titles"><spring:message code="page.admin.reports.articles.title"/>:</strong> <c:out value="${article_report.reportedArticle.title}"/></a></p>
                                                        <p><a class="report-redirect-link" href="<c:out value='${pageContext.request.contextPath}/user/${answer_report.reportedAnswer.owner}'/>"><strong class="reports-titles"><spring:message code="page.admin.reports.articles.author"/>:</strong> <c:out value="${article_report.reportedArticle.owner}"/></a></p>
                                                        <p><strong class="reports-titles"><spring:message code="page.admin.reports.reason"/>:</strong> <c:out value="${article_report.reportReason}"/></p>
                                                        <p><strong class="reports-titles"><spring:message code="page.admin.reports.status"/>:</strong> <c:out value="${article_report.reportStatus.status}"/></p>
                                                    </div>
                                                </div>
                                            </c:forEach>
                                        </div>
                                    </div>
                                    <jsp:include page="components/paging.jsp" >
                                        <jsp:param name="urlPath" value="admin/${user.username}/reports/articles" />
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

<div id="overlay" class="overlay" style="display: none;"></div>
<dialog id="confirmationModal" class="modal-content" style="display:none;">
    <span class="close" onclick="closeClosePopup()">&times;</span>
    <h2 style="margin:0px"><spring:message code="page.admin.dialog.title" /></h2>
    <p id="modal-message"></p>
    <button id="confirmButton"><spring:message code="page.admin.dialog.confirm" /></button>
    <button id="cancelButton"><spring:message code="page.admin.dialog.cancel" /></button>
</dialog>

<jsp:include page="components/footer.jsp"/>

</body>
<script>
    var modal = document.getElementById("confirmationModal");
    var confirmButton = document.getElementById("confirmButton");
    var cancelButton = document.getElementById("cancelButton");
    var closeSpan = document.getElementsByClassName("close")[0];
    var currentForm = null;
    var overlay = document.getElementById("overlay");

    function openConfirmationModal(form, message) {
        currentForm = form;
        document.getElementById("modal-message").textContent = message;
        document.getElementById("overlay").style.display = "block";
        modal.style.display = "block";
    }

    confirmButton.onclick = function() {
        if (currentForm) {
            currentForm.submit();
        }
        modal.style.display = "none";
    };

    cancelButton.onclick = function() {
        modal.style.display = "none";
    };

    closeSpan.onclick = function() {
        modal.style.display = "none";
    };

    window.onclick = function(event) {
        if (event.target == modal) {
            modal.style.display = "none";
        }
    };

    function closeClosePopup() {
        document.getElementById("overlay").style.display = "none";
        modal.style.display = "none";
    }

    window.onclick = function(event) {
        if (event.target == modal) {
            closeClosePopup();
        }
    };

    confirmButton.onclick = function() {
        if (currentForm) {
            currentForm.submit();
        }
        closeClosePopup();
    };

    cancelButton.onclick = function() {
        closeClosePopup();
    };

    closeSpan.onclick = function() {
        closeClosePopup();
    };

    overlay.onclick = function(event) {
        if (event.target === overlay) {
            closeClosePopup();
        }
    };


</script>

</html>