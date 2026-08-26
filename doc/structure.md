# Android Clean Architecture Template - Structure & Code Documentation

이 문서에는 이 보일러플레이트 프로젝트를 위해 생성된 모든 설정 파일 및 소스 코드 파일의 내용과 역할이 기록됩니다. 
새로운 파일이 생성될 때마다 내용이 갱신(append)됩니다.

---

## 프로젝트 디렉토리 개요

* `doc/` : 설계, 요구사항, 전체 구조 설명 등의 문서 폴더
* `app/` : 실제 안드로이드 멀티 모듈 프로젝트의 루트 폴더
  * `gradle/` : Gradle Version Catalog 설정 폴더 (`libs.versions.toml`)
  * `app/` : `:app` 모듈 (Hilt App, 진입점, DI 바인딩)
  * `domain/` : `:domain` 모듈 (Entity, Usecase, Repository Interface - Pure Kotlin)
  * `data/` : `:data` 모듈 (Retrofit API, DTO, Room DB, Mapper, Repository Impl)
  * `presentation/` : `:presentation` 모듈 (Compose UI, ViewModels, UI State, XML Base 클래스)

---

### 1. [gradle.properties](file:///c:/Study/android/Clean/app/gradle.properties)
이 파일은 Gradle 빌드 환경을 설정합니다. 시스템의 Java 25 파싱 이슈를 해결하기 위해 로컬 JDK 21 경로를 `org.gradle.java.home`으로 명시하고, Metaspace 크기 설정 및 AndroidX 지원 활성화 설정을 포함합니다.

```properties
org.gradle.java.home=C:/Users/cosooki/.jdks/jbr-21.0.11
android.useAndroidX=true
android.enableJetifier=true
org.gradle.jvmargs=-Xmx2048m -XX:MaxMetaspaceSize=512m
kotlin.code.style=official
```

---

### 2. [local.properties](file:///c:/Study/android/Clean/app/local.properties)
로컬 개발 환경에서의 Android SDK 경로를 설정합니다. (이 파일은 로컬 설정 파일이므로 버전 관리 시스템에 등록되지 않아야 합니다.)

```properties
sdk.dir=C\:\\Users\\cosooki\\AppData\\Local\\Android\\Sdk
```

---

### 3. [settings.gradle.kts](file:///c:/Study/android/Clean/app/settings.gradle.kts)
이 파일은 프로젝트 빌드에 포함할 모듈들(`:app`, `:presentation`, `:domain`, `:data`)을 등록하고 플러그인 및 라이브러리 저장소를 공통 정의합니다.

```kotlin
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "CleanArchitectureBoilerplate"
include(":app")
include(":presentation")
include(":domain")
include(":data")
```

---

### 4. [build.gradle.kts](file:///c:/Study/android/Clean/app/build.gradle.kts)
최상위 빌드 스크립트입니다. 개별 모듈에서 적용할 빌드 플러그인(Android Application, Library, Kotlin, Hilt, KSP)의 버전을 중앙(libs.versions.toml)으로부터 주입받아 등록만 해두는 역할을 합니다.

```kotlin
// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.hilt.android) apply false
    alias(libs.plugins.ksp) apply false
}
```

---

### 5. [libs.versions.toml](file:///c:/Study/android/Clean/app/gradle/libs.versions.toml)
Gradle Version Catalog 파일입니다. 프로젝트 전체 모듈에서 사용하는 라이브러리 및 플러그인의 버전, 그룹, 아티팩트 이름을 한곳에서 일관되게 관리합니다.

```toml
[versions]
agp = "8.3.2"
kotlin = "1.9.23"
coreKtx = "1.12.0"
appcompat = "1.6.1"
junit = "4.13.2"
junitVersion = "1.1.5"
espressoCore = "3.5.1"
lifecycleRuntimeKtx = "2.7.0"
activityCompose = "1.8.2"
composeBom = "2024.04.01"
hilt = "2.51.1"
ksp = "1.9.23-1.0.20"
retrofit = "2.11.0"
okhttp = "4.12.0"
coroutines = "1.8.0"
room = "2.6.1"
mockk = "1.13.10"
lifecycleCompose = "2.7.0"
navigationCompose = "2.7.7"

[libraries]
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
androidx-appcompat = { group = "androidx.appcompat", name = "appcompat", version.ref = "appcompat" }
junit = { group = "junit", name = "junit", version.ref = "junit" }
androidx-junit = { group = "androidx.test.ext", name = "junit", version.ref = "junitVersion" }
androidx-espresso-core = { group = "androidx.test.espresso", name = "espresso-core", version.ref = "espressoCore" }
androidx-lifecycle-runtime-ktx = { group = "androidx.lifecycle", name = "lifecycle-runtime-ktx", version.ref = "lifecycleRuntimeKtx" }
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-compose-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-compose-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
androidx-compose-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }
androidx-compose-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
androidx-compose-ui-test-manifest = { group = "androidx.compose.ui", name = "ui-test-manifest" }
androidx-compose-ui-test-junit4 = { group = "androidx.compose.ui", name = "ui-test-junit4" }
androidx-compose-material3 = { group = "androidx.compose.material3", name = "material3" }
androidx-lifecycle-runtime-compose = { group = "androidx.lifecycle", name = "lifecycle-runtime-compose", version.ref = "lifecycleCompose" }
androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigationCompose" }

# Dagger Hilt
hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
hilt-compiler = { group = "com.google.dagger", name = "hilt-compiler", version.ref = "hilt" }

# Retrofit & OkHttp
retrofit = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
retrofit-converter-gson = { group = "com.squareup.retrofit2", name = "converter-gson", version.ref = "retrofit" }
okhttp = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }
okhttp-logging-interceptor = { group = "com.squareup.okhttp3", name = "logging-interceptor", version.ref = "okhttp" }

# Coroutines
kotlinx-coroutines-core = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-core", version.ref = "coroutines" }
kotlinx-coroutines-android = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-android", version.ref = "coroutines" }
kotlinx-coroutines-test = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-test", version.ref = "coroutines" }

# Room
room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }
room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "room" }

# MockK
mockk = { group = "io.mockk", name = "mockk", version.ref = "mockk" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
android-library = { id = "com.android.library", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-jvm = { id = "org.jetbrains.kotlin.jvm", version.ref = "kotlin" }
hilt-android = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
```

---

### 6. [domain/build.gradle.kts](file:///c:/Study/android/Clean/app/domain/build.gradle.kts)
`:domain` 모듈의 빌드 스크립트입니다. 이 모듈은 안드로이드 프레임워크 종속성을 전혀 갖지 않는 순수 JVM 라이브러리이므로 `kotlin("jvm")` 플러그인을 적용하고 코루틴 코어 의존성과 JUnit, MockK 단위 테스트 라이브러리만 선언합니다.

```kotlin
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

tasks.withType<KotlinCompile>().configureEach {
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    // Coroutines
    implementation(libs.kotlinx.coroutines.core)

    // Unit Testing
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
}
```

---

### 7. [domain/.../base/Result.kt](file:///c:/Study/android/Clean/app/domain/src/main/java/com/example/clean/domain/base/Result.kt)
API 통신 성공/실패/로딩 상태를 캡슐화하는 공통 Result 래퍼 인터페이스입니다.

```kotlin
package com.example.clean.domain.base

sealed interface Result<out T> {
    data class Success<out T>(val data: T) : Result<T>
    data class Error(val exception: Throwable) : Result<Nothing>
    data object Loading : Result<Nothing>
}
```

---

### 8. [domain/.../model/GithubUser.kt](file:///c:/Study/android/Clean/app/domain/src/main/java/com/example/clean/domain/model/GithubUser.kt)
GitHub 유저 정보를 나타내는 도메인 엔티티(Entity)입니다. 안드로이드 프레임워크나 네트워크 라이브러리(Retrofit)의 어노테이션이 전혀 없습니다.

```kotlin
package com.example.clean.domain.model

data class GithubUser(
    val id: Int,
    val login: String,
    val avatarUrl: String,
    val htmlUrl: String
)
```

---

### 9. [domain/.../repository/UserRepository.kt](file:///c:/Study/android/Clean/app/domain/src/main/java/com/example/clean/domain/repository/UserRepository.kt)
유저 데이터와 통신을 담당하는 레포지토리 인터페이스입니다. `:domain` 레이어에 인터페이스가 선언되어 `:data` 레이어가 `:domain` 레이어에 의존하도록 하는 의존성 역전 원칙(DIP)을 달성합니다.

```kotlin
package com.example.clean.domain.repository

import com.example.clean.domain.base.Result
import com.example.clean.domain.model.GithubUser
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun searchUsers(query: String): Flow<Result<List<GithubUser>>>
    fun getRecentQueries(): Flow<List<String>>
    suspend fun saveQuery(query: String)
}
```

---

### 10. [domain/.../usecase/base/FlowUseCase.kt](file:///c:/Study/android/Clean/app/domain/src/main/java/com/example/clean/domain/usecase/base/FlowUseCase.kt)
모든 Flow 기반 UseCase의 공통 추상 클래스입니다. 코루틴 디스패처 지정 및 예외 상황의 Catch 처리를 자동화합니다.

```kotlin
package com.example.clean.domain.usecase.base

import com.example.clean.domain.base.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn

abstract class FlowUseCase<in P, R>(private val coroutineDispatcher: CoroutineDispatcher) {
    operator fun invoke(parameters: P): Flow<Result<R>> = execute(parameters)
        .flowOn(coroutineDispatcher)
        .catch { e -> emit(Result.Error(e)) }

    protected abstract fun execute(parameters: P): Flow<Result<R>>
}
```

---

### 11. [domain/.../usecase/SearchUsersUseCase.kt](file:///c:/Study/android/Clean/app/domain/src/main/java/com/example/clean/domain/usecase/SearchUsersUseCase.kt)
GitHub 유저를 검색하는 유스케이스 구현체입니다. 검색어가 비어있는 경우 API 호출을 진행하지 않고 즉시 성공 및 빈 목록을 반환하는 비즈니스 규칙이 반영되어 있습니다.

```kotlin
package com.example.clean.domain.usecase

import com.example.clean.domain.base.Result
import com.example.clean.domain.model.GithubUser
import com.example.clean.domain.repository.UserRepository
import com.example.clean.domain.usecase.base.FlowUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class SearchUsersUseCase(
    private val userRepository: UserRepository,
    dispatcher: CoroutineDispatcher
) : FlowUseCase<String, List<GithubUser>>(dispatcher) {

    override fun execute(parameters: String): Flow<Result<List<GithubUser>>> {
        if (parameters.isBlank()) {
            return flow { emit(Result.Success(emptyList())) }
        }
        return userRepository.searchUsers(parameters)
    }
}
```

---

### 12. [domain/.../SearchUsersUseCaseTest.kt](file:///c:/Study/android/Clean/app/domain/src/test/java/com/example/clean/domain/usecase/SearchUsersUseCaseTest.kt)
`SearchUsersUseCase` 유동성과 비즈니스 로직을 검증하는 단위 테스트 코드입니다. JUnit4와 MockK를 사용하여 모의 데이터 주입 및 호출 횟수를 정밀하게 검증합니다.

```kotlin
package com.example.clean.domain.usecase

import com.example.clean.domain.base.Result
import com.example.clean.domain.model.GithubUser
import com.example.clean.domain.repository.UserRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchUsersUseCaseTest {

    private val userRepository: UserRepository = mockk()
    private lateinit var searchUsersUseCase: SearchUsersUseCase

    @Before
    fun setUp() {
        searchUsersUseCase = SearchUsersUseCase(userRepository, Dispatchers.Unconfined)
    }

    @Test
    fun `when query is blank, should return success with empty list without calling repository`() = runTest {
        // When
        val result = searchUsersUseCase("").first()

        // Then
        assertTrue(result is Result.Success)
        assertEquals(emptyList<GithubUser>(), (result as Result.Success).data)
        verify(exactly = 0) { userRepository.searchUsers(any()) }
    }

    @Test
    fun `when query is valid, should return repository result`() = runTest {
        // Given
        val query = "kotlin"
        val expectedUsers = listOf(
            GithubUser(1, "kotlin", "avatar_url", "html_url")
        )
        every { userRepository.searchUsers(query) } returns flowOf(Result.Success(expectedUsers))

        // When
        val result = searchUsersUseCase(query).first()

        // Then
        assertTrue(result is Result.Success)
        assertEquals(expectedUsers, (result as Result.Success).data)
        verify(exactly = 1) { userRepository.searchUsers(query) }
    }
}
```

---

### 13. [data/build.gradle.kts](file:///c:/Study/android/Clean/app/data/build.gradle.kts)
`:data` 모듈의 빌드 스크립트입니다. 안드로이드 라이브러리 모듈 플러그인을 적용하며, `:domain` 모듈에 대한 의존성을 맺고, Hilt, Retrofit2, OkHttp3, Room 데이터베이스 라이브러리 설정을 추가합니다.

```kotlin
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.clean.data"
    compileSdk = 34

    defaultConfig {
        minSdk = 26

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation(project(":domain"))

    // Android Ktx
    implementation(libs.androidx.core.ktx)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    // Network
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)

    // Room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // Coroutines
    implementation(libs.kotlinx.coroutines.android)
}
```

---

### 14. [data/src/main/AndroidManifest.xml](file:///c:/Study/android/Clean/app/data/src/main/AndroidManifest.xml)
`:data` 안드로이드 라이브러리 모듈의 메니페스트 파일입니다. 라이브러리이므로 패키지 명세가 주된 목적이며 별도의 컴포넌트 선언이 없는 기본 파일입니다.

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
</manifest>
```

---

### 15. [data/.../network/SafeApiCall.kt](file:///c:/Study/android/Clean/app/data/src/main/java/com/example/clean/data/network/SafeApiCall.kt)
Retrofit 호출 과정에서 예외 사항(네트워크 유실, HTTP 에러코드, 캐스팅 에러 등)을 공통으로 catch하여 `:domain` 모듈에서 처리하는 `Result` 타입으로 매핑해 주는 유틸리티 함수입니다. DTO -> Domain Entity 변환 작업도 람다식인 `transform`을 통해 처리합니다.

```kotlin
package com.example.clean.data.network

import com.example.clean.domain.base.Result
import retrofit2.Response
import java.io.IOException

suspend fun <T, R> safeApiCall(
    apiCall: suspend () -> Response<T>,
    transform: (T) -> R
): Result<R> {
    return try {
        val response = apiCall()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                Result.Success(transform(body))
            } else {
                Result.Error(NullPointerException("Response body is null"))
            }
        } else {
            Result.Error(HttpException(response.code(), response.message()))
        }
    } catch (e: IOException) {
        Result.Error(NetworkException("Network connection failed. Please check your internet.", e))
    } catch (e: Exception) {
        Result.Error(e)
    }
}

class HttpException(val code: Int, message: String) : Exception("HTTP $code: $message")
class NetworkException(message: String, cause: Throwable) : Exception(message, cause)
```

---

### 16. [data/.../api/GithubApi.kt](file:///c:/Study/android/Clean/app/data/src/main/java/com/example/clean/data/api/GithubApi.kt)
GitHub Open API의 사용자 검색 기능(`/search/users`)을 정의하는 Retrofit 인터페이스입니다.

```kotlin
package com.example.clean.data.api

import com.example.clean.data.model.UserSearchResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface GithubApi {
    @GET("search/users")
    suspend fun searchUsers(
        @Query("q") query: String
    ): Response<UserSearchResponse>
}
```

---

### 17. [data/.../model/UserSearchResponse.kt](file:///c:/Study/android/Clean/app/data/src/main/java/com/example/clean/data/model/UserSearchResponse.kt)
GitHub API 응답 중 검색 관련 메타데이터 및 유저 리스트를 매핑하기 위한 최상위 데이터 전송 객체(DTO)입니다.

```kotlin
package com.example.clean.data.model

import com.google.gson.annotations.SerializedName

data class UserSearchResponse(
    @SerializedName("total_count") val totalCount: Int,
    @SerializedName("incomplete_results") val incompleteResults: Boolean,
    @SerializedName("items") val items: List<UserDto>
)
```

---

### 18. [data/.../model/UserDto.kt](file:///c:/Study/android/Clean/app/data/src/main/java/com/example/clean/data/model/UserDto.kt)
GitHub 개별 유저 정보를 파싱하기 위한 데이터 전송 객체(DTO)입니다.

```kotlin
package com.example.clean.data.model

import com.google.gson.annotations.SerializedName

data class UserDto(
    @SerializedName("id") val id: Int,
    @SerializedName("login") val login: String,
    @SerializedName("avatar_url") val avatarUrl: String,
    @SerializedName("html_url") val htmlUrl: String
)
```

---

### 19. [data/.../mapper/UserMapper.kt](file:///c:/Study/android/Clean/app/data/src/main/java/com/example/clean/data/mapper/UserMapper.kt)
Data 레이어의 `UserDto`를 Domain 레이어의 `GithubUser` 엔티티로 상호 변환하기 위한 확장 함수 파일입니다.

```kotlin
package com.example.clean.data.mapper

import com.example.clean.data.model.UserDto
import com.example.clean.domain.model.GithubUser

fun UserDto.toDomain(): GithubUser {
    return GithubUser(
        id = id,
        login = login,
        avatarUrl = avatarUrl,
        htmlUrl = htmlUrl
    )
}

fun List<UserDto>.toDomain(): List<GithubUser> {
    return map { it.toDomain() }
}
```

---

### 20. [data/.../db/SearchHistoryEntity.kt](file:///c:/Study/android/Clean/app/data/src/main/java/com/example/clean/data/db/SearchHistoryEntity.kt)
검색된 유저 키워드를 Room 데이터베이스에 기록하기 위한 최근 검색어 엔티티 클래스입니다.

```kotlin
package com.example.clean.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey val query: String,
    val timestamp: Long
)
```

---

### 21. [data/.../db/SearchHistoryDao.kt](file:///c:/Study/android/Clean/app/data/src/main/java/com/example/clean/data/db/SearchHistoryDao.kt)
최근 검색어 데이터베이스에 접근하기 위한 Room Data Access Object (DAO) 인터페이스입니다. 최근 10개의 고유 검색어를 시간 내림차순으로 구독 가능한 Flow 형태로 반환합니다.

```kotlin
package com.example.clean.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SearchHistoryDao {
    @Query("SELECT `query` FROM search_history ORDER BY timestamp DESC LIMIT 10")
    fun getRecentQueries(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuery(queryEntity: SearchHistoryEntity)
}
```

---

### 22. [data/.../db/AppDatabase.kt](file:///c:/Study/android/Clean/app/data/src/main/java/com/example/clean/data/db/AppDatabase.kt)
검색 기록용 데이터베이스를 정의하는 RoomDatabase 추상 클래스입니다.

```kotlin
package com.example.clean.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [SearchHistoryEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun searchHistoryDao(): SearchHistoryDao
}
```

---

### 23. [data/.../repository/UserRepositoryImpl.kt](file:///c:/Study/android/Clean/app/data/src/main/java/com/example/clean/data/repository/UserRepositoryImpl.kt)
Domain 레이어의 `UserRepository` 인터페이스를 구현하는 클래스입니다. 네트워크 호출(`safeApiCall`) 및 성공 시 최근 검색어 로컬 저장(`Room`) 로직을 조율합니다.

```kotlin
package com.example.clean.data.repository

import com.example.clean.data.api.GithubApi
import com.example.clean.data.db.SearchHistoryDao
import com.example.clean.data.db.SearchHistoryEntity
import com.example.clean.data.mapper.toDomain
import com.example.clean.data.network.safeApiCall
import com.example.clean.domain.base.Result
import com.example.clean.domain.model.GithubUser
import com.example.clean.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class UserRepositoryImpl(
    private val githubApi: GithubApi,
    private val searchHistoryDao: SearchHistoryDao
) : UserRepository {

    override fun searchUsers(query: String): Flow<Result<List<GithubUser>>> = flow {
        emit(Result.Loading)
        val result = safeApiCall(
            apiCall = { githubApi.searchUsers(query) },
            transform = { response -> response.items.toDomain() }
        )
        if (result is Result.Success) {
            saveQuery(query) // Save search term to history on success
        }
        emit(result)
    }

    override fun getRecentQueries(): Flow<List<String>> {
        return searchHistoryDao.getRecentQueries()
    }

    override suspend fun saveQuery(query: String) {
        if (query.isNotBlank()) {
            searchHistoryDao.insertQuery(
                SearchHistoryEntity(
                    query = query,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }
}
```

---

### 24. [presentation/build.gradle.kts](file:///c:/Study/android/Clean/app/presentation/build.gradle.kts)
`:presentation` UI 모듈의 빌드 스크립트입니다. Jetpack Compose 컴파일러 및 ViewBinding을 활성화하고 최신 MVI/MVVM 아키텍처 화면을 구현하기 위해 필요한 라이브러리(Compose UI, Material3, Navigation, Hilt ViewModel 라이프사이클) 의존성을 추가합니다.

```kotlin
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.clean.presentation"
    compileSdk = 34

    defaultConfig {
        minSdk = 26

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        viewBinding = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.11"
    }
}

dependencies {
    implementation(project(":domain"))

    // Android Ktx
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    // Jetpack Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)

    // Coroutines
    implementation(libs.kotlinx.coroutines.android)

    // Testing
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
}
```

---

### 25. [presentation/src/main/AndroidManifest.xml](file:///c:/Study/android/Clean/app/presentation/src/main/AndroidManifest.xml)
`:presentation` 안드로이드 라이브러리 모듈의 기본 매니페스트 파일입니다.

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
</manifest>
```

---

### 26. [presentation/.../base/UiState.kt](file:///c:/Study/android/Clean/app/presentation/src/main/java/com/example/clean/presentation/base/UiState.kt)
화면의 로딩(Loading), 성공(Success), 에러(Error)의 3가지 상태를 표현하는 선언형 UI용 상태 인터페이스입니다.

```kotlin
package com.example.clean.presentation.base

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<out T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
```

---

### 27. [presentation/.../base/BaseActivity.kt](file:///c:/Study/android/Clean/app/presentation/src/main/java/com/example/clean/presentation/base/BaseActivity.kt)
XML 및 ViewBinding 레이아웃을 채택한 코딩 테스트 과제를 대비하기 위한 보일러플레이트 BaseActivity입니다. 뷰바인딩 객체의 생명주기 관리 및 초기화 로직을 템플릿화합니다.

```kotlin
package com.example.clean.presentation.base

import android.os.Bundle
import android.view.LayoutInflater
import androidx.appcompat.app.AppCompatActivity
import androidx.viewbinding.ViewBinding

abstract class BaseActivity<VB : ViewBinding>(
    private val bindingInflater: (LayoutInflater) -> VB
) : AppCompatActivity() {

    private var _binding: VB? = null
    protected val binding: VB get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = bindingInflater(layoutInflater)
        setContentView(binding.root)
        initView()
        initObserver()
    }

    abstract fun initView()
    abstract fun initObserver()

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
```

---

### 28. [presentation/.../base/BaseFragment.kt](file:///c:/Study/android/Clean/app/presentation/src/main/java/com/example/clean/presentation/base/BaseFragment.kt)
XML 및 ViewBinding 레이아웃을 채택한 Fragment 기반 코딩 테스트 과제를 대비하기 위한 보일러플레이트 BaseFragment입니다. `onDestroyView` 시 바인딩 누수를 차단하도록 설계되어 있습니다.

```kotlin
package com.example.clean.presentation.base

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.viewbinding.ViewBinding

abstract class BaseFragment<VB : ViewBinding>(
    private val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> VB
) : Fragment() {

    private var _binding: VB? = null
    protected val binding: VB get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = bindingInflater(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initObserver()
    }

    abstract fun initView()
    abstract fun initObserver()

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
```

---

### 29. [presentation/.../ui/theme/Theme.kt](file:///c:/Study/android/Clean/app/presentation/src/main/java/com/example/clean/presentation/ui/theme/Theme.kt)
Jetpack Compose 화면의 어두운 테마(Dark Theme) 및 밝은 테마(Light Theme) 컬러 스키마를 구성하여 적용하는 테마 파일입니다.

```kotlin
package com.example.clean.presentation.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF90CAF9),
    secondary = Color(0xFF80CBC4),
    tertiary = Color(0xFFFFF59D),
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    onPrimary = Color(0xFF0D47A1),
    onSecondary = Color(0xFF004D40),
    onTertiary = Color(0xFF333300),
    onBackground = Color(0xFFE0E0E0),
    onSurface = Color(0xFFE0E0E0)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1976D2),
    secondary = Color(0xFF00796B),
    tertiary = Color(0xFFFBC02D),
    background = Color(0xFFF5F5F5),
    surface = Color(0xFFFFFFFF),
    onPrimary = Color(0xFFFFFFFF),
    onSecondary = Color(0xFFFFFFFF),
    onTertiary = Color(0xFF212121),
    onBackground = Color(0xFF212121),
    onSurface = Color(0xFF212121)
)

@Composable
fun CleanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
```

---

### 30. [presentation/.../ui/UserSearchScreen.kt](file:///c:/Study/android/Clean/app/presentation/src/main/java/com/example/clean/presentation/ui/UserSearchScreen.kt)
유저를 검색하고 최근 검색 기록 목록과 검색 결과 카드를 출력하는 Jetpack Compose 화면 정의 파일입니다. M3(Material 3) 스타일 가이드를 준수합니다.

```kotlin
package com.example.clean.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.clean.domain.model.GithubUser
import com.example.clean.presentation.base.UiState
import com.example.clean.presentation.viewmodel.UserSearchViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserSearchScreen(
    viewModel: UserSearchViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val recentQueries by viewModel.recentQueries.collectAsState(initial = emptyList())
    var queryText by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("GitHub User Search", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Search Input Block
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = queryText,
                    onValueChange = { queryText = it },
                    label = { Text("Enter GitHub username") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { viewModel.searchUsers(queryText) },
                    modifier = Modifier.height(56.dp)
                ) {
                    Text("Search")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Recent Queries (Horizontal List)
            if (recentQueries.isNotEmpty()) {
                Text(
                    text = "Recent Searches",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(recentQueries) { q ->
                        SuggestionChip(
                            onClick = {
                                queryText = q
                                viewModel.searchUsers(q)
                            },
                            label = { Text(q) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Results Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                when (val state = uiState) {
                    is UiState.Loading -> {
                        CircularProgressIndicator()
                    }
                    is UiState.Success -> {
                        val users = state.data
                        if (users.isEmpty()) {
                            Text("No users found. Try searching another name.")
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(users) { user ->
                                    UserListItem(user = user)
                                }
                            }
                        }
                    }
                    is UiState.Error -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Error: ${state.message}",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(onClick = { viewModel.searchUsers(queryText) }) {
                                Text("Retry")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UserListItem(user: GithubUser) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* Handle click - e.g., open web link */ },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar Fallback (Draw circle with first letter since Coil is not in current standard libs)
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = user.login.take(1).uppercase(),
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = user.login,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = user.htmlUrl,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }
    }
}
```

---

### 31. [presentation/.../viewmodel/UserSearchViewModel.kt](file:///c:/Study/android/Clean/app/presentation/src/main/java/com/example/clean/presentation/viewmodel/UserSearchViewModel.kt)
화면 상태와 검색 트리거를 노출하고 유스케이스 실행 결과를 수집해 UI State 형식으로 변환하여 노출하는 Hilt 뷰모델 클래스입니다.

```kotlin
package com.example.clean.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clean.domain.base.Result
import com.example.clean.domain.model.GithubUser
import com.example.clean.domain.repository.UserRepository
import com.example.clean.domain.usecase.SearchUsersUseCase
import com.example.clean.presentation.base.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserSearchViewModel @Inject constructor(
    private val searchUsersUseCase: SearchUsersUseCase,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<GithubUser>>>(UiState.Success(emptyList()))
    val uiState: StateFlow<UiState<List<GithubUser>>> = _uiState.asStateFlow()

    val recentQueries = userRepository.getRecentQueries()

    fun searchUsers(query: String) {
        viewModelScope.launch {
            searchUsersUseCase(query).collect { result ->
                when (result) {
                    is Result.Loading -> {
                        _uiState.value = UiState.Loading
                    }
                    is Result.Success -> {
                        _uiState.value = UiState.Success(result.data)
                    }
                    is Result.Error -> {
                        _uiState.value = UiState.Error(result.exception.message ?: "Unknown error occurred")
                    }
                }
            }
        }
    }
}
```

---

### 32. [presentation/.../UserSearchViewModelTest.kt](file:///c:/Study/android/Clean/app/presentation/src/test/java/com/example/clean/presentation/viewmodel/UserSearchViewModelTest.kt)
`UserSearchViewModel`에 대한 단위 테스트 파일입니다. 코루틴 테스트용 `StandardTestDispatcher`를 사용하여 메인 디스패처를 우회(setMain/resetMain)하고 비동기 데이터 전달 시 `UiState`가 올바르게 업데이트되는지 검증합니다.

```kotlin
package com.example.clean.presentation.viewmodel

import com.example.clean.domain.base.Result
import com.example.clean.domain.model.GithubUser
import com.example.clean.domain.repository.UserRepository
import com.example.clean.domain.usecase.SearchUsersUseCase
import com.example.clean.presentation.base.UiState
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UserSearchViewModelTest {

    private val searchUsersUseCase: SearchUsersUseCase = mockk()
    private val userRepository: UserRepository = mockk(relaxed = true)
    private lateinit var viewModel: UserSearchViewModel

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = UserSearchViewModel(searchUsersUseCase, userRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `when searchUsers succeeds, should emit Success UiState`() = runTest {
        // Given
        val query = "kotlin"
        val expectedUsers = listOf(
            GithubUser(1, "kotlin", "avatar_url", "html_url")
        )
        every { searchUsersUseCase(query) } returns flowOf(
            Result.Loading,
            Result.Success(expectedUsers)
        )

        // When
        viewModel.searchUsers(query)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        assertTrue(viewModel.uiState.value is UiState.Success)
        assertEquals(expectedUsers, (viewModel.uiState.value as UiState.Success).data)
    }

    @Test
    fun `when searchUsers fails, should emit Error UiState`() = runTest {
        // Given
        val query = "error"
        val errorMessage = "Network Error"
        every { searchUsersUseCase(query) } returns flowOf(
            Result.Loading,
            Result.Error(RuntimeException(errorMessage))
        )

        // When
        viewModel.searchUsers(query)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        assertTrue(viewModel.uiState.value is UiState.Error)
        assertEquals(errorMessage, (viewModel.uiState.value as UiState.Error).message)
    }
}
```

---

### 33. [app/build.gradle.kts](file:///c:/Study/android/Clean/app/app/build.gradle.kts)
`:app` 어플리케이션 모듈의 빌드 스크립트입니다. 패키징 및 빌드 설정을 주관하며 `:domain`, `:data`, `:presentation` 모듈을 로드하여 의존성 그래프를 형성합니다.

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.clean"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.clean"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.11"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":data"))
    implementation(project(":presentation"))

    // Android Ktx
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    // Jetpack Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.activity.compose)

    // Network & Room (needed for Hilt AppModule composition)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.room.runtime)

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
```

---

### 34. [app/src/main/AndroidManifest.xml](file:///c:/Study/android/Clean/app/app/src/main/AndroidManifest.xml)
어플리케이션 모듈의 안드로이드 매니페스트 파일입니다. 인터넷 권한(`INTERNET`)을 획득하고, Hilt 가 구동될 커스텀 `CleanApplication`을 선언하며, 진입점인 `MainActivity`를 정의합니다.

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.INTERNET" />

    <application
        android:name=".CleanApplication"
        android:allowBackup="true"
        android:icon="@android:drawable/sym_def_app_icon"
        android:label="Clean Boilerplate"
        android:roundIcon="@android:drawable/sym_def_app_icon"
        android:supportsRtl="true"
        android:theme="@android:style/Theme.Material.Light.NoActionBar">
        
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:theme="@android:style/Theme.Material.Light.NoActionBar">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
        
    </application>

</manifest>
```

---

### 35. [app/src/main/java/com/example/clean/CleanApplication.kt](file:///c:/Study/android/Clean/app/app/src/main/java/com/example/clean/CleanApplication.kt)
Dagger-Hilt 어노테이션인 `@HiltAndroidApp`이 선언된 최상위 Application 클래스입니다. Hilt가 앱 수준에서 의존성을 모으고 주입하는 시작 지점이 됩니다.

```kotlin
package com.example.clean

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class CleanApplication : Application()
```

---

### 36. [app/src/main/java/com/example/clean/MainActivity.kt](file:///c:/Study/android/Clean/app/app/src/main/java/com/example/clean/MainActivity.kt)
앱의 진입점이 되는 Activity 클래스입니다. `@AndroidEntryPoint`를 선언하여 Hilt의 의존성 주입 대상임을 알리며, Compose 테마와 `UserSearchScreen` 컴포저블을 뷰바인더로 로드합니다.

```kotlin
package com.example.clean

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.clean.presentation.ui.UserSearchScreen
import com.example.clean.presentation.ui.theme.CleanTheme
import com.example.clean.presentation.viewmodel.UserSearchViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: UserSearchViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CleanTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    UserSearchScreen(viewModel = viewModel)
                }
            }
        }
    }
}
```

---

### 37. [app/src/main/java/com/example/clean/di/AppModule.kt](file:///c:/Study/android/Clean/app/app/src/main/java/com/example/clean/di/AppModule.kt)
애플리케이션 전역 의존성 주입을 정의하는 Hilt 모듈 파일입니다. 코루틴 IO 디스패처, HTTP 로깅 인터셉터, OkHttpClient, Retrofit API 서비스, Room 데이터베이스 및 DAO, 리포지토리 및 유스케이스 싱글톤 제공 객체들을 바인딩합니다.

```kotlin
package com.example.clean.di

import android.content.Context
import androidx.room.Room
import com.example.clean.data.api.GithubApi
import com.example.clean.data.db.AppDatabase
import com.example.clean.data.db.SearchHistoryDao
import com.example.clean.data.repository.UserRepositoryImpl
import com.example.clean.domain.repository.UserRepository
import com.example.clean.domain.usecase.SearchUsersUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    @IoDispatcher
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO

    @Provides
    @Singleton
    fun provideHttpLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideGithubApi(
        okHttpClient: OkHttpClient
    ): GithubApi {
        return Retrofit.Builder()
            .baseUrl("https://api.github.com/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GithubApi::class.java)
    }

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "clean_database"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun provideSearchHistoryDao(
        database: AppDatabase
    ): SearchHistoryDao {
        return database.searchHistoryDao()
    }

    @Provides
    @Singleton
    fun provideUserRepository(
        githubApi: GithubApi,
        searchHistoryDao: SearchHistoryDao
    ): UserRepository {
        return UserRepositoryImpl(githubApi, searchHistoryDao)
    }

    @Provides
    @Singleton
    fun provideSearchUsersUseCase(
        userRepository: UserRepository,
        @IoDispatcher ioDispatcher: CoroutineDispatcher
    ): SearchUsersUseCase {
        return SearchUsersUseCase(userRepository, ioDispatcher)
    }
}
```

---

### 38. [gradle/wrapper/gradle-wrapper.properties](file:///c:/Study/android/Clean/app/gradle/wrapper/gradle-wrapper.properties)
Gradle 래퍼 설정 파일입니다. 프로젝트 빌드에 필요한 Gradle 버전(8.7) 및 캐시 디렉토리를 지정합니다.

```properties
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-8.7-bin.zip
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
```

---
