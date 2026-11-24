<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
    <%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
        <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
            <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
                <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
                <%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

                    <spring:message code="profile.title" var="i18nProfileTitle" />
                    <spring:message code="profile.subtitle" var="i18nProfileSubtitle" />
                    <spring:message code="profile.actions.edit" var="i18nEditProfile" />

                    <c:url value="/profile/edit-patient-profile" var="editProfileUrl" />

                    <sec:authorize access="hasRole('PATIENT')" var="isPatientRole"/>
                    <paw:appLayout pageTitle="${i18nProfileTitle}" pageSubtitle="${i18nProfileSubtitle}"
                        activeNav="profile" isPatient="${isPatientRole}"
                        avatarText="${fn:substring(patient.firstName,0,1)}${fn:substring(patient.lastName,0,1)}">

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
                                                <c:out value="${error}" />
                                            </p>
                                        </div>
                                    </div>
                                </div>
                            </c:if>

                            <paw:patientInfo name="${patient.firstName} ${patient.lastName}" age="${patient.age}"
                                phone="${patient.mobile}" email="${patient.email}"
                                coveragename="${patient.coverageName}" coverageplan="${patient.coveragePlan}"
                                locale="${patient.user.locale}" editHref="${editProfileUrl}"
                                editText="${i18nEditProfile}" />

                        </div>
                    </paw:appLayout>