<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
  <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
    <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
      <%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
        <%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

          <spring:message code="request.title" var="i18nTitle" />
          <spring:message code="request.subtitle" var="i18nSubtitle" />
          <spring:message code="select.placeholder" var="i18nSelect" />

          <spring:message code="request.study.section" var="i18nStudyDetails" />
          <spring:message code="request.physician.name" var="i18nPhysicianName" />

          <spring:message code="request.study.type" var="i18nStudyType" />
          <spring:message code="request.study.indication" var="i18nIndication" />
          <spring:message code="request.study.indication.help" var="i18nIndicationHelp" />

          <spring:message code="request.attachments.section" var="i18nAttachments" />
          <spring:message code="request.prescription.supported" var="i18nSupported" />
          <spring:message code="request.upload.browse" var="i18nBrowse" />
          <spring:message code="request.upload.none" var="i18nNone" />
          <spring:message code="request.upload.count" var="i18nCount" />

          <spring:message code="patientForm.actions.send" var="i18nSend" />
          <spring:message code="patientForm.actions.cancel" var="i18nCancel" />

          <c:url value="/patients/${patient.id}" var="backUrl" />

          <paw:appLayout pageTitle="${i18nTitle}" pageSubtitle="${i18nSubtitle}" activeNav="patients"
            backHref="${backUrl}">
            <form:form modelAttribute="examForm" method="post" enctype="multipart/form-data"
              cssClass="w-full max-w-5xl mx-auto space-y-8">

              <form:hidden path="patientId" />
              <form:hidden path="appointmentId" />

              <!-- Appointment Information (if creating from appointment) -->
              <c:if test="${not empty appointment}">
                <div class="bg-gradient-to-r from-blue-50 to-indigo-50 rounded-lg border border-blue-200 p-4 mb-6">
                  <div class="flex items-center gap-2 mb-3">
                    <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4 text-blue-600" fill="none"
                      viewBox="0 0 24 24" stroke="currentColor">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                        d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
                    </svg>
                    <span class="text-sm font-medium text-blue-800">
                      <spring:message code="exam.request.from.appointment.patient"
                        arguments="${patient.user.firstName} ${patient.user.lastName}" />
                    </span>
                  </div>

                  <div class="flex items-center gap-4 text-xs text-blue-700">
                    <div class="flex items-center gap-1">
                      <svg xmlns="http://www.w3.org/2000/svg" class="h-3 w-3" fill="none" viewBox="0 0 24 24"
                        stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                          d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
                      </svg>
                      <span>${appointment.appointmentAt.dayOfMonth}/${appointment.appointmentAt.monthValue < 10 ? '0'
                          : '' }${appointment.appointmentAt.monthValue}/${appointment.appointmentAt.year}
                          ${appointment.appointmentAt.hour}:${appointment.appointmentAt.minute < 10 ? '0' : ''
                          }${appointment.appointmentAt.minute}</span>
                    </div>
                    <div class="flex items-center gap-1">
                      <svg xmlns="http://www.w3.org/2000/svg" class="h-3 w-3" fill="none" viewBox="0 0 24 24"
                        stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                          d="M7 8h10M7 12h4m1 8l-4-4H5a2 2 0 01-2-2V6a2 2 0 012-2h14a2 2 0 012 2v8a2 2 0 01-2 2h-3l-4 4z" />
                      </svg>
                      <span>
                        <c:out value="${appointment.reason}" />
                      </span>
                    </div>
                  </div>
                </div>
              </c:if>

              <paw:sectionCard title="${i18nStudyDetails}">
                <div class="space-y-6">
                  <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                    <form:hidden path="medicId" />

                    <paw:formField label="${i18nStudyType}" forId="type">
                      <form:input path="type" id="type"
                        cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm" />
                      <form:errors path="type" element="p" cssClass="text-xs text-red-600 mt-1" />
                    </paw:formField>
                  </div>

                  <paw:formField label="${i18nIndication}" forId="description">
                    <form:textarea path="description" id="description" rows="4"
                      cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm" />
                    <p class="text-xs text-muted mt-1">${i18nIndicationHelp}</p>
                    <form:errors path="description" element="p" cssClass="text-xs text-red-600 mt-1" />
                  </paw:formField>
                </div>
              </paw:sectionCard>

              <div class="space-y-3">
                <input id="orderFiles" name="orderFiles" type="file" multiple
                  class="block w-full text-sm text-muted file:mr-3 file:rounded-lg file:border file:border-border file:bg-soft file:px-4 file:py-2.5 file:text-sm file:font-semibold hover:file:bg-chip" />
                <p class="text-xs text-muted">${i18nSupported}</p>
                <form:errors path="orderFiles" element="p" cssClass="text-xs text-red-600 mt-1" />
              </div>

              <div class="flex items-center justify-end gap-3">
                <a href="${backUrl}" class="px-4 py-2 rounded-xl border border-border bg-white hover:bg-soft text-sm">
                  ${i18nCancel}
                </a>
                <button type="submit" class="px-4 py-2 rounded-xl bg-primary text-white text-sm hover:bg-primaryLight">
                  ${i18nSend}
                </button>
              </div>
            </form:form>
          </paw:appLayout>