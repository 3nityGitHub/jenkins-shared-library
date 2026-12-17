// true if the last commit was made by CI (contains [ci skip])
def call() {
  def msg = sh(script: 'git log -1 --pretty=%B', returnStdout: true).trim()
  return msg.contains('[ci skip]')
}
