<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<%@ attribute name="active" required="false" %>
<%@ taglib prefix="spring"  uri="http://www.springframework.org/tags" %>


<spring:message code="sidebar.patients" var="i18npatients"/>
<spring:message code="sidebar.medics" var="i18nmedics"/>
<spring:message code="sidebar.appointments" var="i18nappointments"/>
<spring:message code="sidebar.schedules" var="i18nschedules"/>
<spring:message code="sidebar.home" var="i18nhome"/>
<spring:message code="sidebar.appname" var="i18nappname"/>
<spring:message code="sidebar.exams" var="i18nexams" text="Exams"/>
<spring:message code="sidebar.prescriptions" var="i18nprescriptions" text="Prescriptions"/>
<spring:message code="sidebar.request.prescriptions" var="i18nrequestprescriptions" text="Prescription Requests"/>
<spring:message code="sidebar.profile" var="i18nprofile"/>
<spring:message code="logout.button" var="i18nlogout"/>


<div class="h-full flex flex-col p-6">
    <div class="sidebar-header mb-6">
        <a href="<c:url value='/'/>" class="flex items-center">
            <img src="<c:url value='/resources/img/favicon.png'/>"
                 alt="Medlink logo"
                 class="h-9 w-9 mr-3"/>
            <span class="text-xl font-semibold text-ink">
            <c:out value="${i18nappname}"/>
        </span>
        </a>
    </div>


    <nav class="space-y-1" role="navigation">
        <a href="<c:url value='/'/>"
           class="group flex items-center gap-2 px-3 py-2 rounded-lg transition-colors
            no-underline
            <c:out value='${active eq "home"
              ? "bg-primary text-white"
              : "text-ink hover:bg-chip visited:text-ink focus-visible:bg-chip"}'/>"
           <c:if test="${active eq 'home'}">aria-current="page"</c:if>>
            <svg xmlns="http://www.w3.org/2000/svg"
                 class="h-5 w-5 shrink-0
                <c:out value='${active eq "home"
                  ? "text-white"
                  : "text-muted group-hover:text-ink"}'/>"
                 viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                <path stroke-linecap="round" stroke-linejoin="round"
                      d="m3 9 9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/>
                <polyline points="9,22 9,12 15,12 15,22"/>
            </svg>
            <c:out value="${i18nhome}"/>
        </a>

        <!-- Appointments - Visible para médicos y pacientes -->
        <a href="<c:url value='/appointments'/>"
           class="group flex items-center gap-2 px-3 py-2 rounded-lg transition-colors
            no-underline
            <c:out value='${active eq "appointments"
              ? "bg-primary text-white"
              : "text-ink hover:bg-chip visited:text-ink focus-visible:bg-chip"}'/>"
           <c:if test="${active eq 'appointments'}">aria-current="page"</c:if>>
            <svg xmlns="http://www.w3.org/2000/svg"
                 class="h-5 w-5 shrink-0
                <c:out value='${active eq "appointments"
                  ? "text-white"
                  : "text-muted group-hover:text-ink"}'/>"
                 viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                <path stroke-linecap="round" stroke-linejoin="round"
                      d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z"/>
            </svg>
            <c:out value="${i18nappointments}"/>
        </a>

        <!-- Schedules - Solo visible para médicos (no pacientes) -->
        <sec:authorize access="hasRole('MEDIC')">
        <a href="<c:url value='/schedules'/>"
           class="group flex items-center gap-2 px-3 py-2 rounded-lg transition-colors
            no-underline
            <c:out value='${active eq "schedules"
              ? "bg-primary text-white"
              : "text-ink hover:bg-chip visited:text-ink focus-visible:bg-chip"}'/>"
           <c:if test="${active eq 'schedules'}">aria-current="page"</c:if>>
            <svg xmlns="http://www.w3.org/2000/svg"
                 class="h-5 w-5 shrink-0
                <c:out value='${active eq "schedules"
                  ? "text-white"
                  : "text-muted group-hover:text-ink"}'/>"
                 viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                <path stroke-linecap="round" stroke-linejoin="round"
                      d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"/>
            </svg>
            <c:out value="${i18nschedules}"/>
        </a>
        </sec:authorize>
        
        <!-- Pacientes - Solo visible para médicos (no pacientes) -->
        <sec:authorize access="hasRole('MEDIC')">
        <a href="<c:url value='/patients'/>"
           class="group flex items-center gap-2 px-3 py-2 rounded-lg transition-colors
            no-underline
            <c:out value='${active eq "patients"
              ? "bg-primary text-white"
              : "text-ink hover:bg-chip visited:text-ink focus-visible:bg-chip"}'/>"
           <c:if test="${active eq 'patients'}">aria-current="page"</c:if>>
            <svg xmlns="http://www.w3.org/2000/svg"
                 class="h-5 w-5 shrink-0
                <c:out value='${active eq "patients"
                  ? "text-white"
                  : "text-muted group-hover:text-ink"}'/>"
                 viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                <path stroke-linecap="round" stroke-linejoin="round"
                      d="M16 14a4 4 0 00-8 0m8 0a4 4 0 01-8 0m8 0v1a4 4 0 01-4 4H8a4 4 0 01-4-4v-1a4 4 0 014-4h8a4 4 0 014 4z"/>
                <path stroke-linecap="round" stroke-linejoin="round"
                      d="M12 6.75a3 3 0 110-6 3 3 0 010 6z"/>
            </svg>
            <c:out value="${i18npatients}"/>
        </a>
        </sec:authorize>

        <!-- Médicos - Solo visible para pacientes -->
        <sec:authorize access="hasRole('PATIENT')">
        <a href="<c:url value='/medics'/>"
           class="group flex items-center gap-2 px-3 py-2 rounded-lg transition-colors
            no-underline
            <c:out value='${active eq "medics"
              ? "bg-primary text-white"
              : "text-ink hover:bg-chip visited:text-ink focus-visible:bg-chip"}'/>"
           <c:if test="${active eq 'medics'}">aria-current="page"</c:if>>
            <svg xmlns="http://www.w3.org/2000/svg"
                 class="h-5 w-5 shrink-0
                <c:out value='${active eq "medics"
                  ? "text-white"
                  : "text-muted group-hover:text-ink"}'/>"
                 viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                <path stroke-linecap="round" stroke-linejoin="round"
                      d="M15.75 7.5a3.75 3.75 0 11-7.5 0 3.75 3.75 0 017.5 0z"/>
                <path stroke-linecap="round" stroke-linejoin="round"
                      d="M4.5 20.25a8.25 8.25 0 0115 0"/>
            </svg>
            <c:out value="${i18nmedics}"/>
        </a>
        </sec:authorize>

        <!-- Exámenes - La lista visible solo para los pacientes -->
        <sec:authorize access="hasRole('PATIENT')">
        <a href="<c:url value='/exams'/>"
           class="group flex items-center gap-2 px-3 py-2 rounded-lg transition-colors
            no-underline
            <c:out value='${active eq "exams"
              ? "bg-primary text-white"
              : "text-ink hover:bg-chip visited:text-ink focus-visible:bg-chip"}'/>"
           <c:if test="${active eq 'exams'}">aria-current="page"</c:if>>
            <svg xmlns="http://www.w3.org/2000/svg"
                 class="h-5 w-5 shrink-0
                <c:out value='${active eq "exams"
                  ? "text-white"
                  : "text-muted group-hover:text-ink"}'/>"
                 viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                <path stroke-linecap="round" stroke-linejoin="round"
                      d="M9 12h3.75M9 15h3.75M9 18h3.75m3 .75H18a2.25 2.25 0 002.25-2.25V6.108c0-1.135-.845-2.098-1.976-2.192a48.424 48.424 0 00-1.123-.08m-5.801 0c-.065.21-.1.433-.1.664 0 .414.336.75.75.75h4.5a.75.75 0 00.75-.75 2.25 2.25 0 00-.1-.664m-5.8 0A2.251 2.251 0 0113.5 2.25H15c1.012 0 1.867.668 2.15 1.586m-5.8 0c-.376.023-.75.05-1.124.08C9.095 4.01 8.25 4.973 8.25 6.108V8.25m0 0H4.875c-.621 0-1.125.504-1.125 1.125v11.25c0 .621.504 1.125 1.125 1.125h4.125m0-15.75v15.75" />
            </svg>
            <c:out value="${i18nexams}"/>
        </a>
        </sec:authorize>

        <!-- Recetas - La lista visible solo para los pacientes -->
        <sec:authorize access="hasRole('PATIENT')">
        <a href="<c:url value='/prescriptions'/>"
           class="group flex items-center gap-2 px-3 py-2 rounded-lg transition-colors
            no-underline
            <c:out value='${active eq "prescriptions"
              ? "bg-primary text-white"
              : "text-ink hover:bg-chip visited:text-ink focus-visible:bg-chip"}'/>"
           <c:if test="${active eq 'prescriptions'}">aria-current="page"</c:if>>
            <svg xmlns="http://www.w3.org/2000/svg"
                 class="h-5 w-5 shrink-0
                <c:out value='${active eq "prescriptions"
                  ? "text-white"
                  : "text-muted group-hover:text-ink"}'/>"
                 viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                <path stroke-linecap="round" stroke-linejoin="round"
                      d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
            </svg>
            <c:out value="${i18nprescriptions}"/>
        </a>
        </sec:authorize>

        <!-- Request Prescriptions - Visible for both patients and medics -->
        <a href="<c:url value='/prescriptions-request'/>"
           class="group flex items-center gap-2 px-3 py-2 rounded-lg transition-colors
            no-underline
            <c:out value='${active eq "request-prescriptions"
              ? "bg-primary text-white"
              : "text-ink hover:bg-chip visited:text-ink focus-visible:bg-chip"}'/>"
           <c:if test="${active eq 'request-prescriptions'}">aria-current="page"</c:if>>
            <svg xmlns="http://www.w3.org/2000/svg"
                 class="h-5 w-5 shrink-0
                <c:out value='${active eq "request-prescriptions"
                  ? "text-white"
                  : "text-muted group-hover:text-ink"}'/>"
                 viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                <path stroke-linecap="round" stroke-linejoin="round"
                      d="M12 4v16m8-8H4"/>
            </svg>
            <c:out value="${i18nrequestprescriptions}"/>
        </a>
    </nav>

    <!-- Sección inferior -->
    <div class="mt-auto pt-4 border-t border-border space-y-2">
        <!-- Botón de Perfil - Visible para médicos y pacientes -->
        <a href="<c:url value='/profile'/>"
           class="group flex items-center gap-3 px-3 py-2.5 rounded-lg transition-colors
            no-underline font-medium
            <c:out value='${active eq "profile"
              ? "bg-primary text-white"
              : "text-ink hover:text-primary hover:bg-primary/5 visited:text-ink focus-visible:bg-primary/5"}'/>"
           <c:if test="${active eq 'profile'}">aria-current="page"</c:if>>
            <div class="flex items-center justify-center w-7 h-7 rounded-full 
                <c:out value='${active eq "profile"
                  ? "bg-white/15"
                  : "bg-primary/10"}'/> shrink-0">
                <svg xmlns="http://www.w3.org/2000/svg"
                     class="w-4 h-4
                    <c:out value='${active eq "profile"
                      ? "text-white"
                      : "text-primary"}'/>"
                     viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                    <path stroke-linecap="round" stroke-linejoin="round"
                          d="M17.982 18.725A7.488 7.488 0 0012 15.75a7.488 7.488 0 00-5.982 2.975m11.963 0a9 9 0 10-11.963 0m11.963 0A8.966 8.966 0 0112 21a8.966 8.966 0 01-5.982-2.275M15 9.75a3 3 0 11-6 0 3 3 0 016 0z"/>
                </svg>
            </div>
            <span class="text-sm"><c:out value="${i18nprofile}"/></span>
        </a>

        <!-- Botón de Logout - Visible para médicos y pacientes -->
        <form action="<c:url value='/logout'/>" method="post" class="w-full">
            <button type="submit" 
                    class="group flex items-center gap-3 px-3 py-2.5 rounded-lg transition-colors
                     w-full text-left font-medium
                     text-ink hover:text-red-600 hover:bg-red-50/80 focus-visible:bg-red-50/80 visited:text-ink">
                <div class="flex items-center justify-center w-7 h-7 rounded-full bg-red-50 group-hover:bg-red-100 shrink-0">
                    <svg xmlns="http://www.w3.org/2000/svg"
                         class="w-4 h-4 text-red-500 group-hover:text-red-600"
                         viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                        <path stroke-linecap="round" stroke-linejoin="round"
                              d="M15.75 9V5.25A2.25 2.25 0 0013.5 3h-6a2.25 2.25 0 00-2.25 2.25v13.5A2.25 2.25 0 007.5 21h6a2.25 2.25 0 002.25-2.25V15M12 9l-3 3m0 0l3 3m-3-3h12.75"/>
                    </svg>
                </div>
                <span class="text-sm"><c:out value="${i18nlogout}"/></span>
            </button>
        </form>
    </div>

</div>

