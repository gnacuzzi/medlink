<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<spring:message code="requestPrescription.detail.title" var="i18nTitle" />
<spring:message code="requestPrescription.detail.subtitle" var="i18nSubtitle" />
<spring:message code="requestPrescription.detail.originalPrescription" var="i18nOriginalPrescription" />
<spring:message code="requestPrescription.detail.originalFiles" var="i18nOriginalFiles" />
<spring:message code="requestPrescription.detail.patientInfo" var="i18nPatientInfo" />
<spring:message code="requestPrescription.detail.patientReason" var="i18nPatientReason" />
<spring:message code="requestPrescription.detail.requestDate" var="i18nRequestDate" />
<spring:message code="requestPrescription.detail.status" var="i18nStatus" />
<spring:message code="requestPrescription.detail.doctorNotes" var="i18nDoctorNotes" />
<spring:message code="requestPrescription.detail.newPrescription" var="i18nNewPrescription" />
<spring:message code="requestPrescription.detail.noNewPrescription" var="i18nNoNewPrescription" />
<spring:message code="requestPrescription.detail.noDoctorNotes" var="i18nNoDoctorNotes" />

<spring:message code="requestPrescription.actions.approve" var="i18nApprove" />
<spring:message code="requestPrescription.actions.reject" var="i18nReject" />
<spring:message code="requestPrescription.actions.back" var="i18nBack" />

<spring:message code="requestPrescription.status.pending" var="i18nStatusPending" />
<spring:message code="requestPrescription.status.approved" var="i18nStatusApproved" />
<spring:message code="requestPrescription.status.rejected" var="i18nStatusRejected" />

<sec:authorize access="hasRole('PATIENT')" var="isPatientRole"/>
<sec:authorize access="hasRole('MEDIC')" var="isMedicRole"/>

<c:set var="requestObj" value="${requestPrescription}" />
<c:set var="patientFullName" value="${requestObj.patient.firstName} ${requestObj.patient.lastName}" />
<c:set var="medicFullName" value="${requestObj.medic.firstName} ${requestObj.medic.lastName}" />

<c:choose>
    <c:when test="${isPatientRole}">
        <c:url value="/prescriptions-request" var="backUrl" />
        <c:set var="pageTitle" value="${i18nTitle}" />
    </c:when>
    <c:otherwise>
        <c:url value="/prescriptions-request" var="backUrl" />
        <c:set var="pageTitle" value="${i18nTitle}" />
    </c:otherwise>
</c:choose>

<c:set var="avatarText" value="${fn:substring(requestObj.patient.firstName,0,1)}${fn:substring(requestObj.patient.lastName,0,1)}" />

<paw:appLayout pageTitle="${pageTitle}" pageSubtitle="${i18nSubtitle}"
    activeNav="request-prescriptions" backHref="${backUrl}" avatarText="${avatarText}"
    isPatient="${isPatientRole}">

    <div class="w-full max-w-4xl mx-auto space-y-6">

        <!-- Status Header -->
        <div class="bg-white rounded-xl border border-border p-6">
            <div class="flex items-center justify-between">
                <div class="flex items-center gap-4">
                    <h1 class="text-2xl font-bold text-ink">
                        <c:out value="${requestObj.oldPrescription.description}"/>
                    </h1>
                    
                    <!-- Status Badge -->
                    <c:choose>
                        <c:when test="${requestObj.status == 'PENDING'}">
                            <span class="inline-flex items-center rounded-full bg-yellow-100 px-3 py-1 text-sm font-medium text-yellow-800">
                                <c:out value="${i18nStatusPending}"/>
                            </span>
                        </c:when>
                        <c:when test="${requestObj.status == 'APPROVED'}">
                            <span class="inline-flex items-center rounded-full bg-green-100 px-3 py-1 text-sm font-medium text-green-800">
                                <c:out value="${i18nStatusApproved}"/>
                            </span>
                        </c:when>
                        <c:when test="${requestObj.status == 'REJECTED'}">
                            <span class="inline-flex items-center rounded-full bg-red-100 px-3 py-1 text-sm font-medium text-red-800">
                                <c:out value="${i18nStatusRejected}"/>
                            </span>
                        </c:when>
                    </c:choose>
                </div>

                <!-- Action Buttons for Medics -->
                <c:if test="${isMedicRole && requestObj.status == 'PENDING'}">
                    <div class="flex items-center gap-3">
                        <c:url value="/prescriptions-request/approve-request/${requestObj.id}" var="approveUrl" />
                        <a href="${approveUrl}" 
                           class="inline-flex items-center gap-2 rounded-lg bg-green-100 px-4 py-2 text-sm font-medium text-green-800 border border-green-200 hover:bg-green-200 transition-colors">
                            <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                <path stroke-linecap="round" stroke-linejoin="round" d="M5 13l4 4L19 7"/>
                            </svg>
                            <c:out value="${i18nApprove}"/>
                        </a>
                        
                        <c:url value="/prescriptions-request/reject-request/${requestObj.id}" var="rejectUrl" />
                        <a href="${rejectUrl}" 
                           class="inline-flex items-center gap-2 rounded-lg bg-red-100 px-4 py-2 text-sm font-medium text-red-800 border border-red-200 hover:bg-red-200 transition-colors">
                            <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                <path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12"/>
                            </svg>
                            <c:out value="${i18nReject}"/>
                        </a>
                    </div>
                </c:if>
            </div>
        </div>

        <!-- Request Information -->
        <div class="bg-white rounded-xl border border-border overflow-hidden">
            <div class="border-b border-border bg-soft px-6 py-4">
                <h2 class="text-lg font-semibold text-ink">
                    <spring:message code="requestPrescription.detail.requestInfo" text="Request Information" />
                </h2>
            </div>
            <div class="p-6 space-y-6">
                
                <!-- Patient Info (for medics) -->
                <c:if test="${isMedicRole}">
                    <div>
                        <h3 class="text-sm font-medium text-muted mb-2">${i18nPatientInfo}</h3>
                        <p class="text-ink"><c:out value="${patientFullName}"/></p>
                    </div>
                </c:if>

                <!-- Medic Info (for patients) -->
                <c:if test="${isPatientRole}">
                    <div>
                        <h3 class="text-sm font-medium text-muted mb-2">
                            <spring:message code="requestPrescription.detail.medicInfo" text="Doctor" />
                        </h3>
                        <p class="text-ink"><c:out value="${medicFullName}"/></p>
                    </div>
                </c:if>

                <!-- Request Date -->
                <div>
                    <h3 class="text-sm font-medium text-muted mb-2">${i18nRequestDate}</h3>
                    <p class="text-ink"><c:out value="${requestObj.createdAt.toLocalDate()}"/></p>
                </div>

                <!-- Patient Reason -->
                <div>
                    <h3 class="text-sm font-medium text-muted mb-2">${i18nPatientReason}</h3>
                    <div class="bg-soft p-4 rounded-lg">
                        <p class="text-ink whitespace-pre-wrap"><c:out value="${requestObj.patientReason}"/></p>
                    </div>
                </div>

                <!-- Doctor Notes (if any) -->
                <c:if test="${not empty requestObj.doctorNotes}">
                    <div>
                        <h3 class="text-sm font-medium text-muted mb-2">${i18nDoctorNotes}</h3>
                        <div class="bg-blue-50 border border-blue-200 p-4 rounded-lg">
                            <p class="text-blue-800 whitespace-pre-wrap"><c:out value="${requestObj.doctorNotes}"/></p>
                        </div>
                    </div>
                </c:if>
            </div>
        </div>

        <!-- Original Prescription -->
        <paw:sectionCard title="${i18nOriginalPrescription}">
            <paw:prescriptionOverview 
                description="${requestObj.oldPrescription.description}" 
                frequency="${requestObj.oldPrescription.frequency}"
                requestingdoctor="${medicFullName}" />
        </paw:sectionCard>

        <!-- Original Prescription Files -->
        <c:choose>
            <c:when test="${empty requestObj.oldPrescription.prescriptionFiles}">
                <div class="text-center py-6 text-muted">
                    <p class="text-sm">
                        <spring:message code="prescription.files.empty" 
                            text="There are no prescription files for this prescription yet." />
                    </p>
                </div>
            </c:when>
            <c:otherwise>
                <paw:prescriptionFilesSection title="${i18nOriginalFiles}">
                    <c:forEach items="${requestObj.oldPrescription.prescriptionFiles}" var="f">
                        <c:url value="/files/${f.id}" var="viewUrl" />
                        <c:url value="/files/${f.id}" var="dlUrl">
                            <c:param name="download" value="true" />
                        </c:url>
                        <paw:prescriptionFileItem
                            fileName="${empty f.filename ? 'file' : f.filename}"
                            downloadHref="${dlUrl}" viewHref="${viewUrl}" />
                    </c:forEach>
                </paw:prescriptionFilesSection>
            </c:otherwise>
        </c:choose>

        <!-- New Prescription (if approved and has new prescription) -->
        <c:if test="${requestObj.status == 'APPROVED' && not empty requestObj.newPrescription}">
            <paw:sectionCard title="${i18nNewPrescription}">
                <paw:prescriptionOverview 
                    description="${requestObj.newPrescription.description}" 
                    frequency="${requestObj.newPrescription.frequency}"
                    requestingdoctor="${medicFullName}" />
                    
                <c:if test="${not empty requestObj.newPrescription.prescriptionFiles}">
                    <div class="mt-6">
                        <spring:message code="requestPrescription.detail.newFiles" var="i18nNewFiles" text="New Prescription Files" />
                        <paw:prescriptionFilesSection title="${i18nNewFiles}">
                            <c:forEach items="${requestObj.newPrescription.prescriptionFiles}" var="f">
                                <c:url value="/files/${f.id}" var="viewUrl" />
                                <c:url value="/files/${f.id}" var="dlUrl">
                                    <c:param name="download" value="true" />
                                </c:url>
                                <paw:prescriptionFileItem
                                    fileName="${empty f.filename ? 'file' : f.filename}"
                                    downloadHref="${dlUrl}" viewHref="${viewUrl}" />
                            </c:forEach>
                        </paw:prescriptionFilesSection>
                    </div>
                </c:if>
            </paw:sectionCard>
        </c:if>

    </div>
</paw:appLayout>
