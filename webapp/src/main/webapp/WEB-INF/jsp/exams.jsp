<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
    <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
        <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
            <%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
                <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
                    <%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
                        <%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

                            <spring:message code="exams.title" var="i18nTitle" />
                            <spring:message code="exams.description" var="i18nDesc" />
                            <spring:message code="exams.nofound" var="i18nNotFound" />
                            <spring:message code="patient.status.inprogress" var="inProgress" />
                            <spring:message code="patient.status.completed" var="completed" />
                            <spring:message code="exams.new" var="i18nNew" />
                            <spring:message code="exams.empty.patient.title" var="examsEmptyTitle" />
                            <spring:message code="exams.empty.patient.description" var="examsEmptyDescription" />
                            <spring:message code="exams.empty.patient.cta" var="examsEmptyCTA" />

                            <sec:authorize access="hasRole('PATIENT')" var="isPatientRole" />
                            <sec:authorize access="hasRole('MEDIC')" var="isMedicRole" />
                            
                            <c:url var="examsBaseUrl" value="/exams">
                                <c:if test="${isMedicRole and not empty patientId}">
                                    <c:param name="patientId" value="${patientId}" />
                                </c:if>
                            </c:url>


                            <paw:appLayout pageTitle="${i18nTitle}" pageSubtitle="${i18nDesc}" activeNav="exams">

                                <div class="space-y-4">
                                    <c:forEach items="${exams}" var="e">
                                        <c:set value="/exams/${e.id}" var="detailsUrl" />
                                        <c:set var="dateStr">
                                            <paw:dateFormat date="${e.createdAt}" type="date-long" />
                                        </c:set>
                                        <paw:studyCard 
                                            title="${e.type}"
                                            examStatus="${e.status}"
                                            isPatient="${isPatientRole}"
                                            date="${dateStr}" 
                                            doctor="${e.medic.firstName} ${e.medic.lastName}"
                                            studyDescription="${e.description}" 
                                            viewHref="${detailsUrl}" />
                                    </c:forEach>


                                    <c:if test="${empty exams}">
                                        <sec:authorize access="hasRole('PATIENT')">
                                            <spring:message code="exams.empty.patient.question" var="examsEmptyQuestion" />
                                            <div class="text-center py-12">
                                                <div class="w-24 h-24 mx-auto mb-6 bg-soft rounded-full flex items-center justify-center">
                                                    <svg xmlns="http://www.w3.org/2000/svg" class="h-12 w-12 text-muted" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                                                    </svg>
                                                </div>
                                                <h3 class="text-lg font-semibold text-ink mb-2">${examsEmptyTitle}</h3>
                                                <p class="text-muted mb-4 max-w-sm mx-auto">${examsEmptyDescription}</p>
                                                <p class="text-muted font-medium mb-6">${examsEmptyQuestion}</p>
                                                <c:url value="/appointments/create" var="createAppointmentUrl" />
                                                <a href="${createAppointmentUrl}" class="inline-flex items-center gap-2 font-medium px-6 py-3 text-base rounded-full bg-primary text-white shadow-lg hover:bg-primaryLight active:bg-primaryDark focus:outline-none focus-visible:ring-4 focus-visible:ring-primary/30 transition-all duration-200">
                                                    <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
                                                    </svg>
                                                    ${examsEmptyCTA}
                                                </a>
                                            </div>
                                        </sec:authorize>
                                        <sec:authorize access="hasRole('MEDIC')">
                                            <div class="text-muted text-sm">
                                                <c:out value="${i18nNotFound}" />
                                            </div>
                                        </sec:authorize>
                                    </c:if>
                                </div>

                                <!-- Paginación -->
                                <c:if test="${not empty paginatedResult}">
                                    <paw:pagination paginatedResult="${paginatedResult}" baseUrl="${examsBaseUrl}" />
                                </c:if>
                            </paw:appLayout>