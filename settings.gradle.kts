pluginManagement {
	repositories {
		// Render 빌드 서버 공유 IP가 Maven Central(repo.maven.apache.org)에서 429를 받는 경우가 있어
		// Google의 Maven Central 미러를 먼저 보고, 없으면 Gradle Plugin Portal로 넘어간다.
		maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
		gradlePluginPortal()
	}
}

rootProject.name = "capstone25-2"
