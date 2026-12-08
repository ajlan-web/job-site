<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="${lang}" data-theme="${theme}" data-accent="${accent}" data-size="${textSize}">
<head>
  <%@ include file="/WEB-INF/views/_head.jspf" %>
  <title>Applicants – JobSite</title>
</head>
<body>
<c:set var="active" value="jobs"/>
<div class="layout">
  <%@ include file="_sidebar_employer.jspf" %>
  <main class="main">
    <a class="back" href="${pageContext.request.contextPath}/employer/jobs">← Back to My Jobs</a>
    <div class="card">
      <div class="page-head" style="margin-bottom:0">
        <h2><c:out value="${job.title}"/></h2>
        <span class="badge ${job.expired ? 'b-red' : 'b-green'}">${job.expired ? 'Expired' : 'Active'}</span>
      </div>
      <div class="job-meta">
        <span>${job.typeLabel}</span><span><svg class="ic" viewBox="0 0 24 24"><path d="M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0Z"/><circle cx="12" cy="10" r="3"/></svg> <c:out value="${job.location}"/></span>
        <span>${job.salaryLabel}</span><span>Last date: ${job.lastDate}</span>
      </div>
      <div style="margin-top:10px">
        <c:forTokens var="sk" items="${job.requiredSkills}" delims=",">
          <span class="chip"><c:out value="${sk}"/></span>
        </c:forTokens>
      </div>
    </div>

    <div class="card">
      <div class="page-head"><h3>Applicants (${applicantTotal})</h3><span class="hint">Best skill match first</span></div>
      <c:choose>
        <c:when test="${empty applicants}">
          <div class="empty">No applications yet. Students will appear here when they apply.</div>
        </c:when>
        <c:otherwise>
          <c:forEach var="a" items="${applicants}">
            <div class="applicant">
              <div class="info">
                <div class="app-who"><a href="${pageContext.request.contextPath}/profile?id=${a.studentId}" class="ring ring-sm ${a.studentOpenToWork ? 'ring-open' : ''}"><ui:avatar uid="${a.studentId}" ver="${a.studentPhotoVer}" initial="${fn:substring(a.studentName,0,1)}"/></a>
                <div><h4><a href="${pageContext.request.contextPath}/profile?id=${a.studentId}"><c:out value="${a.studentName}"/></a> <span class="hint">· view profile &amp; projects</span>
                  <c:if test="${a.studentOpenToWork}"><span class="badge b-green">#OpenToWork</span></c:if></h4>
                  <c:if test="${not empty a.studentHeadline}"><div class="hint"><c:out value="${a.studentHeadline}"/></div></c:if></div></div>
                <div class="sub" style="color:#6B7280;font-size:13px">Applied on ${a.appliedLabel}</div>
                <div style="margin-top:8px">
                  <c:choose>
                    <c:when test="${empty a.studentSkills}"><span class="hint">No skills added</span></c:when>
                    <c:otherwise>
                      <c:forTokens var="sk" items="${a.studentSkills}" delims=",">
                        <span class="chip"><c:out value="${sk}"/></span>
                      </c:forTokens>
                    </c:otherwise>
                  </c:choose>
                </div>
                <c:if test="${not empty a.note}"><div class="note">“<c:out value="${a.note}"/>”</div></c:if>
              </div>
              <div class="side">
                <div style="display:flex;justify-content:space-between;font-size:13px">
                  <span>Skill match</span><b>${a.matchPercent}%</b>
                </div>
                <div class="matchbar"><span style="width:${a.matchPercent}%"></span></div>
                <div style="margin-bottom:10px"><span class="badge ${a.badgeClass}">${a.statusLabel}</span></div>
                <c:choose>
                  <c:when test="${a.contactVisible}">
                    <div class="contact">📧 <c:out value="${a.studentEmail}"/><br>
                      <c:if test="${not empty a.studentPhone}">📞 <c:out value="${a.studentPhone}"/></c:if></div>
                  </c:when>
                  <c:otherwise>
                    <div class="contact locked">🔒 Contact details unlock after you shortlist</div>
                  </c:otherwise>
                </c:choose>
                <form method="post" action="${pageContext.request.contextPath}/employer/applicants" class="actions"><input type="hidden" name="_csrf" value="${csrf}">
                  <input type="hidden" name="appId" value="${a.id}">
                  <input type="hidden" name="jobId" value="${job.id}">
                  <c:if test="${a.status != 'SHORTLISTED' && a.status != 'SELECTED'}">
                    <button class="btn btn-green btn-sm" name="status" value="SHORTLISTED" type="submit">Shortlist</button>
                  </c:if>
                  <c:if test="${a.status == 'SHORTLISTED'}">
                    <button class="btn btn-sm" name="status" value="SELECTED" type="submit">Select</button>
                  </c:if>
                  <c:if test="${a.status != 'REJECTED' && a.status != 'SELECTED'}">
                    <button class="btn btn-red btn-sm" name="status" value="REJECTED" type="submit">Reject</button>
                  </c:if>
                </form>
              </div>
            </div>
          </c:forEach>
        </c:otherwise>
      </c:choose>
    </div>
  </main>
</div>
</body>
</html>
