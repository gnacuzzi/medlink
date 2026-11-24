<%@ tag language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<%@ attribute name="value"          required="true"  %>
<%@ attribute name="symbol"         required="false" %>
<%@ attribute name="fractionDigits" required="false" type="java.lang.Integer" %>
<%@ attribute name="className"      required="false" %>

<t:text kind="price"
       value="${value}"
       symbol="${symbol}"
       fractionDigits="${fractionDigits}"
       className="${className}">
  <jsp:doBody/>
</t:text>
