#!/usr/bin/env groovy

import com.example.Docker

// Wrapper for Docker Hub login
// Usage in Jenkinsfile: dockerLogin()
def call() {
    return new Docker(this).dockerLogin()
}
