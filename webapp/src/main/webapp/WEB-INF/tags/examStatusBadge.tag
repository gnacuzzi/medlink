<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

<%@ attribute name="status" required="true" type="ar.edu.itba.paw.model.ExamStatus" %>
<%@ attribute name="isPatient" required="false" type="java.lang.Boolean" %>

<%-- Define status message keys based on role --%>
<c:choose>
    <c:when test="${isPatient == true}">
        <c:choose>
            <c:when test="${status == 'PENDING_PATIENT'}">
                <spring:message code="exam.status.patient.pending_patient" var="statusLabel" />
                <c:set var="badgeClass" value="bg-orange-100 text-orange-800" />
            </c:when>
            <c:when test="${status == 'PENDING_DOCTOR'}">
                <spring:message code="exam.status.patient.pending_doctor" var="statusLabel" />
                <c:set var="badgeClass" value="bg-blue-100 text-blue-800" />
            </c:when>
            <c:when test="${status == 'COMPLETED'}">
                <spring:message code="exam.status.patient.completed" var="statusLabel" />
                <c:set var="badgeClass" value="bg-primary text-white" />
            </c:when>
            <c:otherwise>
                <spring:message code="exam.status.pending" var="statusLabel" />
                <c:set var="badgeClass" value="bg-chip text-ink" />
            </c:otherwise>
        </c:choose>
    </c:when>
    <c:otherwise>
        <%-- Medic view --%>
        <c:choose>
            <c:when test="${status == 'PENDING_PATIENT'}">
                <spring:message code="exam.status.medic.pending_patient" var="statusLabel" />
                <c:set var="badgeClass" value="bg-blue-100 text-blue-800" />
            </c:when>
            <c:when test="${status == 'PENDING_DOCTOR'}">
                <spring:message code="exam.status.medic.pending_doctor" var="statusLabel" />
                <c:set var="badgeClass" value="bg-orange-100 text-orange-800" />
            </c:when>
            <c:when test="${status == 'COMPLETED'}">
                <spring:message code="exam.status.medic.completed" var="statusLabel" />
                <c:set var="badgeClass" value="bg-primary text-white" />
            </c:when>
            <c:otherwise>
                <spring:message code="exam.status.pending" var="statusLabel" />
                <c:set var="badgeClass" value="bg-chip text-ink" />
            </c:otherwise>
        </c:choose>
    </c:otherwise>
</c:choose>

<span class="inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium ${badgeClass}">
    <c:out value="${statusLabel}"/>
</span>
