
kotlin {
    sourceSets.commonMain.dependencies {
        api(project(":qrose-encoder-core"))
    }

    sourceSets.commonTest.dependencies {
        implementation(kotlin("test"))
    }
}
