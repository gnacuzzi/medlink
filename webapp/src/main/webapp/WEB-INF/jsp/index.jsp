<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>

<html>
<head>
    <title>Grupo 9</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/component.css">
</head>
<body>
<h2>Hello <c:out value="${name}"/>!</h2>
<paw:button text="Primary" />

<paw:input name="usuario"
           label="Usuario"
           minlength="3" maxlength="20"
           pattern="^[a-zA-Z0-9_]+$"
           cssClass="mb-2"
/>

<paw:input name="edad"
           label="Edad"
           type="number"
           min="18" max="120" step="1"
           size="sm"
/>

</body>
</html>