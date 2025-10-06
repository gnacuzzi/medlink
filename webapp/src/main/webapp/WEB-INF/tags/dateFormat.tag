<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<%@ attribute name="date" required="true" %>
<%@ attribute name="type" required="false" %>

<spring:message code="settings.currentLanguage" var="currentLanguage" />

<c:choose>
    <c:when test="${date.getClass().simpleName == 'String'}">
        <c:set var="dateStr" value="${date}" />
        <c:choose>
            <c:when test="${fn:contains(dateStr, 'T')}">
                <c:set var="datePart" value="${fn:substringBefore(dateStr, 'T')}" />
                <c:set var="timePart" value="${fn:substringAfter(dateStr, 'T')}" />
                <c:set var="year" value="${fn:substring(datePart, 0, 4)}" />
                <c:set var="month" value="${fn:substring(datePart, 5, 7)}" />
                <c:set var="day" value="${fn:substring(datePart, 8, 10)}" />
                <c:set var="hour" value="${fn:substring(timePart, 0, 2)}" />
                <c:set var="minute" value="${fn:substring(timePart, 3, 5)}" />
                
                <c:choose>
                    <c:when test="${type == 'date'}">
                        <c:choose>
                            <c:when test="${currentLanguage == 'Spanish'}">
                                ${day}/${month}/${year}
                            </c:when>
                            <c:otherwise>
                                ${month}/${day}/${year}
                            </c:otherwise>
                        </c:choose>
                    </c:when>
                    <c:when test="${type == 'time'}">
                        ${hour}:${minute} hs
                    </c:when>
                    <c:when test="${type == 'datetime'}">
                        <c:choose>
                            <c:when test="${currentLanguage == 'Spanish'}">
                                ${day}/${month}/${year} ${hour}:${minute} hs
                            </c:when>
                            <c:otherwise>
                                ${month}/${day}/${year} ${hour}:${minute} hs
                            </c:otherwise>
                        </c:choose>
                    </c:when>
                    <c:when test="${type == 'date-long'}">
                        <c:choose>
                            <c:when test="${currentLanguage == 'Spanish'}">
                                ${day} de 
                                <c:choose>
                                    <c:when test="${month == '01'}">Enero</c:when>
                                    <c:when test="${month == '02'}">Febrero</c:when>
                                    <c:when test="${month == '03'}">Marzo</c:when>
                                    <c:when test="${month == '04'}">Abril</c:when>
                                    <c:when test="${month == '05'}">Mayo</c:when>
                                    <c:when test="${month == '06'}">Junio</c:when>
                                    <c:when test="${month == '07'}">Julio</c:when>
                                    <c:when test="${month == '08'}">Agosto</c:when>
                                    <c:when test="${month == '09'}">Septiembre</c:when>
                                    <c:when test="${month == '10'}">Octubre</c:when>
                                    <c:when test="${month == '11'}">Noviembre</c:when>
                                    <c:when test="${month == '12'}">Diciembre</c:when>
                                </c:choose>
                                del ${year}
                            </c:when>
                            <c:otherwise>
                                <c:choose>
                                    <c:when test="${month == '01'}">January</c:when>
                                    <c:when test="${month == '02'}">February</c:when>
                                    <c:when test="${month == '03'}">March</c:when>
                                    <c:when test="${month == '04'}">April</c:when>
                                    <c:when test="${month == '05'}">May</c:when>
                                    <c:when test="${month == '06'}">June</c:when>
                                    <c:when test="${month == '07'}">July</c:when>
                                    <c:when test="${month == '08'}">August</c:when>
                                    <c:when test="${month == '09'}">September</c:when>
                                    <c:when test="${month == '10'}">October</c:when>
                                    <c:when test="${month == '11'}">November</c:when>
                                    <c:when test="${month == '12'}">December</c:when>
                                </c:choose>
                                ${day}, ${year}
                            </c:otherwise>
                        </c:choose>
                    </c:when>
                    <c:when test="${type == 'time-long'}">
                        <c:choose>
                            <c:when test="${hour > 0}">
                                ${hour} <spring:message code="appointment.duration.hours" text="horas" />
                                <c:if test="${minute > 0}">
                                    ${minute} <spring:message code="appointment.duration.minutes" text="minutos" />
                                </c:if>
                            </c:when>
                            <c:otherwise>
                                ${minute} <spring:message code="appointment.duration.minutes" text="minutos" />
                            </c:otherwise>
                        </c:choose>
                    </c:when>
                    <c:when test="${type == 'datetime-long'}">
                        <c:choose>
                            <c:when test="${currentLanguage == 'Spanish'}">
                                ${day} de 
                                <c:choose>
                                    <c:when test="${month == '01'}">enero</c:when>
                                    <c:when test="${month == '02'}">febrero</c:when>
                                    <c:when test="${month == '03'}">marzo</c:when>
                                    <c:when test="${month == '04'}">abril</c:when>
                                    <c:when test="${month == '05'}">mayo</c:when>
                                    <c:when test="${month == '06'}">junio</c:when>
                                    <c:when test="${month == '07'}">julio</c:when>
                                    <c:when test="${month == '08'}">agosto</c:when>
                                    <c:when test="${month == '09'}">septiembre</c:when>
                                    <c:when test="${month == '10'}">octubre</c:when>
                                    <c:when test="${month == '11'}">noviembre</c:when>
                                    <c:when test="${month == '12'}">diciembre</c:when>
                                </c:choose>
                                del ${year} a las ${hour}:${minute} hs
                            </c:when>
                            <c:otherwise>
                                <c:choose>
                                    <c:when test="${month == '01'}">January</c:when>
                                    <c:when test="${month == '02'}">February</c:when>
                                    <c:when test="${month == '03'}">March</c:when>
                                    <c:when test="${month == '04'}">April</c:when>
                                    <c:when test="${month == '05'}">May</c:when>
                                    <c:when test="${month == '06'}">June</c:when>
                                    <c:when test="${month == '07'}">July</c:when>
                                    <c:when test="${month == '08'}">August</c:when>
                                    <c:when test="${month == '09'}">September</c:when>
                                    <c:when test="${month == '10'}">October</c:when>
                                    <c:when test="${month == '11'}">November</c:when>
                                    <c:when test="${month == '12'}">December</c:when>
                                </c:choose>
                                ${day}, ${year} at ${hour}:${minute} hs
                            </c:otherwise>
                        </c:choose>
                    </c:when>
                    <c:otherwise>
                        <c:choose>
                            <c:when test="${currentLanguage == 'Spanish'}">
                                ${day}/${month}/${year} ${hour}:${minute} hs
                            </c:when>
                            <c:otherwise>
                                ${month}/${day}/${year} ${hour}:${minute} hs
                            </c:otherwise>
                        </c:choose>
                    </c:otherwise>
                </c:choose>
            </c:when>
            <c:otherwise>
                <c:out value="${date}" />
            </c:otherwise>
        </c:choose>
    </c:when>
    <c:otherwise>
        <c:choose>
            <c:when test="${type == 'date'}">
                <c:choose>
                        <c:when test="${currentLanguage == 'Spanish'}">
                        ${date.dayOfMonth}/${date.monthValue}/${date.year}
                    </c:when>
                    <c:otherwise>
                        ${date.monthValue}/${date.dayOfMonth}/${date.year}
                    </c:otherwise>
                </c:choose>
            </c:when>
            <c:when test="${type == 'time'}">
                ${date.hour}:${date.minute < 10 ? '0' : ''}${date.minute} hs
            </c:when>
            <c:when test="${type == 'datetime'}">
                <c:choose>
                        <c:when test="${currentLanguage == 'Spanish'}">
                        ${date.dayOfMonth}/${date.monthValue}/${date.year} ${date.hour}:${date.minute < 10 ? '0' : ''}${date.minute} hs
                    </c:when>
                    <c:otherwise>
                        ${date.monthValue}/${date.dayOfMonth}/${date.year} ${date.hour}:${date.minute < 10 ? '0' : ''}${date.minute} hs
                    </c:otherwise>
                </c:choose>
            </c:when>
            <c:when test="${type == 'date-long'}">
                <c:choose>
                        <c:when test="${currentLanguage == 'Spanish'}">
                        ${date.dayOfMonth} de 
                        <c:choose>
                            <c:when test="${date.monthValue == 1}">enero</c:when>
                            <c:when test="${date.monthValue == 2}">febrero</c:when>
                            <c:when test="${date.monthValue == 3}">marzo</c:when>
                            <c:when test="${date.monthValue == 4}">abril</c:when>
                            <c:when test="${date.monthValue == 5}">mayo</c:when>
                            <c:when test="${date.monthValue == 6}">junio</c:when>
                            <c:when test="${date.monthValue == 7}">julio</c:when>
                            <c:when test="${date.monthValue == 8}">agosto</c:when>
                            <c:when test="${date.monthValue == 9}">septiembre</c:when>
                            <c:when test="${date.monthValue == 10}">octubre</c:when>
                            <c:when test="${date.monthValue == 11}">noviembre</c:when>
                            <c:when test="${date.monthValue == 12}">diciembre</c:when>
                        </c:choose>
                        del ${date.year}
                    </c:when>
                    <c:otherwise>
                        <c:choose>
                            <c:when test="${date.monthValue == 1}">January</c:when>
                            <c:when test="${date.monthValue == 2}">February</c:when>
                            <c:when test="${date.monthValue == 3}">March</c:when>
                            <c:when test="${date.monthValue == 4}">April</c:when>
                            <c:when test="${date.monthValue == 5}">May</c:when>
                            <c:when test="${date.monthValue == 6}">June</c:when>
                            <c:when test="${date.monthValue == 7}">July</c:when>
                            <c:when test="${date.monthValue == 8}">August</c:when>
                            <c:when test="${date.monthValue == 9}">September</c:when>
                            <c:when test="${date.monthValue == 10}">October</c:when>
                            <c:when test="${date.monthValue == 11}">November</c:when>
                            <c:when test="${date.monthValue == 12}">December</c:when>
                        </c:choose>
                        ${date.dayOfMonth}, ${date.year}
                    </c:otherwise>
                </c:choose>
            </c:when>
            <c:when test="${type == 'time-long'}">
                <c:choose>
                    <c:when test="${date.hour > 0}">
                        ${date.hour} <spring:message code="appointment.duration.hours" text="horas" />
                        <c:if test="${date.minute > 0}">
                            ${date.minute} <spring:message code="appointment.duration.minutes" text="minutos" />
                        </c:if>
                    </c:when>
                    <c:otherwise>
                        ${date.minute} <spring:message code="appointment.duration.minutes" text="minutos" />
                    </c:otherwise>
                </c:choose>
            </c:when>
            <c:when test="${type == 'datetime-long'}">
                <c:choose>
                        <c:when test="${currentLanguage == 'Spanish'}">
                        ${date.dayOfMonth} de 
                        <c:choose>
                            <c:when test="${date.monthValue == 1}">enero</c:when>
                            <c:when test="${date.monthValue == 2}">febrero</c:when>
                            <c:when test="${date.monthValue == 3}">marzo</c:when>
                            <c:when test="${date.monthValue == 4}">abril</c:when>
                            <c:when test="${date.monthValue == 5}">mayo</c:when>
                            <c:when test="${date.monthValue == 6}">junio</c:when>
                            <c:when test="${date.monthValue == 7}">julio</c:when>
                            <c:when test="${date.monthValue == 8}">agosto</c:when>
                            <c:when test="${date.monthValue == 9}">septiembre</c:when>
                            <c:when test="${date.monthValue == 10}">octubre</c:when>
                            <c:when test="${date.monthValue == 11}">noviembre</c:when>
                            <c:when test="${date.monthValue == 12}">diciembre</c:when>
                        </c:choose>
                        del ${date.year} a las ${date.hour}:${date.minute < 10 ? '0' : ''}${date.minute} hs
                    </c:when>
                    <c:otherwise>
                        <c:choose>
                            <c:when test="${date.monthValue == 1}">January</c:when>
                            <c:when test="${date.monthValue == 2}">February</c:when>
                            <c:when test="${date.monthValue == 3}">March</c:when>
                            <c:when test="${date.monthValue == 4}">April</c:when>
                            <c:when test="${date.monthValue == 5}">May</c:when>
                            <c:when test="${date.monthValue == 6}">June</c:when>
                            <c:when test="${date.monthValue == 7}">July</c:when>
                            <c:when test="${date.monthValue == 8}">August</c:when>
                            <c:when test="${date.monthValue == 9}">September</c:when>
                            <c:when test="${date.monthValue == 10}">October</c:when>
                            <c:when test="${date.monthValue == 11}">November</c:when>
                            <c:when test="${date.monthValue == 12}">December</c:when>
                        </c:choose>
                        ${date.dayOfMonth}, ${date.year} at ${date.hour}:${date.minute < 10 ? '0' : ''}${date.minute} hs
                    </c:otherwise>
                </c:choose>
            </c:when>
            <c:otherwise>
                <c:choose>
                        <c:when test="${currentLanguage == 'Spanish'}">
                        ${date.dayOfMonth}/${date.monthValue}/${date.year} ${date.hour}:${date.minute < 10 ? '0' : ''}${date.minute} hs
                    </c:when>
                    <c:otherwise>
                        ${date.monthValue}/${date.dayOfMonth}/${date.year} ${date.hour}:${date.minute < 10 ? '0' : ''}${date.minute} hs
                    </c:otherwise>
                </c:choose>
            </c:otherwise>
        </c:choose>
    </c:otherwise>
</c:choose>