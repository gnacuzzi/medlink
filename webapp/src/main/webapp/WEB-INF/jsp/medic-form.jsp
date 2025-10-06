<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<spring:message code="medicForm.title" var="title" text="Registro de Médico"/>
<spring:message code="medicForm.subtitle" var="subtitle" text="Crear nueva cuenta de médico"/>

<spring:message code="medicForm.section.medic" var="i18nSectionMedic" text="Datos del médico"/>
<spring:message code="medicForm.firstName"        var="i18nFirstName"      text="Nombre"/>
<spring:message code="medicForm.lastName"         var="i18nLastName"       text="Apellido"/>
<spring:message code="medicForm.email"            var="i18nEmail"          text="Correo electrónico"/>
<spring:message code="medicForm.phone"            var="i18nPhone"          text="Teléfono"/>
<spring:message code="medicForm.dob"              var="i18nDob"            text="Fecha de nacimiento"/>
<spring:message code="patientForm.password"         var="i18nPassword"       text="Contraseña"/>
<spring:message code="medicForm.document"         var="i18nDocument"       text="Documento"/>
<spring:message code="medicForm.section.medicdata" var="i18nMedicDataSection" text="Datos Profesionales"/>
<spring:message code="medicForm.specialty"    var="i18nspecialty"    text="Especialidad"/>
<spring:message code="medicForm.licenseNumber"    var="i18nLicenseNumber"    text="Matrícula"/>
<spring:message code="medicForm.address"            var="i18nAddress"          text="Dirección"/>
<spring:message code="medicForm.city"            var="i18nCity"          text="Ciudad"/>
<spring:message code="medicForm.postalCode"            var="i18nPostalCode"          text="Código Postal"/>
<spring:message code="medicForm.country"            var="i18nCountry"          text="País"/>
<spring:message code="login.registerMedic" var="i18nRegisterMedic" text="¿Eres médico? Regístrate aquí"/>
<spring:message code="login.registerPatient" var="i18nRegisterPatient" text="¿Eres paciente? Regístrate aquí"/>
<spring:message code="passwordreset.reset.confirmPassword" var="confirmLabel" />


<spring:message code="patientForm.actions.save" var="i18nSave" text="Registrarse"/>
<spring:message code="patientForm.actions.cancel" var="i18nCancel" text="Volver al login"/>

<jsp:useBean id="now" class="java.util.Date"/>
<fmt:formatDate value="${now}" pattern="yyyy-MM-dd" var="today"/>

<c:url value="/login" var="backUrl"/>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title><c:out value="${title}"/></title>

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
<body class="bg-surface min-h-screen py-8">
    <div class="max-w-4xl mx-auto px-4">
        <div class="text-center mb-8">
            <paw:title text="${title}" className="text-2xl font-bold text-ink"/>
            <p class="mt-2 text-sm text-muted">
                <c:out value="${subtitle}"/>
            </p>
        </div>

        <form:form modelAttribute="medicForm" method="post" cssClass="space-y-6">

            <!-- Global form errors (like password mismatch) -->
            <form:errors element="div" cssClass="bg-red-50 border border-red-200 rounded-xl p-4 mb-6">
                <div class="flex items-start gap-3">
                    <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-red-500 mt-0.5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                    </svg>
                    <p class="text-red-700 text-sm">
                        <form:errors />
                    </p>
                </div>
            </form:errors>

            <paw:sectionCard title="${i18nSectionMedic}">
                <paw:formRow cols="2">

                    <paw:formField label="${i18nFirstName}" forId="firstName">
                        <form:input path="firstName" id="firstName"
                                    cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                        <form:errors path="firstName" element="p" cssClass="text-xs text-red-600 mt-1"/>
                    </paw:formField>

                    <paw:formField label="${i18nLastName}" forId="lastName">
                        <form:input path="lastName" id="lastName"
                                    cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                        <form:errors path="lastName" element="p" cssClass="text-xs text-red-600 mt-1"/>
                    </paw:formField>

                    <paw:formField label="${i18nEmail}" forId="email">
                        <form:input path="email" id="email"
                                    cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                        <form:errors path="email" element="p" cssClass="text-xs text-red-600 mt-1"/>
                    </paw:formField>

                    <paw:formField label="${i18nPhone}" forId="mobile">
                        <form:input path="mobile" id="mobile" type="tel"
                                    cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                        <form:errors path="mobile" element="p" cssClass="text-xs text-red-600 mt-1"/>
                    </paw:formField>

                    <paw:formField label="${i18nPassword}" forId="password">
                        <form:password path="password" id="password"
                                    cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                        <form:errors path="password" element="p" cssClass="text-xs text-red-600 mt-1"/>
                    </paw:formField>

                    <paw:formField label="${confirmLabel}" forId="confirmPassword">
                        <form:password path="confirmPassword" id="confirmPassword"
                                       cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                        <form:errors path="confirmPassword" element="p" cssClass="text-xs text-red-600 mt-1"/>
                    </paw:formField>

                    <paw:formField label="${i18nDob}" forId="dateOfBirth">
                        <form:input path="dateOfBirth" id="dateOfBirth" type="date"
                                    cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"
                                    max="${today}"/>
                        <form:errors path="dateOfBirth" element="p" cssClass="text-xs text-red-600 mt-1"/>
                    </paw:formField>

                    <paw:formField label="${i18nDocument}" forId="idNumber">
                        <form:input path="idNumber" id="idNumber"
                                    cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                        <form:errors path="idNumber" element="p" cssClass="text-xs text-red-600 mt-1"/>
                    </paw:formField>

                </paw:formRow>
            </paw:sectionCard>

            <paw:sectionCard title="${i18nMedicDataSection}">
                <paw:formRow cols="2">

                    <paw:formField label="${i18nspecialty}" forId="specialty">
                        <form:input path="specialty" id="specialty"
                                    cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                        <form:errors path="specialty" element="p" cssClass="text-xs text-red-600 mt-1"/>
                    </paw:formField>

                    <paw:formField label="${i18nLicenseNumber}" forId="licenseNumber">
                        <form:input path="licenseNumber" id="licenseNumber"
                                    cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                        <form:errors path="licenseNumber" element="p" cssClass="text-xs text-red-600 mt-1"/>
                    </paw:formField>

                    <paw:formField label="${i18nAddress}" forId="address">
                        <form:input path="address" id="address"
                                    cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                        <form:errors path="address" element="p" cssClass="text-xs text-red-600 mt-1"/>
                    </paw:formField>
                    <paw:formField label="${i18nCity}" forId="city">
                        <form:input path="city" id="city"
                                    cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                        <form:errors path="city" element="p" cssClass="text-xs text-red-600 mt-1"/>
                    </paw:formField>
                    <paw:formField label="${i18nPostalCode}" forId="postalCode">
                        <form:input path="postalCode" id="postalCode"
                                    cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                        <form:errors path="postalCode" element="p" cssClass="text-xs text-red-600 mt-1"/>
                    </paw:formField>
                    <paw:formField label="${i18nCountry}" forId="country">
                        <form:input path="country" id="country"
                                    cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                        <form:errors path="country" element="p" cssClass="text-xs text-red-600 mt-1"/>
                    </paw:formField>

                </paw:formRow>
            </paw:sectionCard>

            <div class="flex items-center justify-center gap-3">
                <a href="${backUrl}" class="px-6 py-2 rounded-xl border border-border bg-white hover:bg-soft text-sm">
                        ${i18nCancel}
                </a>
                <button type="submit" class="px-6 py-2 rounded-xl bg-primary text-white text-sm hover:bg-primaryLight">
                        ${i18nSave}
                </button>
            </div>
            
            <div class="text-center mt-4">
                <p class="text-sm text-muted">
                    <a href="<c:url value='/register/patient'/>" class="text-primary hover:text-primaryLight font-medium">
                            ${i18nRegisterPatient}
                    </a>
                </p>
            </div>
        </form:form>
    </div>
</body>
</html>
