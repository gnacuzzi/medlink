<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<spring:message code="timePicker.placeholder" var="placeholder" />
<spring:message code="timePicker.selectedTime" var="selectedTime" />
<spring:message code="timePicker.hour" var="hourLabel" />
<spring:message code="timePicker.minutes" var="minutesLabel" />
<spring:message code="timePicker.confirm" var="confirmLabel" />
<spring:message code="timePicker.cancel" var="cancelLabel" />

<%@ attribute name="path" required="true" %>
<%@ attribute name="id" required="true" %>
<%@ attribute name="label" required="true" %>
<%@ attribute name="required" required="false" type="java.lang.Boolean" %>
<%@ attribute name="errorClass" required="false" %>

<c:set var="isRequired" value="${required ne null ? required : false}" />
<c:set var="errorClasses" value="${not empty errorClass ? errorClass : ''}" />

<div class="relative">
    <label for="${id}" class="block text-sm font-medium text-ink mb-2">
        ${label} <c:if test="${isRequired}"><span class="text-red-500">*</span></c:if>
    </label>
    
    <!-- Time Picker Input -->
    <div class="relative">
        <input type="text" 
               id="${id}_display" 
               class="w-full bg-soft border border-border rounded-xl px-4 py-3 text-sm focus:outline-none focus:border-primary focus:ring-4 focus:ring-primary/20 ${errorClasses} cursor-pointer" 
               placeholder="${placeholder}"
               readonly />
        
        <!-- Clock Icon -->
        <div class="absolute inset-y-0 right-0 flex items-center pr-3 pointer-events-none">
            <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-muted" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
            </svg>
        </div>
    </div>
    
    <!-- Time Picker Dropdown -->
    <div id="${id}_picker" class="hidden absolute z-50 w-full mt-1 bg-white border border-border rounded-xl shadow-lg">
        <div class="p-4">
            <!-- Time Display -->
            <div class="text-center mb-4">
                <div class="text-2xl font-bold text-ink" id="${id}_time_display">06:00</div>
                <div class="text-sm text-muted">${selectedTime}</div>
            </div>
            
            <!-- Time Controls -->
            <div class="flex items-center justify-center gap-6 mb-4">
                <!-- Hour Controls -->
                <div class="text-center">
                    <div class="text-sm text-muted mb-2">${hourLabel}</div>
                    <div class="flex flex-col items-center gap-1">
                        <button type="button" class="w-8 h-8 flex items-center justify-center bg-primary/10 text-primary rounded-lg hover:bg-primary/20 transition-colors" onclick="changeHour('${id}', 1)">
                            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 15l7-7 7 7" />
                            </svg>
                        </button>
                        <div class="w-12 h-8 flex items-center justify-center bg-soft rounded-lg font-semibold text-ink" id="${id}_hour_display">06</div>
                        <button type="button" class="w-8 h-8 flex items-center justify-center bg-primary/10 text-primary rounded-lg hover:bg-primary/20 transition-colors" onclick="changeHour('${id}', -1)">
                            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7" />
                            </svg>
                        </button>
                    </div>
                </div>
                
                <!-- Separator -->
                <div class="text-2xl font-bold text-muted">:</div>
                
                <!-- Minute Controls -->
                <div class="text-center">
                    <div class="text-sm text-muted mb-2">${minutesLabel}</div>
                    <div class="flex flex-col items-center gap-1">
                        <button type="button" class="w-8 h-8 flex items-center justify-center bg-primary/10 text-primary rounded-lg hover:bg-primary/20 transition-colors" onclick="changeMinute('${id}', 5)">
                            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 15l7-7 7 7" />
                            </svg>
                        </button>
                        <div class="w-12 h-8 flex items-center justify-center bg-soft rounded-lg font-semibold text-ink" id="${id}_minute_display">00</div>
                        <button type="button" class="w-8 h-8 flex items-center justify-center bg-primary/10 text-primary rounded-lg hover:bg-primary/20 transition-colors" onclick="changeMinute('${id}', -5)">
                            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7" />
                            </svg>
                        </button>
                    </div>
                </div>
            </div>
            
            <!-- Action Buttons -->
            <div class="flex gap-2">
                <button type="button" class="flex-1 px-4 py-2 bg-primary text-white text-sm font-medium rounded-lg hover:bg-primaryH transition-colors" onclick="confirmTime('${id}')">
                    ${confirmLabel}
                </button>
                <button type="button" class="flex-1 px-4 py-2 bg-soft text-ink text-sm font-medium rounded-lg hover:bg-border transition-colors" onclick="cancelTime('${id}')">
                    ${cancelLabel}
                </button>
            </div>
        </div>
    </div>
    
    <!-- Hidden input for the actual time value -->
    <form:input path="${path}" type="hidden" id="${id}" />
</div>

<script>
// Time picker state
window.timePickerState = window.timePickerState || {};
window.timePickerState['${id}'] = {
    hour: 6,
    minute: 0,
    isOpen: false
};

// Initialize time picker
document.addEventListener('DOMContentLoaded', function() {
    const picker = document.getElementById('${id}_picker');
    const display = document.getElementById('${id}_display');
    const hiddenInput = document.getElementById('${id}');
    
    // Initialize with existing value from Spring Form binding
    const existingValue = hiddenInput.value;
    if (existingValue && existingValue.trim() !== '') {
        const [hour, minute] = existingValue.split(':');
        window.timePickerState['${id}'].hour = parseInt(hour);
        window.timePickerState['${id}'].minute = parseInt(minute);
        display.value = existingValue;
    }
    
    // Toggle picker on input click
    display.addEventListener('click', function() {
        toggleTimePicker('${id}');
    });
    
    // Close picker when clicking outside
    document.addEventListener('click', function(e) {
        if (!e.target.closest('#${id}_picker') && !e.target.closest('#${id}_display')) {
            closeTimePicker('${id}');
        }
    });
    
    updateTimeDisplay('${id}');
});

function toggleTimePicker(id) {
    const picker = document.getElementById(id + '_picker');
    const state = window.timePickerState[id];
    
    if (state.isOpen) {
        closeTimePicker(id);
    } else {
        openTimePicker(id);
    }
}

function openTimePicker(id) {
    const picker = document.getElementById(id + '_picker');
    picker.classList.remove('hidden');
    window.timePickerState[id].isOpen = true;
    updateTimeDisplay(id);
}

function closeTimePicker(id) {
    const picker = document.getElementById(id + '_picker');
    picker.classList.add('hidden');
    window.timePickerState[id].isOpen = false;
}

function changeHour(id, delta) {
    const state = window.timePickerState[id];
    state.hour += delta;
    
    // Keep within bounds (6-22)
    if (state.hour < 6) state.hour = 6;
    if (state.hour > 22) state.hour = 22;
    
    updateTimeDisplay(id);
}

function changeMinute(id, delta) {
    const state = window.timePickerState[id];
    state.minute += delta;
    
    // Keep within bounds (0-55) and step of 5
    if (state.minute < 0) state.minute = 0;
    if (state.minute > 55) state.minute = 55;
    
    // Ensure it's a multiple of 5
    state.minute = Math.round(state.minute / 5) * 5;
    
    updateTimeDisplay(id);
}

function updateTimeDisplay(id) {
    const state = window.timePickerState[id];
    const hourDisplay = document.getElementById(id + '_hour_display');
    const minuteDisplay = document.getElementById(id + '_minute_display');
    const timeDisplay = document.getElementById(id + '_time_display');
    
    const hourStr = state.hour.toString().padStart(2, '0');
    const minuteStr = state.minute.toString().padStart(2, '0');
    const timeStr = hourStr + ':' + minuteStr;
    
    hourDisplay.textContent = hourStr;
    minuteDisplay.textContent = minuteStr;
    timeDisplay.textContent = timeStr;
}

function confirmTime(id) {
    const state = window.timePickerState[id];
    const display = document.getElementById(id + '_display');
    const hiddenInput = document.getElementById(id);
    
    const hourStr = state.hour.toString().padStart(2, '0');
    const minuteStr = state.minute.toString().padStart(2, '0');
    const timeValue = hourStr + ':' + minuteStr;
    
    display.value = timeValue;
    hiddenInput.value = timeValue;
    
    closeTimePicker(id);
}

function cancelTime(id) {
    closeTimePicker(id);
}
</script>
