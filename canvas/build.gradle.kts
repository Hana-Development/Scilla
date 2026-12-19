// Everything that needs the Canvas-only API. Only loaded when the server is Canvas, see Scilla.CANVAS.
repositories {
    maven("https://maven.canvasmc.io/releases")
}

dependencies {
    compileOnly("io.canvasmc.canvas:canvas-api:26.3.build.1063-stable")
}
