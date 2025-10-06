<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
    <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
        <%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
            <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
                <%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
                    <%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

                        <spring:message code="appointmentduration.edit.title" var="i18nTitle" />
                        <spring:message code="appointmentduration.edit.subtitle" var="i18nSubtitle" />
                        <spring:message code="appointmentduration.edit.section.duration" var="i18nSectionDuration" />
                        <spring:message code="appointmentduration.edit.duration" var="i18nDuration" />
                        <spring:message code="appointmentduration.edit.duration.placeholder"
                            var="i18nDurationPlaceholder" />
                        <spring:message code="appointmentduration.edit.submit" var="i18nSubmit" />
                        <spring:message code="appointmentduration.edit.cancel" var="i18nCancel" />
                        <spring:message code="appointmentduration.hours" var="i18nHours" />
                        <spring:message code="appointmentduration.minutes" var="i18nMinutes" />
                        <spring:message code="appointmentduration.hours.short" var="i18nHoursShort" />
                        <spring:message code="appointmentduration.minutes.short" var="i18nMinutesShort" />
                        <spring:message code="appointmentduration.common.durations" var="i18nCommonDurations" />
                        <spring:message code="appointmentduration.duration.15min" var="i18n15min" />
                        <spring:message code="appointmentduration.duration.30min" var="i18n30min" />
                        <spring:message code="appointmentduration.duration.45min" var="i18n45min" />
                        <spring:message code="appointmentduration.duration.1hour" var="i18n1hour" />
                        <spring:message code="appointmentduration.duration.1h30min" var="i18n1h30min" />
                        <spring:message code="appointmentduration.duration.2hours" var="i18n2hours" />

                        <c:url value="/profile" var="backUrl" />

                        <paw:appLayout pageTitle="${i18nTitle}" pageSubtitle="${i18nSubtitle}" activeNav="profile"
                            backHref="${backUrl}">

                            <div class="w-full max-w-2xl mx-auto">
                                <paw:sectionCard title="${i18nSectionDuration}">
                                    <form:form method="post" modelAttribute="appointmentDurationForm"
                                        cssClass="space-y-6">

                                        <div class="space-y-4">
                                            <div>
                                                <div class="bg-soft rounded-xl p-4 border border-border">
                                                    <div class="flex items-center justify-center gap-8">
                                                        <div class="flex flex-col items-center gap-3">
                                                            <label
                                                                class="text-xs font-medium text-muted uppercase tracking-wide">${i18nHours}</label>
                                                            <div class="text-center">
                                                                <input type="number" id="hoursInput" min="0" max="12"
                                                                    value="0" onchange="setHours(this.value)"
                                                                    class="w-20 text-3xl font-bold text-ink text-center bg-white border border-border rounded-lg px-2 py-1 focus:outline-none focus:border-primary focus:ring-4 focus:ring-primary/20 transition-all" />
                                                                <div class="text-xs text-muted mt-1">${i18nHoursShort}
                                                                </div>
                                                            </div>
                                                        </div>

                                                        <div class="text-3xl font-bold text-muted mt-6">:</div>

                                                        <div class="flex flex-col items-center gap-3">
                                                            <label
                                                                class="text-xs font-medium text-muted uppercase tracking-wide">${i18nMinutes}</label>
                                                            <div class="text-center">
                                                                <input type="number" id="minutesInput" min="0" max="59"
                                                                    step="5" value="30"
                                                                    onchange="setMinutes(this.value)"
                                                                    class="w-20 text-3xl font-bold text-ink text-center bg-white border border-border rounded-lg px-2 py-1 focus:outline-none focus:border-primary focus:ring-4 focus:ring-primary/20 transition-all" />
                                                                <div class="text-xs text-muted mt-1">${i18nMinutesShort}
                                                                </div>
                                                            </div>
                                                        </div>
                                                    </div>

                                                    <div class="mt-4 pt-4 border-t border-border">
                                                        <div class="text-xs font-medium text-muted mb-2 text-center">
                                                            ${i18nCommonDurations}</div>
                                                        <div class="flex flex-wrap justify-center gap-2">
                                                            <button type="button" onclick="setDuration(0, 15)"
                                                                class="px-3 py-1 text-xs bg-white border border-border rounded-lg hover:bg-chip transition-colors">
                                                                ${i18n15min}
                                                            </button>
                                                            <button type="button" onclick="setDuration(0, 30)"
                                                                class="px-3 py-1 text-xs bg-white border border-border rounded-lg hover:bg-chip transition-colors">
                                                                ${i18n30min}
                                                            </button>
                                                            <button type="button" onclick="setDuration(0, 45)"
                                                                class="px-3 py-1 text-xs bg-white border border-border rounded-lg hover:bg-chip transition-colors">
                                                                ${i18n45min}
                                                            </button>
                                                            <button type="button" onclick="setDuration(1, 0)"
                                                                class="px-3 py-1 text-xs bg-white border border-border rounded-lg hover:bg-chip transition-colors">
                                                                ${i18n1hour}
                                                            </button>
                                                            <button type="button" onclick="setDuration(1, 30)"
                                                                class="px-3 py-1 text-xs bg-white border border-border rounded-lg hover:bg-chip transition-colors">
                                                                ${i18n1h30min}
                                                            </button>
                                                            <button type="button" onclick="setDuration(2, 0)"
                                                                class="px-3 py-1 text-xs bg-white border border-border rounded-lg hover:bg-chip transition-colors">
                                                                ${i18n2hours}
                                                            </button>
                                                        </div>
                                                    </div>
                                                </div>

                                                <form:hidden path="duration" id="appointmentDurationHidden" />
                                                <form:errors path="duration"
                                                    cssClass="block text-red-600 text-sm mt-2" />
                                            </div>
                                        </div>

                                        <div class="flex gap-3 pt-4">
                                            <button type="submit"
                                                class="flex-1 bg-primary text-white px-4 py-2 rounded-lg hover:bg-primary/90 transition-colors font-medium">
                                                <c:out value="${i18nSubmit}" />
                                            </button>
                                            <a href="<c:url value='/profile'/>"
                                                class="flex-1 text-center border border-border text-ink px-4 py-2 rounded-lg hover:bg-chip transition-colors font-medium">
                                                <c:out value="${i18nCancel}" />
                                            </a>
                                        </div>
                                    </form:form>
                                </paw:sectionCard>
                            </div>

                            <script>
                                let currentHours = 0;
                                let currentMinutes = 30;

                                document.addEventListener('DOMContentLoaded', function () {
                                    const hiddenInput = document.getElementById('appointmentDurationHidden');
                                    if (hiddenInput.value) {
                                        const parts = hiddenInput.value.split(':');
                                        if (parts.length === 2) {
                                            currentHours = parseInt(parts[0]) || 0;
                                            currentMinutes = parseInt(parts[1]) || 0;
                                        }
                                    }
                                    updateDisplay();
                                });

                                function setHours(value) {
                                    const hours = parseInt(value) || 0;
                                    currentHours = Math.max(0, Math.min(12, hours));
                                    updateDisplay();
                                }

                                function setMinutes(value) {
                                    const minutes = parseInt(value) || 0;
                                    currentMinutes = Math.max(0, Math.min(59, minutes));
                                    updateDisplay();
                                }

                                function setDuration(hours, minutes) {
                                    currentHours = hours;
                                    currentMinutes = minutes;
                                    updateDisplay();
                                }

                                function updateDisplay() {
                                    document.getElementById('hoursInput').value = currentHours;
                                    document.getElementById('minutesInput').value = currentMinutes;

                                    const timeString = currentHours.toString().padStart(2, '0') + ':' +
                                        currentMinutes.toString().padStart(2, '0');
                                    document.getElementById('appointmentDurationHidden').value = timeString;
                                }

                                document.querySelectorAll('button[onclick^="setDuration"]').forEach(button => {
                                    button.addEventListener('click', function () {
                                        document.querySelectorAll('button[onclick^="setDuration"]').forEach(btn => {
                                            btn.classList.remove('bg-primary', 'text-white');
                                            btn.classList.add('bg-white', 'border-border');
                                        });

                                        this.classList.remove('bg-white', 'border-border');
                                        this.classList.add('bg-primary', 'text-white');

                                        setTimeout(() => {
                                            this.classList.remove('bg-primary', 'text-white');
                                            this.classList.add('bg-white', 'border-border');
                                        }, 1000);
                                    });
                                });
                            </script>
                        </paw:appLayout>