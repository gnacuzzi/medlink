<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring"  uri="http://www.springframework.org/tags" %>

<spring:message code="prescriptionFileSection.title" var="i18ntitle"/>

<%@ attribute name="title" required="false" %>

<section class="rounded-2xl border border-border bg-soft shadow-sm">
    <header class="flex items-center gap-2 px-5 py-3 border-b border-border">
        <svg class="h-5 w-5 text-primary" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" aria-hidden="true">
            <path stroke-linecap="round" stroke-linejoin="round" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/>
        </svg>
        <h2 class="text-sm font-semibold text-ink">
            <c:choose>
                <c:when test="${not empty title}">
                    <c:out value="${title}"/>
                </c:when>
                <c:otherwise>
                    <c:out value="${i18ntitle}"/>
                </c:otherwise>
            </c:choose>
        </h2>
    </header>

    <div class="p-5">
        <jsp:doBody/>
    </div>
</section>
