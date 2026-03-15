#!/usr/bin/env groovy
package com.example

// Reusable class for Docker operations in Jenkins pipelines
// Encapsulates build, login and push to avoid duplication across pipelines
class Docker implements Serializable {

    def script

    Docker(script) {
        this.script = script
    }

    def buildDockerImage(String imageName) {
        script.echo "Building Docker image: ${imageName}"
        script.sh "docker build -t ${imageName} ."
    }

    def dockerLogin() {
        // Credentials are stored in the Jenkins Credentials Store
        // Never hardcoded in the code
        script.withCredentials([script.usernamePassword(
            credentialsId: 'docker-hub-repo',
            passwordVariable: 'PASS',
            usernameVariable: 'USER'
        )]) {
            script.sh "echo '${script.PASS}' | docker login -u '${script.USER}' --password-stdin"
        }
    }

    def dockerPush(String imageName) {
        script.echo "Pushing image: ${imageName}"
        script.sh "docker push ${imageName}"
    }
}
