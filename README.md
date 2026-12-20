# SonarQubePipeLine-ElBaghdadiAhmedAbderrahman — TP Jenkins : Intégration SonarQube

**Étudiants :** EL BAGHDADI Ahmed Abderrahman, AMMARI Soufiane, AMAZIANE Adam
**Encadrant :** M. Kouissi Mohamed
**Module :** DevOps – Intégration continue

## 1. Objectif

Mettre en place une analyse de sécurité statique (**SAST**) avec **SonarQube**, lancé dans **Docker**, et l'intégrer dans un pipeline **Jenkins**. Le projet analysé contient des vulnérabilités **volontaires** (injection SQL, XSS, mauvaises pratiques) que SonarQube doit détecter.

## 2. Architecture

```
GitHub ──► Jenkins ──► Build ─► Tests ─► Analyse SonarQube ─► Quality Gate ─► Package
                                              │                    ▲
                                              ▼                    │ webhook
                                   SonarQube (conteneur Docker, port 9000)
```

## 3. Vulnérabilités volontaires du projet

- `UserRepository.java` : **injection SQL** (requêtes construites par concaténation avec `Statement`) et **identifiants de base de données en dur**.
- `CommentServlet.java` : **XSS réfléchi** (paramètres de la requête écrits dans la page HTML sans échappement).
- `SecurityUtils.java` : **MD5** pour les mots de passe, **`Random`** pour un jeton, **clé secrète en dur**, **bloc `catch` vide**, comparaison de chaînes avec `==`.
- `Calculatrice.java` : partie saine, couverte par 4 tests JUnit.

## 4. Lancer SonarQube avec Docker

```bash
docker run -d --name sonarqube -p 9000:9000 sonarqube:community
```

Puis ouvrir http://localhost:9000 (premier accès : `admin` / `admin`, mot de passe à changer), et générer un token dans **My Account > Security**.

## 5. Configuration de Jenkins

1. Plugin **SonarQube Scanner** installé.
2. Credential *Secret text* `sonar-token` contenant le token SonarQube.
3. **Administrer Jenkins > System > SonarQube servers** : nom `SonarQube`, URL `http://localhost:9000`, token `sonar-token`.
4. Dans SonarQube, **Administration > Configuration > Webhooks** : `http://host.docker.internal:8080/sonarqube-webhook/` (le conteneur prévient Jenkins de la fin de l'analyse).
5. Job **Pipeline** : *Pipeline script from SCM*, ce dépôt, `Jenkinsfile`.

## 6. Le pipeline (`Jenkinsfile`)

| Étape | Action |
|---|---|
| Build | `mvn clean compile` |
| Tests unitaires | `mvn test` + rapport JUnit |
| Analyse SonarQube | `withSonarQubeEnv('SonarQube')` + `mvn sonar:sonar` |
| Quality Gate | `waitForQualityGate` : build marqué *UNSTABLE* si la Quality Gate échoue |
| Package | `mvn package` + archivage du JAR |

## 7. Captures d'exécution

### 7.1 Pipeline Jenkins (Stage View)
![Stage View](captures/01-stage-view.png)

### 7.2 Tableau de bord SonarQube du projet
![SonarQube](captures/02-sonarqube-overview.png)

### 7.3 Problèmes de sécurité détectés
![Issues](captures/03-sonarqube-issues.png)

### 7.4 Security Hotspots
![Hotspots](captures/04-sonarqube-hotspots.png)

### 7.5 Sortie console Jenkins (analyse + Quality Gate)
![Console](captures/05-console.png)

## 8. Rapport

Voir [RAPPORT.md](RAPPORT.md).
