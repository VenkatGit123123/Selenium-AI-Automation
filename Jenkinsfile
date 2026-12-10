
pipeline {
    agent any

    parameters {
        choice(
            name: 'BROWSER',
            choices: ['chrome'],
            description: 'Browser supported by the Docker image'
        )

        choice(
            name: 'TEST_ENV',
            choices: ['local', 'dev', 'qa', 'uat', 'prod'],
            description: 'Target application environment'
        )
    }

    environment {
        DOCKER_IMAGE = 'selenium-test-automation'
        DOCKER_CONTAINER = "selenium-test-automation-${BUILD_NUMBER}"
        REPORT_DIR = "${WORKSPACE}/reports/build-${BUILD_NUMBER}"

        SELECTED_BROWSER = "${params.BROWSER ?: 'chrome'}"
        SELECTED_ENV = "${params.TEST_ENV ?: 'local'}"

        PATH = "/usr/local/bin:/opt/homebrew/bin:${env.PATH}"
    }

    options {
        timestamps()
        disableConcurrentBuilds()
        skipDefaultCheckout(true)
        timeout(time: 30, unit: 'MINUTES')
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Verify Docker') {
            steps {
                sh '''
                    docker --version
                    docker info
                '''
            }
        }

        stage('Validate Parameters') {
            steps {
                sh '''
                    set -eu

                    case "$SELECTED_ENV" in
                        local|dev|qa|uat|prod) ;;
                        *)
                            echo "Unsupported TEST_ENV: $SELECTED_ENV"
                            exit 2
                            ;;
                    esac

                    if [ "$SELECTED_BROWSER" != "chrome" ]; then
                        echo "Only Chrome is currently supported in Docker"
                        exit 2
                    fi
                '''
            }
        }

        stage('Prepare Reports Directory') {
            steps {
                sh '''
                    mkdir -p "$REPORT_DIR/target"
                    mkdir -p "$REPORT_DIR/logs"
                '''
            }
        }

        stage('Build Docker Image') {
            steps {
                sh '''
                    docker build \
                        -t "$DOCKER_IMAGE:$BUILD_NUMBER" \
                        -t "$DOCKER_IMAGE:latest" \
                        .
                '''
            }
        }

        stage('Run Selenium Tests') {
            steps {
                sh '''
                    docker run --rm \
                        --name "$DOCKER_CONTAINER" \
                        --shm-size=2g \
                        -v "$REPORT_DIR/target:/app/target" \
                        -v "$REPORT_DIR/logs:/app/logs" \
                        "$DOCKER_IMAGE:$BUILD_NUMBER" \
                        mvn -B -ntp test \
                        "-Dbrowser=$SELECTED_BROWSER" \
                        "-Dtest.environment=$SELECTED_ENV" \
                        -Dheadless=true
                '''
            }
        }
    }

    post {

        always {

            script {
                if (
                    fileExists(
                        "reports/build-${BUILD_NUMBER}/target/allure-results"
                    )
                ) {
                    sh '''
                        docker run --rm \
                            -v "$REPORT_DIR/target:/app/target" \
                            "$DOCKER_IMAGE:$BUILD_NUMBER" \
                            mvn -B -ntp allure:report \
                            "-Dtest.environment=$SELECTED_ENV"
                    '''
                }
            }
        }

        cleanup {

            script {
                try {
                    junit(
                        allowEmptyResults: true,
                        testResults: "reports/build-${BUILD_NUMBER}/target/surefire-reports/TEST-*.xml"
                    )
                } finally {
                    try {
                        archiveArtifacts(
                            allowEmptyArchive: true,
                            artifacts: "reports/build-${BUILD_NUMBER}/**/*"
                        )
                    } finally {
                        sh '''
                            echo "Cleaning Docker resources..."

                            docker rm -f "$DOCKER_CONTAINER" \
                                2>/dev/null || true

                            docker image rm "$DOCKER_IMAGE:$BUILD_NUMBER" \
                                2>/dev/null || true
                        '''
                    }
                }
            }
        }
    }
}
