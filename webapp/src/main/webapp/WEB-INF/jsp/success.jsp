<%-- This jsp should be used to redirect success forms back to the original url --%>
<%-- Usefull for interactive buttons such as upvote and mark as correct --%>

<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html lang="<spring:message code='misc.language.code' />">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Success</title>
    <script>
        window.history.back();
    </script>    
</head>
<body>
    <div style="display: none;">
        <p>Easter egg :]</p>
        <p>This website was created by</p>
        <ul>
            <li>Santi: Frontend</li>
            <li>Patrick: Backend</li>
            <li>Timo: Frontender</li>
            <li>Tomi: 1/4 Frontender</li>
        </ul>
    </div>
</body>
</html>
