pipeline {
    agent any

    parameters {
        choice(name: 'TEST_ENV', choices: ['INT', 'STAGE', 'PROD'], description: 'Environment; selects the URL')
        choice(name: 'BROWSER', choices: ['chrome', 'edge', 'firefox'], description: 'Browser')
        booleanParam(name: 'HEADLESS', defaultValue: true, description: 'Untick for headed (the agent needs a desktop session)')
        string(name: 'TAGS', defaultValue: '@smoke', description: 'Cucumber tags, e.g. @smoke or "@google and not @regression" (without the quotes)')
        string(name: 'THREADS', defaultValue: '2', description: 'Scenarios to run at once')
    }

    options {
        timeout(time: 30, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    stages {
        stage('Test') {
            steps {
                script {
                    currentBuild.displayName = "#${env.BUILD_NUMBER} ${params.TEST_ENV} ${params.TAGS}"
                    // Single-quoted on purpose: the shell reads the parameters as environment variables.
                    if (isUnix()) {
                        sh 'sh ./mvnw -B clean test "-Denv=$TEST_ENV" "-Dbrowser=$BROWSER" "-Dheadless=$HEADLESS" "-Dtags=$TAGS" "-Dthreads=$THREADS"'
                    } else {
                        bat 'call .\\mvnw.cmd -B clean test "-Denv=%TEST_ENV%" "-Dbrowser=%BROWSER%" "-Dheadless=%HEADLESS%" "-Dtags=%TAGS%" "-Dthreads=%THREADS%"'
                    }
                }
            }
        }
    }

    post {
        always {
            junit testResults: 'target/cucumber-reports/cucumber.xml', allowEmptyResults: true
            archiveArtifacts artifacts: 'target/cucumber-reports/**', allowEmptyArchive: true
            cucumber fileIncludePattern: '**/cucumber.json', jsonReportDirectory: 'target/cucumber-reports'
            allure results: [[path: 'target/allure-results']]
        }
    }
}
