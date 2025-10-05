<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

<%@ attribute name="isPatient" required="true" type="java.lang.Boolean" %>
<%@ attribute name="showAll" required="true" type="java.lang.Boolean" %>
<%@ attribute name="specialty" required="false" %>
<%@ attribute name="licenseNumber" required="false" %>
<%@ attribute name="affiliateNumber" required="false" %>
<%@ attribute name="idNumber" required="false" %>
<%@ attribute name="coverageName" required="false" %>

<spring:message code="appointment.filter.show.all" var="showAllLabel" />
<spring:message code="appointment.filter.show.mine" var="showMineLabel" />
<spring:message code="appointment.filter.specialty" var="specialtyLabel" />
<spring:message code="appointment.filter.license" var="licenseLabel" />
<spring:message code="appointment.filter.affiliate" var="affiliateLabel" />
<spring:message code="appointment.filter.id.number" var="idNumberLabel" />
<spring:message code="appointment.filter.coverage" var="coverageLabel" />
<spring:message code="appointment.filter.clear" var="clearLabel" />
<spring:message code="appointment.filter.apply" var="applyLabel" />

<div class="bg-white rounded-xl border border-border shadow-sm p-6 mb-6">
    <form method="get" action="${pageContext.request.contextPath}/appointments/create" class="space-y-4" onsubmit="return cleanEmptyParams(this);">
        
        <!-- Show All Toggle -->
        <div class="flex items-center gap-4">
            <div class="inline-flex rounded-lg border border-border bg-soft p-1">
                <c:url value="/appointments/create" var="showMineUrl">
                    <c:param name="showAll" value="false" />
                    <c:if test="${isPatient}">
                        <c:if test="${not empty specialty and fn:trim(specialty) ne ''}">
                            <c:param name="specialty" value="${specialty}" />
                        </c:if>
                        <c:if test="${not empty licenseNumber and fn:trim(licenseNumber) ne ''}">
                            <c:param name="licenseNumber" value="${licenseNumber}" />
                        </c:if>
                    </c:if>
                    <c:if test="${not isPatient}">
                        <c:if test="${not empty affiliateNumber and fn:trim(affiliateNumber) ne ''}">
                            <c:param name="affiliateNumber" value="${affiliateNumber}" />
                        </c:if>
                        <c:if test="${not empty idNumber and fn:trim(idNumber) ne ''}">
                            <c:param name="idNumber" value="${idNumber}" />
                        </c:if>
                        <c:if test="${not empty coverageName and fn:trim(coverageName) ne ''}">
                            <c:param name="coverageName" value="${coverageName}" />
                        </c:if>
                    </c:if>
                </c:url>
                <c:url value="/appointments/create" var="showAllUrl">
                    <c:param name="showAll" value="true" />
                    <c:if test="${isPatient}">
                        <c:if test="${not empty specialty and fn:trim(specialty) ne ''}">
                            <c:param name="specialty" value="${specialty}" />
                        </c:if>
                        <c:if test="${not empty licenseNumber and fn:trim(licenseNumber) ne ''}">
                            <c:param name="licenseNumber" value="${licenseNumber}" />
                        </c:if>
                    </c:if>
                    <c:if test="${not isPatient}">
                        <c:if test="${not empty affiliateNumber and fn:trim(affiliateNumber) ne ''}">
                            <c:param name="affiliateNumber" value="${affiliateNumber}" />
                        </c:if>
                        <c:if test="${not empty idNumber and fn:trim(idNumber) ne ''}">
                            <c:param name="idNumber" value="${idNumber}" />
                        </c:if>
                        <c:if test="${not empty coverageName and fn:trim(coverageName) ne ''}">
                            <c:param name="coverageName" value="${coverageName}" />
                        </c:if>
                    </c:if>
                </c:url>
                
                <a href="${showMineUrl}" 
                   class="px-4 py-2 text-sm font-medium rounded-md transition-colors
                          ${!showAll ? 'bg-primary text-white' : 'text-muted hover:text-ink hover:bg-white'}">
                    ${showMineLabel}
                </a>
                <a href="${showAllUrl}"
                   class="px-4 py-2 text-sm font-medium rounded-md transition-colors
                          ${showAll ? 'bg-primary text-white' : 'text-muted hover:text-ink hover:bg-white'}">
                    ${showAllLabel}
                </a>
            </div>
        </div>

        <!-- Filters based on user type -->
        <c:choose>
            <c:when test="${isPatient}">
                <!-- Patient filters for selecting medics -->
                <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <div>
                        <label for="specialty" class="block text-sm font-medium text-ink mb-2">${specialtyLabel}</label>
                        <input type="text" id="specialty" name="specialty" value="<c:out value='${specialty}'/>"
                               class="w-full bg-soft border border-border rounded-lg px-3 py-2 text-sm
                                      placeholder:text-muted focus:outline-none focus:border-primary focus:ring-4 focus:ring-primary/20"
                               placeholder="Ej: Cardiología" />
                    </div>
                    <div>
                        <label for="licenseNumber" class="block text-sm font-medium text-ink mb-2">${licenseLabel}</label>
                        <input type="text" id="licenseNumber" name="licenseNumber" value="<c:out value='${licenseNumber}'/>"
                               class="w-full bg-soft border border-border rounded-lg px-3 py-2 text-sm
                                      placeholder:text-muted focus:outline-none focus:border-primary focus:ring-4 focus:ring-primary/20"
                               placeholder="Ej: 12345" />
                    </div>
                </div>
            </c:when>
            <c:otherwise>
                <!-- Medic filters for selecting patients -->
                <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
                    <div>
                        <label for="affiliateNumber" class="block text-sm font-medium text-ink mb-2">${affiliateLabel}</label>
                        <input type="text" id="affiliateNumber" name="affiliateNumber" value="<c:out value='${affiliateNumber}'/>"
                               class="w-full bg-soft border border-border rounded-lg px-3 py-2 text-sm
                                      placeholder:text-muted focus:outline-none focus:border-primary focus:ring-4 focus:ring-primary/20"
                               placeholder="Ej: 123456789" />
                    </div>
                    <div>
                        <label for="idNumber" class="block text-sm font-medium text-ink mb-2">${idNumberLabel}</label>
                        <input type="text" id="idNumber" name="idNumber" value="<c:out value='${idNumber}'/>"
                               class="w-full bg-soft border border-border rounded-lg px-3 py-2 text-sm
                                      placeholder:text-muted focus:outline-none focus:border-primary focus:ring-4 focus:ring-primary/20"
                               placeholder="Ej: 12345678" />
                    </div>
                    <div>
                        <label for="coverageName" class="block text-sm font-medium text-ink mb-2">${coverageLabel}</label>
                        <input type="text" id="coverageName" name="coverageName" value="<c:out value='${coverageName}'/>"
                               class="w-full bg-soft border border-border rounded-lg px-3 py-2 text-sm
                                      placeholder:text-muted focus:outline-none focus:border-primary focus:ring-4 focus:ring-primary/20"
                               placeholder="Ej: OSDE" />
                    </div>
                </div>
            </c:otherwise>
        </c:choose>

        <!-- Action buttons -->
        <div class="flex items-center gap-3 pt-2">
            <input type="hidden" name="showAll" value="${showAll}" />
            <button type="submit" 
                    class="inline-flex items-center px-4 py-2 bg-primary text-white text-sm font-medium rounded-lg
                           hover:bg-primaryH focus:outline-none focus:ring-4 focus:ring-primary/20 transition-colors">
                <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4 mr-2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
                </svg>
                ${applyLabel}
            </button>
            
            <a href="${pageContext.request.contextPath}/appointments/create" 
               class="inline-flex items-center px-4 py-2 border border-border text-ink text-sm font-medium rounded-lg
                      hover:bg-soft focus:outline-none focus:ring-4 focus:ring-primary/20 transition-colors">
                <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4 mr-2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                </svg>
                ${clearLabel}
            </a>
        </div>
    </form>
</div>

<script>
function cleanEmptyParams(form) {
    // Remove empty input fields before submit to avoid sending empty query params
    const inputs = form.querySelectorAll('input[type="text"]');
    inputs.forEach(input => {
        if (!input.value || input.value.trim() === '') {
            input.removeAttribute('name');
        }
    });
    return true;
}

function handleUniqueFieldChange() {
    // Handle unique field changes for both patient and medic views
    const affiliateNumber = document.getElementById('affiliateNumber');
    const idNumber = document.getElementById('idNumber');
    const coverageName = document.getElementById('coverageName');
    const specialty = document.getElementById('specialty');
    const licenseNumber = document.getElementById('licenseNumber');

    // For medic view (selecting patients)
    if (affiliateNumber && idNumber && coverageName) {
        const affiliateValue = affiliateNumber.value.trim();
        const idValue = idNumber.value.trim();

        if (affiliateValue || idValue) {
            // If affiliate number or ID number is filled, disable the other unique field and coverage
            if (affiliateValue) {
                idNumber.disabled = true;
                idNumber.classList.add('bg-gray-100', 'text-gray-400', 'cursor-not-allowed');
                coverageName.disabled = true;
                coverageName.classList.add('bg-gray-100', 'text-gray-400', 'cursor-not-allowed');
            }
            if (idValue) {
                affiliateNumber.disabled = true;
                affiliateNumber.classList.add('bg-gray-100', 'text-gray-400', 'cursor-not-allowed');
                coverageName.disabled = true;
                coverageName.classList.add('bg-gray-100', 'text-gray-400', 'cursor-not-allowed');
            }
        } else {
            // Re-enable all fields if both unique fields are empty
            [idNumber, affiliateNumber, coverageName].forEach(field => {
                field.disabled = false;
                field.classList.remove('bg-gray-100', 'text-gray-400', 'cursor-not-allowed');
            });
        }
    }

    // For patient view (selecting medics)
    if (licenseNumber && specialty) {
        const licenseValue = licenseNumber.value.trim();

        if (licenseValue) {
            // If license number is filled, disable specialty
            specialty.disabled = true;
            specialty.classList.add('bg-gray-100', 'text-gray-400', 'cursor-not-allowed');
        } else {
            // Re-enable specialty if license number is empty
            specialty.disabled = false;
            specialty.classList.remove('bg-gray-100', 'text-gray-400', 'cursor-not-allowed');
        }
    }
}

// Add event listeners when the page loads
document.addEventListener('DOMContentLoaded', function() {
    // Add listeners to all relevant fields
    const fieldsToWatch = ['affiliateNumber', 'idNumber', 'licenseNumber'];
    
    fieldsToWatch.forEach(fieldId => {
        const field = document.getElementById(fieldId);
        if (field) {
            field.addEventListener('input', handleUniqueFieldChange);
            field.addEventListener('keyup', handleUniqueFieldChange);
            field.addEventListener('paste', function() {
                setTimeout(handleUniqueFieldChange, 100); // Delay to allow paste to complete
            });
        }
    });

    // Initial check on page load
    handleUniqueFieldChange();
});
</script>
