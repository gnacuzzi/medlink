<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<spring:message code="prescriptions.title" var="i18nTitle" />
<spring:message code="prescriptions.description" var="i18nDesc" />
<spring:message code="prescriptions.nofound" var="i18nNotFound" />
<spring:message code="prescriptions.new" var="i18nNew" />
<spring:message code="prescriptions.empty.patient.title" var="prescriptionsEmptyTitle" />
<spring:message code="prescriptions.empty.patient.description" var="prescriptionsEmptyDescription" />
<spring:message code="prescriptions.empty.patient.cta" var="prescriptionsEmptyCTA" />

<sec:authorize access="hasRole('PATIENT')" var="isPatientRole" />
<c:url var="prescriptionsBaseUrl" value="/prescriptions">
    <c:if test="${not isPatientRole and not empty patientId}">
        <c:param name="patientId" value="${patientId}" />
    </c:if>
</c:url>

<paw:appLayout pageTitle="${i18nTitle}" pageSubtitle="${i18nDesc}" activeNav="prescriptions">

    <div class="space-y-4">
        <c:forEach items="${prescriptions}" var="p">
            <c:set value="/prescriptions/${p.id}" var="detailsUrl" />
            <c:set var="dateStr">
                <paw:dateFormat date="${p.createdAt}" type="date-long" />
            </c:set>
            <paw:prescriptionCard title="${p.description}"
                frequency="${p.frequency}"
                date="${dateStr}" doctor="${p.medic.firstName} ${p.medic.lastName}"
                prescriptionDescription="${p.description}" viewHref="${detailsUrl}" />
        </c:forEach>

        <c:if test="${empty prescriptions}">
            <sec:authorize access="hasRole('PATIENT')">
                <spring:message code="prescriptions.empty.patient.question" var="prescriptionsEmptyQuestion" />
                <div class="text-center py-12">
                    <div class="w-24 h-24 mx-auto mb-6 bg-soft rounded-full flex items-center justify-center">
                        <svg xmlns="http://www.w3.org/2000/svg" class="h-12 w-12 text-muted" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                        </svg>
                    </div>
                    <h3 class="text-lg font-semibold text-ink mb-2">${prescriptionsEmptyTitle}</h3>
                    <p class="text-muted mb-4 max-w-sm mx-auto">${prescriptionsEmptyDescription}</p>
                    <p class="text-muted font-medium mb-6">${prescriptionsEmptyQuestion}</p>
                    <c:url value="/appointments/create" var="createAppointmentUrl" />
                    <a href="${createAppointmentUrl}" class="inline-flex items-center gap-2 font-medium px-6 py-3 text-base rounded-full bg-primary text-white shadow-lg hover:bg-primaryLight active:bg-primaryDark focus:outline-none focus-visible:ring-4 focus-visible:ring-primary/30 transition-all duration-200">
                        <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
                        </svg>
                        ${prescriptionsEmptyCTA}
                    </a>
                </div>
            </sec:authorize>
            <sec:authorize access="hasRole('MEDIC')">
                <div class="text-muted text-sm">
                    <c:out value="${i18nNotFound}" />
                </div>
            </sec:authorize>
        </c:if>
    </div>

    <!-- Paginación -->
    <c:if test="${not empty paginatedResult}">
        <paw:pagination paginatedResult="${paginatedResult}" baseUrl="${prescriptionsBaseUrl}" />
    </c:if>
</paw:appLayout>
