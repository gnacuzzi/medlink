<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<%@ attribute name="schedules" required="true" type="java.util.List" %>
<%@ attribute name="showPreview" required="false" type="java.lang.Boolean" %>
<%@ attribute name="onScheduleClick" required="false" %>
<%@ attribute name="scheduleClickable" required="false" type="java.lang.Boolean" %>
<%@ attribute name="reservedText" required="true" %>
<%@ attribute name="startTimeLabel" required="true" %>

<!-- Weekday translations -->
<spring:message code="weekday.monday" var="monday" />
<spring:message code="weekday.tuesday" var="tuesday" />
<spring:message code="weekday.wednesday" var="wednesday" />
<spring:message code="weekday.thursday" var="thursday" />
<spring:message code="weekday.friday" var="friday" />
<spring:message code="weekday.saturday" var="saturday" />
<spring:message code="weekday.sunday" var="sunday" />

<div class="bg-white rounded-xl border border-border shadow-sm overflow-hidden">
    <div class="grid grid-cols-8 gap-0">
        <!-- Time column header -->
        <div class="bg-soft p-4 border-r border-border flex items-center justify-center">
            <h3 class="text-sm font-semibold text-ink">${startTimeLabel}</h3>
        </div>

        <!-- Weekday headers -->
        <c:set var="weekdays" value="${[monday, tuesday, wednesday, thursday, friday, saturday, sunday]}" />
        <c:set var="weekdayValues" value="${['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY']}" />

        <c:forEach items="${weekdayValues}" var="dayValue" varStatus="status">
            <div class="bg-soft p-4 border-r border-border flex items-center justify-center">
                <h3 class="text-sm font-semibold text-ink">${weekdays[status.index]}</h3>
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
                    <!-- Existing schedules -->
                    <c:forEach items="${schedules}" var="schedule">
                        <c:if test="${schedule.weekday.name() == dayValue}">
                            <c:set var="scheduleStartHour" value="${schedule.startTime.hour}" />
                            <c:set var="scheduleEndHour" value="${schedule.endTime.hour}" />
                            <c:set var="scheduleStartMinute" value="${schedule.startTime.minute}" />
                            <c:set var="scheduleEndMinute" value="${schedule.endTime.minute}" />

                            <!-- Check if this hour is within the schedule range -->
                            <c:if test="${(hour > scheduleStartHour or (hour == scheduleStartHour and scheduleStartMinute == 0)) and hour < scheduleEndHour}">
                                <c:set var="isFirstHour" value="${hour == scheduleStartHour}" />
                                <c:set var="isLastHour" value="${hour == (scheduleEndHour - 1)}" />

                                <div class="absolute inset-0 bg-primary/20 border-l-2 border-r-2 border-primary/40 rounded-none flex items-center justify-center transition-colors
                                    ${scheduleClickable ? 'cursor-pointer group hover:bg-primary/30' : ''}
                                    ${isFirstHour ? 'rounded-t-lg' : ''} 
                                    ${isLastHour ? 'rounded-b-lg' : ''}"
                                    <c:if test="${scheduleClickable and not empty onScheduleClick}">
                                        onclick="${onScheduleClick}('${schedule.id}')"
                                        title="Click to ${onScheduleClick == 'deleteSchedule' ? 'delete' : 'interact with'} this schedule"
                                    </c:if>>
                                    <span class="text-xs font-medium text-primary text-center">
                                        ${reservedText} (${schedule.startTime} - ${schedule.endTime})
                                    </span>
                                </div>
                            </c:if>
                        </c:if>
                    </c:forEach>

                    <!-- New schedule preview (for create form) -->
                    <c:if test="${showPreview}">
                        <div id="preview-${dayValue}-${hour}"
                            class="absolute inset-0 bg-green-200 border-l-2 border-r-2 border-green-400 rounded-none flex items-center justify-center hidden">
                            <span class="text-xs font-medium text-green-800 text-center">
                                New (10:00 - 18:00)
                            </span>
                        </div>
                    </c:if>
                </div>
            </c:forEach>
        </div>
    </c:forEach>
</div>
