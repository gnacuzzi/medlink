<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
    <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
        <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
            <%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
                <%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
                    <%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

                        <spring:message code="index.medics" var="medicsTitle" />
                        <spring:message code="index.medics.description" var="medicsDesc" />
                        <spring:message code="index.medics.nofound" var="medicsnotfound" />
                        <spring:message code="index.medics.empty.description" var="medicsEmptyDescription" />
                        <spring:message code="index.medics.empty.action" var="medicsEmptyAction" />
                        <spring:message code="medics.search" var="searchPlaceholder" />

                        <sec:authorize access="hasRole('PATIENT')" var="isPatientRole" />
                        <paw:appLayout pageTitle="${medicsTitle}" pageSubtitle="${medicsDesc}" activeNav="medics"
                            isPatient="${isPatientRole}">

                            <c:if test="${not empty medicsbypatient}">
                                <form method="get" action="<c:url value='/medics'/>"
                                    class="mb-6 relative w-full max-w-none">
                                    <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                                        <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-muted" fill="none"
                                            viewBox="0 0 24 24" stroke="currentColor">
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
                                    <div class="bg-white rounded-xl border border-border p-8 text-center">
                                        <div class="max-w-md mx-auto space-y-4">
                                            <!-- Icon -->
                                            <div class="flex justify-center">
                                                <svg xmlns="http://www.w3.org/2000/svg" class="h-16 w-16 text-muted"
                                                    fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                    <path stroke-linecap="round" stroke-linejoin="round"
                                                        stroke-width="1.5"
                                                        d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4" />
                                                </svg>
                                            </div>

                                            <!-- Title -->
                                            <h3 class="text-lg font-semibold text-ink">
                                                <c:out value="${medicsnotfound}" />
                                            </h3>

                                            <!-- Description -->
                                            <p class="text-muted text-sm leading-relaxed">
                                                <c:out value="${medicsEmptyDescription}" />
                                            </p>

                                            <!-- Call to Action -->
                                            <div class="pt-4">
                                                <c:url value="/appointments/create" var="createAppointmentUrl">
                                                    <c:param name="showAll" value="true" />
                                                </c:url>
                                                <a href="${createAppointmentUrl}" class="inline-flex items-center gap-2 px-6 py-3 bg-primary text-white text-sm font-medium rounded-lg
                              hover:bg-primaryLight focus:outline-none focus:ring-4 focus:ring-primary/20 transition-colors
                              shadow-sm hover:shadow-md">
                                                    <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none"
                                                        viewBox="0 0 24 24" stroke="currentColor">
                                                        <path stroke-linecap="round" stroke-linejoin="round"
                                                            stroke-width="2" d="M12 6v6m0 0v6m0-6h6m-6 0H6" />
                                                    </svg>
                                                    <c:out value="${medicsEmptyAction}" />
                                                </a>
                                            </div>
                                        </div>
                                    </div>
                                </c:if>
                            </div>

                            <!-- Paginación -->
                            <c:if test="${not empty paginatedResult}">
                                <c:url value="/medics" var="medicsBaseUrl" />
                                <paw:pagination paginatedResult="${paginatedResult}" baseUrl="${medicsBaseUrl}" />
                            </c:if>
                        </paw:appLayout>