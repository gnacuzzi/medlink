<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<spring:message code="passwordreset.reset.title" var="pageTitle" />
<spring:message code="passwordreset.reset.subtitle" var="pageSubtitle" />
<spring:message code="passwordreset.reset.password" var="passwordLabel" />
<spring:message code="passwordreset.reset.password.placeholder" var="passwordPlaceholder" />
<spring:message code="passwordreset.reset.confirmPassword" var="confirmLabel" />
<spring:message code="passwordreset.reset.confirmPassword.placeholder" var="confirmPlaceholder" />
<spring:message code="passwordreset.reset.submit" var="submitButton" />
<spring:message code="passwordreset.reset.back" var="backButton" />
<spring:message code="passwordreset.reset.requirements.title" var="requirements" />
<spring:message code="passwordreset.reset.success" var="successMessage" />
<spring:message code="passwordreset.reset.error" var="errorMessage" />
<spring:message code="passwordreset.reset.expired" var="expiredMessage" />
<spring:message code="passwordreset.reset.invalid" var="invalidMessage" />
<spring:message code="passwordreset.request.new" var="requestNewMessage" />
<spring:message code="login.title" var="loginTitle" />

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${pageTitle}"/></title>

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
                        primary: '#0d47a1',
                        primaryLight: '#1565c0',
                        primaryDark: '#0a2f6b',
                        secondary: '#f5f5f5',
                        success: '#4caf50',
                        error: '#f44336',
                        warning: '#ff9800',
                        info: '#2196f3',
                        border: '#e0e0e0',
                        ink: '#212121',
                        muted: '#757575',
                        soft: '#fafafa'
                    }
                }
            }
        }
    </script>
</head>
<body class="bg-secondary min-h-screen">
    <div class="min-h-screen flex items-center justify-center py-12 px-4 sm:px-6 lg:px-8">
        <div class="max-w-md w-full space-y-8">
            <!-- Header -->
            <div class="text-center">
                <h1 class="text-3xl font-bold text-ink mb-2">
                    <c:out value="${pageTitle}"/>
                </h1>
                <p class="text-muted">
                    <c:out value="${pageSubtitle}"/>
                </p>
            </div>

            <!-- Token Error Message -->
            <c:if test="${not empty tokenError}">
                <div class="bg-red-50 border border-red-200 rounded-xl p-4 mb-6">
                    <div class="flex items-start gap-3">
                        <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-red-500 mt-0.5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                        </svg>
                        <div>
                            <p class="text-red-700 text-sm font-medium">
                                <c:out value="${expiredMessage}"/>
                            </p>
                            <div class="mt-3">
                                <a href="<c:url value='/request-new-password'/>" 
                                   class="inline-block bg-primary text-white px-4 py-2 rounded-md text-sm hover:bg-primaryLight transition-colors">
                                    <c:out value="${requestNewMessage}"/>
                                </a>
                            </div>
                        </div>
                    </div>
                </div>
            </c:if>

            <!-- Success Message -->
            <c:if test="${not empty success}">
                <div class="bg-green-50 border border-green-200 rounded-xl p-4 mb-6">
                    <div class="flex items-start gap-3">
                        <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-green-500 mt-0.5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
                        </svg>
                        <div>
                            <p class="text-green-700 text-sm font-medium">
                                <c:out value="${successMessage}"/>
                            </p>
                            <div class="mt-3">
                                <a href="<c:url value='/login'/>" 
                                   class="inline-block bg-green-600 text-white px-4 py-2 rounded-md text-sm hover:bg-green-700 transition-colors">
                                    <c:out value="${loginTitle}"/>
                                </a>
                            </div>
                        </div>
                    </div>
                </div>
            </c:if>

            <!-- Error Message -->
            <c:if test="${not empty error}">
                <div class="bg-red-50 border border-red-200 rounded-xl p-4 mb-6">
                    <div class="flex items-start gap-3">
                        <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-red-500 mt-0.5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                        </svg>
                        <p class="text-red-700 text-sm">
                            <c:out value="${errorMessage}"/>
                        </p>
                    </div>
                </div>
            </c:if>

            <!-- Form Card -->
            <c:if test="${empty tokenError and empty success}">
                <div class="bg-white shadow-lg rounded-xl border border-border overflow-hidden">
                    <div class="px-8 py-8">
                    <!-- Form -->
                        <c:url var="UrlBase" value="/reset-password"/>
                        <form:form modelAttribute="setNewPasswordForm" action="${UrlBase}" method="post" class="space-y-6" id="resetForm">
                        <form:hidden path="token" />
                        
                        <!-- Global form errors (like password mismatch) -->
                        <form:errors element="div" cssClass="bg-red-50 border border-red-200 rounded-xl p-4 mb-4">
                            <div class="flex items-start gap-3">
                                <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-red-500 mt-0.5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                                </svg>
                                <p class="text-red-700 text-sm">
                                    <form:errors />
                                </p>
                            </div>
                        </form:errors>
                        
                        <div>
                            <label for="password" class="block text-sm font-medium text-ink mb-2">
                                <c:out value="${passwordLabel}"/> <span class="text-red-500">*</span>
                            </label>
                            <div class="relative">
                                <form:input path="password" 
                                           id="password"
                                           type="password" 
                                           placeholder="${passwordPlaceholder}"
                                           class="w-full px-4 py-3 pr-12 border border-border rounded-xl focus:outline-none focus:border-primary focus:ring-4 focus:ring-primary/20 transition-colors"/>
                            </div>
                            <form:errors path="password" element="p" cssClass="mt-1 text-sm text-red-600"/>
                        </div>

                        <div>
                            <label for="confirmPassword" class="block text-sm font-medium text-ink mb-2">
                                <c:out value="${confirmLabel}"/> <span class="text-red-500">*</span>
                            </label>
                            <div class="relative">
                                <form:input path="confirmPassword"
                                            id="confirmPassword"
                                            type="password"
                                            placeholder="${confirmPlaceholder}"
                                            class="w-full px-4 py-3 pr-12 border border-border rounded-xl focus:outline-none focus:border-primary focus:ring-4 focus:ring-primary/20 transition-colors"/>
                            </div>
                            <form:errors path="confirmPassword" element="p" cssClass="mt-1 text-sm text-red-600"/>
                        </div>

                        <div class="flex flex-col space-y-3">
                            <button type="submit" 
                                    id="submitBtn"
                                    class="w-full bg-primary text-white py-3 px-6 rounded-xl font-medium hover:bg-primaryLight focus:outline-none focus:ring-4 focus:ring-primary/20 transition-colors disabled:opacity-50 disabled:cursor-not-allowed">
                                <c:out value="${submitButton}"/>
                            </button>
                            
                            <a href="<c:url value='/login'/>" 
                               class="w-full text-center py-3 px-6 rounded-xl font-medium border border-border bg-white text-ink hover:bg-soft focus:outline-none focus:ring-4 focus:ring-border/20 transition-colors">
                                <c:out value="${backButton}"/>
                            </a>
                        </div>
                    </form:form>
                </div>
            </div>
            </c:if>
        </div>
    </div>
</body>
</html>
