<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>

<html>
<head>
    <link rel="stylesheet" type="text/css" href="<c:url value='/css/listIem.css'/>">
</head>
<body>
<h2>Hello <c:out value="${name}"/>!</h2>
<paw:listItem title="Calculadora" price="1.000" date="2024-12-03"/>
</body>
</html>