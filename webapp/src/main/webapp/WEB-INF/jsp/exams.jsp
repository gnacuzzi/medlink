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

                            <sec:authorize access="hasRole('PATIENT')" var="isPatientRole" />
                            <c:url var="examsBaseUrl" value="/exams">
                                <c:if test="${not isPatientRole and not empty patientId}">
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
                                        <paw:studyCard title="${e.type}"
                                            status="${not empty e.resultFiles ? completed : inProgress}"
                                            date="${dateStr}" doctor="${e.medic.firstName} ${e.medic.lastName}"
                                            studyDescription="${e.description}" viewHref="${detailsUrl}" />
                                    </c:forEach>


                                    <c:if test="${empty exams}">
                                        <div class="text-center py-8 text-muted">
                                            <div class="w-16 h-16 mx-auto mb-4 bg-white rounded-full flex items-center justify-center">
                                                <svg xmlns="http://www.w3.org/2000/svg" class="h-8 w-8 text-gray-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M9 12h3.75M9 15h3.75M9 18h3.75m3 .75H18a2.25 2.25 0 002.25-2.25V6.108c0-1.135-.845-2.098-1.976-2.192a48.424 48.424 0 00-1.123-.08m-5.801 0c-.065.21-.1.433-.1.664 0 .414.336.75.75.75h4.5a.75.75 0 00.75-.75 2.25 2.25 0 00-.1-.664m-5.8 0A2.251 2.251 0 0113.5 2.25H15c1.012 0 1.867.668 2.15 1.586m-5.8 0c-.376.023-.75.05-1.124.08C9.095 4.01 8.25 4.973 8.25 6.108V8.25m0 0H4.875c-.621 0-1.125.504-1.125 1.125v11.25c0 .621.504 1.125 1.125 1.125h4.125m0-15.75v15.75" />
                                                </svg>
                                            </div>
                                            <p class="text-lg font-medium mb-2">
                                                <spring:message code="studies.noStudies" />
                                            </p>
                                            <p class="text-sm">
                                                <spring:message code="studies.noStudiesDescription" />
                                            </p>
                                        </div>
                                    </c:if>
                                </div>

                                <!-- Paginación -->
                                <c:if test="${not empty paginatedResult}">
                                    <paw:pagination paginatedResult="${paginatedResult}" baseUrl="${examsBaseUrl}" />
                                </c:if>
                            </paw:appLayout>