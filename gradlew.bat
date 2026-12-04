@echo off
set APP_HOME=%~dp0
java -Dcellradar.project.dir="%APP_HOME%" -classpath "%APP_HOME%gradle\wrapper\gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain %*
exit /b %ERRORLEVEL%
