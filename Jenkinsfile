// Stage 1 pipeline: test every branch. Building and pushing images joins in the Kubernetes stage.
pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds(abortPrevious: true)
        timeout(time: 20, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    stages {
        stage('Unit tests') {
            steps {
                sh './mvnw -B -ntp clean test'
            }
        }
        stage('Integration tests') {
            steps {
                sh './mvnw -B -ntp verify -DskipUnitTests=true'
            }
        }
    }

    post {
        always {
            junit testResults: 'target/surefire-reports/TEST-*.xml, target/failsafe-reports/TEST-*.xml', allowEmptyResults: true
        }
    }
}
