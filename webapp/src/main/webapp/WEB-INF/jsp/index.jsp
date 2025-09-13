<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<spring:message code="index.home" var="homeTitle"/>
<spring:message code="index.logout" var="i18nLogout"/>



<paw:appLayout
        pageTitle="${homeTitle}"
        activeNav="home"
        isPatient="${isPatient}"
        ractionHref="${pageContext.request.contextPath}/logout"
        ractionText="${i18nLogout}"
        ractionType="logout">


</paw:appLayout>
