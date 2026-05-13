<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.Client, java.util.List" %>
<%
    List<Client> clients = (List<Client>) request.getAttribute("clients");
    String erreur = (String) request.getAttribute("erreur");
    String succes = (String) session.getAttribute("succes");
    session.removeAttribute("succes");
%>
<%@ include file="includes/header.jsp" %>

    <!-- Topbar -->
    <div class="topbar">
        <h1 class="topbar-title">
            <i class="bi bi-people"></i>Clients
        </h1>
        <div>
            <span class="badge bg-success"><%= clients != null ? clients.size() : 0 %> client(s)</span>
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

            <!-- ── Formulaire d'ajout ── -->
            <div class="col-lg-4">
                <div class="card">
                    <div class="card-header">
                        <i class="bi bi-person-plus me-2"></i>Ajouter un client
                    </div>
                <div class="card-body">
                    <form action="<%= request.getContextPath() %>/clients" method="post">
                        <input type="hidden" name="action" value="ajouter">

                        <div class="mb-3">
                            <label class="form-label fw-semibold">Nom</label>
                            <input type="text" class="form-control" name="nom" required placeholder="Nom de famille">
                        </div>
                        <div class="mb-3">
                            <label class="form-label fw-semibold">Prénom</label>
                            <input type="text" class="form-control" name="prenom" required placeholder="Prénom">
                        </div>
                        <div class="mb-3">
                            <label class="form-label fw-semibold">Email</label>
                            <input type="email" class="form-control" name="email" required placeholder="email@exemple.com">
                        </div>
                        <div class="mb-4">
                            <label class="form-label fw-semibold">Téléphone</label>
                            <input type="tel" class="form-control" name="telephone" placeholder="+226 70 00 00 00">
                        </div>

                        <button type="submit" class="btn btn-success w-100">
                            <i class="bi bi-person-plus me-1"></i>Enregistrer
                        </button>
                    </form>
                </div>
            </div>
        </div>

        <!-- ── Tableau des clients ── -->
            <div class="col-lg-8">
                <div class="card">
                    <div class="card-header d-flex justify-content-between align-items-center">
                        <span><i class="bi bi-people me-2"></i>Liste des clients</span>
                    </div>
                <div class="card-body p-0">
                    <% if (clients == null || clients.isEmpty()) { %>
                    <div class="text-center text-muted py-5">
                        <i class="bi bi-people fs-1"></i>
                        <p class="mt-2">Aucun client enregistré.</p>
                    </div>
                    <% } else { %>
                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="table-light">
                                <tr>
                                    <th>#</th>
                                    <th>Nom complet</th>
                                    <th>Email</th>
                                    <th>Téléphone</th>
                                    <% if (utilisateur.isManager()) { %><th class="text-center">Action</th><% } %>
                                </tr>
                            </thead>
                            <tbody>
                            <% for (Client c : clients) { %>
                            <tr>
                                <td class="text-muted small"><%= c.getId() %></td>
                                <td>
                                    <div class="d-flex align-items-center gap-2">
                                        <div class="bg-success rounded-circle d-flex align-items-center
                                                    justify-content-center text-white fw-bold"
                                             style="width:36px;height:36px;font-size:.85rem;">
                                            <%= c.getNom().charAt(0) %><%= c.getPrenom().charAt(0) %>
                                        </div>
                                        <div>
                                            <div class="fw-semibold"><%= c.getNom() %> <%= c.getPrenom() %></div>
                                        </div>
                                    </div>
                                </td>
                                <td><%= c.getEmail() %></td>
                                <td><%= c.getTelephone() != null ? c.getTelephone() : "—" %></td>
                                <% if (utilisateur.isManager()) { %>
                                <td class="text-center">
                                    <form action="<%= request.getContextPath() %>/clients" method="post"
                                          class="d-inline"
                                          onsubmit="return confirm('Supprimer <%= c.getNom() %> <%= c.getPrenom() %> ?')">
                                        <input type="hidden" name="action" value="supprimer">
                                        <input type="hidden" name="id" value="<%= c.getId() %>">
                                        <button type="submit" class="btn btn-sm btn-outline-danger" title="Supprimer">
                                            <i class="bi bi-trash"></i>
                                        </button>
                                    </form>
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
                Seul le <strong>manager</strong> peut supprimer un client.
            </div>
            <% } %>
        </div>
    </div>
</div>

<%@ include file="includes/footer.jsp" %>
