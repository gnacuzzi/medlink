<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring"  uri="http://www.springframework.org/tags" %>

<spring:message code="uploadInfo.patient" var="i18npatient"/>
<spring:message code="uploadInfo.request" var="i18nrequest"/>
<spring:message code="uploadInfo.date" var="i18ndate"/>
<spring:message code="uploadInfo.type" var="i18ntype"/>


<%@ attribute name="patient"      required="true"  %>
<%@ attribute name="requestedBy"  required="true"  %>
<%@ attribute name="dueDate"      required="true"  %>
<%@ attribute name="studyType"    required="true"  %>

<section class="rounded-2xl border border-border bg-soft shadow-sm">
    <div class="p-5 md:p-6">
        <div class="grid grid-cols-1 md:grid-cols-5 gap-6 text-sm">
            <div class="col-span-1">
                <div class="text-muted mb-1 flex items-center gap-2">
                    <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M12 12a5 5 0 100-10 5 5 0 000 10zm7 9a7 7 0 10-14 0h14z"/>
                    </svg>
                    <c:out value="${i18npatient}"/>
                </div>
                <div class="text-ink font-medium"><c:out value="${patient}"/></div>
            </div>

            <div class="col-span-1">
                <div class="text-muted mb-1 flex items-center gap-2">
                    <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M8 7V3m8 4V3M3 11h18M5 21h14a2 2 0 002-2V7H3v12a2 2 0 002 2z"/>
                    </svg>
                    <c:out value="${i18nrequest}"/>
                </div>
                <div class="text-ink font-medium"><c:out value="${requestedBy}"/></div>
            </div>

            <div class="col-span-1">
                <div class="text-muted mb-1 flex items-center gap-2">
                    <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M8 7V3m8 4V3M3 11h18M5 21h14a2 2 0 002-2V7H3v12a2 2 0 002 2z"/>
                    </svg>
                    D<c:out value="${i18ndate}"/>
                </div>
                <div class="text-ink font-medium"><c:out value="${dueDate}"/></div>
            </div>

            <div class="col-span-1">
                <div class="text-muted mb-1"><c:out value="${i18ntype}"/></div>
                <span class="inline-flex items-center rounded-full bg-chip text-ink text-xs font-semibold px-2.5 py-1">
          <c:out value="${studyType}"/>
        </span>
            </div>

            <div class="md:col-span-1 col-span-1 md:col-start-5 md:row-span-2"></div>
        </div>
    </div>
</section>
