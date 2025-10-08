<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
  <%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
      <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
        <%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
          <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
          <%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

            <spring:message code="profile.edit.title" var="i18nEditProfileTitle" />
            <spring:message code="profile.edit.subtitle" var="i18nEditProfileSubtitle" />
            <spring:message code="form.actions.save" var="i18nSave" />
            <spring:message code="form.actions.cancel" var="i18nCancel" />

            <spring:message code="form.field.firstName.placeholder" var="firstNamePlaceholder" />
            <spring:message code="form.field.lastName.placeholder" var="lastNamePlaceholder" />
            <spring:message code="form.field.email.placeholder" var="emailPlaceholder" />
            <spring:message code="form.field.mobile.placeholder" var="mobilePlaceholder" />
            <spring:message code="form.field.coverageName.placeholder" var="coverageNamePlaceholder" />
            <spring:message code="form.field.coveragePlan.placeholder" var="coveragePlanPlaceholder" />
            <spring:message code="form.field.affiliateNumber.placeholder" var="affiliateNumberPlaceholder" />
            <spring:message code="form.field.locale.placeholder" var="localePlaceholder" />
            <spring:message code="form.field.locale.option.es" var="localeEs" />
            <spring:message code="form.field.locale.option.en" var="localeEn" />

            <c:url value="/profile" var="backUrl" />

            <sec:authorize access="hasRole('PATIENT')" var="isPatientRole"/>
            <paw:appLayout pageTitle="${i18nEditProfileTitle}" pageSubtitle="${i18nEditProfileSubtitle}"
              activeNav="profile" backHref="${backUrl}" isPatient="${isPatientRole}"
              avatarText="${fn:substring(patient.firstName,0,1)}${fn:substring(patient.lastName,0,1)}">

              <div class="w-full max-w-4xl mx-auto">
                <c:url value="/profile/edit-patient-profile" var="formActionUrl" />
                <form:form modelAttribute="patientProfileForm" method="POST" action="${formActionUrl}"
                  class="space-y-6">

                  <!-- Personal Information Section -->
                  <div class="bg-white rounded-xl border border-border shadow-sm">
                    <div class="px-6 py-4 border-b border-border">
                      <h3 class="text-lg font-semibold text-ink">
                        <spring:message code="profile.section.personal" text="Información Personal" />
                      </h3>
                    </div>

                    <div class="p-6 space-y-6">
                      <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                        <div>
                          <label for="firstName" class="block text-sm font-medium text-ink mb-2">
                            <spring:message code="form.field.firstName" text="Nombre" /> <span
                              class="text-red-500">*</span>
                          </label>
                          <form:input path="firstName"
                            class="w-full px-4 py-3 border border-border rounded-lg focus:ring-2 focus:ring-primary focus:border-primary transition-colors"
                            placeholder="${firstNamePlaceholder}" />
                          <form:errors path="firstName" class="text-red-500 text-sm mt-1" />
                        </div>

                        <div>
                          <label for="lastName" class="block text-sm font-medium text-ink mb-2">
                            <spring:message code="form.field.lastName" text="Apellido" /> <span
                              class="text-red-500">*</span>
                          </label>
                          <form:input path="lastName"
                            class="w-full px-4 py-3 border border-border rounded-lg focus:ring-2 focus:ring-primary focus:border-primary transition-colors"
                            placeholder="${lastNamePlaceholder}" />
                          <form:errors path="lastName" class="text-red-500 text-sm mt-1" />
                        </div>
                      </div>

                      <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                        <div>
                          <label for="email" class="block text-sm font-medium text-ink mb-2">
                            <spring:message code="form.field.email" text="Correo Electrónico" /> <span
                              class="text-red-500">*</span>
                          </label>
                          <form:input path="email" type="email"
                            class="w-full px-4 py-3 border border-border rounded-lg focus:ring-2 focus:ring-primary focus:border-primary transition-colors"
                            placeholder="${emailPlaceholder}" />
                          <form:errors path="email" class="text-red-500 text-sm mt-1" />
                        </div>

                        <div>
                          <label for="mobile" class="block text-sm font-medium text-ink mb-2">
                            <spring:message code="form.field.mobile" text="Teléfono" /> <span
                              class="text-red-500">*</span>
                          </label>
                          <form:input path="mobile"
                            class="w-full px-4 py-3 border border-border rounded-lg focus:ring-2 focus:ring-primary focus:border-primary transition-colors"
                            placeholder="${mobilePlaceholder}" />
                          <form:errors path="mobile" class="text-red-500 text-sm mt-1" />
                        </div>
                      </div>

                    </div>
                  </div>

                  <div class="bg-white rounded-xl border border-border shadow-sm">
                    <div class="px-6 py-4 border-b border-border">
                      <h3 class="text-lg font-semibold text-ink">
                        <spring:message code="profile.section.medical" text="Información Médica" />
                      </h3>
                    </div>

                    <div class="p-6 space-y-6">
                      <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                        <div>
                          <label for="coverageName" class="block text-sm font-medium text-ink mb-2">
                            <spring:message code="form.field.coverageName" text="Cobertura" /> <span
                              class="text-red-500">*</span>
                          </label>
                          <form:input path="coverageName"
                            class="w-full px-4 py-3 border border-border rounded-lg focus:ring-2 focus:ring-primary focus:border-primary transition-colors"
                            placeholder="${coverageNamePlaceholder}" />
                          <form:errors path="coverageName" class="text-red-500 text-sm mt-1" />
                        </div>

                        <div>
                          <label for="coveragePlan" class="block text-sm font-medium text-ink mb-2">
                            <spring:message code="form.field.coveragePlan" text="Plan" /> <span
                              class="text-red-500">*</span>
                          </label>
                          <form:input path="coveragePlan"
                            class="w-full px-4 py-3 border border-border rounded-lg focus:ring-2 focus:ring-primary focus:border-primary transition-colors"
                            placeholder="${coveragePlanPlaceholder}" />
                          <form:errors path="coveragePlan" class="text-red-500 text-sm mt-1" />
                        </div>
                      </div>

                      <div>
                        <label for="affiliateNumber" class="block text-sm font-medium text-ink mb-2">
                          <spring:message code="form.field.affiliateNumber" text="Número de Afiliado" /> <span
                            class="text-red-500">*</span>
                        </label>
                        <form:input path="affiliateNumber"
                          class="w-full px-4 py-3 border border-border rounded-lg focus:ring-2 focus:ring-primary focus:border-primary transition-colors"
                          placeholder="${affiliateNumberPlaceholder}" />
                        <form:errors path="affiliateNumber" class="text-red-500 text-sm mt-1" />
                      </div>
                    </div>
                  </div>

                  <!-- Site Configuration Section -->
                  <div class="bg-white rounded-xl border border-border shadow-sm">
                    <div class="px-6 py-4 border-b border-border">
                      <h3 class="text-lg font-semibold text-ink">
                        <spring:message code="profile.section.site" text="Configuración del Sitio" />
                      </h3>
                    </div>

                    <div class="p-6 space-y-6">
                      <div>
                        <label for="locale" class="block text-sm font-medium text-ink mb-2">
                          <spring:message code="form.field.locale" text="Idioma" /> <span class="text-red-500">*</span>
                        </label>
                        <form:select path="locale"
                          class="w-full px-4 py-3 border border-border rounded-lg focus:ring-2 focus:ring-primary focus:border-primary transition-colors">
                          <form:option value="" label="${localePlaceholder}" />
                          <form:option value="es" label="${localeEs}" />
                          <form:option value="en" label="${localeEn}" />
                        </form:select>
                        <form:errors path="locale" class="text-red-500 text-sm mt-1" />
                      </div>
                    </div>
                  </div>

                  <div class="flex items-center justify-end gap-4 pt-6">
                    <a href="${backUrl}"
                      class="px-6 py-3 border border-border text-ink rounded-lg hover:bg-soft transition-colors">
                      <spring:message code="form.actions.cancel" text="Cancelar" />
                    </a>
                    <button type="submit"
                      class="px-6 py-3 bg-primary text-white rounded-lg hover:bg-primaryH focus:outline-none focus:ring-2 focus:ring-primary focus:ring-offset-2 transition-colors">
                      <spring:message code="form.actions.save" text="Guardar" />
                    </button>
                  </div>
                </form:form>
              </div>
            </paw:appLayout>