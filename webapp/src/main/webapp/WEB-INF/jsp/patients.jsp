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

                    <sec:authorize access="hasRole('PATIENT')" var="isPatientRole"/>
                    <paw:appLayout pageTitle="${patientsTitle}" pageSubtitle="${patientsDesc}" activeNav="patients"
                        isPatient="${isPatientRole}">

                        <div class="space-y-4">
                            <c:forEach items="${patients}" var="p">
                                <c:url value="/patients/${p.id}" var="detailsUrl" />

                                <paw:patientCard id="${p.id}" name="${p.firstName} ${p.lastName}" age="${p.age}"
                                    email="${p.email}" coverage="${p.coverageName}" detailsHref="${detailsUrl}" />
                            </c:forEach>


                            <c:if test="${empty patients}">
                                <div class="text-muted text-sm">
                                    <c:out value="${patientsnotfound}" />
                                </div>
                            </c:if>
                        </div>

                        <c:if test="${not empty paginatedResult}">
                            <c:url value="/patients" var="patientsBaseUrl"/>
                            <paw:pagination paginatedResult="${paginatedResult}" baseUrl="${patientsBaseUrl}" />
                        </c:if>
                    </paw:appLayout>