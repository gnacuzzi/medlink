<%@ tag description="Form grid row" pageEncoding="UTF-8"%>
<%@ attribute name="cols" required="false" type="java.lang.String" %>
<div class="grid grid-cols-1 md:grid-cols-${empty cols ? 2 : cols} gap-4">
    <jsp:doBody/>
</div>
