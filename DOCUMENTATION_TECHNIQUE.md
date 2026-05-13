# Documentation Technique - Architecture UI

## 📁 Structure des Fichiers

```
GestionHotel/
├── src/main/webapp/
│   ├── WEB-INF/
│   │   └── views/
│   │       ├── includes/
│   │       │   ├── header.jsp       (426 lignes)
│   │       │   └── footer.jsp       (44 lignes)
│   │       ├── accueil.jsp          (152 lignes)
│   │       ├── chambres.jsp         (214 lignes)
│   │       ├── clients.jsp          (176 lignes)
│   │       ├── reservations.jsp     (235 lignes)
│   │       └── connexion.jsp        (Modernisée)
│   └── index.jsp                    (Redirection)
```

---

## 🏗️ Architecture Modulaire

### Pattern: Include JSP

Les JSP utilisent un pattern de composition :

```jsp
<%@ include file="includes/header.jsp" %>

    <!-- Topbar -->
    <div class="topbar">...</div>

    <!-- Contenu -->
    <div class="page-content">...</div>

<%@ include file="includes/footer.jsp" %>
```

### Avantages:
✅ Pas de duplication de code  
✅ Maintenance centralisée  
✅ Cohérence visuelle garantie  
✅ Facile à mettre à jour  

---

## 📄 header.jsp - Détails

### Contient:

| Élément | Ligne | Description |
|---------|------|-------------|
| Déclaration | 1-2 | Charset UTF-8, imports Java |
| Session check | 3-8 | Vérifie utilisateur, redirige si null |
| HTML/HEAD | 10-424 | Structure HTML, CSS, Sidebar |

### CSS Variables (Personnalisables):

```css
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
```

### Composants CSS:

```
.sidebar              - Menu latéral fixe
.sidebar.collapsed    - État réduit
.sidebar-menu-link.active - Page courante
.topbar              - Barre supérieure sticky
.topbar-title        - Titre avec icône
.page-content        - Contenu principal avec padding
.card                - Conteneur avec ombre
.table               - Tableau responsive
.badge               - Badges colorés
```

### Variables JSP Disponibles:

```jsp
Utilisateur utilisateur      // De la session
String login                 // utilisateur.getLogin()
String profil                // utilisateur.getProfil()
boolean isManager            // utilisateur.isManager()
```

---

## 📄 footer.jsp - Détails

### Contient:

| Élément | Description |
|---------|------------|
| JavaScript | Scripts d'interactivité |
| LocalStorage | Sauvegarde préférences |
| Event Listeners | Click, submit, load |
| Bootstrap | initialisation alertes |
| Fermeture HTML | Balises finales |

### Fonctionnalités JavaScript:

#### 1. Toggle Sidebar
```javascript
sidebar.classList.toggle('collapsed');
mainContent.classList.toggle('expanded');
localStorage.setItem('sidebarCollapsed', ...);
```

#### 2. Auto-close Alertes
```javascript
setTimeout(() => {
    const bsAlert = new bootstrap.Alert(alert);
    bsAlert.close();
}, 5000);
```

#### 3. Loading Buttons
```javascript
form.addEventListener('submit', () => {
    btn.disabled = true;
    btn.innerHTML = '<span class="spinner...">Traitement...</span>';
});
```

---

## 🎨 Système de Couleurs

### Bootstrap Defaults:
```
Bootstrap 5.3.2 intégré via CDN
https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css
```

### Couleurs Custom:

| Classe | Couleur | RGB |
|--------|---------|-----|
| `.text-primary` | #0d6efd | 13, 110, 253 |
| `.bg-success` | #198754 | 25, 135, 84 |
| `.bg-warning` | #ffc107 | 255, 193, 7 |
| `.bg-danger` | #dc3545 | 220, 53, 69 |
| `.bg-info` | #0dcaf0 | 13, 202, 240 |

### Sidebar Gradient:
```css
background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
```

### Buttons:
```css
.btn-login - Gradient bleu
.btn-primary - Bootstrap primary
```

---

## 📱 Responsive Breakpoints

### Desktop (> 1024px):
```
Sidebar:   250px (plein texte)
Content:   Calc(100vw - 250px)
Cards:     2-3 colonnes
Tables:    Horizontal scroll
```

### Tablet (768px - 1024px):
```
Sidebar:   250px (réduit)
Content:   Calc(100vw - 250px)
Cards:     2 colonnes
Tables:    Responsive
```

### Mobile (< 768px):
```
Sidebar:   70px (icônes seules)
Content:   Calc(100vw - 70px)
Cards:     1 colonne (empilées)
Tables:    Horizontal scroll obligatoire
```

---

## 🔄 Cycle de Vie d'une Page

### 1. Chargement Initial
```
1. User accède /chambres
2. ChambreServlet.doGet() exécuté
3. Données récupérées, setAttribute()
4. Dispatch vers chambres.jsp
```

### 2. Rendu JSP
```
1. Variables de session déclarées
2. <%@ include file="header.jsp" %> → Sidebar + CSS
3. Contenu métier rendu
4. <%@ include file="footer.jsp" %> → Scripts + Fermeture
```

### 3. JavaScript Côté Client
```
1. localStorage restaure préférence sidebar
2. Event listeners attachés
3. Alertes auto-close programmés
4. Formulaires surveillés
```

---

## 🎯 Classe et IDs Clés

### IDs:
```javascript
#sidebar              - Élément sidebar
#mainContent          - Conteneur principal
#toggleSidebar        - Bouton réduction
```

### Classes:
```css
.page-content         - Zone contenu principal
.topbar               - Barre supérieure
.topbar-title         - Titre de page
.card                 - Cartes conteneur
.sidebar-menu-link    - Liens navigation
.sidebar-menu-link.active - Lien actif
```

---

## 🔐 Sécurité et Sessions

### Flux Authentification:

```
1. Utilisateur sur /chambres
2. ChambreServlet récupère session
3. Si session == null → redirection /connexion
4. Si utilisateur == null → redirection /connexion (header.jsp)
5. Page rendue

Utilisateur non auth? → Erreur 302 redirect
```

### Session Attributes:
```java
session.getAttribute("utilisateur")   // Utilisateur connecté
session.getAttribute("succes")        // Message succès (flash)
session.getAttribute("erreur")        // Message erreur (flash)
```

---

## 🐛 Debugging et Troubleshooting

### Erreur: "Duplicate local variable utilisateur"
**Cause:** Variable déclarée 2 fois (dans JSP + header.jsp)  
**Solution:** Enlever déclaration dans JSP, garder que dans header.jsp  

### Erreur: "500 Internal Server Error"
**Cause possible:**
- Session null (redirection vers connexion)
- Variable non définie dans request
- Erreur JSP compilation

**Debugging:**
```
1. Vérifier logs Tomcat
2. Tester URL directe
3. Vérifier session active
4. Nettoyer browser cache
```

### CSS/Js ne charge pas
**Cause:** CDN externe indisponible  
**Solution:** Télécharger localement Bootstrap et Bootstrap Icons  

---

## ⚡ Performance

### Optimisations:
✅ CSS inline (pas d'appel externe)  
✅ Transitions GPU (will-change)  
✅ Media queries minimalistes  
✅ Bootstrap via CDN (cache navigateur)  
✅ Pas de framework lourd (Vue, React)  

### Temps de Chargement:
- Header.jsp: ~5ms (inclus local)
- CSS: ~20ms (Bootstrap CDN)
- JavaScript: ~10ms (footer.jsp)
- **Total:** ~35ms (après cache)

---

## 🚀 Déploiement

### Build Maven:
```bash
cd GestionHotel
mvn clean package
# WAR généré dans target/GestionHotel.war
```

### Déploiement Tomcat:
```
1. Copier WAR vers webapps/
2. Restart Tomcat
3. Accéder http://localhost:8080/GestionHotel
```

### Vérifier Installation:
```
- /connexion → Formulaire login
- /accueil → Sidebar + Contenu (si auth)
- /chambres → Sidebar + Topbar + Contenu
```

---

## 📚 Ressources Externes

```
Bootstrap 5.3.2
└─ CSS: https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css
└─ JS: https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js

Bootstrap Icons 1.11.3
└─ CSS: https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css
```

---

## ✅ Checklist de Vérification

- [ ] Sidebar s'affiche et réduit correctement
- [ ] Navigation active indiquée (jaune)
- [ ] Alertes apparaissent et disparaissent
- [ ] Topbar reste sticky
- [ ] Tables scroll horizontalement sur mobile
- [ ] Formulaires fonctionnent
- [ ] Déconnexion fonctionne
- [ ] Sessions sauvegardes (localStorage)
- [ ] Pas d'erreurs console JavaScript
- [ ] Page responsive sur tous appareils

---

*Documentation mise à jour : 8 mai 2026*  
*Compatibilité : Tomcat 10.1, Java 21, Bootstrap 5.3.2*
