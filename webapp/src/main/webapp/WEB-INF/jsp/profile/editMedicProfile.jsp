<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<spring:message code="profile.edit.title" var="title" text="Editar información de oficina"/>
<spring:message code="profile.edit.subtitle" var="subtitle" text="Actualiza la información de tu consultorio"/>

<spring:message code="profile.edit.section.office" var="i18nSectionOffice" text="Información de la oficina"/>
<spring:message code="officeForm.address" var="i18nAddress" text="Dirección"/>
<spring:message code="officeForm.city" var="i18nCity" text="Ciudad"/>
<spring:message code="officeForm.postalCode" var="i18nPostalCode" text="Código postal"/>
<spring:message code="officeForm.country" var="i18nCountry" text="País"/>

<spring:message code="officeForm.actions.save" var="i18nSave" text="Guardar cambios"/>
<spring:message code="officeForm.actions.cancel" var="i18nCancel" text="Cancelar"/>

<spring:message code="officeForm.placeholder.address" var="i18nAddressPlaceholder" text="Ej: Av. Corrientes 1234"/>
<spring:message code="officeForm.placeholder.city" var="i18nCityPlaceholder" text="Ej: Buenos Aires"/>
<spring:message code="officeForm.placeholder.postalCode" var="i18nPostalCodePlaceholder" text="Ej: 1043"/>
<spring:message code="officeForm.placeholder.country" var="i18nCountryPlaceholder" text="Ej: Argentina"/>

<c:url value="/profile" var="backUrl"/>

<paw:appLayout
        pageTitle="${title}"
        pageSubtitle="${subtitle}"
        activeNav="profile"
        backHref="${backUrl}"
        avatarText="${fn:substring(medic.firstName,0,1)}${fn:substring(medic.lastName,0,1)}">

    <div class="w-full max-w-4xl mx-auto">
        <form:form modelAttribute="officeInfoForm" method="post" cssClass="space-y-6">

            <paw:sectionCard title="${i18nSectionOffice}">
                <paw:formRow cols="2">

                    <paw:formField label="${i18nAddress}" forId="address">
                        <form:input path="address" id="address"
                                    cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"
                                    placeholder="${i18nAddressPlaceholder}"/>
                        <form:errors path="address" element="p" cssClass="text-xs text-red-600 mt-1"/>
                    </paw:formField>

                    <paw:formField label="${i18nCity}" forId="city">
                        <form:input path="city" id="city"
                                    cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"
                                    placeholder="${i18nCityPlaceholder}"/>
                        <form:errors path="city" element="p" cssClass="text-xs text-red-600 mt-1"/>
                    </paw:formField>

                    <paw:formField label="${i18nPostalCode}" forId="postalCode">
                        <form:input path="postalCode" id="postalCode"
                                    cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"
                                    placeholder="${i18nPostalCodePlaceholder}"/>
                        <form:errors path="postalCode" element="p" cssClass="text-xs text-red-600 mt-1"/>
                    </paw:formField>

                    <paw:formField label="${i18nCountry}" forId="country">
                        <form:input path="country" id="country"
                                    cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"
                                    placeholder="${i18nCountryPlaceholder}"/>
                        <form:errors path="country" element="p" cssClass="text-xs text-red-600 mt-1"/>
                    </paw:formField>

                </paw:formRow>
            </paw:sectionCard>

            <div class="flex items-center justify-center gap-3">
                <a href="${backUrl}" class="px-6 py-2 rounded-xl border border-border bg-white hover:bg-soft text-sm transition-colors">
                        ${i18nCancel}
                </a>
                <button type="submit" class="px-6 py-2 rounded-xl bg-primary text-white text-sm hover:bg-primaryLight transition-colors">
                        ${i18nSave}
                </button>
            </div>
        </form:form>
    </div>
</paw:appLayout>
