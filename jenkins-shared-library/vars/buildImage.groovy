#!/usr/bin/env groovy

import com.example.Docker

// Wrapper pour construire une image Docker
// Usage dans Jenkinsfile : buildImage('my-app:1.0')
def call(String imageName) {
    return new Docker(this).buildDockerImage(imageName)
}
