<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

                            <spring:message code="appointment.create" var="createAppointment" />
                            <spring:message code="appointment.create.subtitle" var="createSubtitle" />
                            <spring:message code="appointment.medic" var="appointmentMedic" />
                            <spring:message code="appointment.patient" var="appointmentPatient" />
                            <spring:message code="appointment.reason" var="appointmentReason" />
                            <spring:message code="appointment.date" var="appointmentDate" />
                            <spring:message code="appointment.time" var="appointmentTime" />
                            <spring:message code="appointment.create.submit" var="createSubmit" />
                            <spring:message code="appointment.create.cancel" var="createCancel" />
                            <spring:message code="appointment.reason.placeholder" var="reasonPlaceholder" />
                            <spring:message code="appointment.details" var="appointmentDetails" />
                            <spring:message code="appointment.time.select" var="selectTime" />
                            <spring:message code="appointment.date.select" var="selectDate" />
                            <spring:message code="schedule.weekly.title" var="weeklyScheduleTitle" />
                            <spring:message code="schedule.time" var="scheduleTime" />
                            <spring:message code="schedule.available" var="scheduleAvailable" />
                            <spring:message code="medic.specialty" var="medicSpecialty" />
                            <spring:message code="medic.license" var="medicLicense" />
                            <spring:message code="patient.email" var="patientEmail" />
                            <spring:message code="patient.coverage" var="patientCoverage" />
                            <spring:message code="weekday.monday" var="monday" />
                            <spring:message code="weekday.tuesday" var="tuesday" />
                            <spring:message code="weekday.wednesday" var="wednesday" />
                            <spring:message code="weekday.thursday" var="thursday" />
                            <spring:message code="weekday.friday" var="friday" />
                            <spring:message code="weekday.saturday" var="saturday" />
                            <spring:message code="weekday.sunday" var="sunday" />

                            <c:url value="/" var="backUrl" />

                            <paw:appLayout pageTitle="${createAppointment}"
                                pageSubtitle="${createSubtitle}" activeNav="appointments"
                                backHref="${backUrl}" isPatient="${isPatient}">

                                <div class="w-full max-w-6xl mx-auto">

                                    <!-- Error Messages -->
                                    <c:if test="${not empty error}">
                                        <div
                                            class="bg-red-50 border border-red-200 rounded-xl p-4 flex items-start gap-3 mb-6">
                                            <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-red-500 mt-0.5"
                                                fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                                    d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                                            </svg>
                                            <p class="text-red-700 text-sm"><c:out value="${error}" /></p>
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
                                                        <p class="text-sm text-blue-700">Dr. <c:out value="${medic.user.firstName}" />
                                                            <c:out value="${medic.user.lastName}" /></p>
                                                    </div>
                                                </div>
                                                <div class="space-y-2">
                                                    <div>
                                                        <label
                                                            class="block text-xs font-medium text-blue-600 uppercase tracking-wide mb-1">${medicSpecialty}</label>
                                                        <p class="text-sm text-blue-800"><c:out value="${medic.specialty}" /></p>
                                                    </div>
                                                    <div>
                                                        <label
                                                            class="block text-xs font-medium text-blue-600 uppercase tracking-wide mb-1">${medicLicense}</label>
                                                        <p class="text-sm text-blue-800"><c:out value="${medic.licenseNumber}" /></p>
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
                                                        <p class="text-sm text-green-700"><c:out value="${patient.user.firstName}" />
                                                            <c:out value="${patient.user.lastName}" /></p>
                                                    </div>
                                                </div>
                                                <div class="space-y-2">
                                                    <div>
                                                        <label
                                                            class="block text-xs font-medium text-green-600 uppercase tracking-wide mb-1">${patientEmail}</label>
                                                        <p class="text-sm text-green-800"><c:out value="${patient.user.email}" /></p>
                                                    </div>
                                                    <div>
                                                        <label
                                                            class="block text-xs font-medium text-green-600 uppercase tracking-wide mb-1">${patientCoverage}</label>
                                                        <p class="text-sm text-green-800"><c:out value="${patient.coverageName}" /></p>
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
                                                
                                                <form:hidden path="medicId"/>
                                                <form:hidden path="patientId"/>
                                                
                                                <div class="bg-white rounded-xl border border-border shadow-sm p-6">
                                                    <h3 class="text-lg font-semibold text-ink mb-6">${appointmentDetails}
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
                                                                <option value="">${selectDate}</option>
                                                                <c:forEach items="${availableDates}" var="date">
                                                                    <!-- value en ISO yyyy-MM-dd para el fetch -->
                                                                    <fmt:formatDate value="${date}" pattern="yyyy-MM-dd" var="dateValue"/>
                                                                    <option value="${dateValue}" ${appointmentForm.appointmentDate == dateValue ? 'selected' : ''}>
                                                                    <!-- label “humano” -->
                                                                    <fmt:formatDate value="${date}" pattern="EEEE, MMMM d, yyyy"/>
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
                                                        <div>
                                                            <label class="block text-sm font-medium text-ink mb-2">
                                                                ${appointmentTime} <span class="text-red-500">*</span>
                                                            </label>
                                                            <c:set var="appointmentTimeError"
                                                                value="${not empty errors.getFieldError('appointmentTime')}" />

                                                            <!-- Hidden input para el tiempo seleccionado -->
                                                            <form:hidden path="appointmentTime" id="appointmentTime"/>
                                                            
                                                            <!-- Mensaje de selección de fecha primero -->
                                                            <div id="selectDateFirst" class="text-center py-8 bg-soft rounded-xl border border-border">
                                                                <svg xmlns="http://www.w3.org/2000/svg" class="h-8 w-8 text-muted mx-auto mb-2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7V3m8 4V3M3 11h18M5 21h14a2 2 0 002-2V7H3v12a2 2 0 002 2z" />
                                                                </svg>
                                                                <p class="text-muted text-sm">Please select a date first to see available times</p>
                                                            </div>
                                                            
                                                            <!-- Grid de slots de tiempo disponibles -->
                                                            <div id="timeSlotGrid" class="hidden">
                                                                <div class="grid grid-cols-3 md:grid-cols-4 gap-3">
                                                                    <!-- Los slots se llenarán dinámicamente -->
                                                                </div>
                                                                <div id="noSlotsAvailable" class="hidden text-center py-8 bg-yellow-50 rounded-xl border border-yellow-200 mt-4">
                                                                    <svg xmlns="http://www.w3.org/2000/svg" class="h-8 w-8 text-yellow-600 mx-auto mb-2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-2.5L13.732 4c-.77-.833-1.732-.833-2.5 0L4.232 18.5c-.77.833.192 2.5 1.732 2.5z" />
                                                                    </svg>
                                                                    <p class="text-yellow-800 text-sm">No time slots available for the selected date</p>
                                                                    <p class="text-yellow-600 text-xs mt-1">Please choose a different date</p>
                                                                </div>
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
                                                                placeholder="${reasonPlaceholder}" />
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
                                                            class="inline-flex items-center px-4 py-2 text-sm font-medium text-muted hover:text-ink transition-colors">
                                                            ${createCancel}
                                                        </a>
                                                        <button type="submit"
                                                            class="inline-flex items-center px-6 py-2 bg-primary text-white text-sm font-medium rounded-lg hover:bg-primaryH focus:outline-none focus:ring-4 focus:ring-primary/20 transition-colors">
                                                            ${createSubmit}
                                                        </button>
                                                    </div>
                                                </div>
                                            </form:form>

                                            <!-- Schedule Preview -->
                                            <div class="bg-white rounded-xl border border-border shadow-sm p-6">
                                                <h3 class="text-lg font-semibold text-ink mb-4">${weeklyScheduleTitle}
                                                </h3>

                                                <!-- Weekly Schedule Grid -->
                                                <div class="bg-soft rounded-xl border border-border overflow-hidden">
                                                    <div class="grid grid-cols-8 gap-0">
                                                        <!-- Time column header -->
                                                        <div class="bg-soft p-3 border-r border-border">
                                                            <h4 class="text-xs font-semibold text-ink">${scheduleTime}</h4>
                                                        </div>

                                                        <!-- Weekday headers -->
                                                        <c:set var="weekdays"
                                                            value="${[monday, tuesday, wednesday, thursday, friday, saturday, sunday]}" />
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
                                                                                        ${scheduleAvailable} (${schedule.startTime}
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

                                <!-- Datos de slots en elementos hidden para JavaScript -->
                                <div id="slotData" style="display: none;">
                                    <!-- Debug: Total availableSlots entries -->
                                    <!-- Total dates with slots: ${fn:length(availableSlots)} -->
                                    <c:forEach items="${availableSlots}" var="dateSlots">
                                        <div class="date-slots" data-date="${dateSlots.key}">
                                            <!-- Debug: Date ${dateSlots.key} has ${fn:length(dateSlots.value)} total slots -->
                                            <c:forEach items="${dateSlots.value}" var="slot">
                                                <c:choose>
                                                    <c:when test="${slot.available}">
                                                        <!-- Available slot -->
                                                        <span class="slot" data-start="${slot.startTime}" data-end="${slot.endTime}"></span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <!-- Unavailable slot (commented out for debugging) -->
                                                        <!-- <span class="unavailable-slot" data-start="${slot.startTime}" data-end="${slot.endTime}"></span> -->
                                                    </c:otherwise>
                                                </c:choose>
                                            </c:forEach>
                                        </div>
                                    </c:forEach>
                                </div>

                                <!-- JavaScript para manejar slots visuales -->
                                <script type="text/javascript">
                                    var appointmentFormInitialized = false;
                                    var selectedTimeSlot = null;
                                    
                                    // Función para mostrar slots de tiempo como botones clickeables
                                    function updateTimeSlots() {
                                        try {
                                            var dateSelect = document.getElementById('appointmentDate');
                                            var timeSlotGrid = document.getElementById('timeSlotGrid');
                                            var selectDateFirst = document.getElementById('selectDateFirst');
                                            var noSlotsAvailable = document.getElementById('noSlotsAvailable');
                                            var appointmentTimeInput = document.getElementById('appointmentTime');
                                            
                                            if (!dateSelect || !timeSlotGrid || !selectDateFirst) {
                                                return;
                                            }
                                            
                                            var selectedDate = dateSelect.value;
                                            console.log('Selected date for slots:', selectedDate);
                                            
                                            // Limpiar selección anterior
                                            selectedTimeSlot = null;
                                            if (appointmentTimeInput) {
                                                appointmentTimeInput.value = '';
                                            }
                                            
                                            if (!selectedDate || selectedDate === '') {
                                                // Mostrar mensaje de seleccionar fecha primero
                                                selectDateFirst.style.display = 'block';
                                                timeSlotGrid.style.display = 'none';
                                                return;
                                            }
                                            
                                            // Ocultar mensaje de seleccionar fecha
                                            selectDateFirst.style.display = 'none';
                                            timeSlotGrid.style.display = 'block';
                                            noSlotsAvailable.style.display = 'none';
                                            
                                            // Buscar SOLO los slots disponibles para la fecha seleccionada
                                            var slotDataDiv = document.getElementById('slotData');
                                            if (slotDataDiv) {
                                                var allDateSlots = slotDataDiv.getElementsByTagName('div');
                                                var dateSlotDiv = null;
                                                
                                                // Buscar el div correcto para la fecha específica
                                                for (var k = 0; k < allDateSlots.length; k++) {
                                                    var currentDiv = allDateSlots[k];
                                                    if (currentDiv.className === 'date-slots' && 
                                                        currentDiv.getAttribute('data-date') === selectedDate) {
                                                        dateSlotDiv = currentDiv;
                                                        console.log('Found date slots container for:', selectedDate);
                                                        break;
                                                    }
                                                }
                                                
                                                var gridContainer = timeSlotGrid.getElementsByClassName('grid')[0];
                                                if (gridContainer) {
                                                    // Limpiar slots anteriores
                                                    gridContainer.innerHTML = '';
                                                    
                                                    if (dateSlotDiv) {
                                                        // IMPORTANTE: Solo buscar spans con clase 'slot' que son los disponibles
                                                        var availableSlots = dateSlotDiv.getElementsByTagName('span');
                                                        var addedSlots = 0;
                                                        
                                                        console.log('Found slot elements:', availableSlots.length);
                                                        
                                                        for (var i = 0; i < availableSlots.length; i++) {
                                                            var slot = availableSlots[i];
                                                            // Solo procesar elementos span con clase 'slot' (estos son los disponibles)
                                                            if (slot.className && slot.className === 'slot') {
                                                                var startTime = slot.getAttribute('data-start');
                                                                var endTime = slot.getAttribute('data-end');
                                                                
                                                                console.log('Processing available slot:', startTime, '-', endTime);
                                                                
                                                                if (startTime && endTime) {
                                                                    var slotButton = createTimeSlotButton(startTime, endTime);
                                                                    gridContainer.appendChild(slotButton);
                                                                    addedSlots++;
                                                                    console.log('Added available slot button:', startTime, '-', endTime);
                                                                }
                                                            }
                                                        }
                                                        
                                                        console.log('Total slots added:', addedSlots);
                                                        
                                                        if (addedSlots === 0) {
                                                            console.log('No available slots found, showing no slots message');
                                                            noSlotsAvailable.style.display = 'block';
                                                        }
                                                    } else {
                                                        console.log('No date slot container found for:', selectedDate);
                                                        noSlotsAvailable.style.display = 'block';
                                                        
                                                        // Debug: mostrar todas las fechas disponibles
                                                        console.log('Available date containers:');
                                                        for (var j = 0; j < allDateSlots.length; j++) {
                                                            var container = allDateSlots[j];
                                                            if (container.className === 'date-slots') {
                                                                console.log(' - Date:', container.getAttribute('data-date'));
                                                            }
                                                        }
                                                    }
                                                }
                                            } else {
                                                console.error('slotData div not found');
                                                noSlotsAvailable.style.display = 'block';
                                            }
                                        } catch (error) {
                                            console.error('Error updating time slots:', error);
                                            noSlotsAvailable.style.display = 'block';
                                        }
                                    }
                                    
                                    // Función para crear un botón de slot de tiempo
                                    function createTimeSlotButton(startTime, endTime) {
                                        var button = document.createElement('button');
                                        button.type = 'button';
                                        button.className = 'time-slot-btn px-4 py-3 text-sm font-medium rounded-lg border border-border bg-white hover:bg-primary hover:text-white hover:border-primary transition-colors focus:outline-none focus:ring-2 focus:ring-primary/50';
                                        button.setAttribute('data-start-time', startTime);
                                        button.setAttribute('data-end-time', endTime);
                                        
                                        var buttonText = startTime + ' - ' + endTime;
                                        if (button.textContent !== undefined) {
                                            button.textContent = buttonText;
                                        } else {
                                            button.innerText = buttonText;
                                        }
                                        
                                        // Event listener para selección
                                        if (button.addEventListener) {
                                            button.addEventListener('click', function() {
                                                selectTimeSlot(this);
                                            }, false);
                                        } else if (button.attachEvent) {
                                            button.attachEvent('onclick', function() {
                                                selectTimeSlot(button);
                                            });
                                        } else {
                                            button.onclick = function() {
                                                selectTimeSlot(button);
                                            };
                                        }
                                        
                                        return button;
                                    }
                                    
                                    // Función para seleccionar un slot de tiempo
                                    function selectTimeSlot(button) {
                                        try {
                                            var startTime = button.getAttribute('data-start-time');
                                            var appointmentTimeInput = document.getElementById('appointmentTime');
                                            
                                            // Remover selección anterior
                                            var allSlotButtons = document.getElementsByClassName('time-slot-btn');
                                            for (var i = 0; i < allSlotButtons.length; i++) {
                                                var btn = allSlotButtons[i];
                                                btn.className = btn.className.replace(' selected', '');
                                                btn.className = 'time-slot-btn px-4 py-3 text-sm font-medium rounded-lg border border-border bg-white hover:bg-primary hover:text-white hover:border-primary transition-colors focus:outline-none focus:ring-2 focus:ring-primary/50';
                                            }
                                            
                                            // Marcar como seleccionado
                                            button.className += ' selected';
                                            button.className = 'time-slot-btn selected px-4 py-3 text-sm font-medium rounded-lg border-2 border-primary bg-primary text-white';
                                            
                                            // Actualizar input hidden
                                            if (appointmentTimeInput) {
                                                appointmentTimeInput.value = startTime;
                                            }
                                            
                                            selectedTimeSlot = startTime;
                                        } catch (error) {
                                            console.error('Error selecting time slot:', error);
                                        }
                                    }
                                    
                                    // Inicialización del formulario
                                    function initializeAppointmentForm() {
                                        if (appointmentFormInitialized) {
                                            return;
                                        }
                                        
                                        try {
                                            var dateSelect = document.getElementById('appointmentDate');
                                            if (!dateSelect) {
                                                return;
                                            }
                                            
                                            // Event listener para cambio de fecha
                                            if (dateSelect.addEventListener) {
                                                dateSelect.addEventListener('change', updateTimeSlots, false);
                                            } else if (dateSelect.attachEvent) {
                                                dateSelect.attachEvent('onchange', updateTimeSlots);
                                            } else {
                                                dateSelect.onchange = updateTimeSlots;
                                            }
                                            
                                            // Actualizar si ya hay fecha seleccionada
                                            if (dateSelect.value && dateSelect.value !== '') {
                                                setTimeout(updateTimeSlots, 100);
                                            }
                                            
                                            appointmentFormInitialized = true;
                                        } catch (error) {
                                            console.error('Error initializing form:', error);
                                        }
                                    }
                                    
                                    // Múltiples estrategias de inicialización
                                    if (document.addEventListener) {
                                        document.addEventListener('DOMContentLoaded', initializeAppointmentForm, false);
                                    } else if (document.attachEvent) {
                                        document.attachEvent('onreadystatechange', function() {
                                            if (document.readyState === 'complete') {
                                                initializeAppointmentForm();
                                            }
                                        });
                                    }
                                    
                                    if (window.addEventListener) {
                                        window.addEventListener('load', function() {
                                            setTimeout(initializeAppointmentForm, 100);
                                        }, false);
                                    } else if (window.attachEvent) {
                                        window.attachEvent('onload', function() {
                                            setTimeout(initializeAppointmentForm, 100);
                                        });
                                    }
                                    
                                    setTimeout(function() {
                                        if (!appointmentFormInitialized) {
                                            initializeAppointmentForm();
                                        }
                                    }, 1000);
                                    
                                    // Función manual para debugging
                                    window.debugAppointmentForm = function() {
                                        console.log('=== APPOINTMENT FORM DEBUG ===');
                                        console.log('appointmentFormInitialized:', appointmentFormInitialized);
                                        console.log('selectedTimeSlot:', selectedTimeSlot);
                                        console.log('dateSelect element:', document.getElementById('appointmentDate'));
                                        console.log('timeSlotGrid element:', document.getElementById('timeSlotGrid'));
                                        console.log('slotData element:', document.getElementById('slotData'));
                                        
                                        // Debug detallado de los datos de slots
                                        var slotDataDiv = document.getElementById('slotData');
                                        if (slotDataDiv) {
                                            console.log('=== SLOT DATA CONTENT ===');
                                            var allDateSlots = slotDataDiv.getElementsByTagName('div');
                                            console.log('Total date slot containers:', allDateSlots.length);
                                            
                                            for (var i = 0; i < allDateSlots.length; i++) {
                                                var dateContainer = allDateSlots[i];
                                                if (dateContainer.className === 'date-slots') {
                                                    var dateAttr = dateContainer.getAttribute('data-date');
                                                    console.log('Date container:', dateAttr);
                                                    
                                                    var slots = dateContainer.getElementsByTagName('span');
                                                    console.log('  Total span elements:', slots.length);
                                                    
                                                    for (var j = 0; j < slots.length; j++) {
                                                        var slot = slots[j];
                                                        if (slot.className === 'slot') {
                                                            var start = slot.getAttribute('data-start');
                                                            var end = slot.getAttribute('data-end');
                                                            console.log('  Available slot:', start, '-', end);
                                                        } else {
                                                            console.log('  Non-slot span:', slot.className, slot.innerHTML);
                                                        }
                                                    }
                                                }
                                            }
                                        } else {
                                            console.error('slotData div not found!');
                                        }
                                        
                                        // Debug del valor del select de fecha
                                        var dateSelect = document.getElementById('appointmentDate');
                                        if (dateSelect) {
                                            console.log('=== DATE SELECT DEBUG ===');
                                            console.log('Selected date value:', dateSelect.value);
                                            console.log('Available options:');
                                            var options = dateSelect.getElementsByTagName('option');
                                            for (var k = 0; k < options.length; k++) {
                                                var option = options[k];
                                                if (option.value) {
                                                    console.log('  Option:', option.value, '-', option.text || option.innerText);
                                                }
                                            }
                                        }
                                        
                                        console.log('=== END DEBUG ===');
                                    };
                                </script>

                            </paw:appLayout>