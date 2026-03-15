#!/usr/bin/env groovy

import com.example.Docker

// Wrapper for pushing an image to Docker Hub
// Usage in Jenkinsfile: dockerPush('my-app:1.0')
def call(String imageName) {
    return new Docker(this).dockerPush(imageName)
}
