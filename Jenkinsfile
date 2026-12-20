// Jenkinsfile - TP Intégration SonarQube (analyse SAST)
// Prérequis Jenkins :
//   - plugin "SonarQube Scanner"
//   - serveur SonarQube déclaré sous le nom 'SonarQube' (Administrer Jenkins > System)
//     avec un credential "Secret text" 'sonar-token'
//   - SonarQube lancé dans Docker : docker run -d --name sonarqube -p 9000:9000 sonarqube:community

def runCmd(String cmd) {
    if (isUnix()) {
        sh cmd
    } else {
        bat cmd
    }
}

pipeline {
    agent any

    tools {
        maven 'Maven3'
        jdk 'JDK17'
    }

    options {
        timestamps()
        buildDiscarder(logRotator(numToKeepStr: '10'))
        timeout(time: 20, unit: 'MINUTES')
    }

    stages {
        stage('Build') {
            steps {
                echo 'Compilation du projet...'
                runCmd 'mvn -B clean compile'
            }
        }

        stage('Tests unitaires') {
            steps {
                runCmd 'mvn -B test'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Analyse SonarQube (SAST)') {
            steps {
                // Injecte l'URL du serveur et le token définis dans Jenkins
                withSonarQubeEnv('SonarQube') {
                    runCmd 'mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:sonar'
                }
            }
        }

        stage('Quality Gate') {
            steps {
                // Attend le verdict de SonarQube (webhook vers Jenkins)
                timeout(time: 5, unit: 'MINUTES') {
                    script {
                        def qg = waitForQualityGate abortPipeline: false
                        echo "Quality Gate SonarQube : ${qg.status}"
                        if (qg.status != 'OK') {
                            unstable("Quality Gate en échec (${qg.status}) : vulnérabilités à corriger")
                        }
                    }
                }
            }
        }

        stage('Package') {
            steps {
                runCmd 'mvn -B package -DskipTests'
            }
            post {
                success {
                    archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
                }
            }
        }
    }

    post {
        success  { echo 'Pipeline terminé : code analysé, Quality Gate OK.' }
        unstable { echo 'Pipeline terminé : analyse faite, mais la Quality Gate signale des problèmes.' }
        failure  { echo 'Le pipeline a échoué. Consultez les logs.' }
    }
}
