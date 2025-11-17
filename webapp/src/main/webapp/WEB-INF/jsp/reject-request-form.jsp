<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

<spring:message code="requestPrescription.reject.title" var="i18nTitle" text="Reject Prescription Request" />
<spring:message code="requestPrescription.reject.subtitle" var="i18nSubtitle" text="Provide reason for rejection" />
<spring:message code="requestPrescription.reject.originalPrescription" var="i18nOriginalPrescription" text="Original Prescription" />
<spring:message code="requestPrescription.reject.patientRequest" var="i18nPatientRequest" text="Patient Request" />
<spring:message code="requestPrescription.reject.doctorNotes" var="i18nDoctorNotes" text="Reason for Rejection" />
<spring:message code="requestPrescription.reject.doctorNotes.placeholder" var="i18nDoctorNotesPlaceholder" text="Please explain why this request is being rejected..." />
<spring:message code="requestPrescription.reject.button" var="i18nRejectButton" text="Reject Request" />
<spring:message code="requestPrescription.reject.cancel" var="i18nCancel" text="Cancel" />
<spring:message code="requestPrescription.reject.warning" var="i18nWarning" text="This action cannot be undone. The patient will be notified of the rejection." />

<c:set var="requestObj" value="${requestPrescription}" />
<c:set var="patientFullName" value="${requestObj.patient.firstName} ${requestObj.patient.lastName}" />

<c:set var="avatarText" value="${fn:substring(requestObj.patient.firstName,0,1)}${fn:substring(requestObj.patient.lastName,0,1)}" />

<c:url value="/prescriptions-request/${requestObj.id}" var="backUrl" />

<paw:appLayout pageTitle="${i18nTitle}" pageSubtitle="${i18nSubtitle}"
    activeNav="request-prescriptions" backHref="${backUrl}" avatarText="${avatarText}"
    isPatient="false">

    <div class="w-full max-w-5xl mx-auto space-y-6">

        <!-- Warning Banner -->
        <div class="bg-red-50 border border-red-200 rounded-xl p-4">
            <div class="flex items-start gap-3">
                <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-red-500 flex-shrink-0 mt-0.5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
                <div>
                    <h3 class="text-sm font-medium text-red-800">
                        <spring:message code="requestPrescription.reject.warning.title" text="Rejection Warning" />
                    </h3>
                    <p class="text-sm text-red-700 mt-1">
                        <c:out value="${i18nWarning}" />
                    </p>
                </div>
            </div>
        </div>

        <!-- Original Prescription & Patient Request -->
        <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
            
            <!-- Original Prescription -->
            <paw:sectionCard title="${i18nOriginalPrescription}">
                <paw:prescriptionOverview 
                    description="${requestObj.oldPrescription.description}" 
                    frequency="${requestObj.oldPrescription.frequency}"
                    requestingdoctor="${requestObj.medic.firstName} ${requestObj.medic.lastName}" />
            </paw:sectionCard>

            <!-- Patient Request Info -->
            <paw:sectionCard title="${i18nPatientRequest}">
                <div class="space-y-4">
                    <div>
                        <label class="block text-xs font-medium text-muted uppercase tracking-wide mb-1">
                            <spring:message code="requestPrescription.detail.patientInfo" text="Patient" />
                        </label>
                        <p class="text-sm text-ink"><c:out value="${patientFullName}"/></p>
                    </div>
                    
                    <div>
                        <label class="block text-xs font-medium text-muted uppercase tracking-wide mb-1">
                            <spring:message code="requestPrescription.detail.requestDate" text="Request Date" />
                        </label>
                        <p class="text-sm text-ink"><c:out value="${requestObj.createdAt.toLocalDate()}"/></p>
                    </div>
                    
                    <div>
                        <label class="block text-xs font-medium text-muted uppercase tracking-wide mb-1">
                            <spring:message code="requestPrescription.detail.patientReason" text="Patient Reason" />
                        </label>
                        <div class="bg-soft p-3 rounded-lg">
                            <p class="text-sm text-ink whitespace-pre-wrap"><c:out value="${requestObj.patientReason}"/></p>
                        </div>
                    </div>
                </div>
            </paw:sectionCard>
        </div>

        <!-- Reject Form -->
        <div class="bg-white rounded-xl border border-red-200 overflow-hidden">
            <div class="border-b border-red-200 bg-red-50 px-6 py-4">
                <h2 class="text-lg font-semibold text-red-800"><c:out value="${i18nDoctorNotes}"/></h2>
            </div>
            
            <div class="p-6">
                <form:form modelAttribute="rejectRequestForm" method="post" cssClass="space-y-6">
                    
                                        <!-- Doctor Notes (Required for rejection) -->
                    <spring:message code="requestPrescription.reject.doctorNotes" var="i18nDoctorNotesLabel" text="Doctor Notes" />
                    <paw:formField label="${i18nDoctorNotesLabel}" forId="doctorNotes">
                        <form:textarea path="doctorNotes" id="doctorNotes"
                            cssClass="w-full px-4 py-3 border border-border rounded-xl focus:outline-none focus:ring-2 focus:ring-primary focus:border-primary resize-vertical"
                            rows="4"
                            placeholder="${i18nDoctorNotesPlaceholder}" />
                        <form:errors path="doctorNotes" element="p" cssClass="text-xs text-red-600 mt-1" />
                    </paw:formField>

                    <!-- Action Buttons -->
                    <div class="flex items-center justify-end gap-4 pt-6 border-t border-border">
                        <a href="${backUrl}" 
                           class="inline-flex items-center gap-2 px-6 py-3 text-sm font-medium text-muted hover:text-ink border border-border rounded-xl hover:bg-soft transition-colors">
                            <c:out value="${i18nCancel}" />
                        </a>
                        
                        <button type="submit" 
                                class="inline-flex items-center gap-2 px-6 py-3 bg-red-600 text-white text-sm font-medium rounded-xl hover:bg-red-700 focus:outline-none focus:ring-2 focus:ring-red-500 transition-colors">
                            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                            </svg>
                            <c:out value="${i18nRejectButton}" />
                        </button>
                    </div>
                </form:form>
            </div>
        </div>
    </div>
</paw:appLayout>
