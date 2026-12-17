# jenkins-shared-library

Reusable Jenkins pipeline steps for Talium-tech services. Import pinned to a tag:

    @Library('talium-shared-lib@v1.0.0') _

| Step | Arguments | Does |
|---|---|---|
| `isCiCommit()` | - | true if the last commit message contains `[ci skip]` |
| `bumpPatchVersion(file)` | path to build.gradle | bumps x.y.Z, returns the new version |
| `buildImage(dir:, image:, tag:, platform:)` | platform defaults to linux/amd64 | docker build |
| `scanImage(dir:, image:, tag:, severity:)` | severity defaults to HIGH,CRITICAL | Trivy; fails the build on findings |
| `pushToEcr(registry:, image:, tag:)` | optional keyIdCred:, secretCred: | ECR login + push |
| `commitVersion(file:, version:, credentialsId:, repo:, branch:)` | branch defaults to main | commits "ci: release x.y.z [ci skip]" and pushes |

Releasing: change via PR, merge, tag `vX.Y.Z`, then bump the `@Library` tag in each Jenkinsfile.
