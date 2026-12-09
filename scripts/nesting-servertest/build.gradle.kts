// Headless dedicated-server regression test: a Lumen backpack never goes into a shulker box or bundle through Item Interactions.
// Build the fork first (./gradlew :Fabric:build), then from this folder: gradle runServer --offline -q
plugins {
    id("net.fabricmc.fabric-loom") version "1.19-SNAPSHOT"
}

repositories { mavenCentral() }

fun cached(path: String, name: String) = fileTree(File(System.getProperty("user.home"), ".gradle/caches/modules-2/files-2.1/$path")) { include("**/$name") }

dependencies {
    minecraft("com.mojang:minecraft:26.3")
    implementation("net.fabricmc:fabric-loader:0.20.1")
    implementation("net.fabricmc.fabric-api:fabric-api:0.168.0+26.3")
    implementation(files(providers.gradleProperty("iiJar").getOrElse(
        fileTree("../../Fabric/build/libs") { include("iteminteractions-v*+fabric.jar") }.files.maxByOrNull { it.lastModified() }!!.path)))
    // stacked shulkers and potions, when the jars are around
    fileTree(File(System.getProperty("user.home"), "projects/Minecraft/mods-pending-server")) { include("lumenstackableshulkers-*.jar", "lumenstackablepotions-*.jar") }.files.forEach { implementation(files(it)) }
    implementation(cached("fuzs.puzzleslib/puzzleslib-fabric/26.3.19", "puzzleslib-fabric-26.3.19.jar"))
    implementation(cached("fuzs.forgeconfigapiport/forgeconfigapiport-fabric/26.3.1", "forgeconfigapiport-fabric-26.3.1.jar"))
}

tasks.register("prepareRun") {
    val dir = layout.projectDirectory.dir("run")
    doFirst {
        val d = dir.asFile
        d.deleteRecursively()
        d.mkdirs()
        File(d, "eula.txt").writeText("eula=true\n")
        File(d, "server.properties").writeText("online-mode=false\nlevel-type=minecraft\\:flat\nserver-port=25884\ngenerate-structures=false\nmax-tick-time=-1\n")
    }
}
tasks.matching { it.name == "runServer" }.configureEach { dependsOn("prepareRun") }
