@ECHO OFF
SET XENAPP_TOOL_DIR=%SCAPA_ROOT%..\com.scapatech.utils_5.0.1\runtime\utils.jar
SET APACHE_HTTP_CLIENT_DIR=%SCAPA_ROOT%runtime
"%SCAPA_ROOT%applications\com.scapatech.java\jre\bin\java" -classpath "%XENAPP_TOOL_DIR%;%APACHE_HTTP_CLIENT_DIR%\commons-codec-1.4.jar;%APACHE_HTTP_CLIENT_DIR%\commons-logging-1.1.1.jar;%APACHE_HTTP_CLIENT_DIR%\httpclient-4.1.2.jar;%APACHE_HTTP_CLIENT_DIR%\httpclient-cache-4.1.2.jar;%APACHE_HTTP_CLIENT_DIR%\httpcore-4.1.2.jar;%APACHE_HTTP_CLIENT_DIR%\httpmime-4.1.2.jar" com.scapatech.utils.xentool.ScapaXenTool %*