<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<html>
<head>
    <title>Registro de Paciente</title>
</head>
<body>
    <h1>Nuevo Paciente</h1>
    
    <c:if test="${not empty error}">
        <p style="color: red;"><strong>Error:</strong> ${error}</p>
    </c:if>
    
    <c:if test="${not empty success}">
        <p style="color: green;"><strong>Éxito:</strong> ${success}</p>
    </c:if>
    
    <c:url value="/patients/new" var="postPath"/>
    <form:form modelAttribute="patientForm" action="${postPath}" method="post">
        
        <h2>Información Personal</h2>
        <div>
            <form:label path="idNumber">DNI: </form:label>
            <form:input type="text" path="idNumber"/>
            <form:errors path="idNumber" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="firstName">Nombre: </form:label>
            <form:input type="text" path="firstName"/>
            <form:errors path="firstName" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="lastName">Apellido: </form:label>
            <form:input type="text" path="lastName"/>
            <form:errors path="lastName" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="dateOfBirth">Fecha de Nacimiento: </form:label>
            <form:input type="date" path="dateOfBirth"/>
            <form:errors path="dateOfBirth" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="email">Email: </form:label>
            <form:input type="email" path="email"/>
            <form:errors path="email" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="mobile">Celular: </form:label>
            <form:input type="text" path="mobile"/>
            <form:errors path="mobile" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="passwordHash">Contraseña: </form:label>
            <form:input type="password" path="passwordHash"/>
            <form:errors path="passwordHash" cssClass="formError" element="p"/>
        </div>

        <h2>Información de Cobertura Médica</h2>
        <div>
            <form:label path="coverageName">Cobertura: </form:label>
            <form:input type="text" path="coverageName"/>
            <form:errors path="coverageName" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="coveragePlan">Plan: </form:label>
            <form:input type="text" path="coveragePlan"/>
            <form:errors path="coveragePlan" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="affiliateNumber">Número de Afiliado: </form:label>
            <form:input type="text" path="affiliateNumber"/>
            <form:errors path="affiliateNumber" cssClass="formError" element="p"/>
        </div>
        
        <hr>
        <p>
            <button type="submit">Registrar Paciente</button>
            <a href="/patients">Cancelar</a>
        </p>
    </form:form>
    
</body>
</html>
