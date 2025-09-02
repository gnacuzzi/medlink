<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<spring:message code="request.title" var="i18nTitle"/>
<spring:message code="request.subtitle" var="i18nSubtitle"/>
<spring:message code="select.placeholder" var="i18nSelect"/>

<spring:message code="request.study.section" var="i18nStudyDetails"/>
<spring:message code="request.physician.name" var="i18nPhysicianName"/>

<spring:message code="request.study.type" var="i18nStudyType"/>
<spring:message code="request.study.indication" var="i18nIndication"/>
<spring:message code="request.study.indication.help" var="i18nIndicationHelp"/>

<spring:message code="request.attachments.section" var="i18nAttachments"/>
<spring:message code="request.prescription.supported" var="i18nSupported"/>
<spring:message code="request.upload.browse" var="i18nBrowse"/>
<spring:message code="request.upload.none" var="i18nNone"/>
<spring:message code="request.upload.count" var="i18nCount"/>

<spring:message code="patientForm.actions.save" var="i18nSave"/>
<spring:message code="patientForm.actions.cancel" var="i18nCancel"/>

<c:url value="/patients/${patient.id}" var="backUrl"/>
<%--esta mal la ruta--%>
<c:url value="/exams/create/${patient.id}" var="postUrl"/>

<paw:appLayout pageTitle="${i18nTitle}" pageSubtitle="${i18nSubtitle}" activeNav="patients"
               backHref="${backUrl}">
  <form:form modelAttribute="examForm" action="${postUrl}" method="post" enctype="multipart/form-data"
                cssClass="w-full max-w-5xl mx-auto space-y-8">

     <form:hidden path="patientId"/>

     <paw:sectionCard title="${i18nStudyDetails}">
       <div class="space-y-6">
         <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
           <paw:formField label="${i18nPhysicianName}" forId="medicId">
             <form:select path="medicId" id="medicId"
                          cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm">
               <form:option value="" label="${i18nSelect}"/>
               <c:forEach items="${medics}" var="m">
                 <form:option value="${m.id}" label="${m.firstName} ${m.lastName}"/>
               </c:forEach>
             </form:select>
             <form:errors path="medicId" element="p" cssClass="text-xs text-red-600 mt-1"/>
           </paw:formField>

           <paw:formField label="${i18nStudyType}" forId="type">
             <form:input path="type" id="type"
                         cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
             <form:errors path="type" element="p" cssClass="text-xs text-red-600 mt-1"/>
           </paw:formField>
         </div>

         <paw:formField label="${i18nIndication}" forId="description">
           <form:textarea path="description" id="description" rows="4"
                          cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
           <p class="text-xs text-muted mt-1">${i18nIndicationHelp}</p>
           <form:errors path="description" element="p" cssClass="text-xs text-red-600 mt-1"/>
         </paw:formField>
       </div>
     </paw:sectionCard>

         <div class="space-y-3">
           <input id="orderFiles" name="orderFiles" type="file" multiple
                  class="block w-full text-sm text-muted file:mr-3 file:rounded-lg file:border file:border-border file:bg-soft file:px-4 file:py-2.5 file:text-sm file:font-semibold hover:file:bg-chip"/>
           <p class="text-xs text-muted">${i18nSupported}</p>
           <form:errors path="orderFiles" element="p" cssClass="text-xs text-red-600 mt-1"/>
         </div>

     <div class="flex items-center justify-end gap-3">
       <a href="${backUrl}" class="px-4 py-2 rounded-xl border border-border bg-white hover:bg-soft text-sm">
           ${i18nCancel}
       </a>
       <button type="submit" class="px-4 py-2 rounded-xl bg-primary text-white text-sm hover:bg-primaryLight">
           ${i18nSave}
       </button>
     </div>
    </form:form>
</paw:appLayout>