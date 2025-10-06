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
                                        <c:url value="/exams/${e.id}" var="detailsUrl" />
                                        <c:set var="dateStr">
                                            <paw:dateFormat date="${e.createdAt}" type="date-long" />
                                        </c:set>
                                        <paw:studyCard title="${e.type}"
                                            status="${not empty e.resultFiles ? completed : inProgress}"
                                            date="${dateStr}" doctor="${e.medic.firstName} ${e.medic.lastName}"
                                            studyDescription="${e.description}" viewHref="${detailsUrl}" />
                                    </c:forEach>


                                    <c:if test="${empty exams}">
                                        <div class="text-muted text-sm">
                                            <c:out value="${i18nNotFound}" />
                                        </div>
                                    </c:if>
                                </div>

                                <!-- Paginación -->
                                <c:if test="${not empty paginatedResult}">
                                    <paw:pagination paginatedResult="${paginatedResult}" baseUrl="${examsBaseUrl}" />
                                </c:if>
                            </paw:appLayout>