<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Connexion – LOKIDO SARL</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        body {
            background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
            min-height: 100vh;
            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
            display: flex;
            align-items: center;
            justify-content: center;
        }

        .login-container {
            width: 100%;
            max-width: 420px;
            padding: 1rem;
        }

        .login-card {
            border: none;
            border-radius: 12px;
            box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
            overflow: hidden;
            animation: slideIn 0.4s ease;
        }

        @keyframes slideIn {
            from {
                opacity: 0;
                transform: translateY(20px);
            }
            to {
                opacity: 1;
                transform: translateY(0);
            }
        }

        .login-header {
            background: linear-gradient(135deg, #0d6efd, #0dcaf0);
            padding: 2rem 1.5rem;
            text-align: center;
            color: white;
        }

        .login-header i {
            font-size: 2.5rem;
            margin-bottom: 1rem;
            display: block;
        }

        .login-header h4 {
            font-weight: 700;
            letter-spacing: 0.5px;
            margin-bottom: 0.5rem;
        }

        .login-header p {
            font-size: 0.9rem;
            opacity: 0.95;
            margin: 0;
        }

        .login-body {
            padding: 2rem;
        }

        .login-body h5 {
            text-align: center;
            color: #1e3c72;
            font-weight: 600;
            margin-bottom: 2rem;
        }

        .form-label {
            font-weight: 600;
            color: #333;
            margin-bottom: 0.5rem;
            font-size: 0.9rem;
        }

        .input-group .input-group-text {
            background-color: #f0f3ff;
            border: 1px solid #e0e7ff;
            color: #0d6efd;
        }

        .form-control {
            border: 1px solid #e0e7ff;
            padding: 0.75rem;
            border-radius: 0.375rem;
            transition: all 0.3s ease;
        }

        .form-control:focus {
            border-color: #0d6efd;
            box-shadow: 0 0 0 0.2rem rgba(13, 110, 253, 0.15);
        }

        .btn-login {
            background: linear-gradient(135deg, #0d6efd, #0dcaf0);
            border: none;
            padding: 0.75rem;
            font-weight: 600;
            border-radius: 0.375rem;
            transition: all 0.3s ease;
            color: white;
        }

        .btn-login:hover {
            transform: translateY(-2px);
            box-shadow: 0 10px 20px rgba(13, 110, 253, 0.3);
        }

        .alert-custom {
            border-left: 4px solid #dc3545;
            background-color: #ffe6e6;
            border: none;
            border-radius: 0.375rem;
        }

        .login-footer {
            text-align: center;
            padding: 1rem;
            background-color: #f8f9fa;
            border-top: 1px solid #e9ecef;
            color: #6c757d;
            font-size: 0.85rem;
        }

        .mb-4 {
            margin-bottom: 1.5rem;
        }
    </style>
</head>
<body>
    <div class="login-container">
        <div class="card login-card">
            <!-- En-tête -->
            <div class="login-header">
                <i class="bi bi-building"></i>
                <h4>LOKIDO SARL</h4>
                <p>Gestion Hôtelière</p>
            </div>

            <!-- Formulaire -->
            <div class="login-body">
                <h5>Connexion à l'application</h5>

                <!-- Message d'erreur -->
                <% if (request.getAttribute("erreur") != null) { %>
                <div class="alert alert-custom alert-dismissible fade show mb-4" role="alert">
                    <div class="d-flex align-items-start">
                        <i class="bi bi-exclamation-circle-fill me-2 mt-1"></i>
                        <div>
                            <strong>Erreur :</strong><br>
                            <%= request.getAttribute("erreur") %>
                        </div>
                    </div>
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
                <% } %>

                <form action="<%= request.getContextPath() %>/connexion" method="post">
                    <!-- Champ Login -->
                    <div class="mb-4">
                        <label for="login" class="form-label">Identifiant</label>
                        <div class="input-group">
                            <span class="input-group-text"><i class="bi bi-person"></i></span>
                            <input type="text" class="form-control" id="login" name="login"
                                   placeholder="Votre identifiant" required autofocus>
                        </div>
                    </div>

                    <!-- Champ Mot de passe -->
                    <div class="mb-4">
                        <label for="motdepasse" class="form-label">Mot de passe</label>
                        <div class="input-group">
                            <span class="input-group-text"><i class="bi bi-lock"></i></span>
                            <input type="password" class="form-control" id="motdepasse" name="motdepasse"
                                   placeholder="Votre mot de passe" required>
                        </div>
                    </div>

                    <!-- Bouton Connexion -->
                    <button type="submit" class="btn btn-login w-100 py-2">
                        <i class="bi bi-box-arrow-in-right me-2"></i>Se connecter
                    </button>
                </form>
            </div>

            <!-- Pied de page -->
            <div class="login-footer">
                <small>&copy; 2026 LOKIDO SARL – Tous droits réservés</small>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
