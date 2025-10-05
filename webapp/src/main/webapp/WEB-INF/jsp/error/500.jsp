<%@ page isErrorPage="true" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c"      uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<spring:message code="error.500.title"       var="title"    text="Ups, algo salió mal"/>
<spring:message code="error.500.subtitle"    var="subtitle" text="Tuvimos un problema procesando tu solicitud"/>
<spring:message code="error.actions.back"         var="cta"      text="Volver al inicio"/>

<c:url value="/" var="homeUrl"/>

<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1"/>
  <title>${title}</title>
  <style>
    :root {
      --bg: #f5f7fb; --card:#fff; --ink:#0f172a; --muted:#64748b;
      --primary:#0d47a1; --primaryH:#1565c0; --border:#e2e8f0; --radius:18px; --danger:#dc2626; --soft:#feecec;
    }
    *{box-sizing:border-box} html,body{height:100%}
    body{margin:0;background:var(--bg);color:var(--ink);
      font:16px/1.5 system-ui,-apple-system,Segoe UI,Roboto,Inter,Helvetica,Arial,sans-serif}
    .wrap{min-height:100%;display:grid;place-items:center;padding:32px}
    .card{max-width:820px;width:100%;background:var(--card);border:1px solid var(--border);
      border-radius:var(--radius);padding:48px;box-shadow:0 6px 24px rgba(15,23,42,.06)}
    .code{display:inline-flex;align-items:center;justify-content:center;
      width:64px;height:64px;border-radius:14px;background:var(--soft);color:var(--danger);font-weight:800;margin-bottom:16px}
    h1{font-size:40px;margin:0 0 6px} p{margin:0;color:var(--muted);font-size:18px}
    .actions{margin-top:28px;display:flex;gap:12px;flex-wrap:wrap}
    .btn{appearance:none;border:0;border-radius:14px;padding:12px 18px;font-weight:700;cursor:pointer}
    .btn-primary{background:var(--primary);color:#fff}.btn-primary:hover{background:var(--primaryH)}
    pre{white-space:pre-wrap}
  </style>
  <link rel="icon" type="image/png"
        href="${pageContext.request.contextPath}/resources/img/favicon.png">
  <link rel="icon" type="image/x-icon"
        href="${pageContext.request.contextPath}/resources/img/favicon.ico">
</head>
<body>
<main class="wrap">
  <section class="card" role="alert" aria-live="polite">
    <div class="code">500</div>
    <h1>${title}</h1>
    <p>${subtitle}</p>
    <div class="actions">
      <a class="btn btn-primary" href="${homeUrl}">${cta}</a>
    </div>

    <!-- Debug (solo si ?debug=true) -->
    <c:if test="${param.debug eq 'true'}">
      <div style="margin-top:24px;padding:12px;border:1px dashed var(--border);border-radius:12px;background:#fafafa;font-size:13px;color:#475569">
        <div><b>URI:</b> ${requestScope['javax.servlet.error.request_uri']}</div>
        <div><b>Status:</b> ${requestScope['javax.servlet.error.status_code']}</div>
        <div><b>Message:</b> ${requestScope['javax.servlet.error.message']}</div>
        <c:if test="${not empty exception}">
          <div style="margin-top:8px"><b>Exception:</b></div>
          <pre><c:out value="${exception}"/></pre>
        </c:if>
      </div>
    </c:if>
  </section>
</main>
</body>
</html>