pipeline {
  agent any

  parameters {
    choice(name: 'BROWSER', choices: ['chrome', 'firefox', 'edge', 'safari'], description: 'Browser installed on this Jenkins agent')
  }

  environment {
    SELECTED_BROWSER = "${params.BROWSER ?: 'chrome'}"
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
          java -version
          mvn -version
          mvn -B -ntp clean test "-Dbrowser=$SELECTED_BROWSER"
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
            mvn -B -ntp allure:report
          '''
        }
      }
      junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
      archiveArtifacts allowEmptyArchive: true, artifacts: 'target/surefire-reports/**,target/allure-results/**,target/site/allure-maven-plugin/**,logs/**'
    }
  }
}
