<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="uid" required="true" %>
<%@ attribute name="ver" required="true" %>
<%@ attribute name="initial" %>
<%@ attribute name="size" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- Round profile photo, or the first letter of the name when there is no photo. --%>
<c:choose><c:when test="${ver > 0}"><img class="avatar ${size}" src="${pageContext.request.contextPath}/photo?id=${uid}&amp;v=${ver}" alt="" loading="lazy"></c:when><c:otherwise><span class="avatar ${size}"><c:out value="${initial}"/></span></c:otherwise></c:choose>
