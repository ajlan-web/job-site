<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<!DOCTYPE html>
<html lang="${lang}" data-theme="${theme}" data-accent="${accent}" data-size="${textSize}">
<head>
  <%@ include file="/WEB-INF/views/_head.jspf" %>
  <title>${editing ? t['job.edit'] : t['nav.post']} – JobSite</title>
</head>
<body>
<c:set var="active" value="post"/>
<div class="layout">
  <%@ include file="_sidebar_employer.jspf" %>
  <main class="main">
    <div class="topbar">
      <h1>${editing ? t['job.edit'] : t['nav.post']}</h1>
      <span class="who"><c:out value="${sessionScope.user.companyName}"/></span>
    </div>
    <div class="card">
      <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}"/></div></c:if>
      <form method="post" action="${pageContext.request.contextPath}/employer/post-job"><input type="hidden" name="_csrf" value="${csrf}">
        <c:if test="${editing}"><input type="hidden" name="id" value="${fv.id}"></c:if>
        <div class="form-grid">
          <div class="full">
            <label>Job role *</label>
            <select name="titleChoice" id="titleChoice" required onchange="toggleOther()">
              <option value="">-- Select a job role --</option>
              <c:forEach var="g" items="${roles}">
                <optgroup label="<c:out value='${g.key}'/>">
                  <c:forEach var="r" items="${g.value}">
                    <option value="<c:out value='${r}'/>" ${fv.titleChoice == r ? 'selected' : ''}><c:out value="${r}"/></option>
                  </c:forEach>
                </optgroup>
              </c:forEach>
              <option value="OTHER" ${fv.titleChoice == 'OTHER' ? 'selected' : ''}>Other (type your own title)</option>
            </select>
            <div id="otherBox" style="display:none">
              <input type="text" name="customTitle" maxlength="150" placeholder="Type the job title" value="<c:out value='${fv.customTitle}'/>" style="margin-top:8px">
            </div>
          </div>
          <div>
            <label>Job type *</label>
            <select name="jobType" required>
              <option value="INTERNSHIP" ${fv.jobType == 'INTERNSHIP' ? 'selected' : ''}>Internship</option>
              <option value="FULL_TIME" ${fv.jobType == 'FULL_TIME' ? 'selected' : ''}>Full-time</option>
              <option value="PART_TIME" ${fv.jobType == 'PART_TIME' ? 'selected' : ''}>Part-time</option>
            </select>
          </div>
          <div>
            <label>Location *</label>
            <input type="text" name="location" maxlength="100" placeholder="e.g. Haridwar / Remote" value="<c:out value='${fv.location}'/>" required>
          </div>
          <div>
            <label>Minimum salary / stipend (₹ per month) *</label>
            <input type="number" name="salaryMin" min="1" placeholder="10000" value="<c:out value='${fv.salaryMin}'/>" required>
          </div>
          <div>
            <label>Maximum salary / stipend (₹ per month) *</label>
            <input type="number" name="salaryMax" min="1" placeholder="15000" value="<c:out value='${fv.salaryMax}'/>" required>
          </div>
          <div class="full"><div class="hint">Salary is mandatory on JobSite. No "not disclosed" jobs.</div></div>
          <div class="full">
            <label>Required skills * (pick 1 to 10)</label>
            <%@ include file="_skill_picker.jspf" %>
            <div class="hint">Pick from the list so every student's skills match exactly. Students are ranked by this match.</div>
          </div>
          <div>
            <label>Last date to apply *</label>
            <input type="date" name="lastDate" value="<c:out value='${fv.lastDate}'/>" required>
            <div class="hint">The job closes automatically after this date.</div>
          </div>
          <div class="full">
            <label>Job description *</label>
            <textarea name="description" rows="6" placeholder="What will the candidate do? What are the responsibilities?" required><c:out value="${fv.description}"/></textarea>
          </div>
        </div>
        <div style="margin-top:20px"><button class="btn" type="submit">${editing ? t['job.saveChanges'] : t['job.publish']}</button>
          <c:if test="${editing}"><a class="btn btn-gray" href="${pageContext.request.contextPath}/employer/jobs">${t['common.cancel']}</a></c:if></div>
      </form>
    </div>
  </main>
</div>
<script>
  function toggleOther(){
    document.getElementById('otherBox').style.display =
      document.getElementById('titleChoice').value === 'OTHER' ? 'block' : 'none';
  }
  toggleOther();
</script>
</body>
</html>
