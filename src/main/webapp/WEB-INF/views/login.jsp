<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<!DOCTYPE html>
<html lang="${lang}" data-theme="${theme}" data-accent="${accent}" data-size="${textSize}">
<head>
  <%@ include file="/WEB-INF/views/_head.jspf" %>
  <title>Login – JobSite</title>
</head>
<body>
<div class="navbar"><a class="logo" href="${pageContext.request.contextPath}/">Job<span>Site</span></a><div class="nav-links"><a href="${pageContext.request.contextPath}/lang?l=${lang == 'hi' ? 'en' : 'hi'}&amp;back=/login">${lang == 'hi' ? 'English' : 'हिन्दी'}</a></div></div>
<div class="auth-wrap">
  <div class="auth-split">
  <aside class="auth-promo">
    <div class="promo-inner">
      <h2>${t['auth.promoTitle']}</h2>
      <p>${t['auth.promoText']}</p>
      <ul>
        <li>${t['auth.p1']}</li>
        <li>${t['auth.p2']}</li>
        <li>${t['auth.p3']}</li>
      </ul>
    </div>
  </aside>
  <div class="auth-card">
    <h2>${t['auth.welcome']}</h2>
    <p class="sub">${t['auth.loginSub']}</p>
    <c:if test="${param.registered == '1'}"><div class="alert alert-ok">${t['auth.created']}</div></c:if>
    <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}"/></div></c:if>
    <form method="post" action="${pageContext.request.contextPath}/login"><input type="hidden" name="_csrf" value="${csrf}">
      <label>${t['auth.email']}</label>
      <input type="email" name="email" value="<c:out value='${email}'/>" required>
      <label>${t['auth.password']}</label>
      <input type="password" name="password" required>
      <button class="btn" type="submit">${t['nav.login']}</button>
    </form>
    <p class="switch">${t['auth.newHere']} <a href="${pageContext.request.contextPath}/register">${t['auth.create']}</a></p>
  </div>
  </div>
</div>
</body>
</html>
