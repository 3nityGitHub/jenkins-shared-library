// commitVersion(file:, version:, credentialsId:, repo:, branch: 'main')
def call(Map a) {
  withCredentials([usernamePassword(credentialsId: a.credentialsId,
                   usernameVariable: 'GH_USER', passwordVariable: 'GH_TOKEN')]) {
    withEnv(["VFILE=${a.file}", "VERSION=${a.version}", "REPO=${a.repo}", "BR=${a.branch ?: 'main'}"]) {
      sh '''
        git config user.name  "jenkins-ci"
        git config user.email "jenkins-ci@users.noreply.github.com"
        git add "$VFILE"
        git commit -m "ci: release $VERSION [ci skip]"
        git push "https://$GH_USER:$GH_TOKEN@$REPO" "HEAD:$BR"
      '''
    }
  }
}
