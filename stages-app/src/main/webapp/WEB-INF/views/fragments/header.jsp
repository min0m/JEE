<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<script src="<c:url value='/js/theme.js'/>?v=${initParam.assetVersion}"></script>
<div class="app-shell">
  <aside class="sidebar">
    <a class="brand" href="<c:url value='/dashboard'/>">
      <span class="brand-mark" aria-hidden="true">S</span>
      <span class="brand-copy">Stages<span>INTERNSHIP PORTAL</span></span>
    </a>
    <span class="sidebar-label">Workspace</span>
    <nav class="side-nav" aria-label="Main navigation">
      <a class="${pageContext.request.servletPath eq '/dashboard' ? 'nav-link active' : 'nav-link'}"
         href="<c:url value='/dashboard'/>" ${pageContext.request.servletPath eq '/dashboard' ? 'aria-current="page"' : ''}>
        <span class="nav-icon" aria-hidden="true">D</span>Overview
      </a>
      <a class="${pageContext.request.servletPath eq '/app/internships' ? 'nav-link active' : 'nav-link'}"
         href="<c:url value='/app/internships'/>" ${pageContext.request.servletPath eq '/app/internships' ? 'aria-current="page"' : ''}>
        <span class="nav-icon" aria-hidden="true">I</span>Internships
      </a>
      <c:choose><c:when test="${sessionScope.currentUser.role eq 'STUDENT'}">
        <a class="${pageContext.request.servletPath eq '/app/profile' ? 'nav-link active' : 'nav-link'}"
           href="<c:url value='/app/profile'/>" ${pageContext.request.servletPath eq '/app/profile' ? 'aria-current="page"' : ''}>
          <span class="nav-icon" aria-hidden="true">P</span>My profile
        </a>
      </c:when><c:otherwise>
        <a class="${pageContext.request.servletPath eq '/app/students' ? 'nav-link active' : 'nav-link'}"
           href="<c:url value='/app/students'/>" ${pageContext.request.servletPath eq '/app/students' ? 'aria-current="page"' : ''}>
          <span class="nav-icon" aria-hidden="true">S</span>Students
        </a>
        <a class="${pageContext.request.servletPath eq '/app/companies' ? 'nav-link active' : 'nav-link'}"
           href="<c:url value='/app/companies'/>" ${pageContext.request.servletPath eq '/app/companies' ? 'aria-current="page"' : ''}>
          <span class="nav-icon" aria-hidden="true">C</span>Companies
        </a>
      </c:otherwise></c:choose>
    </nav>
    <div class="sidebar-bottom">
      <span class="sidebar-label">Academic year</span>
      <div class="year-card"><span class="year-dot"></span>2026 / 2027</div>
    </div>
  </aside>
  <div class="workspace">
    <header class="topbar">
      <div class="topbar-context"><span class="context-dot"></span>Internship management</div>
      <div class="account">
        <button type="button" class="theme-toggle" aria-label="Switch to dark theme" aria-pressed="false" title="Switch to dark theme">
          <svg class="theme-icon theme-icon-moon" viewBox="0 0 24 24" aria-hidden="true"><path d="M20.2 15.7A8.5 8.5 0 0 1 8.3 3.8 8.5 8.5 0 1 0 20.2 15.7Z"/></svg>
          <svg class="theme-icon theme-icon-sun" viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="4"/><path d="M12 2v2m0 16v2M4.93 4.93l1.42 1.42m11.3 11.3 1.42 1.42M2 12h2m16 0h2M4.93 19.07l1.42-1.42m11.3-11.3 1.42-1.42"/></svg>
        </button>
        <span class="avatar" aria-hidden="true"><c:out value="${sessionScope.currentUser.login.substring(0, 1).toUpperCase()}"/></span>
        <span class="account-copy"><strong><c:out value="${sessionScope.currentUser.login}"/></strong><span><c:out value="${sessionScope.currentUser.role}"/></span></span>
        <form method="post" action="<c:url value='/logout'/>" class="logout-form">
          <button type="submit" class="logout-button">Sign out</button>
        </form>
      </div>
    </header>
    <main class="content">
  <c:if test="${not empty sessionScope.flashMessage}">
    <div class="${sessionScope.flashError ? 'alert error' : 'alert ok'}" role="${sessionScope.flashError ? 'alert' : 'status'}">
      <span class="alert-mark" aria-hidden="true">${sessionScope.flashError ? '!' : '✓'}</span>
      <c:out value="${sessionScope.flashMessage}"/>
    </div>
    <c:remove var="flashMessage" scope="session"/>
    <c:remove var="flashError" scope="session"/>
  </c:if>
