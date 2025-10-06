<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<spring:message code="appointmentsSection.title" var="i18ntitle"/>
<spring:message code="appointment.upcoming" var="upcomingAppointments" />
<spring:message code="appointment.past" var="pastAppointments" />

<%@ attribute name="title" required="false" %>
<%@ attribute name="showToggle" required="false" type="java.lang.Boolean" %>
<%@ attribute name="isPast" required="false" type="java.lang.Boolean" %>
<%@ attribute name="patientId" required="false" %>
<%@ attribute name="medicId" required="false" %>

<section class="rounded-2xl border border-border bg-soft shadow-sm">
    <header class="flex items-center justify-between px-5 py-3 border-b border-border">
        <div class="flex items-center gap-2">
            <svg class="h-5 w-5 text-primary" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                <path stroke-linecap="round" stroke-linejoin="round" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z"/>
            </svg>
            <h2 class="text-sm font-semibold tracking-wide text-ink"><c:out value="${empty title ? i18ntitle : title}"/></h2>
        </div>
        
        <c:if test="${showToggle}">
            <!-- Toggle buttons for Upcoming/Past -->
            <div class="inline-flex rounded-lg border border-border bg-white p-1">
                <c:choose>
                    <c:when test="${not empty patientId}">
                        <c:url value="/patients/${patientId}" var="upcomingUrl">
                            <c:param name="showPastAppointments" value="false" />
                        </c:url>
                        <c:url value="/patients/${patientId}" var="pastUrl">
                            <c:param name="showPastAppointments" value="true" />
                        </c:url>
                    </c:when>
                    <c:when test="${not empty medicId}">
                        <c:url value="/medics/${medicId}" var="upcomingUrl">
                            <c:param name="showPastAppointments" value="false" />
                        </c:url>
                        <c:url value="/medics/${medicId}" var="pastUrl">
                            <c:param name="showPastAppointments" value="true" />
                        </c:url>
                    </c:when>
                </c:choose>
                
                <a href="${upcomingUrl}" 
                   class="inline-flex items-center px-3 py-1.5 text-xs font-medium rounded-md transition-colors min-w-24 justify-center
                          ${!isPast ? 'bg-primary text-white' : 'text-muted hover:text-ink hover:bg-soft'}">
                    <svg xmlns="http://www.w3.org/2000/svg" class="h-3 w-3 mr-1" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M16 14v2.2l1.6 1"/><path d="M16 4h2a2 2 0 0 1 2 2v.832"/><path d="M8 4H6a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h2"/><circle cx="16" cy="16" r="6"/><rect x="8" y="2" width="8" height="4" rx="1"/>
                    </svg>
                    ${upcomingAppointments}
                </a>
                
                <a href="${pastUrl}"
                   class="inline-flex items-center px-3 py-1.5 text-xs font-medium rounded-md transition-colors min-w-24 justify-center
                          ${isPast ? 'bg-primary text-white' : 'text-muted hover:text-ink hover:bg-soft'}">
                    <svg xmlns="http://www.w3.org/2000/svg" class="h-3 w-3 mr-1" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <rect width="8" height="4" x="8" y="2" rx="1" ry="1"/><path d="M16 4h2a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h2"/><path d="m9 14 2 2 4-4"/>
                    </svg>
                    ${pastAppointments}
                </a>
            </div>
        </c:if>
    </header>

    <div class="p-5 space-y-4">
        <jsp:doBody/>
    </div>
</section>
