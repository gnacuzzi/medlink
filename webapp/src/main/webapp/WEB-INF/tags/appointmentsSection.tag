<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<spring:message code="appointmentsSection.title" var="i18ntitle"/>

<%@ attribute name="title" required="false" %>

<section class="rounded-2xl border border-border bg-soft shadow-sm">
    <header class="flex items-center gap-2 px-5 py-3 border-b border-border">
        <svg class="h-5 w-5 text-primary" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
            <path stroke-linecap="round" stroke-linejoin="round" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z"/>
        </svg>
        <h2 class="text-sm font-semibold tracking-wide text-ink"><c:out value="${empty title ? i18ntitle : title}"/></h2>
    </header>

    <div class="p-5 space-y-4">
        <jsp:doBody/>
    </div>
</section>
