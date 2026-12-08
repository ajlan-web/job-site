<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<!DOCTYPE html>
<html lang="${lang}" data-theme="${theme}" data-accent="${accent}" data-size="${textSize}">
<head>
  <%@ include file="/WEB-INF/views/_head.jspf" %>
  <title>Sign up – JobSite</title>
</head>
<body>
<div class="navbar"><a class="logo" href="${pageContext.request.contextPath}/">Job<span>Site</span></a><div class="nav-links"><a href="${pageContext.request.contextPath}/lang?l=${lang == 'hi' ? 'en' : 'hi'}&amp;back=/register">${lang == 'hi' ? 'English' : 'हिन्दी'}</a></div></div>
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
    <h2>${t['auth.createTitle']}</h2>
    <p class="sub">${t['auth.createSub']}</p>
    <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}"/></div></c:if>
    <form method="post" action="${pageContext.request.contextPath}/register"><input type="hidden" name="_csrf" value="${csrf}">
      <div class="role-pick">
        <label><input type="radio" name="role" value="STUDENT" ${role != 'EMPLOYER' ? 'checked' : ''} onchange="toggleRole()"><span><svg class="ic" viewBox="0 0 24 24"><path d="M21.42 10.922a1 1 0 0 0-.019-1.838L12.83 5.18a2 2 0 0 0-1.66 0L2.6 9.08a1 1 0 0 0 0 1.832l8.57 3.908a2 2 0 0 0 1.66 0z"/><path d="M22 10v6"/><path d="M6 12.5V16a6 3 0 0 0 12 0v-3.5"/></svg>${t['auth.jobSeeker']}</span></label>
        <label><input type="radio" name="role" value="EMPLOYER" ${role == 'EMPLOYER' ? 'checked' : ''} onchange="toggleRole()"><span><svg class="ic" viewBox="0 0 24 24"><path d="M6 22V4a2 2 0 0 1 2-2h8a2 2 0 0 1 2 2v18Z"/><path d="M6 12H4a2 2 0 0 0-2 2v6a2 2 0 0 0 2 2h2"/><path d="M18 9h2a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2h-2"/><path d="M10 6h4"/><path d="M10 10h4"/><path d="M10 14h4"/><path d="M10 18h4"/></svg>${t['role.employer']}</span></label>
      </div>
      <label>${t['auth.fullName']}</label>
      <input type="text" name="name" value="<c:out value='${name}'/>" required>
      <label>${t['auth.email']}</label>
      <input type="email" name="email" value="<c:out value='${email}'/>" required>
      <label>${t['auth.pwRule']}</label>
      <input type="password" name="password" minlength="8" required autocomplete="new-password">
      <div id="employerBox" style="display:none">
        <label>${t['auth.company']}</label>
        <input type="text" name="companyName" maxlength="150" value="<c:out value='${companyName}'/>">
      </div>
      <button class="btn" type="submit">${t['auth.signup']}</button>
    </form>
    <p class="switch">${t['auth.have']} <a href="${pageContext.request.contextPath}/login">${t['nav.login']}</a></p>
  </div>
  </div>
</div>
<script>
  function toggleRole(){
    var emp = document.querySelector('input[name=role]:checked').value === 'EMPLOYER';
    document.getElementById('employerBox').style.display = emp ? 'block' : 'none';
  }
  toggleRole();
</script>
</body>
</html>
