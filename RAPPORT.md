# Rapport — TP Jenkins : Intégration SonarQube

**Étudiants :** EL BAGHDADI Ahmed Abderrahman, AMMARI Soufiane, AMAZIANE Adam
**Encadrant :** M. Kouissi Mohamed
**Date :** décembre 2026

---

## 1. Introduction

Le **SAST** (*Static Application Security Testing*) analyse le code source sans l'exécuter pour y trouver des failles de sécurité et des mauvaises pratiques. **SonarQube** est l'outil SAST open source le plus utilisé. Intégré à un pipeline Jenkins, il analyse automatiquement le code à chaque build et donne un verdict, la **Quality Gate**.

L'objectif du TP est de lancer SonarQube avec **Docker**, d'analyser un projet Java qui contient des vulnérabilités volontaires, et d'intégrer cette analyse dans un pipeline Jenkins.

## 2. Mise en œuvre

1. Lancement de SonarQube dans Docker : `docker run -d --name sonarqube -p 9000:9000 sonarqube:community` (version Community Build 26.12).
2. Première connexion (`admin`), changement du mot de passe, génération d'un **Global Analysis Token**.
3. Dans Jenkins : installation du plugin **SonarQube Scanner**, ajout du token comme credential *Secret text* `sonar-token`, déclaration du serveur `SonarQube` (`http://localhost:9000`).
4. Dans SonarQube : création d'un **webhook** vers `http://host.docker.internal:8080/sonarqube-webhook/`. Le conteneur Docker utilise `host.docker.internal` pour joindre Jenkins sur la machine hôte ; il a fallu autoriser cette adresse dans les réglages de validation des webhooks.
5. Création du job Pipeline `SonarQubePipeLine` sur ce dépôt, puis lancement du build.

## 3. Le Jenkinsfile

- **Build** et **Tests unitaires** : `mvn clean compile` puis `mvn test` (4 tests JUnit).
- **Analyse SonarQube (SAST)** : `withSonarQubeEnv('SonarQube')` injecte l'URL et le token, puis `mvn sonar:sonar` envoie l'analyse.
- **Quality Gate** : `waitForQualityGate` attend le verdict envoyé par le webhook ; si elle échoue, le build est marqué *UNSTABLE*.
- **Package** : création et archivage du JAR.

## 4. Résultats

Le build n°1 s'est terminé avec succès en 55 secondes environ ; l'analyse SonarQube a pris 29 secondes.

**Vue d'ensemble (144 lignes de code) :**

| Indicateur | Résultat |
|---|---|
| Sécurité | 6 problèmes — note **D** |
| Fiabilité | 2 problèmes — note **D** |
| Maintenabilité | 2 problèmes — note **A** |
| Couverture des tests | 0,0 % (sur 45 lignes) |
| Duplication | 0,0 % |
| Quality Gate | **Passed** |

Au total, **8 problèmes** (un même problème peut toucher deux qualités) : 2 de sévérité *High*, 4 *Medium*, 4 *Low*.

**Problèmes détectés :**

| Fichier | Problème | Qualité / sévérité |
|---|---|---|
| `SecurityUtils.java` (l. 22) | Algorithme de hachage faible (MD5) | Sécurité — High |
| `SecurityUtils.java` (l. 37) | `Random` recréé à chaque appel | Fiabilité — High |
| `SecurityUtils.java` (l. 37) | Générateur pseudo-aléatoire non sûr | Sécurité — Medium |
| `UserRepository.java` (l. 29) | Requête SQL construite dynamiquement | Sécurité — Medium |
| `UserRepository.java` (l. 45) | Requête SQL construite dynamiquement | Sécurité — Medium |
| `SecurityUtils.java` (l. 43) | Chaînes comparées avec `==` au lieu de `equals()` | Fiabilité — Medium |
| `CommentServlet.java` (l. 22) | `IOException` de `getWriter()` non gérée | Sécurité — Low |
| `UserRepository.java` | Fonction de débogage (`printStackTrace`) à désactiver en production | Sécurité — Low |

## 5. Analyse critique

- **Ce qui est bien détecté :** le hachage MD5, le générateur aléatoire non sûr, la comparaison avec `==`, les requêtes SQL dynamiques et l'affichage des traces d'erreur.
- **Limite de l'édition Community :** SonarQube affiche *« Limited security analysis »* : l'édition gratuite ne fait pas l'**analyse de flux (taint analysis)** qui suit une donnée de l'utilisateur jusqu'à une requête SQL ou une page HTML. L'injection SQL n'est donc signalée que comme « requête SQL dynamique à vérifier », et le **XSS** de `CommentServlet` n'est pas détecté. Les mots de passe en dur (`DB_PASSWORD`, `SECRET_KEY`) n'ont pas non plus été signalés.
- **Pourquoi la Quality Gate passe :** la Quality Gate par défaut (*Sonar way*) ne juge que le **nouveau code**. Lors d'une première analyse, tout le code est considéré comme existant : les problèmes sont visibles dans *Overall Code*, mais ils ne bloquent pas la Gate. Ils la bloqueraient s'ils apparaissaient dans un commit suivant.
- **Security Hotspots :** dans cette version, SonarQube a abandonné les *Security Hotspots* ; ses résultats apparaissent directement comme problèmes de sécurité dans la page *Issues*.

## 6. Corrections recommandées

- Requêtes SQL : utiliser `PreparedStatement` avec des paramètres (`?`).
- XSS : échapper les données avant de les écrire dans le HTML (par exemple avec OWASP Java Encoder).
- Mots de passe : `BCrypt` ou `PBKDF2` au lieu de MD5 ; `SecureRandom` au lieu de `Random`.
- Secrets : variables d'environnement ou coffre de secrets au lieu de valeurs en dur.
- Erreurs : journaliser avec un logger au lieu de `printStackTrace`, et fermer les ressources avec `try-with-resources`.

## 7. Conclusion

L'intégration de SonarQube dans Jenkins rend l'analyse de sécurité automatique : chaque build est analysé et la Quality Gate peut bloquer la livraison d'un code dangereux. Le TP montre aussi les limites de l'outil gratuit : sans analyse de flux, les injections et le XSS doivent être confirmés par une revue de code ou par une édition plus complète de SonarQube.
