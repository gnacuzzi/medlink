<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
    <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
        <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
            <%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
                <%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
                    <%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

                        <spring:message code="index.patients" var="patientsTitle" />
                        <spring:message code="index.patients.description" var="patientsDesc" />
                        <spring:message code="index.patients.request" var="requestStudy" />
                        <spring:message code="index.patients.nofound" var="patientsnotfound" />
                        <spring:message code="index.patients.empty.description" var="patientsEmptyDescription" />
                        <spring:message code="index.patients.empty.action" var="patientsEmptyAction" />

                        <sec:authorize access="hasRole('PATIENT')" var="isPatientRole" />
                        <paw:appLayout pageTitle="${patientsTitle}" pageSubtitle="${patientsDesc}" activeNav="patients"
                            isPatient="${isPatientRole}">

                            <div class="space-y-4">
                                <c:forEach items="${patients}" var="p">
                                    <c:url value="/patients/${p.id}" var="detailsUrl" />

                                    <paw:patientCard id="${p.id}" name="${p.firstName} ${p.lastName}" age="${p.age}"
                                        email="${p.email}" coverage="${p.coverageName}" detailsHref="${detailsUrl}" />
                                </c:forEach>


                                <c:if test="${empty patients}">
                                    <div class="bg-white rounded-xl border border-border p-8 text-center">
                                        <div class="max-w-md mx-auto space-y-4">
                                            <!-- Icon -->
                                            <div class="flex justify-center">
                                                <svg xmlns="http://www.w3.org/2000/svg" class="h-16 w-16 text-muted"
                                                    fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                    <path stroke-linecap="round" stroke-linejoin="round"
                                                        stroke-width="1.5"
                                                        d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" />
                                                </svg>
                                            </div>

                                            <!-- Title -->
                                            <h3 class="text-lg font-semibold text-ink">
                                                <c:out value="${patientsnotfound}" />
                                            </h3>

                                            <!-- Description -->
                                            <p class="text-muted text-sm leading-relaxed">
                                                <c:out value="${patientsEmptyDescription}" />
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
                                                    <c:out value="${patientsEmptyAction}" />
                                                </a>
                                            </div>
                                        </div>
                                    </div>
                                </c:if>
                            </div>

                            <c:if test="${not empty paginatedResult}">
                                <c:url value="/patients" var="patientsBaseUrl" />
                                <paw:pagination paginatedResult="${paginatedResult}" baseUrl="${patientsBaseUrl}" />
                            </c:if>
                        </paw:appLayout>