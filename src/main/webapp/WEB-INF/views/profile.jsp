<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="${lang}" data-theme="${theme}" data-accent="${accent}" data-size="${textSize}">
<head>
  <%@ include file="/WEB-INF/views/_head.jspf" %>
  <title><c:out value="${profile.displayName}"/> – JobSite</title>
</head>
<body>
<c:set var="active" value="${isOwner ? 'public' : 'people'}"/>
<c:set var="tlist" value="${thoughts}"/>
<c:set var="cp" value="${pageContext.request.contextPath}"/>
<div class="layout">
  <%@ include file="_nav.jspf" %>
  <main class="main narrow">
    <c:if test="${param.saved == '1'}"><div class="alert alert-ok">${t['profile.saved']}</div></c:if>

    <%-- ============ Instagram-style header ============ --%>
    <section class="card ig-head">
      <div class="ig-photo">
        <div class="ring ${profile.openToWork ? 'ring-open' : ''}">
          <ui:avatar uid="${profile.id}" ver="${profile.photoVer}" initial="${profile.initial}" size="xl"/>
        </div>
        <c:if test="${profile.openToWork}"><span class="otw-tag">#${t['profile.openToWork']}</span></c:if>
      </div>
      <div class="ig-info">
        <div class="ig-row">
          <h2 class="ig-user">
            <c:choose><c:when test="${not empty profile.username}">@<c:out value="${profile.username}"/></c:when><c:otherwise><c:out value="${profile.displayName}"/></c:otherwise></c:choose>
            <c:if test="${profile.privateAccount}"><span class="lock" title="${t['profile.privateAccount']}">🔒</span></c:if>
          </h2>
          <div class="ig-actions">
            <c:choose>
              <c:when test="${isOwner}">
                <a class="btn btn-gray btn-sm" href="${cp}/welcome">${t['profile.edit']}</a>
                <a class="btn btn-gray btn-sm" href="${cp}/settings">${t['nav.settings']}</a>
              </c:when>
              <c:otherwise>
                <c:set var="fid" value="${profile.id}"/><c:set var="fstatus" value="${followStatus}"/>
                <%@ include file="_follow_btn.jspf" %>
                <c:if test="${followsMe}"><span class="badge b-blue">${t['follow.followsYou']}</span></c:if>
              </c:otherwise>
            </c:choose>
          </div>
        </div>
        <div class="ig-stats">
          <span><b>${workCount}</b> ${profile.student ? t['profile.projects'] : t['profile.openJobs']}</span>
          <span><b>${thoughtCount}</b> ${t['profile.posts']}</span>
          <a href="${cp}/people?tab=followers&amp;id=${profile.id}"><b>${followerCount}</b> ${t['profile.followers']}</a>
          <a href="${cp}/people?tab=following&amp;id=${profile.id}"><b>${followingCount}</b> ${t['profile.following']}</a>
        </div>
        <div class="ig-bio">
          <b><c:out value="${profile.displayName}"/></b>
          <span class="badge ${profile.employer ? 'b-yellow' : 'b-blue'}">${profile.employer ? t['role.employer'] : t['role.student']}</span>
          <c:if test="${not empty profile.headline}"><div class="headline"><c:out value="${profile.headline}"/></div></c:if>
          <c:if test="${canView && not empty profile.bio}"><p class="bio"><c:out value="${profile.bio}"/></p></c:if>
          <div class="meta-line">
            <c:if test="${not empty profile.city}"><span>📍 <c:out value="${profile.city}"/></span></c:if>
            <c:if test="${profile.student && not empty profile.college}"><span>🎓 <c:out value="${profile.college}"/></span></c:if>
            <c:if test="${profile.employer && not empty profile.industry}"><span>🏢 <c:out value="${profile.industry}"/></span></c:if>
            <c:if test="${canView && not empty profile.website}"><a href="<c:out value='${profile.website}'/>" target="_blank" rel="noopener noreferrer nofollow">🔗 ${t['profile.website']}</a></c:if>
          </div>
        </div>
        <c:if test="${isOwner && profile.completion < 100}">
          <div class="strength">
            <div class="strength-top"><span>${t['profile.strength']}</span><b>${profile.completion}%</b></div>
            <div class="matchbar"><span style="width:${profile.completion}%"></span></div>
            <a href="${cp}/welcome">${t['profile.complete']} →</a>
          </div>
        </c:if>
      </div>
    </section>

    <c:choose>
      <c:when test="${not canView}">
        <section class="card private-box">
          <div class="private-ic">🔒</div>
          <h3>${t['profile.isPrivate']}</h3>
          <p>${t['profile.privateHint']}</p>
        </section>
      </c:when>
      <c:otherwise>
        <%-- ============ tabs ============ --%>
        <div class="ig-tabs" role="tablist">
          <button class="tab active" data-tab="work" type="button">${profile.student ? '▦' : '💼'} ${profile.student ? t['profile.projects'] : t['profile.openJobs']}</button>
          <button class="tab" data-tab="posts" type="button">💭 ${t['profile.posts']}</button>
          <button class="tab" data-tab="about" type="button">👤 ${t['profile.about']}</button>
        </div>

        <section class="tab-pane active" id="tab-work">
          <c:if test="${profile.student}">
            <c:if test="${isOwner}"><div class="pane-tools"><a class="btn btn-sm" href="${cp}/student/projects">+ ${t['profile.addProject']}</a></div></c:if>
            <c:choose>
              <c:when test="${empty projects}"><div class="card empty">${t['profile.noProjects']}</div></c:when>
              <c:otherwise>
                <div class="project-grid">
                  <c:forEach var="p" items="${projects}">
                    <div class="project-card">
                      <h4><c:out value="${p.title}"/></h4>
                      <p><c:out value="${p.description}"/></p>
                      <div><c:forTokens var="tk" items="${p.techTags}" delims=","><span class="chip"><c:out value="${tk}"/></span></c:forTokens></div>
                      <c:if test="${not empty p.link}"><a class="btn btn-outline btn-sm" href="<c:out value='${p.link}'/>" target="_blank" rel="noopener noreferrer nofollow">${t['profile.viewProject']} ↗</a></c:if>
                    </div>
                  </c:forEach>
                </div>
              </c:otherwise>
            </c:choose>
          </c:if>
          <c:if test="${profile.employer}">
            <div class="card">
              <c:choose>
                <c:when test="${empty openJobs}"><div class="empty">${t['profile.noJobs']}</div></c:when>
                <c:otherwise>
                  <div class="table-wrap">
                  <table class="tbl">
                    <tr><th>${t['table.job']}</th><th>${t['table.salary']}</th><th>${t['table.lastDate']}</th><th></th></tr>
                    <c:forEach var="j" items="${openJobs}">
                      <tr>
                        <td><b><c:out value="${j.title}"/></b><div class="sub">${j.typeLabel} · <c:out value="${j.location}"/></div></td>
                        <td>${j.salaryLabel}</td>
                        <td>${j.lastDate}</td>
                        <td><c:if test="${sessionScope.user.student}"><a class="btn btn-outline btn-sm" href="${cp}/student/job?id=${j.id}">${t['common.view']}</a></c:if></td>
                      </tr>
                    </c:forEach>
                  </table>
                  </div>
                </c:otherwise>
              </c:choose>
            </div>
          </c:if>
        </section>

        <section class="tab-pane" id="tab-posts">
          <div class="card"><%@ include file="_thoughts.jspf" %></div>
        </section>

        <section class="tab-pane" id="tab-about">
          <div class="card about-grid">
            <c:if test="${profile.student}">
              <div class="about-block">
                <h4>🎓 ${t['wizard.education']}</h4>
                <c:choose>
                  <c:when test="${not empty profile.college}">
                    <p><b><c:out value="${profile.degree}"/></b></p>
                    <p><c:out value="${profile.college}"/><c:if test="${not empty profile.gradYear}"> · ${t['profile.batch']} ${profile.gradYear}</c:if></p>
                  </c:when>
                  <c:otherwise><p class="hint">—</p></c:otherwise>
                </c:choose>
              </div>
              <div class="about-block">
                <h4>🛠️ ${t['wizard.skills']}</h4>
                <c:choose>
                  <c:when test="${empty profile.skills}"><p class="hint">—</p></c:when>
                  <c:otherwise><c:forTokens var="sk" items="${profile.skills}" delims=","><span class="chip"><c:out value="${sk}"/></span></c:forTokens></c:otherwise>
                </c:choose>
                <c:if test="${isOwner}"><div><a class="small-link" href="${cp}/student/profile">${t['profile.editSkills']} →</a></div></c:if>
              </div>
            </c:if>
            <c:if test="${profile.employer}">
              <div class="about-block">
                <h4>🏢 ${t['wizard.company']}</h4>
                <p><b><c:out value="${profile.companyName}"/></b></p>
                <p><c:out value="${profile.industry}"/><c:if test="${not empty profile.companySize}"> · <c:out value="${profile.companySize}"/> ${t['wizard.employees']}</c:if></p>
              </div>
            </c:if>
            <div class="about-block">
              <h4>🗣️ ${t['wizard.languages']}</h4>
              <p><c:out value="${empty profile.languages ? '—' : profile.languages}"/></p>
            </div>
            <div class="about-block">
              <h4>📇 ${t['profile.contact']}</h4>
              <c:if test="${profile.showEmail || isOwner}"><p>✉️ <c:out value="${profile.email}"/><c:if test="${isOwner && !profile.showEmail}"> <span class="hint">(${t['profile.onlyYou']})</span></c:if></p></c:if>
              <c:if test="${not empty profile.phone && (profile.showPhone || isOwner)}"><p>📞 <c:out value="${profile.phone}"/><c:if test="${isOwner && !profile.showPhone}"> <span class="hint">(${t['profile.onlyYou']})</span></c:if></p></c:if>
              <c:if test="${!profile.showEmail && !profile.showPhone && !isOwner}"><p class="hint">${t['profile.contactHidden']}</p></c:if>
            </div>
            <div class="about-block">
              <h4>🔗 ${t['wizard.links']}</h4>
              <div class="links-row">
                <c:if test="${not empty profile.github}"><a class="btn btn-outline btn-sm" href="<c:out value='${profile.github}'/>" target="_blank" rel="noopener noreferrer nofollow">GitHub ↗</a></c:if>
                <c:if test="${not empty profile.linkedin}"><a class="btn btn-outline btn-sm" href="<c:out value='${profile.linkedin}'/>" target="_blank" rel="noopener noreferrer nofollow">LinkedIn ↗</a></c:if>
                <c:if test="${not empty profile.portfolio}"><a class="btn btn-outline btn-sm" href="<c:out value='${profile.portfolio}'/>" target="_blank" rel="noopener noreferrer nofollow">${t['wizard.portfolio']} ↗</a></c:if>
                <c:if test="${empty profile.github && empty profile.linkedin && empty profile.portfolio}"><span class="hint">—</span></c:if>
              </div>
            </div>
          </div>
        </section>
      </c:otherwise>
    </c:choose>
  </main>
</div>
<script>
  // tabs (remembers the last tab in the URL hash: #posts, #about)
  (function () {
    var tabs = document.querySelectorAll('.ig-tabs .tab');
    function open(name) {
      tabs.forEach(function (b) { b.classList.toggle('active', b.dataset.tab === name); });
      document.querySelectorAll('.tab-pane').forEach(function (p) { p.classList.toggle('active', p.id === 'tab-' + name); });
    }
    tabs.forEach(function (b) { b.addEventListener('click', function () { open(b.dataset.tab); history.replaceState(null, '', '#' + b.dataset.tab); }); });
    var h = location.hash.replace('#', '');
    if (h === 'posts' || h === 'about' || h === 'work') open(h);
  })();
</script>
</body>
</html>
