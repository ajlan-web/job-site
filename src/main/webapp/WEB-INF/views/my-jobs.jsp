<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<!DOCTYPE html>
<html lang="${lang}" data-theme="${theme}" data-accent="${accent}" data-size="${textSize}">
<head>
  <%@ include file="/WEB-INF/views/_head.jspf" %>
  <title>My Jobs – JobSite</title>
</head>
<body>
<c:set var="active" value="jobs"/>
<div class="layout">
  <%@ include file="_sidebar_employer.jspf" %>
  <main class="main">
    <div class="topbar">
      <h1>${t['nav.myJobs']}</h1>
      <a class="btn btn-accent btn-sm" href="${pageContext.request.contextPath}/employer/post-job">+ Post a job</a>
    </div>
    <c:if test="${param.posted == '1'}"><div class="alert alert-ok">${t['job.live']}</div></c:if>
    <c:if test="${param.updated == '1'}"><div class="alert alert-ok">${t['job.updated']}</div></c:if>
    <div class="card">
      <c:choose>
        <c:when test="${empty jobs}">
          <div class="empty">You haven't posted any job yet. Post your first one! 🚀</div>
        </c:when>
        <c:otherwise>
          <div class="table-wrap">
          <table class="tbl">
            <tr><th>Job</th><th>Salary</th><th>Last date</th><th>Applicants</th><th>Status</th><th>Actions</th></tr>
            <c:forEach var="j" items="${jobs}">
              <tr>
                <td><b><c:out value="${j.title}"/></b><div class="sub">${j.typeLabel} · <c:out value="${j.location}"/></div></td>
                <td>${j.salaryLabel}</td>
                <td>${j.lastDate}</td>
                <td>${j.applicantCount}</td>
                <td><span class="badge ${j.expired ? 'b-red' : 'b-green'}">${j.expired ? 'Expired' : 'Active'}</span></td>
                <td>
                  <div class="actions">
                    <a class="btn btn-sm" href="${pageContext.request.contextPath}/employer/applicants?jobId=${j.id}">${t['table.applicants']}</a>
                    <a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/employer/post-job?id=${j.id}">✏️ ${t['job.edit']}</a>
                    <c:if test="${not j.expired}">
                      <form method="post" action="${pageContext.request.contextPath}/employer/jobs" onsubmit="return confirm('Close this job now? Students will no longer be able to apply.')"><input type="hidden" name="_csrf" value="${csrf}">
                        <input type="hidden" name="action" value="close"><input type="hidden" name="id" value="${j.id}">
                        <button class="btn btn-gray btn-sm" type="submit">Close</button>
                      </form>
                    </c:if>
                    <form method="post" action="${pageContext.request.contextPath}/employer/jobs" onsubmit="return confirm('Delete this job and all its applications?')"><input type="hidden" name="_csrf" value="${csrf}">
                      <input type="hidden" name="action" value="delete"><input type="hidden" name="id" value="${j.id}">
                      <button class="btn btn-red btn-sm" type="submit">Delete</button>
                    </form>
                  </div>
                </td>
              </tr>
            </c:forEach>
          </table>
          </div>
        </c:otherwise>
      </c:choose>
    </div>
  </main>
</div>
</body>
</html>
