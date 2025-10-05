<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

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

<spring:message code="weekday.monday" var="monday" />
<spring:message code="weekday.tuesday" var="tuesday" />
<spring:message code="weekday.wednesday" var="wednesday" />
<spring:message code="weekday.thursday" var="thursday" />
<spring:message code="weekday.friday" var="friday" />
<spring:message code="weekday.saturday" var="saturday" />
<spring:message code="weekday.sunday" var="sunday" />

    <c:url value="/" var="backUrl" />
    <c:url value="/schedules/create" var="createUrl" />
    <c:url value="/schedules" var="schedulesBaseUrl" />

                            <sec:authorize access="hasRole('PATIENT')" var="isPatientRole"/>
                            <paw:appLayout pageTitle="${scheduleTitle}" pageSubtitle="${scheduleSubtitle}"
                                activeNav="schedules" ractionHref="${createUrl}"
                                ractionText="${createNewSchedule}" isPatient="${isPatientRole}">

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

                    <paw:weeklyScheduleGrid 
                        schedules="${schedules}" 
                        scheduleClickable="true" 
                        onScheduleClick="deleteSchedule" 
                        reservedText="${reservedText}" 
                        startTimeLabel="${startTimeLabel}" />

                     <paw:scheduleList 
                         schedules="${schedules}" 
                         actionsLabel="${actionsLabel}" 
                         deleteButton="${deleteButton}" />
                                </div>

                                <paw:deleteScheduleModal 
                                    deleteConfirm="${deleteConfirm}" 
                                    deleteButton="${deleteButton}"
                                    schedulesBaseUrl="${schedulesBaseUrl}" />
                            </paw:appLayout>