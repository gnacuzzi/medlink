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

    <paw:uploadDropzone/>

  </div>
</main>
</body>
</html>