<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

<spring:message code="prescriptionDetails.patient" var="patient" />

<spring:message code="prescription.title.fallback" var="i18nPrescriptionTitle" text="Prescription details" />
<spring:message code="prescription.subtitle.patient" var="i18nPatientLabel" text="Patient" />
<spring:message code="prescription.files.title" var="i18nFilesTitle" text="Files" />
<spring:message code="prescription.files.empty" var="i18nNoFiles"
    text="There are no prescription files for this prescription yet." />
<spring:message code="prescription.back" var="i18nBack" text="Back to patient" />
<spring:message code="prescription.meta.filesCount" var="i18nFilesCount" text="files" />
<spring:message code="prescriptionFileSection.title" var="i18nPrescriptionTitle" text="Prescription Files" />
<spring:message code="prescription.request.refill.title" var="i18nRefillTitle" text="Need a refill?" />
<spring:message code="prescription.request.refill.description" var="i18nRefillDescription" text="Request a new prescription based on this one" />
<spring:message code="prescription.request.refill.button" var="i18nRefillButton" text="Request Refill" />

<c:set var="prescriptionObj" value="${prescription}" />

<c:set var="patientFullName"
    value="${prescriptionObj.patient.firstName} ${prescriptionObj.patient.lastName}" />

<c:set var="patientIdVal" value="${empty prescriptionObj.patient.id ? '' : prescriptionObj.patient.id}" />
<c:set var="medicIdVal" value="${empty prescriptionObj.medic.id ? '' : prescriptionObj.medic.id}" />

<sec:authorize access="hasRole('MEDIC')" var="isMedicRole" />
<c:choose>
    <c:when test="${isMedicRole}">
        <c:url value="/patients/${patientIdVal}" var="backUrl" />
    </c:when>
    <c:otherwise>
        <c:url value="/medics/${medicIdVal}" var="backUrl" />
    </c:otherwise>
</c:choose>

<c:set var="nameParts" value="${fn:split(patientFullName, ' ')}" />
<c:set var="firstPart" value="${nameParts[0]}" />
<c:set var="lastPart" value="${nameParts[fn:length(nameParts)-1]}" />

<c:set var="avatarText"
    value="${fn:substring(prescriptionObj.patient.firstName,0,1)}${fn:substring(prescriptionObj.patient.lastName,0,1)}" />

<c:set var="doctorName" value="${prescriptionObj.medic.firstName} ${prescriptionObj.medic.lastName}" />
<c:set var="descriptionText" value="${empty prescriptionObj.description ? '' : prescriptionObj.description}" />

<sec:authorize access="hasRole('PATIENT')" var="isPatientRole" />

<paw:appLayout pageTitle="${i18nPrescriptionTitle}" pageSubtitle="${patient} ${patientFullName}"
    activeNav="${isPatientRole ? 'prescriptions' : 'patients'}" avatarText="${avatarText}"
    backHref="${backUrl}" isPatient="${isPatientRole}">

    <div class="w-full max-w-5xl mx-auto space-y-6">
        <paw:prescriptionOverview description="${descriptionText}" frequency="${prescriptionObj.frequency}"
            requestingdoctor="${doctorName}" />

        <!-- Appointment Information (if prescription was created from appointment) -->
        <c:if test="${not empty prescriptionObj.appointment}">
            <div class="bg-white rounded-xl border border-border shadow-sm p-6">
                <div class="flex items-center gap-3 mb-4">
                    <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-primary"
                        fill="none" viewBox="0 0 24 24" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round"
                            stroke-width="2"
                            d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
                    </svg>
                    <h3 class="font-semibold text-ink">
                        <spring:message code="prescription.appointment.associated"
                            text="Associated Appointment" />
                    </h3>
                </div>

                <div class="space-y-3">
                    <div>
                        <label
                            class="block text-xs font-medium text-muted uppercase tracking-wide mb-1">
                            <spring:message code="appointment.date" text="Date" />
                        </label>
                        <p class="text-sm text-ink">
                            <c:set var="appointmentDateFormatted">
                                <paw:dateFormat date="${prescriptionObj.appointment.appointmentAt}"
                                    type="datetime-long" />
                            </c:set>
                            <c:out value="${appointmentDateFormatted}" />
                        </p>
                    </div>

                    <div>
                        <label
                            class="block text-xs font-medium text-muted uppercase tracking-wide mb-1">
                            <spring:message code="appointment.reason" text="Reason" />
                        </label>
                        <p class="text-sm text-ink">
                            <c:out value="${prescriptionObj.appointment.reason}" />
                        </p>
                    </div>

                    <div class="pt-2">
                        <c:url value="/appointments/${prescriptionObj.appointment.id}"
                            var="appointmentUrl" />
                        <a href="${appointmentUrl}"
                            class="inline-flex items-center gap-2 text-sm text-primary hover:text-primary-dark font-medium">
                            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4"
                                fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                <path stroke-linecap="round" stroke-linejoin="round"
                                    stroke-width="2"
                                    d="M10 6H6a2 2 0 00-2 2v10a2 2 0 002 2h10a2 2 0 002-2v-4M14 4h6m0 0v6m0-6L10 14" />
                            </svg>
                            <spring:message code="prescription.appointment.view.details"
                                text="View appointment details" />
                        </a>
                    </div>
                </div>
            </div>
        </c:if>

        <c:choose>
            <c:when test="${empty prescriptionObj.prescriptionFiles}">
                <div class="text-center py-6 text-muted">
                    <p class="text-sm">${i18nNoFiles}</p>
                </div>
            </c:when>
            <c:otherwise>
                <c:if test="${not empty prescriptionObj.prescriptionFiles}">
                    <paw:prescriptionFilesSection title="${i18nPrescriptionTitle}">
                        <c:forEach items="${prescriptionObj.prescriptionFiles}" var="f">
                            <c:url value="/files/${f.id}" var="viewUrl" />
                            <c:url value="/files/${f.id}" var="dlUrl">
                                <c:param name="download" value="true" />
                            </c:url>
                            <paw:prescriptionFileItem
                                fileName="${empty f.filename ? 'file' : f.filename}"
                                downloadHref="${dlUrl}" viewHref="${viewUrl}" />
                        </c:forEach>
                    </paw:prescriptionFilesSection>
                </c:if>
            </c:otherwise>
        </c:choose>

        <!-- Request Prescription Refill Button (only for patients without pending requests) -->
        <sec:authorize access="hasRole('PATIENT')">
            <c:if test="${not hasPendingRequest}">
                <div class="bg-white rounded-xl border border-border shadow-sm p-6">
                    <div class="flex items-center justify-between">
                        <div>
                            <h3 class="font-semibold text-ink mb-1">
                                <c:out value="${i18nRefillTitle}" />
                            </h3>
                            <p class="text-sm text-muted">
                                <c:out value="${i18nRefillDescription}" />
                            </p>
                        </div>
                        <div>
                            <c:url value="/prescriptions-request/create/${prescriptionObj.id}" var="createRequestUrl" />
                            <a href="${createRequestUrl}" 
                               class="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-primary text-white text-sm hover:bg-primaryLight">
                                <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
                                </svg>
                                <c:out value="${i18nRefillButton}" />
                            </a>
                        </div>
                    </div>
                </div>
            </c:if>
            <c:if test="${hasPendingRequest}">
                <div class="bg-white rounded-xl border border-border shadow-sm p-6">
                    <div class="flex items-center gap-3">
                        <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-yellow-500" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                        </svg>
                        <div>
                            <h3 class="font-semibold text-ink mb-1">
                                <spring:message code="prescription.request.pending.title" text="Refill Request Pending" />
                            </h3>
                            <p class="text-sm text-muted">
                                <spring:message code="prescription.request.pending.description" 
                                    text="You already have a pending refill request for this prescription. Please wait for your doctor's response." />
                            </p>
                        </div>
                    </div>
                </div>
            </c:if>
        </sec:authorize>
    </div>
</paw:appLayout>
