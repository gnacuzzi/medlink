<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>Create Patient</title>
</head>
<body>
    <h1>Crear Nuevo Paciente</h1>
    
    <c:if test="${not empty error}">
        <p><strong>Error:</strong> ${error}</p>
    </c:if>
    
    <form method="post" action="/patients">
        <h3>Información del Usuario</h3>
        <p>
            <label>DNI (requerido):</label><br>
            <input type="text" name="idNumber" value="${idNumber}" required>
            <small>Si el DNI ya existe, se actualizará la información</small>
        </p>
        
        <p>
            <label>Nombre (requerido):</label><br>
            <input type="text" name="firstName" value="${firstName}" required>
        </p>
        
        <p>
            <label>Apellido (requerido):</label><br>
            <input type="text" name="lastName" value="${lastName}" required>
        </p>
        
        <p>
            <label>Email (requerido):</label><br>
            <input type="email" name="email" value="${email}" required>
        </p>
        
        <p>
            <label>Teléfono (requerido):</label><br>
            <input type="text" name="mobile" value="${mobile}" required>
        </p>
        
        <h3>Información Médica</h3>
        <p>
            <label>Cobertura Médica:</label><br>
            <input type="text" name="coverageName" value="${coverageName}" required placeholder="Ej: OSDE, Swiss Medical">
        </p>
        
        <p>
            <label>Plan de Cobertura:</label><br>
            <input type="text" name="coveragePlan" value="${coveragePlan}" required placeholder="Ej: Plan 210, Plan Premium">
        </p>
        
        <p>
            <label>Número de Afiliado:</label><br>
            <input type="text" name="affiliateNumber" value="${affiliateNumber}" required>
        </p>
        
        <p>
            <button type="submit">Crear/Actualizar Paciente</button>
            <a href="/patients">Cancelar</a>
        </p>
    </form>
    
</body>
</html>
