<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring"  uri="http://www.springframework.org/tags" %>

<spring:message code="viewDetailsButton.title" var="i18ntitle"/>

<%@ attribute name="href" required="true" %>
<%@ attribute name="text" required="false" %>

<a href="${href}"
   class="inline-flex items-center gap-2 rounded-xl border border-border bg-soft px-3 py-2 text-sm font-medium text-ink
          hover:bg-chip hover:text-ink active:bg-chip
          focus:outline-none focus-visible:ring-4 focus-visible:ring-primary/30">
    <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" aria-hidden="true">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
              d="M2.25 12s3.75-6.75 9.75-6.75 9.75 6.75 9.75 6.75-3.75 6.75-9.75 6.75S2.25 12 2.25 12z"/>
        <circle cx="12" cy="12" r="3" stroke-width="1.5"/>
    </svg>
    <span><c:out value="${empty text ? i18ntitle : text}"/></span>
</a>

