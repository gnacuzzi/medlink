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

                                <div class="w-full max-w-6xl mx-auto">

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

                                    <div class="grid grid-cols-1 lg:grid-cols-3 gap-8">

                                        <!-- Left Column: Medic and Patient Info -->
                                        <div class="space-y-6">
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
                                                        <p class="text-sm text-blue-700">Dr. ${medic.user.firstName}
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
                                                            class="block text-xs font-medium text-blue-600 uppercase tracking-wide mb-1">License</label>
                                                        <p class="text-sm text-blue-800">${medic.licenseNumber}</p>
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
                                                        <h3 class="font-semibold text-green-900">${appointmentPatient}
                                                        </h3>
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

                                        <!-- Right Column: Appointment Form and Schedule -->
                                        <div class="lg:col-span-2 space-y-6">

                                            <!-- Appointment Form -->
                                            <form:form modelAttribute="appointmentForm" method="post"
                                                action="${pageContext.request.contextPath}/appointments/create/${otherRoleId}"
                                                class="space-y-6">
                                                <div class="bg-white rounded-xl border border-border shadow-sm p-6">
                                                    <h3 class="text-lg font-semibold text-ink mb-6">Appointment Details
                                                    </h3>

                                                    <div class="space-y-6">
                                                        <!-- Date Selection -->
                                                        <div>
                                                            <label for="appointmentDate"
                                                                class="block text-sm font-medium text-ink mb-2">
                                                                ${appointmentDate} <span class="text-red-500">*</span>
                                                            </label>
                                                            <c:set var="appointmentDateError"
                                                                value="${not empty errors.getFieldError('appointmentDate')}" />
                                                            <form:select path="appointmentDate" id="appointmentDate"
                                                                class="w-full bg-soft border border-border rounded-xl px-4 py-3 text-sm focus:outline-none focus:border-primary focus:ring-4 focus:ring-primary/20 ${appointmentDateError ? 'border-red-300' : ''}">
                                                                <option value="">Select a date...</option>
                                                                <c:forEach items="${availableDates}" var="date">
                                                                    <option value="${date}"
                                                                        ${appointmentForm.appointmentDate==date
                                                                        ? 'selected' : '' }>
                                                                        <fmt:formatDate value="${date}"
                                                                            pattern="EEEE, MMMM d, yyyy" />
                                                                    </option>
                                                                </c:forEach>
                                                            </form:select>
                                                            <c:if test="${appointmentDateError}">
                                                                <p class="mt-1 text-sm text-red-600">
                                                                    ${errors.getFieldError('appointmentDate').defaultMessage}
                                                                </p>
                                                            </c:if>
                                                        </div>

                                                        <!-- Time Slot Selection -->
                                                        <div id="timeSlotSection"
                                                            class="${empty appointmentForm.appointmentDate ? 'hidden' : ''}">
                                                            <label class="block text-sm font-medium text-ink mb-2">
                                                                ${appointmentTime} <span class="text-red-500">*</span>
                                                            </label>
                                                            <c:set var="appointmentTimeError"
                                                                value="${not empty errors.getFieldError('appointmentTime')}" />

                                                            <!-- Hidden input for selected time -->
                                                            <form:input type="hidden" path="appointmentTime"
                                                                id="appointmentTime" />

                                                            <div class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-3"
                                                                id="timeSlotsContainer">
                                                                <!-- Time slots will be populated by JavaScript -->
                                                            </div>

                                                            <c:if test="${appointmentTimeError}">
                                                                <p class="mt-1 text-sm text-red-600">
                                                                    ${errors.getFieldError('appointmentTime').defaultMessage}
                                                                </p>
                                                            </c:if>
                                                        </div>

                                                        <!-- Reason -->
                                                        <div>
                                                            <label for="reason"
                                                                class="block text-sm font-medium text-ink mb-2">
                                                                ${appointmentReason} <span class="text-red-500">*</span>
                                                            </label>
                                                            <c:set var="reasonError"
                                                                value="${not empty errors.getFieldError('reason')}" />
                                                            <form:textarea path="reason" id="reason" rows="3"
                                                                class="w-full bg-soft border border-border rounded-xl px-4 py-3 text-sm focus:outline-none focus:border-primary focus:ring-4 focus:ring-primary/20 ${reasonError ? 'border-red-300' : ''}"
                                                                placeholder="Please describe the reason for your appointment..." />
                                                            <c:if test="${reasonError}">
                                                                <p class="mt-1 text-sm text-red-600">
                                                                    ${errors.getFieldError('reason').defaultMessage}</p>
                                                            </c:if>
                                                        </div>
                                                    </div>

                                                    <!-- Form Actions -->
                                                    <div
                                                        class="flex items-center justify-end gap-4 pt-6 border-t border-border mt-6">
                                                        <a href="${backUrl}"
                                                            class="inline-flex items-center gap-2 px-4 py-2 text-sm font-medium text-muted hover:text-ink transition-colors">
                                                            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4"
                                                                fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                                <path stroke-linecap="round" stroke-linejoin="round"
                                                                    stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                                                            </svg>
                                                            ${createCancel}
                                                        </a>
                                                        <button type="submit"
                                                            class="inline-flex items-center gap-2 px-6 py-2 bg-primary text-white text-sm font-medium rounded-lg hover:bg-primaryH focus:outline-none focus:ring-4 focus:ring-primary/20 transition-colors">
                                                            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4"
                                                                fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                                <path stroke-linecap="round" stroke-linejoin="round"
                                                                    stroke-width="2" d="M12 6v6m0 0v6m0-6h6m-6 0H6" />
                                                            </svg>
                                                            ${createSubmit}
                                                        </button>
                                                    </div>
                                                </div>
                                            </form:form>

                                            <!-- Schedule Preview -->
                                            <div class="bg-white rounded-xl border border-border shadow-sm p-6">
                                                <h3 class="text-lg font-semibold text-ink mb-4">Doctor's Weekly Schedule
                                                </h3>

                                                <!-- Weekly Schedule Grid -->
                                                <div class="bg-soft rounded-xl border border-border overflow-hidden">
                                                    <div class="grid grid-cols-8 gap-0">
                                                        <!-- Time column header -->
                                                        <div class="bg-soft p-3 border-r border-border">
                                                            <h4 class="text-xs font-semibold text-ink">Time</h4>
                                                        </div>

                                                        <!-- Weekday headers -->
                                                        <c:set var="weekdays"
                                                            value="${['Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday']}" />
                                                        <c:set var="weekdayValues"
                                                            value="${['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY']}" />

                                                        <c:forEach items="${weekdayValues}" var="dayValue"
                                                            varStatus="status">
                                                            <div class="bg-soft p-3 border-r border-border text-center">
                                                                <h4 class="text-xs font-semibold text-ink">
                                                                    ${weekdays[status.index]}</h4>
                                                            </div>
                                                        </c:forEach>
                                                    </div>

                                                    <!-- Schedule slots -->
                                                    <c:forEach begin="6" end="22" var="hour">
                                                        <div class="grid grid-cols-8 gap-0 border-t border-border">
                                                            <!-- Time label -->
                                                            <div class="bg-soft p-2 border-r border-border text-center">
                                                                <span class="text-xs text-muted">${hour}:00</span>
                                                            </div>

                                                            <!-- Schedule cells for each day -->
                                                            <c:forEach items="${weekdayValues}" var="dayValue">
                                                                <div
                                                                    class="p-1 border-r border-border min-h-[2rem] relative">
                                                                    <!-- Existing schedules -->
                                                                    <c:forEach items="${medicSchedules}" var="schedule">
                                                                        <c:if
                                                                            test="${schedule.weekday.name() == dayValue}">
                                                                            <c:set var="scheduleStartHour"
                                                                                value="${schedule.startTime.hour}" />
                                                                            <c:set var="scheduleEndHour"
                                                                                value="${schedule.endTime.hour}" />
                                                                            <c:set var="scheduleStartMinute"
                                                                                value="${schedule.startTime.minute}" />
                                                                            <c:set var="scheduleEndMinute"
                                                                                value="${schedule.endTime.minute}" />

                                                                            <!-- Check if this hour is within the schedule range -->
                                                                            <c:if
                                                                                test="${(hour > scheduleStartHour or (hour == scheduleStartHour and scheduleStartMinute == 0)) and hour < scheduleEndHour}">
                                                                                <c:set var="isFirstHour"
                                                                                    value="${hour == scheduleStartHour}" />
                                                                                <c:set var="isLastHour"
                                                                                    value="${hour == (scheduleEndHour - 1)}" />

                                                                                <div class="absolute inset-0 bg-primary/20 border-l-2 border-r-2 border-primary/40 rounded-none flex items-center justify-center
                                                        ${isFirstHour ? 'rounded-t-lg' : ''} 
                                                        ${isLastHour ? 'rounded-b-lg' : ''}">
                                                                                    <span
                                                                                        class="text-xs font-medium text-primary text-center">
                                                                                        Available (${schedule.startTime}
                                                                                        - ${schedule.endTime})
                                                                                    </span>
                                                                                </div>
                                                                            </c:if>
                                                                        </c:if>
                                                                    </c:forEach>
                                                                </div>
                                                            </c:forEach>
                                                        </div>
                                                    </c:forEach>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </div>

                                <script>
                                    // Available slots data from server
                                    const availableSlots = <c:choose><c:when test="${availableSlotsJson != null}">${availableSlotsJson}</c:when><c:otherwise>[]</c:otherwise></c:choose>;
                                    const medicId = '${medic.id}';

                                    // Time slot selection functionality
                                    function updateTimeSlots(selectedDate) {
                                        const container = document.getElementById('timeSlotsContainer');
                                        const timeSlotSection = document.getElementById('timeSlotSection');

                                        if (!selectedDate) {
                                            timeSlotSection.classList.add('hidden');
                                            return;
                                        }

                                        // Show time slot section
                                        timeSlotSection.classList.remove('hidden');

                                        // Show loading state
                                        container.innerHTML = '<div class="col-span-full text-center text-muted py-4">Loading available slots...</div>';

                                        // Fetch slots for the selected date
                                        fetch(`/appointments/slots/${medicId}?date=${selectedDate}`)
                                            .then(response => response.json())
                                            .then(slots => {
                                                container.innerHTML = '';

                                                if (slots.length === 0) {
                                                    container.innerHTML = '<div class="col-span-full text-center text-muted py-4">No available slots for this date</div>';
                                                    return;
                                                }

                                                slots.forEach(slot => {
                                                    const slotElement = document.createElement('div');
                                                    slotElement.className = `time-slot p-3 rounded-lg border text-center cursor-pointer transition-colors ${slot.available
                                                        ? 'border-primary bg-primary/10 text-primary hover:bg-primary hover:text-white'
                                                        : 'border-gray-300 bg-gray-100 text-gray-500 cursor-not-allowed'
                                                        }`;

                                                    slotElement.innerHTML =
                                                        '<div class="text-sm font-medium">' + slot.startTime + ' - ' + slot.endTime + '</div>' +
                                                        (!slot.available ? '<div class="text-xs mt-1">' + (slot.reason || 'Unavailable') + '</div>' : '');

                                                    if (slot.available) {
                                                        slotElement.addEventListener('click', () => selectTimeSlot(slotElement, slot));
                                                    }

                                                    container.appendChild(slotElement);
                                                });
                                            })
                                            .catch(error => {
                                                console.error('Error fetching slots:', error);
                                                container.innerHTML = '<div class="col-span-full text-center text-red-500 py-4">Error loading slots</div>';
                                            });
                                    }

                                    function selectTimeSlot(element, slot) {
                                        // Remove previous selection
                                        document.querySelectorAll('.time-slot').forEach(el => {
                                            el.classList.remove('bg-primary', 'text-white');
                                            el.classList.add('bg-primary/10', 'text-primary');
                                        });

                                        // Select current slot
                                        element.classList.remove('bg-primary/10', 'text-primary');
                                        element.classList.add('bg-primary', 'text-white');

                                        // Set hidden input values
                                        document.getElementById('appointmentTime').value = slot.startTime;
                                    }

                                    // Date change handler
                                    document.getElementById('appointmentDate').addEventListener('change', function () {
                                        const selectedDate = this.value;
                                        updateTimeSlots(selectedDate);
                                    });

                                    // Initialize time slots on page load
                                    document.addEventListener('DOMContentLoaded', function () {
                                        const selectedDate = document.getElementById('appointmentDate').value;
                                        updateTimeSlots(selectedDate);
                                    });
                                </script>
                            </paw:appLayout>