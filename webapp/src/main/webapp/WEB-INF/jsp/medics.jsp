<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
    <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
        <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
            <%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
                <%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
                <%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

                    <spring:message code="index.medics" var="medicsTitle" />
                    <spring:message code="index.medics.description" var="medicsDesc" />
                    <spring:message code="index.medics.nofound" var="medicsnotfound" />
                    <spring:message code="medics.search" var="searchPlaceholder" />

                    <sec:authorize access="hasRole('PATIENT')" var="isPatientRole"/>
                    <paw:appLayout pageTitle="${medicsTitle}" pageSubtitle="${medicsDesc}" activeNav="medics"
                        isPatient="${isPatientRole}">

                        <form method="get" action="<c:url value='/medics'/>"
                            class="mb-6 relative w-full max-w-none">
                            <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                                <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-muted" fill="none"
                                    viewBox="0 0 24 24" stroke="currentColor">
                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                                        d="M21 21l-4.35-4.35m0 0A7.5 7.5 0 104.5 4.5a7.5 7.5 0 0012.15 12.15z" />
                                </svg>
                            </div>
                            <input type="search" name="specialty" value="<c:out value='${specialty}'/>"
                                placeholder="${searchPlaceholder}" class="w-full bg-soft border border-border rounded-xl pl-10 pr-4 py-2.5 text-sm
                  placeholder:text-muted focus:outline-none focus:border-primary focus:ring-4 focus:ring-primary/20" />
                            <input type="hidden" name="licenseNumber" value="<c:out value='${licenseNumber}'/>" />
                        </form>



                        <div class="space-y-4">
                            <c:forEach items="${medics}" var="m">
                                <c:url value="/medics/${m.id}" var="detailsUrl" />

                                <paw:medicCard id="${m.id}" name="${m.firstName} ${m.lastName}"
                                    specialty="${m.specialty}" email="${m.email}" detailsHref="${detailsUrl}" />
                            </c:forEach>


                            <c:if test="${empty medics}">
                                <spring:message code="medics.empty.title" var="emptyTitle" />
                                <spring:message code="medics.empty.description" var="emptyDescription" />
                                <spring:message code="medics.empty.cta" var="emptyCta" />
                                
                                <div class="text-center py-12">
                                    <div class="text-muted text-lg font-medium mb-2">
                                        <c:out value="${emptyTitle}" />
                                    </div>
                                    <div class="text-muted text-sm mb-6">
                                        <c:out value="${emptyDescription}" />
                                    </div>
                                    
                                    <c:url value="/medics" var="exploreMedicsUrl" />
                                    <a href="${exploreMedicsUrl}" 
                                       class="inline-flex items-center gap-2 font-medium px-6 py-3 text-base rounded-full bg-primary text-white shadow-lg hover:bg-primaryLight active:bg-primaryDark focus:outline-none focus-visible:ring-4 focus-visible:ring-primary/30 transition-all duration-200">
                                        <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
                                        </svg>
                                        <c:out value="${emptyCta}" />
                                    </a>
                                </div>
                            </c:if>
                        </div>

                        <!-- Paginación -->
                        <c:if test="${not empty paginatedResult}">
                            <c:url value="/medics" var="medicsBaseUrl"/>
                            <paw:pagination paginatedResult="${paginatedResult}" baseUrl="${medicsBaseUrl}" />
                        </c:if>
                    </paw:appLayout>