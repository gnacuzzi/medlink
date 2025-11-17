<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
    <%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
        <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
            <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
                <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
                    <%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
                        <%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

                            <spring:message code="appointment.select.user" var="pageTitle" />
                            <spring:message code="appointment.select.user.patient.description"
                                var="patientDescription" />
                            <spring:message code="appointment.select.user.medic.description" var="medicDescription" />
                            <spring:message code="appointment.select.medic" var="selectMedicTitle" />
                            <spring:message code="appointment.select.patient" var="selectPatientTitle" />
                            <spring:message code="appointment.no.medics" var="noMedicsFound" />
                            <spring:message code="appointment.no.patients" var="noPatientsFound" />
                            <spring:message code="appointment.no.medics.description" var="noMedicsDescription" />
                            <spring:message code="appointment.no.patients.description" var="noPatientsDescription" />

                            <c:url value="/appointments" var="backUrl" />

                            <!-- Dynamic title and description based on user type -->
                            <sec:authorize access="hasRole('PATIENT')" var="isPatientRole" />
                            <c:set var="pageSubtitle"
                                value="${isPatientRole ? patientDescription : medicDescription}" />
                            <c:set var="listTitle" value="${isPatientRole ? selectMedicTitle : selectPatientTitle}" />

                            <paw:appLayout pageTitle="${pageTitle}" pageSubtitle="${pageSubtitle}"
                                activeNav="appointments" backHref="${backUrl}" isPatient="${isPatientRole}">

                                <div class="w-full max-w-6xl mx-auto space-y-6">

                                    <!-- Filters -->
                                    <paw:appointmentUserFilters isPatient="${isPatientRole}" showAll="${showAll}"
                                        specialty="${specialty}" licenseNumber="${licenseNumber}"
                                        affiliateNumber="${affiliateNumber}" idNumber="${idNumber}"
                                        coverageName="${coverageName}" />

                                    <!-- List Title -->
                                    <div class="flex items-center justify-between">
                                        <h2 class="text-xl font-semibold text-ink">${listTitle}</h2>
                                        <c:if test="${not empty paginatedResult}">
                                            <span class="text-sm text-muted">
                                                <fmt:parseNumber var="totalItemsNum"
                                                    value="${paginatedResult.totalItems}" />
                                                <spring:message code="create.appointment.results"
                                                    arguments="${totalItemsNum}" />
                                            </span>
                                        </c:if>
                                    </div>

                                    <!-- Users List -->
                                    <div class="space-y-4">
                                        <c:choose>
                                            <c:when test="${isPatientRole}">
                                                <!-- Patient selecting medics -->
                                                <c:forEach items="${medics}" var="medic">
                                                    <c:url value="/appointments/create/${medic.id}"
                                                        var="createAppointmentUrl" />

                                                    <paw:selectableUserCard id="${medic.id}"
                                                        name="${medic.user.firstName} ${medic.user.lastName}"
                                                        email="${medic.user.email}" specialty="${medic.specialty}"
                                                        isPatient="${true}" createUrl="${createAppointmentUrl}" />
                                                </c:forEach>

                                                <!-- Empty State for Medics -->
                                                <c:if test="${empty medics}">
                                                    <div class="text-center py-12">
                                                        <div
                                                            class="w-24 h-24 mx-auto mb-6 bg-soft rounded-full flex items-center justify-center">
                                                            <svg xmlns="http://www.w3.org/2000/svg"
                                                                class="h-12 w-12 text-muted" fill="none"
                                                                viewBox="0 0 24 24" stroke="currentColor">
                                                                <path stroke-linecap="round" stroke-linejoin="round"
                                                                    stroke-width="1.5"
                                                                    d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
                                                            </svg>
                                                        </div>
                                                        <h3 class="text-lg font-semibold text-ink mb-2">${noMedicsFound}
                                                        </h3>
                                                        <p class="text-muted mb-6">${noMedicsDescription}</p>
                                                    </div>
                                                </c:if>
                                            </c:when>
                                            <c:otherwise>
                                                <!-- Medic selecting patients -->
                                                <c:forEach items="${patients}" var="patient">
                                                    <c:url value="/appointments/create/${patient.id}"
                                                        var="createAppointmentUrl" />

                                                    <paw:selectableUserCard id="${patient.id}"
                                                        name="${patient.user.firstName} ${patient.user.lastName}"
                                                        email="${patient.user.email}" coverage="${patient.coverageName}"
                                                        age="${patient.age}" isPatient="${false}"
                                                        createUrl="${createAppointmentUrl}" />
                                                </c:forEach>

                                                <!-- Empty State for Patients -->
                                                <c:if test="${empty patients}">
                                                    <div class="text-center py-12">
                                                        <div class
                                                            d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
                                                        </svg>
                                                    </div>
                                                    <h3 class="text-lg font-semibold text-ink mb-2">${noPatientsFound}
                                                    </h3>
                                                    <p class="text-muted mb-6">${noPatientsDescription}</p>
                                    </div>
                                    </c:if>
                                    </c:otherwise>
                                    </c:choose>
                                </div>

                                <!-- Pagination -->
                                <c:if test="${not empty paginatedResult and paginatedResult.totalPages > 1}">
                                    <c:url value="/appointments/create" var="baseUrl">
                                        <c:param name="showAll" value="${showAll}" />
                                        <c:if test="${isPatientRole}">
                                            <c:if test="${not empty specialty and fn:trim(specialty) ne ''}">
                                                <c:param name="specialty" value="${specialty}" />
                                            </c:if>
                                            <c:if test="${not empty licenseNumber and fn:trim(licenseNumber) ne ''}">
                                                <c:param name="licenseNumber" value="${licenseNumber}" />
                                            </c:if>
                                        </c:if>
                                        <c:if test="${not isPatientRole}">
                                            <c:if
                                                test="${not empty affiliateNumber and fn:trim(affiliateNumber) ne ''}">
                                                <c:param name="affiliateNumber" value="${affiliateNumber}" />
                                            </c:if>
                                            <c:if test="${not empty idNumber and fn:trim(idNumber) ne ''}">
                                                <c:param name="idNumber" value="${idNumber}" />
                                            </c:if>
                                            <c:if test="${not empty coverageName and fn:trim(coverageName) ne ''}">
                                                <c:param name="coverageName" value="${coverageName}" />
                                            </c:if>
                                        </c:if>
                                    </c:url>
                                    <paw:pagination paginatedResult="${paginatedResult}" baseUrl="${baseUrl}" />
                                </c:if>

                                </div>
                            </paw:appLayout>