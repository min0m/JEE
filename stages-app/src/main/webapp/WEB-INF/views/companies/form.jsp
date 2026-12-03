<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>${empty company ? 'Add company' : 'Edit company'} · Stages</title><link rel="stylesheet" href="<c:url value='/css/style.css'/>?v=${initParam.assetVersion}"></head>
<body>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>
<a class="back-link" href="<c:url value='/app/companies'/>"><span aria-hidden="true">←</span> Back to companies</a>
<section class="page-heading">
  <div><p class="eyebrow">PARTNER NETWORK</p><h1><c:out value="${empty company ? 'Add a company' : 'Edit company'}"/></h1><p class="page-description">Maintain partner organization details for internship placements.</p></div>
</section>
<div class="form-layout">
  <section class="panel form-card">
    <h2>Company information</h2><p class="form-intro">Add the organization details and a point of contact.</p>
    <form method="post" action="<c:url value='/app/companies'/>" class="form-grid">
      <c:if test="${not empty company}"><input type="hidden" name="id" value="${company.id}"></c:if>
      <label class="field-full">Company name <input name="name" autocomplete="organization" value="<c:out value='${company.name}'/>" required></label>
      <label>Registration number <input name="siret" value="<c:out value='${company.siret}'/>" placeholder="Optional"></label>
      <label>Contact email <input type="email" name="contactEmail" autocomplete="email" value="<c:out value='${company.contactEmail}'/>" placeholder="Optional"></label>
      <label class="field-full">Address <input name="address" autocomplete="street-address" value="<c:out value='${company.address}'/>" placeholder="Optional"></label>
      <label>Contact phone <input type="tel" name="contactPhone" autocomplete="tel" value="<c:out value='${company.contactPhone}'/>" placeholder="Optional"></label>
      <div class="form-actions field-full"><button type="submit" class="button button-primary"><c:out value="${empty company ? 'Save company' : 'Save changes'}"/></button><a class="button button-quiet" href="<c:url value='/app/companies'/>">Cancel</a></div>
    </form>
  </section>
  <aside class="form-note"><h3>Partner companies</h3><p>Company details are shared with students and supervisors on each agreement.</p><ul><li>The company name is required.</li><li>Companies linked to an internship cannot be removed.</li><li>Leave unknown contact details blank.</li></ul></aside>
</div>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
</body>
</html>
