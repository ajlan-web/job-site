<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<!DOCTYPE html>
<html lang="${lang}" data-theme="${theme}" data-accent="${accent}" data-size="${textSize}">
<head>
  <%@ include file="/WEB-INF/views/_head.jspf" %>
  <title>Dashboard – JobSite</title>
</head>
<body>
<c:set var="active" value="home"/>
<div class="layout">
  <%@ include file="_sidebar_employer.jspf" %>
  <main class="main">
    <div class="welcome">
      <div>
        <h1><c:out value="${sessionScope.user.companyName}"/></h1>
        <p>${t['dash.employerSub']}</p>
      </div>
      <a class="btn btn-light" href="${pageContext.request.contextPath}/employer/post-job">${t['nav.post']}</a>
    </div>
    <c:if test="${!sessionScope.user.profileDone}">
      <div class="alert alert-warn">📝 ${t['dash.finishProfile']} <a href="${pageContext.request.contextPath}/welcome"><b>${t['dash.finishBtn']} →</b></a></div>
    </c:if>
    <div class="stats">
      <div class="stat"><div class="num">${activeJobs}</div><div class="lbl">${t['dash.activeJobs']}</div></div>
      <div class="stat"><div class="num">${totalApplicants}</div><div class="lbl">${t['dash.totalApplicants']}</div></div>
      <div class="stat"><div class="num">${shortlisted}</div><div class="lbl">${t['dash.shortlisted']}</div></div>
    </div>
    <div class="card">
      <div class="page-head">
        <h3>${t['dash.recentJobs']}</h3>
        <a class="btn btn-accent btn-sm" href="${pageContext.request.contextPath}/employer/post-job">+ ${t['nav.post']}</a>
      </div>
      <c:choose>
        <c:when test="${empty recentJobs}">
          <div class="empty">${t['dash.noPosted']}</div>
        </c:when>
        <c:otherwise>
          <div class="table-wrap">
          <table class="tbl">
            <tr><th>${t['table.job']}</th><th>${t['table.salary']}</th><th>${t['table.lastDate']}</th><th>${t['table.applicants']}</th><th>${t['table.status']}</th><th></th></tr>
            <c:forEach var="j" items="${recentJobs}">
              <tr>
                <td><b><c:out value="${j.title}"/></b><div class="sub">${j.typeLabel} · <c:out value="${j.location}"/></div></td>
                <td>${j.salaryLabel}</td>
                <td>${j.lastDate}</td>
                <td>${j.applicantCount}</td>
                <td><span class="badge ${j.expired ? 'b-red' : 'b-green'}">${j.expired ? t['status.expired'] : t['status.active']}</span></td>
                <td><a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/employer/applicants?jobId=${j.id}">${t['dash.viewApplicants']}</a></td>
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
