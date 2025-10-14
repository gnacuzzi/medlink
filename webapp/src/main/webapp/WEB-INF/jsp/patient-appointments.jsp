<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
    <%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
        <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
            <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
                <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
                    <%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
                    <%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

                        <spring:message code="appointment.patient.appointments" var="patientAppointments" />
                        <spring:message code="appointment.patient.appointments.description"
                            var="patientAppointmentsDesc" />
                        <spring:message code="appointment.patient.past.appointments" var="patientPastAppointments" />
                        <spring:message code="appointment.patient.past.appointments.description"
                            var="patientPastAppointmentsDesc" />
                        <spring:message code="appointment.upcoming" var="upcomingAppointments" />
                        <spring:message code="appointment.past" var="pastAppointments" />
                        <spring:message code="appointment.view.upcoming" var="viewUpcoming" />
                        <spring:message code="appointment.view.past" var="viewPast" />
                        <spring:message code="appointment.medic" var="appointmentMedic" />
                        <spring:message code="appointment.reason" var="appointmentReason" />
                        <spring:message code="appointment.date" var="appointmentDate" />
                        <spring:message code="appointment.time" var="appointmentTime" />
                        <spring:message code="appointment.view" var="appointmentView" />
                        <spring:message code="appointment.noappointments" var="noAppointments" />
                        <spring:message code="appointment.noappointments.description" var="noAppointmentsDesc" />
                        <spring:message code="appointment.cancel" var="appointmentCancel" />
                        <spring:message code="appointment.cancel.confirm" var="appointmentCancelConfirm" />
                        <spring:message code="appointment.create.new" var="createNewAppointment" />
                        <spring:message code="appointment.duration.label" var="appointmentDurationLabel" />
                        <spring:message code="appointment.duration.hour" var="appointmentDurationHour" />
                        <spring:message code="appointment.duration.hours" var="appointmentDurationHours" />
                        <spring:message code="appointment.duration.minute" var="appointmentDurationMinute" />
                        <spring:message code="appointment.duration.minutes" var="appointmentDurationMinutes" />
                        <spring:message code="appointments.empty.title" var="appointmentsEmptyTitle" />
                        <spring:message code="appointments.empty.description" var="appointmentsEmptyDescription" />
                        <spring:message code="appointments.empty.cta" var="appointmentsEmptyCTA" />

                        <c:url value="/" var="backUrl" />

                        <!-- Dynamic title and description based on isPast -->
                        <c:set var="pageTitle" value="${isPast ? patientPastAppointments : patientAppointments}" />
                        <c:set var="pageDesc" value="${isPast ? patientPastAppointmentsDesc : patientAppointmentsDesc}" />

                        <sec:authorize access="hasRole('PATIENT')" var="isPatientRole"/>
                        <paw:appLayout pageTitle="${pageTitle}" pageSubtitle="${pageDesc}"
                            activeNav="${activeNav}" ractionHref="/appointments/create"
                            ractionText="${createNewAppointment}" isPatient="${isPatientRole}">

                            <div class="w-full max-w-6xl mx-auto space-y-6">

                                <!-- Toggle buttons for Upcoming/Past -->
                                <div class="flex items-center justify-center mb-6">
                                    <div class="inline-flex rounded-lg border border-border bg-white p-1">
                                        <c:url value="/appointments" var="upcomingUrl">
                                            <c:param name="past" value="false" />
                                        </c:url>
                                        <c:url value="/appointments" var="pastUrl">
                                            <c:param name="past" value="true" />
                                        </c:url>
                                        
                                        <a href="${upcomingUrl}" 
                                           class="inline-flex items-center px-4 py-2 text-sm font-medium rounded-md transition-colors min-w-40 justify-center
                                                  ${!isPast ? 'bg-primary text-white' : 'text-muted hover:text-ink hover:bg-soft'}">
                                            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4 mr-2" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="lucide lucide-clipboard-clock-icon lucide-clipboard-clock"><path d="M16 14v2.2l1.6 1"/><path d="M16 4h2a2 2 0 0 1 2 2v.832"/><path d="M8 4H6a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h2"/><circle cx="16" cy="16" r="6"/><rect x="8" y="2" width="8" height="4" rx="1"/></svg>
                                            ${upcomingAppointments}
                                        </a>
                                        
                                        <a href="${pastUrl}"
                                           class="inline-flex items-center px-4 py-2 text-sm font-medium rounded-md transition-colors min-w-40 justify-center
                                                  ${isPast ? 'bg-primary text-white' : 'text-muted hover:text-ink hover:bg-soft'}">
                                            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4 mr-2" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="lucide lucide-clipboard-check-icon lucide-clipboard-check"><rect width="8" height="4" x="8" y="2" rx="1" ry="1"/><path d="M16 4h2a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h2"/><path d="m9 14 2 2 4-4"/></svg>
                                            ${pastAppointments}
                                        </a>
                                    </div>
                                </div>

                                <!-- Appointments List -->
                                <div class="space-y-4">
                                    <c:forEach items="${appointments}" var="appointment">
                                        <c:url value="/appointments/${appointment.id}" var="appointmentUrl" />

                                        <paw:completeAppointmentCard
                                            appointment="${appointment}"
                                            isPatient="${isPatientRole}"
                                            viewUrl="${appointmentUrl}" />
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
                                            <h3 class="text-lg font-semibold text-ink mb-2">${appointmentsEmptyTitle}</h3>
                                            <p class="text-muted mb-6">${appointmentsEmptyDescription}</p>
                                            <c:url value="/appointments/create" var="createAppointmentUrl" />
                                            <a href="${createAppointmentUrl}" class="inline-flex items-center gap-2 font-medium px-6 py-3 text-base rounded-full bg-primary text-white shadow-lg hover:bg-primaryLight active:bg-primaryDark focus:outline-none focus-visible:ring-4 focus-visible:ring-primary/30 transition-all duration-200">
                                                <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
                                                </svg>
                                                ${appointmentsEmptyCTA}
                                            </a>
                                        </div>
                                    </c:if>
                                </div>

                                <!-- Pagination -->
                                <c:if test="${not empty paginatedResult}">
                                    <c:url value="/appointments" var="appointmentsBaseUrl">
                                        <c:param name="past" value="${isPast}" />
                                    </c:url>
                                    <paw:pagination paginatedResult="${paginatedResult}" baseUrl="${appointmentsBaseUrl}" />
                                </c:if>

                            </div>
                        </paw:appLayout>

                        <paw:cancelAppointmentModal 
                            cancelConfirm="${appointmentCancelConfirm}"
                            cancelButton="${appointmentCancel}" />