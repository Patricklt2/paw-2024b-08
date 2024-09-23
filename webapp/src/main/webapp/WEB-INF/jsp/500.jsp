<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html lang="<spring:message code='misc.language.code' />">
<head>
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <title><spring:message code="errors.500.title" /></title>
    <link href="${pageContext.request.contextPath}/css/500.css" rel="stylesheet"/>
</head>
<body style="background-color: white">
<jsp:include page="components/navbar.jsp"/>
<h1 class="error-header"><spring:message code="errors.500.title" /></h1>
<section class="page_500">
    <main>
        <div id="wrap">
            <div class="hand hand-left">
                <span class='hand-part part-top'></span>
                <span class='hand-part part-middle'></span>
                <span class='hand-part part-bottom'></span>
            </div>
            <div class="hand hand-right">
                <span class='hand-part part-top'></span>
                <span class='hand-part part-middle'></span>
                <span class='hand-part part-bottom'></span>
            </div>
            <div class='line line-1'>
                <div class="ball">5</div>
            </div>
            <div class='line line-2'>
                <div class="ball">0</div>
            </div>
            <div class='line line-3'>
                <div class="ball">0</div>
            </div>
            <div id="server">
                <div class="eye eye-left"><span></span></div>
                <div class="eye eye-right"><span></span></div>
                <div class="block">
                    <div class="light"></div>
                </div>
                <div class="block">
                    <div class="light"></div>
                </div>
                <div class="block">
                    <div class="light"></div>
                </div>
                <div class="block">
                    <div class="light"></div>
                </div>
                <div class="block">
                    <div class="light"></div>
                </div>
                <div id="bottom-block">
                    <div class="bottom-line"></div>
                    <div id="bottom-light"></div>
                </div>
            </div>
        </div>
    </main>

        <div class="message-500">
            <h3><spring:message code="errors.500.subtitle" /></h3>
            <p><spring:message code="errors.500.explain" /></p>
        </div>

</section>
</body>
</html>
