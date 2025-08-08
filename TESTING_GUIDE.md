# Guide de Test - API Boutique

## Tests avec Swagger UI

### Accès à Swagger
1. Démarrer l'application : `mvn spring-boot:run`
2. Ouvrir : `http://localhost:8080/swagger-ui.html`

### Tests CRUD sans authentification

#### 1. Lister les produits
- **Endpoint:** `GET /api/produits`
- **Statut attendu:** 200 OK
- **Résultat:** Liste vide (base recréée à chaque démarrage)

#### 2. Rechercher des produits
- **Endpoint:** `GET /api/produits/search?keyword=test`
- **Statut attendu:** 200 OK
- **Résultat:** Liste vide

### Tests avec authentification

#### 1. Connexion Manager
- **Endpoint:** `POST /api/auth/login`
- **Body:**
```json
{
  "username": "manager",
  "password": "password"
}
```
- **Statut attendu:** 200 OK
- **Résultat:** Token JWT à copier

#### 2. Autorisation dans Swagger
- Cliquer sur le bouton "Authorize" en haut à droite
- Entrer : `Bearer YOUR_JWT_TOKEN`
- Cliquer "Authorize"

#### 3. Créer un produit (Manager)
- **Endpoint:** `POST /api/produits`
- **Body:**
```json
{
  "nom": "Laptop Dell",
  "description": "Ordinateur portable professionnel",
  "prixUnitaire": 899.99
}
```
- **Statut attendu:** 201 Created

#### 4. Modifier un produit (Manager)
- **Endpoint:** `PUT /api/produits/1`
- **Body:**
```json
{
  "nom": "Laptop Dell XPS",
  "description": "Ordinateur portable haut de gamme",
  "prixUnitaire": 1299.99
}
```
- **Statut attendu:** 200 OK

#### 5. Supprimer un produit (Manager)
- **Endpoint:** `DELETE /api/produits/1`
- **Statut attendu:** 204 No Content

#### 6. Tests avec Client
- Se connecter avec `client1/password`
- Essayer de modifier un produit → **403 Forbidden**
- Essayer de supprimer un produit → **403 Forbidden**
- Créer un produit → **201 Created** ✅

## Tests avec curl

### Connexion et récupération du token
```bash
# Connexion Manager
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"manager","password":"password"}' \
  | jq -r '.token')

echo "Token: $TOKEN"
```

### Tests CRUD complets
```bash
# 1. Créer un produit
curl -X POST http://localhost:8080/api/produits \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"nom":"Smartphone","description":"Téléphone intelligent","prixUnitaire":599.99}'

# 2. Lister les produits
curl -X GET http://localhost:8080/api/produits

# 3. Récupérer un produit par ID
curl -X GET http://localhost:8080/api/produits/1

# 4. Modifier le produit
curl -X PUT http://localhost:8080/api/produits/1 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"nom":"Smartphone Pro","description":"Téléphone haut de gamme","prixUnitaire":799.99}'

# 5. Rechercher des produits
curl -X GET "http://localhost:8080/api/produits/search?keyword=smartphone"

# 6. Supprimer le produit
curl -X DELETE http://localhost:8080/api/produits/1 \
  -H "Authorization: Bearer $TOKEN"
```

## Tests unitaires

### Exécution
```bash
# Tous les tests
mvn test

# Tests avec rapport détaillé
mvn test -Dtest.verbose=true

# Tests d'une classe spécifique
mvn test -Dtest=ProduitControllerTest
```

### Couverture des tests
- **ProduitService:** Tests CRUD complets
- **ProduitController:** Tests avec authentification
- **AuthController:** Tests de connexion
- **JwtUtils:** Tests de génération et validation JWT

### Résultats attendus
```
[INFO] Tests run: 15, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 15, Failures: 0, Errors: 0, Skipped: 0
```

## Scénarios de test complets

### Scénario 1: Utilisateur non authentifié
1. ✅ Consulter la liste des produits
2. ✅ Voir les détails d'un produit
3. ❌ Créer un produit (401 Unauthorized)
4. ❌ Modifier un produit (401 Unauthorized)
5. ❌ Supprimer un produit (401 Unauthorized)

### Scénario 2: Client authentifié
1. ✅ Toutes les actions du scénario 1
2. ✅ Créer un produit
3. ❌ Modifier un produit (403 Forbidden)
4. ❌ Supprimer un produit (403 Forbidden)

### Scénario 3: Manager authentifié
1. ✅ Toutes les actions possibles
2. ✅ CRUD complet sur les produits

## Captures d'écran recommandées

### Pour le rapport
1. **Swagger UI** - Page d'accueil avec tous les endpoints
2. **Authentification** - Réponse de login avec token
3. **Autorisation** - Bouton Authorize configuré
4. **GET /api/produits** - Liste des produits
5. **POST /api/produits** - Création réussie (201)
6. **PUT /api/produits/{id}** - Modification réussie (200)
7. **DELETE /api/produits/{id}** - Suppression réussie (204)
8. **Tests d'autorisation** - Erreur 403 pour client tentant de supprimer
9. **Console H2** - Structure de la base de données
10. **Tests JUnit** - Résultats d'exécution des tests

## Validation des données

### Tests de validation
```bash
# Produit avec prix négatif (400 Bad Request)
curl -X POST http://localhost:8080/api/produits \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"nom":"Test","description":"Test","prixUnitaire":-10.00}'

# Produit sans nom (400 Bad Request)
curl -X POST http://localhost:8080/api/produits \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"description":"Test","prixUnitaire":10.00}'
```

## Base de données H2

### Accès à la console
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: (vide)

### Requêtes utiles
```sql
-- Voir tous les produits
SELECT * FROM produits;

-- Voir tous les utilisateurs
SELECT * FROM utilisateurs;

-- Voir les rôles
SELECT * FROM roles;

-- Voir les associations utilisateur-rôle
SELECT u.username, r.nom 
FROM utilisateurs u 
JOIN utilisateur_roles ur ON u.id = ur.utilisateur_id 
JOIN roles r ON ur.role_id = r.id;
```