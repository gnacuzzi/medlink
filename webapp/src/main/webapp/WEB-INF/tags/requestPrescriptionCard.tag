<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="spring"  uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<spring:message code="requestPrescription.view" var="i18nView"/>
<spring:message code="requestPrescription.patient" var="i18nPatient"/>
<spring:message code="requestPrescription.originalPrescription" var="i18nOriginalPrescription"/>
<spring:message code="requestPrescription.status" var="i18nStatus"/>
<spring:message code="requestPrescription.reason" var="i18nReason"/>
<spring:message code="requestPrescription.date" var="i18nDate"/>
<spring:message code="requestPrescription.status.pending" var="i18nStatusPending"/>
<spring:message code="requestPrescription.status.approved" var="i18nStatusApproved"/>
<spring:message code="requestPrescription.status.rejected" var="i18nStatusRejected"/>

<%@ attribute name="requestPrescription" required="true" type="ar.edu.itba.paw.model.RequestPrescription" %>
<%@ attribute name="viewUrl" required="true" %>
<%@ attribute name="isPatient" required="false" type="java.lang.Boolean" %>

<c:url var="vHref" value="${viewUrl}" />

<article class="rounded-xl border border-border bg-soft px-5 py-4 shadow-sm">
    <div class="flex items-center justify-between gap-4">
        <div class="min-w-0 flex-1">
            <div class="flex items-center gap-2">
                <h3 class="text-base font-semibold text-ink">
                    <c:out value="${requestPrescription.oldPrescription.description}"/>
                </h3>
                
                <!-- Status Badge -->
                <c:choose>
                    <c:when test="${requestPrescription.status == 'PENDING'}">
                        <span class="inline-flex items-center rounded-full bg-yellow-100 px-2 py-1 text-xs font-medium text-yellow-800">
                            ${i18nStatusPending}
                        </span>
                    </c:when>
                    <c:when test="${requestPrescription.status == 'APPROVED'}">
                        <span class="inline-flex items-center rounded-full bg-green-100 px-2 py-1 text-xs font-medium text-green-800">
                            ${i18nStatusApproved}
                        </span>
                    </c:when>
                    <c:when test="${requestPrescription.status == 'REJECTED'}">
                        <span class="inline-flex items-center rounded-full bg-red-100 px-2 py-1 text-xs font-medium text-red-800">
                            ${i18nStatusRejected}
                        </span>
                    </c:when>
                </c:choose>
            </div>

            <div class="mt-2 flex flex-wrap items-center gap-x-4 gap-y-1 text-sm text-muted">
                <!-- Patient Name (for medics) -->
                <c:if test="${!isPatient}">
                    <span class="inline-flex items-center gap-1">
                        <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M15.75 6a3.75 3.75 0 11-7.5 0 3.75 3.75 0 017.5 0zM4.501 20.118a7.5 7.5 0 0114.998 0A17.933 17.933 0 0112 21.75c-2.676 0-5.216-.584-7.499-1.632z" />
                        </svg>
                        <c:out value="${requestPrescription.patient.firstName} ${requestPrescription.patient.lastName}"/>
                    </span>
                </c:if>
                
                <!-- Request Date -->
                <span class="inline-flex items-center gap-1">
                    <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M8 7V3m8 4V3M3 11h18M5 21h14a2 2 0 002-2V7H3v12a2 2 0 002 2z"/>
                    </svg>
                    <c:out value="${requestPrescription.createdAt.toLocalDate()}"/>
                </span>
                
                <!-- Original Prescription Info -->
                <c:if test="${not empty requestPrescription.oldPrescription.frequency}">
                    <span class="inline-flex items-center gap-1">
                        <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"/>
                        </svg>
                        <c:out value="${requestPrescription.oldPrescription.frequency}"/>
                    </span>
                </c:if>
            </div>
            
            <!-- Patient Reason (truncated) -->
            <c:if test="${not empty requestPrescription.patientReason}">
                <div class="mt-2 text-sm text-muted">
                    <span class="font-medium">${i18nReason}:</span>
                    <c:choose>
                        <c:when test="${fn:length(requestPrescription.patientReason) > 100}">
                            <c:out value="${fn:substring(requestPrescription.patientReason, 0, 97)}"/>...
                        </c:when>
                        <c:otherwise>
                            <c:out value="${requestPrescription.patientReason}"/>
                        </c:otherwise>
                    </c:choose>
                </div>
            </c:if>
        </div>

        <!-- Action Button -->
        <div class="flex-shrink-0">
            <a href="${vHref}" 
               class="inline-flex items-center gap-2 rounded-lg bg-white px-3 py-2 text-sm font-medium text-ink shadow-sm border border-border hover:bg-soft transition-colors">
                <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M2.036 12.322a1.012 1.012 0 010-.639C3.423 7.51 7.36 4.5 12 4.5c4.638 0 8.573 3.007 9.963 7.178.07.207.07.431 0 .639C20.577 16.49 16.64 19.5 12 19.5c-4.638 0-8.573-3.007-9.963-7.178z" />
                    <path stroke-linecap="round" stroke-linejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                </svg>
                ${i18nView}
            </a>
        </div>
    </div>
</article>
