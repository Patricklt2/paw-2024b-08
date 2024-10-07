<%-- Usage --%>
<%--
<jsp:include page="components/toast.jsp" >
    <jsp:param name="color" value="white" />
    <jsp:param name="bg_color" value="green" />
    <jsp:param name="body" value="¡Se verificó tu cuenta!" />
</jsp:include>
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>

<link rel="stylesheet" href="${pageContext.request.contextPath}/css/components/toast.css">

<dialog
    id="toast"
    class="toast"
    style="background-color: <c:out value='${param.bg_color != null ? param.bg_color : "pink"}' />; color: <c:out value='${param.color != null ? param.color : "black"}' />;"
    open
>
    <p>
        <c:out value="${param.body}" />
    </p>
    <%-- Automatically closes the dialog --%>
    <form method="dialog">
        <button class="close-toast" style="color: <c:out value='${param.color != null ? param.color : "black"}' />;" onclick="document.getElementById('toast').close();">&times;</button>
    </form>
</dialog>

