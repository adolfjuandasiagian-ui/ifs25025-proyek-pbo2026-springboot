pipeline {
    agent any

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build & Test') {
            steps {
                sh '''
                    set -eu
                    chmod +x mvnw
                    if [ -n "${MAVEN_LOCAL_REPO:-}" ]; then
                        ./mvnw -B -Dmaven.repo.local="$MAVEN_LOCAL_REPO" clean verify -Pproduction
                    else
                        ./mvnw -B clean verify -Pproduction
                    fi
                '''
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                    archiveArtifacts allowEmptyArchive: true,
                        artifacts: 'target/site/jacoco/jacoco.xml,target/site/jacoco/index.html'
                }
            }
        }

        stage('Trivy') {
            steps {
                sh 'trivy fs --scanners vuln --severity HIGH,CRITICAL --exit-code 1 .'
            }
        }

        stage('SonarQube Analysis') {
            steps {
                script {
                    def scannerHome = tool 'SonarScanner'
                    withEnv(["PATH+SONAR=${scannerHome}/bin"]) {
                        withSonarQubeEnv('SonarQube') {
                            sh 'sonar-scanner'
                        }
                    }
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Package') {
            steps {
                sh '''
                    set -eu
                    set -- target/cek-dulu-*.jar
                    [ -f "$1" ]
                    cp "$1" app.jar
                    zip -j latest-app.zip app.jar
                '''
            }
        }

        stage('Publish') {
            steps {
                archiveArtifacts artifacts: 'latest-app.zip,app.jar',
                    fingerprint: true
                sh '''
                    set -eu
                    test -n "${ARTIFACT_URL:-}" || {
                        echo "ARTIFACT_URL belum dikonfigurasi di Jenkins."
                        exit 1
                    }
                '''
            }
        }

        stage('Deploy') {
            options {
                timeout(time: 15, unit: 'MINUTES')
            }
            steps {
                withCredentials([
                    string(credentialsId: 'delcom-deploy-token', variable: 'DEPLOY_TOKEN')
                ]) {
                    sh '''
                        set -eu
                        curl_auth() {
                            printf 'header = "Authorization: Bearer %s"\\n' "$DEPLOY_TOKEN" |
                                curl --config - --connect-timeout 10 --max-time 30 \
                                    --fail-with-body --silent --show-error "$@"
                        }

                        test -n "${URL_REDEPLOY:-}" || {
                            echo "URL_REDEPLOY belum dikonfigurasi di Jenkins."
                            exit 1
                        }
                        test -n "${URL_PROGRESS:-}" || {
                            echo "URL_PROGRESS belum dikonfigurasi di Jenkins."
                            exit 1
                        }
                        test -n "${WEBSITE_ID:-}" || {
                            echo "WEBSITE_ID belum dikonfigurasi di Jenkins."
                            exit 1
                        }

                        curl_auth --request POST \
                            --data-urlencode "website_id=${WEBSITE_ID}" \
                            --data-urlencode "artifact_url=${ARTIFACT_URL}" \
                            "${URL_REDEPLOY}"

                        attempt=0
                        while [ "$attempt" -lt 40 ]; do
                            attempt=$((attempt + 1))
                            progress=$(curl_auth \
                                --get --data-urlencode "website_id=${WEBSITE_ID}" \
                                "${URL_PROGRESS}")
                            state=$(printf '%s' "$progress" | tr '[:lower:]' '[:upper:]')
                            case "$state" in
                                *SUCCESS*|*SUCCEEDED*|*COMPLETED*|*DEPLOYED*)
                                    echo "Deployment selesai."
                                    exit 0
                                    ;;
                                *FAILED*|*ERROR*)
                                    echo "Deployment gagal: $progress"
                                    exit 1
                                    ;;
                            esac
                            sleep 15
                        done
                        echo "Deployment belum selesai setelah 10 menit."
                        exit 1
                    '''
                }
            }
        }
    }
}
