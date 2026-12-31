
pipeline {
    agent any

    parameters {
        choice(
            name: 'BROWSER',
            choices: ['chrome', 'firefox'],
            description: 'Browser supported by the Docker image'
        )

        choice(
            name: 'TEST_ENV',
            choices: ['local', 'dev', 'qa', 'uat', 'prod'],
            description: 'Target application environment'
        )

        choice(
            name: 'TEST_SUITE',
            choices: ['all', 'login', 'cross-site'],
            description: 'TestNG suite to run'
        )
    }

    environment {
        DOCKER_IMAGE = 'selenium-test-automation'
        DOCKER_CONTAINER = "selenium-test-automation-${BUILD_NUMBER}"
        REPORT_DIR = "${WORKSPACE}/reports/build-${BUILD_NUMBER}"

        SELECTED_BROWSER = "${params.BROWSER ?: 'chrome'}"
        SELECTED_ENV = "${params.TEST_ENV ?: 'local'}"
        SELECTED_SUITE = "${params.TEST_SUITE ?: 'all'}"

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

                    case "$SELECTED_BROWSER" in
                        chrome|firefox) ;;
                        *)
                            echo "Unsupported BROWSER: $SELECTED_BROWSER (choose chrome or firefox)"
                            exit 2
                            ;;
                    esac

                    case "$SELECTED_SUITE" in
                        all|login|cross-site) ;;
                        *)
                            echo "Unsupported TEST_SUITE: $SELECTED_SUITE (choose all, login, or cross-site)"
                            exit 2
                            ;;
                    esac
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
                    SUITE_ARGS=""
                    if [ "$SELECTED_SUITE" = "login" ] || [ "$SELECTED_SUITE" = "cross-site" ]; then
                        SUITE_ARGS="-Dgroups=$SELECTED_SUITE"
                    fi

                    docker run --rm \
                        --name "$DOCKER_CONTAINER" \
                        --shm-size=2g \
                        -v "$REPORT_DIR/target:/app/target" \
                        -v "$REPORT_DIR/logs:/app/logs" \
                        "$DOCKER_IMAGE:$BUILD_NUMBER" \
                        mvn -B -ntp test \
                        "-Dbrowser=$SELECTED_BROWSER" \
                        "-Dtest.environment=$SELECTED_ENV" \
                        -Dheadless=true \
                        $SUITE_ARGS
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
                    -v "$REPORT_DIR/target:/reports" \
                    -w /reports \
                    node:24-bookworm-slim \
                    npx --yes allure@3.33.0 generate \
                    allure-results --output allure-report --clean

                test -f "$REPORT_DIR/target/allure-report/index.html"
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
