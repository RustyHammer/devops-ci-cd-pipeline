#!/usr/bin/env groovy

// Wrapper for building the Maven JAR
// Usable in any Jenkinsfile: buildJar()
def call() {
    echo "Building application for branch ${GIT_BRANCH}"
    sh 'mvn package'
}
