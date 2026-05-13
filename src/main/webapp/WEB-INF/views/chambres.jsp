<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.Chambre, java.util.List" %>
<%
    List<Chambre> chambres  = (List<Chambre>) request.getAttribute("chambres");
    Chambre chambreAModifier = (Chambre) request.getAttribute("chambreAModifier");
    String erreur = (String) request.getAttribute("erreur");
    String succes = (String) session.getAttribute("succes");
    session.removeAttribute("succes");
%>
<%@ include file="includes/header.jsp" %>

    <!-- Topbar -->
    <div class="topbar">
        <h1 class="topbar-title">
            <i class="bi bi-door-open"></i>Chambres
        </h1>
        <div>
            <span class="badge bg-primary"><%= chambres != null ? chambres.size() : 0 %> chambre(s)</span>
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

            <!-- ── Formulaire d'ajout / modification ── -->
            <div class="col-lg-4">
                <div class="card">
                    <div class="card-header">
                        <i class="bi bi-<%= chambreAModifier != null ? "pencil" : "plus-circle" %> me-2"></i>
                        <%= chambreAModifier != null ? "Modifier la chambre" : "Ajouter une chambre" %>
                    </div>
                <div class="card-body">
                    <form action="<%= request.getContextPath() %>/chambres" method="post">
                        <input type="hidden" name="action"
                               value="<%= chambreAModifier != null ? "modifier" : "ajouter" %>">
                        <% if (chambreAModifier != null) { %>
                        <input type="hidden" name="id" value="<%= chambreAModifier.getId() %>">
                        <% } %>

                        <div class="mb-3">
                            <label class="form-label fw-semibold">Numéro de chambre</label>
                            <input type="text" class="form-control" name="numero" required
                                   value="<%= chambreAModifier != null ? chambreAModifier.getNumero() : "" %>"
                                   placeholder="Ex : 101">
                        </div>

                        <div class="mb-3">
                            <label class="form-label fw-semibold">Type</label>
                            <select class="form-select" name="type" required>
                                <option value="">-- Choisir un type --</option>
                                <option value="Standard"
                                    <%= chambreAModifier != null && "Standard".equals(chambreAModifier.getType()) ? "selected" : "" %>>
                                    Standard
                                </option>
                                <option value="Double"
                                    <%= chambreAModifier != null && "Double".equals(chambreAModifier.getType()) ? "selected" : "" %>>
                                    Double
                                </option>
                                <option value="Suite"
                                    <%= chambreAModifier != null && "Suite".equals(chambreAModifier.getType()) ? "selected" : "" %>>
                                    Suite
                                </option>
                            </select>
                        </div>

                        <div class="mb-3">
                            <label class="form-label fw-semibold">Prix / nuit (FCFA)</label>
                            <input type="number" class="form-control" name="prixNuit" required
                                   min="0" step="500"
                                   value="<%= chambreAModifier != null ? chambreAModifier.getPrixNuit() : "" %>"
                                   placeholder="Ex : 25000">
                        </div>

                        <% if (chambreAModifier != null) { %>
                        <div class="mb-3 form-check">
                            <input type="checkbox" class="form-check-input" name="disponible" id="disponible"
                                   <%= chambreAModifier.isDisponible() ? "checked" : "" %>>
                            <label class="form-check-label" for="disponible">Disponible</label>
                        </div>
                        <% } %>

                        <div class="d-grid gap-2">
                            <button type="submit" class="btn btn-primary">
                                <i class="bi bi-save me-1"></i>
                                <%= chambreAModifier != null ? "Enregistrer" : "Ajouter" %>
                            </button>
                            <% if (chambreAModifier != null) { %>
                            <a href="<%= request.getContextPath() %>/chambres" class="btn btn-outline-secondary">
                                Annuler
                            </a>
                            <% } %>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <!-- ── Tableau des chambres ── -->
            <div class="col-lg-8">
                <div class="card">
                    <div class="card-header d-flex justify-content-between align-items-center">
                        <span><i class="bi bi-door-open me-2"></i>Liste des chambres</span>
                    </div>
                <div class="card-body p-0">
                    <% if (chambres == null || chambres.isEmpty()) { %>
                    <div class="text-center text-muted py-5">
                        <i class="bi bi-inbox fs-1"></i>
                        <p class="mt-2">Aucune chambre enregistrée.</p>
                    </div>
                    <% } else { %>
                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="table-light">
                                <tr>
                                    <th>Numéro</th>
                                    <th>Type</th>
                                    <th>Prix / nuit</th>
                                    <th>Statut</th>
                                    <th class="text-center">Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                            <% for (Chambre c : chambres) { %>
                            <tr>
                                <td><strong><%= c.getNumero() %></strong></td>
                                <td>
                                    <span class="badge rounded-pill
                                        <%= "Suite".equals(c.getType()) ? "bg-warning text-dark" :
                                            "Double".equals(c.getType()) ? "bg-info text-dark" : "bg-secondary" %>">
                                        <%= c.getType() %>
                                    </span>
                                </td>
                                <td><%= String.format("%,.0f", c.getPrixNuit()) %> FCFA</td>
                                <td>
                                    <% if (c.isDisponible()) { %>
                                    <span class="badge bg-success"><i class="bi bi-check-circle me-1"></i>Disponible</span>
                                    <% } else { %>
                                    <span class="badge bg-danger"><i class="bi bi-x-circle me-1"></i>Occupée</span>
                                    <% } %>
                                </td>
                                <td class="text-center">
                                    <!-- Modifier -->
                                    <a href="<%= request.getContextPath() %>/chambres?action=modifier&id=<%= c.getId() %>"
                                       class="btn btn-sm btn-outline-primary me-1" title="Modifier">
                                        <i class="bi bi-pencil"></i>
                                    </a>
                                    <!-- Supprimer (manager uniquement) -->
                                    <% if (utilisateur.isManager()) { %>
                                    <form action="<%= request.getContextPath() %>/chambres" method="post"
                                          class="d-inline"
                                          onsubmit="return confirm('Supprimer la chambre <%= c.getNumero() %> ?')">
                                        <input type="hidden" name="action" value="supprimer">
                                        <input type="hidden" name="id" value="<%= c.getId() %>">
                                        <button type="submit" class="btn btn-sm btn-outline-danger" title="Supprimer">
                                            <i class="bi bi-trash"></i>
                                        </button>
                                    </form>
                                    <% } %>
                                </td>
                            </tr>
                            <% } %>
                            </tbody>
                        </table>
                    </div>
                    <% } %>
                </div>
            </div>
        </div>
    </div>
</div>

<%@ include file="includes/footer.jsp" %>
