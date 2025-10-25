<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
    <%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
        <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
            <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
                <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
                    <%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
                        <%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

                            <spring:message code="appointment.details" var="appointmentDetails" />
                            <spring:message code="appointment.medic" var="appointmentMedic" />
                            <spring:message code="appointment.patient" var="appointmentPatient" />
                            <spring:message code="appointment.reason" var="appointmentReason" />
                            <spring:message code="appointment.date" var="appointmentDate" />
                            <spring:message code="appointment.time" var="appointmentTime" />
                            <spring:message code="appointment.duration" var="appointmentDuration" />
                            <spring:message code="appointment.location" var="appointmentLocation" />
                            <spring:message code="appointment.specialty" var="appointmentSpecialty" />
                            <spring:message code="appointment.email" var="appointmentEmail" />
                            <spring:message code="appointment.phone" var="appointmentPhone" />
                            <spring:message code="appointment.coverage" var="appointmentCoverage" />
                            <spring:message code="appointment.plan" var="appointmentPlan" />
                            <spring:message code="appointment.duration.label" var="appointmentDurationLabel" />
                            <spring:message code="appointment.duration.hour" var="appointmentDurationHour" />
                            <spring:message code="appointment.duration.hours" var="appointmentDurationHours" />
                            <spring:message code="appointment.duration.minute" var="appointmentDurationMinute" />
                            <spring:message code="appointment.duration.minutes" var="appointmentDurationMinutes" />
                            <spring:message code="viewDetailsButton.title" var="viewDetailsTitle" />
                            <spring:message code="dropdown.new.study" var="requestExamText" />
                            <spring:message code="appointment.create.prescription" var="createPrescriptionText" />
                            <spring:message code="appointment.new.title" var="newTitle" />

                            <c:url value="/appointments" var="backUrl" />


                            <c:set var="appointmentDateFormatted">
                                <paw:dateFormat date="${appointment.appointmentAt}" type="date-long" />
                            </c:set>
                            <c:set var="appointmentTimeFormatted">
                                <paw:dateFormat date="${appointment.appointmentAt}" type="time" />
                            </c:set>

                            <!-- Format duration -->
                            <c:set var="durationFormatted" value="" />
                            <c:if test="${not empty appointment.duration}">
                                <c:choose>
                                    <c:when test="${appointment.duration.hour > 0 and appointment.duration.minute > 0}">
                                        <c:set var="durationFormatted"
                                            value="${appointment.duration.hour} ${appointment.duration.hour != 1 ? appointmentDurationHours : appointmentDurationHour} ${appointment.duration.minute} ${appointment.duration.minute != 1 ? appointmentDurationMinutes : appointmentDurationMinute}" />
                                    </c:when>
                                    <c:when test="${appointment.duration.hour > 0}">
                                        <c:set var="durationFormatted"
                                            value="${appointment.duration.hour} ${appointment.duration.hour != 1 ? appointmentDurationHours : appointmentDurationHour}" />
                                    </c:when>
                                    <c:when test="${appointment.duration.minute > 0}">
                                        <c:set var="durationFormatted"
                                            value="${appointment.duration.minute} ${appointment.duration.minute != 1 ? appointmentDurationMinutes : appointmentDurationMinute}" />
                                    </c:when>
                                </c:choose>
                            </c:if>

                            <sec:authorize access="hasRole('PATIENT')" var="isPatientRole" />
                            <sec:authorize access="hasRole('MEDIC')" var="isMedicRole" />

                            <c:set
                                value="/exams/create/${appointment.patient.id}?appointmentId=${appointment.id}"
                                var="requestExamUrl" />
                            <c:set
                                value="/prescriptions/create/${appointment.patient.id}?appointmentId=${appointment.id}"
                                var="createPrescriptionUrl" />

                            <c:choose>
                                <c:when test="${isMedicRole}">
                                    <paw:appLayout pageTitle="${appointmentDetails}"
                                        pageSubtitle="${appointmentDateFormatted} - ${appointmentTimeFormatted}"
                                        activeNav="appointments" backHref="${backUrl}"
                                        avatarText="${fn:substring(appointment.medic.user.firstName,0,1)}${fn:substring(appointment.medic.user.lastName,0,1)}"
                                        isPatient="${isPatientRole}" dropdownId="appointmentActions"
                                        dropdownMainText="${newTitle}" dropdownItem1Text="${requestExamText}"
                                        dropdownItem1Href="${requestExamUrl}"
                                        dropdownItem1Icon='<svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M19.5 14.25v-2.625a3.375 3.375 0 00-3.375-3.375h-1.5A1.125 1.125 0 0113.5 7.125v-1.5a3.375 3.375 0 00-3.375-3.375H8.25m2.25 0H5.625c-.621 0-1.125.504-1.125 1.125v17.25c0 .621.504 1.125 1.125 1.125h12.75c.621 0 1.125-.504 1.125-1.125V11.25a9 9 0 00-9-9z" /></svg>'
                                        dropdownItem2Text="${createPrescriptionText}"
                                        dropdownItem2Href="${createPrescriptionUrl}"
                                        dropdownItem2Icon='<svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" /></svg>'>

                                        <div class="w-full max-w-4xl mx-auto space-y-6">

                                            <!-- Success Message -->
                                            <c:if test="${not empty successMessageCode}">
                                                <div id="success-alert"
                                                    class="rounded-xl border border-green-300 bg-green-50 text-green-800 px-4 py-3 mb-4 flex items-start gap-2 shadow-sm">
                                                    <p>
                                                        <spring:message code="${successMessageCode}" />
                                                    </p>
                                                </div>
                                                <script>
                                                    window.addEventListener('DOMContentLoaded', () => {
                                                        const el = document.getElementById('success-alert');
                                                        if (!el) return;
                                                        setTimeout(() => {
                                                            el.style.transition = 'opacity .8s ease';
                                                            el.style.opacity = '0';
                                                            setTimeout(() => el.remove(), 800);
                                                        }, 4000); // 4s visible
                                                    });
                                                </script>
                                            </c:if>

                                            <!-- Appointment Info Card -->
                                            <div class="bg-white rounded-xl border border-border shadow-sm p-6">
                                                <div class="flex items-start justify-between mb-4">
                                                    <h2 class="text-xl font-semibold text-ink">${appointmentDetails}
                                                    </h2>
                                                    <div class="flex items-center gap-2 text-sm text-muted">
                                                        <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4"
                                                            fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                            <path stroke-linecap="round" stroke-linejoin="round"
                                                                stroke-width="2"
                                                                d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
                                                        </svg>
                                                        <span>${appointmentDateFormatted} -
                                                            ${appointmentTimeFormatted}</span>
                                                    </div>
                                                </div>

                                                <div class="space-y-4">
                                                    <!-- Reason -->
                                                    <div>
                                                        <label
                                                            class="block text-sm font-medium text-ink mb-1">${appointmentReason}</label>
                                                        <p class="text-sm text-muted break-all">
                                                            <c:out value="${appointment.reason}" />
                                                        </p>
                                                    </div>

                                                    <!-- Duration -->
                                                    <c:if test="${not empty durationFormatted}">
                                                        <div>
                                                            <label
                                                                class="block text-sm font-medium text-ink mb-1">${appointmentDuration}</label>
                                                            <p class="text-sm text-muted">${durationFormatted}
                                                            </p>
                                                        </div>
                                                    </c:if>
                                                </div>
                                            </div>

                                            <!-- Medic and Patient Info -->
                                            <div class="grid grid-cols-1 gap-6">
                                                <c:choose>
                                                    <c:when test="${isPatientRole}">
                                                        <!-- Si es paciente, mostrar solo info del médico -->
                                                        <div
                                                            class="bg-white rounded-xl border border-border shadow-sm p-6">
                                                            <div class="flex items-center justify-between mb-4">
                                                                <div class="flex items-center gap-3">
                                                                    <div
                                                                        class="w-10 h-10 bg-primary/10 rounded-full flex items-center justify-center">
                                                                        <span
                                                                            class="text-primary font-semibold text-sm">
                                                                            ${fn:substring(appointment.medic.user.firstName,0,1)}${fn:substring(appointment.medic.user.lastName,0,1)}
                                                                        </span>
                                                                    </div>
                                                                    <div>
                                                                        <h3 class="font-semibold text-ink">
                                                                            ${appointmentMedic}
                                                                        </h3>
                                                                        <p class="text-sm text-muted">
                                                                            <c:out
                                                                                value="${appointment.medic.user.firstName}" />
                                                                            <c:out
                                                                                value="${appointment.medic.user.lastName}" />
                                                                        </p>
                                                                    </div>
                                                                </div>
                                                                <c:url value="/medics/${appointment.medic.id}"
                                                                    var="medicDetailsUrl" />
                                                                <paw:viewDetailsButton href="${medicDetailsUrl}"
                                                                    text="${viewDetailsTitle}" />
                                                            </div>

                                                            <div class="space-y-3">
                                                                <div>
                                                                    <label
                                                                        class="block text-xs font-medium text-muted uppercase tracking-wide mb-1">${appointmentSpecialty}</label>
                                                                    <p class="text-sm text-ink">
                                                                        ${appointment.medic.specialty}
                                                                    </p>
                                                                </div>
                                                                <div>
                                                                    <label
                                                                        class="block text-xs font-medium text-muted uppercase tracking-wide mb-1">${appointmentEmail}</label>
                                                                    <p class="text-sm text-ink">
                                                                        <c:out
                                                                            value="${appointment.medic.user.email}" />
                                                                    </p>
                                                                </div>
                                                                <div>
                                                                    <label
                                                                        class="block text-xs font-medium text-muted uppercase tracking-wide mb-1">${appointmentPhone}</label>
                                                                    <p class="text-sm text-ink">
                                                                        <c:out
                                                                            value="${appointment.medic.user.mobile}" />
                                                                    </p>
                                                                </div>
                                                            </div>
                                                        </div>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <!-- Si es médico, mostrar solo info del paciente -->
                                                        <div
                                                            class="bg-white rounded-xl border border-border shadow-sm p-6">
                                                            <div class="flex items-center justify-between mb-4">
                                                                <div class="flex items-center gap-3">
                                                                    <div
                                                                        class="w-10 h-10 bg-green-100 rounded-full flex items-center justify-center">
                                                                        <span
                                                                            class="text-green-600 font-semibold text-sm">
                                                                            ${fn:substring(appointment.patient.user.firstName,0,1)}${fn:substring(appointment.patient.user.lastName,0,1)}
                                                                        </span>
                                                                    </div>
                                                                    <div>
                                                                        <h3 class="font-semibold text-ink">
                                                                            ${appointmentPatient}
                                                                        </h3>
                                                                        <p class="text-sm text-muted">
                                                                            <c:out
                                                                                value="${appointment.patient.user.firstName}" />
                                                                            <c:out
                                                                                value="${appointment.patient.user.lastName}" />
                                                                        </p>
                                                                    </div>
                                                                </div>
                                                                <c:url value="/patients/${appointment.patient.id}"
                                                                    var="patientDetailsUrl" />
                                                                <paw:viewDetailsButton href="${patientDetailsUrl}"
                                                                    text="${viewDetailsTitle}" />
                                                            </div>

                                                            <div class="space-y-3">
                                                                <div>
                                                                    <label
                                                                        class="block text-xs font-medium text-muted uppercase tracking-wide mb-1">${appointmentEmail}</label>
                                                                    <p class="text-sm text-ink">
                                                                        <c:out
                                                                            value="${appointment.patient.user.email}" />
                                                                    </p>
                                                                </div>
                                                                <div>
                                                                    <label
                                                                        class="block text-xs font-medium text-muted uppercase tracking-wide mb-1">${appointmentPhone}</label>
                                                                    <p class="text-sm text-ink">
                                                                        <c:out
                                                                            value="${appointment.patient.user.mobile}" />
                                                                    </p>
                                                                </div>
                                                                <div>
                                                                    <label
                                                                        class="block text-xs font-medium text-muted uppercase tracking-wide mb-1">${appointmentCoverage}</label>
                                                                    <p class="text-sm text-ink">
                                                                        ${appointment.patient.coverageName}</p>
                                                                </div>
                                                                <div>
                                                                    <label
                                                                        class="block text-xs font-medium text-muted uppercase tracking-wide mb-1">${appointmentPlan}</label>
                                                                    <p class="text-sm text-ink">
                                                                        ${appointment.patient.coveragePlan}</p>
                                                                </div>
                                                            </div>
                                                        </div>
                                                    </c:otherwise>
                                                </c:choose>
                                            </div>

                                            <!-- Location Info (if available) -->
                                            <c:if test="${not empty appointment.medic.address}">
                                                <div class="bg-white rounded-xl border border-border shadow-sm p-6">
                                                    <div class="flex items-center gap-3 mb-4">
                                                        <svg xmlns="http://www.w3.org/2000/svg"
                                                            class="h-5 w-5 text-primary" fill="none" viewBox="0 0 24 24"
                                                            stroke="currentColor">
                                                            <path stroke-linecap="round" stroke-linejoin="round"
                                                                stroke-width="2"
                                                                d="M17.657 16.657L13.414 20.9a1.998 1.998 0 01-2.827 0l-4.244-4.243a8 8 0 1111.314 0z" />
                                                            <path stroke-linecap="round" stroke-linejoin="round"
                                                                stroke-width="2" d="M15 11a3 3 0 11-6 0 3 3 0 016 0z" />
                                                        </svg>
                                                        <h3 class="font-semibold text-ink">${appointmentLocation}</h3>
                                                    </div>
                                                    <div class="space-y-2">
                                                        <p class="text-sm text-ink">
                                                            <c:out value="${appointment.medic.address}" />
                                                        </p>
                                                        <c:if test="${not empty appointment.medic.city}">
                                                            <p class="text-sm text-muted">
                                                                <c:out value="${appointment.medic.city}" />,
                                                                <c:out value="${appointment.medic.country}" />
                                                            </p>
                                                        </c:if>
                                                    </div>
                                                </div>
                                            </c:if>

                                            <!-- Associated Exams -->
                                            <c:if test="${not empty appointmentExams}">
                                                <div class="bg-white rounded-xl border border-border shadow-sm p-6">
                                                    <div class="flex items-center gap-3 mb-4">
                                                        <svg xmlns="http://www.w3.org/2000/svg"
                                                            class="h-5 w-5 text-primary" fill="none" viewBox="0 0 24 24"
                                                            stroke="currentColor">
                                                            <path stroke-linecap="round" stroke-linejoin="round"
                                                                stroke-width="2"
                                                                d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                                                        </svg>
                                                        <h3 class="font-semibold text-ink">
                                                            <spring:message code="appointment.exams.associated"
                                                                text="Associated Exams" />
                                                        </h3>
                                                    </div>
                                                    <div class="space-y-3">
                                                        <c:forEach var="exam" items="${appointmentExams}">
                                                            <div
                                                                class="flex items-center justify-between p-3 bg-gray-50 rounded-lg border">
                                                                <div class="flex-1">
                                                                    <div class="flex items-center gap-2 mb-1">
                                                                        <span class="text-sm font-medium text-ink">
                                                                            <c:out value="${exam.type}" />
                                                                        </span>
                                                                        <c:if test="${not empty exam.resultResponse}">
                                                                            <span
                                                                                class="inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-green-100 text-green-800">
                                                                                <spring:message
                                                                                    code="exam.status.completed"
                                                                                    text="Completed" />
                                                                            </span>
                                                                        </c:if>
                                                                        <c:if test="${empty exam.resultResponse}">
                                                                            <span
                                                                                class="inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-yellow-100 text-yellow-800">
                                                                                <spring:message
                                                                                    code="exam.status.pending"
                                                                                    text="Pending" />
                                                                            </span>
                                                                        </c:if>
                                                                    </div>
                                                                    <p class="text-xs text-muted">
                                                                        <c:out value="${exam.description}" />
                                                                    </p>
                                                                    <p class="text-xs text-muted mt-1">
                                                                        <spring:message code="exam.created"
                                                                            text="Created" />:
                                                                        <paw:dateFormat date="${exam.createdAt}"
                                                                            type="date-long" />
                                                                    </p>
                                                                </div>
                                                                <div class="ml-3">
                                                                    <c:url value="/exams/${exam.id}" var="examUrl" />
                                                                    <a href="${examUrl}"
                                                                        class="inline-flex items-center px-3 py-1.5 text-xs font-medium text-primary bg-primary/10 rounded-md hover:bg-primary/20 transition-colors">
                                                                        <spring:message code="exam.view.details"
                                                                            text="View Details" />
                                                                    </a>
                                                                </div>
                                                            </div>
                                                        </c:forEach>
                                                    </div>
                                                </div>
                                            </c:if>

                                        </div>
                                    </paw:appLayout>
                                </c:when>
                                <c:otherwise>
                                    <paw:appLayout pageTitle="${appointmentDetails}"
                                        pageSubtitle="${appointmentDateFormatted} - ${appointmentTimeFormatted}"
                                        activeNav="appointments" backHref="${backUrl}"
                                        avatarText="${fn:substring(appointment.medic.user.firstName,0,1)}${fn:substring(appointment.medic.user.lastName,0,1)}"
                                        isPatient="${isPatientRole}">

                                        <div class="w-full max-w-4xl mx-auto space-y-6">

                                            <!-- Success Message -->
                                            <c:if test="${not empty successMessageCode}">
                                                <div id="success-alert"
                                                    class="rounded-xl border border-green-300 bg-green-50 text-green-800 px-4 py-3 mb-4 flex items-start gap-2 shadow-sm">
                                                    <p>
                                                        <spring:message code="${successMessageCode}" />
                                                    </p>
                                                </div>
                                                <script>
                                                    window.addEventListener('DOMContentLoaded', () => {
                                                        const el = document.getElementById('success-alert');
                                                        if (!el) return;
                                                        setTimeout(() => {
                                                            el.style.transition = 'opacity .8s ease';
                                                            el.style.opacity = '0';
                                                            setTimeout(() => el.remove(), 800);
                                                        }, 4000); // 4s visible
                                                    });
                                                </script>
                                            </c:if>

                                            <!-- Appointment Info Card -->
                                            <div class="bg-white rounded-xl border border-border shadow-sm p-6">
                                                <div class="flex items-start justify-between mb-4">
                                                    <h2 class="text-xl font-semibold text-ink">${appointmentDetails}
                                                    </h2>
                                                    <div class="flex items-center gap-2 text-sm text-muted">
                                                        <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4"
                                                            fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                            <path stroke-linecap="round" stroke-linejoin="round"
                                                                stroke-width="2"
                                                                d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
                                                        </svg>
                                                        <span>${appointmentDateFormatted} -
                                                            ${appointmentTimeFormatted}</span>
                                                    </div>
                                                </div>

                                                <div class="space-y-4">
                                                    <!-- Reason -->
                                                    <div>
                                                        <label
                                                            class="block text-sm font-medium text-ink mb-1">${appointmentReason}</label>
                                                        <p class="text-sm text-muted break-all">
                                                            <c:out value="${appointment.reason}" />
                                                        </p>
                                                    </div>

                                                    <!-- Duration -->
                                                    <c:if test="${not empty durationFormatted}">
                                                        <div>
                                                            <label
                                                                class="block text-sm font-medium text-ink mb-1">${appointmentDuration}</label>
                                                            <p class="text-sm text-muted">${durationFormatted}
                                                            </p>
                                                        </div>
                                                    </c:if>
                                                </div>
                                            </div>

                                            <!-- Medic and Patient Info -->
                                            <div class="grid grid-cols-1 gap-6">
                                                <c:choose>
                                                    <c:when test="${isPatientRole}">
                                                        <!-- Si es paciente, mostrar solo info del médico -->
                                                        <div
                                                            class="bg-white rounded-xl border border-border shadow-sm p-6">
                                                            <div class="flex items-center justify-between mb-4">
                                                                <div class="flex items-center gap-3">
                                                                    <div
                                                                        class="w-10 h-10 bg-primary/10 rounded-full flex items-center justify-center">
                                                                        <span
                                                                            class="text-primary font-semibold text-sm">
                                                                            ${fn:substring(appointment.medic.user.firstName,0,1)}${fn:substring(appointment.medic.user.lastName,0,1)}
                                                                        </span>
                                                                    </div>
                                                                    <div>
                                                                        <h3 class="font-semibold text-ink">
                                                                            ${appointmentMedic}
                                                                        </h3>
                                                                        <p class="text-sm text-muted">
                                                                            <c:out
                                                                                value="${appointment.medic.user.firstName}" />
                                                                            <c:out
                                                                                value="${appointment.medic.user.lastName}" />
                                                                        </p>
                                                                    </div>
                                                                </div>
                                                                <c:url value="/medics/${appointment.medic.id}"
                                                                    var="medicDetailsUrl" />
                                                                <paw:viewDetailsButton href="${medicDetailsUrl}"
                                                                    text="${viewDetailsTitle}" />
                                                            </div>

                                                            <div class="space-y-3">
                                                                <div>
                                                                    <label
                                                                        class="block text-xs font-medium text-muted uppercase tracking-wide mb-1">${appointmentSpecialty}</label>
                                                                    <p class="text-sm text-ink">
                                                                        ${appointment.medic.specialty}
                                                                    </p>
                                                                </div>
                                                                <div>
                                                                    <label
                                                                        class="block text-xs font-medium text-muted uppercase tracking-wide mb-1">${appointmentEmail}</label>
                                                                    <p class="text-sm text-ink">
                                                                        <c:out
                                                                            value="${appointment.medic.user.email}" />
                                                                    </p>
                                                                </div>
                                                                <div>
                                                                    <label
                                                                        class="block text-xs font-medium text-muted uppercase tracking-wide mb-1">${appointmentPhone}</label>
                                                                    <p class="text-sm text-ink">
                                                                        <c:out
                                                                            value="${appointment.medic.user.mobile}" />
                                                                    </p>
                                                                </div>
                                                            </div>
                                                        </div>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <!-- Si es médico, mostrar solo info del paciente -->
                                                        <div
                                                            class="bg-white rounded-xl border border-border shadow-sm p-6">
                                                            <div class="flex items-center justify-between mb-4">
                                                                <div class="flex items-center gap-3">
                                                                    <div
                                                                        class="w-10 h-10 bg-green-100 rounded-full flex items-center justify-center">
                                                                        <span
                                                                            class="text-green-600 font-semibold text-sm">
                                                                            ${fn:substring(appointment.patient.user.firstName,0,1)}${fn:substring(appointment.patient.user.lastName,0,1)}
                                                                        </span>
                                                                    </div>
                                                                    <div>
                                                                        <h3 class="font-semibold text-ink">
                                                                            ${appointmentPatient}
                                                                        </h3>
                                                                        <p class="text-sm text-muted">
                                                                            <c:out
                                                                                value="${appointment.patient.user.firstName}" />
                                                                            <c:out
                                                                                value="${appointment.patient.user.lastName}" />
                                                                        </p>
                                                                    </div>
                                                                </div>
                                                                <c:url value="/patients/${appointment.patient.id}"
                                                                    var="patientDetailsUrl" />
                                                                <paw:viewDetailsButton href="${patientDetailsUrl}"
                                                                    text="${viewDetailsTitle}" />
                                                            </div>

                                                            <div class="space-y-3">
                                                                <div>
                                                                    <label
                                                                        class="block text-xs font-medium text-muted uppercase tracking-wide mb-1">${appointmentEmail}</label>
                                                                    <p class="text-sm text-ink">
                                                                        <c:out
                                                                            value="${appointment.patient.user.email}" />
                                                                    </p>
                                                                </div>
                                                                <div>
                                                                    <label
                                                                        class="block text-xs font-medium text-muted uppercase tracking-wide mb-1">${appointmentPhone}</label>
                                                                    <p class="text-sm text-ink">
                                                                        <c:out
                                                                            value="${appointment.patient.user.mobile}" />
                                                                    </p>
                                                                </div>
                                                                <div>
                                                                    <label
                                                                        class="block text-xs font-medium text-muted uppercase tracking-wide mb-1">${appointmentCoverage}</label>
                                                                    <p class="text-sm text-ink">
                                                                        ${appointment.patient.coverageName}</p>
                                                                </div>
                                                                <div>
                                                                    <label
                                                                        class="block text-xs font-medium text-muted uppercase tracking-wide mb-1">${appointmentPlan}</label>
                                                                    <p class="text-sm text-ink">
                                                                        ${appointment.patient.coveragePlan}</p>
                                                                </div>
                                                            </div>
                                                        </div>
                                                    </c:otherwise>
                                                </c:choose>
                                            </div>

                                            <!-- Location Info (if available) -->
                                            <c:if test="${not empty appointment.medic.address}">
                                                <div class="bg-white rounded-xl border border-border shadow-sm p-6">
                                                    <div class="flex items-center gap-3 mb-4">
                                                        <svg xmlns="http://www.w3.org/2000/svg"
                                                            class="h-5 w-5 text-primary" fill="none" viewBox="0 0 24 24"
                                                            stroke="currentColor">
                                                            <path stroke-linecap="round" stroke-linejoin="round"
                                                                stroke-width="2"
                                                                d="M17.657 16.657L13.414 20.9a1.998 1.998 0 01-2.827 0l-4.244-4.243a8 8 0 1111.314 0z" />
                                                            <path stroke-linecap="round" stroke-linejoin="round"
                                                                stroke-width="2" d="M15 11a3 3 0 11-6 0 3 3 0 016 0z" />
                                                        </svg>
                                                        <h3 class="font-semibold text-ink">${appointmentLocation}</h3>
                                                    </div>
                                                    <div class="space-y-2">
                                                        <p class="text-sm text-ink">
                                                            <c:out value="${appointment.medic.address}" />
                                                        </p>
                                                        <c:if test="${not empty appointment.medic.city}">
                                                            <p class="text-sm text-muted">
                                                                <c:out value="${appointment.medic.city}" />,
                                                                <c:out value="${appointment.medic.country}" />
                                                            </p>
                                                        </c:if>
                                                    </div>
                                                </div>
                                            </c:if>

                                            <!-- Associated Exams -->
                                            <c:if test="${not empty appointmentExams}">
                                                <div class="bg-white rounded-xl border border-border shadow-sm p-6">
                                                    <div class="flex items-center gap-3 mb-4">
                                                        <svg xmlns="http://www.w3.org/2000/svg"
                                                            class="h-5 w-5 text-primary" fill="none" viewBox="0 0 24 24"
                                                            stroke="currentColor">
                                                            <path stroke-linecap="round" stroke-linejoin="round"
                                                                stroke-width="2"
                                                                d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                                                        </svg>
                                                        <h3 class="font-semibold text-ink">
                                                            <spring:message code="appointment.exams.associated"
                                                                text="Associated Exams" />
                                                        </h3>
                                                    </div>
                                                    <div class="space-y-3">
                                                        <c:forEach var="exam" items="${appointmentExams}">
                                                            <div
                                                                class="flex items-center justify-between p-3 bg-gray-50 rounded-lg border">
                                                                <div class="flex-1">
                                                                    <div class="flex items-center gap-2 mb-1">
                                                                        <span class="text-sm font-medium text-ink">
                                                                            <c:out value="${exam.type}" />
                                                                        </span>
                                                                        <c:if test="${not empty exam.resultResponse}">
                                                                            <span
                                                                                class="inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-green-100 text-green-800">
                                                                                <spring:message
                                                                                    code="exam.status.completed"
                                                                                    text="Completed" />
                                                                            </span>
                                                                        </c:if>
                                                                        <c:if test="${empty exam.resultResponse}">
                                                                            <span
                                                                                class="inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-yellow-100 text-yellow-800">
                                                                                <spring:message
                                                                                    code="exam.status.pending"
                                                                                    text="Pending" />
                                                                            </span>
                                                                        </c:if>
                                                                    </div>
                                                                    <p class="text-xs text-muted">
                                                                        <c:out value="${exam.description}" />
                                                                    </p>
                                                                    <p class="text-xs text-muted mt-1">
                                                                        <spring:message code="exam.created"
                                                                            text="Created" />:
                                                                        <paw:dateFormat date="${exam.createdAt}"
                                                                            type="date-long" />
                                                                    </p>
                                                                </div>
                                                                <div class="ml-3">
                                                                    <c:url value="/exams/${exam.id}" var="examUrl" />
                                                                    <a href="${examUrl}"
                                                                        class="inline-flex items-center px-3 py-1.5 text-xs font-medium text-primary bg-primary/10 rounded-md hover:bg-primary/20 transition-colors">
                                                                        <spring:message code="exam.view.details"
                                                                            text="View Details" />
                                                                    </a>
                                                                </div>
                                                            </div>
                                                        </c:forEach>
                                                    </div>
                                                </div>
                                            </c:if>

                                        </div>
                                    </paw:appLayout>
                                </c:otherwise>
                            </c:choose>