// bumps PATCH in a Gradle file and returns the new version
def call(String gradleFile) {
  writeFile file: '.ci/bump-version.sh', text: libraryResource('bump-version.sh')
  return sh(script: "bash .ci/bump-version.sh '${gradleFile}'", returnStdout: true).trim()
}
