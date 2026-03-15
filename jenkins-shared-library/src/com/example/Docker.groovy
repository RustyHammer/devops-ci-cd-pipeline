#!/usr/bin/env groovy
package com.example

// Classe reutilisable pour les operations Docker dans les pipelines Jenkins
// Encapsule build, login et push pour eviter la duplication entre pipelines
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
        // Les credentials sont stockes dans Jenkins Credentials Store
        // Jamais en dur dans le code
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
