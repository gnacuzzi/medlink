<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<%@ attribute name="inputName" required="true" type="java.lang.String" %>
<%@ attribute name="accept" required="false" type="java.lang.String" %>
<%@ attribute name="max" required="false" type="java.lang.String" %>

<spring:message code="uploadDropzone.choose" var="i18nchoose"/>

<section class="rounded-2xl border border-border bg-soft shadow-sm">
    <div class="p-5 md:p-6">
        <h2 class="text-base font-semibold text-ink mb-4">
            <spring:message code="request.prescription.title" text="Prescription Upload"/>
        </h2>

        <div class="rounded-2xl border-2 border-dashed border-primary/30 bg-primary/5 p-8 md:p-12">
            <div class="flex flex-col items-center text-center gap-3">
                <svg class="h-12 w-12 text-muted" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M12 16V7m0 0l-4 4m4-4l4 4M4 17v2a1 1 0 001 1h14a1 1 0 001-1v-2"/>
                </svg>

                <p class="text-lg font-medium text-ink">
                    <spring:message code="request.prescription.drop" text="Drop your prescription here,"/>
                </p>
                <p class="text-sm text-muted">
                    <spring:message code="request.prescription.supported" text="Supports PDF, JPG, PNG, DOC files up to 10MB"/>
                </p>
                <button type="button"
                        class="mt-2 inline-flex items-center rounded-xl border border-primary/40 text-primary bg-soft px-4 py-2 text-sm font-semibold hover:bg-chip focus:outline-none focus-visible:ring-4 focus-visible:ring-primary/20">
                    <c:out value="${i18nchoose}"/>
                </button>
            </div>
        </div>
    </div>
</section>
