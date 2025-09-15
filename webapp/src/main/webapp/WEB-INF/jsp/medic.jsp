<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
  <%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
      <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
        <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

          <spring:message code="medic.details" var="i18nMedicDetails" />
          <spring:message code="medic.idnumber" var="i18nMedicIdNumber" />
          <spring:message code="appointment.create.new" var="createAppointment" />

          <c:url value="/medics" var="backUrl" />
          <c:url value="/appointments/create/${medic.id}" var="createAppointmentUrl" />

          <paw:appLayout pageTitle="${i18nMedicDetails}" pageSubtitle="${i18nMedicIdNumber} ${medic.idNumber}"
            activeNav="medics" backHref="${backUrl}"
            avatarText="${fn:substring(medic.firstName,0,1)}${fn:substring(medic.lastName,0,1)}" isPatient="true">

            <div class="w-full max-w-5xl mx-auto space-y-6">

              <!-- Botón de crear cita - Solo visible para pacientes -->
              <c:if test="${sessionScope['SPRING_SECURITY_CONTEXT'].authentication.principal.roleId != medic.id}">
                <div class="flex justify-end mb-4">
                  <a href="${createAppointmentUrl}" class="inline-flex items-center gap-2 px-4 py-2 bg-green-600 text-white text-sm font-medium rounded-lg
                      hover:bg-green-700 focus:outline-none focus:ring-4 focus:ring-green-200 transition-colors">
                    <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24"
                      stroke="currentColor">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                        d="M12 6v6m0 0v6m0-6h6m-6 0H6" />
                    </svg>
                    ${createAppointment}
                  </a>
                </div>
              </c:if>

              <paw:medicInfo name="${medic.firstName} ${medic.lastName}" phone="${medic.mobile}" email="${medic.email}"
                specialty="${medic.specialty}" licensenumber="${medic.licenseNumber}" />
            </div>
          </paw:appLayout>