<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

<%@ attribute name="appointment" required="true" type="ar.edu.itba.paw.model.Appointment" %>
<%@ attribute name="isPatient" required="true" type="java.lang.Boolean" %>
<%@ attribute name="viewUrl" required="true" %>

<spring:message code="appointment.reason" var="appointmentReason" />
<spring:message code="appointment.view" var="appointmentView" />
<spring:message code="appointment.cancel" var="appointmentCancel" />
<spring:message code="appointment.cancel.confirm" var="appointmentCancelConfirm" />
<spring:message code="appointment.doctor.title" var="doctorTitle" />
<spring:message code="appointment.location.separator" var="locationSeparator" />
<spring:message code="appointment.duration.hour" var="appointmentDurationHour" />
<spring:message code="appointment.duration.hours" var="appointmentDurationHours" />
<spring:message code="appointment.duration.minute" var="appointmentDurationMinute" />
<spring:message code="appointment.duration.minutes" var="appointmentDurationMinutes" />

<c:set var="monthValue" value="${appointment.appointmentAt.monthValue}" />
<c:set var="monthFormatted" value="${monthValue < 10 ? '0'.concat(monthValue) : monthValue}" />
<spring:message code="month.${monthFormatted}" var="monthName" />
<c:set var="appointmentDateFormatted" value="${appointment.appointmentAt.dayOfMonth} de ${monthName} del ${appointment.appointmentAt.year}" />

<c:set var="appointmentTimeFormatted"
    value="${appointment.appointmentAt.hour}:${appointment.appointmentAt.minute < 10 ? '0' : ''}${appointment.appointmentAt.minute} hs" />
<c:set var="reasonShort"
    value="${fn:length(appointment.reason) > 100 ? fn:substring(appointment.reason, 0, 100).concat('...') : appointment.reason}" />

<!-- Check if appointment is in the future using JavaScript -->
<c:set var="appointmentTimestamp" value="${appointment.appointmentAt}" />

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

<!-- Set person info based on user type -->
<c:choose>
    <c:when test="${isPatient}">
        <!-- Patient view: show medic info -->
        <c:set var="personFirstName" value="${appointment.medic.user.firstName}" />
        <c:set var="personLastName" value="${appointment.medic.user.lastName}" />
        <c:set var="personEmail" value="${appointment.medic.user.email}" />
        <c:set var="personMobile" value="${appointment.medic.user.mobile}" />
        <c:set var="personSpecialty" value="${appointment.medic.specialty}" />
        <c:set var="personCity" value="${appointment.medic.city}" />
        <c:set var="personCountry" value="${appointment.medic.country}" />
        <c:set var="personAddress" value="${appointment.medic.address}" />
        <c:set var="avatarBgColor" value="bg-blue-100" />
        <c:set var="avatarTextColor" value="text-blue-600" />
        <c:set var="personTitle" value="${doctorTitle}" />
    </c:when>
    <c:otherwise>
        <!-- Medic view: show patient info -->
        <c:set var="personFirstName" value="${appointment.patient.user.firstName}" />
        <c:set var="personLastName" value="${appointment.patient.user.lastName}" />
        <c:set var="personEmail" value="${appointment.patient.user.email}" />
        <c:set var="personMobile" value="${appointment.patient.user.mobile}" />
        <c:set var="personSpecialty" value="${appointment.patient.coverageName}" />
        <c:set var="personCity" value="" />
        <c:set var="personCountry" value="" />
        <c:set var="personAddress" value="" />
        <c:set var="avatarBgColor" value="bg-green-100" />
        <c:set var="avatarTextColor" value="text-green-600" />
        <c:set var="personTitle" value="" />
    </c:otherwise>
</c:choose>

<div class="bg-white rounded-xl border border-border shadow-sm hover:shadow-md transition-shadow duration-200">
    <div class="p-6">
        <div class="flex items-start justify-between mb-4">
            <div class="flex items-center gap-4">
                <!-- Person Avatar -->
                <div class="w-12 h-12 ${avatarBgColor} rounded-full flex items-center justify-center">
                    <span class="${avatarTextColor} font-semibold text-lg">
                        ${fn:substring(personFirstName,0,1)}${fn:substring(personLastName,0,1)}
                    </span>
                </div>

                <!-- Person Info -->
                <div>
                    <h3 class="font-semibold text-ink text-lg">
                        ${personTitle} <c:out value="${personFirstName}" />
                        <c:out value="${personLastName}" />
                    </h3>
                    <c:if test="${not empty personSpecialty}">
                        <p class="text-sm text-muted"><c:out value="${personSpecialty}" /></p>
                    </c:if>
                    <p class="text-xs text-muted">
                        <c:out value="${personEmail}" />
                    </p>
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
                    <span><c:out value="${appointmentDateFormatted}" /></span>
                </div>
                <div class="flex items-center gap-2 text-sm text-muted mb-1">
                    <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4"
                        fill="none" viewBox="0 0 24 24" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round"
                            stroke-width="2"
                            d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
                    </svg>
                    <span><c:out value="${appointmentTimeFormatted}" /></span>
                </div>
                <c:if test="${not empty durationFormatted}">
                    <div class="flex items-center gap-2 text-xs text-muted">
                        <svg xmlns="http://www.w3.org/2000/svg" 
                        viewBox="0 0 24 24" 
                        fill="none" 
                        stroke="currentColor" 
                        stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="lucide lucide-hourglass-icon lucide-hourglass h-4 w-4">
                            <path d="M5 22h14"/><path d="M5 2h14"/><path d="M17 22v-4.172a2 2 0 0 0-.586-1.414L12 12l-4.414 4.414A2 2 0 0 0 7 17.828V22"/><path d="M7 2v4.172a2 2 0 0 0 .586 1.414L12 12l4.414-4.414A2 2 0 0 0 17 6.172V2"/>
                        </svg>
                        <span><c:out value="${durationFormatted}" /></span>
                    </div>
                </c:if>
            </div>
        </div>

        <!-- Reason -->
        <div class="mb-4">
            <label class="block text-sm font-medium text-ink mb-2">${appointmentReason}</label>
            <p class="text-sm text-muted bg-soft rounded-lg p-3"><c:out value="${reasonShort}" /></p>
        </div>

        <!-- Actions -->
        <div class="flex items-center justify-between">
            <div class="flex items-center gap-4 text-sm text-muted">
                <div class="flex items-center gap-1">
                    <c:choose>
                        <c:when test="${isPatient}">
                            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4"
                                fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                <path stroke-linecap="round" stroke-linejoin="round"
                                    stroke-width="2"
                                    d="M3 5a2 2 0 012-2h3.28a1 1 0 01.948.684l1.498 4.493a1 1 0 01-.502 1.21l-2.257 1.13a11.042 11.042 0 005.516 5.516l1.13-2.257a1 1 0 011.21-.502l4.493 1.498a1 1 0 01.684.949V19a2 2 0 01-2 2h-1C9.716 21 3 14.284 3 6V5z" />
                            </svg>
                        </c:when>
                        <c:otherwise>
                            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4"
                                fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                <path stroke-linecap="round" stroke-linejoin="round"
                                    stroke-width="2"
                                    d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
                            </svg>
                        </c:otherwise>
                    </c:choose>
                    <span><c:out value="${personMobile}" /></span>
                </div>
                <c:if test="${isPatient and not empty personAddress}">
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
                        <span><c:out value="${personCity}" />${locationSeparator}<c:out value="${personCountry}" /></span>
                    </div>
                </c:if>
            </div>

            <div class="flex gap-2">
                <a href="${viewUrl}"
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

                <!-- Cancel Appointment Button - Only show if appointment is in the future -->
                <button type="button"
                        id="cancelBtn_${appointment.id}"
                        onclick="showCancelModal('${appointment.id}')"
                        class="inline-flex items-center gap-2 px-4 py-2 bg-red-500 text-white text-sm font-medium rounded-lg
                        hover:bg-red-600 focus:outline-none focus:ring-4 focus:ring-red-500/20 transition-colors"
                        style="display: none;">
                    ${appointmentCancel}
                </button>
            </div>
        </div>
    </div>
</div>

<script>
// Check if appointment is in the future and show/hide cancel button
(function() {
    const appointmentTime = new Date('${appointmentTimestamp}');
    const now = new Date();
    const cancelBtn = document.getElementById('cancelBtn_${appointment.id}');

    if (appointmentTime > now && cancelBtn) {
        cancelBtn.style.display = 'inline-flex';
    }
})();
</script>

