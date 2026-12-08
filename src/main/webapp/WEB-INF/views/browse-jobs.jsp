<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="${lang}" data-theme="${theme}" data-accent="${accent}" data-size="${textSize}">
<head>
  <%@ include file="/WEB-INF/views/_head.jspf" %>
  <title>Browse Jobs – JobSite</title>
</head>
<body>
<c:set var="active" value="jobs"/>
<div class="layout">
  <%@ include file="_sidebar_student.jspf" %>
  <main class="main">
    <div class="topbar">
      <h1>${t['browse.title']}</h1>
      <span class="who">${fn:length(jobs)} job(s) found</span>
    </div>

    <form class="card filters" method="get" action="${pageContext.request.contextPath}/student/jobs">
      <div>
        <label for="q">Search</label>
        <input id="q" name="q" placeholder="Title, skill or company" value="<c:out value='${q}'/>">
      </div>
      <div>
        <label for="type">Type</label>
        <select id="type" name="type">
          <option value="">All types</option>
          <option value="INTERNSHIP" ${type == 'INTERNSHIP' ? 'selected' : ''}>Internship</option>
          <option value="FULL_TIME" ${type == 'FULL_TIME' ? 'selected' : ''}>Full-time</option>
          <option value="PART_TIME" ${type == 'PART_TIME' ? 'selected' : ''}>Part-time</option>
        </select>
      </div>
      <div>
        <label for="location">Location</label>
        <input id="location" name="location" placeholder="e.g. Pune" value="<c:out value='${location}'/>">
      </div>
      <div>
        <label for="minSalary">Min salary (₹/month)</label>
        <input id="minSalary" name="minSalary" type="number" min="0" step="1000" placeholder="e.g. 10000" value="<c:out value='${minSalary}'/>">
      </div>
      <div>
        <label for="sort">Sort by</label>
        <select id="sort" name="sort">
          <option value="">Newest</option>
          <option value="match" ${sort == 'match' ? 'selected' : ''}>Best skill match</option>
          <option value="salary" ${sort == 'salary' ? 'selected' : ''}>Highest salary</option>
        </select>
      </div>
      <div class="filter-actions">
        <label class="check"><input type="checkbox" name="expired" value="1" ${includeExpired ? 'checked' : ''}> Show expired too</label>
        <div class="actions">
          <button class="btn btn-sm" type="submit">Apply filters</button>
          <a class="btn btn-gray btn-sm" href="${pageContext.request.contextPath}/student/jobs">Reset</a>
        </div>
      </div>
    </form>

    <c:if test="${empty sessionScope.user.skills}">
      <div class="alert alert-warn">⚠️ Add your skills in <a href="${pageContext.request.contextPath}/student/profile"><b>My Profile</b></a> to see your skill match %.</div>
    </c:if>

    <c:choose>
      <c:when test="${empty jobs}">
        <div class="card"><div class="empty">No jobs match your filters. Try changing or resetting them.</div></div>
      </c:when>
      <c:otherwise>
        <div class="job-grid">
          <c:forEach var="j" items="${jobs}">
            <div class="job-card ${j.expired ? 'is-expired' : ''}">
              <div class="jc-head">
                <div>
                  <h4><c:out value="${j.title}"/></h4>
                  <div class="sub"><c:out value="${j.companyName}"/></div>
                </div>
                <span class="badge ${j.expired ? 'b-red' : 'b-green'}">${j.deadlineLabel}</span>
              </div>
              <div class="job-meta">
                <span>${j.typeLabel}</span><span><svg class="ic" viewBox="0 0 24 24"><path d="M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0Z"/><circle cx="12" cy="10" r="3"/></svg> <c:out value="${j.location}"/></span>
              </div>
              <div class="salary">${j.salaryLabel}</div>
              <div class="jc-skills">
                <c:forEach var="sk" items="${j.matchedSkills}"><span class="chip have">✓ <c:out value="${sk}"/></span></c:forEach>
                <c:forEach var="sk" items="${j.missingSkills}"><span class="chip"><c:out value="${sk}"/></span></c:forEach>
              </div>
              <div class="jc-foot">
                <div class="jc-match">
                  <div style="display:flex;justify-content:space-between;font-size:13px"><span>Skill match</span><b>${j.matchPercent}%</b></div>
                  <div class="matchbar" style="margin-bottom:0"><span style="width:${j.matchPercent}%"></span></div>
                </div>
                <div class="actions">
                  <a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/student/job?id=${j.id}">Details</a>
                  <c:choose>
                    <c:when test="${j.applied}"><span class="badge b-blue">Applied ✓</span></c:when>
                    <c:when test="${j.expired}"><span class="badge b-red">Closed</span></c:when>
                    <c:otherwise><a class="btn btn-accent btn-sm" href="${pageContext.request.contextPath}/student/job?id=${j.id}#apply">Apply</a></c:otherwise>
                  </c:choose>
                </div>
              </div>
            </div>
          </c:forEach>
        </div>
      </c:otherwise>
    </c:choose>
  </main>
</div>
</body>
</html>
