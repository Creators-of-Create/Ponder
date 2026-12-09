plugins {
    alias(libs.plugins.mdg)
    alias(libs.plugins.configure.platform)
}

neoForge {
    version = libs.versions.neoforge.get()

    interfaceInjectionData.from(file("src/main/resources/META-INF/interface_injections.json"))

    runs {
        create("client") {
            client()
        }

        create("server") {
            server()

            gameDirectory = file("run/server")
        }

        configureEach {
            jvmArgument("-Dmixin.debug.export=true")
            jvmArgument("-XX:+IgnoreUnrecognizedVMOptions")
            jvmArgument("-XX:+AllowEnhancedClassRedefinition")
        }
    }

    mods.register("catnip") {
        sourceSet(sourceSets.main.get())
    }
}

dependencies {
    compileOnly(libs.flywheel.neoforge) {
        capabilities {
            requireFeature("api")
        }
    }
    runtimeOnly(libs.flywheel.neoforge)
}
