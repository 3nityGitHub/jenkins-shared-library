// deployToEc2(version:, registry:, composeUrl:, tagValue:, libTag:, tagKey: 'App')
def call(Map a) {
  def scriptUrl = "https://raw.githubusercontent.com/3nityGitHub/jenkins-shared-library/${a.libTag}/resources/deploy-compose.sh"
  withCredentials([
    string(credentialsId: a.keyIdCred ?: 'aws-deploy-access-key-id',      variable: 'AWS_ACCESS_KEY_ID'),
    string(credentialsId: a.secretCred ?: 'aws-deploy-secret-access-key', variable: 'AWS_SECRET_ACCESS_KEY')
  ]) {
    withEnv(["TAG_KEY=${a.tagKey ?: 'App'}", "TAG_VALUE=${a.tagValue}", "VERSION=${a.version}",
             "REG=${a.registry}", "COMPOSE_URL=${a.composeUrl}", "SCRIPT_URL=${scriptUrl}"]) {
      sh '''
        set -eu
        printf '{"commands":["curl -fsSL %s -o /tmp/deploy.sh","bash /tmp/deploy.sh %s %s %s"]}' \
          "$SCRIPT_URL" "$VERSION" "$REG" "$COMPOSE_URL" > ssm-params.json
        CMD=$(aws ssm send-command --document-name AWS-RunShellScript \
          --targets "Key=tag:$TAG_KEY,Values=$TAG_VALUE" --comment "deploy $VERSION" \
          --parameters file://ssm-params.json --timeout-seconds 600 \
          --query Command.CommandId --output text)
        echo "SSM command $CMD"
        STATUS=Pending
        for i in $(seq 1 60); do
          STATUS=$(aws ssm list-command-invocations --command-id "$CMD" \
                   --query 'CommandInvocations[0].Status' --output text)
          echo "deploy status: $STATUS"
          case "$STATUS" in Success|Failed|Cancelled|TimedOut) break;; esac
          sleep 10
        done
        aws ssm list-command-invocations --command-id "$CMD" --details \
          --query 'CommandInvocations[0].CommandPlugins[0].Output' --output text
        [ "$STATUS" = "Success" ]
      '''
    }
  }
}
