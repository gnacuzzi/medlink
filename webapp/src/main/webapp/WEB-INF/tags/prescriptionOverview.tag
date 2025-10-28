<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring"  uri="http://www.springframework.org/tags" %>

<spring:message code="prescriptionOverview.title" var="i18ntitle"/>
<spring:message code="prescriptionOverview.frequency" var="i18nFrequency"/>
<spring:message code="uploadInfo.request" var="i18nRequest"/>

<%@ attribute name="description" required="false" %>
<%@ attribute name="frequency" required="false" %>
<%@ attribute name="requestingdoctor" required="false" %>

<section class="rounded-2xl border border-border bg-soft shadow-sm">
    <header class="flex items-center gap-2 px-5 py-3 border-b border-border">
        <svg class="h-5 w-5 text-primary" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" aria-hidden="true">
            <path stroke-linecap="round" stroke-linejoin="round" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/>
        </svg>
        <h2 class="text-sm font-semibold text-ink"><c:out value="${i18ntitle}"/></h2>
    </header>

    <div class="p-5 space-y-4">
        <c:if test="${not empty description}">
            <p class="text-ink mb-4"><c:out value="${description}"/></p>
        </c:if>

        <div class="grid grid-cols-1 md:grid-cols-4 gap-6 text-sm text-ink">
            <c:if test="${not empty frequency}">
                <div>
                    <div class="text-muted mb-1"><c:out value="${i18nFrequency}"/></div>
                    <c:out value="${frequency}"/>
                </div>
            </c:if>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-4 gap-6 text-sm text-ink">
            <c:if test="${not empty requestingdoctor}">
                <div>
                    <div class="text-muted mb-1"><c:out value="${i18nRequest}"/></div>
                    <c:out value="${requestingdoctor}"/>
                </div>
            </c:if>
        </div>
    </div>
</section>
