<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
    <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
        <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
            <%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
                <%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
                    <%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

                    <spring:message code="index.patients" var="patientsTitle" />
                    <spring:message code="index.patients.description" var="patientsDesc" />
                    <spring:message code="index.patients.request" var="requestStudy" />
                    <spring:message code="index.patients.nofound" var="patientsnotfound" />
                    <spring:message code="index.patients.add" var="i18nAddPatient" />
                    <spring:message code="index.doctors.add" var="i18nAddDoctor" />
                    <spring:message code="index.search" var="searchPlaceholder" />
                    <spring:message code="patients.empty.title" var="patientsEmptyTitle" />
                    <spring:message code="patients.empty.description" var="patientsEmptyDescription" />
                    <spring:message code="patients.empty.cta" var="patientsEmptyCTA" />

                        <sec:authorize access="hasRole('PATIENT')" var="isPatientRole" />
                        <paw:appLayout pageTitle="${patientsTitle}" pageSubtitle="${patientsDesc}" activeNav="patients"
                            isPatient="${isPatientRole}">

                            <div class="space-y-4">
                                <c:forEach items="${patients}" var="p">
                                    <c:url value="/patients/${p.id}" var="detailsUrl" />

                                    <paw:patientCard id="${p.id}" name="${p.firstName} ${p.lastName}" age="${p.age}"
                                        email="${p.email}" coverage="${p.coverageName}" detailsHref="${detailsUrl}" />
                                </c:forEach>


                            <c:if test="${empty patients}">
                                <div class="text-center py-12">
                                    <div class="w-24 h-24 mx-auto mb-6 bg-soft rounded-full flex items-center justify-center">
                                        <svg xmlns="http://www.w3.org/2000/svg" class="h-12 w-12 text-muted" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" />
                                        </svg>
                                    </div>
                                    <h3 class="text-lg font-semibold text-ink mb-2"><c:out value="${patientsEmptyTitle}" /></h3>
                                    <p class="text-muted mb-6"><c:out value="${patientsEmptyDescription}" /></p>
                                    <c:url value="/appointments/create" var="createAppointmentUrl" />
                                    <a href="${createAppointmentUrl}" class="inline-flex items-center gap-2 font-medium px-6 py-3 text-base rounded-full bg-primary text-white shadow-lg hover:bg-primaryLight active:bg-primaryDark focus:outline-none focus-visible:ring-4 focus-visible:ring-primary/30 transition-all duration-200">
                                        <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
                                        </svg>
                                        <c:out value="${patientsEmptyCTA}" />
                                    </a>
                                </div>
                            </c:if>
                        </div>

                            <c:if test="${not empty paginatedResult}">
                                <c:url value="/patients" var="patientsBaseUrl" />
                                <paw:pagination paginatedResult="${paginatedResult}" baseUrl="${patientsBaseUrl}" />
                            </c:if>
                        </paw:appLayout>