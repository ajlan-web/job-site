<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<!DOCTYPE html>
<html lang="${lang}" data-theme="${theme}" data-accent="${accent}" data-size="${textSize}">
<head>
  <%@ include file="/WEB-INF/views/_head.jspf" %>
  <title>${editMode ? t['profile.edit'] : t['wizard.title']} – JobSite</title>
</head>
<body>
<c:set var="active" value="public"/>
<c:set var="cp" value="${pageContext.request.contextPath}"/>
<c:set var="student" value="${sessionScope.user.student}"/>
<div class="layout">
  <%@ include file="_nav.jspf" %>
  <main class="main narrow">
    <div class="wizard-hero">
      <h1>${editMode ? t['profile.edit'] : t['wizard.title']}</h1>
      <p>${editMode ? t['wizard.editSub'] : t['wizard.sub']}</p>
    </div>

    <ol class="steps" id="stepsBar">
      <li data-s="1"><i>1</i><span>${t['wizard.step1']}</span></li>
      <li data-s="2"><i>2</i><span>${t['wizard.step2']}</span></li>
      <li data-s="3"><i>3</i><span>${student ? t['wizard.step3s'] : t['wizard.step3e']}</span></li>
      <li data-s="4"><i>4</i><span>${t['wizard.step4']}</span></li>
    </ol>

    <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}"/></div></c:if>

    <form class="card wizard" id="wizard" method="post" enctype="multipart/form-data" novalidate
          action="${cp}/welcome?_csrf=${csrf}">

      <%-- ===== step 1: photo + username ===== --%>
      <fieldset class="wstep" data-step="1">
        <legend>${t['wizard.step1']}</legend>
        <div class="photo-pick">
          <label class="photo-drop" for="photo">
            <span class="ring big-ring">
              <c:choose>
                <c:when test="${f.hasPhoto}"><img id="photoPreview" class="avatar xl" src="${cp}/photo?id=${f.id}&amp;v=${f.photoVer}" alt=""></c:when>
                <c:otherwise><img id="photoPreview" class="avatar xl" alt="" style="display:none"><span id="photoInitial" class="avatar xl">📷</span></c:otherwise>
              </c:choose>
            </span>
            <span class="photo-cta">${t['wizard.choosePhoto']}</span>
          </label>
          <input type="file" id="photo" name="photo" accept="image/png,image/jpeg,image/webp,image/gif" hidden>
          <div class="hint">${t['wizard.photoHint']}</div>
          <c:if test="${f.hasPhoto}"><label class="check"><input type="checkbox" name="removePhoto"> ${t['wizard.removePhoto']}</label></c:if>
        </div>
        <label for="username">${t['wizard.username']} *</label>
        <div class="at-input"><span>@</span><input id="username" name="username" required pattern="[a-z0-9._]{3,30}" maxlength="30"
          placeholder="rahul.dev" value="<c:out value='${f.username}'/>" autocomplete="off" autocapitalize="none"></div>
        <div class="hint">${t['wizard.usernameHint']}</div>
        <label for="headline">${t['wizard.headline']}</label>
        <input id="headline" name="headline" maxlength="120" placeholder="${student ? t['wizard.headlinePhS'] : t['wizard.headlinePhE']}" value="<c:out value='${f.headline}'/>">
      </fieldset>

      <%-- ===== step 2: about you ===== --%>
      <fieldset class="wstep" data-step="2">
        <legend>${t['wizard.step2']}</legend>
        <div class="form-grid">
          <div><label for="name">${t['wizard.fullName']} *</label><input id="name" name="name" required maxlength="100" value="<c:out value='${f.name}'/>"></div>
          <div><label for="city">${t['wizard.city']} *</label><input id="city" name="city" required maxlength="80" placeholder="Haridwar" value="<c:out value='${f.city}'/>"></div>
          <div><label for="phone">${t['wizard.phone']}</label><input id="phone" name="phone" type="tel" pattern="\+?[0-9 \-]{10,15}" placeholder="+91 98765 43210" value="<c:out value='${f.phone}'/>"></div>
          <c:if test="${student}">
            <div><label for="dob">${t['wizard.dob']}</label><input id="dob" name="dob" type="date" value="${f.dobValue}"></div>
          </c:if>
          <div><label for="gender">${t['wizard.gender']}</label>
            <select id="gender" name="gender"><option value="">—</option>
              <c:forEach var="g" items="${genders}"><option value="${g}" ${f.gender == g ? 'selected' : ''}>${t['gender.'+=g]}</option></c:forEach>
            </select></div>
          <div><label for="languages">${t['wizard.languages']}</label><input id="languages" name="languages" maxlength="200" placeholder="Hindi, English" value="<c:out value='${f.languages}'/>"></div>
          <div class="full">
            <label for="bio">${student ? t['wizard.bioS'] : t['wizard.bioE']}</label>
            <textarea id="bio" name="bio" rows="3" maxlength="300" placeholder="${student ? t['wizard.bioPhS'] : t['wizard.bioPhE']}"><c:out value="${f.bio}"/></textarea>
            <div class="hint"><span id="bioCount">300</span> ${t['wizard.charsLeft']}</div>
          </div>
        </div>
      </fieldset>

      <%-- ===== step 3: education + skills / company ===== --%>
      <fieldset class="wstep" data-step="3">
        <c:choose>
          <c:when test="${student}">
            <legend>${t['wizard.step3s']}</legend>
            <div class="form-grid">
              <div class="full"><label for="college">${t['wizard.college']} *</label><input id="college" name="college" required maxlength="150" placeholder="Gurukul Kangri University" value="<c:out value='${f.college}'/>"></div>
              <div><label for="degree">${t['wizard.degree']} *</label><input id="degree" name="degree" required maxlength="100" list="degrees" placeholder="B.Tech CSE" value="<c:out value='${f.degree}'/>">
                <datalist id="degrees"><option>B.Tech</option><option>BCA</option><option>MCA</option><option>B.Sc</option><option>M.Sc</option><option>BBA</option><option>MBA</option><option>B.Com</option><option>M.Tech</option><option>Diploma</option></datalist></div>
              <div><label for="gradYear">${t['wizard.gradYear']} *</label><input id="gradYear" name="gradYear" type="number" required min="${thisYear - 40}" max="${thisYear + 6}" placeholder="${thisYear}" value="${f.gradYear}"></div>
              <div class="full">
                <label>${t['wizard.skills']} * <span class="hint">(${t['wizard.skillsHint']})</span></label>
                <%@ include file="_skill_picker.jspf" %>
              </div>
            </div>
          </c:when>
          <c:otherwise>
            <legend>${t['wizard.step3e']}</legend>
            <div class="form-grid">
              <div class="full"><label for="companyName">${t['wizard.companyName']} *</label><input id="companyName" name="companyName" required maxlength="150" value="<c:out value='${empty f.companyName ? sessionScope.user.companyName : f.companyName}'/>"></div>
              <div><label for="industry">${t['wizard.industry']} *</label>
                <select id="industry" name="industry" required><option value="">—</option>
                  <c:forEach var="i" items="${industries}"><option ${f.industry == i ? 'selected' : ''}><c:out value="${i}"/></option></c:forEach>
                </select></div>
              <div><label for="companySize">${t['wizard.companySize']}</label>
                <select id="companySize" name="companySize"><option value="">—</option>
                  <c:forEach var="z" items="${sizes}"><option ${f.companySize == z ? 'selected' : ''}>${z}</option></c:forEach>
                </select></div>
              <div class="full"><label for="website">${t['profile.website']}</label><input id="website" name="website" type="url" maxlength="200" placeholder="https://yourcompany.com" value="<c:out value='${f.website}'/>"></div>
            </div>
          </c:otherwise>
        </c:choose>
      </fieldset>

      <%-- ===== step 4: links + job preferences ===== --%>
      <fieldset class="wstep" data-step="4">
        <legend>${t['wizard.step4']}</legend>
        <div class="form-grid">
          <c:if test="${student}">
            <div><label for="github">GitHub</label><input id="github" name="github" type="url" maxlength="200" placeholder="https://github.com/you" value="<c:out value='${f.github}'/>"></div>
          </c:if>
          <div><label for="linkedin">LinkedIn</label><input id="linkedin" name="linkedin" type="url" maxlength="200" placeholder="https://linkedin.com/in/you" value="<c:out value='${f.linkedin}'/>"></div>
          <c:if test="${student}">
            <div class="full"><label for="portfolio">${t['wizard.portfolio']}</label><input id="portfolio" name="portfolio" type="url" maxlength="200" placeholder="https://you.dev" value="<c:out value='${f.portfolio}'/>"></div>
          </c:if>
        </div>
        <c:if test="${student}">
          <div class="pref-box">
            <label class="switch-row"><span><b>${t['settings.openToWork']}</b><small>${t['settings.openToWorkHint']}</small></span>
              <input type="checkbox" name="openToWork" class="toggle" ${f.openToWork ? 'checked' : ''}></label>
            <div class="form-grid">
              <div><label for="prefJobType">${t['settings.prefType']}</label>
                <select id="prefJobType" name="prefJobType"><option value="">${t['settings.any']}</option>
                  <option value="INTERNSHIP" ${f.prefJobType == 'INTERNSHIP' ? 'selected' : ''}>${t['type.INTERNSHIP']}</option>
                  <option value="FULL_TIME" ${f.prefJobType == 'FULL_TIME' ? 'selected' : ''}>${t['type.FULL_TIME']}</option>
                  <option value="PART_TIME" ${f.prefJobType == 'PART_TIME' ? 'selected' : ''}>${t['type.PART_TIME']}</option>
                </select></div>
              <div><label for="prefCity">${t['settings.prefCity']}</label><input id="prefCity" name="prefCity" maxlength="80" placeholder="Remote / Delhi" value="<c:out value='${f.prefCity}'/>"></div>
              <div><label for="prefSalary">${t['settings.prefSalary']}</label><input id="prefSalary" name="prefSalary" type="number" min="0" step="1000" placeholder="15000" value="${f.prefSalary}"></div>
            </div>
          </div>
        </c:if>
      </fieldset>

      <div class="wizard-nav">
        <button type="button" class="btn btn-gray" id="prevBtn">← ${t['common.back']}</button>
        <span class="spacer"></span>
        <c:if test="${!editMode}"><a class="skip" href="${cp}/welcome?skip=1">${t['wizard.skip']}</a></c:if>
        <button type="button" class="btn" id="nextBtn">${t['common.next']} →</button>
        <button type="submit" class="btn btn-accent" id="finishBtn">${editMode ? t['common.save'] : t['wizard.finish']} ✓</button>
      </div>
    </form>
  </main>
</div>
<script>
(function () {
  var form = document.getElementById('wizard');
  var steps = form.querySelectorAll('.wstep');
  var bar = document.querySelectorAll('#stepsBar li');
  var cur = ${step};
  function show(n) {
    cur = n;
    steps.forEach(function (s) { s.classList.toggle('active', +s.dataset.step === n); });
    bar.forEach(function (b) { var s = +b.dataset.s; b.className = s < n ? 'done' : (s === n ? 'current' : ''); });
    document.getElementById('prevBtn').style.visibility = n === 1 ? 'hidden' : 'visible';
    document.getElementById('nextBtn').style.display = n === steps.length ? 'none' : '';
    document.getElementById('finishBtn').style.display = n === steps.length ? '' : 'none';
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }
  // checks the visible step only; returns false and shows the browser message if a field is wrong
  function valid(n) {
    var fields = steps[n - 1].querySelectorAll('input,select,textarea');
    for (var i = 0; i < fields.length; i++) {
      if (fields[i].type !== 'file' && fields[i].offsetParent !== null && !fields[i].checkValidity()) { fields[i].reportValidity(); return false; }
    }
    if (n === 3 && steps[2].querySelector('.skill-picker') && !steps[2].querySelector('.skill-picker input:checked')) {
      alert('${t['wizard.pickSkill']}'); return false;
    }
    return true;
  }
  document.getElementById('nextBtn').onclick = function () { if (valid(cur)) show(cur + 1); };
  document.getElementById('prevBtn').onclick = function () { show(cur - 1); };
  bar.forEach(function (b) { b.onclick = function () { var s = +b.dataset.s; if (s < cur || valid(cur)) show(s); }; });
  form.addEventListener('submit', function (e) {
    for (var n = 1; n <= steps.length; n++) { show(n); if (!valid(n)) { e.preventDefault(); return; } }
  });
  form.addEventListener('keydown', function (e) {
    if (e.key === 'Enter' && e.target.tagName === 'INPUT' && cur < steps.length) { e.preventDefault(); document.getElementById('nextBtn').click(); }
  });
  // live photo preview + 2 MB check
  var input = document.getElementById('photo'), img = document.getElementById('photoPreview'), ini = document.getElementById('photoInitial');
  input.addEventListener('change', function () {
    var f = input.files[0]; if (!f) return;
    if (f.size > 2 * 1024 * 1024) { alert('${t['wizard.photoTooBig']}'); input.value = ''; return; }
    img.src = URL.createObjectURL(f); img.style.display = ''; if (ini) ini.style.display = 'none';
  });
  // username: small letters only, as you type
  var un = document.getElementById('username');
  un.addEventListener('input', function () { un.value = un.value.toLowerCase().replace(/[^a-z0-9._]/g, ''); });
  var bio = document.getElementById('bio'), bc = document.getElementById('bioCount');
  function bioLeft() { bc.textContent = 300 - bio.value.length; } bio.addEventListener('input', bioLeft); bioLeft();
  show(cur);
})();
</script>
</body>
</html>
