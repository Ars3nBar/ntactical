plugins {
    id("fabric-loom") version "1.9-SNAPSHOT"
}

val mcVersion = stonecutter.current.version

repositories {
    maven("https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/")
}

dependencies {
    minecraft("com.mojang:minecraft:$mcVersion")
    mappings(bnet.fabricmc:yarn:$mcVersion+build.3:v2")
    modImplementation("net.fabricmc:fabric-loader:0.16.9")
    modImplementation("net.fabricmc.fabric-api:fabric-api:0.110.0+$mcVersion")
    
    modImplementation("software.bernie.geckolib:geckolib-fabric-$mcVersion:4.7")
}

java {
    withSourcesJar()
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}
