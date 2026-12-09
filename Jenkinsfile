pipeline {
  agent any

  parameters {
    choice(name: 'BROWSER', choices: ['chrome', 'firefox', 'edge', 'safari'], description: 'Browser installed on this Jenkins agent')
    choice(name: 'TEST_ENV', choices: ['local', 'dev', 'qa', 'uat', 'prod'], description: 'Target application environment')
  }

  environment {
    SELECTED_BROWSER = "${params.BROWSER ?: 'chrome'}"
    SELECTED_ENV = "${params.TEST_ENV ?: 'local'}"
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
          mvn -B -ntp clean
          case "$SELECTED_ENV" in
            local) ;;
            dev|qa|uat|prod) ;;
            *) echo "Unsupported TEST_ENV: $SELECTED_ENV" >&2; exit 2 ;;
          esac
          java -version
          mvn -version
          mvn -B -ntp test "-Dbrowser=$SELECTED_BROWSER" "-Dtest.environment=$SELECTED_ENV"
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
