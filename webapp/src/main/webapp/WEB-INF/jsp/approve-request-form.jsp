<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

<spring:message code="requestPrescription.approve.title" var="i18nTitle" text="Approve Prescription Request" />
<spring:message code="requestPrescription.approve.subtitle" var="i18nSubtitle" text="Create new prescription for patient" />
<spring:message code="requestPrescription.approve.originalPrescription" var="i18nOriginalPrescription" text="Original Prescription" />
<spring:message code="requestPrescription.approve.patientRequest" var="i18nPatientRequest" text="Patient Request" />
<spring:message code="requestPrescription.approve.newPrescription" var="i18nNewPrescription" text="New Prescription Details" />
<spring:message code="requestPrescription.approve.doctorNotes" var="i18nDoctorNotes" text="Doctor Notes" />
<spring:message code="requestPrescription.approve.doctorNotes.placeholder" var="i18nDoctorNotesPlaceholder" text="Optional notes for this approval..." />
<spring:message code="requestPrescription.approve.button" var="i18nApproveButton" text="Approve and Create Prescription" />
<spring:message code="requestPrescription.approve.cancel" var="i18nCancel" text="Cancel" />
<spring:message code="requestPrescription.approve.description.placeholder" var="i18nDescriptionPlaceholder" text="Enter prescription description..." />
<spring:message code="requestPrescription.approve.frequency.placeholder" var="i18nFrequencyPlaceholder" text="e.g., Take 1 tablet every 8 hours..." />

<c:set var="requestObj" value="${requestPrescription}" />
<c:set var="patientFullName" value="${requestObj.patient.firstName} ${requestObj.patient.lastName}" />

<c:set var="avatarText" value="${fn:substring(requestObj.patient.firstName,0,1)}${fn:substring(requestObj.patient.lastName,0,1)}" />

<c:url value="/prescriptions-request/${requestObj.id}" var="backUrl" />

<paw:appLayout pageTitle="${i18nTitle}" pageSubtitle="${i18nSubtitle}"
    activeNav="request-prescriptions" backHref="${backUrl}" avatarText="${avatarText}"
    isPatient="false">

    <div class="w-full max-w-5xl mx-auto space-y-6">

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

        <!-- Approve Form -->
        <div class="bg-white rounded-xl border border-border overflow-hidden">
            <div class="border-b border-border bg-soft px-6 py-4">
                <h2 class="text-lg font-semibold text-ink"><c:out value="${i18nNewPrescription}"/></h2>
            </div>
            
            <div class="p-6">
                <form:form modelAttribute="approveRequestForm" method="post" enctype="multipart/form-data" cssClass="space-y-6">
                    
                    <!-- Description Field -->
                    <spring:message code="prescription.form.description.label" var="i18nDescriptionLabel" text="Description" />
                    <paw:formField label="${i18nDescriptionLabel}" forId="description">
                        <form:textarea path="description" id="description"
                            cssClass="w-full px-4 py-3 border border-border rounded-xl focus:outline-none focus:ring-2 focus:ring-primary focus:border-primary resize-vertical"
                            rows="3"
                            placeholder="${i18nDescriptionPlaceholder}" />
                        <form:errors path="description" element="p" cssClass="text-xs text-red-600 mt-1" />
                    </paw:formField>

                    <!-- Frequency Field -->
                    <spring:message code="prescription.form.frequency.label" var="i18nFrequencyLabel" text="Frequency" />
                    <paw:formField label="${i18nFrequencyLabel}" forId="frequency">
                        <form:textarea path="frequency" id="frequency"
                            cssClass="w-full px-4 py-3 border border-border rounded-xl focus:outline-none focus:ring-2 focus:ring-primary focus:border-primary resize-vertical"
                            rows="2"
                            placeholder="${i18nFrequencyPlaceholder}" />
                        <form:errors path="frequency" element="p" cssClass="text-xs text-red-600 mt-1" />
                    </paw:formField>

                    <!-- Prescription Files -->
                    <spring:message code="prescription.form.files.label" var="i18nFilesLabel" text="Prescription Files" />
                    <paw:formField label="${i18nFilesLabel}" forId="prescriptionFiles">
                        <div class="space-y-2">
                            <input type="file" 
                                   name="prescriptionFiles" 
                                   multiple 
                                   accept=".pdf,.jpg,.jpeg,.png" 
                                   class="w-full px-4 py-3 border border-border rounded-xl focus:outline-none focus:ring-2 focus:ring-primary focus:border-primary file:mr-4 file:py-2 file:px-4 file:rounded-full file:border-0 file:text-sm file:font-medium file:bg-primary file:text-white hover:file:bg-primary-dark"
                                   id="prescriptionFiles" />
                            <p class="text-xs text-muted">
                                <spring:message code="prescription.form.files.help" text="Upload prescription files (PDF, JPG, PNG). Max 5MB per file." />
                            </p>
                            <form:errors path="prescriptionFiles" element="p" cssClass="text-xs text-red-600" />
                        </div>
                    </paw:formField>

                    <!-- Doctor Notes (Optional) -->
                    <paw:formField label="${i18nDoctorNotes}" forId="doctorNotes">
                        <form:textarea path="doctorNotes" id="doctorNotes"
                            cssClass="w-full px-4 py-3 border border-border rounded-xl focus:outline-none focus:ring-2 focus:ring-primary focus:border-primary resize-vertical"
                            rows="3"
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
                                class="inline-flex items-center gap-2 px-6 py-3 bg-green-600 text-white text-sm font-medium rounded-xl hover:bg-green-700 focus:outline-none focus:ring-2 focus:ring-green-500 transition-colors">
                            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
                            </svg>
                            <c:out value="${i18nApproveButton}" />
                        </button>
                    </div>
                </form:form>
            </div>
        </div>
    </div>

    <!-- File Size Validation Script -->
    <script>
        document.getElementById('prescriptionFiles').addEventListener('change', function(e) {
            const files = e.target.files;
            const maxSize = 5 * 1024 * 1024; // 5MB in bytes
            let hasInvalidFile = false;
            
            for (let i = 0; i < files.length; i++) {
                if (files[i].size > maxSize) {
                    hasInvalidFile = true;
                    break;
                }
            }
            
            if (hasInvalidFile) {
                alert('<spring:message code="upload.error.fileSize" text="File size exceeds maximum limit of 5MB" />');
                e.target.value = '';
            }
        });
    </script>
</paw:appLayout>
