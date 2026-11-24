<%@ tag language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<%@ attribute name="value"     required="true"  %>
<%@ attribute name="input"     required="false" %>
<%@ attribute name="output"    required="false" %>
<%@ attribute name="className" required="false" %>

<t:text kind="date"
       value="${value}"
       input="${input}"
       output="${output}"
       className="${className}">
  <jsp:doBody/>
</t:text>
