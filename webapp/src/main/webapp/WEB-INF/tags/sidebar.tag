<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ attribute name="active" required="false" %>
<%@ taglib prefix="spring"  uri="http://www.springframework.org/tags" %>

<spring:message code="sidebar.patients" var="i18npatients"/>
<spring:message code="sidebar.medics" var="i18nmedics"/>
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


    <nav class="space-y-1">
        <a href="<c:url value='/'/>"
           class="flex items-center gap-2 px-3 py-2 rounded-lg
              <c:out value='${active eq "patients" ? "bg-primary text-white" : "hover:bg-chip"}'/>">
            <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 shrink-0"
                 fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                      d="M16 14a4 4 0 00-8 0m8 0a4 4 0 01-8 0m8 0v1a4 4 0 01-4 4H8a4 4 0 01-4-4v-1a4 4 0 014-4h8a4 4 0 014 4z"/>
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                      d="M12 6.75a3 3 0 110-6 3 3 0 010 6z"/>
            </svg>
            <c:out value='${i18npatients}'/>
        </a>
        <a href="<c:url value='/medics'/>"
           class="flex items-center gap-2 px-3 py-2 rounded-lg hover:bg-chip ${active eq 'medics' ? 'bg-primary text-white' : ''}"
           <c:if test="${active eq 'medics'}">aria-current="page"</c:if>>
            <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 shrink-0" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                      d="M6 4v6a4 4 0 108 0V4M6 10a4 4 0 01-4 4h0a4 4 0 004 4h2a4 4 0 004-4h0M18 8a3 3 0 110 6 3 3 0 010-6zm0 6v3a3 3 0 11-6 0v-2"/>
            </svg>
            <c:out value="${i18nmedics}"/>
        </a>
    </nav>
</div>

