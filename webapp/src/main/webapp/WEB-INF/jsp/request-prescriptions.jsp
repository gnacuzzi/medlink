<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
    <%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
        <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
            <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
                <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
                    <%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
                        <%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

                            <spring:message code="requestPrescription.medic.pending" var="medicPendingRequests" />
                            <spring:message code="requestPrescription.medic.pending.description"
                                var="medicPendingRequestsDesc" />
                            <spring:message code="requestPrescription.medic.completed" var="medicCompletedRequests" />
                            <spring:message code="requestPrescription.medic.completed.description"
                                var="medicCompletedRequestsDesc" />
                            <spring:message code="requestPrescription.patient.pending" var="patientPendingRequests" />
                            <spring:message code="requestPrescription.patient.pending.description"
                                var="patientPendingRequestsDesc" />
                            <spring:message code="requestPrescription.patient.completed"
                                var="patientCompletedRequests" />
                            <spring:message code="requestPrescription.patient.completed.description"
                                var="patientCompletedRequestsDesc" />
                            <spring:message code="requestPrescription.pending" var="pendingRequests" />
                            <spring:message code="requestPrescription.completed" var="completedRequests" />
                            <spring:message code="requestPrescription.view.pending" var="viewPending" />
                            <spring:message code="requestPrescription.view.completed" var="viewCompleted" />
                            <spring:message code="requestPrescription.view" var="requestView" />
                            <spring:message code="requestPrescription.norequests" var="noRequests" />
                            <spring:message code="requestPrescription.norequests.description" var="noRequestsDesc" />
                            <spring:message code="requestPrescription.empty.title" var="requestsEmptyTitle" />
                            <spring:message code="requestPrescription.empty.description"
                                var="requestsEmptyDescription" />
                            <spring:message code="requestPrescription.empty.cta" var="requestsEmptyCTA" />
                            <spring:message code="requestPrescription.empty.patient.description"
                                var="requestsEmptyPatientDescription" />
                            <spring:message code="requestPrescription.empty.patient.cta"
                                var="requestsEmptyPatientCTA" />
                            <spring:message code="requestPrescription.empty.medic.description"
                                var="requestsEmptyMedicDescription" />

                            <c:url value="/" var="backUrl" />

                            <sec:authorize access="hasRole('PATIENT')" var="isPatientRole" />

                            <!-- Dynamic title and description based on completed and user role -->
                            <c:choose>
                                <c:when test="${isPatientRole}">
                                    <c:set var="pageTitle"
                                        value="${completed ? patientCompletedRequests : patientPendingRequests}" />
                                    <c:set var="pageDesc"
                                        value="${completed ? patientCompletedRequestsDesc : patientPendingRequestsDesc}" />
                                </c:when>
                                <c:otherwise>
                                    <c:set var="pageTitle"
                                        value="${completed ? medicCompletedRequests : medicPendingRequests}" />
                                    <c:set var="pageDesc"
                                        value="${completed ? medicCompletedRequestsDesc : medicPendingRequestsDesc}" />
                                </c:otherwise>
                            </c:choose>

                            <paw:appLayout pageTitle="${pageTitle}" pageSubtitle="${pageDesc}" activeNav="${activeNav}"
                                isPatient="${isPatientRole}">

                                <div class="w-full max-w-6xl mx-auto space-y-6">

                                    <!-- Toggle buttons for Pending/Completed -->
                                    <div class="flex items-center justify-center mb-6">
                                        <div class="inline-flex rounded-lg border border-border bg-white p-1">
                                            <c:url value="/prescriptions-request" var="pendingUrl">
                                                <c:param name="completed" value="false" />
                                                <c:if test="${not empty patientId}">
                                                    <c:param name="patientId" value="${patientId}" />
                                                </c:if>
                                                <c:if test="${not empty medicId}">
                                                    <c:param name="medicId" value="${medicId}" />
                                                </c:if>
                                            </c:url>
                                            <c:url value="/prescriptions-request" var="completedUrl">
                                                <c:param name="completed" value="true" />
                                                <c:if test="${not empty patientId}">
                                                    <c:param name="patientId" value="${patientId}" />
                                                </c:if>
                                                <c:if test="${not empty medicId}">
                                                    <c:param name="medicId" value="${medicId}" />
                                                </c:if>
                                            </c:url>

                                            <a href="${pendingUrl}" class="inline-flex items-center px-4 py-2 text-sm font-medium rounded-md transition-colors min-w-40 justify-center
                          ${!completed ? 'bg-primary text-white' : 'text-muted hover:text-ink hover:bg-soft'}">
                                                <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4 mr-2"
                                                    viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                                    stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                                    <path d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
                                                </svg>
                                                <c:out value="${pendingRequests}"/>
                                            </a>

                                            <a href="${completedUrl}" class="inline-flex items-center px-4 py-2 text-sm font-medium rounded-md transition-colors min-w-40 justify-center
                          ${completed ? 'bg-primary text-white' : 'text-muted hover:text-ink hover:bg-soft'}">
                                                <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4 mr-2"
                                                    viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                                    stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                                    <path d="m9 14 2 2 4-4" />
                                                    <rect width="8" height="4" x="8" y="2" rx="1" ry="1" />
                                                    <path
                                                        d="M16 4h2a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h2" />
                                                </svg>
                                                <c:out value="${completedRequests}"/>
                                            </a>
                                        </div>
                                    </div>

                                    <!-- Request Prescriptions List -->
                                    <div class="space-y-4">
                                        <c:forEach items="${requestPrescriptions}" var="requestPrescription">
                                            <paw:requestPrescriptionCard requestPrescription="${requestPrescription}"
                                                isPatient="${isPatientRole}" viewUrl="/prescriptions-request/${requestPrescription.id}" />
                                        </c:forEach>

                                        <!-- Empty State -->
                                        <c:if test="${empty requestPrescriptions}">
                                            <div class="text-center py-16 px-6">
                                                <div
                                                    class="w-24 h-24 mx-auto mb-6 bg-soft rounded-full flex items-center justify-center">
                                                    <svg xmlns="http://www.w3.org/2000/svg" class="h-12 w-12 text-muted"
                                                        fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                        <path stroke-linecap="round" stroke-linejoin="round"
                                                            stroke-width="1.5"
                                                            d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                                                    </svg>
                                                </div>
                                                <h3 class="text-lg font-semibold text-ink mb-3">
                                                    <c:out value="${requestsEmptyTitle}" />
                                                </h3>
                                                <c:choose>
                                                    <c:when test="${isPatientRole}">
                                                        <p class="text-muted mb-8 max-w-md mx-auto leading-relaxed">
                                                            <c:out value="${requestsEmptyPatientDescription}" />
                                                        </p>
                                                        <c:url value="/prescriptions" var="prescriptionsUrl" />
                                                        <a href="${prescriptionsUrl}"
                                                            class="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-primary text-white text-sm hover:bg-primaryLight no-underline">
                                                            <c:out value="${requestsEmptyPatientCTA}" />
                                                        </a>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <p class="text-muted mb-8 max-w-md mx-auto leading-relaxed">
                                                            <c:out value="${requestsEmptyMedicDescription}" />
                                                        </p>
                                                    </c:otherwise>
                                                </c:choose>
                                            </div>
                                        </c:if>
                                    </div>

                                    <!-- Pagination -->
                                    <c:if test="${not empty paginatedResult}">
                                        <c:url value="/prescriptions-request" var="requestsBaseUrl">
                                            <c:param name="completed" value="${completed}" />
                                            <c:if test="${not empty patientId}">
                                                <c:param name="patientId" value="${patientId}" />
                                            </c:if>
                                            <c:if test="${not empty medicId}">
                                                <c:param name="medicId" value="${medicId}" />
                                            </c:if>
                                        </c:url>
                                        <paw:pagination paginatedResult="${paginatedResult}"
                                            baseUrl="${requestsBaseUrl}" />
                                    </c:if>

                                </div>
                            </paw:appLayout>