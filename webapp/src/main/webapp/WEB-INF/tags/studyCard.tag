<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="spring"  uri="http://www.springframework.org/tags" %>

<spring:message code="studyCard.viewStudy" var="i18nview"/>
<spring:message code="studyCard.results" var="i18nresults"/>

<%@ attribute name="title"         required="true"  %>
<%@ attribute name="status"        required="false" %>
<%@ attribute name="date"          required="false" %>
<%@ attribute name="doctor"        required="false" %>
<%@ attribute name="studyDescription"     required="false" %>
<%@ attribute name="results"       required="false" %>
<%@ attribute name="viewHref"      required="false" %>

<c:if test="${not empty viewHref}">
    <c:url var="vHref" value="${viewHref}" />
</c:if>

<c:set var="badgeCls" value="
  ${status eq 'Completed'    ? 'bg-primary text-white' :
    status eq 'In Progress'  ? 'bg-chip text-ink' :
    status eq 'Pending'      ? 'bg-chip text-ink' :
                                'bg-chip text-ink'}" />

<article class="rounded-xl border border-border bg-soft px-5 py-4 shadow-sm">
    <div class="flex items-center justify-between gap-4">
        <div class="min-w-0">
            <div class="flex items-center gap-2">
                <h3 class="text-base font-semibold text-ink"><c:out value="${title}"/></h3>
                <c:if test="${not empty status}">
          <span class="inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium ${badgeCls}">
            <c:out value="${status}"/>
          </span>
                </c:if>
            </div>

            <div class="mt-2 flex flex-wrap items-center gap-x-4 gap-y-1 text-sm text-muted">
                <c:if test="${not empty date}">
          <span class="inline-flex items-center gap-1">
            <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M8 7V3m8 4V3M3 11h18M5 21h14a2 2 0 002-2V7H3v12a2 2 0 002 2z"/></svg>
            <c:out value="${date}"/>
          </span>
                </c:if>

                <c:if test="${not empty doctor}">
          <span class="inline-flex items-center gap-1">
            <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M12 12a5 5 0 100-10 5 5 0 000 10zm7 9a7 7 0 10-14 0h14z"/></svg>
            <c:out value="${doctor}"/>
          </span>
                </c:if>

                <c:if test="${not empty studyDescription}">
          <span class="inline-flex items-center gap-1">
            <c:out value="${studyDescription}"/>
          </span>
                </c:if>
            </div>

            <c:if test="${not empty results}">
                <p class="mt-2 text-sm text-muted"><span class="text-ink/80"><c:out value="${i18nresults}"/></span> <c:out value="${results}"/></p>
            </c:if>
        </div>

        <div class="shrink-0">
            <c:if test="${not empty vHref}">
                <paw:viewDetailsButton href="${vHref}" text="${i18nview}"/>
            </c:if>
        </div>
    </div>
</article>
