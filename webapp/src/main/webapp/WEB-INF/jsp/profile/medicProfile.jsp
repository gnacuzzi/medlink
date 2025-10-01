<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<spring:message code="profile.title" var="i18nProfileTitle" text="Mi Perfil"/>
<spring:message code="profile.subtitle" var="i18nProfileSubtitle" text="Información personal y profesional"/>
<spring:message code="profile.actions.edit" var="i18nEditProfile" text="Editar"/>

<c:url value="/profile/edit-office-info" var="editOfficeUrl"/>

<paw:appLayout
        pageTitle="${i18nProfileTitle}"
        pageSubtitle="${i18nProfileSubtitle}"
        activeNav="profile"
        backHref="${backUrl}"
        avatarText="${fn:substring(medic.firstName,0,1)}${fn:substring(medic.lastName,0,1)}">

  <div class="w-full max-w-5xl mx-auto space-y-6">

    <paw:medicInfo
            name="${medic.firstName} ${medic.lastName}"
            phone="${medic.mobile}"
            email="${medic.email}"
            specialty="${medic.specialty}"
            licensenumber="${medic.licenseNumber}"
            editHref="/profile/edit-medic-personal"
            editText="${i18nEditProfile}"
            />

    <paw:officeInfo
            address="${medic.address}"
            city="${medic.city}"
            postalCode="${medic.postalCode}"
            country="${medic.country}"
            editHref="${editOfficeUrl}"
            editText="${i18nEditProfile}"
            />

    <paw:appointmentInfo
            appointmentDuration="${medic.appointmentDuration}"
            editHref="${pageContext.request.contextPath}/profile/edit-appointment-duration"
            editText="${i18nEditProfile}"
            />

  </div>
</paw:appLayout>
