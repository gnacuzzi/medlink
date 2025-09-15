<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
    <%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
        <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
            <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
                <%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
                    <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
                        <%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

                            <spring:message code="appointment.create" var="createAppointment" />
                            <spring:message code="appointment.medic" var="appointmentMedic" />
                            <spring:message code="appointment.patient" var="appointmentPatient" />
                            <spring:message code="appointment.reason" var="appointmentReason" />
                            <spring:message code="appointment.date" var="appointmentDate" />
                            <spring:message code="appointment.time" var="appointmentTime" />
                            <spring:message code="appointment.create.submit" var="createSubmit" />
                            <spring:message code="appointment.create.cancel" var="createCancel" />

                            <c:url value="/" var="backUrl" />

                            <paw:appLayout pageTitle="${createAppointment}"
                                pageSubtitle="Schedule a new medical appointment" activeNav="appointments"
                                backHref="${backUrl}" isPatient="${isPatient}">

                                <div class="w-full max-w-4xl mx-auto">

                                    <!-- Error Message -->
                                    <c:if test="${not empty error}">
                                        <div
                                            class="bg-red-50 border border-red-200 rounded-xl p-4 flex items-start gap-3 mb-6">
                                            <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-red-500 mt-0.5"
                                                fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                                    d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                                            </svg>
                                            <p class="text-red-700 text-sm">${error}</p>
                                        </div>
                                    </c:if>

                                    <!-- Medic and Patient Info (Read-only) -->
                                    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-6">
                                        <!-- Medic Info -->
                                        <div class="bg-blue-50 rounded-xl border border-blue-200 p-6">
                                            <div class="flex items-center gap-3 mb-4">
                                                <div
                                                    class="w-10 h-10 bg-blue-100 rounded-full flex items-center justify-center">
                                                    <span class="text-blue-600 font-semibold text-sm">
                                                        ${fn:substring(medic.user.firstName,0,1)}${fn:substring(medic.user.lastName,0,1)}
                                                    </span>
                                                </div>
                                                <div>
                                                    <h3 class="font-semibold text-blue-900">${appointmentMedic}</h3>
                                                    <p class="text-sm text-blue-700">${medic.user.firstName}
                                                        ${medic.user.lastName}</p>
                                                </div>
                                            </div>
                                            <div class="space-y-2">
                                                <div>
                                                    <label
                                                        class="block text-xs font-medium text-blue-600 uppercase tracking-wide mb-1">Specialty</label>
                                                    <p class="text-sm text-blue-800">${medic.specialty}</p>
                                                </div>
                                                <div>
                                                    <label
                                                        class="block text-xs font-medium text-blue-600 uppercase tracking-wide mb-1">Email</label>
                                                    <p class="text-sm text-blue-800">${medic.user.email}</p>
                                                </div>
                                            </div>
                                        </div>

                                        <!-- Patient Info -->
                                        <div class="bg-green-50 rounded-xl border border-green-200 p-6">
                                            <div class="flex items-center gap-3 mb-4">
                                                <div
                                                    class="w-10 h-10 bg-green-100 rounded-full flex items-center justify-center">
                                                    <span class="text-green-600 font-semibold text-sm">
                                                        ${fn:substring(patient.user.firstName,0,1)}${fn:substring(patient.user.lastName,0,1)}
                                                    </span>
                                                </div>
                                                <div>
                                                    <h3 class="font-semibold text-green-900">${appointmentPatient}</h3>
                                                    <p class="text-sm text-green-700">${patient.user.firstName}
                                                        ${patient.user.lastName}</p>
                                                </div>
                                            </div>
                                            <div class="space-y-2">
                                                <div>
                                                    <label
                                                        class="block text-xs font-medium text-green-600 uppercase tracking-wide mb-1">Email</label>
                                                    <p class="text-sm text-green-800">${patient.user.email}</p>
                                                </div>
                                                <div>
                                                    <label
                                                        class="block text-xs font-medium text-green-600 uppercase tracking-wide mb-1">Coverage</label>
                                                    <p class="text-sm text-green-800">${patient.coverageName}</p>
                                                </div>
                                            </div>
                                        </div>
                                    </div>

                                    <!-- Appointment Form -->
                                    <form:form modelAttribute="appointmentForm" method="post"
                                        action="${pageContext.request.contextPath}/appointments/create/${otherRoleId}"
                                        class="space-y-6">
                                        <div class="bg-white rounded-xl border border-border shadow-sm p-6">
                                            <h3 class="text-lg font-semibold text-ink mb-6">Appointment Details</h3>

                                            <div class="space-y-6">
                                                <!-- Date and Time -->
                                                <div>
                                                    <label for="appointmentAt"
                                                        class="block text-sm font-medium text-ink mb-2">
                                                        ${appointmentDate} & ${appointmentTime} <span
                                                            class="text-red-500">*</span>
                                                    </label>
                                                    <c:set var="appointmentAtError"
                                                        value="${not empty errors.getFieldError('appointmentAt')}" />
                                                    <form:input type="datetime-local" path="appointmentAt"
                                                        id="appointmentAt" class="w-full bg-soft border border-border rounded-xl px-4 py-3 text-sm
                                      focus:outline-none focus:border-primary focus:ring-4 focus:ring-primary/20
                                      ${appointmentAtError ? 'border-red-300' : ''}" required="true" />
                                                    <form:errors path="appointmentAt"
                                                        cssClass="text-red-500 text-xs mt-1 block" />
                                                </div>

                                                <!-- Reason -->
                                                <div>
                                                    <label for="reason" class="block text-sm font-medium text-ink mb-2">
                                                        ${appointmentReason} <span class="text-red-500">*</span>
                                                    </label>
                                                    <c:set var="reasonError"
                                                        value="${not empty errors.getFieldError('reason')}" />
                                                    <form:textarea path="reason" id="reason" rows="4"
                                                        placeholder="Please describe the reason for this appointment..."
                                                        class="w-full bg-soft border border-border rounded-xl px-4 py-3 text-sm
                                         focus:outline-none focus:border-primary focus:ring-4 focus:ring-primary/20
                                         ${reasonError ? 'border-red-300' : ''}" required="true" />
                                                    <form:errors path="reason"
                                                        cssClass="text-red-500 text-xs mt-1 block" />
                                                </div>

                                                <!-- Hidden fields -->
                                                <form:hidden path="medicId" />
                                                <form:hidden path="patientId" />
                                            </div>
                                        </div>

                                        <!-- Form Actions -->
                                        <div class="flex flex-col sm:flex-row gap-3 justify-end">
                                            <a href="${backUrl}" class="px-6 py-3 border border-border rounded-xl text-sm font-medium text-ink
                          hover:bg-soft focus:outline-none focus:ring-4 focus:ring-primary/20 transition-colors">
                                                ${createCancel}
                                            </a>
                                            <button type="submit"
                                                class="px-6 py-3 bg-primary text-white rounded-xl text-sm font-medium
                               hover:bg-primaryH focus:outline-none focus:ring-4 focus:ring-primary/20 transition-colors">
                                                ${createSubmit}
                                            </button>
                                        </div>
                                    </form:form>

                                </div>

                            </paw:appLayout>