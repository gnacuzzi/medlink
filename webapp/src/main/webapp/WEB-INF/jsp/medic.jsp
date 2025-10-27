<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
  <%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
      <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
        <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
          <%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

            <spring:message code="medic.details" var="i18nMedicDetails" />
            <spring:message code="medic.idnumber" var="i18nMedicIdNumber" />
            <spring:message code="patient.status.inprogress" var="inProgress" />
            <spring:message code="patient.status.completed" var="completed" />
            <spring:message code="appointment.create.new" var="createAppointment" />

            <c:url value="/medics" var="backUrl" />
            <c:set value="/appointments/create/${medic.id}" var="createAppointmentUrl" />

            <sec:authorize access="hasRole('PATIENT')" var="isPatientRole" />
            <paw:appLayout pageTitle="${i18nMedicDetails}" pageSubtitle="${i18nMedicIdNumber} ${medic.idNumber}"
              activeNav="medics" backHref="${backUrl}"
              avatarText="${fn:substring(medic.firstName,0,1)}${fn:substring(medic.lastName,0,1)}"
              isPatient="${isPatientRole}" ractionHref="${isPatientRole ? createAppointmentUrl : ''}"
              ractionText="${isPatientRole ? createAppointment : ''}" ractionType="add">

              <div class="w-full max-w-5xl mx-auto space-y-6">


                <paw:medicInfo name="${medic.firstName} ${medic.lastName}" phone="${medic.mobile}"
                  email="${medic.email}" specialty="${medic.specialty}" licensenumber="${medic.licenseNumber}"
                  locale="${medic.user.locale}" />

                <paw:officeInfo address="${medic.address}" city="${medic.city}" postalCode="${medic.postalCode}"
                  country="${medic.country}" />

                <paw:studiesSection>
                  <c:forEach items="${exams}" var="s">
                    <c:set var="dateStr">
                      <paw:dateFormat date="${s.createdAt}" type="date-long" />
                    </c:set>
                    <paw:studyCard title="${s.type}" status="${not empty s.resultFiles ? completed : inProgress}"
                      date="${dateStr}" doctor="${s.medic.firstName} ${s.medic.lastName}"
                      studyDescription="${s.description}" viewHref="/exams/${s.id}" />
                  </c:forEach>

                  <c:if test="${empty exams}">
                    <div class="text-center py-8 text-muted">
                      <svg xmlns="http://www.w3.org/2000/svg" class="h-16 w-16 mx-auto mb-4 text-muted" fill="none"
                        viewBox="0 0 24 24" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                          d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                      </svg>
                      <p class="text-lg font-medium mb-2">
                        <spring:message code="studies.noStudies" />
                      </p>
                      <p class="text-sm">
                        <spring:message code="studies.noStudiesDescription" />
                      </p>
                    </div>
                  </c:if>

                  <c:if test="${not empty paginatedExams}">
                    <c:url value="/medics/${medic.id}" var="medicExamsBaseUrl" />
                    <paw:pagination paginatedResult="${paginatedExams}" baseUrl="${medicExamsBaseUrl}"
                      defaultSize="5" pageParam="examPage" sizeParam="examSize" />
                  </c:if>
                </paw:studiesSection>

                <!-- Prescriptions Section -->
                <paw:prescriptionsSection>
                  <c:forEach items="${prescriptions}" var="prescription">
                    <c:set var="prescriptionDateFormatted">
                      <paw:dateFormat date="${prescription.createdAt}" type="date-long" />
                    </c:set>
                    <paw:prescriptionCard title="${prescription.description}"
                      frequency="${prescription.frequency}"
                      date="${prescriptionDateFormatted}" doctor="${prescription.medic.firstName} ${prescription.medic.lastName}"
                      prescriptionDescription="${prescription.description}" viewHref="/prescriptions/${prescription.id}" />
                  </c:forEach>

                  <c:if test="${empty prescriptions}">
                    <div class="text-center py-8 text-muted">
                      <svg xmlns="http://www.w3.org/2000/svg" class="h-16 w-16 mx-auto mb-4 text-muted" fill="none"
                        viewBox="0 0 24 24" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                          d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                      </svg>
                      <p class="text-lg font-medium mb-2">
                        <spring:message code="prescriptions.empty.patient.title" />
                      </p>
                      <p class="text-sm">
                        <spring:message code="prescriptions.empty.patient.description" />
                      </p>
                    </div>
                  </c:if>

                  <c:if test="${not empty paginatedPrescriptions}">
                    <c:url value="/medics/${medic.id}" var="medicPrescriptionsBaseUrl" />
                    <paw:pagination paginatedResult="${paginatedPrescriptions}" baseUrl="${medicPrescriptionsBaseUrl}"
                      defaultSize="5" pageParam="prescriptionPage" sizeParam="prescriptionSize" />
                  </c:if>
                </paw:prescriptionsSection>

                <!-- Appointments Section -->
                <paw:appointmentsSection showToggle="true" isPast="${showPastAppointments}" medicId="${medic.id}">
                  <c:forEach items="${appointments}" var="appointment">
                    <c:set var="appointmentDateFormatted">
                      <paw:dateFormat date="${appointment.appointmentAt}" type="date-long" />
                    </c:set>
                    <c:set var="appointmentTimeFormatted">
                      <paw:dateFormat date="${appointment.appointmentAt}" type="time" />
                    </c:set>

                    <paw:appointmentCard
                      patientName="${appointment.patient.user.firstName} ${appointment.patient.user.lastName}"
                      date="${appointmentDateFormatted}" time="${appointmentTimeFormatted}"
                      reason="${appointment.reason}" status="${showPastAppointments ? 'Completed' : 'Pending'}"
                      viewHref="/appointments/${appointment.id}"
                      isPatient="${isPatientRole}" />
                  </c:forEach>

                  <c:if test="${empty appointments}">
                    <div class="text-center py-8 text-muted">
                      <svg xmlns="http://www.w3.org/2000/svg" class="h-16 w-16 mx-auto mb-4 text-muted" fill="none"
                        viewBox="0 0 24 24" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                          d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
                      </svg>
                      <p class="text-lg font-medium mb-2">
                        <spring:message code="appointment.noappointments" />
                      </p>
                      <p class="text-sm">
                        <spring:message code="appointment.noappointments.description" />
                      </p>
                    </div>
                  </c:if>

                  <c:if test="${not empty paginatedAppointments}">
                    <c:url value="/medics/${medic.id}" var="medicAppointmentsBaseUrl" />
                    <paw:pagination paginatedResult="${paginatedAppointments}" baseUrl="${medicAppointmentsBaseUrl}"
                      defaultSize="5" pageParam="page" sizeParam="size" />
                  </c:if>
                </paw:appointmentsSection>
              </div>
            </paw:appLayout>