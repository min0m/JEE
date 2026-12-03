<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>New internship · Stages</title><link rel="stylesheet" href="<c:url value='/css/style.css'/>?v=${initParam.assetVersion}"></head>
<body>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>
<a class="back-link" href="<c:url value='/app/internships'/>"><span aria-hidden="true">←</span> Back to internships</a>
<section class="page-heading">
  <div><p class="eyebrow">NEW AGREEMENT</p><h1>Create an internship</h1><p class="page-description">Add the placement details and submit it for review.</p></div>
</section>
<div class="form-layout">
  <section class="panel form-card">
    <h2>Placement details</h2><p class="form-intro">The agreement will be created as pending and can be reviewed by a teacher or administrator.</p>
    <c:choose><c:when test="${not empty companies and (sessionScope.currentUser.role eq 'STUDENT' or not empty students)}">
      <form method="post" action="<c:url value='/app/internships'/>" class="form-grid">
        <input type="hidden" name="action" value="create">
        <label class="field-full">Internship subject <input type="text" name="subject" placeholder="e.g. Modernizing the data platform" required></label>
        <label>Start date <input type="date" name="startDate" required></label>
        <label>End date <input type="date" name="endDate" required></label>
        <label>Monthly allowance <input type="number" name="monthlyAllowance" min="0" step="0.01" placeholder="Optional"></label>
        <c:choose><c:when test="${sessionScope.currentUser.role eq 'STUDENT'}">
          <div class="field-full student-assignment"><span class="field-label">Student</span><strong><c:out value="${student.firstName} ${student.lastName}"/></strong><span><c:out value="${student.program}"/> · linked to your account</span></div>
        </c:when><c:otherwise>
          <label>Student <select name="studentId" required><option value="">Choose a student</option>
            <c:forEach var="s" items="${students}"><option value="${s.id}"><c:out value="${s.firstName} ${s.lastName}"/> · <c:out value="${s.program}"/></option></c:forEach>
          </select></label>
        </c:otherwise></c:choose>
        <label class="field-full">Company <select name="companyId" required><option value="">Choose a company</option>
          <c:forEach var="company" items="${companies}"><option value="${company.id}"><c:out value="${company.name}"/></option></c:forEach>
        </select></label>
        <div class="form-actions field-full"><button type="submit" class="button button-primary">Submit for review</button><a class="button button-quiet" href="<c:url value='/app/internships'/>">Cancel</a></div>
      </form>
    </c:when><c:otherwise>
      <div class="empty-state"><strong>More setup needed</strong><span><c:choose><c:when test="${sessionScope.currentUser.role eq 'STUDENT'}">Ask an administrator to add a partner company before submitting your internship.</c:when><c:otherwise>Add at least one student and one company before creating an internship.</c:otherwise></c:choose></span>
        <c:if test="${sessionScope.currentUser.role eq 'ADMIN'}"><div><c:if test="${empty students}"><a class="button button-quiet" href="<c:url value='/app/students/new'/>">Add student</a></c:if><c:if test="${empty companies}"><a class="button button-primary" href="<c:url value='/app/companies/new'/>">Add company</a></c:if></div></c:if>
      </div>
    </c:otherwise></c:choose>
  </section>
  <aside class="form-note"><h3>Before you submit</h3><p>Each submission is checked against the existing internship rules.</p><ul><li>The start date must be before the end date.</li><li>A student cannot have overlapping approved placements.</li><li>Approval requires both an academic and a company supervisor.</li></ul></aside>
</div>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
</body>
</html>
