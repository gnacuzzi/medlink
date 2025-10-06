<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<%@ attribute name="appointmentDuration" required="false" %>
<%@ attribute name="editHref"     required="false" %>
<%@ attribute name="editText"     required="false" %>

<section class="rounded-2xl border border-border bg-soft shadow-sm">
    <div class="px-5 py-3 border-b border-border flex items-center justify-between">
        <div class="flex items-center gap-2">
            <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-primary" fill="none" viewBox="0 0 24 24" stroke="currentColor" aria-hidden="true">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                      d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"/>
            </svg>
            <h3 class="text-base font-semibold text-ink">
                <spring:message code="appointmentinfo.title" text="Información de citas"/>
            </h3>
        </div>
        <c:if test="${not empty editHref and not empty editText}">
            <a href="<c:url value='${editHref}'/>"
               class="flex items-center gap-1.5 px-3 py-1.5 text-xs font-medium rounded-lg bg-primary text-white hover:bg-primaryLight transition-colors">
                <svg xmlns="http://www.w3.org/2000/svg" class="h-3.5 w-3.5" fill="none" viewBox="0 0 24 24" stroke="currentColor" aria-hidden="true">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" 
                          d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"/>
                </svg>
                <c:out value="${editText}"/>
            </a>
        </c:if>
    </div>

    <div class="p-6 grid grid-cols-1 md:grid-cols-2 gap-x-12 gap-y-6">
        <div class="space-y-6">
            <div>
                <div class="text-muted text-sm"><spring:message code="appointmentinfo.field.duration" text="Duración por cita"/></div>
                <div class="text-ink font-semibold">
                    <c:choose>
                        <c:when test="${appointmentDuration != null and not empty appointmentDuration}">
                            <c:set var="timeStr" value="${appointmentDuration}" />
                            <c:set var="hourStr" value="${fn:substringBefore(timeStr, ':')}" />
                            <c:set var="minuteStr" value="${fn:substringAfter(timeStr, ':')}" />
                            <c:set var="hours" value="${fn:substring(hourStr, 0, 2)}" />
                            <c:set var="minutes" value="${fn:substring(minuteStr, 0, 2)}" />
                            
                            <!-- Convert to numbers to remove leading zeros -->
                            <c:set var="hoursNum" value="${hours + 0}" />
                            <c:set var="minutesNum" value="${minutes + 0}" />
                            
                            <c:choose>
                                <c:when test="${hoursNum > 0}">
                                    ${hoursNum} 
                                    <c:choose>
                                        <c:when test="${hoursNum == 1}">
                                            <spring:message code="appointment.duration.hour" text="hora" />
                                        </c:when>
                                        <c:otherwise>
                                            <spring:message code="appointment.duration.hours" text="horas" />
                                        </c:otherwise>
                                    </c:choose>
                                    <c:if test="${minutesNum > 0}">
                                        ${minutesNum} 
                                        <c:choose>
                                            <c:when test="${minutesNum == 1}">
                                                <spring:message code="appointment.duration.minute" text="minuto" />
                                            </c:when>
                                            <c:otherwise>
                                                <spring:message code="appointment.duration.minutes" text="minutos" />
                                            </c:otherwise>
                                        </c:choose>
                                    </c:if>
                                </c:when>
                                <c:otherwise>
                                    ${minutesNum} 
                                    <c:choose>
                                        <c:when test="${minutesNum == 1}">
                                            <spring:message code="appointment.duration.minute" text="minuto" />
                                        </c:when>
                                        <c:otherwise>
                                            <spring:message code="appointment.duration.minutes" text="minutos" />
                                        </c:otherwise>
                                    </c:choose>
                                </c:otherwise>
                            </c:choose>
                        </c:when>
                        <c:otherwise>
                            <span class="text-muted">-</span>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>

        <div class="space-y-6">
            <div>
                <div class="text-muted text-sm"></div>
                <div class="text-ink font-semibold">
                </div>
            </div>
        </div>
    </div>
</section>
