<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<spring:message code="prescription.request.create.title" var="i18nTitle" />
<spring:message code="prescription.request.create.subtitle" var="i18nSubtitle" />
<spring:message code="prescription.request.original.section" var="i18nOriginalSection" />
<spring:message code="prescription.request.original.files" var="i18nOriginalFiles" text="Original Prescription Files" />
<spring:message code="prescription.request.reason.section" var="i18nReasonSection" />
<spring:message code="prescription.request.reason.label" var="i18nReasonLabel" />
<spring:message code="prescription.request.reason.help" var="i18nReasonHelp" />
<spring:message code="prescription.request.actions.submit" var="i18nSubmit" />
<spring:message code="prescription.request.actions.cancel" var="i18nCancel" />

<c:set var="patientFullName" value="${oldPrescription.patient.firstName} ${oldPrescription.patient.lastName}" />
<c:set var="medicFullName" value="${oldPrescription.medic.firstName} ${oldPrescription.medic.lastName}" />
<c:set var="avatarText" value="${fn:substring(oldPrescription.patient.firstName,0,1)}${fn:substring(oldPrescription.patient.lastName,0,1)}" />

<c:url value="/prescriptions/${oldPrescription.id}" var="backUrl" />

<paw:appLayout pageTitle="${i18nTitle}" pageSubtitle="${i18nSubtitle}" activeNav="prescriptions" 
               avatarText="${avatarText}" backHref="${backUrl}" isPatient="true">

    <form:form modelAttribute="createRequestForm" method="post" cssClass="w-full max-w-5xl mx-auto space-y-8">
        
        <form:hidden path="oldPrescriptionId" />
        <form:hidden path="patientId" />

        <!-- Original Prescription Information -->
        <paw:sectionCard title="${i18nOriginalSection}">
            <div class="space-y-6">
                <!-- Prescription Overview -->
                <paw:prescriptionOverview 
                    description="${oldPrescription.description}" 
                    frequency="${oldPrescription.frequency}"
                    requestingdoctor="${medicFullName}" />
                
                <!-- Original Prescription Files -->
                <c:if test="${not empty oldPrescription.prescriptionFiles}">
                    <div class="border-t border-border pt-6">
                        <h4 class="font-medium text-ink mb-4">
                            <c:out value="${i18nOriginalFiles}" />
                        </h4>
                        <div class="space-y-3">
                            <c:forEach items="${oldPrescription.prescriptionFiles}" var="f">
                                <c:url value="/files/${f.id}" var="viewUrl" />
                                <c:url value="/files/${f.id}" var="dlUrl">
                                    <c:param name="download" value="true" />
                                </c:url>
                                <paw:prescriptionFileItem
                                    fileName="${empty f.filename ? 'file' : f.filename}"
                                    downloadHref="${dlUrl}" 
                                    viewHref="${viewUrl}" />
                            </c:forEach>
                        </div>
                    </div>
                </c:if>
            </div>
        </paw:sectionCard>

        <!-- Request Reason Section -->
        <paw:sectionCard title="${i18nReasonSection}">
            <div class="space-y-6">
                <paw:formField label="${i18nReasonLabel}" forId="patientReason">
                    <form:textarea path="patientReason" id="patientReason" rows="4"
                        cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm" 
                        placeholder="${i18nReasonHelp}" />
                    <p class="text-xs text-muted mt-1">
                        <c:out value="${i18nReasonHelp}" />
                    </p>
                    <form:errors path="patientReason" element="p" cssClass="text-xs text-red-600 mt-1" />
                </paw:formField>
            </div>
        </paw:sectionCard>

        <!-- Form Actions -->
        <div class="flex items-center justify-end gap-3">
            <a href="${backUrl}" 
               class="px-4 py-2 rounded-xl border border-border bg-white hover:bg-soft text-sm">
                <c:out value="${i18nCancel}" />
            </a>
            <button type="submit" 
                    class="px-4 py-2 rounded-xl bg-primary text-white text-sm hover:bg-primaryLight">
                <c:out value="${i18nSubmit}" />
            </button>
        </div>
        
    </form:form>
    
</paw:appLayout>
