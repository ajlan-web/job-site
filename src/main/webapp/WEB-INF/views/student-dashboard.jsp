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
  <%@ include file="_sidebar_student.jspf" %>
  <main class="main">
    <div class="welcome">
      <div>
        <h1>${t['dash.hi']}, <c:out value="${sessionScope.user.name}"/> 👋</h1>
        <p>${t['dash.studentSub']}</p>
      </div>
      <a class="btn btn-light" href="${pageContext.request.contextPath}/student/jobs">${t['dash.browse']}</a>
    </div>

    <c:if test="${!sessionScope.user.profileDone}">
      <div class="alert alert-warn">📝 ${t['dash.finishProfile']} <a href="${pageContext.request.contextPath}/welcome"><b>${t['dash.finishBtn']} →</b></a></div>
    </c:if>
    <c:if test="${sessionScope.user.profileDone && empty sessionScope.user.skills}">
      <div class="alert alert-warn">
        ⚠️ ${t['dash.noSkills']}
        <a href="${pageContext.request.contextPath}/student/profile"><b>${t['dash.addSkills']} →</b></a>
      </div>
    </c:if>

    <div class="stats">
      <div class="stat"><div class="num">${appliedCount}</div><div class="lbl">${t['dash.applied']}</div></div>
      <div class="stat"><div class="num">${shortlistedCount}</div><div class="lbl">${t['dash.shortlisted']}</div></div>
      <div class="stat"><div class="num">${selectedCount}</div><div class="lbl">${t['dash.selected']}</div></div>
    </div>

    <div class="card">
      <div class="page-head">
        <h3>${t['dash.recommended']}</h3>
        <a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/student/jobs">${t['dash.browseAll']}</a>
      </div>
      <c:choose>
        <c:when test="${empty recommended}">
          <div class="empty">${t['dash.noJobs']}</div>
        </c:when>
        <c:otherwise>
          <div class="table-wrap">
          <table class="tbl">
            <tr><th>${t['table.job']}</th><th>${t['table.salary']}</th><th>${t['table.deadline']}</th><th>${t['table.match']}</th><th></th></tr>
            <c:forEach var="j" items="${recommended}">
              <tr>
                <td><b><c:out value="${j.title}"/></b><c:if test="${j.prefMatch}"> <span class="chip have">⭐ ${t['dash.prefMatch']}</span></c:if>
                  <div class="sub"><c:out value="${j.companyName}"/> · ${j.typeLabel} · <c:out value="${j.location}"/></div></td>
                <td>${j.salaryLabel}</td>
                <td>${j.deadlineLabel}</td>
                <td style="min-width:120px"><b>${j.matchPercent}%</b>
                  <div class="matchbar" style="margin:4px 0 0"><span style="width:${j.matchPercent}%"></span></div></td>
                <td><a class="btn btn-sm" href="${pageContext.request.contextPath}/student/job?id=${j.id}">${t['common.view']}</a></td>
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
