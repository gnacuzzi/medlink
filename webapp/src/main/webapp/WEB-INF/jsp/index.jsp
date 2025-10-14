<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
  <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
      <%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
        <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
          <%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
            <%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

              <spring:message code="index.home" var="homeTitle" />
              <spring:message code="index.logout" var="i18nLogout" />
              <spring:message code="home.stats.myPatients" var="i18nMyPatients" />
              <spring:message code="home.stats.pendingStudies" var="i18nPendingStudies" />
              <spring:message code="home.pending.studies.empty" var="i18nNoPendingStudies" />
              <spring:message code="exam.status.pending" var="i18nPending" />
              <spring:message code="home.pending.studies.empty.description" var="i18nAllStudiesCompleted" />
              <spring:message code="home.stats.pendingAppointments" var="i18nPendingAppointments" />
              <spring:message code="home.pending.appointments.empty" var="i18nNoPendingAppointments" />
              <spring:message code="home.pending.appointments.empty.description"
                var="i18nNoPendingAppointmentsDescription" />
              <spring:message code="home.pending.appointments.empty.cta" var="i18nAppointmentsCTA" />
              <spring:message code="home.pending.studies.empty.medic.description" var="i18nStudiesEmptyMedicDesc" />
              <spring:message code="home.pending.studies.empty.medic.cta" var="i18nStudiesEmptyMedicCTA" />
              <spring:message code="home.pending.studies.empty.patient.description" var="i18nStudiesEmptyPatientDesc" />

              <spring:message code="login.title" var="i18nLogIn" />
              <spring:message code="register.patient.title" var="i18nRegister" />
              <spring:message code="home.welcome.title" var="i18nWelcomeTitle" />
              <spring:message code="home.welcome.description" var="i18nWelcomeDescription" />
              <spring:message code="register.patient.title" var="i18nRegisterPatient" />
              <spring:message code="register.medic.title" var="i18nRegisterMedic" />

              <spring:message code="app.team" var="i18nAppTeam" />
              <spring:message code="view.study" var="i18nViewStudy" />
              <spring:message code="view.appointment" var="i18nViewAppointment" />


              <sec:authorize access="isAuthenticated()" var="isUserAuthenticated" />
              <c:choose>
                <c:when test="${isUserAuthenticated}">
                  <!-- Determinar si es paciente basado en el rol -->
                  <sec:authorize access="hasRole('PATIENT')" var="isPatientRole" />
                  <paw:appLayout pageTitle="${homeTitle}" activeNav="home" isPatient="${isPatientRole}">

                    <sec:authorize access="hasRole('MEDIC')">
                      <!-- ====== Doctor Dashboard ====== -->

                      <!-- Statistics Cards -->
                      <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
                        <div class="rounded-2xl shadow-lg p-6 bg-white border border-border">
                          <div class="flex items-center justify-between">
                            <div>
                              <p class="text-sm text-muted font-medium">
                                <c:out value="${i18nMyPatients}" />
                              </p>
                              <p class="text-3xl font-bold text-ink mt-2">
                                <c:out value="${doctorPatientsCount != null ? doctorPatientsCount : 0}" />
                              </p>
                            </div>
                            <div
                              class="h-12 w-12 bg-primary/10 rounded-full flex items-center justify-center border border-primary/20">
                              <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6 text-primary" viewBox="0 0 24 24"
                                fill="none" stroke="currentColor" stroke-width="1.5">
                                <path stroke-linecap="round" stroke-linejoin="round"
                                  d="M16 14a4 4 0 00-8 0m8 0a4 4 0 01-8 0m8 0v1a4 4 0 01-4 4H8a4 4 0 01-4-4v-1a4 4 0 014-4h8a4 4 0 014 4z" />
                                <path stroke-linecap="round" stroke-linejoin="round"
                                  d="M12 6.75a3 3 0 110-6 3 3 0 010 6z" />
                              </svg>
                            </div>
                          </div>
                        </div>

                        <div class="rounded-2xl shadow-lg p-6 bg-white border border-border">
                          <div class="flex items-center justify-between">
                            <div>
                              <p class="text-sm text-muted font-medium">
                                <c:out value="${i18nPendingStudies}" />
                              </p>
                              <p class="text-3xl font-bold text-ink mt-2">
                                <c:out value="${pendingExamsCount != null ? pendingExamsCount : 0}" />
                              </p>
                            </div>
                            <div class="h-12 w-12 bg-orange-100 rounded-full flex items-center justify-center">
                              <svg class="h-6 w-6 text-orange-600" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                stroke-width="2">
                                <path stroke-linecap="round" stroke-linejoin="round"
                                  d="M9 12h3.75M9 15h3.75M9 18h3.75m3 .75H18a2.25 2.25 0 002.25-2.25V6.108c0-1.135-.845-2.098-1.976-2.192a48.424 48.424 0 00-1.123-.08m-5.801 0c-.065.21-.1.433-.1.664 0 .414.336.75.75.75h4.5a.75.75 0 00.75-.75 2.25 2.25 0 00-.1-.664m-5.8 0A2.251 2.251 0 0113.5 2.25H15c1.012 0 1.867.668 2.15 1.586m-5.8 0c-.376.023-.75.05-1.124.08C9.095 4.01 8.25 4.973 8.25 6.108V8.25m0 0H4.875c-.621 0-1.125.504-1.125 1.125v11.25c0 .621.504 1.125 1.125 1.125h4.125m0-15.75v15.75" />
                              </svg>
                            </div>
                          </div>
                        </div>

                        <div class="rounded-2xl shadow-lg p-6 bg-white border border-border">
                          <div class="flex items-center justify-between">
                            <div>
                              <p class="text-sm text-muted font-medium">
                                <c:out value="${i18nPendingAppointments}" />
                              </p>
                              <p class="text-3xl font-bold text-ink mt-2">
                                <c:out value="${pendingAppointmentsCount != null ? pendingAppointmentsCount : 0}" />
                              </p>
                            </div>
                            <div class="h-12 w-12 bg-blue-100 rounded-full flex items-center justify-center">
                              <svg class="h-6 w-6 text-blue-600" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                stroke-width="2">
                                <path stroke-linecap="round" stroke-linejoin="round"
                                  d="M8 7V3m8 4V3M3 11h18M5 21h14a2 2 0 002-2V7H3v12a2 2 0 002 2z" />
                              </svg>
                            </div>
                          </div>
                        </div>
                      </div>

                      <div class="mb-8">
                        <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">

                          <div>
                            <div class="flex items-center justify-between mb-4">
                              <h2 class="text-xl font-semibold text-ink">
                                <c:out value="${i18nPendingStudies}" />
                              </h2>
                            </div>

                            <div
                              class="rounded-2xl border border-border bg-soft shadow-sm h-full min-h-[400px] flex flex-col">
                              <div class="p-6 flex-1 flex flex-col">
                                <c:choose>
                                  <c:when test="${empty pendingExams}">
                                    <div class="text-center py-12 flex-1 flex flex-col justify-center">
                                      <div
                                        class="h-16 w-16 bg-muted/20 rounded-full flex items-center justify-center mx-auto mb-4">
                                        <svg class="h-8 w-8 text-muted" viewBox="0 0 24 24" fill="none"
                                          stroke="currentColor" stroke-width="2">
                                          <path stroke-linecap="round" stroke-linejoin="round"
                                            d="M9 12h3.75M9 15h3.75M9 18h3.75m3 .75H18a2.25 2.25 0 002.25-2.25V6.108c0-1.135-.845-2.098-1.976-2.192a48.424 48.424 0 00-1.123-.08m-5.801 0c-.065.21-.1.433-.1.664 0 .414.336.75.75.75h4.5a.75.75 0 00.75-.75 2.25 2.25 0 00-.1-.664m-5.8 0A2.251 2.251 0 0113.5 2.25H15c1.012 0 1.867.668 2.15 1.586m-5.8 0c-.376.023-.75.05-1.124.08C9.095 4.01 8.25 4.973 8.25 6.108V8.25m0 0H4.875c-.621 0-1.125.504-1.125 1.125v11.25c0 .621.504 1.125 1.125 1.125h4.125m0-15.75v15.75" />
                                        </svg>
                                      </div>
                                      <p class="text-muted text-lg font-medium mb-2">
                                        <c:out value="${i18nNoPendingStudies}" />
                                      </p>
                                      <p class="text-muted text-sm mb-4">
                                        <c:out value="${i18nStudiesEmptyMedicDesc}" />
                                      </p>
                                      <c:url value="/patients" var="patientsUrl" />
                                      <a href="${patientsUrl}" class="inline-flex items-center gap-2 font-medium px-6 py-3 text-base rounded-full bg-primary text-white shadow-lg hover:bg-primaryLight active:bg-primaryDark focus:outline-none focus-visible:ring-4 focus-visible:ring-primary/30 transition-all duration-200 mx-auto">
                                        <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" />
                                        </svg>
                                        ${i18nStudiesEmptyMedicCTA}
                                      </a>
                                    </div>
                                  </c:when>
                                  <c:otherwise>
                                    <div class="space-y-4 flex-1 flex flex-col justify-center">
                                      <c:forEach items="${pendingExams}" var="ex">
                                        <c:url value="/exams/${ex.id}" var="viewUrl" />
                                        <div
                                          class="rounded-xl border border-border bg-white px-5 py-4 shadow-sm hover:shadow-md transition-shadow">
                                          <div class="flex items-center justify-between gap-4">
                                            <div class="min-w-0 flex-1">
                                              <div class="flex items-center gap-2 mb-2">
                                                <h3 class="text-base font-semibold text-ink">
                                                  <c:out value="${empty ex.type ? 'Estudio' : ex.type}" />
                                                </h3>
                                                <span
                                                  class="inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium bg-orange-100 text-orange-800">
                                                  <c:out value="${i18nPending}" />
                                                </span>
                                              </div>

                                              <div
                                                class="flex flex-wrap items-center gap-x-4 gap-y-1 text-sm text-muted mb-2">
                                                <span class="inline-flex items-center gap-1">
                                                  <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none"
                                                    stroke="currentColor" stroke-width="1.5">
                                                    <path stroke-linecap="round" stroke-linejoin="round"
                                                      d="M12 12a5 5 0 100-10 5 5 0 000 10zm7 9a7 7 0 10-14 0h14z" />
                                                  </svg>
                                                  <c:out
                                                    value="${ex.patient.user.firstName} ${ex.patient.user.lastName}" />
                                                </span>

                                                <span class="inline-flex items-center gap-1">
                                                  <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none"
                                                    stroke="currentColor" stroke-width="1.5">
                                                    <path stroke-linecap="round" stroke-linejoin="round"
                                                      d="M8 7V3m8 4V3M3 11h18M5 21h14a2 2 0 002-2V7H3v12a2 2 0 002 2z" />
                                                  </svg>
                                                  <c:set var="dateStr">
                                                    <paw:dateFormat date="${ex.createdAt}" type="date-long" />
                                                  </c:set>
                                                  <c:out value="${dateStr}" />
                                                </span>
                                              </div>

                                              <c:if test="${not empty ex.description}">
                                                <p class="text-sm text-muted">
                                                  <c:out value="${ex.description}" />
                                                </p>
                                              </c:if>
                                            </div>

                                            <div class="shrink-0 flex items-center">
                                              <paw:viewDetailsButton href="${viewUrl}" text="${i18nViewStudy}" />
                                            </div>
                                          </div>
                                        </div>
                                      </c:forEach>
                                    </div>
                                  </c:otherwise>
                                </c:choose>
                                <c:if test="${pendingExamsCount > 3}">
                                  <div class="mt-4 flex justify-end">
                                    <c:url value="/exams" var="viewAllStudiesUrl" />
                                    <a href="${viewAllStudiesUrl}"
                                      class="inline-flex items-center px-2 py-1 text-sm font-medium text-primary bg-white border border-primary/20 rounded-lg hover:bg-primary/5 hover:border-primary/40 transition-all duration-200">
                                      <spring:message code="home.viewMore" text="Ver más" />
                                    </a>
                                  </div>
                                </c:if>
                              </div>
                            </div>
                          </div>

                          <div>
                            <div class="flex items-center justify-between mb-4">
                              <h2 class="text-xl font-semibold text-ink">
                                <c:out value="${i18nPendingAppointments}" />
                              </h2>
                            </div>

                            <div
                              class="rounded-2xl border border-border bg-soft shadow-sm h-full min-h-[400px] flex flex-col">
                              <div class="p-6 flex-1 flex flex-col">
                                <c:choose>
                                  <c:when test="${empty pendingAppointments}">
                                    <div class="text-center py-12 flex-1 flex flex-col justify-center">
                                      <div
                                        class="h-16 w-16 bg-muted/20 rounded-full flex items-center justify-center mx-auto mb-4">
                                        <svg class="h-8 w-8 text-muted" viewBox="0 0 24 24" fill="none"
                                          stroke="currentColor" stroke-width="2">
                                          <path stroke-linecap="round" stroke-linejoin="round"
                                            d="M8 7V3m8 4V3M3 11h18M5 21h14a2 2 0 002-2V7H3v12a2 2 0 002 2z" />
                                        </svg>
                                      </div>
                                      <p class="text-muted text-lg font-medium mb-2">
                                        <spring:message code="home.pending.appointments.empty"
                                          text="No hay citas pendientes" />
                                      </p>
                                      <p class="text-muted text-sm mb-4">
                                        <spring:message code="home.pending.appointments.empty.description"
                                          text="No tienes citas programadas" />
                                      </p>
                                      <c:url value="/appointments/create" var="createAppointmentUrl" />
                                      <a href="${createAppointmentUrl}" class="inline-flex items-center gap-2 font-medium px-6 py-3 text-base rounded-full bg-primary text-white shadow-lg hover:bg-primaryLight active:bg-primaryDark focus:outline-none focus-visible:ring-4 focus-visible:ring-primary/30 transition-all duration-200 mx-auto">
                                        <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
                                        </svg>
                                        ${i18nAppointmentsCTA}
                                      </a>
                                    </div>
                                  </c:when>
                                  <c:otherwise>
                                    <div class="space-y-4 flex-1 flex flex-col justify-center">
                                      <c:forEach items="${pendingAppointments}" var="appointment">
                                        <c:url value="/appointments/${appointment.id}" var="viewUrl" />
                                        <div
                                          class="rounded-xl border border-border bg-white px-5 py-4 shadow-sm hover:shadow-md transition-shadow">
                                          <div class="flex items-center justify-between gap-4">
                                            <div class="min-w-0 flex-1">
                                              <div class="flex items-center gap-2 mb-2">
                                                <h3 class="text-base font-semibold text-ink">
                                                  <c:out
                                                    value="${appointment.patient.user.firstName} ${appointment.patient.user.lastName}" />
                                                </h3>
                                                <span
                                                  class="inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium bg-blue-100 text-blue-800">
                                                  <spring:message code="appointment.status.pending" text="Pendiente" />
                                                </span>
                                              </div>

                                              <div
                                                class="flex flex-wrap items-center gap-x-4 gap-y-1 text-sm text-muted">
                                                <span class="inline-flex items-center gap-1">
                                                  <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none"
                                                    stroke="currentColor" stroke-width="1.5">
                                                    <path stroke-linecap="round" stroke-linejoin="round"
                                                      d="M8 7V3m8 4V3M3 11h18M5 21h14a2 2 0 002-2V7H3v12a2 2 0 002 2z" />
                                                  </svg>
                                                  <c:set var="dateStrApp">
                                                    <paw:dateFormat date="${appointment.appointmentAt}"
                                                      type="date-long" />
                                                  </c:set>
                                                  <c:out value="${dateStrApp}" />
                                                </span>
                                              </div>

                                              <c:if test="${not empty appointment.reason}">
                                                <p class="text-sm text-muted mt-2">
                                                  <c:out value="${appointment.reason}" />
                                                </p>
                                              </c:if>
                                            </div>

                                            <div class="shrink-0 flex items-center">
                                              <paw:viewDetailsButton href="${viewUrl}" text="${i18nViewAppointment}" />
                                            </div>
                                          </div>
                                        </div>
                                      </c:forEach>
                                    </div>
                                  </c:otherwise>
                                </c:choose>
                                <c:if test="${pendingAppointmentsCount > 3}">
                                  <div class="mt-4 flex justify-end">
                                    <c:url value="/appointments" var="viewAllAppointmentsUrl" />
                                    <a href="${viewAllAppointmentsUrl}"
                                      class="inline-flex items-center px-2 py-1 text-sm font-medium text-primary bg-white border border-primary/20 rounded-lg hover:bg-primary/5 hover:border-primary/40 transition-all duration-200">
                                      <spring:message code="home.viewMore" text="Ver más" />
                                    </a>
                                  </div>
                                </c:if>
                              </div>
                            </div>
                          </div>
                        </div>
                      </div>
                    </sec:authorize>

                    <sec:authorize access="hasRole('PATIENT')">
                      <!-- ====== Patient Dashboard ====== -->
                      <div class="px-6 pt-2 pb-8">
                        <!-- Statistics Cards -->
                        <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mb-8">
                          <div class="rounded-2xl shadow-lg p-6 bg-white border border-border">
                            <div class="flex items-center justify-between">
                              <div>
                                <p class="text-sm text-muted font-medium">
                                  <spring:message code="home.patient.stats.myMedics" text="Mis Médicos" />
                                </p>
                                <p class="text-3xl font-bold text-ink mt-2">
                                  <c:out value="${patientMedicsCount != null ? patientMedicsCount : 0}" />
                                </p>
                              </div>
                              <div class="h-12 w-12 bg-blue-100 rounded-full flex items-center justify-center">
                                <svg class="h-6 w-6 text-blue-600" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                  stroke-width="2">
                                  <path stroke-linecap="round" stroke-linejoin="round"
                                    d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
                                </svg>
                              </div>
                            </div>
                          </div>

                          <div class="rounded-2xl shadow-lg p-6 bg-white border border-border">
                            <div class="flex items-center justify-between">
                              <div>
                                <p class="text-sm text-muted font-medium">
                                  <spring:message code="home.patient.stats.pendingStudies" text="Estudios Pendientes" />
                                </p>
                                <p class="text-3xl font-bold text-ink mt-2">
                                  <c:out value="${pendingPatientExamsCount != null ? pendingPatientExamsCount : 0}" />
                                </p>
                              </div>
                              <div class="h-12 w-12 bg-orange-100 rounded-full flex items-center justify-center">
                                <svg class="h-6 w-6 text-orange-600" viewBox="0 0 24 24" fill="none"
                                  stroke="currentColor" stroke-width="2">
                                  <path stroke-linecap="round" stroke-linejoin="round"
                                    d="M9 12h3.75M9 15h3.75M9 18h3.75m3 .75H18a2.25 2.25 0 002.25-2.25V6.108c0-1.135-.845-2.098-1.976-2.192a48.424 48.424 0 00-1.123-.08m-5.801 0c-.065.21-.1.433-.1.664 0 .414.336.75.75.75h4.5a.75.75 0 00.75-.75 2.25 2.25 0 00-.1-.664m-5.8 0A2.251 2.251 0 0113.5 2.25H15c1.012 0 1.867.668 2.15 1.586m-5.8 0c-.376.023-.75.05-1.124.08C9.095 4.01 8.25 4.973 8.25 6.108V8.25m0 0H4.875c-.621 0-1.125.504-1.125 1.125v11.25c0 .621.504 1.125 1.125 1.125h4.125m0-15.75v15.75" />
                                </svg>
                              </div>
                            </div>
                          </div>

                          <div class="rounded-2xl shadow-lg p-6 bg-white border border-border">
                            <div class="flex items-center justify-between">
                              <div>
                                <p class="text-sm text-muted font-medium">
                                  <spring:message code="home.patient.stats.pendingAppointments"
                                    text="Citas Pendientes" />
                                </p>
                                <p class="text-3xl font-bold text-ink mt-2">
                                  <c:out
                                    value="${pendingPatientAppointmentsCount != null ? pendingPatientAppointmentsCount : 0}" />
                                </p>
                              </div>
                              <div class="h-12 w-12 bg-blue-100 rounded-full flex items-center justify-center">
                                <svg class="h-6 w-6 text-blue-600" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                  stroke-width="2">
                                  <path stroke-linecap="round" stroke-linejoin="round"
                                    d="M8 7V3m8 4V3M3 11h18M5 21h14a2 2 0 002-2V7H3v12a2 2 0 002 2z" />
                                </svg>
                              </div>
                            </div>
                          </div>
                        </div>

                        <div class="mb-8">
                          <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">

                            <div>
                              <div class="flex items-center justify-between mb-4">
                                <h2 class="text-xl font-semibold text-ink">
                                  <spring:message code="home.patient.pending.studies" text="Estudios Pendientes" />
                                </h2>
                              </div>

                              <div
                                class="rounded-2xl border border-border bg-soft shadow-sm h-full min-h-[400px] flex flex-col">
                                <div class="p-6 flex-1 flex flex-col">
                                  <c:choose>
                                    <c:when test="${empty pendingPatientExams}">
                                      <div class="text-center py-12 flex-1 flex flex-col justify-center">
                                        <div
                                          class="h-16 w-16 bg-muted/20 rounded-full flex items-center justify-center mx-auto mb-4">
                                          <svg class="h-8 w-8 text-muted" viewBox="0 0 24 24" fill="none"
                                            stroke="currentColor" stroke-width="2">
                                            <path stroke-linecap="round" stroke-linejoin="round"
                                              d="M9 12h3.75M9 15h3.75M9 18h3.75m3 .75H18a2.25 2.25 0 002.25-2.25V6.108c0-1.135-.845-2.098-1.976-2.192a48.424 48.424 0 00-1.123-.08m-5.801 0c-.065.21-.1.433-.1.664 0 .414.336.75.75.75h4.5a.75.75 0 00.75-.75 2.25 2.25 0 00-.1-.664m-5.8 0A2.251 2.251 0 0113.5 2.25H15c1.012 0 1.867.668 2.15 1.586m-5.8 0c-.376.023-.75.05-1.124.08C9.095 4.01 8.25 4.973 8.25 6.108V8.25m0 0H4.875c-.621 0-1.125.504-1.125 1.125v11.25c0 .621.504 1.125 1.125 1.125h4.125m0-15.75v15.75" />
                                          </svg>
                                        </div>
                                        <p class="text-muted text-lg font-medium mb-2">
                                          <spring:message code="home.patient.pending.studies.empty"
                                            text="No hay estudios pendientes" />
                                        </p>
                                        <p class="text-muted text-sm">
                                          ${i18nStudiesEmptyPatientDesc}
                                        </p>
                                      </div>
                                    </c:when>
                                    <c:otherwise>
                                      <div class="space-y-4 flex-1 flex flex-col justify-center">
                                        <c:forEach items="${pendingPatientExams}" var="ex">
                                          <c:url value="/exams/${ex.id}" var="viewUrl" />
                                          <div
                                            class="rounded-xl border border-border bg-white px-5 py-4 shadow-sm hover:shadow-md transition-shadow">
                                            <div class="flex items-center justify-between gap-4">
                                              <div class="min-w-0 flex-1">
                                                <div class="flex items-center gap-2 mb-2">
                                                  <h3 class="text-base font-semibold text-ink">
                                                    <c:out value="${empty ex.type ? 'Estudio' : ex.type}" />
                                                  </h3>
                                                  <span
                                                    class="inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium bg-orange-100 text-orange-800">
                                                    <spring:message code="exam.status.pending" text="Pendiente" />
                                                  </span>
                                                </div>

                                                <div
                                                  class="flex flex-wrap items-center gap-x-4 gap-y-1 text-sm text-muted">
                                                  <span class="inline-flex items-center gap-1">
                                                    <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none"
                                                      stroke="currentColor" stroke-width="1.5">
                                                      <path stroke-linecap="round" stroke-linejoin="round"
                                                        d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
                                                    </svg>
                                                    <c:out
                                                      value="${ex.medic.user.firstName} ${ex.medic.user.lastName}" />
                                                  </span>

                                                  <span class="inline-flex items-center gap-1">
                                                    <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none"
                                                      stroke="currentColor" stroke-width="1.5">
                                                      <path stroke-linecap="round" stroke-linejoin="round"
                                                        d="M8 7V3m8 4V3M3 11h18M5 21h14a2 2 0 002-2V7H3v12a2 2 0 002 2z" />
                                                    </svg>
                                                    <c:set var="dateStr">
                                                      <paw:dateFormat date="${ex.createdAt}" type="date-long" />
                                                    </c:set>
                                                    <c:out value="${dateStr}" />
                                                  </span>
                                                </div>

                                                <c:if test="${not empty ex.description}">
                                                  <p class="text-sm text-muted mt-2">
                                                    <c:out value="${ex.description}" />
                                                  </p>
                                                </c:if>
                                              </div>

                                              <div class="shrink-0 flex items-center">
                                                <paw:viewDetailsButton href="${viewUrl}" text="${i18nViewStudy}" />
                                              </div>
                                            </div>
                                          </div>
                                        </c:forEach>
                                      </div>
                                    </c:otherwise>
                                  </c:choose>
                                  <c:if test="${pendingPatientExamsCount > 3}">
                                    <div class="mt-4 flex justify-end">
                                      <c:url value="/exams" var="viewAllPatientStudiesUrl" />
                                      <a href="${viewAllPatientStudiesUrl}"
                                        class="inline-flex items-center px-2 py-1 text-sm font-medium text-primary bg-white border border-primary/20 rounded-lg hover:bg-primary/5 hover:border-primary/40 transition-all duration-200">
                                        <spring:message code="home.viewMore" text="Ver más" />
                                      </a>
                                    </div>
                                  </c:if>
                                </div>
                              </div>
                            </div>

                            <!-- Pending Appointments -->
                            <div>
                              <div class="flex items-center justify-between mb-4">
                                <h2 class="text-xl font-semibold text-ink">
                                  <spring:message code="home.patient.pending.appointments" text="Citas Pendientes" />
                                </h2>
                              </div>

                              <div
                                class="rounded-2xl border border-border bg-soft shadow-sm h-full min-h-[400px] flex flex-col">
                                <div class="p-6 flex-1 flex flex-col">
                                  <c:choose>
                                    <c:when test="${empty pendingPatientAppointments}">
                                      <div class="text-center py-12 flex-1 flex flex-col justify-center">
                                        <div
                                          class="h-16 w-16 bg-muted/20 rounded-full flex items-center justify-center mx-auto mb-4">
                                          <svg class="h-8 w-8 text-muted" viewBox="0 0 24 24" fill="none"
                                            stroke="currentColor" stroke-width="2">
                                            <path stroke-linecap="round" stroke-linejoin="round"
                                              d="M8 7V3m8 4V3M3 11h18M5 21h14a2 2 0 002-2V7H3v12a2 2 0 002 2z" />
                                          </svg>
                                        </div>
                                        <p class="text-muted text-lg font-medium mb-2">
                                          <spring:message code="home.patient.pending.appointments.empty"
                                            text="No hay citas pendientes" />
                                        </p>
                                        <p class="text-muted text-sm mb-4">
                                          <spring:message code="home.patient.pending.appointments.empty.description"
                                            text="No tienes citas programadas" />
                                        </p>
                                        <c:url value="/appointments/create" var="createAppointmentUrl" />
                                        <a href="${createAppointmentUrl}" class="inline-flex items-center gap-2 font-medium px-6 py-3 text-base rounded-full bg-primary text-white shadow-lg hover:bg-primaryLight active:bg-primaryDark focus:outline-none focus-visible:ring-4 focus-visible:ring-primary/30 transition-all duration-200 mx-auto">
                                          <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
                                          </svg>
                                          ${i18nAppointmentsCTA}
                                        </a>
                                      </div>
                                    </c:when>
                                    <c:otherwise>
                                      <div class="space-y-4 flex-1 flex flex-col justify-center">
                                        <c:forEach items="${pendingPatientAppointments}" var="appointment">
                                          <c:url value="/appointments/${appointment.id}" var="viewUrl" />
                                          <div
                                            class="rounded-xl border border-border bg-white px-5 py-4 shadow-sm hover:shadow-md transition-shadow">
                                            <div class="flex items-center justify-between gap-4">
                                              <div class="min-w-0 flex-1">
                                                <div class="flex items-center gap-2 mb-2">
                                                  <h3 class="text-base font-semibold text-ink">
                                                    <c:out
                                                      value="${appointment.medic.user.firstName} ${appointment.medic.user.lastName}" />
                                                  </h3>
                                                  <span
                                                    class="inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium bg-blue-100 text-blue-800">
                                                    <spring:message code="appointment.status.pending"
                                                      text="Pendiente" />
                                                  </span>
                                                </div>

                                                <div
                                                  class="flex flex-wrap items-center gap-x-4 gap-y-1 text-sm text-muted">
                                                  <span class="inline-flex items-center gap-1">
                                                    <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none"
                                                      stroke="currentColor" stroke-width="1.5">
                                                      <path stroke-linecap="round" stroke-linejoin="round"
                                                        d="M8 7V3m8 4V3M3 11h18M5 21h14a2 2 0 002-2V7H3v12a2 2 0 002 2z" />
                                                    </svg>
                                                    <c:set var="dateStrApp">
                                                      <paw:dateFormat date="${appointment.appointmentAt}"
                                                        type="date-long" />
                                                    </c:set>
                                                    <c:out value="${dateStrApp}" />
                                                  </span>
                                                </div>

                                                <c:if test="${not empty appointment.reason}">
                                                  <p class="text-sm text-muted mt-2">
                                                    <c:out value="${appointment.reason}" />
                                                  </p>
                                                </c:if>
                                              </div>

                                              <div class="shrink-0 flex items-center">
                                                <paw:viewDetailsButton href="${viewUrl}"
                                                  text="${i18nViewAppointment}" />
                                              </div>
                                            </div>
                                          </div>
                                        </c:forEach>
                                      </div>
                                    </c:otherwise>
                                  </c:choose>
                                  <c:if test="${pendingPatientAppointmentsCount > 3}">
                                    <div class="mt-4 flex justify-end">
                                      <c:url value="/appointments" var="viewAllPatientAppointmentsUrl" />
                                      <a href="${viewAllPatientAppointmentsUrl}"
                                        class="inline-flex items-center px-2 py-1 text-sm font-medium text-primary bg-white border border-primary/20 rounded-lg hover:bg-primary/5 hover:border-primary/40 transition-all duration-200">
                                        <spring:message code="home.viewMore" text="Ver más" />
                                      </a>
                                    </div>
                                  </c:if>
                                </div>
                              </div>
                            </div>
                          </div>
                        </div>
                      </div>
                    </sec:authorize>

                  </paw:appLayout>
                </c:when>
                <c:otherwise>
                  <!-- ====== Unauthenticated User Landing Page ====== -->
                  <!DOCTYPE html>
                  <html>

                  <head>
                    <meta charset="UTF-8">
                    <title>
                      <c:out value="${i18nWelcomeTitle}" />
                    </title>
                    <link rel="stylesheet" href="<c:url value='/css/component.css'/>">
                    <link rel="icon" type="image/png" href="<c:url value='/resources/img/favicon.png'/>">
                    <link rel="icon" type="image/x-icon" href="<c:url value='/resources/img/favicon.ico'/>">
                    <script src="https://cdn.tailwindcss.com"></script>
                    <script>
                      tailwind.config = {
                        theme: {
                          extend: {
                            colors: {
                              primary: '#0d47a1',
                              primaryLight: '#1565c0',
                              primaryDark: '#0b3c91',
                              surface: '#f5f7fb',
                              soft: '#ffffff',
                              border: '#e2e8f0',
                              ink: '#0f172a',
                              muted: '#64748b',
                              chip: '#e8f1ff',
                            }
                          }
                        }
                      }
                    </script>
                  </head>

                  <body class="bg-surface text-ink">
                    <div class="min-h-screen">
                      <!-- Header -->
                      <header class="bg-white border-b border-border">
                        <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
                          <div class="flex justify-between items-center py-6">
                            <div class="flex items-center">
                              <img src="<c:url value='/resources/img/favicon.png'/>" alt="MedLink logo"
                                class="h-10 w-10 mr-3" />
                              <span class="text-2xl font-bold text-ink">MedLink</span>
                            </div>
                            <div class="flex items-center space-x-4">
                              <a href="<c:url value='/login'/>" class="btn btn--tertiary">
                                <c:out value="${i18nLogIn}" />
                              </a>
                              <a href="<c:url value='/register/patient'/>" class="btn btn--primary">
                                <c:out value="${i18nRegister}" />
                              </a>
                            </div>
                          </div>
                        </div>
                      </header>

                      <!-- Hero Section -->
                      <section class="py-20 bg-gradient-to-br from-primary to-primaryLight text-white">
                        <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 text-center">
                          <h1 class="text-5xl font-bold mb-6">
                            <c:out value="${i18nWelcomeTitle}" />
                          </h1>
                          <p class="text-xl text-primaryLight/90 mb-8 max-w-3xl mx-auto">
                            <c:out value="${i18nWelcomeDescription}" />
                          </p>
                          <div class="flex flex-col sm:flex-row gap-4 justify-center">
                            <a href="<c:url value='/register/patient'/>" class="btn btn--secondary btn-lg">
                              <c:out value="${i18nRegisterPatient}" />
                            </a>
                            <a href="<c:url value='/register/medic'/>" class="btn btn--tertiary btn-lg">
                              <c:out value="${i18nRegisterMedic}" />
                            </a>
                          </div>
                        </div>
                      </section>

                      <!-- Footer -->
                      <footer class="bg-ink text-white py-12">
                        <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
                          <div class="text-center">
                            <div class="flex items-center justify-center mb-4">
                              <img src="<c:url value='/resources/img/favicon.png'/>" alt="MedLink logo"
                                class="h-8 w-8 mr-2" />
                              <span class="text-xl font-bold">MedLink</span>
                            </div>
                            <p class="text-muted">
                              <c:out value="${i18nAppTeam}" />
                            </p>
                          </div>
                        </div>
                      </footer>
                    </div>
                  </body>

                  </html>
                </c:otherwise>
              </c:choose>