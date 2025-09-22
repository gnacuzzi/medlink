<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
    <%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
        <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
            <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
                <%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

                    <spring:message code="schedule.form.title" var="formTitle" />
                    <spring:message code="schedule.form.subtitle" var="formSubtitle" />
                    <spring:message code="schedule.form.submit" var="submitButton" />
                    <spring:message code="schedule.form.cancel" var="cancelButton" />
                    <spring:message code="schedule.weekday" var="weekdayLabel" />
                    <spring:message code="schedule.startTime" var="startTimeLabel" />
                    <spring:message code="schedule.endTime" var="endTimeLabel" />
                    <spring:message code="schedule.reserved" var="reservedText" />
                    <spring:message code="schedule.delete.confirm" var="deleteConfirm" />
                    <spring:message code="schedule.delete.button" var="deleteButton" />

                    <!-- Weekday translations -->
                    <spring:message code="weekday.monday" var="monday" />
                    <spring:message code="weekday.tuesday" var="tuesday" />
                    <spring:message code="weekday.wednesday" var="wednesday" />
                    <spring:message code="weekday.thursday" var="thursday" />
                    <spring:message code="weekday.friday" var="friday" />
                    <spring:message code="weekday.saturday" var="saturday" />
                    <spring:message code="weekday.sunday" var="sunday" />

                    <c:url value="/schedules" var="backUrl" />

                    <paw:appLayout pageTitle="${formTitle}" pageSubtitle="${formSubtitle}" activeNav="schedules"
                        backHref="${backUrl}" isPatient="false">

                        <div class="w-full max-w-7xl mx-auto space-y-6">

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

                            <!-- Error Message -->
                            <c:if test="${not empty error}">
                                <div
                                    class="rounded-xl border border-red-300 bg-red-50 text-red-800 px-4 py-3 mb-4 flex items-start gap-2 shadow-sm">
                                    <p>${error}</p>
                                </div>
                            </c:if>

                            <div class="grid grid-cols-1 lg:grid-cols-3 gap-8">

                                <!-- Left Column: Schedule Form -->
                                <div class="lg:col-span-1 space-y-6">
                                    <div class="bg-white rounded-xl border border-border shadow-sm p-6">
                                        <h3 class="text-lg font-semibold text-ink mb-4">New Schedule</h3>
                                            <form:form modelAttribute="scheduleForm" method="post"
                                                action="${pageContext.request.contextPath}/schedules/create"
                                                class="space-y-6" id="scheduleForm">
                                            
                                            <!-- Weekday Selection -->
                                            <div>
                                                <label for="weekday" class="block text-sm font-medium text-ink mb-2">
                                                    ${weekdayLabel} <span class="text-red-500">*</span>
                                                </label>
                                                <c:set var="weekdayError"
                                                    value="${not empty errors.getFieldError('weekday')}" />
                                                <form:select path="weekday" id="weekday"
                                                    class="w-full bg-soft border border-border rounded-xl px-4 py-3 text-sm focus:outline-none focus:border-primary focus:ring-4 focus:ring-primary/20 ${weekdayError ? 'border-red-300' : ''}">
                                                    <option value="">Select a day...</option>
                                                    <option value="MONDAY" ${scheduleForm.weekday=='MONDAY' ? 'selected'
                                                        : '' }>${monday}</option>
                                                    <option value="TUESDAY" ${scheduleForm.weekday=='TUESDAY'
                                                        ? 'selected' : '' }>${tuesday}</option>
                                                    <option value="WEDNESDAY" ${scheduleForm.weekday=='WEDNESDAY'
                                                        ? 'selected' : '' }>${wednesday}</option>
                                                    <option value="THURSDAY" ${scheduleForm.weekday=='THURSDAY'
                                                        ? 'selected' : '' }>${thursday}</option>
                                                    <option value="FRIDAY" ${scheduleForm.weekday=='FRIDAY' ? 'selected'
                                                        : '' }>${friday}</option>
                                                    <option value="SATURDAY" ${scheduleForm.weekday=='SATURDAY'
                                                        ? 'selected' : '' }>${saturday}</option>
                                                    <option value="SUNDAY" ${scheduleForm.weekday=='SUNDAY' ? 'selected'
                                                        : '' }>${sunday}</option>
                                                </form:select>
                                                <c:if test="${weekdayError}">
                                                    <p class="mt-1 text-sm text-red-600">
                                                        ${errors.getFieldError('weekday').defaultMessage}</p>
                                                </c:if>
                                            </div>

                                            <!-- Time Range -->
                                            <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                                                <!-- Start Time -->
                                                <div>
                                                    <label for="startTime"
                                                        class="block text-sm font-medium text-ink mb-2">
                                                        ${startTimeLabel} <span class="text-red-500">*</span>
                                                    </label>
                                                    <c:set var="startTimeError"
                                                        value="${not empty errors.getFieldError('startTime')}" />
                                                    <form:input type="time" path="startTime" id="startTime"
                                                        class="w-full bg-soft border border-border rounded-xl px-4 py-3 text-sm focus:outline-none focus:border-primary focus:ring-4 focus:ring-primary/20 ${startTimeError ? 'border-red-300' : ''}"
                                                        required="true" />
                                                    <c:if test="${startTimeError}">
                                                        <p class="mt-1 text-sm text-red-600">
                                                            ${errors.getFieldError('startTime').defaultMessage}</p>
                                                    </c:if>
                                                </div>

                                                <!-- End Time -->
                                                <div>
                                                    <label for="endTime"
                                                        class="block text-sm font-medium text-ink mb-2">
                                                        ${endTimeLabel} <span class="text-red-500">*</span>
                                                    </label>
                                                    <c:set var="endTimeError"
                                                        value="${not empty errors.getFieldError('endTime')}" />
                                                    <form:input type="time" path="endTime" id="endTime"
                                                        class="w-full bg-soft border border-border rounded-xl px-4 py-3 text-sm focus:outline-none focus:border-primary focus:ring-4 focus:ring-primary/20 ${endTimeError ? 'border-red-300' : ''}"
                                                        required="true" />
                                                    <c:if test="${endTimeError}">
                                                        <p class="mt-1 text-sm text-red-600">
                                                            ${errors.getFieldError('endTime').defaultMessage}</p>
                                                    </c:if>
                                                </div>
                                            </div>

                                            <!-- Form Actions -->
                                            <div
                                                class="flex items-center justify-end gap-4 pt-6 border-t border-border">
                                                <a href="${backUrl}"
                                                    class="inline-flex items-center gap-2 px-4 py-2 text-sm font-medium text-muted hover:text-ink transition-colors">
                                                    <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none"
                                                        viewBox="0 0 24 24" stroke="currentColor">
                                                        <path stroke-linecap="round" stroke-linejoin="round"
                                                            stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                                                    </svg>
                                                    ${cancelButton}
                                                </a>
                                                <button type="submit"
                                                    class="inline-flex items-center gap-2 px-6 py-2 bg-primary text-white text-sm font-medium rounded-lg hover:bg-primaryH focus:outline-none focus:ring-4 focus:ring-primary/20 transition-colors">
                                                    <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none"
                                                        viewBox="0 0 24 24" stroke="currentColor">
                                                        <path stroke-linecap="round" stroke-linejoin="round"
                                                            stroke-width="2" d="M12 6v6m0 0v6m0-6h6m-6 0H6" />
                                                    </svg>
                                                    ${submitButton}
                                                </button>
                                            </div>
                                        </form:form>
                                    </div>

                                    <!-- Time Validation Info -->
                                    <div class="bg-blue-50 border border-blue-200 rounded-lg p-4">
                                        <div class="flex items-start gap-3">
                                            <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-blue-600 mt-0.5"
                                                fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                                    d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                                            </svg>
                                            <div>
                                                <h4 class="text-sm font-medium text-blue-800">Time Selection Guidelines
                                                </h4>
                                                <ul class="mt-1 text-sm text-blue-700 space-y-1">
                                                    <li>• End time must be after start time</li>
                                                    <li>• Schedule blocks cannot overlap on the same day</li>
                                                    <li>• Minimum duration is 30 minutes</li>
                                                    <li>• Maximum duration is 12 hours</li>
                                                </ul>
                                            </div>
                                        </div>
                                    </div>
                                </div>

                                <!-- Right Column: Schedule Preview -->
                                <div class="lg:col-span-2 space-y-6">
                                    <div class="bg-white rounded-xl border border-border shadow-sm p-6">
                                        <h3 class="text-lg font-semibold text-ink mb-4">Schedule Preview</h3>

                                        <!-- Weekly Schedule Grid -->
                                        <div class="bg-soft rounded-xl border border-border overflow-hidden">
                                            <div class="grid grid-cols-8 gap-0">
                                                <!-- Time column header -->
                                                <div class="bg-soft p-3 border-r border-border">
                                                    <h4 class="text-xs font-semibold text-ink">Time</h4>
                                                </div>

                                                <!-- Weekday headers -->
                                                <c:set var="weekdays"
                                                    value="${[monday, tuesday, wednesday, thursday, friday, saturday, sunday]}" />
                                                <c:set var="weekdayValues"
                                                    value="${['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY']}" />

                                                <c:forEach items="${weekdayValues}" var="dayValue" varStatus="status">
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
                                                        <div class="p-1 border-r border-border min-h-[2rem] relative">
                                                            <!-- Existing schedules -->
                                                            <c:forEach items="${schedules}" var="schedule">
                                                                <c:if test="${schedule.weekday.name() == dayValue}">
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

                                                                        <div class="absolute inset-0 bg-primary/20 border-l-2 border-r-2 border-primary/40 rounded-none flex items-center justify-center cursor-pointer group hover:bg-primary/30 transition-colors
                                                        ${isFirstHour ? 'rounded-t-lg' : ''} 
                                                        ${isLastHour ? 'rounded-b-lg' : ''}"
                                                                            onclick="deleteSchedule('${schedule.id}')"
                                                                            title="Click to delete this schedule">
                                                                            <span
                                                                                class="text-xs font-medium text-primary text-center">
                                                                                ${reservedText} (${schedule.startTime} -
                                                                                ${schedule.endTime})
                                                                            </span>
                                                                        </div>
                                                                    </c:if>
                                                                </c:if>
                                                            </c:forEach>

                                                            <!-- New schedule preview (JavaScript will add this) -->
                                                            <div id="preview-${dayValue}-${hour}"
                                                                class="absolute inset-0 bg-green-200 border-l-2 border-r-2 border-green-400 rounded-none flex items-center justify-center hidden">
                                                                <span
                                                                    class="text-xs font-medium text-green-800 text-center">
                                                                    New (10:00 - 18:00)
                                                                </span>
                                                            </div>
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
                            // Real-time preview functionality
                            function updatePreview() {
                                const weekday = document.getElementById('weekday').value;
                                const startTime = document.getElementById('startTime').value;
                                const endTime = document.getElementById('endTime').value;

                                // Clear all previous previews
                                document.querySelectorAll('[id^="preview-"]').forEach(el => {
                                    el.classList.add('hidden');
                                });

                                if (weekday && startTime && endTime) {
                                    const startHour = parseInt(startTime.split(':')[0]);
                                    const endHour = parseInt(endTime.split(':')[0]);
                                    const startMinute = parseInt(startTime.split(':')[1]);
                                    const endMinute = parseInt(endTime.split(':')[1]);

                                    // Show preview for each hour in the range
                                    for (let hour = startHour; hour <= endHour; hour++) {
                                        const previewId = `preview-${weekday}-${hour}`;
                                        const previewEl = document.getElementById(previewId);

                                        if (previewEl) {
                                            previewEl.classList.remove('hidden');

                                            // Update text only for the first hour
                                            if (hour === startHour) {
                                                const span = previewEl.querySelector('span');
                                                if (span) {
                                                    span.textContent = `New (${startTime} - ${endTime})`;
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            function calculateDuration(startTime, endTime) {
                                if (!startTime || !endTime) return '';

                                const start = new Date('2000-01-01T' + startTime);
                                const end = new Date('2000-01-01T' + endTime);

                                if (end <= start) return 'Invalid time range';

                                const diffMs = end - start;
                                const diffHours = Math.floor(diffMs / (1000 * 60 * 60));
                                const diffMinutes = Math.floor((diffMs % (1000 * 60 * 60)) / (1000 * 60));

                                if (diffHours > 0 && diffMinutes > 0) {
                                    return `${diffHours}h ${diffMinutes}m`;
                                } else if (diffHours > 0) {
                                    return `${diffHours}h`;
                                } else {
                                    return `${diffMinutes}m`;
                                }
                            }

                            // Add event listeners
                            document.getElementById('weekday').addEventListener('change', updatePreview);
                            document.getElementById('startTime').addEventListener('change', updatePreview);
                            document.getElementById('endTime').addEventListener('change', updatePreview);

                            // Form validation
                            document.querySelector('form').addEventListener('submit', function (e) {
                                const weekday = document.getElementById('weekday').value;
                                const startTime = document.getElementById('startTime').value;
                                const endTime = document.getElementById('endTime').value;

                                if (!weekday) {
                                    alert('Please select a weekday');
                                    e.preventDefault();
                                    return false;
                                }

                                if (!startTime) {
                                    alert('Please select a start time');
                                    e.preventDefault();
                                    return false;
                                }

                                if (!endTime) {
                                    alert('Please select an end time');
                                    e.preventDefault();
                                    return false;
                                }

                                if (startTime && endTime) {
                                    const start = new Date('2000-01-01T' + startTime);
                                    const end = new Date('2000-01-01T' + endTime);

                                    if (end <= start) {
                                        e.preventDefault();
                                        alert('End time must be after start time');
                                        return false;
                                    }

                                    const diffMs = end - start;
                                    const diffMinutes = Math.floor(diffMs / (1000 * 60));

                                    if (diffMinutes < 30) {
                                        e.preventDefault();
                                        alert('Minimum duration is 30 minutes');
                                        return false;
                                    }

                                    if (diffMinutes > 720) { // 12 hours
                                        e.preventDefault();
                                        alert('Maximum duration is 12 hours');
                                        return false;
                                    }
                                }

                                return true;
                            });

                            // Initial preview update
                            updatePreview();

                            // Delete schedule functionality
                            let scheduleToDelete = null;

                            function deleteSchedule(scheduleId) {
                                console.log('deleteSchedule called with ID:', scheduleId);
                                scheduleToDelete = scheduleId;
                                const modal = document.getElementById('deleteModal');
                                if (modal) {
                                    modal.classList.remove('hidden');
                                    console.log('Modal shown');
                                } else {
                                    console.error('Modal not found');
                                }
                            }

                            function closeDeleteModal() {
                                console.log('closeDeleteModal called');
                                const modal = document.getElementById('deleteModal');
                                if (modal) {
                                    modal.classList.add('hidden');
                                }
                                scheduleToDelete = null;
                            }

                            // Make functions globally available
                            window.deleteSchedule = deleteSchedule;
                            window.closeDeleteModal = closeDeleteModal;

                            // Wait for DOM to be ready
                            document.addEventListener('DOMContentLoaded', function () {
                                console.log('DOM loaded, setting up delete functionality');
                                const confirmDeleteBtn = document.getElementById('confirmDeleteBtn');
                                console.log('Confirm delete button found:', confirmDeleteBtn);

                                if (confirmDeleteBtn) {
                                    confirmDeleteBtn.addEventListener('click', function () {
                                        console.log('Confirm delete button clicked, scheduleToDelete:', scheduleToDelete);
                                        if (scheduleToDelete) {
                                            console.log('Creating delete form for schedule:', scheduleToDelete);
                                            // Create a form to submit DELETE request
                                            const form = document.createElement('form');
                                            form.method = 'POST';
                                            form.action = '/schedules/' + scheduleToDelete;

                                            // Add CSRF token if needed
                                            const csrfToken = document.querySelector('meta[name="_csrf"]');
                                            if (csrfToken) {
                                                const csrfInput = document.createElement('input');
                                                csrfInput.type = 'hidden';
                                                csrfInput.name = '_csrf';
                                                csrfInput.value = csrfToken.getAttribute('content');
                                                form.appendChild(csrfInput);
                                            }

                                            // Add method override for DELETE
                                            const methodInput = document.createElement('input');
                                            methodInput.type = 'hidden';
                                            methodInput.name = '_method';
                                            methodInput.value = 'DELETE';
                                            form.appendChild(methodInput);

                                            // Add source parameter
                                            const fromInput = document.createElement('input');
                                            fromInput.type = 'hidden';
                                            fromInput.name = 'from';
                                            fromInput.value = 'create';
                                            form.appendChild(fromInput);

                                            document.body.appendChild(form);
                                            console.log('Submitting delete form');
                                            form.submit();
                                        } else {
                                            console.error('No schedule ID to delete');
                                        }
                                    });
                                } else {
                                    console.error('Confirm delete button not found');
                                }
                            });
                        </script>

                        <!-- Delete Confirmation Modal -->
                        <div id="deleteModal" class="fixed inset-0 z-50 hidden">
                            <div class="fixed inset-0 bg-black/50" onclick="closeDeleteModal()"></div>
                            <div
                                class="relative mx-auto mt-28 w-[92%] max-w-md rounded-2xl bg-white shadow-xl border border-border">
                                <div class="p-6">
                                    <div class="flex gap-3">
                                        <div class="shrink-0 rounded-full p-2 bg-red-50">
                                            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24"
                                                class="h-6 w-6 text-red-600" fill="none" stroke="currentColor"
                                                stroke-width="1.8">
                                                <path stroke-linecap="round" stroke-linejoin="round"
                                                    d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-2.5L13.732 4c-.77-.833-1.964-.833-2.732 0L3.732 16.5c-.77.833.192 2.5 1.732 2.5z" />
                                            </svg>
                                        </div>
                                        <div>
                                            <h3 class="text-lg font-semibold">Confirm Deletion</h3>
                                            <p class="mt-1 text-sm text-muted">${deleteConfirm}</p>
                                        </div>
                                    </div>
                                    <div class="mt-6 flex justify-end gap-2">
                                        <button onclick="closeDeleteModal()"
                                            class="px-4 py-2 text-sm font-medium text-muted hover:text-ink transition-colors">
                                            Cancel
                                        </button>
                                        <button id="confirmDeleteBtn"
                                            class="px-4 py-2 bg-red-600 text-white text-sm font-medium rounded-lg hover:bg-red-700 focus:outline-none focus:ring-4 focus:ring-red/20 transition-colors">
                                            ${deleteButton}
                                        </button>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </paw:appLayout>