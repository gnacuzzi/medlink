<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring"  uri="http://www.springframework.org/tags" %>

<spring:message code="studyFileItem.download" var="i18ndownload"/>

<%@ attribute name="fileName"     required="true"  %>
<%@ attribute name="downloadHref" required="false" %>

<div class="flex items-center justify-between rounded-lg border border-border bg-soft px-3 py-2">
    <div class="flex items-center gap-2 min-w-0">
        <svg class="h-4 w-4 text-muted shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
            <path stroke-linecap="round" stroke-linejoin="round" d="M7 3h7l5 5v13a1 1 0 01-1 1H7a1 1 0 01-1-1V4a1 1 0 011-1zM14 3v6h6"/>
        </svg>
        <span class="text-ink text-sm font-medium truncate">
      <c:out value="${fileName}"/>
    </span>
    </div>

    <c:if test="${not empty downloadHref}">
        <a href="${downloadHref}"
           class="inline-flex items-center gap-1 rounded-md border border-border bg-soft px-2.5 py-1 text-xs text-ink hover:bg-chip focus:outline-none focus-visible:ring-2 focus-visible:ring-primary">
            <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                <path stroke-linecap="round" stroke-linejoin="round" d="M12 4v12m0 0l-4-4m4 4l4-4M4 20h16"/>
            </svg>
            <c:out value="${i18ndownload}"/>
        </a>
    </c:if>
</div>

