<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

<spring:message code="appointment.create" var="createAppointment" />
<spring:message code="appointment.medic" var="appointmentMedic" />
<spring:message code="appointment.patient" var="appointmentPatient" />
<spring:message code="appointment.reason" var="appointmentReason" />
<spring:message code="appointment.date" var="appointmentDate" />
<spring:message code="appointment.time" var="appointmentTime" />
<spring:message code="appointment.create.submit" var="createSubmit" />
<spring:message code="appointment.create.cancel" var="createCancel" />
<spring:message code="appointment.select.medic" var="selectMedic" />
<spring:message code="appointment.select.patient" var="selectPatient" />
<spring:message code="appointment.reason.placeholder" var="reasonPlaceholder" />

<c:url value="/appointments" var="backUrl" />

<sec:authorize access="hasRole('PATIENT')" var="isPatientRole"/>
<paw:appLayout pageTitle="${createAppointment}"
    pageSubtitle="Schedule a new medical appointment" 
    activeNav="appointments"
    backHref="${backUrl}" 
    isPatient="${isPatientRole}">

    <div class="w-full max-w-4xl mx-auto">

        <c:if test="${not empty error}">
            <div class="bg-red-50 border border-red-200 rounded-xl p-4 flex items-start gap-3 mb-6">
                <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-red-500 mt-0.5"
                    fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                        d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
                <p class="text-red-700 text-sm">${error}</p>
            </div>
        </c:if>

        <c:if test="${not empty successMessageCode}">
            <div class="bg-green-50 border border-green-200 rounded-xl p-4 flex items-start gap-3 mb-6">
                <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-green-500 mt-0.5"
                    fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                        d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
                <p class="text-green-700 text-sm"><spring:message code="${successMessageCode}" /></p>
            </div>
        </c:if>

        <div class="bg-white rounded-xl border border-border shadow-sm p-6">
            <form:form modelAttribute="appointmentForm" method="post"
                action="${pageContext.request.contextPath}/appointments/create"
                class="space-y-6">
                
                <c:choose>
                    <c:when test="${isPatientRole}">
                        <form:hidden path="patientId" value="${currentRoleId}"/>
                        <div>
                            <form:label path="medicId" class="block text-sm font-medium text-ink mb-2">
                                <c:out value="${selectMedic}" /> *
                            </form:label>
                            <form:select path="medicId" 
                                class="w-full px-4 py-3 border border-border rounded-lg focus:ring-2 focus:ring-primary/20 focus:border-primary transition-colors"
                                id="medicSelect">
                                <form:option value="" label="Select a doctor..."/>
                                <c:forEach items="${availableMedics}" var="medic">
                                    <form:option value="${medic.id}">
                                        <c:out value="${medic.user.firstName} ${medic.user.lastName} - ${medic.specialty}" />
                                    </form:option>
                                </c:forEach>
                            </form:select>
                            <form:errors path="medicId" cssClass="text-red-600 text-sm mt-1 block"/>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <form:hidden path="medicId" value="${currentRoleId}"/>
                        <div>
                            <form:label path="patientId" class="block text-sm font-medium text-ink mb-2">
                                <c:out value="${selectPatient}" /> *
                            </form:label>
                            <form:select path="patientId" 
                                class="w-full px-4 py-3 border border-border rounded-lg focus:ring-2 focus:ring-primary/20 focus:border-primary transition-colors"
                                id="patientSelect">
                                <form:option value="" label="Select a patient..."/>
                                <c:forEach items="${availablePatients}" var="patient">
                                    <form:option value="${patient.id}">
                                        <c:out value="${patient.user.firstName} ${patient.user.lastName} - ${patient.user.email}" />
                                    </form:option>
                                </c:forEach>
                            </form:select>
                            <form:errors path="patientId" cssClass="text-red-600 text-sm mt-1 block"/>
                        </div>
                    </c:otherwise>
                </c:choose>

                <div>
                    <form:label path="appointmentAt" class="block text-sm font-medium text-ink mb-2">
                        <c:out value="${appointmentDate}" /> *
                    </form:label>
                    <form:input path="appointmentAt" type="datetime-local" 
                        class="w-full px-4 py-3 border border-border rounded-lg focus:ring-2 focus:ring-primary/20 focus:border-primary transition-colors"
                        id="appointmentDate"/>
                    <form:errors path="appointmentAt" cssClass="text-red-600 text-sm mt-1 block"/>
                </div>

                <div>
                    <form:label path="reason" class="block text-sm font-medium text-ink mb-2">
                        <c:out value="${appointmentReason}" />*
                    </form:label>
                    <form:textarea path="reason" rows="4" 
                        class="w-full px-4 py-3 border border-border rounded-lg focus:ring-2 focus:ring-primary/20 focus:border-primary transition-colors resize-none"
                        placeholder="${reasonPlaceholder}"/>
                    <form:errors path="reason" cssClass="text-red-600 text-sm mt-1 block"/>
                </div>

                <div class="flex gap-4 pt-4">
                    <button type="submit" 
                        class="flex-1 bg-primary text-white px-6 py-3 rounded-lg hover:bg-primaryDark focus:outline-none focus:ring-4 focus:ring-primary/20 transition-colors font-medium">
                        <c:out value="${createSubmit}" />
                    </button>
                    <a href="${backUrl}" 
                        class="flex-1 text-center bg-soft text-ink px-6 py-3 rounded-lg border border-border hover:bg-border focus:outline-none focus:ring-4 focus:ring-border/20 transition-colors font-medium">
                        <c:out value="${createCancel}" />
                    </a>
                </div>
            </form:form>
        </div>
    </div>
</paw:appLayout>
