<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Fragment : note en étoiles. Usage :
     <jsp:include page="/WEB-INF/views/layout/_etoiles.jsp"><jsp:param name="pleines" value="${note}"/></jsp:include>
     "pleines" = nombre d'étoiles pleines (0 à 5). --%>
<span class="etoiles" role="img" aria-label="${param.pleines} sur 5"><c:forEach begin="1" end="5" var="i"><c:choose><c:when test="${i <= param.pleines}"><span class="etoile pleine">&#9733;</span></c:when><c:otherwise><span class="etoile vide">&#9734;</span></c:otherwise></c:choose></c:forEach></span>
