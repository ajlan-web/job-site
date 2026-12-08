<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<!DOCTYPE html>
<html lang="${lang}" data-theme="${theme}" data-accent="${accent}" data-size="${textSize}">
<head>
  <%@ include file="/WEB-INF/views/_head.jspf" %>
  <title>${t['nav.people']} – JobSite</title>
</head>
<body>
<c:set var="active" value="people"/>
<c:set var="cp" value="${pageContext.request.contextPath}"/>
<div class="layout">
  <%@ include file="_nav.jspf" %>
  <main class="main narrow">
    <div class="topbar">
      <h1>
        <c:choose>
          <c:when test="${tab == 'followers' || tab == 'following'}"><a class="back-inline" href="${cp}/profile?id=${owner.id}">←</a> <c:out value="${owner.displayName}"/></c:when>
          <c:otherwise>${t['nav.people']}</c:otherwise>
        </c:choose>
      </h1>
    </div>

    <div class="pill-tabs">
      <c:choose>
        <c:when test="${tab == 'followers' || tab == 'following'}">
          <a class="${tab == 'followers' ? 'on' : ''}" href="${cp}/people?tab=followers&amp;id=${owner.id}">${t['profile.followers']}</a>
          <a class="${tab == 'following' ? 'on' : ''}" href="${cp}/people?tab=following&amp;id=${owner.id}">${t['profile.following']}</a>
        </c:when>
        <c:otherwise>
          <a class="${tab == 'search' ? 'on' : ''}" href="${cp}/people">🔎 ${t['people.discover']}</a>
          <a class="${tab == 'requests' ? 'on' : ''}" href="${cp}/people?tab=requests">📨 ${t['people.requests']}<c:if test="${requestCount > 0}"> <i class="dot-badge static">${requestCount}</i></c:if></a>
          <a href="${cp}/people?tab=followers">${t['profile.followers']}</a>
          <a href="${cp}/people?tab=following">${t['profile.following']}</a>
        </c:otherwise>
      </c:choose>
    </div>

    <c:if test="${tab == 'search'}">
      <form class="search-bar card" method="get" action="${cp}/people">
        <svg class="ic" viewBox="0 0 24 24"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/></svg>
        <input name="q" value="<c:out value='${q}'/>" placeholder="${t['people.searchPh']}" maxlength="60" autofocus>
        <button class="btn btn-sm" type="submit">${t['common.search']}</button>
      </form>
      <h3 class="list-title">${empty q ? t['people.suggested'] : t['people.results']}</h3>
    </c:if>

    <div class="card people-list">
      <c:choose>
        <c:when test="${empty people}">
          <div class="empty">${tab == 'requests' ? t['people.noRequests'] : t['people.none']}</div>
        </c:when>
        <c:otherwise>
          <c:forEach var="p" items="${people}">
            <div class="person">
              <a href="${cp}/profile?id=${p.id}" class="ring ${p.openToWork ? 'ring-open' : ''} ring-sm"><ui:avatar uid="${p.id}" ver="${p.photoVer}" initial="${p.initial}"/></a>
              <div class="person-info">
                <a href="${cp}/profile?id=${p.id}"><b><c:out value="${p.displayName}"/></b></a>
                <c:if test="${p.privateAccount}"> <span title="${t['profile.privateAccount']}">🔒</span></c:if>
                <div class="hint">
                  <c:if test="${not empty p.username}">@<c:out value="${p.username}"/> · </c:if>${p.employer ? t['role.employer'] : t['role.student']}<c:if test="${not empty p.city}"> · <c:out value="${p.city}"/></c:if>
                </div>
                <c:if test="${not empty p.headline}"><div class="person-head"><c:out value="${p.headline}"/></div></c:if>
              </div>
              <div class="actions">
                <c:choose>
                  <c:when test="${tab == 'requests'}">
                    <form method="post" action="${cp}/people"><input type="hidden" name="_csrf" value="${csrf}"><input type="hidden" name="action" value="accept"><input type="hidden" name="id" value="${p.id}"><input type="hidden" name="back" value="/people?tab=requests"><button class="btn btn-sm" type="submit">${t['follow.accept']}</button></form>
                    <form method="post" action="${cp}/people"><input type="hidden" name="_csrf" value="${csrf}"><input type="hidden" name="action" value="decline"><input type="hidden" name="id" value="${p.id}"><input type="hidden" name="back" value="/people?tab=requests"><button class="btn btn-gray btn-sm" type="submit">${t['follow.decline']}</button></form>
                  </c:when>
                  <c:when test="${p.id == sessionScope.user.id}"><span class="hint">${t['people.you']}</span></c:when>
                  <c:otherwise>
                    <c:set var="fid" value="${p.id}"/><c:set var="fstatus" value="${p.followStatus}"/>
                    <%@ include file="_follow_btn.jspf" %>
                    <c:if test="${tab == 'followers' && owner.id == sessionScope.user.id}">
                      <form method="post" action="${cp}/people"><input type="hidden" name="_csrf" value="${csrf}"><input type="hidden" name="action" value="remove"><input type="hidden" name="id" value="${p.id}"><input type="hidden" name="back" value="<c:out value='${backPath}'/>"><button class="link-btn" type="submit">${t['follow.remove']}</button></form>
                    </c:if>
                  </c:otherwise>
                </c:choose>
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
