plugins {
    id("fuzs.multiloader.multiloader-convention-plugins-fabric")
}

dependencies {
    modApi(sharedLibs.fabricapi.fabric)
    modApi(sharedLibs.puzzleslib.fabric)
    // Config screen: Mod Menu and LeivurUI are optional at runtime (the lib release jar sits in libs/, not committed).
    modCompileOnly("com.terraformersmc:modmenu:22.0.0-alpha.7") { isTransitive = false }
    compileOnly(files(rootProject.file("libs/leivurui-0.2.0+26.3.jar")))
}

multiloader {
    modFile {
        packagePrefix.set("impl")
        library.set(true)
    }
}

// Extra metadata on top of what the convention plugin generates: the fork's author, the optional LeivurUI config screen.
tasks.withType<net.fabricmc.loom.task.FabricModJsonV1Task>().configureEach {
    json {
        author("LeivurGargiulo")
        recommends("leivurui", ">=0.2.0")
        entrypoint("modmenu", "fuzs.iteminteractions.fabric.impl.client.ItemInteractionsModMenu")
    }
}
