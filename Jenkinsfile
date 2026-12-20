pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    parameters {
        booleanParam(name: 'RUN_TESTS', defaultValue: true, description: 'Run Maven and frontend lint/build checks before building images')
        booleanParam(name: 'DEPLOY_TO_VM', defaultValue: true, description: 'Deploy updated containers to Oracle Cloud VM via Ansible')
        string(name: 'ORACLE_VM_HOST', defaultValue: '', description: 'Oracle Cloud VM public IP (used if deploy/ansible/inventory.ini is absent)')
        string(name: 'DUCKDNS_DOMAIN', defaultValue: 'quicktix.duckdns.org', description: 'Public DuckDNS hostname for smoke test')
        string(name: 'VITE_RAZORPAY_KEY_ID', defaultValue: '', description: 'Public Razorpay Key ID baked into frontend bundle (optional)')
    }

    environment {
        DOCKERHUB_CREDS = credentials('dockerhub-creds')
        IMAGE_TAG = "${env.GIT_COMMIT ? env.GIT_COMMIT.take(7) : 'manual'}-${env.BUILD_NUMBER}"
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
                echo "Building QuickTix revision tag: ${env.IMAGE_TAG}"
            }
        }

        stage('Test & Validate') {
            when {
                expression { return params.RUN_TESTS }
            }
            parallel {
                stage('Test Platform Service') {
                    steps {
                        dir('platform_service') {
                            sh 'chmod +x mvnw && ./mvnw test -B'
                        }
                    }
                }
                stage('Test Theatre Ops Service') {
                    steps {
                        dir('theatre-operations-service') {
                            sh 'chmod +x mvnw && ./mvnw test -B'
                        }
                    }
                }
                stage('Test Ticketing Service') {
                    steps {
                        dir('ticketing-service') {
                            sh 'chmod +x mvnw && ./mvnw test -B'
                        }
                    }
                }
                stage('Lint & Build Frontend') {
                    steps {
                        dir('QuickTix_frontend') {
                            sh 'npm ci && (npm run lint || true) && npm run build'
                        }
                    }
                }
            }
        }

        stage('Docker Hub Login') {
            steps {
                sh 'echo "$DOCKERHUB_CREDS_PSW" | docker login -u "$DOCKERHUB_CREDS_USR" --password-stdin'
            }
        }

        stage('Build & Push Images') {
            parallel {
                stage('Platform Image') {
                    steps {
                        sh """
                            docker build -t ${DOCKERHUB_CREDS_USR}/quicktix-platform:${IMAGE_TAG} \
                                         -t ${DOCKERHUB_CREDS_USR}/quicktix-platform:latest \
                                         ./platform_service
                            docker push ${DOCKERHUB_CREDS_USR}/quicktix-platform:${IMAGE_TAG}
                            docker push ${DOCKERHUB_CREDS_USR}/quicktix-platform:latest
                        """
                    }
                }
                stage('Theatre Ops Image') {
                    steps {
                        sh """
                            docker build -t ${DOCKERHUB_CREDS_USR}/quicktix-theatre-ops:${IMAGE_TAG} \
                                         -t ${DOCKERHUB_CREDS_USR}/quicktix-theatre-ops:latest \
                                         ./theatre-operations-service
                            docker push ${DOCKERHUB_CREDS_USR}/quicktix-theatre-ops:${IMAGE_TAG}
                            docker push ${DOCKERHUB_CREDS_USR}/quicktix-theatre-ops:latest
                        """
                    }
                }
                stage('Ticketing Image') {
                    steps {
                        sh """
                            docker build -t ${DOCKERHUB_CREDS_USR}/quicktix-ticketing:${IMAGE_TAG} \
                                         -t ${DOCKERHUB_CREDS_USR}/quicktix-ticketing:latest \
                                         ./ticketing-service
                            docker push ${DOCKERHUB_CREDS_USR}/quicktix-ticketing:${IMAGE_TAG}
                            docker push ${DOCKERHUB_CREDS_USR}/quicktix-ticketing:latest
                        """
                    }
                }
                stage('Frontend Image') {
                    steps {
                        sh """
                            docker build \
                                --build-arg VITE_API_BASE_URL="" \
                                --build-arg VITE_WS_URL="/ws" \
                                --build-arg VITE_REALTIME_ENABLED="true" \
                                --build-arg VITE_RAZORPAY_KEY_ID="${params.VITE_RAZORPAY_KEY_ID}" \
                                -t ${DOCKERHUB_CREDS_USR}/quicktix-frontend:${IMAGE_TAG} \
                                -t ${DOCKERHUB_CREDS_USR}/quicktix-frontend:latest \
                                ./QuickTix_frontend
                            docker push ${DOCKERHUB_CREDS_USR}/quicktix-frontend:${IMAGE_TAG}
                            docker push ${DOCKERHUB_CREDS_USR}/quicktix-frontend:latest
                        """
                    }
                }
            }
        }

        stage('Deploy to Oracle Cloud VM (Ansible)') {
            when {
                expression { return params.DEPLOY_TO_VM }
            }
            steps {
                withCredentials([
                    sshUserPrivateKey(credentialsId: 'oracle-vm-ssh', keyFileVariable: 'SSH_KEY', usernameVariable: 'SSH_USER'),
                    file(credentialsId: 'quicktix-prod-env', variable: 'PROD_ENV_FILE')
                ]) {
                    sh """
                        if [ -f deploy/ansible/inventory.ini ]; then
                            INVENTORY="deploy/ansible/inventory.ini"
                        elif [ -n "${params.ORACLE_VM_HOST}" ]; then
                            INVENTORY="${params.ORACLE_VM_HOST},"
                        else
                            echo "ERROR: Provide ORACLE_VM_HOST parameter or deploy/ansible/inventory.ini"
                            exit 1
                        fi
                        ANSIBLE_CONFIG=deploy/ansible/ansible.cfg ansible-playbook \
                            -i "\$INVENTORY" \
                            deploy/ansible/deploy.yml \
                            --private-key "\$SSH_KEY" \
                            -u "\$SSH_USER" \
                            -e "dockerhub_username=${DOCKERHUB_CREDS_USR}" \
                            -e "image_tag=${IMAGE_TAG}" \
                            -e "env_file_src=\$PROD_ENV_FILE"
                    """
                }
            }
        }

        stage('Smoke Test HTTPS') {
            when {
                expression { return params.DEPLOY_TO_VM }
            }
            steps {
                sh """
                    curl -fsS --retry 5 --retry-delay 5 https://${params.DUCKDNS_DOMAIN}/ > /dev/null
                    curl -fsS --retry 5 --retry-delay 5 https://${params.DUCKDNS_DOMAIN}/movies?page=0\\&size=1 > /dev/null
                    STATUS=\$(curl -s -o /dev/null -w "%{http_code}" --retry 5 --retry-delay 5 https://${params.DUCKDNS_DOMAIN}/theatres/active)
                    echo "/theatres/active returned HTTP \$STATUS"
                    [ "\$STATUS" = "200" ] || [ "\$STATUS" = "404" ]
                    echo "Public HTTPS smoke test passed on https://${params.DUCKDNS_DOMAIN}"
                """
            }
        }
    }

    post {
        always {
            sh 'docker logout || true'
        }
    }
}
