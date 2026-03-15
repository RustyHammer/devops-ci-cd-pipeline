#!/usr/bin/env groovy

import com.example.Docker

// Wrapper pour le login Docker Hub
// Usage dans Jenkinsfile : dockerLogin()
def call() {
    return new Docker(this).dockerLogin()
}
