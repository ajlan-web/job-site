<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="${lang}" data-theme="${theme}" data-accent="${accent}" data-size="${textSize}">
<head>
  <%@ include file="/WEB-INF/views/_head.jspf" %>
  <title>My Projects – JobSite</title>
</head>
<body>
<c:set var="active" value="projects"/>
<div class="layout">
  <%@ include file="_sidebar_student.jspf" %>
  <main class="main">
    <div class="topbar">
      <h1>${t['projects.title']}</h1>
      <a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/profile">See my public profile</a>
    </div>
    <c:if test="${param.added == '1'}"><div class="alert alert-ok">Project added to your profile 🎉</div></c:if>
    <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}"/></div></c:if>

    <div class="card">
      <h3 style="margin-bottom:6px">Add a project</h3>
      <div class="hint">Projects are proof of your skills. Employers can see them on your public profile.</div>
      <form method="post" action="${pageContext.request.contextPath}/student/projects"><input type="hidden" name="_csrf" value="${csrf}">
        <input type="hidden" name="action" value="add">
        <label for="title">Project title *</label>
        <input id="title" name="title" maxlength="100" required placeholder="e.g. Student Job Portal" value="<c:out value='${fTitle}'/>">
        <label for="description">What does it do? *</label>
        <textarea id="description" name="description" rows="4" maxlength="600" required placeholder="A short description of the project and your role"><c:out value="${fDesc}"/></textarea>
        <label>Technologies used * (pick up to 8)</label>
        <%@ include file="_skill_picker.jspf" %>
        <label for="link">GitHub / live link (optional)</label>
        <input id="link" name="link" maxlength="300" placeholder="https://github.com/your-name/project" value="<c:out value='${fLink}'/>">
        <button class="btn" type="submit" style="margin-top:20px">Add project</button>
      </form>
    </div>

    <div class="card">
      <h3 style="margin-bottom:10px">Your projects (${fn:length(projects)})</h3>
      <c:choose>
        <c:when test="${empty projects}"><div class="empty">No projects yet. Add your first one above 🚀</div></c:when>
        <c:otherwise>
          <div class="project-grid">
            <c:forEach var="p" items="${projects}">
              <div class="project-card">
                <h4><c:out value="${p.title}"/></h4>
                <p><c:out value="${p.description}"/></p>
                <div><c:forTokens var="tk" items="${p.techTags}" delims=","><span class="chip"><c:out value="${tk}"/></span></c:forTokens></div>
                <div class="actions">
                  <c:if test="${not empty p.link}"><a class="btn btn-outline btn-sm" href="<c:out value='${p.link}'/>" target="_blank" rel="noopener noreferrer">Open ↗</a></c:if>
                  <form method="post" action="${pageContext.request.contextPath}/student/projects" onsubmit="return confirm('Delete this project?')"><input type="hidden" name="_csrf" value="${csrf}">
                    <input type="hidden" name="action" value="delete"><input type="hidden" name="id" value="${p.id}">
                    <button class="btn btn-red btn-sm" type="submit">Delete</button>
                  </form>
                </div>
              </div>
            </c:forEach>
          </div>
        </c:otherwise>
      </c:choose>
    </div>
  </main>
</div>
</body>
</html>
