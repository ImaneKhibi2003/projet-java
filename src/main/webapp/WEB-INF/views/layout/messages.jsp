<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Messages flash (B4.1) : succès et erreur, mis en forme par app.css --%>
<c:if test="${not empty flashSucces}">
    <div class="alert alert-succes" role="status"><c:out value="${flashSucces}"/></div>
</c:if>
<c:if test="${not empty flashErreur}">
    <div class="alert alert-erreur" role="alert"><c:out value="${flashErreur}"/></div>
</c:if>
