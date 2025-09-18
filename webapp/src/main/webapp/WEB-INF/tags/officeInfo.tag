<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<%@ attribute name="address"      required="false" %>
<%@ attribute name="city"         required="false" %>
<%@ attribute name="postalCode"   required="false" %>
<%@ attribute name="country"      required="false" %>
<%@ attribute name="editHref"     required="false" %>
<%@ attribute name="editText"     required="false" %>

<section class="rounded-2xl border border-border bg-soft shadow-sm">
    <div class="px-5 py-3 border-b border-border flex items-center justify-between">
        <div class="flex items-center gap-2">
            <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-primary" fill="none" viewBox="0 0 24 24" stroke="currentColor" aria-hidden="true">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                      d="M17.657 16.657L13.414 20.9a1.998 1.998 0 01-2.827 0l-4.244-4.243a8 8 0 1111.314 0z"/>
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                      d="M15 11a3 3 0 11-6 0 3 3 0 016 0z"/>
            </svg>
            <h3 class="text-base font-semibold text-ink">
                <spring:message code="officeinfo.title" text="Información de la oficina"/>
            </h3>
        </div>
        <c:if test="${not empty editHref and not empty editText}">
            <a href="<c:out value='${editHref}'/>" 
               class="flex items-center gap-1.5 px-3 py-1.5 text-xs font-medium rounded-lg bg-primary text-white hover:bg-primaryLight transition-colors">
                <svg xmlns="http://www.w3.org/2000/svg" class="h-3.5 w-3.5" fill="none" viewBox="0 0 24 24" stroke="currentColor" aria-hidden="true">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" 
                          d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"/>
                </svg>
                <c:out value="${editText}"/>
            </a>
        </c:if>
    </div>

    <div class="p-6 grid grid-cols-1 md:grid-cols-2 gap-x-12 gap-y-6">
        <div class="space-y-6">
            <div>
                <div class="text-muted text-sm"><spring:message code="officeinfo.field.address" text="Dirección"/></div>
                <div class="text-ink font-semibold">
                    <c:choose>
                        <c:when test="${not empty address}">
                            <c:out value="${address}"/>
                        </c:when>
                        <c:otherwise>
                            <span class="text-muted italic">No especificada</span>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>

            <div>
                <div class="text-muted text-sm"><spring:message code="officeinfo.field.city" text="Ciudad"/></div>
                <div class="text-ink font-semibold">
                    <c:choose>
                        <c:when test="${not empty city}">
                            <c:out value="${city}"/>
                        </c:when>
                        <c:otherwise>
                            <span class="text-muted italic">No especificada</span>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>

        <div class="space-y-6">
            <div>
                <div class="text-muted text-sm"><spring:message code="officeinfo.field.postalCode" text="Código postal"/></div>
                <div class="text-ink font-semibold">
                    <c:choose>
                        <c:when test="${not empty postalCode}">
                            <c:out value="${postalCode}"/>
                        </c:when>
                        <c:otherwise>
                            <span class="text-muted italic">No especificado</span>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>

            <div>
                <div class="text-muted text-sm"><spring:message code="officeinfo.field.country" text="País"/></div>
                <div class="text-ink font-semibold">
                    <c:choose>
                        <c:when test="${not empty country}">
                            <c:out value="${country}"/>
                        </c:when>
                        <c:otherwise>
                            <span class="text-muted italic">No especificado</span>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
    </div>
</section>
