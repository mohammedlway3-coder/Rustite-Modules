pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement { repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS); repositories { google(); mavenCentral() } }
rootProject.name = "RustiteCompanions"
include(":device-observatory", ":qr-studio", ":file-pilot", ":voice-notes", ":network-observatory")
