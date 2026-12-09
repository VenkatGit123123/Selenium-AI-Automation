pipeline {
  agent any

  parameters {
    choice(name: 'BROWSER', choices: ['chrome', 'firefox', 'edge', 'safari'], description: 'Browser installed on this Jenkins agent')
    choice(name: 'TEST_ENV', choices: ['qa', 'dev', 'uat', 'prod'], description: 'Target application environment')
  }

  environment {
    SELECTED_BROWSER = "${params.BROWSER ?: 'chrome'}"
    SELECTED_ENV = "${params.TEST_ENV ?: 'qa'}"
  }

  options {
    timestamps()
    disableConcurrentBuilds()
    skipDefaultCheckout(true)
    timeout(time: 30, unit: 'MINUTES')
  }

  stages {
    stage('Checkout') {
      steps { checkout scm }
    }

    stage('Test') {
      steps {
        sh '''
          set -eu
          export JAVA_HOME="${JAVA_HOME:-$(/usr/libexec/java_home -v 25)}"
          export PATH="$JAVA_HOME/bin:$HOME/.maven/maven-3.9.15/bin:$PATH"
          case "$SELECTED_ENV" in
            dev) PROFILE_PREFIX=DEV; PROFILE_BASE_URL="${DEV_BASE_URL:-}"; PROFILE_USERNAME="${DEV_USERNAME:-}"; PROFILE_PASSWORD="${DEV_PASSWORD:-}" ;;
            qa) PROFILE_PREFIX=QA; PROFILE_BASE_URL="${QA_BASE_URL:-}"; PROFILE_USERNAME="${QA_USERNAME:-}"; PROFILE_PASSWORD="${QA_PASSWORD:-}" ;;
            uat) PROFILE_PREFIX=UAT; PROFILE_BASE_URL="${UAT_BASE_URL:-}"; PROFILE_USERNAME="${UAT_USERNAME:-}"; PROFILE_PASSWORD="${UAT_PASSWORD:-}" ;;
            prod) PROFILE_PREFIX=PROD; PROFILE_BASE_URL="${PROD_BASE_URL:-}"; PROFILE_USERNAME="${PROD_USERNAME:-}"; PROFILE_PASSWORD="${PROD_PASSWORD:-}" ;;
            *) echo "Unsupported TEST_ENV: $SELECTED_ENV" >&2; exit 2 ;;
          esac
          if [ -z "$PROFILE_BASE_URL" ] || [ -z "$PROFILE_USERNAME" ] || [ -z "$PROFILE_PASSWORD" ]; then
            echo "Configure ${PROFILE_PREFIX}_BASE_URL, ${PROFILE_PREFIX}_USERNAME, and ${PROFILE_PREFIX}_PASSWORD in Jenkins credentials/environment." >&2
            exit 2
          fi
          java -version
          mvn -version
          mvn -B -ntp clean test "-Dbrowser=$SELECTED_BROWSER" "-Dtest.environment=$SELECTED_ENV"
        '''
      }
    }
  }

  post {
    always {
      script {
        if (fileExists('target/allure-results')) {
          sh '''
            set -eu
            export JAVA_HOME="${JAVA_HOME:-$(/usr/libexec/java_home -v 25)}"
            export PATH="$JAVA_HOME/bin:$HOME/.maven/maven-3.9.15/bin:$PATH"
            mvn -B -ntp allure:report "-Dtest.environment=$SELECTED_ENV"
          '''
        }
      }
      junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
      archiveArtifacts allowEmptyArchive: true, artifacts: 'target/surefire-reports/**,target/allure-results/**,target/site/allure-maven-plugin/**,logs/**'
    }
  }
}
