<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
    <%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
        <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
            <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
                <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
                    <%@ taglib prefix="fmt" uri="http://www.springframework.org/tags/form" %>

                        <spring:message code="schedule.title" var="scheduleTitle" />
                        <spring:message code="schedule.subtitle" var="scheduleSubtitle" />
                        <spring:message code="schedule.create.new" var="createNewSchedule" />
                        <spring:message code="schedule.weekday" var="weekdayLabel" />
                        <spring:message code="schedule.startTime" var="startTimeLabel" />
                        <spring:message code="schedule.endTime" var="endTimeLabel" />
                        <spring:message code="schedule.actions" var="actionsLabel" />
                        <spring:message code="schedule.noSchedules" var="noSchedules" />
                        <spring:message code="schedule.noSchedules.description" var="noSchedulesDesc" />
                        <spring:message code="schedule.delete.confirm" var="deleteConfirm" />
                        <spring:message code="schedule.delete.button" var="deleteButton" />
                        <spring:message code="schedule.reserved" var="reservedText" />

                        <!-- Weekday translations -->
                        <spring:message code="weekday.monday" var="monday" />
                        <spring:message code="weekday.tuesday" var="tuesday" />
                        <spring:message code="weekday.wednesday" var="wednesday" />
                        <spring:message code="weekday.thursday" var="thursday" />
                        <spring:message code="weekday.friday" var="friday" />
                        <spring:message code="weekday.saturday" var="saturday" />
                        <spring:message code="weekday.sunday" var="sunday" />

                        <c:url value="/" var="backUrl" />
                        <c:url value="/schedules/create" var="createUrl" />

                        <paw:appLayout pageTitle="${scheduleTitle}" pageSubtitle="${scheduleSubtitle}"
                            activeNav="schedules" backHref="${backUrl}" ractionHref="${createUrl}"
                            ractionText="${createNewSchedule}" isPatient="false">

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

                                <!-- Weekly Schedule Grid -->
                                <c:choose>
                                    <c:when test="${not empty schedules}">
                                        <div class="bg-white rounded-xl border border-border shadow-sm overflow-hidden">
                                            <div class="grid grid-cols-8 gap-0">
                                                <!-- Time column header -->
                                                <div class="bg-soft p-4 border-r border-border">
                                                    <h3 class="text-sm font-semibold text-ink">${startTimeLabel}</h3>
                                                </div>

                                                <!-- Weekday headers -->
                                                <c:set var="weekdays"
                                                    value="${[monday, tuesday, wednesday, thursday, friday, saturday, sunday]}" />
                                                <c:set var="weekdayValues"
                                                    value="${['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY']}" />

                                                <c:forEach items="${weekdayValues}" var="dayValue" varStatus="status">
                                                    <div class="bg-soft p-4 border-r border-border text-center">
                                                        <h3 class="text-sm font-semibold text-ink">
                                                            ${weekdays[status.index]}</h3>
                                                    </div>
                                                </c:forEach>
                                            </div>

                                            <!-- Schedule slots -->
                                            <c:forEach begin="6" end="22" var="hour">
                                                <div class="grid grid-cols-8 gap-0 border-t border-border">
                                                    <!-- Time label -->
                                                    <div class="bg-soft p-3 border-r border-border text-center">
                                                        <span class="text-xs text-muted">${hour}:00</span>
                                                    </div>

                                                    <!-- Schedule cells for each day -->
                                                    <c:forEach items="${weekdayValues}" var="dayValue">
                                                        <div class="p-1 border-r border-border min-h-[3rem] relative">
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

                                                                        <div class="absolute inset-0 bg-primary/20 border-l-2 border-r-2 border-primary/40 rounded-none cursor-pointer group hover:bg-primary/30 transition-colors flex items-center justify-center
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
                                                        </div>
                                                    </c:forEach>
                                                </div>
                                            </c:forEach>
                                        </div>

                                        <!-- Schedule List (Alternative view) -->
                                        <div class="bg-white rounded-xl border border-border shadow-sm p-6">
                                            <h3 class="text-lg font-semibold text-ink mb-4">${actionsLabel}</h3>
                                            <div class="space-y-3">
                                                <c:forEach items="${schedules}" var="schedule">
                                                    <div
                                                        class="flex items-center justify-between p-4 bg-soft rounded-lg border border-border">
                                                        <div class="flex items-center gap-4">
                                                            <div
                                                                class="w-12 h-12 bg-primary/10 rounded-full flex items-center justify-center">
                                                                <span class="text-primary font-semibold text-sm">
                                                                    ${fn:substring(schedule.weekday.name(), 0, 3)}
                                                                </span>
                                                            </div>
                                                            <div>
                                                                <h4 class="font-medium text-ink">
                                                                    <c:choose>
                                                                        <c:when
                                                                            test="${schedule.weekday.name() == 'MONDAY'}">
                                                                            ${monday}</c:when>
                                                                        <c:when
                                                                            test="${schedule.weekday.name() == 'TUESDAY'}">
                                                                            ${tuesday}</c:when>
                                                                        <c:when
                                                                            test="${schedule.weekday.name() == 'WEDNESDAY'}">
                                                                            ${wednesday}</c:when>
                                                                        <c:when
                                                                            test="${schedule.weekday.name() == 'THURSDAY'}">
                                                                            ${thursday}</c:when>
                                                                        <c:when
                                                                            test="${schedule.weekday.name() == 'FRIDAY'}">
                                                                            ${friday}</c:when>
                                                                        <c:when
                                                                            test="${schedule.weekday.name() == 'SATURDAY'}">
                                                                            ${saturday}</c:when>
                                                                        <c:when
                                                                            test="${schedule.weekday.name() == 'SUNDAY'}">
                                                                            ${sunday}</c:when>
                                                                    </c:choose>
                                                                </h4>
                                                                <p class="text-sm text-muted">${schedule.startTime} -
                                                                    ${schedule.endTime}</p>
                                                            </div>
                                                        </div>
                                                        <div class="flex gap-2">
                                                            <button onclick="deleteSchedule('${schedule.id}')"
                                                                class="inline-flex items-center gap-2 px-3 py-2 bg-red-50 text-red-600 text-sm font-medium rounded-lg hover:bg-red-100 focus:outline-none focus:ring-4 focus:ring-red/20 transition-colors">
                                                                <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4"
                                                                    fill="none" viewBox="0 0 24 24"
                                                                    stroke="currentColor">
                                                                    <path stroke-linecap="round" stroke-linejoin="round"
                                                                        stroke-width="2"
                                                                        d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                                                                </svg>
                                                                ${deleteButton}
                                                            </button>
                                                        </div>
                                                    </div>
                                                </c:forEach>
                                            </div>
                                        </div>
                                    </c:when>

                                    <c:otherwise>
                                        <!-- Empty State -->
                                        <div class="text-center py-12">
                                            <div
                                                class="w-16 h-16 bg-soft rounded-full flex items-center justify-center mx-auto mb-4">
                                                <svg xmlns="http://www.w3.org/2000/svg" class="h-8 w-8 text-muted"
                                                    fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                    <path stroke-linecap="round" stroke-linejoin="round"
                                                        stroke-width="2"
                                                        d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
                                                </svg>
                                            </div>
                                            <h3 class="text-lg font-semibold text-ink mb-2">${noSchedules}</h3>
                                            <p class="text-muted mb-6">${noSchedulesDesc}</p>
                                            <a href="${createUrl}"
                                                class="inline-flex items-center gap-2 px-4 py-2 bg-primary text-white text-sm font-medium rounded-lg hover:bg-primaryH focus:outline-none focus:ring-4 focus:ring-primary/20 transition-colors">
                                                <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none"
                                                    viewBox="0 0 24 24" stroke="currentColor">
                                                    <path stroke-linecap="round" stroke-linejoin="round"
                                                        stroke-width="2" d="M12 6v6m0 0v6m0-6h6m-6 0H6" />
                                                </svg>
                                                ${createNewSchedule}
                                            </a>
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                            </div>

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

                            <script>
                                let scheduleToDelete = null;

                                function deleteSchedule(scheduleId) {
                                    scheduleToDelete = scheduleId;
                                    document.getElementById('deleteModal').classList.remove('hidden');
                                }

                                function closeDeleteModal() {
                                    document.getElementById('deleteModal').classList.add('hidden');
                                    scheduleToDelete = null;
                                }

                                document.getElementById('confirmDeleteBtn').addEventListener('click', function () {
                                    if (scheduleToDelete) {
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
                                        fromInput.value = 'schedules';
                                        form.appendChild(fromInput);

                                        document.body.appendChild(form);
                                        form.submit();
                                    }
                                });
                            </script>
                        </paw:appLayout>