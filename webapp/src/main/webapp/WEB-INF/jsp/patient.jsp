<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
    <%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
        <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
            <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
                <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
                    <%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

                        <spring:message code="patient.status.inprogress" var="inProgress" />
                        <spring:message code="patient.status.completed" var="completed" />
                        <spring:message code="appointment.status.pending" var="appointmentPending" />
                        <spring:message code="appointment.status.completed" var="appointmentCompleted" />
                        <spring:message code="coverage.name" var="coverageName" />
                        <spring:message code="patient.details" var="i18nPatientDetails" />
                        <spring:message code="appointment.create.new" var="createAppointment" />
                        <spring:message code="dropdown.new" var="dropdownNew" />
                        <spring:message code="dropdown.new.study" var="dropdownNewStudy" />
                        <spring:message code="dropdown.new.prescription" var="dropdownNewPrescription" />
                        <spring:message code="dropdown.new.appointment" var="dropdownNewAppointment" />

                        <c:url value="/patients" var="backUrl" />
                        <c:set var="noAge" value="${null}" />
                        <c:url value="/exams/create/${patient.id}" var="requestUrl" />
                        <c:url value="/prescriptions/create/${patient.id}" var="createPrescriptionUrl" />
                        <c:url value="/appointments/create/${patient.id}" var="createAppointmentUrl" />

                        <!-- Set dropdown parameters conditionally for medics -->
                        <sec:authorize access="hasRole('MEDIC')" var="isMedicRole" />

                        <paw:appLayout pageTitle="${i18nPatientDetails}"
                            pageSubtitle="${coverageName} ${patient.coverageName}" activeNav="patients"
                            backHref="${backUrl}"
                            avatarText="${fn:substring(patient.firstName,0,1)}${fn:substring(patient.lastName,0,1)}"
                            isPatient="${not isMedicRole}" dropdownId="${isMedicRole ? 'patient-actions' : ''}"
                            dropdownMainText="${isMedicRole ? dropdownNew : ''}"
                            dropdownItem1Icon='<svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M19.5 14.25v-2.625a3.375 3.375 0 00-3.375-3.375h-1.5A1.125 1.125 0 0113.5 7.125v-1.5a3.375 3.375 0 00-3.375-3.375H8.25m2.25 0H5.625c-.621 0-1.125.504-1.125 1.125v17.25c0 .621.504 1.125 1.125 1.125h12.75c.621 0 1.125-.504 1.125-1.125V11.25a9 9 0 00-9-9z" /></svg>'
                            dropdownItem1Text="${isMedicRole ? dropdownNewStudy : ''}"
                            dropdownItem1Href="${isMedicRole ? requestUrl : ''}"
                            dropdownItem2Icon='<svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" /></svg>'
                            dropdownItem2Text="${isMedicRole ? dropdownNewPrescription : ''}"
                            dropdownItem2Href="${isMedicRole ? createPrescriptionUrl : ''}"
                            dropdownItem3Icon='<svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" /></svg>'
                            dropdownItem3Text="${isMedicRole ? dropdownNewAppointment : ''}"
                            dropdownItem3Href="${isMedicRole ? createAppointmentUrl : ''}">

                            <div class="w-full max-w-5xl mx-auto space-y-6">

                                <paw:patientInfo name="${patient.firstName} ${patient.lastName}" age="${patient.age}"
                                    phone="${patient.mobile}" email="${patient.email}"
                                    coveragename="${patient.coverageName}" coverageplan="${patient.coveragePlan}" />

                                <c:if test="${not empty successMessageCode}">
                                    <div id="success-alert"
                                        class="rounded-xl border border-green-300 bg-green-50 text-green-800 px-4 py-3 mb-4 flex items-start gap-2 shadow-sm">
                                        <p>
                                            <spring:message code="${successMessageCode}" />
                                        </p>
                                    </div>
                                    <script>
                                        window.addEventListener('DOMContentLoaded', () => {
                                            const el = document.getElementById('success-alert');
                                            if (!el) return;
                                            setTimeout(() => {
                                                el.style.transition = 'opacity .8s ease';
                                                el.style.opacity = '0';
                                                setTimeout(() => el.remove(), 800);
                                            }, 4000); // 4s visible
                                        });
                                    </script>
                                </c:if>

                                <paw:studiesSection>
                                    <c:forEach items="${exams}" var="s">
                                        <c:set var="dateStr">
                                            <paw:dateFormat date="${s.createdAt}" type="date-long" />
                                        </c:set>
                                        <paw:studyCard title="${s.type}"
                                            status="${not empty s.resultFiles ? completed : inProgress}"
                                            date="${dateStr}" doctor="${s.medic.firstName} ${s.medic.lastName}"
                                            studyDescription="${s.description}" viewHref="/exams/${s.id}" />
                                    </c:forEach>
                                    <c:if test="${empty exams}">
                                        <div class="text-center py-8 text-muted">
                                            <svg xmlns="http://www.w3.org/2000/svg"
                                                class="h-16 w-16 mx-auto mb-4 text-muted" fill="none"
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
                                        <c:url value="/patients/${patient.id}" var="patientExamsBaseUrl" />
                                        <paw:pagination paginatedResult="${paginatedExams}"
                                            baseUrl="${patientExamsBaseUrl}" defaultSize="5" pageParam="examPage" sizeParam="examSize" />
                                    </c:if>
                                </paw:studiesSection>

                                <!-- Prescriptions Section -->
                                <paw:prescriptionsSection>
                                    <c:forEach items="${prescriptions}" var="p">
                                        <c:set var="dateStr">
                                            <paw:dateFormat date="${p.createdAt}" type="date-long" />
                                        </c:set>
                                        <paw:prescriptionCard title="${p.description}"
                                            frequency="${p.frequency}"
                                            date="${dateStr}" doctor="${p.medic.firstName} ${p.medic.lastName}"
                                            prescriptionDescription="${p.description}" viewHref="/prescriptions/${p.id}" />
                                    </c:forEach>
                                    <c:if test="${empty prescriptions}">
                                        <div class="text-center py-8 text-muted">
                                            <svg xmlns="http://www.w3.org/2000/svg"
                                                class="h-16 w-16 mx-auto mb-4 text-muted" fill="none"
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
                                        <c:url value="/patients/${patient.id}" var="patientPrescriptionsBaseUrl" />
                                        <paw:pagination paginatedResult="${paginatedPrescriptions}"
                                            baseUrl="${patientPrescriptionsBaseUrl}" defaultSize="5"  pageParam="prescriptionPage" sizeParam="prescriptionçsize"/>
                                    </c:if>
                                </paw:prescriptionsSection>

                                <!-- Appointments Section -->
                                <paw:appointmentsSection showToggle="true" isPast="${showPastAppointments}"
                                    patientId="${patient.id}">
                                    <c:forEach items="${appointments}" var="appointment">
                                        <c:set var="appointmentDateFormatted">
                                            <paw:dateFormat date="${appointment.appointmentAt}" type="date-long" />
                                        </c:set>
                                        <c:set var="appointmentTimeFormatted">
                                            <paw:dateFormat date="${appointment.appointmentAt}" type="time" />
                                        </c:set>

                                        <paw:appointmentCard
                                            medicName="${appointment.medic.user.firstName} ${appointment.medic.user.lastName}"
                                            date="${appointmentDateFormatted}" time="${appointmentTimeFormatted}"
                                            reason="${appointment.reason}"
                                            status="${showPastAppointments ? 'Completed' : 'Pending'}"
                                            viewHref="/appointments/${appointment.id}" isPatient="${not isMedicRole}" />
                                    </c:forEach>

                                    <c:if test="${empty appointments}">
                                        <div class="text-center py-8 text-muted">
                                            <svg xmlns="http://www.w3.org/2000/svg"
                                                class="h-16 w-16 mx-auto mb-4 text-muted" fill="none"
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
                                        <c:url value="/patients/${patient.id}" var="patientAppointmentsBaseUrl" />
                                        <paw:pagination paginatedResult="${paginatedAppointments}"
                                            baseUrl="${patientAppointmentsBaseUrl}" defaultSize="5"/>
                                    </c:if>
                                </paw:appointmentsSection>
                            </div>
                        </paw:appLayout>