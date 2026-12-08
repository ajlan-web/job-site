<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<!DOCTYPE html>
<html lang="${lang}" data-theme="${theme}" data-accent="${accent}" data-size="${textSize}">
<head>
  <%@ include file="/WEB-INF/views/_head.jspf" %>
  <title><c:out value="${job.title}"/> – JobSite</title>
</head>
<body>
<c:set var="active" value="jobs"/>
<div class="layout">
  <%@ include file="_sidebar_student.jspf" %>
  <main class="main">
    <a class="back" href="${pageContext.request.contextPath}/student/jobs">← Back to Browse Jobs</a>

    <div class="card">
      <div class="page-head" style="margin-bottom:0">
        <div>
          <h2><c:out value="${job.title}"/></h2>
          <div class="sub" style="color:var(--muted)"><c:out value="${job.companyName}"/></div>
        </div>
        <span class="badge ${job.expired ? 'b-red' : 'b-green'}">${job.deadlineLabel}</span>
      </div>
      <div class="job-meta">
        <span>${job.typeLabel}</span><span><svg class="ic" viewBox="0 0 24 24"><path d="M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0Z"/><circle cx="12" cy="10" r="3"/></svg> <c:out value="${job.location}"/></span>
        <span>Last date: ${job.lastDate}</span>
      </div>
      <div class="salary" style="margin-top:12px">${job.salaryLabel}</div>

      <h3 style="margin-top:20px;font-size:16px">About the job</h3>
      <p class="desc"><c:out value="${job.description}"/></p>
    </div>

    <div class="card">
      <div class="page-head"><h3>Your skill match</h3><b style="font-size:22px;color:var(--primary)">${job.matchPercent}%</b></div>
      <div class="matchbar"><span style="width:${job.matchPercent}%"></span></div>
      <div class="two-col">
        <div>
          <div class="hint" style="margin:0 0 6px">✅ Skills you have</div>
          <c:forEach var="sk" items="${job.matchedSkills}"><span class="chip have"><c:out value="${sk}"/></span></c:forEach>
          <c:if test="${empty job.matchedSkills}"><span class="hint">None yet</span></c:if>
        </div>
        <div>
          <div class="hint" style="margin:0 0 6px">📚 Skills to learn</div>
          <c:forEach var="sk" items="${job.missingSkills}"><span class="chip"><c:out value="${sk}"/></span></c:forEach>
          <c:if test="${empty job.missingSkills}"><span class="hint">You have all required skills 🎉</span></c:if>
        </div>
      </div>
      <c:if test="${empty sessionScope.user.skills}">
        <div class="alert alert-warn" style="margin-top:14px">Add your skills in <a href="${pageContext.request.contextPath}/student/profile"><b>My Profile</b></a> to get a real match %.</div>
      </c:if>
    </div>

    <div class="card" id="apply">
      <h3 style="margin-bottom:10px">Apply</h3>
      <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}"/></div></c:if>
      <c:choose>
        <c:when test="${job.applied}">
          <div class="alert alert-ok">You have already applied to this job ✅ &nbsp;
            <a href="${pageContext.request.contextPath}/student/applications"><b>Track your application →</b></a></div>
        </c:when>
        <c:when test="${job.expired}">
          <div class="alert alert-error">This job has expired. Applications are closed.</div>
        </c:when>
        <c:otherwise>
          <form method="post" action="${pageContext.request.contextPath}/student/job"><input type="hidden" name="_csrf" value="${csrf}">
            <input type="hidden" name="id" value="${job.id}">
            <label for="note">Short note to the employer (optional)</label>
            <textarea id="note" name="note" rows="4" maxlength="500" placeholder="Why are you a good fit?"><c:out value="${note}"/></textarea>
            <div class="hint">Max 500 characters. Your skill match (${job.matchPercent}%) is saved with your application.</div>
            <button class="btn btn-accent" type="submit" style="margin-top:16px">Submit application</button>
          </form>
        </c:otherwise>
      </c:choose>
    </div>
  </main>
</div>
</body>
</html>
