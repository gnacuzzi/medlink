<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<%@ attribute name="id" required="true" description="Unique identifier for the dropdown" %>
<%@ attribute name="mainText" required="true" description="Text for the main button" %>
<%@ attribute name="mainIcon" required="false" description="SVG icon for the main button" %>
<%@ attribute name="buttonClass" required="false" description="Additional CSS classes for the main button" %>

<%-- Individual dropdown items (up to 5) --%>
<%@ attribute name="item1Text" required="false" description="Text for first dropdown item" %>
<%@ attribute name="item1Href" required="false" description="Link for first dropdown item" %>
<%@ attribute name="item1Icon" required="false" description="SVG icon for first dropdown item" %>

<%@ attribute name="item2Text" required="false" description="Text for second dropdown item" %>
<%@ attribute name="item2Href" required="false" description="Link for second dropdown item" %>
<%@ attribute name="item2Icon" required="false" description="SVG icon for second dropdown item" %>

<%@ attribute name="item3Text" required="false" description="Text for third dropdown item" %>
<%@ attribute name="item3Href" required="false" description="Link for third dropdown item" %>
<%@ attribute name="item3Icon" required="false" description="SVG icon for third dropdown item" %>

<%@ attribute name="item4Text" required="false" description="Text for fourth dropdown item" %>
<%@ attribute name="item4Href" required="false" description="Link for fourth dropdown item" %>
<%@ attribute name="item4Icon" required="false" description="SVG icon for fourth dropdown item" %>

<%@ attribute name="item5Text" required="false" description="Text for fifth dropdown item" %>
<%@ attribute name="item5Href" required="false" description="Link for fifth dropdown item" %>
<%@ attribute name="item5Icon" required="false" description="SVG icon for fifth dropdown item" %>

<c:set var="defaultMainIcon" value='<svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6v6m0 0v6m0-6h6m-6 0H6" /></svg>' />
<c:set var="finalMainIcon" value="${empty mainIcon ? defaultMainIcon : mainIcon}" />
<c:set var="defaultButtonClass" value="inline-flex items-center gap-2 px-4 py-2 bg-green-600 text-white text-sm font-medium rounded-lg hover:bg-green-700 focus:outline-none focus:ring-4 focus:ring-green-200 transition-colors" />
<c:set var="finalButtonClass" value="${empty buttonClass ? defaultButtonClass : buttonClass}" />

<%-- Count valid items --%>
<c:set var="itemCount" value="0" />
<c:if test="${not empty item1Text and not empty item1Href}"><c:set var="itemCount" value="${itemCount + 1}" /></c:if>
<c:if test="${not empty item2Text and not empty item2Href}"><c:set var="itemCount" value="${itemCount + 1}" /></c:if>
<c:if test="${not empty item3Text and not empty item3Href}"><c:set var="itemCount" value="${itemCount + 1}" /></c:if>
<c:if test="${not empty item4Text and not empty item4Href}"><c:set var="itemCount" value="${itemCount + 1}" /></c:if>
<c:if test="${not empty item5Text and not empty item5Href}"><c:set var="itemCount" value="${itemCount + 1}" /></c:if>

<%-- Default icons for dropdown items --%>
<c:set var="defaultStudyIcon" value='<svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" /></svg>' />
<c:set var="defaultAppointmentIcon" value='<svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" /></svg>' />

<div class="relative" id="dropdown-container-${id}">
    <!-- Main Button -->
    <button type="button" 
            id="dropdown-button-${id}"
            class="${finalButtonClass}"
            onclick="toggleDropdown('${id}')"
            aria-expanded="false"
            aria-haspopup="true">
        ${finalMainIcon}
        <c:out value="${mainText}" />
        <!-- Chevron down icon -->
        <svg xmlns="http://www.w3.org/2000/svg" 
             class="h-4 w-4 transition-transform duration-200" 
             id="dropdown-chevron-${id}"
             fill="none" 
             viewBox="0 0 24 24" 
             stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7" />
        </svg>
    </button>

    <!-- Dropdown Menu -->
    <div id="dropdown-menu-${id}" 
         class="absolute right-0 mt-2 w-56 origin-top-right bg-white border border-border rounded-xl shadow-lg z-50 opacity-0 invisible transform scale-95 transition-all duration-200 ease-out">
        <div class="py-2">
            <c:if test="${not empty item1Text and not empty item1Href}">
                <a href="${item1Href}" 
                   class="flex items-center gap-3 px-4 py-3 text-sm text-ink hover:bg-soft transition-colors duration-150">
                    <c:choose>
                        <c:when test="${not empty item1Icon}">
                            ${item1Icon}
                        </c:when>
                        <c:otherwise>
                            ${defaultStudyIcon}
                        </c:otherwise>
                    </c:choose>
                    <c:out value="${item1Text}" />
                </a>
                <c:if test="${itemCount > 1}">
                    <hr class="mx-2 border-border" />
                </c:if>
            </c:if>

            <c:if test="${not empty item2Text and not empty item2Href}">
                <a href="${item2Href}" 
                   class="flex items-center gap-3 px-4 py-3 text-sm text-ink hover:bg-soft transition-colors duration-150">
                    <c:choose>
                        <c:when test="${not empty item2Icon}">
                            ${item2Icon}
                        </c:when>
                        <c:otherwise>
                            ${defaultAppointmentIcon}
                        </c:otherwise>
                    </c:choose>
                    <c:out value="${item2Text}" />
                </a>
                <c:if test="${itemCount > 2}">
                    <hr class="mx-2 border-border" />
                </c:if>
            </c:if>

            <c:if test="${not empty item3Text and not empty item3Href}">
                <a href="${item3Href}" 
                   class="flex items-center gap-3 px-4 py-3 text-sm text-ink hover:bg-soft transition-colors duration-150">
                    <c:choose>
                        <c:when test="${not empty item3Icon}">
                            ${item3Icon}
                        </c:when>
                        <c:otherwise>
                            ${defaultStudyIcon}
                        </c:otherwise>
                    </c:choose>
                    <c:out value="${item3Text}" />
                </a>
                <c:if test="${itemCount > 3}">
                    <hr class="mx-2 border-border" />
                </c:if>
            </c:if>

            <c:if test="${not empty item4Text and not empty item4Href}">
                <a href="${item4Href}" 
                   class="flex items-center gap-3 px-4 py-3 text-sm text-ink hover:bg-soft transition-colors duration-150">
                    <c:choose>
                        <c:when test="${not empty item4Icon}">
                            ${item4Icon}
                        </c:when>
                        <c:otherwise>
                            ${defaultStudyIcon}
                        </c:otherwise>
                    </c:choose>
                    <c:out value="${item4Text}" />
                </a>
                <c:if test="${itemCount > 4}">
                    <hr class="mx-2 border-border" />
                </c:if>
            </c:if>

            <c:if test="${not empty item5Text and not empty item5Href}">
                <a href="${item5Href}" 
                   class="flex items-center gap-3 px-4 py-3 text-sm text-ink hover:bg-soft transition-colors duration-150">
                    <c:choose>
                        <c:when test="${not empty item5Icon}">
                            ${item5Icon}
                        </c:when>
                        <c:otherwise>
                            ${defaultStudyIcon}
                        </c:otherwise>
                    </c:choose>
                    <c:out value="${item5Text}" />
                </a>
            </c:if>
        </div>
    </div>
</div>

<script>
// Global dropdown management
window.dropdownState = window.dropdownState || {};

function toggleDropdown(id) {
    const button = document.getElementById('dropdown-button-' + id);
    const menu = document.getElementById('dropdown-menu-' + id);
    const chevron = document.getElementById('dropdown-chevron-' + id);
    const container = document.getElementById('dropdown-container-' + id);
    
    // Close all other dropdowns first
    closeAllDropdowns(id);
    
    const isOpen = window.dropdownState[id] || false;
    
    if (!isOpen) {
        // Open this dropdown with Material Design animation
        window.dropdownState[id] = true;
        button.setAttribute('aria-expanded', 'true');
        
        // Material Design-like animation
        menu.classList.remove('opacity-0', 'invisible', 'scale-95');
        menu.classList.add('opacity-100', 'visible', 'scale-100');
        chevron.style.transform = 'rotate(180deg)';
        
        // Add click outside listener
        setTimeout(() => {
            document.addEventListener('click', function closeOnClickOutside(event) {
                if (!container.contains(event.target)) {
                    closeDropdown(id);
                    document.removeEventListener('click', closeOnClickOutside);
                }
            });
        }, 0);
        
        // Add escape key listener
        document.addEventListener('keydown', function closeOnEscape(event) {
            if (event.key === 'Escape') {
                closeDropdown(id);
                document.removeEventListener('keydown', closeOnEscape);
            }
        });
    } else {
        closeDropdown(id);
    }
}

function closeDropdown(id) {
    const button = document.getElementById('dropdown-button-' + id);
    const menu = document.getElementById('dropdown-menu-' + id);
    const chevron = document.getElementById('dropdown-chevron-' + id);
    
    if (button && menu && chevron) {
        window.dropdownState[id] = false;
        button.setAttribute('aria-expanded', 'false');
        menu.classList.remove('opacity-100', 'visible', 'scale-100');
        menu.classList.add('opacity-0', 'invisible', 'scale-95');
        chevron.style.transform = 'rotate(0deg)';
    }
}

function closeAllDropdowns(exceptId) {
    for (const id in window.dropdownState) {
        if (id !== exceptId && window.dropdownState[id]) {
            closeDropdown(id);
        }
    }
}

// Close dropdowns on window resize
window.addEventListener('resize', () => closeAllDropdowns());
</script>
