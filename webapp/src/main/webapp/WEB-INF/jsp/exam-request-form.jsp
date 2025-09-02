<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>

<spring:message code="request.title" var="i18nTitle"/>
<spring:message code="request.subtitle" var="i18nSubtitle"/>
<spring:message code="select.placeholder" var="i18nSelect"/>

<spring:message code="request.patient.name" var="i18nPatientName"/>
<spring:message code="request.physician.name" var="i18nPhysicianName"/>

<spring:message code="request.study.type" var="i18nStudyType"/>
<spring:message code="request.study.indication" var="i18nIndication"/>
<spring:message code="request.study.indication.help" var="i18nIndicationHelp"/>

<spring:message code="request.attachments.section" var="i18nAttachments"/>
<spring:message code="request.prescription.supported" var="i18nSupported"/>
<spring:message code="request.upload.browse" var="i18nBrowse"/>
<spring:message code="request.upload.none" var="i18nNone"/>
<spring:message code="request.upload.count" var="i18nCount"/>

<spring:message code="request.actions.submit" var="i18nSubmit"/>

<paw:appLayout pageTitle="${i18nTitle}" pageSubtitle="${i18nSubtitle}" activeNav="">
   <form method="post"
         action="${pageContext.request.contextPath}/exams/create/${param.patientId}"
         enctype="multipart/form-data"
         class="space-y-6 bg-white rounded-2xl p-6 shadow w-full max-w-3xl">

     <div class="space-y-2">
       <label class="block text-sm font-medium">${i18nPatientName}</label>
       <c:choose>
         <c:when test="${not empty patients}">
           <div class="relative">
             <select name="patientId"
                     class="w-full border rounded-lg p-2 pr-10 appearance-none"
                     required>
               <option value="" disabled selected>${i18nSelect}</option>
               <c:forEach var="p" items="${patients}">
                 <option value="${p.id}">${p.firstName} ${p.lastName} — ${p.email}</option>
               </c:forEach>
             </select>
             <svg xmlns="http://www.w3.org/2000/svg"
                  class="pointer-events-none absolute right-4 top-1/2 -translate-y-1/2 h-4 w-4 text-muted"
                  viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
               <path stroke-linecap="round" stroke-linejoin="round" d="M6 9l6 6 6-6"/>
             </svg>
           </div>
         </c:when>
         <c:otherwise>
           <input type="text" name="patientId" class="w-full border rounded-lg p-2"
                  placeholder="${i18nSelect}" required/>
         </c:otherwise>
       </c:choose>
     </div>

     <div class="space-y-2">
       <label class="block text-sm font-medium">${i18nPhysicianName}</label>
       <input type="text" name="medicId" class="w-full border rounded-lg p-2"
              placeholder="UUID" required/>
     </div>

     <div class="space-y-2">
       <label class="block text-sm font-medium">${i18nStudyType}</label>
       <input type="text" name="type" class="w-full border rounded-lg p-2" required/>
     </div>

     <div class="space-y-1">
       <label class="block text-sm font-medium">${i18nIndication}</label>
       <textarea name="description" rows="4" class="w-full border rounded-lg p-2" required></textarea>
       <p class="text-xs text-muted">${i18nIndicationHelp}</p>
     </div>

     <paw:uploadDropzonePrescription
                 inputName="resultFiles"
                 accept=".pdf,.jpg,.jpeg,.png,.dcm,.zip"
                 max="10MB" />

     <div class="pt-2">
       <button type="submit" class="px-4 py-2 rounded-xl bg-primary text-white">${i18nSubmit}</button>
     </div>
   </form>

</paw:appLayout>