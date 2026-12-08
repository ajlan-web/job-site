<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<!DOCTYPE html>
<html lang="${lang}" data-theme="${theme}" data-accent="${accent}" data-size="${textSize}">
<head>
  <%@ include file="/WEB-INF/views/_head.jspf" %>
  <title>${t['skills.title']} – JobSite</title>
</head>
<body>
<c:set var="active" value="profile"/>
<c:set var="vName" value="${not empty error ? formName : sessionScope.user.name}"/>
<c:set var="vPhone" value="${not empty error ? formPhone : sessionScope.user.phone}"/>
<div class="layout">
  <%@ include file="_sidebar_student.jspf" %>
  <main class="main">
    <div class="topbar">
      <h1>${t['skills.title']}</h1>
      <span class="who"><c:out value="${sessionScope.user.email}"/></span>
    </div>

    <c:if test="${param.saved == '1'}"><div class="alert alert-ok">Profile saved ✅</div></c:if>
    <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}"/></div></c:if>

    <div class="card" style="max-width:720px">
      <form method="post" action="${pageContext.request.contextPath}/student/profile"><input type="hidden" name="_csrf" value="${csrf}">
        <label for="name">Full name</label>
        <input id="name" name="name" maxlength="100" required value="<c:out value='${vName}'/>">

        <label>My skills</label>
        <%@ include file="_skill_picker.jspf" %>
        <div class="hint">Pick from the list. These are used to calculate your skill match % for every job (max 20).</div>

        <label for="phone">Phone (optional)</label>
        <input id="phone" name="phone" maxlength="20" placeholder="9876543210" value="<c:out value='${vPhone}'/>">
        <div class="hint">🔒 Employers see your phone and email only after they shortlist you.</div>

        <button class="btn" type="submit" style="margin-top:22px">Save profile</button>
      </form>
    </div>
  </main>
</div>
</body>
</html>
