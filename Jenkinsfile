pipeline {
    agent any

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
                    sh 'mkdir src/main/java/resources/static'
                    sh 'cp src/main/web/dist/* src/main/java/resources/static'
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
//        stage('Deploy') {
//            steps {
//                sshagent(['SSH-Deploy']) {
//                    sh '''
//                        rsync -az --delete \
//                            -e "ssh" \
//                            dist/ \
//                            deploy@192.168.1.115:/var/www/blog/
//                    '''
//                }
//            }
//        }
    }
}
