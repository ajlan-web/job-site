<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<!DOCTYPE html>
<html lang="${lang}" data-theme="${theme}" data-accent="${accent}" data-size="${textSize}">
<head>
  <%@ include file="/WEB-INF/views/_head.jspf" %>
  <title>JobSite – Show your work. Get hired.</title>
</head>
<body>
<div class="navbar">
  <a class="logo" href="${pageContext.request.contextPath}/">Job<span>Site</span></a>
  <div class="nav-links">
    <a href="${pageContext.request.contextPath}/lang?l=${lang == 'hi' ? 'en' : 'hi'}&amp;back=/">${lang == 'hi' ? 'English' : 'हिन्दी'}</a>
    <c:choose>
      <c:when test="${not empty sessionScope.user}">
        <a class="btn btn-sm" href="${pageContext.request.contextPath}/dashboard">${t['nav.dashboard']}</a>
      </c:when>
      <c:otherwise>
        <a href="${pageContext.request.contextPath}/login">${t['nav.login']}</a>
        <a class="btn btn-sm" href="${pageContext.request.contextPath}/register">${t['nav.signup']}</a>
      </c:otherwise>
    </c:choose>
  </div>
</div>

<c:if test="${param.deleted == '1'}"><div class="alert alert-ok" style="max-width:1180px;margin:16px auto 0">${t['auth.deleted']}</div></c:if>
<section class="lp-hero">
  <span class="blob b1"></span><span class="blob b2"></span><span class="blob b3"></span>
  <div class="lp-hero-in">
    <div>
      <span class="pill-tag"><i></i>${t['lp.tag']}</span>
      <h1>${t['lp.h1']}</h1>
      <p class="lead">${t['lp.lead']}</p>
      <div class="lp-cta">
        <a class="btn btn-accent btn-lg" href="${pageContext.request.contextPath}/register">${t['lp.seek']}</a>
        <a class="btn btn-outline btn-lg" href="${pageContext.request.contextPath}/register">${t['lp.hire']}</a>
      </div>
      <div class="lp-facts"><span>${t['lp.f1']}</span><span>${t['lp.f2']}</span><span>${t['lp.f3']}</span></div>
    </div>

    <div class="lp-visual">
      <div class="fc fc-job">
        <div class="fc-row">
          <div class="fc-logo">A</div>
          <div><b>Java Developer Intern</b><small>Acme Tech · Pune</small></div>
          <span class="badge b-green">Open</span>
        </div>
        <div class="fc-sal">₹10,000 – ₹15,000 / month</div>
        <div><span class="chip have">✓ Java</span><span class="chip have">✓ SQL</span><span class="chip">Spring</span></div>
        <div class="fc-match"><span>Skill match</span><b>92%</b></div>
        <div class="matchbar" style="margin-bottom:0"><span style="width:92%"></span></div>
      </div>
      <div class="fc fc-thought">
        <div class="fc-row"><div class="avatar sm">R</div><div><b>Riya Sharma</b><small>Student</small></div></div>
        <p>Just shipped my first Servlet project. Feels amazing! <span class="hashtag">#java</span> <span class="hashtag">#buildinpublic</span></p>
        <div class="fc-like">♥ 24 likes</div>
      </div>
      <div class="fc fc-track">
        <div class="fc-row"><b>Your application</b><span class="badge b-green">Shortlisted</span></div>
        <div class="tracker">
          <div class="tstep done"><span class="dot">✓</span><small>Applied</small></div>
          <div class="tstep done"><span class="dot">✓</span><small>Viewed</small></div>
          <div class="tstep done current"><span class="dot">✓</span><small>Shortlisted</small></div>
          <div class="tstep"><span class="dot">4</span><small>Decision</small></div>
        </div>
      </div>
    </div>
  </div>
</section>

<section class="lp-section">
  <div class="lp-head">
    <h2>${t['lp.whyTitle']}</h2>
    <p>${t['lp.whySub']}</p>
  </div>
  <div class="lp-grid">
    <div class="lp-card"><div class="lp-ic i1"><svg class="ic" viewBox="0 0 24 24"><path d="M6 3h12"/><path d="M6 8h12"/><path d="m6 13 8.5 8"/><path d="M6 13h3"/><path d="M9 13c6.667 0 6.667-10 0-10"/></svg></div><h3>Salary always visible</h3><p>Every job shows its pay range. No more "not disclosed".</p></div>
    <div class="lp-card"><div class="lp-ic i2"><svg class="ic" viewBox="0 0 24 24"><polyline points="22 12 18 12 15 21 9 3 6 12 2 12"/></svg></div><h3>Track every application</h3><p>Applied, Viewed, Shortlisted, Selected. You always know where you stand.</p></div>
    <div class="lp-card"><div class="lp-ic i3"><svg class="ic" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><circle cx="12" cy="12" r="6"/><circle cx="12" cy="12" r="2"/></svg></div><h3>Skill match score</h3><p>See how well you fit a job before you apply. Employers see the best matches first.</p></div>
    <div class="lp-card"><div class="lp-ic i4"><svg class="ic" viewBox="0 0 24 24"><path d="m12.83 2.18a2 2 0 0 0-1.66 0L2.6 6.08a1 1 0 0 0 0 1.83l8.58 3.91a2 2 0 0 0 1.66 0l8.58-3.9a1 1 0 0 0 0-1.83Z"/><path d="m22 17.65-9.17 4.16a2 2 0 0 1-1.66 0L2 17.65"/><path d="m22 12.65-9.17 4.16a2 2 0 0 1-1.66 0L2 12.65"/></svg></div><h3>Projects as proof</h3><p>Showcase what you have built. Skills mean more when people can see the work.</p></div>
    <div class="lp-card"><div class="lp-ic i5"><svg class="ic" viewBox="0 0 24 24"><path d="M7.9 20A9 9 0 1 0 4 16.1L2 22Z"/></svg></div><h3>Thoughts and hashtags</h3><p>Share short posts, follow topics with #hashtags, and get noticed across industries.</p></div>
    <div class="lp-card"><div class="lp-ic i6"><svg class="ic" viewBox="0 0 24 24"><path d="M20 13c0 5-3.5 7.5-7.66 8.95a1 1 0 0 1-.67-.01C7.5 20.5 4 18 4 13V6a1 1 0 0 1 1-1c2 0 4.5-1.2 6.24-2.72a1.17 1.17 0 0 1 1.52 0C14.51 3.81 17 5 19 5a1 1 0 0 1 1 1z"/></svg></div><h3>No stale jobs, no spam</h3><p>Jobs close on their last date, and your phone number stays private until you are shortlisted.</p></div>
  </div>
</section>

<section class="lp-section">
  <div class="lp-head"><h2>${t['lp.howTitle']}</h2><p>${t['lp.howSub']}</p></div>
  <div class="lp-steps">
    <div class="lp-card">
      <h3>For students</h3>
      <ol>
        <li><div><b>Build your profile</b><span>Add skills, a short bio and your best projects.</span></div></li>
        <li><div><b>Find and apply</b><span>Filter jobs by type, location and salary. See your match %.</span></div></li>
        <li><div><b>Track and grow</b><span>Follow your application status and share what you learn.</span></div></li>
      </ol>
    </div>
    <div class="lp-card">
      <h3>For employers</h3>
      <ol>
        <li><div><b>Post a job</b><span>Add the salary and required skills. It closes automatically.</span></div></li>
        <li><div><b>Review ranked applicants</b><span>Best skill matches come first, with their projects one click away.</span></div></li>
        <li><div><b>Shortlist and hire</b><span>Contact details unlock when you shortlist someone.</span></div></li>
      </ol>
    </div>
  </div>
</section>

<section style="padding:0 28px">
  <div class="lp-band">
    <h2>${t['lp.bandTitle']}</h2>
    <p>${t['lp.bandSub']}</p>
    <a class="btn btn-light btn-lg" href="${pageContext.request.contextPath}/register">${t['lp.start']}</a>
    <a class="btn btn-lg" style="background:rgba(255,255,255,.18);box-shadow:none" href="${pageContext.request.contextPath}/login">Login</a>
  </div>
</section>
<div class="lp-foot">© JobSite · Student Internship &amp; Job Portal · AWT project</div>
</body>
</html>
