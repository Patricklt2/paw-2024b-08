<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <link rel="icon" href="${pageContext.request.contextPath}/resources/favicon.ico" type="image/x-icon"/>
    <link href="${pageContext.request.contextPath}/css/userProfile.css" rel="stylesheet"/>
    <title>User profile</title>
</head>
<jsp:include page="components/navbar.jsp"/>

<body>
<h1 class="profile-title">Welcome to your profile, ${user.username}!</h1>
<main>
    <div class="user-box">

        <div class="user-left">
            <img src="https://www.rollingstone.com/wp-content/uploads/2021/11/Many-faces-of-Duo.jpg?w=1581&h=1054&crop=1" alt="Profile Picture" class="profile-picture"/>
            <p class="username">${user.username}</p>
        </div>

        <div class="user-right">
            <div class="section">
                <p class="section-title">My Information</p>
                <div class="user-info">
                    <p><strong>Email:</strong> ${user.email}</p>
                    <p><strong>Preferred Language:</strong> English</p>
                </div>
            </div>


            <div class="section">
                <p class="section-title">My Content</p>
                <div class="user-content">
                    <button type="button">My Threads</button>
                    <button type="button">My Answers</button>
                </div>
            </div>
        </div>
    </div>

</main>
</body>

<jsp:include page="components/footer.jsp"/>
</html>
