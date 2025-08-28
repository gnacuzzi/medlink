<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<html>
<head>
    <title>Solicitud Médica</title>
</head>
<body>
    <h1>Nueva Solicitud Médica</h1>
    
    <c:if test="${not empty error}">
        <p style="color: red;"><strong>Error:</strong> ${error}</p>
    </c:if>
    
    <c:if test="${not empty success}">
        <p style="color: green;"><strong>Éxito:</strong> ${success}</p>
        <c:if test="${not empty medicId and not empty patientId}">
            <p><small>Médico ID: ${medicId}, Paciente ID: ${patientId}</small></p>
        </c:if>
    </c:if>
    
    <c:url value="/medical-request/new" var="postPath"/>
    <form:form modelAttribute="medicalRequestForm" action="${postPath}" method="post">
        
        <h2>Información del Médico</h2>
            <div>
                <form:label path="medicEmail">Mail: </form:label>
                <form:input type="text" path="medicEmail"/>
                <form:errors path="medicEmail" cssClass="formError" element="p"/>
            </div>
            <div>
                <form:label path="medicLicenseNumber">Número de licencia: </form:label>
                <form:input type="text" path="medicLicenseNumber"/>
                <form:errors path="medicLicenseNumber" cssClass="formError" element="p"/>
            </div>
            <div>
                <form:label path="medicSpecialty">Especialidad: </form:label>
                <form:input type="text" path="medicSpecialty"/>
                <form:errors path="medicSpecialty" cssClass="formError" element="p"/>
            </div>
            <div>
                <form:label path="medicIdNumber">DNI: </form:label>
                <form:input type="text" path="medicIdNumber"/>
                <form:errors path="medicIdNumber" cssClass="formError" element="p"/>
            </div>
            <div>
                <form:label path="medicFirstName">Nombre: </form:label>
                <form:input type="text" path="medicFirstName"/>
                <form:errors path="medicFirstName" cssClass="formError" element="p"/>
            </div>
            <div>
                <form:label path="medicLastName">Apellido: </form:label>
                <form:input type="text" path="medicLastName"/>
                <form:errors path="medicLastName" cssClass="formError" element="p"/>
            </div>
            <div>
                <form:label path="medicMobile">Celular: </form:label>
                <form:input type="text" path="medicMobile"/>
                <form:errors path="medicMobile" cssClass="formError" element="p"/>
            </div>

            <h2>Información del Paciente</h2>
            <div>
                <form:label path="patientIdNumber">DNI: </form:label>
                <form:input type="text" path="patientIdNumber"/>
                <form:errors path="patientIdNumber" cssClass="formError" element="p"/>
            </div>
            <div>
                <form:label path="patientFirstName">Nombre: </form:label>
                <form:input type="text" path="patientFirstName"/>
                <form:errors path="patientFirstName" cssClass="formError" element="p"/>
            </div>
            <div>
                <form:label path="patientLastName">Apellido: </form:label>
                <form:input type="text" path="patientLastName"/>
                <form:errors path="patientLastName" cssClass="formError" element="p"/>
            </div>
            <div>
                <form:label path="patientEmail">Mail: </form:label>
                <form:input type="text" path="patientEmail"/>
                <form:errors path="patientEmail" cssClass="formError" element="p"/>
            </div>
            <div>
                <form:label path="patientMobile">Celular: </form:label>
                <form:input type="text" path="patientMobile"/>
                <form:errors path="patientMobile" cssClass="formError" element="p"/>
            </div>
            <div>
                <form:label path="patientCoverageName">Covertura: </form:label>
                <form:input type="text" path="patientCoverageName"/>
                <form:errors path="patientCoverageName" cssClass="formError" element="p"/>
            </div>
            <div>
                <form:label path="patientCoveragePlan">Plan: </form:label>
                <form:input type="text" path="patientCoveragePlan"/>
                <form:errors path="patientCoveragePlan" cssClass="formError" element="p"/>
            </div>
            <div>
                <form:label path="patientAffiliateNumber">Número de afiliado: </form:label>
                <form:input type="text" path="patientAffiliateNumber"/>
                <form:errors path="patientAffiliateNumber" cssClass="formError" element="p"/>
            </div>
        
        <hr>
        <p>
            <button type="submit">Procesar Solicitud Médica</button>
            <a href="/">Cancelar</a>
        </p>
    </form:form>
    
</body>
</html>
