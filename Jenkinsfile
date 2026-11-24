pipeline {
    agent any

    environment {
        SERVER = 'deploy@192.168.1.115'
        APP_DIR = '/home/deploy'
    }

    stages {
        stage('Setup') {
            steps {
                cleanWs()
                checkout scmGit(branches: [[name: 'master']],
                    userRemoteConfigs: [[credentialsId:  'GitHub', url: 'ssh://git@github.com/AL3X-69/Bridget.git']])
                sh 'mkdir "${WORKSPACE}/bin"'
            }
        }
        stage('Frontend Build') {
            steps {
                dir ('src/main/web') {
                    nodejs(nodeJSInstallationName: 'Node 26') {
                        sh 'corepack enable yarn --install-directory "${WORKSPACE}/bin"'
                        sh 'corepack install'
                        sh 'yarn install --immutable'
                        sh 'yarn build'
                    }
                }
            }
            post {
                success {
                    sh 'mkdir src/main/resources/static'
                    sh 'cp -r src/main/web/dist/* src/main/resources/static'
                }
            }
        }
        stage('Build') {
            steps {
                withGradle {
                    sh './gradlew clean bootJar -Pprofile=release --no-daemon'
                }
            }
            post {
                success {
                    archiveArtifacts 'build/libs/*.jar'
                }
            }
        }
        stage('Deploy') {
            steps {
                sshagent(['SSH-Deploy']) {
                    sh '''
                        scp build/libs/*.jar $SERVER:$APP_DIR/Bridget-new.jar
                        ssh $SERVER "
                            cd $APP_DIR &&
                            [ -f Bridget.jar ] && cp Bridget.jar Bridget-previous.jar || true &&
                            mv Bridget-new.jar Bridget.jar &&
                            sudo systemctl restart bridget
                        "
                    '''
                }
            }
        }
    }
}
