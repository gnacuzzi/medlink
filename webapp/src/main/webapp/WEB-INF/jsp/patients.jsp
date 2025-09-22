<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
    <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
        <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
            <%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
                <%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

                    <spring:message code="index.patients" var="patientsTitle" />
                    <spring:message code="index.patients.description" var="patientsDesc" />
                    <spring:message code="index.patients.request" var="requestStudy" />
                    <spring:message code="index.patients.nofound" var="patientsnotfound" />
                    <spring:message code="index.patients.add" var="i18nAddPatient" />
                    <spring:message code="index.doctors.add" var="i18nAddDoctor" />
                    <spring:message code="index.search" var="searchPlaceholder" />



                    <paw:appLayout pageTitle="${patientsTitle}" pageSubtitle="${patientsDesc}" activeNav="patients"
                        lactionHref="${pageContext.request.contextPath}/medics/create" lactionText="${i18nAddDoctor}"
                        ractionHref="${pageContext.request.contextPath}/patients/create" ractionText="${i18nAddPatient}"
                        isPatient="false">

                        <form method="get" action="${pageContext.request.contextPath}/"
                            class="mb-6 relative w-full max-w-none">
                            <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                                <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-muted" fill="none"
                                    viewBox="0 0 24 24" stroke="currentColor">
                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                                        d="M21 21l-4.35-4.35m0 0A7.5 7.5 0 104.5 4.5a7.5 7.5 0 0012.15 12.15z" />
                                </svg>
                            </div>
                            <input type="search" name="q" value="<c:out value='${param.q}'/>"
                                placeholder="${searchPlaceholder}" class="w-full bg-soft border border-border rounded-xl pl-10 pr-4 py-2.5 text-sm
                  placeholder:text-muted focus:outline-none focus:border-primary focus:ring-4 focus:ring-primary/20" />
                        </form>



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
                            <paw:pagination paginatedResult="${paginatedResult}" baseUrl="/patients" />
                        </c:if>
                    </paw:appLayout>