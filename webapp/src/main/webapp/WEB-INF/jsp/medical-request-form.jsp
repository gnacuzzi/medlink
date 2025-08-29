<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>

<spring:message code="request.title" var="title"/>
<spring:message code="request.subtitle" var="subtitle"/>
<spring:message code="request.actions.submit" var="i18nSubmit"/>
<spring:message code="request.actions.cancel" var="i18nCancel"/>

<spring:message code="request.patient.section" var="patientSection"/>
<spring:message code="request.study.section" var="studySection"/>
<spring:message code="request.physician.section" var="physicianSection"/>
<spring:message code="request.attachments.section" var="attachmentsSection"/>

<spring:message code="request.patient.name" var="patientName"/>
<spring:message code="request.patient.id" var="patientId"/>
<spring:message code="request.patient.dob" var="patientDob"/>
<spring:message code="request.patient.gender" var="patientGender"/>
<spring:message code="request.patient.phone" var="patientPhone"/>
<spring:message code="request.patient.email" var="patientEmail"/>

<spring:message code="request.study.type" var="studyType"/>
<spring:message code="request.study.bodypart" var="studyBodyPart"/>
<spring:message code="request.study.urgency" var="studyUrgency"/>
<spring:message code="request.study.preferreddate" var="studyPreferredDate"/>
<spring:message code="request.study.indication" var="studyIndication"/>
<spring:message code="request.study.indication.help" var="studyIndicationHelp"/>
<spring:message code="request.study.history" var="studyHistory"/>

<spring:message code="request.physician.name" var="physicianName"/>
<spring:message code="request.physician.email" var="physicianEmail"/>
<spring:message code="request.physician.license" var="physicianLicense"/>
<spring:message code="request.physician.npi" var="physicianNpi"/>
<spring:message code="request.physician.specialty" var="physicianSpecialty"/>
<spring:message code="request.physician.department" var="physicianDepartment"/>
<spring:message code="request.physician.phone" var="physicianPhone"/>
<spring:message code="request.physician.fax" var="physicianFax"/>

<spring:message code="select.placeholder" var="selectPlaceholder"/>

<c:url value="/" var="postUrl"/> <!-- ajustá la ruta a tu controller -->

<paw:appLayout
        pageTitle="${title}"
        pageSubtitle="${subtitle}"
        activeNav="studies"
        backHref="${pageContext.request.contextPath}/patients"
        metaRight=""
>
    <form action="${postUrl}" method="post" enctype="multipart/form-data" class="w-full max-w-5xl mx-auto space-y-6">

        <paw:sectionCard title="${patientSection}">
            <paw:formRow cols="2">
                <paw:formField label="${patientName}" forId="patientName">
                    <input id="patientName" name="patientName" type="text" class="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                </paw:formField>

                <paw:formField label="${patientId}" forId="patientId">
                    <input id="patientId" name="patientId" type="text" class="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                </paw:formField>

                <paw:formField label="${patientDob}" forId="dob">
                    <input id="dob" name="dob" type="date" class="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                </paw:formField>

                <paw:formField label="${patientGender}" forId="gender">
                    <select id="gender" name="gender" class="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm">
                        <option value="">${selectPlaceholder}</option>
                        <option>Female</option><option>Male</option><option>Other</option>
                    </select>
                </paw:formField>

                <paw:formField label="${patientPhone}" forId="phone">
                    <input id="phone" name="phone" type="tel" class="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                </paw:formField>

                <paw:formField label="${patientEmail}" forId="email">
                    <input id="email" name="email" type="email" class="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                </paw:formField>
            </paw:formRow>
        </paw:sectionCard>

        <paw:sectionCard title="${studySection}">
            <paw:formRow cols="2">
                <paw:formField label="${studyType}" forId="studyType">
                    <select id="studyType" name="studyType" class="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm">
                        <option value="">${selectPlaceholder}</option>
                        <option>MRI</option><option>CT</option><option>X-Ray</option><option>Ultrasound</option>
                    </select>
                </paw:formField>

                <paw:formField label="${studyBodyPart}" forId="bodyPart">
                    <input id="bodyPart" name="bodyPart" type="text" class="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"
                           placeholder="e.g., Brain, Chest, Abdomen"/>
                </paw:formField>

                <paw:formField label="${studyUrgency}" forId="urgency">
                    <select id="urgency" name="urgency" class="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm">
                        <option value="">${selectPlaceholder}</option>
                        <option>Routine</option><option>Priority</option><option>Urgent</option>
                    </select>
                </paw:formField>

                <paw:formField label="${studyPreferredDate}" forId="preferredDate">
                    <input id="preferredDate" name="preferredDate" type="date" class="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                </paw:formField>
            </paw:formRow>

            <paw:formField label="${studyIndication}" forId="indication"
                           help="${studyIndicationHelp}">
        <textarea id="indication" name="indication" rows="3"
                  class="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"></textarea>
            </paw:formField>

            <paw:formField label="${studyHistory}" forId="history">
        <textarea id="history" name="history" rows="3"
                  class="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"></textarea>
            </paw:formField>
        </paw:sectionCard>

        <paw:sectionCard title="${physicianSection}">
            <paw:formRow cols="2">
                <paw:formField label="${physicianName}" forId="docName">
                    <input id="docName" name="docName" type="text" class="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                </paw:formField>

                <paw:formField label="${physicianEmail}" forId="docEmail">
                    <input id="docEmail" name="docEmail" type="email" class="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                </paw:formField>

                <paw:formField label="${physicianLicense}" forId="license">
                    <input id="license" name="license" type="text" class="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                </paw:formField>

                <paw:formField label="${physicianNpi}" forId="npi">
                    <input id="npi" name="npi" type="text" class="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                </paw:formField>

                <paw:formField label="${physicianSpecialty}" forId="specialty">
                    <input id="specialty" name="specialty" type="text" class="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"
                           placeholder="e.g., Cardiology, Neurology"/>
                </paw:formField>

                <paw:formField label="${physicianDepartment}" forId="department">
                    <input id="department" name="department" type="text" class="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                </paw:formField>

                <paw:formField label="${physicianPhone}" forId="docPhone">
                    <input id="docPhone" name="docPhone" type="tel" class="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                </paw:formField>

                <paw:formField label="${physicianFax}" forId="docFax">
                    <input id="docFax" name="docFax" type="text" class="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                </paw:formField>
            </paw:formRow>
        </paw:sectionCard>

        <paw:sectionCard title="${attachmentsSection}">
            <paw:uploadDropzonePrescription inputName="prescriptionFile"/>
        </paw:sectionCard>

        <div class="flex items-center justify-end gap-3">
            <a href="${pageContext.request.contextPath}/patients"
               class="px-4 py-2 rounded-xl border border-border bg-white hover:bg-soft text-sm">
                    ${i18nCancel}
            </a>
            <button type="submit" class="px-4 py-2 rounded-xl bg-primary text-white text-sm hover:bg-primaryLight">
                    ${i18nSubmit}
            </button>
        </div>
    </form>
</paw:appLayout>

<%--
<h1>Nueva Solicitud Médica</h1>
    
<c:if test="${not empty error}">
    <p style="color: red;"><strong>Error:</strong> ${error}</p>
</c:if>

<c:if test="${not empty success}">
    <p style="color: green;"><strong>Éxito:</strong> ${success}</p>
    <c:if test="${not empty medicId and not empty patientId}">
        <p><small>Médico ID: ${medicId}, Paciente ID: ${patientId}</small></p>
    </c:if>
</c:if>

<c:url value="/medical-request/new" var="postPath"/>
<form:form modelAttribute="medicalRequestForm" action="${postPath}" method="post">
    
    <h2>Información del Médico</h2>
        <div>
            <form:label path="medicEmail">Mail: </form:label>
            <form:input type="text" path="medicEmail"/>
            <form:errors path="medicEmail" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="medicLicenseNumber">Número de licencia: </form:label>
            <form:input type="text" path="medicLicenseNumber"/>
            <form:errors path="medicLicenseNumber" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="medicSpecialty">Especialidad: </form:label>
            <form:input type="text" path="medicSpecialty"/>
            <form:errors path="medicSpecialty" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="medicIdNumber">DNI: </form:label>
            <form:input type="text" path="medicIdNumber"/>
            <form:errors path="medicIdNumber" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="medicFirstName">Nombre: </form:label>
            <form:input type="text" path="medicFirstName"/>
            <form:errors path="medicFirstName" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="medicLastName">Apellido: </form:label>
            <form:input type="text" path="medicLastName"/>
            <form:errors path="medicLastName" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="medicMobile">Celular: </form:label>
            <form:input type="text" path="medicMobile"/>
            <form:errors path="medicMobile" cssClass="formError" element="p"/>
        </div>

        <h2>Información del Paciente</h2>
        <div>
            <form:label path="patientIdNumber">DNI: </form:label>
            <form:input type="text" path="patientIdNumber"/>
            <form:errors path="patientIdNumber" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="patientFirstName">Nombre: </form:label>
            <form:input type="text" path="patientFirstName"/>
            <form:errors path="patientFirstName" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="patientLastName">Apellido: </form:label>
            <form:input type="text" path="patientLastName"/>
            <form:errors path="patientLastName" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="patientEmail">Mail: </form:label>
            <form:input type="text" path="patientEmail"/>
            <form:errors path="patientEmail" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="patientMobile">Celular: </form:label>
            <form:input type="text" path="patientMobile"/>
            <form:errors path="patientMobile" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="patientCoverageName">Covertura: </form:label>
            <form:input type="text" path="patientCoverageName"/>
            <form:errors path="patientCoverageName" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="patientCoveragePlan">Plan: </form:label>
            <form:input type="text" path="patientCoveragePlan"/>
            <form:errors path="patientCoveragePlan" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="patientAffiliateNumber">Número de afiliado: </form:label>
            <form:input type="text" path="patientAffiliateNumber"/>
            <form:errors path="patientAffiliateNumber" cssClass="formError" element="p"/>
        </div>
    
    <hr>
    <p>
        <button type="submit">Procesar Solicitud Médica</button>
        <a href="/">Cancelar</a>
    </p>
</form:form>
--%>