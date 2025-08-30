<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<spring:message code="patientinfo.title"           var="i18nTitle"/>
<spring:message code="patientinfo.field.age"       var="i18nAge"/>
<spring:message code="patientinfo.field.phone"     var="i18nPhone"/>
<spring:message code="patientinfo.field.email"     var="i18nEmail"/>
<spring:message code="coverage.name"   var="i18nCoverageName"/>
<spring:message code="coverage.plan" var="i18nCoveragePlan"/>
<spring:message code="patientinfo.title" var="i18nTitle"/>

<c:set var="i18nAgeValue">
    <c:choose>
        <c:when test="${not empty age}">
            <spring:message code="patientinfo.age.value" arguments="${age}"/>
        </c:when>
        <c:otherwise>
            <spring:message code="patientinfo.age.unknown" text="N/A"/>
        </c:otherwise>
    </c:choose>
</c:set>


<%@ attribute name="title"         required="false" %>
<%@ attribute name="age"           required="false" %>
<%@ attribute name="phone"         required="false" %>
<%@ attribute name="email"         required="false" %>
<%@ attribute name="coveragename"       required="false" %>
<%@ attribute name="coverageplan"     required="false" %>



<section class="rounded-2xl border border-border bg-soft shadow-sm">
    <header class="flex items-center gap-2 px-5 py-3 border-b border-border">
        <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-primary" fill="none" viewBox="0 0 24 24" stroke="currentColor" aria-hidden="true">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                  d="M12 12a5 5 0 100-10 5 5 0 000 10zm7 9a7 7 0 10-14 0h14z"/>
        </svg>
        <h2 class="text-sm font-semibold tracking-wide text-ink">
            <c:out value="${empty title ? i18nTitle : title}"/>
        </h2>
    </header>

    <div class="p-5">
        <div class="grid grid-cols-1 md:grid-cols-2 gap-x-8 gap-y-6">

            <div class="space-y-4">
                <div>
                    <div class="flex items-center gap-2 text-muted text-sm mb-1">
                        <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                                  d="M8 7V3m8 4V3M3 11h18M5 21h14a2 2 0 002-2V7H3v12a2 2 0 002 2z"/>
                        </svg>
                        <span><c:out value="${i18nAge}"/></span>
                    </div>
                    <p class="text-ink font-medium">
                        <c:out value="${not empty age ? age : '-'}"/> <c:if test="${not empty age}"><c:out value="${i18nAgeValue}"/></c:if>
                    </p>
                </div>

                <div>
                    <div class="flex items-center gap-2 text-muted text-sm mb-1">
                        <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                                  d="M2 5.5C2 4.67 2.67 4 3.5 4h2A2.5 2.5 0 018 6.5v.9a2 2 0 01-.42 1.23l-1.1 1.47a16 16 0 006.42 6.42l1.47-1.1a2 2 0 011.23-.42h.9A2.5 2.5 0 0120 18.5v2a1.5 1.5 0 01-1.5 1.5H17A15 15 0 012 7V5.5z"/>
                        </svg>
                        <span><c:out value="${i18nPhone}"/></span>
                    </div>
                    <p class="text-ink font-medium break-words">
                        <c:out value="${not empty phone ? phone : '-'}"/>
                    </p>
                </div>

                <div>
                    <div class="text-muted text-sm mb-1"><c:out value="${i18nCoveragePlan}"/></div>
                    <p class="text-ink font-medium">
                        <c:out value="${not empty coverageplan ? coverageplan : '-'}"/>
                    </p>
                </div>
            </div>

            <div class="space-y-4">
                <div>
                    <div class="flex items-center gap-2 text-muted text-sm mb-1">
                        <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                                  d="M3 8l9 6 9-6M4 6h16a1 1 0 011 1v10a1 1 0 01-1 1H4a1 1 0 01-1-1V7a1 1 0 011-1z"/>
                        </svg>
                        <span><c:out value="${i18nEmail}"/></span>
                    </div>
                    <p class="text-ink font-medium break-words">
                        <c:out value="${not empty email ? email : '-'}"/>
                    </p>
                </div>

                <div>
                    <div class="flex items-center gap-2 text-muted text-sm mb-1">
                        <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                                  d="M12 21s7-4.5 7-10a7 7 0 10-14 0c0 5.5 7 10 7 10zM12 11a2 2 0 110-4 2 2 0 010 4z"/>
                        </svg>
                        <span><c:out value="${i18nCoverageName}"/></span>
                    </div>
                    <p class="text-ink font-medium break-words">
                        <c:out value="${not empty coveragename ? coveragename : '-'}"/>
                    </p>
                </div>
            </div>
        </div>
    </div>
</section>
