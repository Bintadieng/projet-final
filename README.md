# API Boutique - Gestion de Produits

## Description
API REST développée avec Spring Boot pour la gestion de produits d'une boutique. L'application intègre un système d'authentification JWT avec gestion des rôles (Client/Manager).

## Technologies utilisées
- **Spring Boot 3.2.1**
- **Spring Security** (Authentification JWT)
- **Spring Data JPA** (Accès aux données)
- **Lombok** (Réduction du code boilerplate)
- **Swagger/OpenAPI** (Documentation API)
- **H2 Database** (Développement)
- **MySQL** (Production)
- **JUnit 5** (Tests unitaires)

## Configuration des environnements

### Environnement de développement (dev)
- Base de données H2 en mémoire
- Console H2 activée : `http://localhost:8080/h2-console`
- Recréation automatique de la base à chaque démarrage
- Logs détaillés activés

### Environnement de production (prod)
- Base de données MySQL
- Logs optimisés pour la production
- Configuration sécurisée

### Variable d'environnement
Définir la variable `BOUTIQUE_ENV` pour choisir l'environnement :
```bash
export BOUTIQUE_ENV=dev  # ou prod
```

## Démarrage de l'application

### Prérequis
- Java 17+
- Maven 3.6+

### Commandes
```bash
# Démarrage en mode développement
mvn spring-boot:run

# Démarrage en mode production
BOUTIQUE_ENV=prod mvn spring-boot:run

# Tests
mvn test

# Build
mvn clean package
```

## Utilisateurs par défaut

L'application crée automatiquement les utilisateurs suivants au démarrage :

### Manager
- **Username:** manager
- **Password:** password
- **Email:** manager@boutique.com
- **Rôle:** MANAGER

### Clients
- **Username:** client1, client2, client3, client4
- **Password:** password (pour tous)
- **Email:** client1@boutique.com, client2@boutique.com, etc.
- **Rôle:** CLIENT

## Endpoints API

### Authentification
- `POST /api/auth/login` - Connexion utilisateur

### Produits
- `GET /api/produits` - Liste des produits (accessible à tous)
- `GET /api/produits/{id}` - Détail d'un produit (accessible à tous)
- `POST /api/produits` - Créer un produit (CLIENT + MANAGER)
- `PUT /api/produits/{id}` - Modifier un produit (MANAGER uniquement)
- `DELETE /api/produits/{id}` - Supprimer un produit (MANAGER uniquement)
- `GET /api/produits/search?keyword=...` - Rechercher des produits

## Permissions par rôle

### Tout le monde (non authentifié)
- ✅ Consulter la liste des produits
- ✅ Voir les détails d'un produit
- ✅ Rechercher des produits

### CLIENT
- ✅ Toutes les permissions ci-dessus
- ✅ Créer un nouveau produit

### MANAGER
- ✅ Toutes les permissions CLIENT
- ✅ Modifier un produit existant
- ✅ Supprimer un produit

## Documentation API

Une fois l'application démarrée, la documentation Swagger est accessible à :
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **API Docs:** `http://localhost:8080/api-docs`

## Authentification JWT

### Connexion
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"manager","password":"password"}'
```

### Utilisation du token
```bash
curl -X POST http://localhost:8080/api/produits \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"nom":"Nouveau Produit","description":"Description","prixUnitaire":29.99}'
```

## Tests

### Exécution des tests
```bash
# Tous les tests
mvn test

# Tests d'une classe spécifique
mvn test -Dtest=ProduitServiceTest

# Tests avec couverture
mvn test jacoco:report
```

### Types de tests inclus
- **Tests unitaires des services**
- **Tests d'intégration des contrôleurs**
- **Tests de sécurité JWT**
- **Tests avec authentification et autorisation**

## Structure du projet

```
src/
├── main/java/com/boutique/
│   ├── config/          # Configuration Spring
│   ├── controller/      # Contrôleurs REST
│   ├── dto/            # Objets de transfert de données
│   ├── entity/         # Entités JPA
│   ├── repository/     # Repositories JPA
│   ├── security/       # Configuration sécurité JWT
│   └── service/        # Services métier
├── main/resources/
│   └── application.yml # Configuration application
└── test/java/          # Tests unitaires et d'intégration
```

## Base de données

### Entité Produit
- `id` (Long) - Identifiant unique
- `nom` (String) - Nom du produit
- `description` (String) - Description détaillée
- `prixUnitaire` (BigDecimal) - Prix unitaire

### Entité Utilisateur
- `id` (Long) - Identifiant unique
- `username` (String) - Nom d'utilisateur
- `email` (String) - Adresse email
- `password` (String) - Mot de passe hashé
- `roles` (Set<Role>) - Rôles assignés

### Entité Role
- `id` (Long) - Identifiant unique
- `nom` (String) - Nom du rôle (CLIENT, MANAGER)

## Sécurité

- **Authentification JWT** avec expiration (24h)
- **Hashage des mots de passe** avec BCrypt
- **CORS configuré** pour les applications front-end
- **Validation des données** avec Bean Validation
- **Gestion des erreurs** centralisée

## Développement

### Ajout d'un nouveau endpoint
1. Créer le DTO si nécessaire
2. Ajouter la méthode dans le service
3. Créer l'endpoint dans le contrôleur
4. Configurer les permissions dans SecurityConfig
5. Écrire les tests unitaires

### Ajout d'un nouveau rôle
1. Ajouter le rôle dans DataInitializer
2. Mettre à jour SecurityConfig
3. Créer les utilisateurs de test
4. Mettre à jour la documentation