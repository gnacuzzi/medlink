<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
    <%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
        <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
            <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
                <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

                    <spring:message code="profile.title" var="i18nProfileTitle" text="Mi Perfil" />
                    <spring:message code="profile.subtitle" var="i18nProfileSubtitle"
                        text="Información personal y profesional" />
                    <spring:message code="profile.actions.edit" var="i18nEditProfile" text="Editar" />

                    <c:url value="/profile/edit-office-info" var="editOfficeUrl" />
                    <c:url value="/profile/edit-medic-personal" var="editMedicPersonalUrl" />

                    <paw:appLayout pageTitle="${i18nProfileTitle}" pageSubtitle="${i18nProfileSubtitle}"
                        activeNav="profile" backHref="${backUrl}"
                        avatarText="${fn:substring(medic.firstName,0,1)}${fn:substring(medic.lastName,0,1)}">

                        <div class="w-full max-w-5xl mx-auto space-y-6">

                            <c:if test="${not empty successMessageCode}">
                                <div class="bg-green-50 border border-green-200 rounded-lg p-4">
                                    <div class="flex">
                                        <svg class="h-5 w-5 text-green-400" fill="currentColor" viewBox="0 0 20 20">
                                            <path fill-rule="evenodd"
                                                d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z"
                                                clip-rule="evenodd" />
                                        </svg>
                                        <div class="ml-3">
                                            <p class="text-sm font-medium text-green-800">
                                                <spring:message code="${successMessageCode}"
                                                    text="Profile updated successfully" />
                                            </p>
                                        </div>
                                    </div>
                                </div>
                            </c:if>

                            <c:if test="${not empty error}">
                                <div class="bg-red-50 border border-red-200 rounded-lg p-4">
                                    <div class="flex">
                                        <svg class="h-5 w-5 text-red-400" fill="currentColor" viewBox="0 0 20 20">
                                            <path fill-rule="evenodd"
                                                d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z"
                                                clip-rule="evenodd" />
                                        </svg>
                                        <div class="ml-3">
                                            <p class="text-sm font-medium text-red-800">
                                                ${error}
                                            </p>
                                        </div>
                                    </div>
                                </div>
                            </c:if>

                            <paw:medicInfo name="${medic.firstName} ${medic.lastName}" phone="${medic.mobile}"
                                email="${medic.email}" specialty="${medic.specialty}"
                                licensenumber="${medic.licenseNumber}" locale="${medic.user.locale}"
                                editHref="${editMedicPersonalUrl}" editText="${i18nEditProfile}" />

                            <paw:officeInfo address="${medic.address}" city="${medic.city}"
                                postalCode="${medic.postalCode}" country="${medic.country}" editHref="${editOfficeUrl}"
                                editText="${i18nEditProfile}" />

                            <paw:appointmentInfo appointmentDuration="${medic.appointmentDuration}"
                                editHref="${pageContext.request.contextPath}/profile/edit-appointment-duration"
                                editText="${i18nEditProfile}" />

                        </div>
                    </paw:appLayout>