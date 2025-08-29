<%-- MAIN PAGE FOR PATIENTS MANAGEMENT --%>

<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>


<spring:message code="index.patients" var="patientsTitle"/>
<spring:message code="index.patients.description" var="patientsDesc"/>
<spring:message code="index.patients.request" var="requestStudy"/>
<spring:message code="index.patients.nofound" var="patientsnotfound"/>


<paw:appLayout
        pageTitle="${patientsTitle}"
        pageSubtitle="${patientsDesc}"
        activeNav="patients"
        actionHref="${pageContext.request.contextPath}/medical-request"
        actionText="${requestStudy}">

    <!-- OJO CON ESTE INPUT ES SOLO PARA VER PERO HAY QUE HACERLO SEGURO -->
    <form method="get" action="${pageContext.request.contextPath}/" class="mb-6 relative w-full max-w-none">
        <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
            <!-- ícono -->
            <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-muted" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                      d="M21 21l-4.35-4.35m0 0A7.5 7.5 0 104.5 4.5a7.5 7.5 0 0012.15 12.15z"/>
            </svg>
        </div>
        <input type="search" name="q" value="${param.q}"
               placeholder="<spring:message code='index.search'/>"
               class="w-full bg-soft border border-border rounded-xl pl-10 pr-4 py-2.5 text-sm
                  placeholder:text-muted focus:outline-none focus:border-primary focus:ring-4 focus:ring-primary/20"/>
    </form>

    <div class="space-y-4">
        <c:forEach items="${patients}" var="p">
            <c:choose>
                <c:when test="${not empty p.createdAt}">
                    <c:set var="createdAtStr" value="${p.createdAt}"/>
                </c:when>
                <c:otherwise>
                    <c:set var="createdAtStr" value="N/A"/>
                </c:otherwise>
            </c:choose>
            <c:url value="/patients/${p.id}" var="detailsUrl"/>

            <c:choose>
                <c:when test="${not empty p.user}">
                    <paw:patientCard
                            id="${p.id}"
                            name="${p.user.firstName} ${p.user.lastName}"
                            age="N/A"
                            email="${p.user.email}"
                            lastVisit="${createdAtStr}"
                            condition="${p.coverageName}"
                            studies="0"
                            detailsHref="${detailsUrl}"/>
                </c:when>
                <c:otherwise>
                    <paw:patientCard
                            id="${p.id}"
                            name="Usuario no disponible"
                            age="N/A"
                            email="${p.user.email}"
                            lastVisit="N/A"
                            condition="N/A"
                            studies="0"
                            detailsHref="${detailsUrl}"/>
                </c:otherwise>
            </c:choose>
        </c:forEach>

        <c:if test="${empty patients}">
            <div class="text-muted text-sm"><c:out value="${patientsnotfound}"/></div>
        </c:if>
    </div>


</paw:appLayout>


<%-- PATIENT DETAILS PAGE --%>
<%--
<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<spring:message code="patient.status.inprogress" var="inProgress"/>
<spring:message code="patient.status.completed" var="completed"/>
<spring:message code="patient.patientId" var="patientId"/>


<paw:appLayout
        pageTitle="Sarah Johnson"
        pageSubtitle="${patientId} 000001"
        activeNav="patients"
        backHref="<c:url value='/patients'/>"
        avatarText="SJ"
        metaRight="3">

    <div class="w-full max-w-5xl mx-auto space-y-6">
        <paw:patientInfo
                age="34"
                phone="+1 (555) 123-4567"
                email="sarah.johnson@email.com"
                address="123 Main St, City, State"
                lastVisit="2024-01-15" />

        <paw:studiesSection>
            <paw:studyCard
                    title="Cardiac MRI"
                    status="${completed}"
                    date="2024-01-15"
                    doctor="Dr. Smith"
                    studyType="MRI"
                    results="Normal findings"
                    viewHref="<c:url value='/studyDetails'/>" />

            <paw:studyCard
                    title="Blood Pressure Monitoring"
                    status="${inProgress}"
                    date="2024-01-10"
                    doctor="Dr. Johnson"
                    studyType="Monitoring"
                    results="Pending"
                    viewHref="<c:url value='/studyDetails'/>" />

            <paw:studyCard
                    title="ECG Study"
                    status="${completed}"
                    date="2024-01-05"
                    doctor="Dr. Smith"
                    studyType="ECG"
                    results="Mild irregularities noted"
                    viewHref="<c:url value='/studyDetails'/>" />
        </paw:studiesSection>
    </div>
</paw:appLayout>
--%>

<%-- STUDY DETAILS PAGE --%>
<%--
<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<spring:message code="studyDetails.patient" var="patient"/>

<paw:appLayout
        pageTitle="Cardiac MRI"
        pageSubtitle="${patient} Samanta Jones"
        activeNav="patients"
        backHref="<c:url value='/patients'/>"
        avatarText="SJ">

    <div class="w-full max-w-5xl mx-auto space-y-6">
        <paw:studyOverview
                description="Comprehensive cardiac MRI to assess heart structure and function"
                date="2024-01-15"
                location="Radiology Department - Room 3" />

        <paw:studyFilesSection>
            <paw:studyFileItem fileName="cardiac_mri_images.dcm" downloadHref="/files/cardiac_mri_images.dcm"/>
            <paw:studyFileItem fileName="detailed_report.pdf" downloadHref="/files/detailed_report.pdf"/>
            <paw:studyFileItem fileName="measurement_data.xlsx" downloadHref="/files/measurement_data.xlsx"/>
        </paw:studyFilesSection>
    </div>
</paw:appLayout>
--%>

<%-- STUDY UPLOAD PAGE --%>
<%--
<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<spring:message code="studyUpload.upload" var="upload"/>
<spring:message code="studyUpload.upload.description" var="description"/>

<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/>
  <title>${upload}</title>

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
          },
          borderRadius: {
            xl: '14px',
            '2xl': '18px'
          }
        }
      }
    }
  </script>
</head>
<body class="bg-surface text-ink">
<main class="min-h-dvh">
  <div class="max-w-6xl mx-auto px-5 md:px-8 py-8 md:py-10 space-y-6">
    <header>
      <h1 class="text-3xl md:text-4xl font-bold">${upload}</h1>
      <p class="mt-2 text-muted">${description}</p>
    </header>

    <paw:uploadInfo
            patient="Sarah Johnson"
            requestedBy="Dr. Martinez"
            dueDate="January 30, 2024"
            studyType="Blood Work Results"/>

    <paw:uploadDropzone/>


  </div>
</main>
</body>
</html>
--%>

<%-- UPLOAD STUDY SUCCESS FOR PATIENT PAGE --%>
<%--
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
  response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
  response.setHeader("Pragma", "no-cache");
  response.setDateHeader("Expires", 0);
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <title>Upload Successful • MediLink</title>
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <style>
    :root {
      --bg: #f5f7fb;
      --card: #ffffff;
      --text: #1f2937;
      --muted: #6b7280;
      --primary: #2563eb;
      --primary-hover: #1d4ed8;
      --success-bg: #dcfce7;
      --success: #16a34a;
      --border: #e5e7eb;
      --radius: 14px;
    }
    * { box-sizing: border-box; }
    body {
      margin: 0; background: var(--bg); color: var(--text);
      font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
    }
    .shell { max-width: 980px; margin: 0 auto; padding: 32px 20px 56px; }
    .header {
      display: flex; align-items: center; gap: 10px; margin: 12px 0 28px;
    }
    .brand {
      font-weight: 700; font-size: 22px; letter-spacing: .2px;
    }
    .card {
      background: var(--card); border: 1px solid var(--border);
      border-radius: var(--radius); padding: 28px; box-shadow: 0 1px 2px rgba(0,0,0,.04);
    }
    .center { display: flex; flex-direction: column; align-items: center; text-align: center; }
    .check {
      display: inline-flex; align-items: center; justify-content: center;
      width: 72px; height: 72px; border-radius: 999px;
      background: var(--success-bg); color: var(--success); margin-bottom: 14px;
    }
    h1 { font-size: 28px; margin: 6px 0 8px; }
    p { margin: 0; color: var(--muted); line-height: 1.55; }
    .spacer { height: 16px; }
    .details {
      margin-top: 18px; background: #fafafa; border: 1px dashed var(--border);
      border-radius: 12px; padding: 14px 16px; color: #4b5563; font-size: 14px;
    }
    .actions { margin-top: 26px; display: flex; gap: 12px; justify-content: center; }
    .btn {
      appearance: none; border: 0; border-radius: 12px; padding: 12px 18px;
      font-weight: 600; cursor: pointer; transition: transform .02s ease, background .15s ease;
    }
    .btn:active { transform: translateY(1px); }
    .btn-primary { background: var(--primary); color: #fff; }
    .btn-primary:hover { background: var(--primary-hover); }
    .muted { color: var(--muted); font-size: 13px; margin-top: 6px; }
  </style>
  <script>
    history.replaceState(null, document.title, location.href);
    window.addEventListener("popstate", function () {
      history.pushState(null, document.title, location.href);
    });

  </script>
</head>
<body>
  <div class="shell">
    <div class="header">
      <div class="brand">MediLink</div>
    </div>

    <div class="card center">
      <div class="check" aria-hidden="true">
        <svg width="36" height="36" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"
             stroke-linecap="round" stroke-linejoin="round">
          <path d="M20 6L9 17l-5-5"></path>
        </svg>
      </div>

      <h1>Success</h1>
      <p>
        Your file has been uploaded correctly.<br />
        Your doctor has been notified and will review your study soon.
      </p>

      <div class="spacer"></div>

      <c:if test="${not empty patientName or not empty studyType}">
        <div class="details">
          <div>
            <strong>Patient:</strong>
            <c:out value="${empty patientName ? '—' : patientName}"/>
          </div>
          <div>
            <strong>Study:</strong>
            <c:out value="${empty studyType ? '—' : studyType}"/>
          </div>
        </div>
      </c:if>

      <div class="muted">You can close this page now. No further action is required.</div>
    </div>
  </div>
</body>
</html>
--%>

<%-- SUCCESS/FAILED MODALS FOR UPLOADS --%>
<%-- PARA PROBARLO USARLO EN UNA PAGINA NO PUEDE IR SOLITO --%>
<%--
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<spring:message code="uploadResult.message.success" var="messageSuccess"/>
<spring:message code="uploadResult.message.failed" var="messageFailed"/>
<spring:message code="uploadResult.text.success" var="textSuccess"/>
<spring:message code="uploadResult.text.failed" var="textFailed"/>

<paw:appLayout
  pageTitle="Patients"
  activeNav="patients"
  pageSubtitle="Manage your patients records"
  actionHref="#"
  actionText="Request New Study">

    <!-- Botones para abrirlos -->
    <div class="flex gap-2 mb-4">
        <button type="button"
            class="px-3 py-2 rounded-lg bg-primary text-white"
            onclick="document.getElementById('modal-ok').classList.remove('hidden')">
            Probar SUCCESS
        </button>

        <button type="button"
            class="px-3 py-2 rounded-lg bg-red-600 text-white"
            onclick="document.getElementById('modal-fail').classList.remove('hidden')">
            Probar FAILED
        </button>
    </div>
    <paw:uploadResultModal id="modal-ok"
                         status="success"
                         message="${messageSuccess}"
                         primaryHref="#"
                         primaryText="${textSuccess}"
                         visible="false" />

    <paw:uploadResultModal id="modal-fail"
                         status="failed"
                         title="No pudimos subir el archivo"
                         message="${messageFailed}"
                         primaryHref="#"
                         primaryText="${textFailed}"
                         visible="false" />
</paw:appLayout>
--%>

