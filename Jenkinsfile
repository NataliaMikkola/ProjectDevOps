// CI/CD pipeline for the Hotel Kuusi hotel booking app.
// Stages: get the code -> build -> test -> package -> Docker image -> push to Docker Hub -> deploy with Docker Compose.
// Works on Jenkins for Windows (bat) and Linux/macOS (sh).

// Runs a command with sh on Linux/macOS and with bat on Windows
def run(String command) {
    if (isUnix()) {
        sh command
    } else {
        bat command
    }
}

pipeline {
    agent any                                   // run on any available Jenkins agent

    tools {
        maven 'Maven3'                          // Maven installation named "Maven3" in Manage Jenkins > Tools
    }

    environment {
        IMAGE_NAME = 'natalimikkol/hotel-booking'   // Docker Hub repository for the image
        IMAGE_TAG  = "${env.BUILD_NUMBER}"          // every build gets its own tag: 1, 2, 3...
        APP_PORT   = '8090'                         // Jenkins itself uses 8080, so the deployed app uses 8090
    }

    triggers {
        pollSCM('H/5 * * * *')                  // check Git for new commits about every 5 minutes
    }

    options {
        timestamps()                            // show the time on every log line
        buildDiscarder(logRotator(numToKeepStr: '10'))   // keep only the last 10 builds
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm                    // download the code from the Git repository
            }
        }

        stage('Build') {
            steps {
                run 'mvn -B clean compile'      // compile the Java code
            }
        }

        stage('Test') {
            steps {
                run 'mvn -B test'               // run the JUnit tests
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'   // show test results in Jenkins
                }
            }
        }

        stage('Package') {
            steps {
                run 'mvn -B package -DskipTests'            // build the runnable jar
                archiveArtifacts artifacts: 'target/*.jar', fingerprint: true   // save the jar with the build
            }
        }

        stage('Docker build') {
            steps {
                run "docker build -t ${IMAGE_NAME}:${IMAGE_TAG} -t ${IMAGE_NAME}:latest ."   // build image with two tags
            }
        }

        stage('Docker push') {
            steps {
                // Docker Hub username and access token saved in Jenkins as credentials "dockerhub-credentials"
                withCredentials([usernamePassword(credentialsId: 'dockerhub-credentials',
                                                  usernameVariable: 'DOCKER_USER',
                                                  passwordVariable: 'DOCKER_PASS')]) {
                    script {
                        if (isUnix()) {
                            sh 'echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin'
                        } else {
                            bat 'echo %DOCKER_PASS%| docker login -u %DOCKER_USER% --password-stdin'
                        }
                    }
                    run "docker push ${IMAGE_NAME}:${IMAGE_TAG}"    // upload the numbered version
                    run "docker push ${IMAGE_NAME}:latest"          // upload the newest version
                }
            }
        }

        stage('Deploy') {
            steps {
                // start the app, PostgreSQL and Adminer with the image built above
                run 'docker compose -p hotel-booking-jenkins up -d --no-build'
                echo "App deployed: http://localhost:${APP_PORT}"
            }
        }
    }

    post {
        always {
            script {
                run 'docker logout'             // remove the Docker Hub login from the Jenkins machine
            }
        }
        success {
            echo "Pipeline finished: ${IMAGE_NAME}:${IMAGE_TAG} built, tested, pushed and deployed."
        }
        failure {
            echo 'Pipeline failed. Open the stage marked red to see the error.'
        }
    }
}
