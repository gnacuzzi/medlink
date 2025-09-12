<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<spring:message code="studyUpload.upload" var="upload"/>
<spring:message code="studyUpload.upload.description" var="description"/>


<spring:message code="request.prescription.supported" var="i18nSupported"/>
<spring:message code="patientForm.actions.send" var="i18nSend"/>


<%--TODO: cheauear studytype null--%>
<c:set var="studytype" value="${empty exam.type ? up : exam.type}"/>
<c:set var="patientName" value="${exam.patient.firstName} ${exam.patient.lastName}"/>
<c:set var="doctorName"
       value="${empty exam.medic ? '-' : (exam.medic.firstName)} ${empty exam.medic ? '' : (exam.medic.lastName)}"/>

<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/>
  <title>${upload}</title>

  <link rel="icon" type="image/png"
        href="${pageContext.request.contextPath}/resources/img/favicon.png">
  <link rel="icon" type="image/x-icon"
        href="${pageContext.request.contextPath}/resources/img/favicon.ico">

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
            patient="${patientName}"
            requestedBy="${doctorName}"
            studyType="${studytype}"/>

    <form:form modelAttribute="examResultForm" method="post" enctype="multipart/form-data"
               cssClass="w-full max-w-5xl mx-auto space-y-8">

      <div class="space-y-3">
        <input id="resultFiles" name="resultFiles" type="file" multiple
               class="block w-full text-sm text-muted file:mr-3 file:rounded-lg file:border file:border-border file:bg-soft file:px-4 file:py-2.5 file:text-sm file:font-semibold hover:file:bg-chip"/>
        <p class="text-xs text-muted">${i18nSupported}</p>
        <form:errors path="resultFiles" element="p" cssClass="text-xs text-red-600 mt-1"/>
      </div>

      <button type="submit" class="px-4 py-2 rounded-xl bg-primary text-white text-sm hover:bg-primaryLight">
                       ${i18nSend}
      </button>
    </form:form>



  </div>
</main>
</body>
</html>