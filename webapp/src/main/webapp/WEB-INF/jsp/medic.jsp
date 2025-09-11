<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<spring:message code="medic.details" var="i18nMedicDetails"/>
<spring:message code="medic.idnumber" var="i18nMedicIdNumber"/>

<c:url value="/medics" var="backUrl"/>

<paw:appLayout
        pageTitle="${i18nMedicDetails}"
        pageSubtitle="${i18nMedicIdNumber} ${medic.idNumber}"
        activeNav="medics"
        backHref="${backUrl}"
        avatarText="${fn:substring(medic.firstName,0,1)}${fn:substring(medic.lastName,0,1)}">

  <div class="w-full max-w-5xl mx-auto space-y-6">

    <paw:medicInfo
            name="${medic.firstName} ${medic.lastName}"
            phone="${medic.mobile}"
            email="${medic.email}"
            specialty="${medic.specialty}"
            licensenumber="${medic.licenseNumber}"
            />
  </div>
</paw:appLayout>
