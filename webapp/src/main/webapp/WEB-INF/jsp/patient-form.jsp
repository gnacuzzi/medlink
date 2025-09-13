<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<spring:message code="patientForm.title" var="title"/>
<spring:message code="patientForm.subtitle" var="subtitle"/>

<spring:message code="patientForm.section.patient" var="i18nSectionPatient" text="Datos del paciente"/>
<spring:message code="patientForm.firstName"        var="i18nFirstName"      text="Nombre"/>
<spring:message code="patientForm.lastName"         var="i18nLastName"       text="Apellido"/>
<spring:message code="patientForm.email"            var="i18nEmail"          text="Correo electrónico"/>
<spring:message code="patientForm.phone"            var="i18nPhone"          text="Teléfono"/>
<spring:message code="patientForm.dob"              var="i18nDob"            text="Fecha de nacimiento"/>
<spring:message code="patientForm.document"         var="i18nDocument"       text="Documento"/>
<spring:message code="patientForm.password"         var="i18nPassword"       text="Contraseña"/>
<spring:message code="patientForm.section.coverage" var="i18nCoverageSection" text="Cobertura"/>
<spring:message code="patientForm.coverageName"    var="i18nCoverageName"    text="Obra social / Prepaga"/>
<spring:message code="patientForm.coveragePlan"    var="i18nCoveragePlan"    text="Plan"/>
<spring:message code="patientForm.afiliateNumber" var="i18nAffiliateNumber" text="N° de afiliado"/>

<spring:message code="patientForm.actions.save" var="i18nSave"/>
<spring:message code="patientForm.actions.cancel" var="i18nCancel"/>

<jsp:useBean id="now" class="java.util.Date"/>
<fmt:formatDate value="${now}" pattern="yyyy-MM-dd" var="today"/>

<c:url value="/" var="backUrl"/>

<spring:htmlEscape defaultHtmlEscape="true"/>

<paw:appLayout
        pageTitle="${title}"
        pageSubtitle="${subtitle}"
        activeNav="patients"
        backHref="${backUrl}"
        metaRight=""
>
    <form:form modelAttribute="patientForm" method="post"
               cssClass="w-full max-w-5xl mx-auto space-y-6">

        <paw:sectionCard title="${i18nSectionPatient}">
            <paw:formRow cols="2">

                <paw:formField label="${i18nFirstName}" forId="firstName">
                    <form:input path="firstName" id="firstName"
                                cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                    <form:errors path="firstName" element="p" cssClass="text-xs text-red-600 mt-1"/>
                </paw:formField>

                <paw:formField label="${i18nLastName}" forId="lastName">
                    <form:input path="lastName" id="lastName"
                                cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                    <form:errors path="lastName" element="p" cssClass="text-xs text-red-600 mt-1"/>
                </paw:formField>

                <paw:formField label="${i18nEmail}" forId="email">
                    <form:input path="email" id="email"
                                cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                    <form:errors path="email" element="p" cssClass="text-xs text-red-600 mt-1"/>
                </paw:formField>

                <paw:formField label="${i18nPassword}" forId="password">
                    <form:input path="password" id="password"
                                cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                    <form:errors path="password" element="p" cssClass="text-xs text-red-600 mt-1"/>
                </paw:formField>

                <paw:formField label="${i18nPhone}" forId="mobile">
                    <form:input path="mobile" id="mobile" type="tel"
                                cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                    <form:errors path="mobile" element="p" cssClass="text-xs text-red-600 mt-1"/>
                </paw:formField>

                <paw:formField label="${i18nDob}" forId="dateOfBirth">
                    <form:input path="dateOfBirth" id="dateOfBirth" type="date"
                                cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"
                                max="${today}"/>
                    <form:errors path="dateOfBirth" element="p" cssClass="text-xs text-red-600 mt-1"/>
                </paw:formField>

                <paw:formField label="${i18nDocument}" forId="idNumber">
                    <form:input path="idNumber" id="idNumber"
                                cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                    <form:errors path="idNumber" element="p" cssClass="text-xs text-red-600 mt-1"/>
                </paw:formField>

            </paw:formRow>
        </paw:sectionCard>


        <paw:sectionCard title="${i18nCoverageSection}">
            <paw:formRow cols="2">

                <paw:formField label="${i18nCoverageName}" forId="coverageName">
                    <form:input path="coverageName" id="coverageName"
                                cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                    <form:errors path="coverageName" element="p" cssClass="text-xs text-red-600 mt-1"/>
                </paw:formField>

                <paw:formField label="${i18nCoveragePlan}" forId="coveragePlan">
                    <form:input path="coveragePlan" id="coveragePlan"
                                cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                    <form:errors path="coveragePlan" element="p" cssClass="text-xs text-red-600 mt-1"/>
                </paw:formField>

                <paw:formField label="${i18nAffiliateNumber}" forId="afiliateNumber">
                    <form:input path="affiliateNumber" id="afiliateNumber"
                                cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                    <form:errors path="affiliateNumber" element="p" cssClass="text-xs text-red-600 mt-1"/>
                </paw:formField>

            </paw:formRow>
        </paw:sectionCard>

        <!-- Acciones -->
        <div class="flex items-center justify-end gap-3">
            <a href="${backUrl}" class="px-4 py-2 rounded-xl border border-border bg-white hover:bg-soft text-sm">
                    ${i18nCancel}
            </a>
            <button type="submit" class="px-4 py-2 rounded-xl bg-primary text-white text-sm hover:bg-primaryLight">
                    ${i18nSave}
            </button>
        </div>
    </form:form>
</paw:appLayout>
