# 나만의 클린 아키텍처 멀티 모듈 템플릿 (Android Clean Architecture Boilerplate) 구현 계획서

경력직 과제 전형 및 기술 인터뷰에서 최고 수준의 역량을 어필할 수 있는 확장 가능하고 견고한 Android 클린 아키텍처 멀티 모듈 템플릿을 구축합니다. 본 계획서는 [requirements.md](file:///c:/Study/android/Clean/doc/requirements.md)의 요구사항을 반영하여 작성되었습니다.

* 앱 프로젝트 루트: `app/`
* 문서 디렉토리: `doc/`

---

## 1. 프로젝트 모듈 및 의존성 구조

아키텍처 레이어를 엄격히 분리하고 빌드 시간을 최적화하기 위해 Gradle 멀티 모듈 구조로 설계합니다. 모든 모듈은 `app/` 디렉토리 아래에 생성됩니다.

```mermaid
graph TD
    subgraph App Layer
        app[":app (app/app - Application, Hilt Setup, DI Modules)"]
    end

    subgraph Interface / UI Layer
        presentation[":presentation (app/presentation - Compose UI, ViewModels, UI State)"]
    end

    subgraph Data / Network Layer
        data[":data (app/data - Repository Impl, Retrofit API, DTOs, Mappers)"]
    end

    subgraph Core Business Layer
        domain[":domain (app/domain - Entities, Repository Interfaces, UseCases - Pure Kotlin)"]
    end

    app --> presentation
    app --> data
    app --> domain
    presentation --> domain
    data --> domain
```

### 모듈 역할 분담 및 핵심 기술 스택
1. **`:domain` (Pure Kotlin/Java Module - `app/domain`)**:
   - 외부 프레임워크(Android SDK, Retrofit, Room 등)에 대한 의존성이 전혀 없는 순수 코틀린 모듈입니다.
   - **요소**: Domain Entity, Repository Interface, UseCases, Base UseCase, Result Wrapper
2. **`:data` (Android Library Module - `app/data`)**:
   - 데이터 소스(Remote/Local)와 소통하고 이를 도메인 모델로 변환하는 역할을 합니다.
   - **요소**: Retrofit API Interface, Remote/Local Data Sources, DTO (Data Transfer Objects), Mapper, Repository Implementation, SafeApiCall Wrapper
3. **`:presentation` (Android Library Module - `app/presentation`)**:
   - UI 및 화면 상태 관리를 담당합니다.
   - **요소**: Jetpack Compose Screens, ViewModels, UI State, UI Components, Theme, XML Base 클래스들
4. **`:app` (Android Application Module - `app/app`)**:
   - 애플리케이션의 진입점이며, 모든 모듈을 취합하여 Hilt 의존성 주입을 구성합니다.
   - **요소**: `Application` 클래스 (`@HiltAndroidApp`), `MainActivity` (Compose Entry), Hilt Modules (Network, Database, Repository, UseCase 바인딩)

---

## 2. 제안하는 기술 스택 및 라이브러리 버전 (app/gradle/libs.versions.toml)

Gradle Version Catalog를 사용하여 버전을 중앙 집중식으로 관리합니다.
* **AGP (Android Gradle Plugin)**: `8.3.2`
* **Kotlin**: `1.9.23`
* **Compose Compiler**: `1.5.11` (Kotlin 1.9.23 호환)
* **Dagger-Hilt**: `2.51.1`
* **KSP (Kotlin Symbol Processing)**: `1.9.23-1.0.20`
* **Coroutines**: `1.8.0`
* **Retrofit / OkHttp**: Retrofit `2.11.0` / OkHttp `4.12.0` (with Logging Interceptor)
* **Testing**: JUnit4 `4.13.2`, MockK `1.13.10`, Coroutines Test `1.8.0`

---

## 3. 핵심 아키텍처 요소 설계 (미리 구현할 클래스)

### 3.1 Network Result Wrapper (`domain` 모듈 내 정의)
API 통신 상태를 나타내는 `Result` sealed interface를 설계하여 비즈니스 로직과 UI 레벨에서 데이터 상태를 타입 세이프하게 다루도록 합니다.

```kotlin
package com.example.clean.domain.base

sealed interface Result<out T> {
    data class Success<out T>(val data: T) : Result<T>
    data class Error(val exception: Throwable) : Result<Nothing>
    data object Loading : Result<Nothing>
}
```

### 3.2 Safe API Call Utility (`data` 모듈 내 정의)
Retrofit 호출 과정에서 발생할 수 있는 HTTP 에러, 네트워크 단절(IOException), 기기 에러 등을 catch하여 `Result` 형태로 안전하게 매핑해 줍니다.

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
        Result.Error(NetworkException("Network connection error. Please check your internet.", e))
    } catch (e: Exception) {
        Result.Error(e)
    }
}

class HttpException(val code: Int, message: String) : Exception("HTTP $code: $message")
class NetworkException(message: String, cause: Throwable) : Exception(message, cause)
```

### 3.3 FlowUseCase (`domain` 모듈 내 정의)
모든 UseCase가 일관성 있게 구현되도록 공통 인터페이스/추상 클래스를 미리 설계합니다. `Flow`와 `CoroutineDispatcher`를 기본 제공하여 비동기 데이터 흐름을 안전하게 다룹니다.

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

### 3.4 Presentation UI State 뼈대 (`presentation` 모듈 내 정의)
MVI 또는 MVVM 패턴 하에서 UI 상태를 예측 가능하게 관리하기 위한 `UiState` sealed interface를 구현합니다.

```kotlin
package com.example.clean.presentation.base

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<out T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
```

---

## 4. 실전 검증용 데모 기능 개발 계획

템플릿이 즉각 작동함을 증명하고 코드 스타일을 보여주기 위해 **GitHub User Search (깃허브 유저 검색 및 최근 검색기록 저장)** 기능을 실전 예제로 포함하여 구현합니다.

* **API 엔드포인트**: `https://api.github.com/search/users?q={query}`
* **로컬 캐싱**: Room Database를 사용하여 검색에 성공한 최근 검색 유저 키워드 저장
* **구현 흐름**:
  1. UI (`UserSearchScreen`): 유저 검색 입력창, 최근 검색어 리스트 및 결과 리스트 (Compose)
  2. `UserSearchViewModel`: Query를 받아 `SearchUsersUseCase` 실행 및 UI State 업데이트, 검색 기록 저장 UseCase 실행
  3. `SearchUsersUseCase`: UserRepository를 호출하여 검색 요청
  4. `UserRepositoryImpl`: GitHub API 호출 및 DTO -> Domain Entity 변환 후 Result 반환

---

## 5. 전체 생성 예정 파일 구조 (app/ 아래 위치)

* `app/local.properties` (Android SDK 바인딩)
* `app/gradle.properties` (빌드 옵션 설정)
* `app/settings.gradle.kts` (멀티 모듈 구조 선언)
* `app/build.gradle.kts` (최상위 빌드 설정)
* `app/gradle/libs.versions.toml` (Version Catalog)
* **`:domain` 모듈 (`app/domain/`)**
  * `app/domain/build.gradle.kts`
  * `app/domain/src/main/java/com/example/clean/domain/base/Result.kt`
  * `app/domain/src/main/java/com/example/clean/domain/model/GithubUser.kt`
  * `app/domain/src/main/java/com/example/clean/domain/repository/UserRepository.kt`
  * `app/domain/src/main/java/com/example/clean/domain/usecase/base/FlowUseCase.kt`
  * `app/domain/src/main/java/com/example/clean/domain/usecase/SearchUsersUseCase.kt`
  * `app/domain/src/test/java/com/example/clean/domain/usecase/SearchUsersUseCaseTest.kt`
* **`:data` 모듈 (`app/data/`)**
  * `app/data/build.gradle.kts`
  * `app/data/src/main/AndroidManifest.xml`
  * `app/data/src/main/java/com/example/clean/data/network/SafeApiCall.kt`
  * `app/data/src/main/java/com/example/clean/data/api/GithubApi.kt`
  * `app/data/src/main/java/com/example/clean/data/model/UserSearchResponse.kt`
  * `app/data/src/main/java/com/example/clean/data/model/UserDto.kt`
  * `app/data/src/main/java/com/example/clean/data/mapper/UserMapper.kt`
  * `app/data/src/main/java/com/example/clean/data/repository/UserRepositoryImpl.kt`
  * `app/data/src/main/java/com/example/clean/data/db/AppDatabase.kt`
  * `app/data/src/main/java/com/example/clean/data/db/SearchHistoryDao.kt`
  * `app/data/src/main/java/com/example/clean/data/db/SearchHistoryEntity.kt`
* **`:presentation` 모듈 (`app/presentation/`)**
  * `app/presentation/build.gradle.kts`
  * `app/presentation/src/main/AndroidManifest.xml`
  * `app/presentation/src/main/java/com/example/clean/presentation/base/UiState.kt`
  * `app/presentation/src/main/java/com/example/clean/presentation/viewmodel/UserSearchViewModel.kt`
  * `app/presentation/src/main/java/com/example/clean/presentation/ui/UserSearchScreen.kt`
  * `app/presentation/src/main/java/com/example/clean/presentation/ui/theme/Theme.kt`
  * `app/presentation/src/main/java/com/example/clean/presentation/base/BaseActivity.kt` (XML 과제 호환용 뼈대)
  * `app/presentation/src/main/java/com/example/clean/presentation/base/BaseFragment.kt` (XML 과제 호환용 뼈대)
  * `app/presentation/src/test/java/com/example/clean/presentation/viewmodel/UserSearchViewModelTest.kt`
* **`:app` 모듈 (`app/app/`)**
  * `app/app/build.gradle.kts`
  * `app/app/src/main/AndroidManifest.xml`
  * `app/app/src/main/java/com/example/clean/CleanApplication.kt`
  * `app/app/src/main/java/com/example/clean/MainActivity.kt`
  * `app/app/src/main/java/com/example/clean/di/AppModule.kt`

---

## 6. 검증 계획

1. **Gradle 빌드 및 동기화**: `app/gradlew build` 명령을 실행해 에러 없이 멀티 모듈이 컴파일되는지 확인합니다.
2. **단위 테스트 실행**: `domain` 및 `presentation` 모듈의 JUnit/MockK 단위 테스트가 모두 통과하는지 검증합니다.
