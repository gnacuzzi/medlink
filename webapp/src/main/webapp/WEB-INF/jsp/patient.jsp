<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<spring:message code="patient.status.inprogress" var="inProgress"/>
<spring:message code="patient.status.completed" var="completed"/>
<spring:message code="coverage.name" var="coverageName"/>
<spring:message code="index.patients.request" var="patientRequest"/>

<c:url value="/" var="backUrl"/>
<c:set var="noAge" value="${null}" />
<c:url value="/exams/create/${patient.id}" var="requestUrl"/>

<paw:appLayout
        pageTitle="${patient.firstName} ${patient.lastName}"
        pageSubtitle="${coverageName} ${patient.coverageName}"
        activeNav="patients"
        backHref="${backUrl}"
        avatarText="${fn:substring(patient.firstName,0,1)}${fn:substring(patient.lastName,0,1)}"
        ractionText="${patientRequest}"
        ractionHref="${requestUrl}">

    <div class="w-full max-w-5xl mx-auto space-y-6">

        <paw:patientInfo
                age="${patient.age}"
                phone="${patient.mobile}"
                email="${patient.email}"
                coveragename="${patient.coverageName}"
                coverageplan="${patient.coveragePlan}" />

        <paw:studiesSection>
            <c:forEach items="${exams}" var="s">
                <c:set var="ymd" value="${fn:substringBefore(s.createdAt, 'T')}" />
                <c:set var="yyyy" value="${fn:substring(ymd, 0, 4)}" />
                <c:set var="mm"   value="${fn:substring(ymd, 5, 7)}" />
                <c:set var="dd"   value="${fn:substring(ymd, 8, 10)}" />
                <c:set var="dateStr" value="${dd}/${mm}/${yyyy}" />
                <paw:studyCard
                        title="${s.type}"
                        status="${not empty s.resultFiles ? completed : inProgress}"
                        date="${dateStr}"
                        doctor="${s.medic.firstName} ${s.medic.lastName}"
                        studyDescription="${s.description}"
                        viewHref="${pageContext.request.contextPath}/exams/${s.id}" />
            </c:forEach>

            <c:if test="${empty exams}">
                <div class="text-center py-8 text-muted">
                    <svg xmlns="http://www.w3.org/2000/svg" class="h-16 w-16 mx-auto mb-4 text-muted" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/>
                    </svg>
                    <p class="text-lg font-medium mb-2"><spring:message code="studies.noStudies"/></p>
                    <p class="text-sm"><spring:message code="studies.noStudiesDescription"/></p>
                </div>
            </c:if>

            <c:if test="${not empty paginatedExams}">
                <paw:pagination
                    paginatedResult="${paginatedExams}"
                    baseUrl="/patients/${patient.id}"
                    searchQuery=""/>
            </c:if>
        </paw:studiesSection>
    </div>
</paw:appLayout>
