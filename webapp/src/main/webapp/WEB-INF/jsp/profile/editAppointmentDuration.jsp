<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<spring:message code="appointmentduration.edit.title" var="i18nTitle"/>
<spring:message code="appointmentduration.edit.subtitle" var="i18nSubtitle"/>
<spring:message code="appointmentduration.edit.section.duration" var="i18nSectionDuration"/>
<spring:message code="appointmentduration.edit.duration" var="i18nDuration"/>
<spring:message code="appointmentduration.edit.duration.placeholder" var="i18nDurationPlaceholder"/>
<spring:message code="appointmentduration.edit.submit" var="i18nSubmit"/>
<spring:message code="appointmentduration.edit.cancel" var="i18nCancel"/>

<c:url value="/profile" var="backUrl"/>

<paw:appLayout 
        pageTitle="${i18nTitle}" 
        pageSubtitle="${i18nSubtitle}"
        activeNav="profile"
        backHref="${backUrl}">

    <div class="w-full max-w-2xl mx-auto">
        <paw:sectionCard title="${i18nSectionDuration}">
            <form:form action="${pageContext.request.contextPath}/profile/edit-appointment-duration" 
                       method="post" 
                       modelAttribute="appointmentDurationForm"
                       cssClass="space-y-6">
                
                <div class="space-y-4">
                    <!-- Appointment Duration Field -->
                    <div>
                        <label for="appointmentDuration" class="block text-sm font-medium text-ink mb-2">
                            <c:out value="${i18nDuration}"/>
                        </label>
                        <form:input path="appointmentDuration" 
                                   id="appointmentDuration"
                                   type="time"
                                   placeholder="${i18nDurationPlaceholder}"
                                   cssClass="w-full px-3 py-2 border border-border rounded-lg focus:outline-none focus:ring-4 focus:ring-primary/20 focus:border-primary"/>
                        <form:errors path="appointmentDuration" cssClass="block text-red-600 text-sm mt-1"/>
                    </div>
                </div>

                <div class="flex gap-3 pt-4">
                    <button type="submit" 
                            class="flex-1 bg-primary text-white px-4 py-2 rounded-lg hover:bg-primary/90 transition-colors font-medium">
                        <c:out value="${i18nSubmit}"/>
                    </button>
                    <a href="<c:url value='/profile'/>" 
                       class="flex-1 text-center border border-border text-ink px-4 py-2 rounded-lg hover:bg-chip transition-colors font-medium">
                        <c:out value="${i18nCancel}"/>
                    </a>
                </div>
            </form:form>
        </paw:sectionCard>
    </div>
</paw:appLayout>
