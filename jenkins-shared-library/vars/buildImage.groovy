#!/usr/bin/env groovy

import com.example.Docker

// Wrapper for building a Docker image
// Usage in Jenkinsfile: buildImage('my-app:1.0')
def call(String imageName) {
    return new Docker(this).buildDockerImage(imageName)
}
