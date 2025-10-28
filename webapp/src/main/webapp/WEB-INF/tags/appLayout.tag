<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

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

<%-- Dropdown button attributes --%>
<%@ attribute name="dropdownId" required="false" description="ID for dropdown button" %>
<%@ attribute name="dropdownMainText" required="false" description="Main text for dropdown button" %>
<%@ attribute name="dropdownItem1Text" required="false" description="First dropdown item text" %>
<%@ attribute name="dropdownItem1Href" required="false" description="First dropdown item href" %>
<%@ attribute name="dropdownItem1Icon" required="false" description="First dropdown item icon" %>
<%@ attribute name="dropdownItem2Text" required="false" description="Second dropdown item text" %>
<%@ attribute name="dropdownItem2Href" required="false" description="Second dropdown item href" %>
<%@ attribute name="dropdownItem2Icon" required="false" description="Second dropdown item icon" %>
<%@ attribute name="dropdownItem3Text" required="false" description="Third dropdown item text" %>
<%@ attribute name="dropdownItem3Href" required="false" description="Third dropdown item href" %>
<%@ attribute name="dropdownItem3Icon" required="false" description="Third dropdown item icon" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title><c:out value="${empty pageTitle ? title : pageTitle}"/></title>

    <link rel="stylesheet" href="<c:url value='/css/component.css'/>">
    <link rel="icon" type="image/png"
          href="<c:url value='/resources/img/favicon.png'/>">
    <link rel="icon" type="image/x-icon"
          href="<c:url value='/resources/img/favicon.ico'/>">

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

    <aside class="w-64 shrink-0 border-r border-border bg-soft">
        <paw:sidebar active="${activeNav}" />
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
                    ractionType="${ractionType}"
                    dropdownId="${dropdownId}"
                    dropdownMainText="${dropdownMainText}"
                    dropdownItem1Text="${dropdownItem1Text}"
                    dropdownItem1Href="${dropdownItem1Href}"
                    dropdownItem1Icon="${dropdownItem1Icon}"
                    dropdownItem2Text="${dropdownItem2Text}"
                    dropdownItem2Href="${dropdownItem2Href}"
                    dropdownItem2Icon="${dropdownItem2Icon}"
                    dropdownItem3Text="${dropdownItem3Text}"
                    dropdownItem3Href="${dropdownItem3Href}"
                    dropdownItem3Icon="${dropdownItem3Icon}"/>

        <main class="flex-1 overflow-y-auto p-6 md:p-8">
            <div class="w-full max-w-6xl mx-auto">
                <jsp:doBody/>
            </div>
        </main>
    </div>
</div>
</body>
</html>
