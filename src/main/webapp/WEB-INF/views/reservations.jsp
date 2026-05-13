<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.Reservation, model.Chambre, model.Client, java.util.List" %>
<%
    List<Reservation> reservations = (List<Reservation>) request.getAttribute("reservations");
    List<Chambre>     chambres     = (List<Chambre>)     request.getAttribute("chambres");
    List<Client>      clients      = (List<Client>)      request.getAttribute("clients");
    String erreur = (String) request.getAttribute("erreur");
    String succes = (String) session.getAttribute("succes");
    session.removeAttribute("succes");
%>
<%@ include file="includes/header.jsp" %>

    <!-- Topbar -->
    <div class="topbar">
        <h1 class="topbar-title">
            <i class="bi bi-calendar-check"></i>Réservations
        </h1>
        <div>
            <span class="badge bg-warning text-dark"><%= reservations != null ? reservations.size() : 0 %> réservation(s)</span>
        </div>
    </div>

    <!-- Page Content -->
    <div class="page-content">

        <!-- Alertes -->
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

        <div class="row g-4">

            <!-- ── Formulaire de nouvelle réservation ── -->
            <div class="col-lg-4">
                <div class="card">
                    <div class="card-header">
                        <i class="bi bi-calendar-plus me-2"></i>Nouvelle réservation
                    </div>
                <div class="card-body">
                    <form action="<%= request.getContextPath() %>/reservations" method="post">
                        <input type="hidden" name="action" value="ajouter">

                        <!-- Sélection du client -->
                        <div class="mb-3">
                            <label class="form-label fw-semibold">Client</label>
                            <select class="form-select" name="idClient" required>
                                <option value="">-- Sélectionner un client --</option>
                                <% if (clients != null) {
                                    for (Client c : clients) { %>
                                <option value="<%= c.getId() %>">
                                    <%= c.getNom() %> <%= c.getPrenom() %>
                                </option>
                                <% } } %>
                            </select>
                        </div>

                        <!-- Sélection de la chambre -->
                        <div class="mb-3">
                            <label class="form-label fw-semibold">Chambre</label>
                            <select class="form-select" name="idChambre" required>
                                <option value="">-- Sélectionner une chambre --</option>
                                <% if (chambres != null) {
                                    for (Chambre c : chambres) { %>
                                <option value="<%= c.getId() %>">
                                    N° <%= c.getNumero() %> – <%= c.getType() %>
                                    (<%= String.format("%,.0f", c.getPrixNuit()) %> FCFA/nuit)
                                </option>
                                <% } } %>
                            </select>
                        </div>

                        <!-- Date d'arrivée -->
                        <div class="mb-3">
                            <label class="form-label fw-semibold">Date d'arrivée</label>
                            <input type="date" class="form-control" name="dateArrivee" required
                                   min="<%= java.time.LocalDate.now() %>">
                        </div>

                        <!-- Date de départ -->
                        <div class="mb-4">
                            <label class="form-label fw-semibold">Date de départ</label>
                            <input type="date" class="form-control" name="dateDepart" required
                                   min="<%= java.time.LocalDate.now().plusDays(1) %>">
                        </div>

                        <button type="submit" class="btn btn-warning w-100 fw-semibold">
                            <i class="bi bi-calendar-check me-1"></i>Enregistrer
                        </button>
                    </form>
                </div>
            </div>
        </div>

        <!-- ── Tableau des réservations ── -->
        <div class="col-lg-8">
            <div class="card">
                <div class="card-header d-flex justify-content-between align-items-center">
                    <span><i class="bi bi-calendar-week me-2"></i>Liste des réservations</span>
                </div>
                <div class="card-body p-0">
                    <% if (reservations == null || reservations.isEmpty()) { %>
                    <div class="text-center text-muted py-5">
                        <i class="bi bi-calendar-x fs-1"></i>
                        <p class="mt-2">Aucune réservation enregistrée.</p>
                    </div>
                    <% } else { %>
                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0 small">
                            <thead class="table-light">
                                <tr>
                                    <th>#</th>
                                    <th>Client</th>
                                    <th>Chambre</th>
                                    <th>Arrivée</th>
                                    <th>Départ</th>
                                    <th>Montant</th>
                                    <th>Statut</th>
                                    <% if (utilisateur.isManager()) { %><th>Action</th><% } %>
                                </tr>
                            </thead>
                            <tbody>
                            <% for (Reservation r : reservations) { %>
                            <tr>
                                <td class="text-muted"><%= r.getId() %></td>
                                <td>
                                    <% if (r.getClient() != null) { %>
                                    <strong><%= r.getClient().getNom() %></strong>
                                    <div class="text-muted" style="font-size:.8rem;">
                                        <%= r.getClient().getPrenom() %>
                                    </div>
                                    <% } %>
                                </td>
                                <td>
                                    <% if (r.getChambre() != null) { %>
                                    <span class="badge bg-secondary">N° <%= r.getChambre().getNumero() %></span>
                                    <div class="text-muted" style="font-size:.8rem;"><%= r.getChambre().getType() %></div>
                                    <% } %>
                                </td>
                                <td><%= r.getDateArrivee() %></td>
                                <td><%= r.getDateDepart() %></td>
                                <td class="fw-semibold">
                                    <%= String.format("%,.0f", r.getMontant()) %> FCFA
                                </td>
                                <td>
                                    <%
                                        String statut = r.getStatut();
                                        String badgeClass = "bg-secondary";
                                        String icon = "bi-question-circle";
                                        if ("Confirmée".equals(statut)) {
                                            badgeClass = "bg-success"; icon = "bi-check-circle";
                                        } else if ("Annulée".equals(statut)) {
                                            badgeClass = "bg-danger"; icon = "bi-x-circle";
                                        } else if ("Terminée".equals(statut)) {
                                            badgeClass = "bg-secondary"; icon = "bi-archive";
                                        }
                                    %>
                                    <span class="badge <%= badgeClass %>">
                                        <i class="bi <%= icon %> me-1"></i><%= statut %>
                                    </span>
                                </td>
                                <% if (utilisateur.isManager()) { %>
                                <td>
                                    <% if ("Confirmée".equals(r.getStatut())) { %>
                                    <form action="<%= request.getContextPath() %>/reservations" method="post"
                                          class="d-inline"
                                          onsubmit="return confirm('Annuler la réservation #<%= r.getId() %> ?')">
                                        <input type="hidden" name="action" value="annuler">
                                        <input type="hidden" name="id" value="<%= r.getId() %>">
                                        <button type="submit" class="btn btn-sm btn-outline-danger" title="Annuler">
                                            <i class="bi bi-x-lg"></i>
                                        </button>
                                    </form>
                                    <% } else { %>
                                    <span class="text-muted small">—</span>
                                    <% } %>
                                </td>
                                <% } %>
                            </tr>
                            <% } %>
                            </tbody>
                        </table>
                    </div>
                    <% } %>
                </div>
            </div>

            <!-- Note accès manager -->
            <% if (!utilisateur.isManager()) { %>
            <div class="alert alert-info mt-3 py-2 small">
                <i class="bi bi-info-circle me-1"></i>
                Seul le <strong>manager</strong> peut annuler une réservation.
            </div>
            <% } %>
        </div>
    </div>
</div>

<%@ include file="includes/footer.jsp" %>
