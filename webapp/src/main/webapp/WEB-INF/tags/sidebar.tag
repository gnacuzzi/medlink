<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ attribute name="active" required="false" %>
<%@ taglib prefix="spring"  uri="http://www.springframework.org/tags" %>


<spring:message code="sidebar.patients" var="i18npatients"/>
<spring:message code="sidebar.medics" var="i18nmedics"/>
<spring:message code="sidebar.home" var="i18nhome"/>
<spring:message code="sidebar.appname" var="i18nappname"/>
<spring:message code="sidebar.exams" var="i18nexams" text="Exams"/>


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

        <!-- Pacientes - Solo visible para médicos (no pacientes) -->
        <c:if test="${isPatient != true}">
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
        <c:if test="${isPatient == true}">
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

        <!-- Exámenes - La lista visible solo para los pacientes -->
        <c:if test="${isPatient == true}">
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
        </c:if>
    </nav>

</div>

