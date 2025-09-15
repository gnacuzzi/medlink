<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ attribute name="active" required="false" %>
<%@ attribute name="isPatient" required="false" type="java.lang.Boolean" %>
<%@ taglib prefix="spring"  uri="http://www.springframework.org/tags" %>

<spring:message code="sidebar.patients" var="i18npatients"/>
<spring:message code="sidebar.medics" var="i18nmedics"/>
<spring:message code="sidebar.appointments" var="i18nappointments"/>
<spring:message code="sidebar.schedules" var="i18nschedules"/>
<spring:message code="sidebar.home" var="i18nhome"/>
<spring:message code="sidebar.appname" var="i18nappname"/>


<div class="p-6">
    <div class="sidebar-header mb-6">
        <a href="${pageContext.request.contextPath}/" class="flex items-center">
            <img src="${pageContext.request.contextPath}/resources/img/favicon.png"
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
        <c:if test="${empty isPatient or not isPatient}">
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
        </c:if>
        
        <!-- Pacientes - Solo visible para médicos (no pacientes) -->
        <c:if test="${empty isPatient or not isPatient}">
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
        </c:if>

        <!-- Médicos - Solo visible para pacientes -->
        <c:if test="${isPatient}">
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
        </c:if>
    </nav>

</div>

