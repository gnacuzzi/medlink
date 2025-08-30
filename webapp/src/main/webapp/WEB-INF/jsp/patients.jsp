<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>Patients</title>
</head>
<body>
    <h1>Lista de Pacientes</h1>
    
    <h2>Filtros</h2>
    <form method="get" action="/patients">
        <p>
            Email del médico: <input type="text" name="medicEmail" value="${medicEmail}">
        </p>
        <p>
            Número de afiliado: <input type="text" name="affiliateNumber">
        </p>
        <p>
            Cobertura: <input type="text" name="coverageName" value="${coverageName}">
        </p>
        <p>
            <button type="submit">Buscar</button>
            <a href="/patients">Ver todos</a>
            <a href="/patients/new">Crear nuevo</a>
        </p>
    </form>
    
    <h2>Resultados</h2>
    
    <c:if test="${not empty error}">
        <p><strong>Error:</strong> ${error}</p>
    </c:if>
    
    <c:if test="${empty patients}">
        <p>No se encontraron pacientes.</p>
    </c:if>
    
    <c:forEach var="patient" items="${patients}">
        <div>
            <h3><a href="/patients/${patient.id}">${patient.user.firstName} ${patient.user.lastName}</a></h3>
            <p>Email: ${patient.user.email}</p>
            <p>Teléfono: ${patient.user.mobile}</p>
            <p>Afiliado: ${patient.affiliateNumber}</p>
            <p>Cobertura: ${patient.coverageName} - ${patient.coveragePlan}</p>
            <hr>
        </div>
    </c:forEach>
    
</body>
</html>
