<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
        <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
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

            <%--<spring:message code:"appointment.status.pending" var="i18nAppointmentPending" />--%>

            <spring:message code="login.title" var="i18nLogIn" />
            <spring:message code="register.patient.title" var="i18nRegister" />
            <spring:message code="home.welcome.title" var="i18nWelcomeTitle" />
            <spring:message code="home.welcome.description" var="i18nWelcomeDescription" />
            <spring:message code="register.patient.title" var="i18nRegisterPatient" />
            <spring:message code="register.medic.title" var="i18nRegisterMedic" />

            <spring:message code="app.team" var="i18nAppTeam" />





            <c:choose>
              <c:when test="${isAuthenticated}">
                <paw:appLayout pageTitle="${homeTitle}" activeNav="${activeNav}" isPatient="${isPatient}"
        ractionType="logout">

        <c:if test="${isMedic}">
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
                                d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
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

                    <!-- Pending Studies and Appointments Section -->
                    <div class="mb-8">
                      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
                        
                        <!-- Pending Studies -->
                        <div>
                          <div class="flex items-center justify-between mb-4">
                            <h2 class="text-xl font-semibold text-ink">
                              <c:out value="${i18nPendingStudies}" />
                            </h2>
          </div>

                      <div class="rounded-2xl border border-border bg-soft shadow-sm h-full min-h-[400px] flex flex-col">
                        <div class="p-6 flex-1 flex flex-col">
            <c:choose>
              <c:when test="${empty pendingExams}">
                              <div class="text-center py-12 flex-1 flex flex-col justify-center">
                                <div
                                  class="h-16 w-16 bg-muted/20 rounded-full flex items-center justify-center mx-auto mb-4">
                                  <svg class="h-8 w-8 text-muted" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                    stroke-width="2">
                                    <path stroke-linecap="round" stroke-linejoin="round"
                                      d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                                  </svg>
                                </div>
                                <p class="text-muted text-lg font-medium mb-2">
                                  <c:out value="${i18nNoPendingStudies}" />
                                </p>
                                <p class="text-muted text-sm">
                                  <c:out value="${i18nAllStudiesCompleted}" />
                                </p>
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
                                            <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                              stroke-width="1.5">
                                              <path stroke-linecap="round" stroke-linejoin="round"
                                                d="M12 12a5 5 0 100-10 5 5 0 000 10zm7 9a7 7 0 10-14 0h14z" />
                                            </svg>
                                            <c:out value="${ex.patient.user.firstName} ${ex.patient.user.lastName}" />
                                          </span>

                                          <span class="inline-flex items-center gap-1">
                                            <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                              stroke-width="1.5">
                                              <path stroke-linecap="round" stroke-linejoin="round"
                                                d="M8 7V3m8 4V3M3 11h18M5 21h14a2 2 0 002-2V7H3v12a2 2 0 002 2z" />
                                            </svg>
                                            <c:set var="ymd" value="${fn:substringBefore(ex.createdAt, 'T')}" />
                                            <c:set var="yyyy" value="${fn:substring(ymd, 0, 4)}" />
                                            <c:set var="mm" value="${fn:substring(ymd, 5, 7)}" />
                                            <c:set var="dd" value="${fn:substring(ymd, 8, 10)}" />
                                            <c:set var="dateStr" value="${dd}/${mm}/${yyyy}" />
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
                                        <paw:viewDetailsButton href="${viewUrl}" text="Ver Estudio" />
                                      </div>
                                    </div>
                                  </div>
                                </c:forEach>
                              </div>
                              
                              <!-- Pagination for Studies -->
                              <c:if test="${pendingExamsResult.totalPages > 1}">
                                <div class="mt-4 pt-4 border-t border-border">
                                  <div class="flex justify-center items-center gap-2">
                                    <!-- Previous button -->
                                    <c:choose>
                                      <c:when test="${pendingExamsResult.hasPrevious()}">
                                        <c:url value="/" var="prevUrl">
                                          <c:param name="studiesPage" value="${pendingExamsResult.previousPage}"/>
                                        </c:url>
                                        <a href="${prevUrl}" class="p-2 rounded-lg border border-border bg-white hover:bg-soft transition-colors">
                                          <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                            <path stroke-linecap="round" stroke-linejoin="round" d="M15 19l-7-7 7-7"/>
                                          </svg>
                                        </a>
                                      </c:when>
                                      <c:otherwise>
                                        <span class="p-2 rounded-lg border border-border bg-soft cursor-not-allowed opacity-50">
                                          <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                            <path stroke-linecap="round" stroke-linejoin="round" d="M15 19l-7-7 7-7"/>
                                          </svg>
                                        </span>
                                      </c:otherwise>
                                    </c:choose>
                                    
                                    <!-- Page numbers -->
                                    <div class="flex items-center gap-1">
                                      <c:forEach var="i" begin="1" end="${pendingExamsResult.totalPages}">
                                        <c:choose>
                                          <c:when test="${i == pendingExamsResult.currentPage}">
                                            <span class="px-3 py-2 text-sm bg-primary text-white border border-primary rounded-lg font-medium">
                                              ${i}
                                            </span>
                                          </c:when>
                                          <c:otherwise>
                                            <c:url value="/" var="pageUrl">
                                              <c:param name="studiesPage" value="${i}"/>
                                            </c:url>
                                            <a href="${pageUrl}" class="px-3 py-2 text-sm border border-border rounded-lg hover:bg-soft transition-colors">
                                              ${i}
                                            </a>
                                          </c:otherwise>
                                        </c:choose>
                                      </c:forEach>
                                    </div>
                                    
                                    <!-- Next button -->
                                    <c:choose>
                                      <c:when test="${pendingExamsResult.hasNext()}">
                                        <c:url value="/" var="nextUrl">
                                          <c:param name="studiesPage" value="${pendingExamsResult.nextPage}"/>
                                        </c:url>
                                        <a href="${nextUrl}" class="p-2 rounded-lg border border-border bg-white hover:bg-soft transition-colors">
                                          <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                            <path stroke-linecap="round" stroke-linejoin="round" d="M9 5l7 7-7 7"/>
                                          </svg>
                                        </a>
                                      </c:when>
                                      <c:otherwise>
                                        <span class="p-2 rounded-lg border border-border bg-soft cursor-not-allowed opacity-50">
                                          <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                            <path stroke-linecap="round" stroke-linejoin="round" d="M9 5l7 7-7 7"/>
                                          </svg>
                                        </span>
                                      </c:otherwise>
                                    </c:choose>
                                  </div>
                                </div>
                              </c:if>
                            </c:otherwise>
                          </c:choose>
                        </div>
                      </div>
                        </div>

                        <!-- Pending Appointments -->
                        <div>
                          <div class="flex items-center justify-between mb-4">
                            <h2 class="text-xl font-semibold text-ink">
                              <c:out value="${i18nPendingAppointments}" />
                            </h2>
                          </div>

                          <div class="rounded-2xl border border-border bg-soft shadow-sm h-full min-h-[400px] flex flex-col">
                            <div class="p-6 flex-1 flex flex-col">
                              <c:choose>
                                <c:when test="${empty pendingAppointments}">
                                  <div class="text-center py-12 flex-1 flex flex-col justify-center">
                                    <div class="h-16 w-16 bg-muted/20 rounded-full flex items-center justify-center mx-auto mb-4">
                                      <svg class="h-8 w-8 text-muted" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                        <path stroke-linecap="round" stroke-linejoin="round" d="M8 7V3m8 4V3M3 11h18M5 21h14a2 2 0 002-2V7H3v12a2 2 0 002 2z"/>
                                      </svg>
                                    </div>
                                    <p class="text-muted text-lg font-medium mb-2">
                                      <spring:message code="home.pending.appointments.empty" text="No hay citas pendientes"/>
                                    </p>
                                    <p class="text-muted text-sm">
                                      <spring:message code="home.pending.appointments.empty.description" text="No tienes citas programadas"/>
                                    </p>
                                  </div>
                                </c:when>
                                <c:otherwise>
                                  <div class="space-y-4 flex-1 flex flex-col justify-center">
                                    <c:forEach items="${pendingAppointments}" var="appointment">
                                      <c:url value="/appointments/${appointment.id}" var="viewUrl"/>
                                      <div class="rounded-xl border border-border bg-white px-5 py-4 shadow-sm hover:shadow-md transition-shadow">
                                        <div class="flex items-center justify-between gap-4">
                                          <div class="min-w-0 flex-1">
                                            <div class="flex items-center gap-2 mb-2">
                                              <h3 class="text-base font-semibold text-ink">
                                                <c:out value="${appointment.patient.user.firstName} ${appointment.patient.user.lastName}"/>
                                              </h3>
                                              <span class="inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium bg-blue-100 text-blue-800">
                                                <spring:message code="appointment.status.pending" text="Pendiente"/>
                                              </span>
                                            </div>
                                            
                                            <div class="flex flex-wrap items-center gap-x-4 gap-y-1 text-sm text-muted">
                                              <span class="inline-flex items-center gap-1">
                                                <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                                                  <path stroke-linecap="round" stroke-linejoin="round" d="M8 7V3m8 4V3M3 11h18M5 21h14a2 2 0 002-2V7H3v12a2 2 0 002 2z"/>
                                                </svg>
                                                <c:out value="${appointment.appointmentAt}"/>
                                              </span>
                                              
                                              <c:if test="${not empty appointment.officeLocation}">
                                                <span class="inline-flex items-center gap-1">
                                                  <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                                                    <path stroke-linecap="round" stroke-linejoin="round" d="M15 10l4.553-2.276A1 1 0 0121 8.618v6.764a1 1 0 01-1.447.894L15 14M5 18h8a2 2 0 002-2V8a2 2 0 00-2-2H5a2 2 0 00-2 2v8a2 2 0 002 2z"/>
                                                  </svg>
                                                  <c:out value="${appointment.officeLocation}"/>
                                                </span>
                                              </c:if>
                                            </div>
                                            
                                            <c:if test="${not empty appointment.reason}">
                                              <p class="text-sm text-muted mt-2">
                                                <c:out value="${appointment.reason}"/>
                                              </p>
                                            </c:if>
                                          </div>
                                          
                                          <div class="shrink-0 flex items-center">
                                            <paw:viewDetailsButton href="${viewUrl}" text="Ver Cita"/>
                                          </div>
                                        </div>
                                      </div>
                  </c:forEach>
                </div>
              </c:otherwise>
            </c:choose>
                            </div>
                          </div>
                        </div>
                        
                      </div>
            </div>

                  </c:if>

                  <c:if test="${isPatient}">
                    <!-- ====== Patient Dashboard ====== -->
                    <div class="px-6 pt-2 pb-8">
                      <!-- Statistics Cards -->
                      <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mb-8">
                        <div class="rounded-2xl shadow-lg p-6 bg-white border border-border">
                          <div class="flex items-center justify-between">
                            <div>
                              <p class="text-sm text-muted font-medium">
                                <spring:message code="home.patient.stats.myMedics" text="Mis Médicos"/>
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
                                <spring:message code="home.patient.stats.pendingStudies" text="Estudios Pendientes"/>
                              </p>
                              <p class="text-3xl font-bold text-ink mt-2">
                                <c:out value="${pendingPatientExamsCount != null ? pendingPatientExamsCount : 0}" />
                              </p>
                            </div>
                            <div class="h-12 w-12 bg-orange-100 rounded-full flex items-center justify-center">
                              <svg class="h-6 w-6 text-orange-600" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                stroke-width="2">
                                <path stroke-linecap="round" stroke-linejoin="round"
                                  d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                              </svg>
                            </div>
                          </div>
                        </div>

                        <div class="rounded-2xl shadow-lg p-6 bg-white border border-border">
                          <div class="flex items-center justify-between">
                            <div>
                              <p class="text-sm text-muted font-medium">
                                <spring:message code="home.patient.stats.pendingAppointments" text="Citas Pendientes"/>
                              </p>
                              <p class="text-3xl font-bold text-ink mt-2">
                                <c:out value="${pendingPatientAppointmentsCount != null ? pendingPatientAppointmentsCount : 0}" />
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

                      <!-- Pending Studies and Appointments Section -->
                      <div class="mb-8">
                        <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
                          
                          <!-- Pending Studies -->
                          <div>
                            <div class="flex items-center justify-between mb-4">
                              <h2 class="text-xl font-semibold text-ink">
                                <spring:message code="home.patient.pending.studies" text="Estudios Pendientes"/>
                              </h2>
                            </div>

                            <div class="rounded-2xl border border-border bg-soft shadow-sm h-full min-h-[400px] flex flex-col">
                              <div class="p-6 flex-1 flex flex-col">
                                <c:choose>
                                  <c:when test="${empty pendingPatientExams}">
                                    <div class="text-center py-12 flex-1 flex flex-col justify-center">
                                      <div class="h-16 w-16 bg-muted/20 rounded-full flex items-center justify-center mx-auto mb-4">
                                        <svg class="h-8 w-8 text-muted" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                          <path stroke-linecap="round" stroke-linejoin="round" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/>
                                        </svg>
                                      </div>
                                      <p class="text-muted text-lg font-medium mb-2">
                                        <spring:message code="home.patient.pending.studies.empty" text="No hay estudios pendientes"/>
                                      </p>
                                      <p class="text-muted text-sm">
                                        <spring:message code="home.patient.pending.studies.empty.description" text="Todos tus estudios están completados"/>
                                      </p>
                                    </div>
                                  </c:when>
                                  <c:otherwise>
                                    <div class="space-y-4 flex-1 flex flex-col justify-center">
                                      <c:forEach items="${pendingPatientExams}" var="ex">
                                        <c:url value="/exams/${ex.id}" var="viewUrl" />
                                        <div class="rounded-xl border border-border bg-white px-5 py-4 shadow-sm hover:shadow-md transition-shadow">
                                          <div class="flex items-center justify-between gap-4">
                                            <div class="min-w-0 flex-1">
                                              <div class="flex items-center gap-2 mb-2">
                                                <h3 class="text-base font-semibold text-ink">
                                                  <c:out value="${empty ex.type ? 'Estudio' : ex.type}" />
                                                </h3>
                                                <span class="inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium bg-orange-100 text-orange-800">
                                                  <spring:message code="exam.status.pending" text="Pendiente"/>
                                                </span>
                                              </div>
                                              
                                              <div class="flex flex-wrap items-center gap-x-4 gap-y-1 text-sm text-muted">
                                                <span class="inline-flex items-center gap-1">
                                                  <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                                                    <path stroke-linecap="round" stroke-linejoin="round" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"/>
                                                  </svg>
                                                  <c:out value="${ex.medic.user.firstName} ${ex.medic.user.lastName}"/>
                                                </span>
                                                
                                                <span class="inline-flex items-center gap-1">
                                                  <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                                                    <path stroke-linecap="round" stroke-linejoin="round" d="M8 7V3m8 4V3M3 11h18M5 21h14a2 2 0 002-2V7H3v12a2 2 0 002 2z"/>
                                                  </svg>
                                                  <c:set var="ymd" value="${fn:substringBefore(ex.createdAt, 'T')}" />
                                                  <c:set var="yyyy" value="${fn:substring(ymd, 0, 4)}" />
                                                  <c:set var="mm" value="${fn:substring(ymd, 5, 7)}" />
                                                  <c:set var="dd" value="${fn:substring(ymd, 8, 10)}" />
                                                  <c:set var="dateStr" value="${dd}/${mm}/${yyyy}" />
                                                  <c:out value="${dateStr}" />
                                                </span>
                                              </div>
                                              
                                              <c:if test="${not empty ex.description}">
                                                <p class="text-sm text-muted mt-2">
                                                  <c:out value="${ex.description}"/>
                                                </p>
                                              </c:if>
                                            </div>
                                            
                                            <div class="shrink-0 flex items-center">
                                              <paw:viewDetailsButton href="${viewUrl}" text="Ver Estudio" />
                                            </div>
                                          </div>
                                        </div>
                                      </c:forEach>
                                    </div>
                                    
                                    <!-- Pagination for Patient Studies -->
                                    <c:if test="${pendingPatientExamsResult.totalPages > 1}">
                                      <div class="mt-4 pt-4 border-t border-border">
                                        <div class="flex justify-center items-center gap-2">
                                          <!-- Previous button -->
                                          <c:choose>
                                            <c:when test="${pendingPatientExamsResult.hasPrevious()}">
                                              <c:url value="/" var="prevUrl">
                                                <c:param name="studiesPage" value="${pendingPatientExamsResult.previousPage}"/>
                                              </c:url>
                                              <a href="${prevUrl}" class="p-2 rounded-lg border border-border bg-white hover:bg-soft transition-colors">
                                                <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                                  <path stroke-linecap="round" stroke-linejoin="round" d="M15 19l-7-7 7-7"/>
                                                </svg>
                                              </a>
                                            </c:when>
                                            <c:otherwise>
                                              <span class="p-2 rounded-lg border border-border bg-soft cursor-not-allowed opacity-50">
                                                <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                                  <path stroke-linecap="round" stroke-linejoin="round" d="M15 19l-7-7 7-7"/>
                                                </svg>
                                              </span>
                                            </c:otherwise>
                                          </c:choose>
                                          
                                          <!-- Page numbers -->
                                          <div class="flex items-center gap-1">
                                            <c:forEach var="i" begin="1" end="${pendingPatientExamsResult.totalPages}">
                                              <c:choose>
                                                <c:when test="${i == pendingPatientExamsResult.currentPage}">
                                                  <span class="px-3 py-2 text-sm bg-primary text-white border border-primary rounded-lg font-medium">
                                                    ${i}
                                                  </span>
                                                </c:when>
                                                <c:otherwise>
                                                  <c:url value="/" var="pageUrl">
                                                    <c:param name="studiesPage" value="${i}"/>
                                                  </c:url>
                                                  <a href="${pageUrl}" class="px-3 py-2 text-sm border border-border rounded-lg hover:bg-soft transition-colors">
                                                    ${i}
                                                  </a>
                                                </c:otherwise>
                                              </c:choose>
                                            </c:forEach>
                                          </div>
                                          
                                          <!-- Next button -->
                                          <c:choose>
                                            <c:when test="${pendingPatientExamsResult.hasNext()}">
                                              <c:url value="/" var="nextUrl">
                                                <c:param name="studiesPage" value="${pendingPatientExamsResult.nextPage}"/>
                                              </c:url>
                                              <a href="${nextUrl}" class="p-2 rounded-lg border border-border bg-white hover:bg-soft transition-colors">
                                                <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                                  <path stroke-linecap="round" stroke-linejoin="round" d="M9 5l7 7-7 7"/>
                                                </svg>
                                              </a>
                                            </c:when>
                                            <c:otherwise>
                                              <span class="p-2 rounded-lg border border-border bg-soft cursor-not-allowed opacity-50">
                                                <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                                  <path stroke-linecap="round" stroke-linejoin="round" d="M9 5l7 7-7 7"/>
                                                </svg>
                                              </span>
                                            </c:otherwise>
                                          </c:choose>
                                        </div>
                                      </div>
                                    </c:if>
                                  </c:otherwise>
                                </c:choose>
                              </div>
                            </div>
                          </div>

                          <!-- Pending Appointments -->
                          <div>
                            <div class="flex items-center justify-between mb-4">
                              <h2 class="text-xl font-semibold text-ink">
                                <spring:message code="home.patient.pending.appointments" text="Citas Pendientes"/>
                              </h2>
                            </div>

                            <div class="rounded-2xl border border-border bg-soft shadow-sm h-full min-h-[400px] flex flex-col">
                              <div class="p-6 flex-1 flex flex-col">
            <c:choose>
                                  <c:when test="${empty pendingPatientAppointments}">
                                    <div class="text-center py-12 flex-1 flex flex-col justify-center">
                                      <div class="h-16 w-16 bg-muted/20 rounded-full flex items-center justify-center mx-auto mb-4">
                                        <svg class="h-8 w-8 text-muted" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                          <path stroke-linecap="round" stroke-linejoin="round" d="M8 7V3m8 4V3M3 11h18M5 21h14a2 2 0 002-2V7H3v12a2 2 0 002 2z"/>
                                        </svg>
                                      </div>
                                      <p class="text-muted text-lg font-medium mb-2">
                                        <spring:message code="home.patient.pending.appointments.empty" text="No hay citas pendientes"/>
                                      </p>
                                      <p class="text-muted text-sm">
                                        <spring:message code="home.patient.pending.appointments.empty.description" text="No tienes citas programadas"/>
                                      </p>
                                    </div>
                                  </c:when>
                                  <c:otherwise>
                                    <div class="space-y-4 flex-1 flex flex-col justify-center">
                                      <c:forEach items="${pendingPatientAppointments}" var="appointment">
                                        <c:url value="/appointments/${appointment.id}" var="viewUrl"/>
                                        <div class="rounded-xl border border-border bg-white px-5 py-4 shadow-sm hover:shadow-md transition-shadow">
                                          <div class="flex items-center justify-between gap-4">
                                            <div class="min-w-0 flex-1">
                                              <div class="flex items-center gap-2 mb-2">
                                                <h3 class="text-base font-semibold text-ink">
                                                  <c:out value="${appointment.medic.user.firstName} ${appointment.medic.user.lastName}"/>
                                                </h3>
                                                <span class="inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium bg-blue-100 text-blue-800">
                                                  <spring:message code="appointment.status.pending" text="Pendiente"/>
                                                </span>
                                              </div>
                                              
                                              <div class="flex flex-wrap items-center gap-x-4 gap-y-1 text-sm text-muted">
                                                <span class="inline-flex items-center gap-1">
                                                  <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                                                    <path stroke-linecap="round" stroke-linejoin="round" d="M8 7V3m8 4V3M3 11h18M5 21h14a2 2 0 002-2V7H3v12a2 2 0 002 2z"/>
                                                  </svg>
                                                  <c:out value="${appointment.appointmentAt}"/>
                                                </span>
                                                
                                                <c:if test="${not empty appointment.officeLocation}">
                                                  <span class="inline-flex items-center gap-1">
                                                    <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                                                      <path stroke-linecap="round" stroke-linejoin="round" d="M15 10l4.553-2.276A1 1 0 0121 8.618v6.764a1 1 0 01-1.447.894L15 14M5 18h8a2 2 0 002-2V8a2 2 0 00-2-2H5a2 2 0 00-2 2v8a2 2 0 002 2z"/>
                                                    </svg>
                                                    <c:out value="${appointment.officeLocation}"/>
                                                  </span>
                                                </c:if>
                                              </div>
                                              
                                              <c:if test="${not empty appointment.reason}">
                                                <p class="text-sm text-muted mt-2">
                                                  <c:out value="${appointment.reason}"/>
                                                </p>
                                              </c:if>
                                            </div>
                                            
                                            <div class="shrink-0 flex items-center">
                                              <paw:viewDetailsButton href="${viewUrl}" text="Ver Cita"/>
                                            </div>
                                          </div>
                                        </div>
                                      </c:forEach>
                                    </div>
                                  </c:otherwise>
                                </c:choose>
                              </div>
                            </div>
                          </div>
                          
                        </div>
                      </div>
                    </div>
                  </c:if>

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
                  <link rel="icon" type="image/png" href="${pageContext.request.contextPath}/resources/img/favicon.png">
                  <link rel="icon" type="image/x-icon"
                    href="${pageContext.request.contextPath}/resources/img/favicon.ico">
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
                            <img src="${pageContext.request.contextPath}/resources/img/favicon.png" alt="MedLink logo"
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
                            <img src="${pageContext.request.contextPath}/resources/img/favicon.png" alt="MedLink logo"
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