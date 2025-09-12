<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<html>
<head>
    <title>Title</title>
</head>
<body>
<c:url value="/login" var="loginUrl"/>

<form action="${loginUrl}" method="post">
    <div>
        <label>Username:
            <input name="j_username">
        </label>
    </div>
    <div>
        <label>Password:
            <input name="j_password" type="password">
        </label>
    </div>
    <div>
        <label>
            <input name="j_rememberme" type="checkbox">
            Remember me
        </label>
    </div>
    <input type="submit" value="Login">
</form>
</body>
</html>
