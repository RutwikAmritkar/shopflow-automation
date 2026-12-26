pipeline {
    agent any

    parameters {
        choice(name: 'TEST_LAYER', choices: ['HYBRID', 'UI', 'API', 'ALL'], description: 'Target test layer')
        choice(name: 'TEST_SUITE', choices: ['SMOKE', 'REGRESSION', 'E2E'], description: 'Suite scope')
        choice(name: 'BROWSER', choices: ['chrome', 'firefox', 'edge'], description: 'Target browser')
        choice(name: 'EXECUTION_MODE', choices: ['local', 'grid'], description: 'Local WebDriver or Docker Selenium Grid')
        booleanParam(name: 'HEADLESS', defaultValue: true, description: 'Run browser in headless mode')
        string(name: 'THREAD_COUNT', defaultValue: '2', description: 'Parallel worker threads (1-2)')
        booleanParam(name: 'RUN_SECURITY_SCAN', defaultValue: false, description: 'Run OWASP Dependency-Check')
        booleanParam(name: 'RUN_SONAR_ANALYSIS', defaultValue: false, description: 'Run SonarQube analysis')
    }

    environment {
        JAVA_HOME = tool name: 'JDK-21', type: 'jdk'
        MAVEN_HOME = tool name: 'Maven-3.9', type: 'Maven'
        PATH = "${MAVEN_HOME}/bin:${JAVA_HOME}/bin:${PATH}"
        COMPOSE_PROJECT_NAME = "shopflow_${env.BUILD_NUMBER}"
    }

    options {
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
        timeout(time: 30, unit: 'MINUTES')
        timestamps()
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Environment & Parameter Validation') {
            steps {
                script {
                    if (!(params.THREAD_COUNT ==~ /^[1-2]$/)) {
                        error("THREAD_COUNT must be 1 or 2 to protect the shared target application, got: ${params.THREAD_COUNT}")
                    }
                    if (params.TEST_LAYER == 'API' && params.EXECUTION_MODE == 'grid') {
                        error('Invalid combination: API-only execution must not use Selenium Grid.')
                    }
                }
                sh 'java -version && chmod +x mvnw && ./mvnw -B -version'
            }
        }

        stage('Compile & Framework Unit Tests') {
            steps {
                sh './mvnw -B test-compile test -Dtest="ConfigReaderTest,SensitiveDataMaskerTest,ScreenshotUtilTest,ModelsTest,TestDataFactoryTest,ApiFrameworkUnitTest,HybridLifecycleUnitTest,DriverAndGridUnitTest"'
            }
        }

        stage('Static Code Analysis') {
            steps {
                sh './mvnw -B checkstyle:check pmd:check pmd:cpd-check spotbugs:check'
            }
        }

        stage('Dependency Security Scan') {
            when {
                expression { params.RUN_SECURITY_SCAN == true }
            }
            steps {
                sh './mvnw -B dependency-check:check'
            }
        }

        stage('SonarQube Analysis') {
            when {
                expression { params.RUN_SONAR_ANALYSIS == true }
            }
            steps {
                withSonarQubeEnv('SonarQube') {
                    sh './mvnw -B sonar:sonar'
                }
            }
        }

        stage('Start Selenium Grid') {
            when {
                expression { params.EXECUTION_MODE == 'grid' && params.TEST_LAYER != 'API' }
            }
            steps {
                sh 'chmod +x scripts/grid-start.sh scripts/grid-stop.sh && ./scripts/grid-start.sh 60'
            }
        }

        stage('Automated Test Execution') {
            steps {
                script {
                    def suiteTag = "@${params.TEST_SUITE.toLowerCase()}"
                    def gridProp = (params.EXECUTION_MODE == 'grid' && params.TEST_LAYER != 'API')
                            ? '-Dexecution.mode=grid -Dgrid.url=http://localhost:4444'
                            : '-Dexecution.mode=local'

                    if (params.TEST_LAYER == 'API' || params.TEST_LAYER == 'ALL') {
                        sh "./mvnw -B test -Papi -Dapi.groups=${params.TEST_SUITE.toLowerCase()} -Dparallel.threads=${params.THREAD_COUNT}"
                    }
                    if (params.TEST_LAYER != 'API') {
                        def layerProfile = params.TEST_LAYER == 'ALL' ? '' : "-P${params.TEST_LAYER.toLowerCase()}"
                        def tagFilter = params.TEST_LAYER == 'ALL'
                                ? suiteTag
                                : "@${params.TEST_LAYER.toLowerCase()} and ${suiteTag}"
                        sh """
                            ./mvnw -B verify -Pci ${layerProfile} \
                                -Dbrowser=${params.BROWSER} \
                                -Dheadless=${params.HEADLESS} \
                                -Dparallel.threads=${params.THREAD_COUNT} \
                                -Dcucumber.filter.tags="${tagFilter}" \
                                ${gridProp}
                        """
                    }
                }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                    publishHTML(target: [
                        allowMissing: true,
                        alwaysLinkToLastBuild: true,
                        keepAll: true,
                        reportDir: 'target/cucumber-html-reports',
                        reportFiles: 'overview-features.html',
                        reportName: 'Cucumber HTML Report'
                    ])
                }
            }
        }
    }

    post {
        always {
            script {
                if (params.EXECUTION_MODE == 'grid' && params.TEST_LAYER != 'API') {
                    sh './scripts/grid-stop.sh || true'
                }
                def summary = """{
  "buildNumber": "${env.BUILD_NUMBER}",
  "branch": "${env.GIT_BRANCH ?: 'unknown'}",
  "commit": "${env.GIT_COMMIT ?: 'unknown'}",
  "layer": "${params.TEST_LAYER}",
  "suite": "${params.TEST_SUITE}",
  "browser": "${params.BROWSER}",
  "executionMode": "${params.EXECUTION_MODE}",
  "result": "${currentBuild.currentResult}"
}"""
                writeFile file: 'target/ci-build-summary.json', text: summary
            }
            archiveArtifacts artifacts: 'target/extent-report*.html,target/cucumber.json,target/logs/**,target/screenshots/**,target/cucumber-html-reports/**,target/spotbugsXml.xml,target/pmd.xml,target/dependency-check-report.*,target/ci-build-summary.json', allowEmptyArchive: true
        }
    }
}
