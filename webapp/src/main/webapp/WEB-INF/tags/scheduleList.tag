<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<%@ attribute name="schedules" required="true" type="java.util.List" %>
<%@ attribute name="actionsLabel" required="true" %>
<%@ attribute name="deleteButton" required="true" %>

<!-- Weekday translations -->
<spring:message code="weekday.monday" var="monday" />
<spring:message code="weekday.tuesday" var="tuesday" />
<spring:message code="weekday.wednesday" var="wednesday" />
<spring:message code="weekday.thursday" var="thursday" />
<spring:message code="weekday.friday" var="friday" />
<spring:message code="weekday.saturday" var="saturday" />
<spring:message code="weekday.sunday" var="sunday" />

<!-- Weekday abbreviations -->
<spring:message code="weekday.monday.short" var="mondayShort" />
<spring:message code="weekday.tuesday.short" var="tuesdayShort" />
<spring:message code="weekday.wednesday.short" var="wednesdayShort" />
<spring:message code="weekday.thursday.short" var="thursdayShort" />
<spring:message code="weekday.friday.short" var="fridayShort" />
<spring:message code="weekday.saturday.short" var="saturdayShort" />
<spring:message code="weekday.sunday.short" var="sundayShort" />

<c:if test="${not empty schedules}">
    <div class="bg-white rounded-xl border border-border shadow-sm p-6">
        <h3 class="text-lg font-semibold text-ink mb-4">${actionsLabel}</h3>
        <div class="space-y-3">
            <c:forEach items="${schedules}" var="schedule">
                <div class="flex items-center justify-between p-4 bg-soft rounded-lg border border-border">
                    <div class="flex items-center gap-4">
                        <div class="w-12 h-12 bg-primary/10 rounded-full flex items-center justify-center">
                            <span class="text-primary font-semibold text-sm">
                                <c:choose>
                                    <c:when test="${schedule.weekday.name() == 'MONDAY'}">${mondayShort}</c:when>
                                    <c:when test="${schedule.weekday.name() == 'TUESDAY'}">${tuesdayShort}</c:when>
                                    <c:when test="${schedule.weekday.name() == 'WEDNESDAY'}">${wednesdayShort}</c:when>
                                    <c:when test="${schedule.weekday.name() == 'THURSDAY'}">${thursdayShort}</c:when>
                                    <c:when test="${schedule.weekday.name() == 'FRIDAY'}">${fridayShort}</c:when>
                                    <c:when test="${schedule.weekday.name() == 'SATURDAY'}">${saturdayShort}</c:when>
                                    <c:when test="${schedule.weekday.name() == 'SUNDAY'}">${sundayShort}</c:when>
                                </c:choose>
                            </span>
                        </div>
                        <div>
                            <h4 class="font-medium text-ink">
                                <c:choose>
                                    <c:when test="${schedule.weekday.name() == 'MONDAY'}">${monday}</c:when>
                                    <c:when test="${schedule.weekday.name() == 'TUESDAY'}">${tuesday}</c:when>
                                    <c:when test="${schedule.weekday.name() == 'WEDNESDAY'}">${wednesday}</c:when>
                                    <c:when test="${schedule.weekday.name() == 'THURSDAY'}">${thursday}</c:when>
                                    <c:when test="${schedule.weekday.name() == 'FRIDAY'}">${friday}</c:when>
                                    <c:when test="${schedule.weekday.name() == 'SATURDAY'}">${saturday}</c:when>
                                    <c:when test="${schedule.weekday.name() == 'SUNDAY'}">${sunday}</c:when>
                                </c:choose>
                            </h4>
                            <p class="text-sm text-muted">${schedule.startTime} - ${schedule.endTime}</p>
                        </div>
                    </div>
                    <div class="flex gap-2">
                        <button onclick="deleteSchedule('${schedule.id}')"
                            class="inline-flex items-center gap-2 px-3 py-2 bg-red-50 text-red-600 text-sm font-medium rounded-lg hover:bg-red-100 focus:outline-none focus:ring-4 focus:ring-red/20 transition-colors">
                            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                    d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                            </svg>
                            ${deleteButton}
                        </button>
                    </div>
                </div>
            </c:forEach>
        </div>
    </div>
</c:if>
