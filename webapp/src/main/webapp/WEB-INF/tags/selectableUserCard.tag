<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

<%@ attribute name="id" required="true" %>
<%@ attribute name="name" required="true" %>
<%@ attribute name="email" required="false" %>
<%@ attribute name="specialty" required="false" %>
<%@ attribute name="coverage" required="false" %>
<%@ attribute name="age" required="false" %>
<%@ attribute name="isPatient" required="true" type="java.lang.Boolean" %>
<%@ attribute name="createUrl" required="true" %>

<spring:message code="appointment.create.with" var="createAppointmentLabel" />
<spring:message code="medicCard.specialty" var="specialtyLabel" />
<spring:message code="coverage.name" var="coverageLabel" />
<spring:message code="patientCard.age" var="ageLabel" />

<c:set var="initials" value="${fn:toUpperCase(fn:substring(name,0,1))}" />
<c:set var="avatarColor" value="${isPatient ? 'bg-blue-100 text-blue-600' : 'bg-green-100 text-green-600'}" />

<article class="w-full rounded-2xl border border-border bg-white hover:bg-soft p-4 md:p-6 shadow-sm text-ink transition-colors duration-200 group">
    <div class="flex items-center gap-4 md:gap-6">
        <!-- Avatar -->
        <div class="flex h-12 w-12 shrink-0 items-center justify-center rounded-full ${avatarColor} font-semibold">
            <c:out value="${initials}"/>
        </div>

        <!-- User Info -->
        <div class="flex-1 min-w-0 text-left">
            <h3 class="text-lg font-semibold truncate text-ink">
                <c:out value="${name}"/>
            </h3>

            <div class="mt-1 flex flex-wrap items-center gap-x-3 gap-y-1 text-sm text-muted">
                <c:choose>
                    <c:when test="${isPatient}">
                        <!-- Show medic info -->
                        <c:if test="${not empty specialty}">
                            <span><c:out value="${specialtyLabel}"/> <c:out value="${specialty}"/></span>
                        </c:if>
                    </c:when>
                    <c:otherwise>
                        <!-- Show patient info -->
                        <c:if test="${not empty age}">
                            <span><c:out value="${ageLabel}"/> <c:out value="${age}"/></span>
                        </c:if>
                        <c:if test="${not empty coverage}">
                            <span class="hidden md:inline">-</span>
                            <span><c:out value="${coverageLabel}"/> <c:out value="${coverage}"/></span>
                        </c:if>
                    </c:otherwise>
                </c:choose>
                
                <c:if test="${not empty email}">
                    <span class="hidden md:inline">-</span>
                    <span class="truncate"><c:out value="${email}"/></span>
                </c:if>
            </div>
        </div>

        <!-- Action Button -->
        <div class="flex items-center gap-3 shrink-0">
            <a href="${createUrl}" 
               class="inline-flex items-center gap-2 px-4 py-2 bg-primary text-white text-sm font-medium rounded-lg
                      hover:bg-primaryH focus:outline-none focus:ring-4 focus:ring-primary/20 transition-colors
                      group-hover:shadow-md">
                <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6v6m0 0v6m0-6h6m-6 0H6" />
                </svg>
                ${createAppointmentLabel}
            </a>
        </div>
    </div>
</article>
