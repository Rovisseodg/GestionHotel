<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.Utilisateur" %>
<%
    Utilisateur utilisateur = (Utilisateur) session.getAttribute("utilisateur");
    if (utilisateur == null) {
        response.sendRedirect(request.getContextPath() + "/connexion");
        return;
    }
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${pageTitle} – LOKIDO SARL</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <style>
        :root {
            --primary-color: #0d6efd;
            --secondary-color: #6c757d;
            --success-color: #198754;
            --danger-color: #dc3545;
            --warning-color: #ffc107;
            --info-color: #0dcaf0;
            --light-bg: #f8f9fa;
            --sidebar-width: 250px;
            --sidebar-collapse-width: 80px;
            --transition-speed: 0.3s;
        }

        * {
            transition: background-color var(--transition-speed) ease,
                        color var(--transition-speed) ease;
        }

        body {
            margin: 0;
            padding: 0;
            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
            background-color: var(--light-bg);
        }

        .sidebar {
            position: fixed;
            top: 0;
            left: 0;
            height: 100vh;
            width: var(--sidebar-width);
            background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
            color: white;
            padding-top: 0;
            z-index: 1000;
            overflow-y: auto;
            box-shadow: 2px 0 10px rgba(0, 0, 0, 0.1);
            transition: width var(--transition-speed) ease;
        }

        .sidebar.collapsed {
            width: var(--sidebar-collapse-width);
        }

        .sidebar-header {
            padding: 1.5rem;
            border-bottom: 1px solid rgba(255, 255, 255, 0.1);
            display: flex;
            align-items: center;
            justify-content: space-between;
        }

        .sidebar-brand {
            display: flex;
            align-items: center;
            gap: 10px;
            color: white;
            text-decoration: none;
            font-weight: 700;
            font-size: 1.1rem;
        }

        .sidebar.collapsed .sidebar-brand span {
            display: none;
        }

        .sidebar-menu {
            list-style: none;
            padding: 1rem 0;
            margin: 0;
        }

        .sidebar-menu-item {
            margin: 0.25rem 0;
        }

        .sidebar-menu-link {
            display: flex;
            align-items: center;
            gap: 15px;
            padding: 0.875rem 1.5rem;
            color: rgba(255, 255, 255, 0.8);
            text-decoration: none;
            border-left: 4px solid transparent;
            transition: all var(--transition-speed) ease;
        }

        .sidebar-menu-link:hover {
            background-color: rgba(255, 255, 255, 0.1);
            color: white;
            border-left-color: #0dcaf0;
        }

        .sidebar-menu-link.active {
            background-color: rgba(255, 255, 255, 0.15);
            color: white;
            border-left-color: #ffc107;
            font-weight: 600;
        }

        .sidebar-menu-link i {
            width: 25px;
            text-align: center;
            font-size: 1.1rem;
        }

        .sidebar.collapsed .sidebar-menu-link span {
            display: none;
        }

        .sidebar.collapsed .sidebar-menu-link {
            justify-content: center;
            padding-left: 0;
            padding-right: 0;
        }

        .sidebar-user {
            position: absolute;
            bottom: 0;
            width: 100%;
            padding: 1.5rem;
            border-top: 1px solid rgba(255, 255, 255, 0.1);
            background-color: rgba(0, 0, 0, 0.2);
        }

        .user-avatar {
            width: 40px;
            height: 40px;
            background: linear-gradient(135deg, #0dcaf0, #0d6efd);
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            color: white;
            font-weight: bold;
            margin-bottom: 0.5rem;
        }

        .user-name {
            font-size: 0.9rem;
            font-weight: 600;
            margin: 0;
        }

        .user-role {
            font-size: 0.75rem;
            color: rgba(255, 255, 255, 0.7);
            margin: 0.25rem 0 0.5rem;
        }

        .user-logout {
            width: 100%;
            background-color: rgba(255, 255, 255, 0.1);
            border: 1px solid rgba(255, 255, 255, 0.2);
            color: white;
            padding: 0.5rem;
            border-radius: 0.375rem;
            font-size: 0.85rem;
            text-decoration: none;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 0.5rem;
            transition: all var(--transition-speed) ease;
        }

        .user-logout:hover {
            background-color: rgba(220, 53, 69, 0.3);
            border-color: #dc3545;
            color: white;
        }

        .sidebar.collapsed .sidebar-user {
            padding: 1rem;
        }

        .sidebar.collapsed .user-avatar {
            margin-bottom: 1rem;
        }

        .sidebar.collapsed .user-name,
        .sidebar.collapsed .user-role {
            display: none;
        }

        .sidebar.collapsed .user-logout {
            padding: 0.75rem;
        }

        .main-content {
            margin-left: var(--sidebar-width);
            transition: margin-left var(--transition-speed) ease;
        }

        .main-content.expanded {
            margin-left: var(--sidebar-collapse-width);
        }

        .topbar {
            background: white;
            padding: 1rem 2rem;
            box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
            display: flex;
            align-items: center;
            justify-content: space-between;
            position: sticky;
            top: 0;
            z-index: 100;
        }

        .topbar-title {
            margin: 0;
            font-size: 1.5rem;
            font-weight: 700;
            color: #1e3c72;
            display: flex;
            align-items: center;
            gap: 10px;
        }

        .page-content {
            padding: 2rem;
        }

        /* Animations */
        @keyframes slideInUp {
            from {
                opacity: 0;
                transform: translateY(10px);
            }
            to {
                opacity: 1;
                transform: translateY(0);
            }
        }

        .page-content > * {
            animation: slideInUp 0.3s ease;
        }

        /* Cards */
        .card {
            border: none;
            border-radius: 0.75rem;
            box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
            transition: all var(--transition-speed) ease;
        }

        .card:hover {
            box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
        }

        .card-header {
            background-color: var(--light-bg);
            border-bottom: 1px solid #e9ecef;
            font-weight: 600;
            padding: 1.25rem;
        }

        /* Badges */
        .badge {
            padding: 0.5rem 0.75rem;
            font-weight: 500;
            font-size: 0.85rem;
        }

        /* Buttons */
        .btn {
            border-radius: 0.375rem;
            font-weight: 500;
            transition: all var(--transition-speed) ease;
        }

        .btn-primary {
            background-color: var(--primary-color);
            border-color: var(--primary-color);
        }

        .btn-primary:hover {
            background-color: #0b5ed7;
            border-color: #0b5ed7;
        }

        /* Tables */
        .table {
            margin-bottom: 0;
        }

        .table thead th {
            border-bottom: 2px solid #e9ecef;
            font-weight: 600;
            color: #495057;
            background-color: var(--light-bg);
        }

        .table tbody tr {
            transition: all var(--transition-speed) ease;
        }

        .table tbody tr:hover {
            background-color: #f8f9fa;
        }

        /* Responsive */
        @media (max-width: 768px) {
            :root {
                --sidebar-width: 70px;
                --sidebar-collapse-width: 70px;
            }

            .sidebar {
                width: 70px;
            }

            .sidebar-header {
                justify-content: center;
                padding: 1rem;
            }

            .sidebar-menu-link {
                padding: 0.875rem 0.75rem;
                justify-content: center;
            }

            .sidebar-menu-link span {
                display: none;
            }

            .sidebar-user {
                padding: 1rem 0.75rem;
            }

            .user-logout {
                font-size: 0.7rem;
            }

            .main-content {
                margin-left: 70px;
            }

            .topbar {
                padding: 1rem;
            }

            .topbar-title {
                font-size: 1.25rem;
            }

            .page-content {
                padding: 1rem;
            }
        }
    </style>
</head>
<body>
<!-- Sidebar -->
<aside class="sidebar" id="sidebar">
    <div class="sidebar-header">
        <a href="<%= request.getContextPath() %>/accueil" class="sidebar-brand">
            <i class="bi bi-building" style="font-size: 1.3rem;"></i>
            <span>LOKIDO</span>
        </a>
        <button class="btn btn-link text-white p-0" id="toggleSidebar" title="Toggle sidebar">
            <i class="bi bi-chevron-left"></i>
        </button>
    </div>

    <ul class="sidebar-menu">
        <li class="sidebar-menu-item">
            <a href="<%= request.getContextPath() %>/accueil" class="sidebar-menu-link <%= request.getRequestURI().endsWith("/accueil") ? "active" : "" %>">
                <i class="bi bi-house-door"></i>
                <span>Tableau de bord</span>
            </a>
        </li>
        <li class="sidebar-menu-item">
            <a href="<%= request.getContextPath() %>/chambres" class="sidebar-menu-link <%= request.getRequestURI().endsWith("/chambres") ? "active" : "" %>">
                <i class="bi bi-door-open"></i>
                <span>Chambres</span>
            </a>
        </li>
        <li class="sidebar-menu-item">
            <a href="<%= request.getContextPath() %>/clients" class="sidebar-menu-link <%= request.getRequestURI().endsWith("/clients") ? "active" : "" %>">
                <i class="bi bi-people"></i>
                <span>Clients</span>
            </a>
        </li>
        <li class="sidebar-menu-item">
            <a href="<%= request.getContextPath() %>/reservations" class="sidebar-menu-link <%= request.getRequestURI().endsWith("/reservations") ? "active" : "" %>">
                <i class="bi bi-calendar-check"></i>
                <span>Réservations</span>
            </a>
        </li>
    </ul>

    <div class="sidebar-user">
        <div class="user-avatar"><%= utilisateur.getLogin().charAt(0) %></div>
        <p class="user-name"><%= utilisateur.getLogin() %></p>
        <p class="user-role"><%= utilisateur.getProfil() %></p>
        <a href="<%= request.getContextPath() %>/deconnexion" class="user-logout">
            <i class="bi bi-box-arrow-right"></i>
            <span>Déconnexion</span>
        </a>
    </div>
</aside>

<!-- Main Content -->
<div class="main-content" id="mainContent">
