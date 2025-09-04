<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<spring:message code="patientinfo.title"           var="i18nTitle"/>
<spring:message code="patientinfo.field.age"       var="i18nAge"/>
<spring:message code="patientinfo.field.name"       var="i18nName"/>
<spring:message code="patientinfo.field.phone"     var="i18nPhone"/>
<spring:message code="patientinfo.field.email"     var="i18nEmail"/>
<spring:message code="patientinfo.coverage.name"   var="i18nCoverageName"/>
<spring:message code="coverage.plan" var="i18nCoveragePlan"/>
<spring:message code="patientinfo.title" var="i18nTitle"/>


<%@ attribute name="title"         required="false" %>
<%@ attribute name="name"           required="false" %>
<%@ attribute name="age"           required="false" %>
<%@ attribute name="phone"         required="false" %>
<%@ attribute name="email"         required="false" %>
<%@ attribute name="coveragename"       required="false" %>
<%@ attribute name="coverageplan"     required="false" %>



<section class="rounded-2xl border border-border bg-soft shadow-sm">
    <!-- Header -->
    <div class="px-5 py-3 border-b border-border flex items-center gap-2">
        <svg class="h-5 w-5 text-muted" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
            <path stroke-linecap="round" stroke-linejoin="round" d="M5.5 7.5A2.5 2.5 0 018 5h8a2.5 2.5 0 012.5 2.5V18a2 2 0 01-2 2H7a2 2 0 01-2-2V7.5z"/>
        </svg>
        <h3 class="text-base font-semibold text-ink">
            <spring:message code="patientinfo.title" text="Información del paciente"/>
        </h3>
    </div>

    <!-- Body: 2 columnas -->
    <div class="p-6 grid grid-cols-1 md:grid-cols-2 gap-x-12 gap-y-6">

        <!-- Columna izquierda: Nombre / Email / Cobertura -->
        <div class="space-y-6">
            <div>
                <div class="text-muted text-sm"><spring:message code="patientinfo.field.name" text="Nombre"/></div>
                <div class="text-ink font-semibold">
                    <c:out value="${name}"/>
                </div>
            </div>

            <div>
                <div class="text-muted text-sm"><spring:message code="patientinfo.field.email" text="Correo electrónico"/></div>
                <div class="text-ink font-semibold break-all">
                    <c:out value="${email}"/>
                </div>
            </div>

            <div>
                <div class="text-muted text-sm"><spring:message code="patientinfo.coverage.name" text="Cobertura"/></div>
                <div class="text-ink font-semibold">
                    <c:out value="${coveragename}"/>
                </div>
            </div>
        </div>

        <!-- Columna derecha: Edad / Teléfono / Plan -->
        <div class="space-y-6">
            <div>
                <div class="text-muted text-sm"><spring:message code="patientinfo.field.age" text="Edad"/></div>
                <div class="text-ink font-semibold">
                    <c:out value="${age}"/>
                </div>
            </div>

            <div>
                <div class="text-muted text-sm"><spring:message code="patientinfo.field.phone" text="Teléfono"/></div>
                <div class="text-ink font-semibold">
                    <c:out value="${phone}"/>
                </div>
            </div>

            <div>
                <div class="text-muted text-sm"><spring:message code="coverage.plan" text="Plan"/></div>
                <div class="text-ink font-semibold">
                    <c:out value="${coverageplan}"/>
                </div>
            </div>
        </div>

    </div>
</section>