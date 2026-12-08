<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<!DOCTYPE html>
<html lang="${lang}" data-theme="${theme}" data-accent="${accent}" data-size="${textSize}">
<head>
  <%@ include file="/WEB-INF/views/_head.jspf" %>
  <title>Feed – JobSite</title>
</head>
<body>
<c:set var="active" value="feed"/>
<c:set var="tlist" value="${thoughts}"/>
<div class="layout">
  <%@ include file="_nav.jspf" %>
  <main class="main">
    <div class="topbar">
      <h1>${t['feed.title']}</h1>
      <span class="who">${t['feed.sub']}</span>
    </div>
    <div class="feed-cols">
      <div>
        <div class="card compose">
          <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}"/></div></c:if>
          <form method="post" action="${pageContext.request.contextPath}/feed"><input type="hidden" name="_csrf" value="${csrf}">
            <input type="hidden" name="action" value="post">
            <textarea name="content" id="thoughtText" rows="3" maxlength="280" required
              placeholder="${t['feed.placeholder']}"><c:out value="${draft}"/></textarea>
            <div class="compose-foot">
              <span class="counter" id="counter">280</span>
              <button class="btn btn-sm" type="submit">${t['feed.post']}</button>
            </div>
          </form>
        </div>

        <c:if test="${not empty tag}">
          <div class="alert alert-ok">${t['feed.showing']} <b>#<c:out value="${tag}"/></b> · <a href="${pageContext.request.contextPath}/feed">${t['feed.showAll']}</a></div>
        </c:if>

        <div class="pill-tabs">
          <a class="${view != 'following' && empty tag ? 'on' : ''}" href="${pageContext.request.contextPath}/feed">🌍 ${t['feed.all']}</a>
          <a class="${view == 'following' ? 'on' : ''}" href="${pageContext.request.contextPath}/feed?view=following">👥 ${t['feed.following']}</a>
          <a href="${pageContext.request.contextPath}/people">+ ${t['feed.findPeople']}</a>
        </div>
        <div class="card">
          <%@ include file="_thoughts.jspf" %>
        </div>
      </div>

      <aside>
        <div class="card">
          <h3 style="margin-bottom:10px"><svg class="ic" viewBox="0 0 24 24"><polyline points="22 7 13.5 15.5 8.5 10.5 2 17"/><polyline points="16 7 22 7 22 13"/></svg>${t['feed.trending']}</h3>
          <c:choose>
            <c:when test="${empty trending}"><div class="hint">${t['feed.noTags']}</div></c:when>
            <c:otherwise>
              <c:forEach var="e" items="${trending}">
                <a class="trend" href="${pageContext.request.contextPath}/feed?tag=${e.key}">#<c:out value="${e.key}"/> <span>${e.value}</span></a>
              </c:forEach>
            </c:otherwise>
          </c:choose>
        </div>
      </aside>
    </div>
  </main>
</div>
<script>
  (function(){
    var t=document.getElementById('thoughtText'), c=document.getElementById('counter');
    function upd(){ var left=280-t.value.length; c.textContent=left; c.style.color= left<20 ? '#DC2626' : ''; }
    t.addEventListener('input', upd); upd();
  })();
</script>
</body>
</html>
