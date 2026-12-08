<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="${lang}" data-theme="${theme}" data-accent="${accent}" data-size="${textSize}">
<head>
  <%@ include file="/WEB-INF/views/_head.jspf" %>
  <title><c:out value="${empty errorTitle ? 'Something went wrong' : errorTitle}"/> – JobSite</title>
</head>
<body>
<div class="navbar"><a class="logo" href="${pageContext.request.contextPath}/">Job<span>Site</span></a></div>
<div class="auth-wrap">
  <div class="card error-card">
    <div class="error-ic">⚠️</div>
    <h2><c:out value="${empty errorTitle ? t['error.title'] : errorTitle}"/></h2>
    <p><c:out value="${empty errorText ? t['error.text'] : errorText}"/></p>
    <div class="lp-cta" style="justify-content:center">
      <a class="btn" href="javascript:history.back()">← ${t['common.back']}</a>
      <a class="btn btn-outline" href="${pageContext.request.contextPath}/dashboard">${t['nav.home']}</a>
    </div>
  </div>
</div>
</body>
</html>
