<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

<spring:message code="profile.edit.office.title" var="i18nEditProfileTitle" />
<spring:message code="profile.edit.office.subtitle" var="i18nEditProfileSubtitle"/>
<spring:message code="form.actions.save" var="i18nSave"/>
<spring:message code="form.actions.cancel" var="i18nCancel"/>

<!-- Placeholder messages -->
<spring:message code="form.field.address.placeholder" var="addressPlaceholder"/>
<spring:message code="form.field.city.placeholder" var="cityPlaceholder"/>
<spring:message code="form.field.postalCode.placeholder" var="postalCodePlaceholder"/>
<spring:message code="form.field.country.placeholder" var="countryPlaceholder"/>

<c:url value="/profile" var="backUrl"/>

<sec:authorize access="hasRole('PATIENT')" var="isPatientRole"/>
<paw:appLayout
        pageTitle="${i18nEditProfileTitle}"
        pageSubtitle="${i18nEditProfileSubtitle}"
        activeNav="profile"
        backHref="${backUrl}"
        isPatient="${isPatientRole}"
        avatarText="${fn:substring(medic.firstName,0,1)}${fn:substring(medic.lastName,0,1)}">

  <div class="w-full max-w-5xl mx-auto space-y-6">

    <!-- Success/Error Messages -->
    <c:if test="${not empty successMessageCode}">
      <div class="bg-green-50 border border-green-200 text-green-800 px-4 py-3 rounded-lg">
        <spring:message code="${successMessageCode}" />
      </div>
    </c:if>
    
    <c:if test="${not empty error}">
      <div class="bg-red-50 border border-red-200 text-red-800 px-4 py-3 rounded-lg">
        <c:out value="${error}" />
      </div>
    </c:if>

    <form:form modelAttribute="officeInfoForm" method="post" action="/profile/edit-office-info" class="space-y-6">

      <!-- Office Information Section -->
      <div class="bg-white rounded-xl border border-border shadow-sm">
        <div class="px-6 py-4 border-b border-border">
          <h3 class="text-lg font-semibold text-ink">
            <spring:message code="profile.section.office" text="Información de la Oficina"/>
          </h3>
        </div>
        
        <div class="p-6 space-y-6">
          <div>
            <label for="address" class="block text-sm font-medium text-ink mb-2">
              <spring:message code="form.field.address" text="Dirección"/> <span class="text-red-500">*</span>
            </label>
            <form:input path="address" 
                        class="w-full px-4 py-3 border border-border rounded-lg focus:ring-2 focus:ring-primary focus:border-primary transition-colors"
                        placeholder="${addressPlaceholder}"/>
            <form:errors path="address" class="text-red-500 text-sm mt-1"/>
          </div>

          <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
            <div>
              <label for="city" class="block text-sm font-medium text-ink mb-2">
                <spring:message code="form.field.city" text="Ciudad"/> <span class="text-red-500">*</span>
              </label>
              <form:input path="city" 
                          class="w-full px-4 py-3 border border-border rounded-lg focus:ring-2 focus:ring-primary focus:border-primary transition-colors"
                          placeholder="${cityPlaceholder}"/>
              <form:errors path="city" class="text-red-500 text-sm mt-1"/>
            </div>

            <div>
              <label for="postalCode" class="block text-sm font-medium text-ink mb-2">
                <spring:message code="form.field.postalCode" text="Código Postal"/> <span class="text-red-500">*</span>
              </label>
              <form:input path="postalCode" 
                          class="w-full px-4 py-3 border border-border rounded-lg focus:ring-2 focus:ring-primary focus:border-primary transition-colors"
                          placeholder="${postalCodePlaceholder}"/>
              <form:errors path="postalCode" class="text-red-500 text-sm mt-1"/>
            </div>

            <div>
              <label for="country" class="block text-sm font-medium text-ink mb-2">
                <spring:message code="form.field.country" text="País"/> <span class="text-red-500">*</span>
              </label>
              <form:input path="country" 
                          class="w-full px-4 py-3 border border-border rounded-lg focus:ring-2 focus:ring-primary focus:border-primary transition-colors"
                          placeholder="${countryPlaceholder}"/>
              <form:errors path="country" class="text-red-500 text-sm mt-1"/>
            </div>
          </div>
        </div>
      </div>

      <div class="flex items-center justify-end gap-4 pt-6">
        <a href="${backUrl}" 
           class="px-6 py-3 border border-border text-ink rounded-lg hover:bg-soft transition-colors">
          <spring:message code="form.actions.cancel" text="Cancelar"/>
        </a>
        <button type="submit" 
                class="px-6 py-3 bg-primary text-white rounded-lg hover:bg-primaryH focus:outline-none focus:ring-2 focus:ring-primary focus:ring-offset-2 transition-colors">
          <spring:message code="form.actions.save" text="Guardar"/>
        </button>
      </div>
    </form:form>
  </div>
</paw:appLayout>
