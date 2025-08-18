<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>

<html>
<head>
    <title>Grupo 9</title>
    <link rel="stylesheet" type="text/css" href="<c:url value='/css/component.css'/>">
</head>
<body>
<h2>Hello <c:out value="${name}"/>!</h2>
<paw:button text="Default tipo primario" />

<paw:button text="Primario"   variant="primary"/>
<paw:button text="Secundario" variant="secondary"/>
<paw:button text="Terciario"  variant="tertiary"/>

<paw:button text="Primario mediano" variant="primary" size="md"/>

</body>
</html>