<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
    <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
        <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
            <%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
                <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
                    <%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
                        <%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

                            <spring:message code="index.medics" var="medicsTitle" />
                            <spring:message code="index.medics.description" var="medicsDesc" />
                            <spring:message code="index.medics.nofound" var="medicsnotfound" />
                            <spring:message code="medics.search" var="searchPlaceholder" />
                            <spring:message code="medics.by.patient.empty.title" var="medicsEmptyTitle" />
                            <spring:message code="medics.by.patient.empty.description" var="medicsEmptyDescription" />
                            <spring:message code="medics.by.patient.empty.cta" var="medicsEmptyCTA" />
                            <spring:message code="medics.by.patient.filtered.title" var="medicsFilteredTitle" />
                            <spring:message code="medics.by.patient.filtered.description" var="medicsFilteredDesc" />

                            <sec:authorize access="hasRole('PATIENT')" var="isPatientRole" />
                            <paw:appLayout pageTitle="${medicsTitle}" pageSubtitle="${medicsDesc}" activeNav="medics"
                                isPatient="${isPatientRole}">

                                <c:set var="hasFilters" value="${(not empty specialty and fn:trim(specialty) ne '') or
                                            (not empty licenseNumber and fn:trim(licenseNumber) ne '')}" />

                                <c:if test="${not empty medicsbypatient or hasFilters}">
                                    <form method="get" action="<c:url value='/medics'/>"
                                        class="mb-6 relative w-full max-w-none">
                                        <div
                                            class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                                            <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-muted"
                                                fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                                                    d="M21 21l-4.35-4.35m0 0A7.5 7.5 0 104.5 4.5a7.5 7.5 0 0012.15 12.15z" />
                                            </svg>
                                        </div>
                                        <input type="search" name="specialty" value="<c:out value='${specialty}'/>"
                                            placeholder="${searchPlaceholder}"
                                            class="w-full bg-soft border border-border rounded-xl pl-10 pr-4 py-2.5 text-sm
                                        placeholder:text-muted focus:outline-none focus:border-primary focus:ring-4 focus:ring-primary/20" />
                                        <input type="hidden" name="licenseNumber"
                                            value="<c:out value='${licenseNumber}'/>" />
                                    </form>
                                </c:if>



                                <div class="space-y-4">
                                    <c:forEach items="${medicsbypatient}" var="medicsbypatient">
                                        <c:url value="/medics/${medicsbypatient.id}" var="detailsUrl" />

                                        <paw:medicCard id="${medicsbypatient.id}"
                                            name="${medicsbypatient.firstName} ${medicsbypatient.lastName}"
                                            specialty="${medicsbypatient.specialty}" email="${medicsbypatient.email}"
                                            detailsHref="${detailsUrl}" />
                                    </c:forEach>


                                    <c:if test="${empty medicsbypatient}">
                                        <div class="text-center py-12">
                                            <div
                                                class="w-24 h-24 mx-auto mb-6 bg-soft rounded-full flex items-center justify-center">
                                                <svg xmlns="http://www.w3.org/2000/svg" class="h-12 w-12 text-muted"
                                                    fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                    <path stroke-linecap="round" stroke-linejoin="round"
                                                        stroke-width="1.5"
                                                        d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
                                                </svg>
                                            </div>
                                            <h3 class="text-lg font-semibold text-ink mb-2">
                                                <c:choose>
                                                    <c:when test="${hasFilters}">
                                                        <c:out value="${medicsFilteredTitle}" />
                                                    </c:when>
                                                    <c:otherwise>
                                                        <c:out value="${medicsEmptyTitle}" />
                                                    </c:otherwise>
                                                </c:choose>
                                            </h3>
                                            <p class="text-muted mb-6">
                                                <c:choose>
                                                    <c:when test="${hasFilters}">
                                                        <c:out value="${medicsFilteredDesc}" />
                                                    </c:when>
                                                    <c:otherwise>
                                                        <c:out value="${medicsEmptyDescription}" />
                                                    </c:otherwise>
                                                </c:choose>
                                            </p>
                                            <c:url value="/appointments/create" var="createAppointmentUrl" />
                                            <a href="${createAppointmentUrl}"
                                                class="inline-flex items-center gap-2 font-medium px-6 py-3 text-base rounded-full bg-primary text-white shadow-lg hover:bg-primaryLight active:bg-primaryDark focus:outline-none focus-visible:ring-4 focus-visible:ring-primary/30 transition-all duration-200">
                                                <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none"
                                                    viewBox="0 0 24 24" stroke="currentColor">
                                                    <path stroke-linecap="round" stroke-linejoin="round"
                                                        stroke-width="2" d="M12 4v16m8-8H4" />
                                                </svg>
                                                <c:out value="${medicsEmptyCTA}" />
                                            </a>
                                        </div>
                                    </c:if>
                                </div>

                                <!-- Paginación -->
                                <c:if test="${not empty paginatedResult}">
                                    <c:url value="/medics" var="medicsBaseUrl" />
                                    <paw:pagination paginatedResult="${paginatedResult}" baseUrl="${medicsBaseUrl}" />
                                </c:if>
                            </paw:appLayout>