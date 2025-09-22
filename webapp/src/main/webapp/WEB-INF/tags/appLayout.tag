<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<spring:message code="appLayout.title.default" var="title"/>

<%@ attribute name="pageTitle" required="false" %>
<%@ attribute name="pageSubtitle" required="false" %>
<%@ attribute name="activeNav" required="false" %>
<%@ attribute name="isPatient" required="false" type="java.lang.Boolean" %>

<%@ attribute name="backHref"    required="false" %>
<%@ attribute name="avatarText"  required="false" %>
<%@ attribute name="metaRight"   required="false" %>

<%@ attribute name="ractionHref"  required="false" %>
<%@ attribute name="ractionText"  required="false" %>
<%@ attribute name="ractionType"  required="false" %>
<%@ attribute name="lactionHref"  required="false" %>
<%@ attribute name="lactionText"  required="false" %>
<%@ attribute name="lactionType"  required="false" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title><c:out value="${empty pageTitle ? title : pageTitle}"/></title>

    <link rel="stylesheet" href="<c:url value='/css/component.css'/>">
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
                    }
                }
            }
        }
    </script>
</head>
<body class="bg-surface text-ink">
<div class="flex h-screen">

    <aside class="w-64 shrink-0 border-r border-border bg-soft sticky top-0 h-screen overflow-y-auto">
        <paw:sidebar active="${activeNav}" isPatient="${isPatient}" />
    </aside>

    <div class="flex-1 flex flex-col min-h-0">
        <paw:topbar title="${pageTitle}"
                    subtitle="${pageSubtitle}"
                    avatarText="${avatarText}"
                    backHref="${backHref}"
                    metaRight="${metaRight}"
                    lactionHref="${lactionHref}"
                    lactionText="${lactionText}"
                    lactionType="${lactionType}"
                    ractionHref="${ractionHref}"
                    ractionText="${ractionText}"
                    ractionType="${ractionType}"/>

        <main class="flex-1 overflow-y-auto p-6 md:p-8">
            <div class="w-full max-w-6xl mx-auto">
                <jsp:doBody/>
            </div>
        </main>
    </div>
</div>
</body>
</html>
