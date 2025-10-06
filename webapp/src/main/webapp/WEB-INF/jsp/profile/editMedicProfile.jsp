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

            <!-- Placeholder messages -->
            <spring:message code="form.field.firstName.placeholder" var="firstNamePlaceholder" />
            <spring:message code="form.field.lastName.placeholder" var="lastNamePlaceholder" />
            <spring:message code="form.field.email.placeholder" var="emailPlaceholder" />
            <spring:message code="form.field.mobile.placeholder" var="mobilePlaceholder" />
            <spring:message code="form.field.specialty.placeholder" var="specialtyPlaceholder" />
            <spring:message code="form.field.licenseNumber.placeholder" var="licenseNumberPlaceholder" />
            <spring:message code="form.field.address.placeholder" var="addressPlaceholder" />
            <spring:message code="form.field.city.placeholder" var="cityPlaceholder" />
            <spring:message code="form.field.postalCode.placeholder" var="postalCodePlaceholder" />
            <spring:message code="form.field.country.placeholder" var="countryPlaceholder" />
            <spring:message code="form.field.appointmentDuration.placeholder" var="appointmentDurationPlaceholder" />
            <spring:message code="form.field.locale.placeholder" var="localePlaceholder" />
            <spring:message code="form.field.locale.option.es" var="localeEs" />
            <spring:message code="form.field.locale.option.en" var="localeEn" />

            <c:url value="/profile" var="backUrl" />

            <sec:authorize access="hasRole('PATIENT')" var="isPatientRole"/>
            <paw:appLayout pageTitle="${i18nEditProfileTitle}" pageSubtitle="${i18nEditProfileSubtitle}"
              activeNav="profile" backHref="${backUrl}" isPatient="${isPatientRole}"
              avatarText="${fn:substring(medic.firstName,0,1)}${fn:substring(medic.lastName,0,1)}">

              <div class="w-full max-w-5xl mx-auto space-y-6">

                <form:form modelAttribute="medicProfileForm" method="post" action="/edit-medic-profile"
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

                        <div>
                          <label for="email" class="block text-sm font-medium text-ink mb-2">
                            <spring:message code="form.field.email" text="Email" /> <span class="text-red-500">*</span>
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

                  <!-- Professional Information Section -->
                  <div class="bg-white rounded-xl border border-border shadow-sm">
                    <div class="px-6 py-4 border-b border-border">
                      <h3 class="text-lg font-semibold text-ink">
                        <spring:message code="profile.section.professional" text="Información Profesional" />
                      </h3>
                    </div>

                    <div class="p-6 space-y-6">
                      <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                        <div>
                          <label for="specialty" class="block text-sm font-medium text-ink mb-2">
                            <spring:message code="form.field.specialty" text="Especialidad" /> <span
                              class="text-red-500">*</span>
                          </label>
                          <form:input path="specialty"
                            class="w-full px-4 py-3 border border-border rounded-lg focus:ring-2 focus:ring-primary focus:border-primary transition-colors"
                            placeholder="${specialtyPlaceholder}" />
                          <form:errors path="specialty" class="text-red-500 text-sm mt-1" />
                        </div>

                        <div>
                          <label for="licenseNumber" class="block text-sm font-medium text-ink mb-2">
                            <spring:message code="form.field.licenseNumber" text="Número de Matrícula" /> <span
                              class="text-red-500">*</span>
                          </label>
                          <form:input path="licenseNumber"
                            class="w-full px-4 py-3 border border-border rounded-lg focus:ring-2 focus:ring-primary focus:border-primary transition-colors"
                            placeholder="${licenseNumberPlaceholder}" />
                          <form:errors path="licenseNumber" class="text-red-500 text-sm mt-1" />
                        </div>
                      </div>
                    </div>
                  </div>

                  <!-- Office Information Section -->
                  <div class="bg-white rounded-xl border border-border shadow-sm">
                    <div class="px-6 py-4 border-b border-border">
                      <h3 class="text-lg font-semibold text-ink">
                        <spring:message code="profile.section.office" text="Información de Consultorio" />
                      </h3>
                    </div>

                    <div class="p-6 space-y-6">
                      <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                        <div class="md:col-span-2">
                          <label for="address" class="block text-sm font-medium text-ink mb-2">
                            <spring:message code="form.field.address" text="Dirección" /> <span
                              class="text-red-500">*</span>
                          </label>
                          <form:input path="address"
                            class="w-full px-4 py-3 border border-border rounded-lg focus:ring-2 focus:ring-primary focus:border-primary transition-colors"
                            placeholder="${addressPlaceholder}" />
                          <form:errors path="address" class="text-red-500 text-sm mt-1" />
                        </div>

                        <div>
                          <label for="city" class="block text-sm font-medium text-ink mb-2">
                            <spring:message code="form.field.city" text="Ciudad" /> <span class="text-red-500">*</span>
                          </label>
                          <form:input path="city"
                            class="w-full px-4 py-3 border border-border rounded-lg focus:ring-2 focus:ring-primary focus:border-primary transition-colors"
                            placeholder="${cityPlaceholder}" />
                          <form:errors path="city" class="text-red-500 text-sm mt-1" />
                        </div>

                        <div>
                          <label for="postalCode" class="block text-sm font-medium text-ink mb-2">
                            <spring:message code="form.field.postalCode" text="Código Postal" /> <span
                              class="text-red-500">*</span>
                          </label>
                          <form:input path="postalCode"
                            class="w-full px-4 py-3 border border-border rounded-lg focus:ring-2 focus:ring-primary focus:border-primary transition-colors"
                            placeholder="${postalCodePlaceholder}" />
                          <form:errors path="postalCode" class="text-red-500 text-sm mt-1" />
                        </div>

                        <div>
                          <label for="country" class="block text-sm font-medium text-ink mb-2">
                            <spring:message code="form.field.country" text="País" /> <span class="text-red-500">*</span>
                          </label>
                          <form:input path="country"
                            class="w-full px-4 py-3 border border-border rounded-lg focus:ring-2 focus:ring-primary focus:border-primary transition-colors"
                            placeholder="${countryPlaceholder}" />
                          <form:errors path="country" class="text-red-500 text-sm mt-1" />
                        </div>

                        <div>
                          <label for="appointmentDuration" class="block text-sm font-medium text-ink mb-2">
                            <spring:message code="form.field.appointmentDuration" text="Duración de Cita (minutos)" />
                            <span class="text-red-500">*</span>
                          </label>
                          <form:input path="appointmentDuration"
                            class="w-full px-4 py-3 border border-border rounded-lg focus:ring-2 focus:ring-primary focus:border-primary transition-colors"
                            placeholder="${appointmentDurationPlaceholder}" />
                          <form:errors path="appointmentDuration" class="text-red-500 text-sm mt-1" />
                        </div>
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
                      class="px-6 py-3 text-ink border border-border rounded-lg hover:bg-soft transition-colors">
                      ${i18nCancel}
                    </a>
                    <button type="submit"
                      class="px-6 py-3 bg-primary text-white rounded-lg hover:bg-primary-dark transition-colors">
                      ${i18nSave}
                    </button>
                  </div>
                </form:form>

              </div>

            </paw:appLayout>