#!/usr/bin/env groovy

// Charge la shared library depuis le repo Git
// En production, utiliser un tag ou une branche specifique au lieu de 'master'
library identifier: 'jenkins-shared-library@master', retriever: modernSCM(
    [$class: 'GitSCMSource',
     remote: "${SHARED_LIB_REPO}",
     credentialsId: 'git-credentials'
    ]
)

pipeline {
    agent any

    tools {
        maven 'Maven'
    }

    environment {
        // Nom de l'image Docker (sans tag, le tag est genere dynamiquement)
        DOCKER_IMAGE = 'rustyhammer/java-app'
    }

    stages {
        // Stage 1 : Incrementer automatiquement la version patch
        // Ex: 1.0.2 -> 1.0.3
        // Utilise les plugins Maven build-helper et versions
        stage('Increment Version') {
            steps {
                script {
                    echo 'Incrementing application version...'
                    sh 'mvn build-helper:parse-version versions:set \
                        -DnewVersion=\\\${parsedVersion.majorVersion}.\\\${parsedVersion.minorVersion}.\\\${parsedVersion.nextIncrementalVersion} \
                        versions:commit'

                    // Lire la nouvelle version depuis le pom.xml
                    def matcher = readFile('pom.xml') =~ '<version>(.+)</version>'
                    def version = matcher[0][1]
                    // Tag de l'image = version + numero de build Jenkins (unique)
                    env.IMAGE_NAME = "${DOCKER_IMAGE}:${version}-${BUILD_NUMBER}"
                }
            }
        }

        // Stage 2 : Compiler l'application et creer le JAR
        stage('Build JAR') {
            steps {
                script {
                    echo 'Building the application JAR...'
                    // Utilise la fonction de la shared library
                    buildJar()
                }
            }
        }

        // Stage 3 : Construire l'image Docker et la pousser vers le registry
        stage('Build & Push Docker Image') {
            steps {
                script {
                    echo "Building Docker image: ${env.IMAGE_NAME}"
                    buildImage(env.IMAGE_NAME)
                    dockerLogin()
                    dockerPush(env.IMAGE_NAME)
                }
            }
        }

        // Stage 4 : Deployer sur l'instance EC2 via SSH
        // scp copie les fichiers, ssh execute le script de deploiement
        stage('Deploy to EC2') {
            steps {
                script {
                    echo 'Deploying to EC2 instance...'

                    def shellCmd = "bash ./deploy.sh ${env.IMAGE_NAME}"
                    def ec2Instance = "ec2-user@${EC2_HOST}"

                    sshagent(['ec2-server-key']) {
                        sh "scp deploy.sh ${ec2Instance}:/home/ec2-user"
                        sh "scp docker-compose.yaml ${ec2Instance}:/home/ec2-user"
                        sh "ssh -o StrictHostKeyChecking=no ${ec2Instance} ${shellCmd}"
                    }
                }
            }
        }

        // Stage 5 : Commiter le bump de version dans le repo
        // Pour que le prochain build parte de la bonne version
        stage('Commit Version Update') {
            steps {
                script {
                    withCredentials([usernamePassword(
                        credentialsId: 'git-credentials',
                        passwordVariable: 'PASS',
                        usernameVariable: 'USER'
                    )]) {
                        sh 'git remote set-url origin https://$USER:$PASS@github.com/RustyHammer/devops-ci-cd-pipeline.git'
                        sh 'git add .'
                        sh 'git commit -m "ci: version bump"'
                        sh 'git push origin HEAD:main'
                    }
                }
            }
        }
    }

    post {
        success {
            echo 'Pipeline completed successfully!'
        }
        failure {
            echo 'Pipeline failed - check the logs above for details.'
        }
    }
}
