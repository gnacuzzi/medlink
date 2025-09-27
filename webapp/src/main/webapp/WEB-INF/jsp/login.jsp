<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>

<spring:message code="login.title" var="title" text="Iniciar Sesión"/>
<spring:message code="login.subtitle" var="subtitle" text="Accede a tu cuenta"/>
<spring:message code="login.username" var="i18nUsername" text="Email"/>
<spring:message code="login.password" var="i18nPassword" text="Contraseña"/>
<spring:message code="login.rememberMe" var="i18nRememberMe" text="Recordarme"/>
<spring:message code="login.submit" var="i18nSubmit" text="Iniciar Sesión"/>
<spring:message code="login.forgotPassword" var="i18nForgotPassword" text="¿Olvidaste tu contraseña?"/>
<spring:message code="login.registerMedic" var="i18nRegisterMedic" text="¿Eres médico? Regístrate aquí"/>
<spring:message code="login.registerPatient" var="i18nRegisterPatient" text="¿Eres paciente? Regístrate aquí"/>
<spring:message code="login.email.placeholder" var="i18nEmailPlaceholder" text="Ingrese su email"/>
<spring:message code="login.password.placeholder" var="i18nPasswordPlaceholder" text="Ingrese su contraseña"/>


<c:url value="/login" var="loginUrl"/>
<c:url value="/request-new-password" var="forgotPasswordUrl"/>
<c:url value="/register/medic" var="medicRegisterUrl"/>
<c:url value="/register/patient" var="patientRegisterUrl"/>

<spring:htmlEscape defaultHtmlEscape="true"/>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title><c:out value="${title}"/></title>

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
<body class="bg-surface min-h-screen">
    <div class="min-h-screen flex items-center justify-center py-12 px-4 sm:px-6 lg:px-8">
        <div class="max-w-md w-full space-y-6">
            <div class="text-center">
                <paw:title text="${title}" className="text-2xl font-bold text-ink"/>
                <p class="mt-2 text-sm text-muted">
                    <c:out value="${subtitle}"/>
                </p>
            </div>

            <paw:sectionCard >
                <form action="${loginUrl}" method="post" class="space-y-6">
                    
                    <paw:formField label="${i18nUsername}" forId="j_username">
                        <input name="j_username" id="j_username" type="email"
                               class="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"
                               placeholder="${i18nEmailPlaceholder}"/>
                    </paw:formField>

                    <paw:formField label="${i18nPassword}" forId="j_password">
                        <input name="j_password" id="j_password" type="password"
                               class="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"
                               placeholder="${i18nPasswordPlaceholder}"/>
                    </paw:formField>

                    <div class="flex items-center justify-between">
                        <div class="flex items-center">
                            <input name="j_rememberme" id="j_rememberme" type="checkbox"
                                   class="h-4 w-4 text-primary focus:ring-primary border-border rounded">
                            <label for="j_rememberme" class="ml-2 block text-sm text-ink">
                                ${i18nRememberMe}
                            </label>
                        </div>
                        <div class="text-sm">
                            <a href="${forgotPasswordUrl}" class="text-primary hover:text-primaryLight">
                                ${i18nForgotPassword}
                            </a>
                        </div>
                    </div>

                    <div class="pt-4">
                        <button type="submit" 
                                class="w-full px-4 py-3 rounded-xl bg-primary text-white text-sm font-medium hover:bg-primaryLight focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-primary">
                            ${i18nSubmit}
                        </button>
                    </div>

                    <c:if test="${param.error != null}">
                        <div class="text-center">
                            <p class="text-xs text-red-600">
                                <spring:message code="login.error" />
                            </p>
                        </div>
                    </c:if>
                </form>
            </paw:sectionCard>

            <div class="text-center space-y-3">
                <p class="text-sm text-muted mb-3"><spring:message code="login.noaccount" /> </p>
                <div class="space-y-2">
                    <a href="${medicRegisterUrl}" 
                       class="block w-full px-4 py-2 rounded-xl border border-primary text-primary hover:bg-primary hover:text-white text-sm font-medium transition-colors">
                        ${i18nRegisterMedic}
                    </a>
                    <a href="${patientRegisterUrl}" 
                       class="block w-full px-4 py-2 rounded-xl border border-primary text-primary hover:bg-primary hover:text-white text-sm font-medium transition-colors">
                        ${i18nRegisterPatient}
                    </a>
                </div>
            </div>
        </div>
    </div>
</body>
</html>
