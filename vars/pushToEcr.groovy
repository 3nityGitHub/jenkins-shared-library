// pushToEcr(registry:, image:, tag:, keyIdCred:, secretCred:)
def call(Map a) {
  withCredentials([
    string(credentialsId: a.keyIdCred ?: 'aws-ecr-access-key-id',      variable: 'AWS_ACCESS_KEY_ID'),
    string(credentialsId: a.secretCred ?: 'aws-ecr-secret-access-key', variable: 'AWS_SECRET_ACCESS_KEY')
  ]) {
    withEnv(["REG=${a.registry}", "IMG=${a.image}", "TAG=${a.tag}"]) {
      sh '''
        aws ecr get-login-password | docker login --username AWS --password-stdin "$REG"
        docker push "$IMG:$TAG"
      '''
    }
  }
}
