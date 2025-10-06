<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

<spring:message code="appointmentCard.viewAppointment" var="i18nview"/>
<spring:message code="appointment.status.pending" var="i18nstatuspending"/>
<spring:message code="appointment.status.completed" var="i18nstatuscompleted"/>

<%@ attribute name="patientName" required="false" %>
<%@ attribute name="medicName" required="false" %>
<%@ attribute name="date" required="false" %>
<%@ attribute name="time" required="false" %>
<%@ attribute name="reason" required="false" %>
<%@ attribute name="status" required="false" %>
<%@ attribute name="viewHref" required="false" %>
<%@ attribute name="isPatient" required="false" %>

<c:if test="${not empty viewHref}">
    <c:url var="vHref" value="${viewHref}" />
</c:if>

<c:set var="dateFormatted" value="${date}" />

<!-- todo: mandar status -->
<c:set var="statusText" value="
  ${status eq 'Pending'    ? i18nstatuspending :
    status eq 'Completed'  ? i18nstatuscompleted :
    empty status           ? i18nstatuspending : status}" />
<c:set var="badgeCls" value="
  ${status eq 'Completed'    ? 'bg-primary text-white' :
    status eq 'Pending'      ? 'bg-chip text-ink' :
                                'bg-chip text-ink'}" />

<article class="rounded-xl border border-border bg-soft px-5 py-4 shadow-sm">
    <div class="flex items-center justify-between gap-4">
        <div class="min-w-0 flex-1">
            <div class="flex items-center gap-2 mb-2">
                <c:choose>
                    <c:when test="${isPatient eq 'true'}">
                        <h3 class="text-base font-semibold text-ink">
                            <c:out value="${medicName}"/>
                        </h3>
                    </c:when>
                    <c:otherwise>
                        <h3 class="text-base font-semibold text-ink">
                            <c:out value="${patientName}"/>
                        </h3>
                    </c:otherwise>
                </c:choose>
                <span class="inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium ${badgeCls}">
                    <c:out value="${statusText}"/>
                </span>
            </div>

            <div class="flex flex-wrap items-center gap-x-4 gap-y-1 text-sm text-muted">
                <c:if test="${not empty date}">
                    <span class="inline-flex items-center gap-1">
                        <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M8 7V3m8 4V3M3 11h18M5 21h14a2 2 0 002-2V7H3v12a2 2 0 002 2z"/>
                        </svg>
                        <c:out value="${dateFormatted}"/>
                    </span>
                </c:if>

                <c:if test="${not empty time}">
                    <span class="inline-flex items-center gap-1">
                        <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"/>
                        </svg>
                        <c:out value="${time}"/>
                    </span>
                </c:if>
            </div>

            <c:if test="${not empty reason}">
                <p class="mt-2 text-sm text-muted">
                    <c:choose>
                        <c:when test="${fn:length(reason) > 100}">
                            <c:out value="${fn:substring(reason, 0, 100)}"/>...
                        </c:when>
                        <c:otherwise>
                            <c:out value="${reason}"/>
                        </c:otherwise>
                    </c:choose>
                </p>
            </c:if>
        </div>

        <div class="shrink-0">
            <c:if test="${not empty vHref}">
                <paw:viewDetailsButton href="${vHref}" text="${i18nview}"/>
            </c:if>
        </div>
    </div>
</article>
