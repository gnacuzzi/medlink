<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<%@ attribute name="selectedDays" required="false" type="java.util.List" %>
<%@ attribute name="name" required="true" %>
<%@ attribute name="cssClass" required="false" %>

<!-- Weekday translations -->
<spring:message code="weekday.monday" var="monday" />
<spring:message code="weekday.tuesday" var="tuesday" />
<spring:message code="weekday.wednesday" var="wednesday" />
<spring:message code="weekday.thursday" var="thursday" />
<spring:message code="weekday.friday" var="friday" />
<spring:message code="weekday.saturday" var="saturday" />
<spring:message code="weekday.sunday" var="sunday" />

<c:set var="weekdays" value="${[monday, tuesday, wednesday, thursday, friday, saturday, sunday]}" />
<c:set var="weekdayValues" value="${['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY']}" />

<div class="weekday-checkboxes ${cssClass}">
    <div class="grid grid-cols-7 gap-3">
        <c:forEach items="${weekdayValues}" var="dayValue" varStatus="status">
            <c:set var="isSelected" value="false" />
            <c:if test="${not empty selectedDays}">
                <c:forEach items="${selectedDays}" var="selectedDay">
                    <c:if test="${selectedDay == dayValue}">
                        <c:set var="isSelected" value="true" />
                    </c:if>
                </c:forEach>
            </c:if>
            
            <label class="weekday-checkbox-label cursor-pointer">
                <input type="checkbox" 
                    name="${name}" 
                    value="${dayValue}" 
                    class="weekday-checkbox hidden"
                    ${isSelected ? 'checked' : ''}>
                
                <div class="weekday-box flex items-center justify-center p-4 rounded-xl border-2 transition-all duration-200 hover:scale-105
                    ${isSelected ? 'bg-primary border-primary text-white shadow-lg' : 'bg-white border-border text-ink hover:border-primary hover:bg-primary/10'}">
                    
                    <span class="text-sm font-semibold text-center">
                        ${weekdays[status.index]}
                    </span>
                </div>
            </label>
        </c:forEach>
    </div>
</div>

<script>
document.addEventListener('DOMContentLoaded', function() {
    // Add click handlers to all weekday checkbox labels
    document.querySelectorAll('.weekday-checkbox-label').forEach(label => {
        label.addEventListener('click', function(e) {
            e.preventDefault();
            
            const checkbox = this.querySelector('.weekday-checkbox');
            const box = this.querySelector('.weekday-box');
            
            // Toggle checkbox
            checkbox.checked = !checkbox.checked;
            
            // Update visual state
            if (checkbox.checked) {
                box.classList.remove('bg-white', 'border-border', 'text-ink', 'hover:border-primary', 'hover:bg-primary/10');
                box.classList.add('bg-primary', 'border-primary', 'text-white', 'shadow-lg');
            } else {
                box.classList.remove('bg-primary', 'border-primary', 'text-white', 'shadow-lg');
                box.classList.add('bg-white', 'border-border', 'text-ink', 'hover:border-primary', 'hover:bg-primary/10');
            }
            
            // Trigger change event for form validation and preview
            checkbox.dispatchEvent(new Event('change', { bubbles: true }));
        });
    });
});
</script>
