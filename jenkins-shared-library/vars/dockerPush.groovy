#!/usr/bin/env groovy

import com.example.Docker

// Wrapper pour pousser une image vers Docker Hub
// Usage dans Jenkinsfile : dockerPush('my-app:1.0')
def call(String imageName) {
    return new Docker(this).dockerPush(imageName)
}
