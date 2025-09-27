<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<spring:message code="passwordreset.request.title" var="pageTitle" />
<spring:message code="passwordreset.request.subtitle" var="pageSubtitle" />
<spring:message code="passwordreset.request.email" var="emailLabel" />
<spring:message code="passwordreset.request.email.placeholder" var="emailPlaceholder" />
<spring:message code="passwordreset.request.submit" var="submitButton" />
<spring:message code="passwordreset.request.back" var="backButton" />
<spring:message code="passwordreset.request.instructions" var="instructions" />
<spring:message code="passwordreset.request.success" var="successMessage" />
<spring:message code="passwordreset.request.error" var="errorMessage" />

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${pageTitle}"/> - PAW</title>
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

            <!-- Success Message -->
            <c:if test="${not empty success}">
                <div class="bg-green-50 border border-green-200 rounded-xl p-4 mb-6">
                    <div class="flex items-start gap-3">
                        <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-green-500 mt-0.5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
                        </svg>
                        <p class="text-green-700 text-sm">
                            <c:out value="${successMessage}"/>
                        </p>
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
            <div class="bg-white shadow-lg rounded-xl border border-border overflow-hidden">
                <div class="px-8 py-8">
                    <!-- Instructions -->
                    <div class="mb-6 p-4 bg-blue-50 border border-blue-200 rounded-lg">
                        <p class="text-blue-800 text-sm">
                            <c:out value="${instructions}"/>
                        </p>
                    </div>

                    <!-- Form -->
                    <form:form modelAttribute="requestNewPasswordForm" method="post" class="space-y-6">
                        <div>
                            <label for="email" class="block text-sm font-medium text-ink mb-2">
                                <c:out value="${emailLabel}"/> <span class="text-red-500">*</span>
                            </label>
                            <form:input path="email" 
                                       id="email"
                                       type="email" 
                                       placeholder="${emailPlaceholder}"
                                       class="w-full px-4 py-3 border border-border rounded-xl focus:outline-none focus:border-primary focus:ring-4 focus:ring-primary/20 transition-colors" 
                                       required="true" />
                            <form:errors path="email" element="p" cssClass="mt-1 text-sm text-red-600"/>
                        </div>

                        <div class="flex flex-col space-y-3">
                            <button type="submit" 
                                    class="w-full bg-primary text-white py-3 px-6 rounded-xl font-medium hover:bg-primaryLight focus:outline-none focus:ring-4 focus:ring-primary/20 transition-colors">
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

            <!-- Footer -->
            <div class="text-center text-xs text-muted">
                <p>¿Recordaste tu contraseña? <a href="<c:url value='/login'/>" class="text-primary hover:text-primaryLight">Iniciar sesión</a></p>
            </div>
        </div>
    </div>
</body>
</html>
