<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<!DOCTYPE html>
<html lang="${lang}" data-theme="${theme}" data-accent="${accent}" data-size="${textSize}">
<head>
  <%@ include file="/WEB-INF/views/_head.jspf" %>
  <title>My Applications – JobSite</title>
</head>
<body>
<c:set var="active" value="apps"/>
<div class="layout">
  <%@ include file="_sidebar_student.jspf" %>
  <main class="main">
    <div class="topbar">
      <h1>${t['apps.title']}</h1>
      <a class="btn btn-accent btn-sm" href="${pageContext.request.contextPath}/student/jobs"><svg class="ic" viewBox="0 0 24 24"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/></svg>Browse jobs</a>
    </div>
    <c:if test="${param.applied == '1'}"><div class="alert alert-ok">Application submitted! 🎉 You can track it below.</div></c:if>

    <c:choose>
      <c:when test="${empty applications}">
        <div class="card"><div class="empty">You haven't applied to any job yet. Find your first one! 🚀</div></div>
      </c:when>
      <c:otherwise>
        <c:forEach var="a" items="${applications}">
          <div class="card app-card">
            <div class="page-head" style="margin-bottom:6px">
              <div>
                <h3><a href="${pageContext.request.contextPath}/student/job?id=${a.jobId}"><c:out value="${a.jobTitle}"/></a></h3>
                <div class="sub" style="color:var(--muted);font-size:13px"><c:out value="${a.companyName}"/> · ${a.typeLabel} · <c:out value="${a.jobLocation}"/></div>
              </div>
              <span class="badge ${a.badgeClass}">${a.statusLabel}</span>
            </div>
            <div class="job-meta">
              <span>${a.salaryLabel}</span><span>Applied on ${a.appliedLabel}</span><span>Skill match: <b>${a.matchPercent}%</b></span>
            </div>

            <div class="tracker">
              <div class="tstep done ${a.step == 1 ? 'current' : ''}"><span class="dot">✓</span><small>Applied</small></div>
              <div class="tstep ${a.step >= 2 ? 'done' : ''} ${a.step == 2 ? 'current' : ''}"><span class="dot">${a.step >= 2 ? '✓' : '2'}</span><small>Viewed</small></div>
              <div class="tstep ${(a.step >= 3 and not a.rejected) ? 'done' : ''} ${a.step == 3 ? 'current' : ''}"><span class="dot">${(a.step >= 3 and not a.rejected) ? '✓' : '3'}</span><small>Shortlisted</small></div>
              <div class="tstep ${a.status == 'SELECTED' ? 'done' : ''} ${a.rejected ? 'bad' : ''}">
                <span class="dot">${a.status == 'SELECTED' ? '✓' : (a.rejected ? '✕' : '4')}</span>
                <small>${a.status == 'SELECTED' ? 'Selected' : (a.rejected ? 'Rejected' : 'Decision')}</small>
              </div>
            </div>

            <div class="status-msg">
              <c:choose>
                <c:when test="${a.status == 'APPLIED'}">⏳ Waiting. The employer has not opened your application yet.</c:when>
                <c:when test="${a.status == 'VIEWED'}">👀 The employer has viewed your application.</c:when>
                <c:when test="${a.status == 'SHORTLISTED'}">🎉 You are shortlisted! Your email and phone are now visible to the employer.</c:when>
                <c:when test="${a.status == 'SELECTED'}">🏆 Congratulations, you are selected!</c:when>
                <c:otherwise>Not selected this time. Keep applying, the next one could be yours 💪</c:otherwise>
              </c:choose>
            </div>
            <c:if test="${not empty a.note}"><div class="note-box">Your note: “<c:out value="${a.note}"/>”</div></c:if>
          </div>
        </c:forEach>
      </c:otherwise>
    </c:choose>
  </main>
</div>
</body>
</html>
