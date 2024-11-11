<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html lang="<spring:message code='misc.language.code' />">
<head>
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <link href="${pageContext.request.contextPath}/css/userthread.css" rel="stylesheet"/>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css">

    <title><c:out value="${article.title}"/></title>
    <script src="${pageContext.request.contextPath}/js/forms.js" defer></script>
</head>
<body>
<jsp:include page="components/navbar.jsp">
    <jsp:param name="current" value="article"/>
</jsp:include>
<main>
    <section class="questions-list">
        <div class="thread-container">
            <div class="thread-controls">
                <c:choose>
                    <c:when test="${ownsArticle and !article.isHidden}">
                        <div>
                            <div id="deletePopup" class="modal">
                                <div class="modal-content">
                                    <span class="close" onclick="closeDeletePopup()">&times;</span>
                                    <h2 style="margin:0px"><spring:message code="page.article.delete" /></h2>
                                    <p><spring:message code="page.article.delete.confirm" /></p>
                                    <form class="delete-content" method="post" action="<c:out value='${pageContext.request.contextPath}/community/${community.community}/articles/${article.id}/delete'/>">
                                        <button class="close-delete-modal-button" type="submit"><spring:message code="page.article.delete"/></button>
                                    </form>
                                    <button class="close-delete-modal-button" onclick="closeDeletePopup()"><spring:message code="page.article.cancel"/></button>
                                </div>
                            </div>
                        </div>
                    </c:when>
                </c:choose>
            </div>


        <c:set var="article_tags" value="${article.tags}" scope="request" />
        <c:set var="article_attachments" value="${article.attachments}" scope="request" />
        <jsp:include page="components/article.jsp" >
            <jsp:param name="title" value="${article.title}" />
            <jsp:param name="body" value="${article.body}" />
            <jsp:param name="username" value="${article.user.username}" />
            <jsp:param name="ranking" value="${article.user.position}" />
            <jsp:param name="createdAt" value="${article.createdAt}" />
            <jsp:param name="id" value="${article.id}" />
            <jsp:param name="profilePicture" value="${article.user.profilePicture}" />
            <jsp:param name="linked" value="false" />
            <jsp:param name="community" value="${community.community}" />
            <jsp:param name="owner" value="${ownsArticle}"/>
        </jsp:include>
        </div>

        <div id="reportModal" class="modal" style="display:none">
            <div class="modal-content">
                <span class="close" onclick="closeReportModal()">&times;</span>
                <jsp:include page="components/reportForm.jsp">
                    <jsp:param name="postPath" value="community/${community.community}/articles/${article.id}/report"/>
                </jsp:include>
            </div>
        </div>
    </section>
</main>
<jsp:include page="components/footer.jsp" />
</body>

<script>
    function openModal() {
        document.getElementById("answerModal").style.display = "block";
    }

    function closeModal() {
        document.getElementById("answerModal").style.display = "none";
    }

    function openDeletePopup() {
        document.getElementById("deletePopup").style.display = "block";
    }

    function closeDeletePopup() {
        document.getElementById("deletePopup").style.display = "none";
    }

    function openClosePopup() {
        document.getElementById("closePopup").style.display = "block";
    }

    function closeClosePopup() {
        document.getElementById("closePopup").style.display = "none";
    }

    function openReportModal(postPath) {
        const reportModal = document.getElementById('reportModal');

        const form = reportModal.querySelector('form');
        form.action = postPath;

        reportModal.style.display = 'block';
    }

    function closeReportModal() {
        const reportModal = document.getElementById('reportModal');

        reportModal.style.display = 'none';
    }


    window.onclick = function(event) {
        const modal = document.getElementById("answerModal");
        if (event.target == modal) {
            modal.style.display = "none";
        }
    }

    window.onload = function() {
        const showModal = '<c:out value="${showModal}"/>';
        if (showModal === 'true') {
            openModal();
        }
    }

</script>
</html>
