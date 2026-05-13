<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String succes = (String) session.getAttribute("succes");
    String erreur = (String) session.getAttribute("erreur");
    session.removeAttribute("succes");
    session.removeAttribute("erreur");
%>
<%@ include file="includes/header.jsp" %>

    <!-- Topbar -->
    <div class="topbar">
        <h1 class="topbar-title">
            <i class="bi bi-house-door"></i>Tableau de bord
        </h1>
        <div></div>
    </div>

    <!-- Page Content -->
    <div class="page-content">

        <!-- Alertes flash -->
        <% if (succes != null) { %>
        <div class="alert alert-success alert-dismissible fade show" role="alert">
            <i class="bi bi-check-circle-fill me-2"></i><%= succes %>
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <% } %>
        <% if (erreur != null) { %>
        <div class="alert alert-danger alert-dismissible fade show" role="alert">
            <i class="bi bi-exclamation-triangle-fill me-2"></i><%= erreur %>
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <% } %>

        <!-- Bienvenue -->
        <div class="mb-4">
            <p class="text-muted mb-1">Bienvenue,</p>
            <h2 class="fw-bold"><%= utilisateur.getLogin() %> <span class="badge bg-info ms-2"><%= utilisateur.getProfil() %></span></h2>
        </div>

        <!-- Statistiques -->
        <div class="row g-4 mb-5">
            <div class="col-md-6 col-lg-3">
                <div class="card bg-gradient">
                    <div class="card-body">
                        <div class="d-flex justify-content-between align-items-start">
                            <div>
                                <p class="text-muted mb-2 small">Réservations</p>
                                <h3 class="fw-bold mb-0" style="color: #0d6efd;">
                                    <%= request.getAttribute("nbReservations") %>
                                </h3>
                            </div>
                            <div style="width: 50px; height: 50px; background: rgba(13, 110, 253, 0.1); border-radius: 0.5rem; display: flex; align-items: center; justify-content: center;">
                                <i class="bi bi-calendar-check" style="color: #0d6efd; font-size: 1.5rem;"></i>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <% if (utilisateur.isManager()) { %>
            <div class="col-md-6 col-lg-3">
                <div class="card bg-gradient">
                    <div class="card-body">
                        <div class="d-flex justify-content-between align-items-start">
                            <div>
                                <p class="text-muted mb-2 small">Chiffre d'affaires</p>
                                <h3 class="fw-bold mb-0" style="color: #198754; font-size: 1.25rem;">
                                    <%= String.format("%,.0f", (Double) request.getAttribute("chiffreAffaire")) %> <span style="font-size: 0.7em;">FCFA</span>
                                </h3>
                            </div>
                            <div style="width: 50px; height: 50px; background: rgba(25, 135, 84, 0.1); border-radius: 0.5rem; display: flex; align-items: center; justify-content: center;">
                                <i class="bi bi-cash-coin" style="color: #198754; font-size: 1.5rem;"></i>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
            <% } %>
        </div>

        <!-- Modules -->
        <div class="mb-4">
            <h5 class="fw-bold mb-4">Accès rapide</h5>
            <div class="row g-4">
                <!-- Chambres -->
                <div class="col-md-6 col-lg-4">
                    <a href="<%= request.getContextPath() %>/chambres" class="text-decoration-none">
                        <div class="card h-100" style="border-left: 4px solid #0d6efd;">
                            <div class="card-body d-flex align-items-center gap-3">
                                <div style="width: 60px; height: 60px; background: rgba(13, 110, 253, 0.1); border-radius: 0.5rem; display: flex; align-items: center; justify-content: center; flex-shrink: 0;">
                                    <i class="bi bi-door-open" style="color: #0d6efd; font-size: 1.75rem;"></i>
                                </div>
                                <div>
                                    <h6 class="fw-bold mb-1">Chambres</h6>
                                    <p class="text-muted mb-0 small">Gérer les chambres</p>
                                </div>
                            </div>
                        </div>
                    </a>
                </div>

                <!-- Clients -->
                <div class="col-md-6 col-lg-4">
                    <a href="<%= request.getContextPath() %>/clients" class="text-decoration-none">
                        <div class="card h-100" style="border-left: 4px solid #198754;">
                            <div class="card-body d-flex align-items-center gap-3">
                                <div style="width: 60px; height: 60px; background: rgba(25, 135, 84, 0.1); border-radius: 0.5rem; display: flex; align-items: center; justify-content: center; flex-shrink: 0;">
                                    <i class="bi bi-people" style="color: #198754; font-size: 1.75rem;"></i>
                                </div>
                                <div>
                                    <h6 class="fw-bold mb-1">Clients</h6>
                                    <p class="text-muted mb-0 small">Gérer les clients</p>
                                </div>
                            </div>
                        </div>
                    </a>
                </div>

                <!-- Réservations -->
                <div class="col-md-6 col-lg-4">
                    <a href="<%= request.getContextPath() %>/reservations" class="text-decoration-none">
                        <div class="card h-100" style="border-left: 4px solid #ffc107;">
                            <div class="card-body d-flex align-items-center gap-3">
                                <div style="width: 60px; height: 60px; background: rgba(255, 193, 7, 0.1); border-radius: 0.5rem; display: flex; align-items: center; justify-content: center; flex-shrink: 0;">
                                    <i class="bi bi-calendar-check" style="color: #ffc107; font-size: 1.75rem;"></i>
                                </div>
                                <div>
                                    <h6 class="fw-bold mb-1">Réservations</h6>
                                    <p class="text-muted mb-0 small">Gérer les réservations</p>
                                </div>
                            </div>
                        </div>
                    </a>
                </div>
            </div>
        </div>

        <!-- Info Manager -->
        <% if (utilisateur.isManager()) { %>
        <div class="alert alert-info d-flex align-items-center gap-3">
            <i class="bi bi-shield-check fs-5"></i>
            <div>
                <strong>Accès Manager</strong><br>
                <small class="text-muted">Vous avez accès à des fonctionnalités supplémentaires : annulation de réservations, suppression de clients et de chambres.</small>
            </div>
        </div>
        <% } %>
    </div>

<%@ include file="includes/footer.jsp" %>
