<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring"  uri="http://www.springframework.org/tags" %>

<spring:message code="studyFileSection.result.title" var="i18ntitle"/>

<%@ attribute name="title" required="false" %>

<section class="rounded-2xl border border-border bg-soft shadow-sm">
    <header class="flex items-center gap-2 px-5 py-3 border-b border-border">
        <svg class="h-5 w-5 text-primary" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
            <path stroke-linecap="round" stroke-linejoin="round" d="M7 3h7l5 5v13a1 1 0 01-1 1H7a1 1 0 01-1-1V4a1 1 0 011-1zM14 3v6h6"/>
        </svg>
        <h2 class="text-sm font-semibold text-ink">
            <c:out value="${empty title ? i18ntitle : title}"/>
        </h2>
    </header>

    <div class="p-4 space-y-2">
        <jsp:doBody/>
    </div>
</section>

