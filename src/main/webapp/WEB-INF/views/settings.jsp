<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<!DOCTYPE html>
<html lang="${lang}" data-theme="${theme}" data-accent="${accent}" data-size="${textSize}">
<head>
  <%@ include file="/WEB-INF/views/_head.jspf" %>
  <title>${t['nav.settings']} – JobSite</title>
</head>
<body>
<c:set var="active" value="settings"/>
<c:set var="cp" value="${pageContext.request.contextPath}"/>
<c:set var="u" value="${sessionScope.user}"/>
<div class="layout">
  <%@ include file="_nav.jspf" %>
  <main class="main">
    <div class="topbar"><h1>${t['nav.settings']}</h1><span class="who">${t['settings.sub']}</span></div>

    <div class="settings-cols">
      <aside class="settings-nav card">
        <a href="#profile">👤 ${t['settings.profile']}</a>
        <a href="#appearance">🎨 ${t['settings.appearance']}</a>
        <a href="#language">🌐 ${t['settings.language']}</a>
        <a href="#privacy">🔒 ${t['settings.privacy']}</a>
        <c:if test="${u.student}"><a href="#job">💼 ${t['settings.job']}</a></c:if>
        <a href="#password">🔑 ${t['settings.password']}</a>
        <a href="#delete" class="danger-link">🗑️ ${t['settings.delete']}</a>
      </aside>

      <div class="settings-body">
        <c:if test="${not empty param.saved}"><div class="alert alert-ok">${t['settings.saved']}</div></c:if>
        <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}"/></div></c:if>

        <%-- profile shortcut --%>
        <section class="card set-card" id="profile">
          <div class="set-profile">
            <ui:avatar uid="${u.id}" ver="${u.photoVer}" initial="${u.initial}" size="big"/>
            <div class="grow">
              <h3><c:out value="${u.displayName}"/></h3>
              <div class="hint"><c:if test="${not empty u.username}">@<c:out value="${u.username}"/> · </c:if><c:out value="${u.email}"/></div>
              <div class="matchbar" style="margin-top:10px"><span style="width:${u.completion}%"></span></div>
              <div class="hint">${t['profile.strength']}: ${u.completion}%</div>
            </div>
            <a class="btn btn-sm" href="${cp}/welcome">${t['profile.edit']}</a>
          </div>
        </section>

        <%-- appearance --%>
        <section class="card set-card" id="appearance">
          <h3>🎨 ${t['settings.appearance']}</h3>
          <form method="post" action="${cp}/settings"><input type="hidden" name="_csrf" value="${csrf}">
            <input type="hidden" name="section" value="appearance">
            <label>${t['settings.theme']}</label>
            <div class="seg">
              <c:forEach var="th" items="${themes}">
                <label class="seg-opt"><input type="radio" name="theme" value="${th}" ${u.theme == th ? 'checked' : ''}><span>${th == 'light' ? '☀️' : th == 'dark' ? '🌙' : '💻'} ${t['theme.'+=th]}</span></label>
              </c:forEach>
            </div>
            <label>${t['settings.accent']}</label>
            <div class="swatches">
              <c:forEach var="a" items="${accents}">
                <label class="swatch sw-${a}" title="${t['accent.'+=a]}"><input type="radio" name="accent" value="${a}" ${u.accent == a ? 'checked' : ''}><span></span></label>
              </c:forEach>
            </div>
            <label>${t['settings.textSize']}</label>
            <div class="seg">
              <c:forEach var="z" items="${sizes}">
                <label class="seg-opt"><input type="radio" name="textSize" value="${z}" ${u.textSize == z ? 'checked' : ''}><span class="size-${z}">Aa · ${t['size.'+=z]}</span></label>
              </c:forEach>
            </div>
            <div class="hint">${t['settings.previewHint']}</div>
            <button class="btn btn-sm" type="submit" style="margin-top:16px">${t['common.save']}</button>
          </form>
        </section>

        <%-- language --%>
        <section class="card set-card" id="language">
          <h3>🌐 ${t['settings.language']}</h3>
          <form method="post" action="${cp}/settings"><input type="hidden" name="_csrf" value="${csrf}">
            <input type="hidden" name="section" value="language">
            <div class="seg">
              <label class="seg-opt"><input type="radio" name="lang" value="en" ${u.lang != 'hi' ? 'checked' : ''}><span>🇬🇧 English</span></label>
              <label class="seg-opt"><input type="radio" name="lang" value="hi" ${u.lang == 'hi' ? 'checked' : ''}><span>🇮🇳 हिन्दी</span></label>
            </div>
            <button class="btn btn-sm" type="submit" style="margin-top:16px">${t['common.save']}</button>
          </form>
        </section>

        <%-- privacy --%>
        <section class="card set-card" id="privacy">
          <h3>🔒 ${t['settings.privacy']}</h3>
          <form method="post" action="${cp}/settings"><input type="hidden" name="_csrf" value="${csrf}">
            <input type="hidden" name="section" value="privacy">
            <label class="switch-row"><span><b>${t['settings.private']}</b><small>${t['settings.privateHint']}</small></span>
              <input type="checkbox" class="toggle" name="private" ${u.privateAccount ? 'checked' : ''}></label>
            <label class="switch-row"><span><b>${t['settings.showEmail']}</b><small>${t['settings.showEmailHint']}</small></span>
              <input type="checkbox" class="toggle" name="showEmail" ${u.showEmail ? 'checked' : ''}></label>
            <label class="switch-row"><span><b>${t['settings.showPhone']}</b><small>${t['settings.showPhoneHint']}</small></span>
              <input type="checkbox" class="toggle" name="showPhone" ${u.showPhone ? 'checked' : ''}></label>
            <label class="switch-row"><span><b>${t['settings.discoverable']}</b><small>${t['settings.discoverableHint']}</small></span>
              <input type="checkbox" class="toggle" name="discoverable" ${u.discoverable ? 'checked' : ''}></label>
            <label class="switch-row"><span><b>${t['settings.likesVisible']}</b><small>${t['settings.likesVisibleHint']}</small></span>
              <input type="checkbox" class="toggle" name="likesVisible" ${u.likesVisible ? 'checked' : ''}></label>
            <button class="btn btn-sm" type="submit" style="margin-top:16px">${t['common.save']}</button>
          </form>
          <c:if test="${u.privateAccount}"><p class="hint" style="margin-top:12px">${t['settings.requestsHint']} <a href="${cp}/people?tab=requests">${t['people.requests']} →</a></p></c:if>
        </section>

        <%-- job preferences (students) --%>
        <c:if test="${u.student}">
        <section class="card set-card" id="job">
          <h3>💼 ${t['settings.job']}</h3>
          <form method="post" action="${cp}/settings"><input type="hidden" name="_csrf" value="${csrf}">
            <input type="hidden" name="section" value="job">
            <label class="switch-row"><span><b>${t['settings.openToWork']}</b><small>${t['settings.openToWorkHint']}</small></span>
              <input type="checkbox" class="toggle" name="openToWork" ${u.openToWork ? 'checked' : ''}></label>
            <div class="form-grid">
              <div><label for="prefJobType">${t['settings.prefType']}</label>
                <select id="prefJobType" name="prefJobType"><option value="">${t['settings.any']}</option>
                  <option value="INTERNSHIP" ${u.prefJobType == 'INTERNSHIP' ? 'selected' : ''}>${t['type.INTERNSHIP']}</option>
                  <option value="FULL_TIME" ${u.prefJobType == 'FULL_TIME' ? 'selected' : ''}>${t['type.FULL_TIME']}</option>
                  <option value="PART_TIME" ${u.prefJobType == 'PART_TIME' ? 'selected' : ''}>${t['type.PART_TIME']}</option>
                </select></div>
              <div><label for="prefCity">${t['settings.prefCity']}</label><input id="prefCity" name="prefCity" maxlength="80" value="<c:out value='${u.prefCity}'/>"></div>
              <div><label for="prefSalary">${t['settings.prefSalary']}</label><input id="prefSalary" name="prefSalary" type="number" min="0" step="1000" value="${u.prefSalary}"></div>
            </div>
            <div class="hint">${t['settings.jobHint']}</div>
            <button class="btn btn-sm" type="submit" style="margin-top:16px">${t['common.save']}</button>
          </form>
        </section>
        </c:if>

        <%-- password --%>
        <section class="card set-card" id="password">
          <h3>🔑 ${t['settings.password']}</h3>
          <form method="post" action="${cp}/settings" autocomplete="off"><input type="hidden" name="_csrf" value="${csrf}">
            <input type="hidden" name="section" value="password">
            <div class="form-grid">
              <div class="full"><label for="current">${t['settings.currentPw']}</label><input id="current" type="password" name="current" required autocomplete="current-password"></div>
              <div><label for="newPassword">${t['settings.newPw']}</label><input id="newPassword" type="password" name="newPassword" required minlength="8" autocomplete="new-password"></div>
              <div><label for="confirm">${t['settings.confirmPw']}</label><input id="confirm" type="password" name="confirm" required minlength="8" autocomplete="new-password"></div>
            </div>
            <div class="hint">${t['settings.pwRule']}</div>
            <button class="btn btn-sm" type="submit" style="margin-top:16px">${t['settings.changePw']}</button>
          </form>
        </section>

        <%-- delete account --%>
        <section class="card set-card danger" id="delete">
          <h3>🗑️ ${t['settings.delete']}</h3>
          <p class="hint">${t['settings.deleteHint']}</p>
          <form method="post" action="${cp}/settings" onsubmit="return confirm('${t['settings.deleteConfirm']}')"><input type="hidden" name="_csrf" value="${csrf}">
            <input type="hidden" name="section" value="delete">
            <div class="form-grid">
              <div><label for="confirmWord">${t['settings.typeDelete']}</label><input id="confirmWord" name="confirmWord" required placeholder="DELETE" autocomplete="off"></div>
              <div><label for="delPw">${t['settings.currentPw']}</label><input id="delPw" type="password" name="password" required autocomplete="current-password"></div>
            </div>
            <button class="btn btn-red btn-sm" type="submit" style="margin-top:16px">${t['settings.deleteBtn']}</button>
          </form>
        </section>
      </div>
    </div>
  </main>
</div>
<script>
  // live preview: theme, accent and text size change instantly before you press Save
  (function () {
    var h = document.documentElement;
    document.querySelectorAll('input[name=theme]').forEach(function (r) { r.addEventListener('change', function () {
      h.setAttribute('data-theme', r.value === 'system' ? (matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light') : r.value); }); });
    document.querySelectorAll('input[name=accent]').forEach(function (r) { r.addEventListener('change', function () { h.setAttribute('data-accent', r.value); }); });
    document.querySelectorAll('input[name=textSize]').forEach(function (r) { r.addEventListener('change', function () { h.setAttribute('data-size', r.value); }); });
  })();
</script>
</body>
</html>
