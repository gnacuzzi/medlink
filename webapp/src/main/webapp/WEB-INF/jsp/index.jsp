<%-- MAIN PAGE FOR PATIENTS MANAGEMENT --%>

<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<spring:message code="index.patients" var="patientsTitle"/>
<spring:message code="index.patients.description" var="patientsDesc"/>
<spring:message code="index.patients.request" var="requestStudy"/>
<spring:message code="index.patients.nofound" var="patientsnotfound"/>
<spring:message code="index.patients.add" var="i18nAddPatient"/>
<spring:message code="index.doctors.add" var="i18nAddDoctor"/>

<paw:appLayout
        pageTitle="${patientsTitle}"
        pageSubtitle="${patientsDesc}"
        activeNav="patients"
        lactionHref="${pageContext.request.contextPath}/medics/create"
        lactionText="${i18nAddDoctor}"
        ractionHref="${pageContext.request.contextPath}/patients/create"
        ractionText="${i18nAddPatient}">

    <!-- OJO CON ESTE INPUT ES SOLO PARA VER PERO HAY QUE HACERLO SEGURO -->
    <form method="get" action="${pageContext.request.contextPath}/" class="mb-6 relative w-full max-w-none">
        <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
            <!-- ícono -->
            <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-muted" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                      d="M21 21l-4.35-4.35m0 0A7.5 7.5 0 104.5 4.5a7.5 7.5 0 0012.15 12.15z"/>
            </svg>
        </div>
        <input type="search" name="q" value="${param.q}"
               placeholder="<spring:message code='index.search'/>"
               class="w-full bg-soft border border-border rounded-xl pl-10 pr-4 py-2.5 text-sm
                  placeholder:text-muted focus:outline-none focus:border-primary focus:ring-4 focus:ring-primary/20"/>
    </form>



    <div class="space-y-4">
        <c:forEach items="${patients}" var="p">
            <c:url value="/patients/${p.id}" var="detailsUrl"/>

            <paw:patientCard
                    id="${p.id}"
                    name="${p.firstName} ${p.lastName}"
                    age="${p.age}"
                    email="${p.email}"
                    coverage="${p.coverageName}"
                    studies="0"
                    detailsHref="${detailsUrl}"/>
        </c:forEach>


        <c:if test="${empty patients}">
            <div class="text-muted text-sm"><c:out value="${patientsnotfound}"/></div>
        </c:if>
    </div>
</paw:appLayout>


<%-- PATIENT DETAILS PAGE --%>
<%--
<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<spring:message code="patient.status.inprogress" var="inProgress"/>
<spring:message code="patient.status.completed" var="completed"/>
<spring:message code="patient.patientId" var="patientId"/>


<paw:appLayout
        pageTitle="Sarah Johnson"
        pageSubtitle="${patientId} 000001"
        activeNav="patients"
        backHref="<c:url value='/patients'/>"
        avatarText="SJ"
        metaRight="3">

    <div class="w-full max-w-5xl mx-auto space-y-6">
        <paw:patientInfo
                age="34"
                phone="+1 (555) 123-4567"
                email="sarah.johnson@email.com"
                address="123 Main St, City, State"
                lastVisit="2024-01-15" />

        <paw:studiesSection>
            <paw:studyCard
                    title="Cardiac MRI"
                    status="${completed}"
                    date="2024-01-15"
                    doctor="Dr. Smith"
                    studyType="MRI"
                    results="Normal findings"
                    viewHref="<c:url value='/studyDetails'/>" />

            <paw:studyCard
                    title="Blood Pressure Monitoring"
                    status="${inProgress}"
                    date="2024-01-10"
                    doctor="Dr. Johnson"
                    studyType="Monitoring"
                    results="Pending"
                    viewHref="<c:url value='/studyDetails'/>" />

            <paw:studyCard
                    title="ECG Study"
                    status="${completed}"
                    date="2024-01-05"
                    doctor="Dr. Smith"
                    studyType="ECG"
                    results="Mild irregularities noted"
                    viewHref="<c:url value='/studyDetails'/>" />
        </paw:studiesSection>
    </div>
</paw:appLayout>
--%>

<%-- STUDY DETAILS PAGE --%>
<%--
<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<spring:message code="studyDetails.patient" var="patient"/>

<paw:appLayout
        pageTitle="Cardiac MRI"
        pageSubtitle="${patient} Samanta Jones"
        activeNav="patients"
        backHref="<c:url value='/patients'/>"
        avatarText="SJ">

    <div class="w-full max-w-5xl mx-auto space-y-6">
        <paw:studyOverview
                description="Comprehensive cardiac MRI to assess heart structure and function"
                requestingdoctor="2024-01-15"/>

        <paw:studyFilesSection>
            <paw:studyFileItem fileName="cardiac_mri_images.dcm" downloadHref="/files/cardiac_mri_images.dcm"/>
            <paw:studyFileItem fileName="detailed_report.pdf" downloadHref="/files/detailed_report.pdf"/>
            <paw:studyFileItem fileName="measurement_data.xlsx" downloadHref="/files/measurement_data.xlsx"/>
        </paw:studyFilesSection>
    </div>
</paw:appLayout>
--%>
