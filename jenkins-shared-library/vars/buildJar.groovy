#!/usr/bin/env groovy

// Wrapper pour builder le JAR Maven
// Utilisable dans n'importe quel Jenkinsfile : buildJar()
def call() {
    echo "Building application for branch ${GIT_BRANCH}"
    sh 'mvn package'
}
