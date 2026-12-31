pipeline {
    agent {
        label "${params.OS ?: 'linux'}"
    }

    parameters {
        choice(
            name: 'OS',
            choices: ['linux', 'windows', 'macos'],
            description: 'Jenkins agent label / operating system'
        )

        choice(
            name: 'BROWSER',
            choices: ['chrome', 'firefox'],
            description: 'Browser installed on the selected Jenkins agent'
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

    options {
        timestamps()
        disableConcurrentBuilds()
        timeout(time: 30, unit: 'MINUTES')
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Verify native agent') {
            steps {
                script {
                    if (params.OS == 'windows') {
                        bat 'java -version && mvn --version && node --version && npm --version'
                    } else {
                        sh 'java -version && mvn --version && node --version && npm --version'
                    }
                }
            }
        }

        stage('Validate parameters') {
            steps {
                script {
                    if (!(params.OS in ['linux', 'windows', 'macos'])) {
                        error("Unsupported OS agent label: ${params.OS}")
                    }
                    if (!(params.BROWSER in ['chrome', 'firefox'])) {
                        error("Unsupported browser: ${params.BROWSER}")
                    }
                    if (!(params.TEST_SUITE in ['all', 'login', 'cross-site'])) {
                        error("Unsupported test suite: ${params.TEST_SUITE}")
                    }
                }
            }
        }

        stage('Run Selenium tests') {
            steps {
                script {
                    def groupArgument = params.TEST_SUITE == 'all' ? '' : "-Dgroups=${params.TEST_SUITE}"
                    def command = "mvn -B -ntp clean test -Dbrowser=${params.BROWSER} -Dtest.environment=${params.TEST_ENV} -Dheadless=true ${groupArgument}".trim()
                    if (params.OS == 'windows') {
                        bat command
                    } else {
                        sh command
                    }
                }
            }
        }
    }

    post {
        always {
            script {
                if (fileExists('target/allure-results')) {
                    def reportCommand = 'npx --yes allure@3.33.0 generate target/allure-results --output target/allure-report --clean'
                    if (params.OS == 'windows') {
                        bat reportCommand
                    } else {
                        sh reportCommand
                    }
                }
            }

            junit(
                allowEmptyResults: true,
                testResults: 'target/surefire-reports/TEST-*.xml'
            )

            archiveArtifacts(
                allowEmptyArchive: true,
                artifacts: 'target/**/*,logs/**/*'
            )
        }

        success {
            echo 'Selected Selenium tests completed on the native Jenkins agent.'
        }

        failure {
            echo 'Selenium tests failed. Check the console output and archived reports.'
        }
    }
}
