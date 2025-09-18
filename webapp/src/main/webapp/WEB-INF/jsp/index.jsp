<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<spring:message code="index.home" var="homeTitle"/>
<spring:message code="index.logout" var="i18nLogout"/>

<c:choose>
  <c:when test="${isAuthenticated}">
    <paw:appLayout
            pageTitle="${homeTitle}"
            activeNav="home"
            isPatient="${isPatient}"
            ractionHref="${pageContext.request.contextPath}/logout"
            ractionText="${i18nLogout}"
            ractionType="logout">

            <c:if test="${isMedic}">
              <!-- ====== Doctor Dashboard ====== -->
              
              <!-- Statistics Cards -->
              <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
                <div class="rounded-2xl shadow-lg p-6 bg-white border border-border">
                  <div class="flex items-center justify-between">
                    <div>
                      <p class="text-sm text-muted font-medium">
                        <spring:message code="home.stats.myPatients" text="Mis Pacientes"/>
                      </p>
                      <p class="text-3xl font-bold text-ink mt-2">
                        <c:out value="${doctorPatientsCount != null ? doctorPatientsCount : 0}"/>
                      </p>
                    </div>
                    <div class="h-12 w-12 bg-primary/10 rounded-full flex items-center justify-center">
                      <svg class="h-6 w-6 text-primary" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"/>
                      </svg>
                    </div>
                  </div>
                </div>

                <div class="rounded-2xl shadow-lg p-6 bg-white border border-border">
                  <div class="flex items-center justify-between">
                    <div>
                      <p class="text-sm text-muted font-medium">
                        <spring:message code="home.stats.pendingStudies" text="Estudios Pendientes"/>
                      </p>
                      <p class="text-3xl font-bold text-ink mt-2">
                        <c:out value="${pendingExamsCount != null ? pendingExamsCount : 0}"/>
                      </p>
                    </div>
                    <div class="h-12 w-12 bg-orange-100 rounded-full flex items-center justify-center">
                      <svg class="h-6 w-6 text-orange-600" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/>
                      </svg>
                    </div>
                  </div>
                </div>

                <div class="rounded-2xl shadow-lg p-6 bg-white border border-border">
                  <div class="flex items-center justify-between">
                    <div>
                      <p class="text-sm text-muted font-medium">
                        <spring:message code="home.stats.pendingAppointments" text="Citas Pendientes"/>
                      </p>
                      <p class="text-3xl font-bold text-ink mt-2">
                        <c:out value="${pendingAppointmentsCount != null ? pendingAppointmentsCount : 0}"/>
                      </p>
                    </div>
                    <div class="h-12 w-12 bg-blue-100 rounded-full flex items-center justify-center">
                      <svg class="h-6 w-6 text-blue-600" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M8 7V3m8 4V3M3 11h18M5 21h14a2 2 0 002-2V7H3v12a2 2 0 002 2z"/>
                      </svg>
                    </div>
                  </div>
                </div>
              </div>

              <!-- Pending Studies Section -->
              <div class="mb-8">
                <div class="flex items-center justify-between mb-4">
                  <h2 class="text-xl font-semibold text-ink">
                    <spring:message code="home.pending.studies" text="Estudios Pendientes"/>
                  </h2>
                </div>

                <div class="rounded-2xl border border-border bg-soft shadow-sm">
                  <div class="p-6">
                    <c:choose>
                      <c:when test="${empty pendingExams}">
                        <div class="text-center py-12">
                          <div class="h-16 w-16 bg-muted/20 rounded-full flex items-center justify-center mx-auto mb-4">
                            <svg class="h-8 w-8 text-muted" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                              <path stroke-linecap="round" stroke-linejoin="round" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/>
                            </svg>
                          </div>
                          <p class="text-muted text-lg font-medium mb-2">
                            <spring:message code="home.pending.studies.empty" text="No hay estudios pendientes"/>
                          </p>
                          <p class="text-muted text-sm">
                            <spring:message code="home.pending.studies.empty.description" text="Todos los estudios están completados"/>
                          </p>
                        </div>
                      </c:when>
                      <c:otherwise>
                        <div class="space-y-4">
                          <c:forEach items="${pendingExams}" var="ex">
                            <c:url value="/exams/${ex.id}" var="viewUrl"/>
                            <div class="rounded-xl border border-border bg-white px-5 py-4 shadow-sm hover:shadow-md transition-shadow">
                              <div class="flex items-center justify-between gap-4">
                                <div class="min-w-0 flex-1">
                                  <div class="flex items-center gap-2 mb-2">
                                    <h3 class="text-base font-semibold text-ink">
                                      <c:out value="${empty ex.type ? 'Estudio' : ex.type}"/>
                                    </h3>
                                    <span class="inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium bg-orange-100 text-orange-800">
                                      <spring:message code="exam.status.pending" text="Pendiente"/>
                                    </span>
                                  </div>
                                  
                                  <div class="flex flex-wrap items-center gap-x-4 gap-y-1 text-sm text-muted mb-2">
                                    <span class="inline-flex items-center gap-1">
                                      <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                                        <path stroke-linecap="round" stroke-linejoin="round" d="M12 12a5 5 0 100-10 5 5 0 000 10zm7 9a7 7 0 10-14 0h14z"/>
                                      </svg>
                                      <c:out value="${ex.patient.user.firstName} ${ex.patient.user.lastName}"/>
                                    </span>
                                    
                                    <span class="inline-flex items-center gap-1">
                                      <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                                        <path stroke-linecap="round" stroke-linejoin="round" d="M8 7V3m8 4V3M3 11h18M5 21h14a2 2 0 002-2V7H3v12a2 2 0 002 2z"/>
                                      </svg>
                                      <c:out value="${ex.createdAt}"/>
                                    </span>
                                  </div>
                                  
                                  <c:if test="${not empty ex.description}">
                                    <p class="text-sm text-muted">
                                      <c:out value="${ex.description}"/>
                                    </p>
                                  </c:if>
                                </div>
                                
                                <div class="shrink-0 flex items-center">
                                  <paw:viewDetailsButton href="${viewUrl}" text="Ver Estudio"/>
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

              <!-- Pending Appointments Section -->
              <div class="mb-8">
                <div class="flex items-center justify-between mb-4">
                  <h2 class="text-xl font-semibold text-ink">
                    <spring:message code="home.pending.appointments" text="Citas Pendientes"/>
                  </h2>
                </div>

                <div class="rounded-2xl border border-border bg-soft shadow-sm">
                  <div class="p-6">
                    <c:choose>
                      <c:when test="${empty pendingAppointments}">
                        <div class="text-center py-12">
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
                        <div class="space-y-4">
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
            </c:if>

            <c:if test="${isPatient}">
              <!-- ====== Patient Dashboard ====== -->
              <div class="text-center py-12">
                <h2 class="text-2xl font-semibold text-ink mb-4">
                  <spring:message code="home.patient.welcome" text="Bienvenido, Paciente"/>
                </h2>
                <p class="text-muted">
                  <spring:message code="home.patient.description" text="Accede a tus estudios y historial médico"/>
                </p>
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
        <title><spring:message code="home.welcome.title" text="Bienvenido a MedLink"/></title>
        <link rel="stylesheet" href="<c:url value='/css/component.css'/>">
        <link rel="icon" type="image/png" href="${pageContext.request.contextPath}/resources/img/favicon.png">
        <link rel="icon" type="image/x-icon" href="${pageContext.request.contextPath}/resources/img/favicon.ico">
        <script src="https://cdn.tailwindcss.com"></script>
        <script>
            tailwind.config = {
                theme: {
                    extend: {
                        colors: {
                            primary:  '#0d47a1',
                            primaryLight: '#1565c0',
                            primaryDark:  '#0b3c91',
                            surface: '#f5f7fb',
                            soft:    '#ffffff',
                            border:  '#e2e8f0',
                            ink:     '#0f172a',
                            muted:   '#64748b',
                            chip:    '#e8f1ff',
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
                            <img src="${pageContext.request.contextPath}/resources/img/favicon.png" alt="MedLink logo" class="h-10 w-10 mr-3"/>
                            <span class="text-2xl font-bold text-ink">MedLink</span>
                        </div>
                        <div class="flex items-center space-x-4">
                            <a href="<c:url value='/login'/>" class="btn btn--tertiary">
                                <spring:message code="login.title" text="Iniciar Sesión"/>
                            </a>
                            <a href="<c:url value='/register/patient'/>" class="btn btn--primary">
                                <spring:message code="register.patient.title" text="Registrarse"/>
                            </a>
                        </div>
                    </div>
                </div>
            </header>

            <!-- Hero Section -->
            <section class="py-20 bg-gradient-to-br from-primary to-primaryLight text-white">
                <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 text-center">
                    <h1 class="text-5xl font-bold mb-6">
                        <spring:message code="home.welcome.title" text="Bienvenido a MedLink"/>
                    </h1>
                    <p class="text-xl text-primaryLight/90 mb-8 max-w-3xl mx-auto">
                        <spring:message code="home.welcome.description" text="Gestiona tus estudios médicos, citas y historial clínico de manera segura y eficiente."/>
                    </p>
                    <div class="flex flex-col sm:flex-row gap-4 justify-center">
                        <a href="<c:url value='/register/patient'/>" class="btn btn--secondary btn-lg">
                            <spring:message code="register.patient.title" text="Soy Paciente"/>
                        </a>
                        <a href="<c:url value='/register/medic'/>" class="btn btn--tertiary btn-lg">
                            <spring:message code="register.medic.title" text="Soy Médico"/>
                        </a>
                    </div>
                </div>
            </section>

            <!-- Footer -->
            <footer class="bg-ink text-white py-12">
                <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
                    <div class="text-center">
                        <div class="flex items-center justify-center mb-4">
                            <img src="${pageContext.request.contextPath}/resources/img/favicon.png" alt="MedLink logo" class="h-8 w-8 mr-2"/>
                            <span class="text-xl font-bold">MedLink</span>
                        </div>
                        <p class="text-muted">
                            <spring:message code="app.team" text="© 2025 MedLink Team. Todos los derechos reservados."/>
                        </p>
                    </div>
                </div>
            </footer>
        </div>
    </body>
    </html>
  </c:otherwise>
</c:choose>