<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<jsp:forward page="jsp/landing.jsp" />
<html>
<body>
<h2>Hello <c:out value="${username}" />!</h2>
</body>
</html>
