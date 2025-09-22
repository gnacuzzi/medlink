<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
    <%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
        <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
            <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
                <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
                    <%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

                        <spring:message code="appointment.patient.appointments" var="patientAppointments" />
                        <spring:message code="appointment.patient.appointments.description"
                            var="patientAppointmentsDesc" />
                        <spring:message code="appointment.medic" var="appointmentMedic" />
                        <spring:message code="appointment.reason" var="appointmentReason" />
                        <spring:message code="appointment.date" var="appointmentDate" />
                        <spring:message code="appointment.time" var="appointmentTime" />
                        <spring:message code="appointment.view" var="appointmentView" />
                        <spring:message code="appointment.noappointments" var="noAppointments" />
                        <spring:message code="appointment.noappointments.description" var="noAppointmentsDesc" />
                        <spring:message code="appointment.create.new" var="createNewAppointment" />
                        <spring:message code="appointment.duration.label" var="appointmentDurationLabel" />
                        <spring:message code="appointment.duration.hour" var="appointmentDurationHour" />
                        <spring:message code="appointment.duration.hours" var="appointmentDurationHours" />
                        <spring:message code="appointment.duration.minute" var="appointmentDurationMinute" />
                        <spring:message code="appointment.duration.minutes" var="appointmentDurationMinutes" />

                        <c:url value="/" var="backUrl" />

                        <paw:appLayout pageTitle="${patientAppointments}" pageSubtitle="${patientAppointmentsDesc}"
                            activeNav="appointments" backHref="${backUrl}"
                            ractionHref="${pageContext.request.contextPath}/medics"
                            ractionText="${createNewAppointment}" isPatient="true">

                            <div class="w-full max-w-6xl mx-auto space-y-6">

                                <!-- Appointments List -->
                                <div class="space-y-4">
                                    <c:forEach items="${appointments}" var="appointment">
                                        <c:url value="/appointments/${appointment.id}" var="appointmentUrl" />

                                        <c:set var="appointmentDateFormatted"
                                            value="${appointment.appointmentAt.dayOfMonth}/${appointment.appointmentAt.monthValue}/${appointment.appointmentAt.year}" />
                                        <c:set var="appointmentTimeFormatted"
                                            value="${appointment.appointmentAt.hour}:${appointment.appointmentAt.minute < 10 ? '0' : ''}${appointment.appointmentAt.minute}" />
                                        <c:set var="reasonShort"
                                            value="${fn:length(appointment.reason) > 100 ? fn:substring(appointment.reason, 0, 100).concat('...') : appointment.reason}" />

                                        <!-- Format duration -->
                                        <c:set var="durationFormatted" value="" />
                                        <c:if test="${not empty appointment.duration}">
                                            <c:choose>
                                                <c:when
                                                    test="${appointment.duration.hour > 0 and appointment.duration.minute > 0}">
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

                                        <div
                                            class="bg-white rounded-xl border border-border shadow-sm hover:shadow-md transition-shadow duration-200">
                                            <div class="p-6">
                                                <div class="flex items-start justify-between mb-4">
                                                    <div class="flex items-center gap-4">
                                                        <!-- Medic Avatar -->
                                                        <div
                                                            class="w-12 h-12 bg-blue-100 rounded-full flex items-center justify-center">
                                                            <span class="text-blue-600 font-semibold text-lg">
                                                                ${fn:substring(appointment.medic.user.firstName,0,1)}${fn:substring(appointment.medic.user.lastName,0,1)}
                                                            </span>
                                                        </div>

                                                        <!-- Medic Info -->
                                                        <div>
                                                            <h3 class="font-semibold text-ink text-lg">
                                                                Dr. ${appointment.medic.user.firstName}
                                                                ${appointment.medic.user.lastName}
                                                            </h3>
                                                            <p class="text-sm text-muted">${appointment.medic.specialty}
                                                            </p>
                                                            <p class="text-xs text-muted">
                                                                ${appointment.medic.user.email}</p>
                                                        </div>
                                                    </div>

                                                    <!-- Date and Time -->
                                                    <div class="text-right">
                                                        <div class="flex items-center gap-2 text-sm text-muted mb-1">
                                                            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4"
                                                                fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                                <path stroke-linecap="round" stroke-linejoin="round"
                                                                    stroke-width="2"
                                                                    d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
                                                            </svg>
                                                            <span>${appointmentDateFormatted}</span>
                                                        </div>
                                                        <div class="flex items-center gap-2 text-sm text-muted mb-1">
                                                            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4"
                                                                fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                                <path stroke-linecap="round" stroke-linejoin="round"
                                                                    stroke-width="2"
                                                                    d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
                                                            </svg>
                                                            <span>${appointmentTimeFormatted}</span>
                                                        </div>
                                                        <c:if test="${not empty durationFormatted}">
                                                            <div class="flex items-center gap-2 text-xs text-muted">
                                                                <svg xmlns="http://www.w3.org/2000/svg" class="h-3 w-3"
                                                                    fill="none" viewBox="0 0 24 24"
                                                                    stroke="currentColor">
                                                                    <path stroke-linecap="round" stroke-linejoin="round"
                                                                        stroke-width="2"
                                                                        d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
                                                                </svg>
                                                                <span>${durationFormatted}</span>
                                                            </div>
                                                        </c:if>
                                                    </div>
                                                </div>

                                                <!-- Reason -->
                                                <div class="mb-4">
                                                    <label
                                                        class="block text-sm font-medium text-ink mb-2">${appointmentReason}</label>
                                                    <p class="text-sm text-muted bg-soft rounded-lg p-3">${reasonShort}
                                                    </p>
                                                </div>


                                                <!-- Actions -->
                                                <div class="flex items-center justify-between">
                                                    <div class="flex items-center gap-4 text-sm text-muted">
                                                        <div class="flex items-center gap-1">
                                                            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4"
                                                                fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                                <path stroke-linecap="round" stroke-linejoin="round"
                                                                    stroke-width="2"
                                                                    d="M3 5a2 2 0 012-2h3.28a1 1 0 01.948.684l1.498 4.493a1 1 0 01-.502 1.21l-2.257 1.13a11.042 11.042 0 005.516 5.516l1.13-2.257a1 1 0 011.21-.502l4.493 1.498a1 1 0 01.684.949V19a2 2 0 01-2 2h-1C9.716 21 3 14.284 3 6V5z" />
                                                            </svg>
                                                            <span>${appointment.medic.user.mobile}</span>
                                                        </div>
                                                        <c:if test="${not empty appointment.medic.address}">
                                                            <div class="flex items-center gap-1">
                                                                <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4"
                                                                    fill="none" viewBox="0 0 24 24"
                                                                    stroke="currentColor">
                                                                    <path stroke-linecap="round" stroke-linejoin="round"
                                                                        stroke-width="2"
                                                                        d="M17.657 16.657L13.414 20.9a1.998 1.998 0 01-2.827 0l-4.244-4.243a8 8 0 1111.314 0z" />
                                                                    <path stroke-linecap="round" stroke-linejoin="round"
                                                                        stroke-width="2"
                                                                        d="M15 11a3 3 0 11-6 0 3 3 0 016 0z" />
                                                                </svg>
                                                                <span>${appointment.medic.city},
                                                                    ${appointment.medic.country}</span>
                                                            </div>
                                                        </c:if>
                                                    </div>

                                                    <div class="flex gap-2">
                                                        <a href="${appointmentUrl}"
                                                            class="inline-flex items-center gap-2 px-4 py-2 bg-primary text-white text-sm font-medium rounded-lg
                                      hover:bg-primaryH focus:outline-none focus:ring-4 focus:ring-primary/20 transition-colors">
                                                            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4"
                                                                fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                                <path stroke-linecap="round" stroke-linejoin="round"
                                                                    stroke-width="2"
                                                                    d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                                                                <path stroke-linecap="round" stroke-linejoin="round"
                                                                    stroke-width="2"
                                                                    d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
                                                            </svg>
                                                            ${appointmentView}
                                                        </a>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                    </c:forEach>

                                    <!-- Empty State -->
                                    <c:if test="${empty appointments}">
                                        <div class="text-center py-12">
                                            <div
                                                class="w-24 h-24 mx-auto mb-6 bg-soft rounded-full flex items-center justify-center">
                                                <svg xmlns="http://www.w3.org/2000/svg" class="h-12 w-12 text-muted"
                                                    fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                    <path stroke-linecap="round" stroke-linejoin="round"
                                                        stroke-width="1.5"
                                                        d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
                                                </svg>
                                            </div>
                                            <h3 class="text-lg font-semibold text-ink mb-2">${noAppointments}</h3>
                                            <p class="text-muted mb-6">${noAppointmentsDesc}</p>
                                            <a href="${backUrl}"
                                                class="inline-flex items-center gap-2 px-6 py-3 bg-primary text-white font-medium rounded-xl
                              hover:bg-primaryH focus:outline-none focus:ring-4 focus:ring-primary/20 transition-colors">
                                                <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none"
                                                    viewBox="0 0 24 24" stroke="currentColor">
                                                    <path stroke-linecap="round" stroke-linejoin="round"
                                                        stroke-width="2" d="M12 6v6m0 0v6m0-6h6m-6 0H6" />
                                                </svg>
                                                Go to Dashboard
                                            </a>
                                        </div>
                                    </c:if>
                                </div>

                                <!-- Pagination -->
                                <c:if test="${not empty paginatedResult}">
                                    <paw:pagination paginatedResult="${paginatedResult}" baseUrl="/appointments" />
                                </c:if>

                            </div>
                        </paw:appLayout>