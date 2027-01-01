// scanImage(dir:, image:, tag:, severity: 'HIGH,CRITICAL') - fails the build on findings
def call(Map a) {
  dir(a.dir) {
    sh "trivy image --scanners vuln --severity ${a.severity ?: 'HIGH,CRITICAL'} --timeout 15m --exit-code 1 '${a.image}:${a.tag}'"
  }
}
