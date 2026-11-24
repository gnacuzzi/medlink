<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<spring:message code="exam.addComment.title" var="i18nTitle"/>
<spring:message code="exam.addComment.description" var="i18nSubtitle"/>
<spring:message code="exam.comment.label" var="i18nCommentLabel"/>
<spring:message code="exam.comment.placeholder" var="i18nCommentPlaceholder"/>
<spring:message code="exam.studyInformation" var="i18nStudyInformation"/>
<spring:message code="patientForm.actions.send" var="i18nSend"/>
<spring:message code="patientForm.actions.cancel" var="i18nCancel"/>

<c:set var="patientName" value="${exam.patient.firstName} ${exam.patient.lastName}"/>
<c:url value="/exams/${exam.id}" var="backUrl"/>

<paw:appLayout pageTitle="${i18nTitle}" pageSubtitle="${i18nSubtitle}" activeNav="patients"
               backHref="${backUrl}">

  <form:form modelAttribute="examCommentForm" method="post"
             cssClass="w-full max-w-5xl mx-auto space-y-8">

    <form:hidden path="examId"/>

    <paw:sectionCard title="${i18nStudyInformation}">
      <div class="grid grid-cols-2 gap-4 text-sm">
        <div>
          <span class="text-muted">Patient:</span>
          <span class="text-ink ml-2">${patientName}</span>
        </div>
        <div>
          <span class="text-muted">Type:</span>
          <span class="text-ink ml-2">${exam.type}</span>
        </div>
        <c:if test="${not empty exam.description}">
          <div class="col-span-2">
            <span class="text-muted">Description:</span>
            <span class="text-ink ml-2">${exam.description}</span>
          </div>
        </c:if>
      </div>
    </paw:sectionCard>

    <paw:sectionCard title="${i18nCommentLabel}">
      <div class="space-y-6">
          <form:textarea path="comment" id="comment" rows="6"
                         placeholder="${i18nCommentPlaceholder}"
                         cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm resize-vertical"/>
          <form:errors path="comment" element="p" cssClass="text-xs text-red-600 mt-1"/>
      </div>
    </paw:sectionCard>

    <div class="flex items-center justify-end gap-3">
      <a href="${backUrl}" class="px-4 py-2 rounded-xl border border-border bg-white hover:bg-soft text-sm">
        ${i18nCancel}
      </a>
      <button type="submit" class="px-4 py-2 rounded-xl bg-primary text-white text-sm hover:bg-primaryLight">
        ${i18nSend}
      </button>
    </div>
  </form:form>
</paw:appLayout>