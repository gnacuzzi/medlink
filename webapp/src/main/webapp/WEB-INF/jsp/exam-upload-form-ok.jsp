<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<%
  response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
  response.setHeader("Pragma", "no-cache");
  response.setDateHeader("Expires", 0);
%>

<spring:message code="sidebar.appname" var="brand" />
<spring:message code="uploadResult.message.success" var="successMsg" />
<spring:message code="uploadResult.message.notified" var="notifiedMsg" />
<spring:message code="studyDetails.patient" var="patientLabel" />
<spring:message code="uploadInfo.type" var="studyTypeLabel" />
<spring:message code="uploadResult.message.close" var="closeMsg" />

<!DOCTYPE html>
<html lang="${pageContext.request.locale.language}">
<head>
  <meta charset="UTF-8" />
  <title><c:out value="${successMsg}"/> • <c:out value="${brand}"/></title>
  <link rel="icon" type="image/png"
        href="${pageContext.request.contextPath}/resources/img/favicon.png">
  <link rel="icon" type="image/x-icon"
        href="${pageContext.request.contextPath}/resources/img/favicon.ico">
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
    .header { display: flex; align-items: center; gap: 10px; margin: 12px 0 28px; }
    .brand { font-weight: 700; font-size: 22px; letter-spacing: .2px; }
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
      <div class="brand"><c:out value="${brand}"/></div>
    </div>

    <div class="card center">
      <div class="check" aria-hidden="true">
        <svg width="36" height="36" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"
             stroke-linecap="round" stroke-linejoin="round">
          <path d="M20 6L9 17l-5-5"></path>
        </svg>
      </div>

      <h1><c:out value="${successMsg}"/></h1>
      <p>
        <c:out value="${notifiedMsg}"/>
      </p>

      <div class="spacer"></div>

      <c:if test="${not empty patientName or not empty studyType}">
        <div class="details">
          <div>
            <strong><c:out value="${patientLabel}"/></strong>
            <c:out value="${empty patientName ? '—' : patientName}"/>
          </div>
          <div>
            <strong><c:out value="${studyTypeLabel}"/></strong>
            <c:out value="${empty studyType ? '—' : studyType}"/>
          </div>
        </div>
      </c:if>

      <div class="muted"><c:out value="${closeMsg}"/></div>
    </div>
  </div>
</body>
</html>
