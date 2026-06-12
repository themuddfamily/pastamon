@rem -----------------------------------------------------------------------
@rem Gradle startup script for Windows.
@rem
@rem This project pins Gradle 8.13 (see gradle/wrapper/gradle-wrapper.properties).
@rem The standard wrapper jar is not checked in; this script launches the
@rem already-provisioned 8.13 distribution from GRADLE_USER_HOME directly,
@rem falling back to Android Studio's bundled JBR when JAVA_HOME is unset.
@rem Regenerate the full wrapper anytime with: gradle wrapper
@rem -----------------------------------------------------------------------
@echo off
setlocal

@rem AGP requires JDK 17; the machine-level JAVA_HOME points at Java 8, so
@rem prefer Android Studio's bundled JBR whenever it is present.
if exist "C:\Program Files\Android\Android Studio\jbr\bin\java.exe" (
    set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"
)

set "GRADLE_DIST=%USERPROFILE%\.gradle\wrapper\dists\gradle-8.13-bin\5xuhj0ry160q40clulazy9h7d\gradle-8.13"

if not exist "%GRADLE_DIST%\bin\gradle.bat" (
    echo ERROR: Gradle 8.13 distribution not found at %GRADLE_DIST%
    echo Open the project in Android Studio once to provision it, or install Gradle 8.13.
    exit /b 1
)

call "%GRADLE_DIST%\bin\gradle.bat" %*
endlocal
