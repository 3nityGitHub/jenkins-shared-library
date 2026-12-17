// buildImage(dir:, image:, tag:, platform: 'linux/amd64')
def call(Map a) {
  dir(a.dir) {
    sh "docker build --platform ${a.platform ?: 'linux/amd64'} -t '${a.image}:${a.tag}' ."
  }
}
