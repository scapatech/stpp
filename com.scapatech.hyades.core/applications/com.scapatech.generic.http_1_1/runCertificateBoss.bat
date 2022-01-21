REM
REM	Set the values in the section below before running this script.
REM

REM Installer updates the following
set JAVA_HOME=C:\j2sdk1.4.2_08
set SCAPA_HOME=C:\WORKING\ECLIPSE\BUILD_3_1
set SCAPA_VERSION=
set HYADES_VERSION=
set ECLIPSE_PLUGINS_HOME=C:\eclipse\plugins
REM end of installer update

set ECLIPSE_JFACE_VERSION=3.0.2
set ECLIPSE_UI_WORKBENCH_VERSION=3.0.2
set ECLIPSE_SWT_VERSION=3.0.2
set ECLIPSE_CORE_RUNTIME_VERSION=3.0.2
set ECLIPSE_OSGI_VERSION=3.0.1
set ECLIPSE_SUI_VERSION=3.2.0

REM
REM	Development classes added to classpath.
REM
set SCAPA_CLASSPATH=%SCAPA_HOME%\com.scapatech.generic.http_1_1\bin
set SCAPA_CLASSPATH=%SCAPA_CLASSPATH%;%SCAPA_HOME%\com.scapatech.sdom%SCAPA_VERSION%\bin
set SCAPA_CLASSPATH=%SCAPA_CLASSPATH%;%SCAPA_HOME%\com.scapatech.utils%SCAPA_VERSION%\bin
set SCAPA_CLASSPATH=%SCAPA_CLASSPATH%;%SCAPA_HOME%\com.scapatech.hyades.core%SCAPA_VERSION%\bin
set SCAPA_CLASSPATH=%SCAPA_CLASSPATH%;%SCAPA_HOME%\org.eclipse.hyades.statistical.ui%HYADES_VERSION%\bin

REM
REM	Scapa JARs added to classpath.
REM
set SCAPA_CLASSPATH=%SCAPA_CLASSPATH%;%SCAPA_HOME%\com.scapatech.hyades.core%SCAPA_VERSION%\applications\com.scapatech.generic.http_1_1\http.jar
set SCAPA_CLASSPATH=%SCAPA_CLASSPATH%;%SCAPA_HOME%\com.scapatech.sdom%SCAPA_VERSION%\runtime\sdom.jar
set SCAPA_CLASSPATH=%SCAPA_CLASSPATH%;%SCAPA_HOME%\com.scapatech.utils%SCAPA_VERSION%\runtime\utils.jar
set SCAPA_CLASSPATH=%SCAPA_CLASSPATH%;%SCAPA_HOME%\com.scapatech.hyades.core%SCAPA_VERSION%\runtime\scapa.jar
set SCAPA_CLASSPATH=%SCAPA_CLASSPATH%;%SCAPA_HOME%\org.eclipse.hyades.statistical.ui%HYADES_VERSION%\statistical_ui.jar

REM
REM	JSSE JARs added to classpath.
REM
set SCAPA_CLASSPATH=%SCAPA_CLASSPATH%;%SCAPA_HOME%\com.scapatech.hyades.core%SCAPA_VERSION%\runtime\jsse.jar
set SCAPA_CLASSPATH=%SCAPA_CLASSPATH%;%SCAPA_HOME%\com.scapatech.hyades.core%SCAPA_VERSION%\runtime\jnet.jar
set SCAPA_CLASSPATH=%SCAPA_CLASSPATH%;%SCAPA_HOME%\com.scapatech.hyades.core%SCAPA_VERSION%\runtime\jcert.jar

REM
REM	Eclipse JARs added to classpath.
REM
set SCAPA_CLASSPATH=%SCAPA_CLASSPATH%;%ECLIPSE_PLUGINS_HOME%\org.eclipse.jface_%ECLIPSE_JFACE_VERSION%\jface.jar
set SCAPA_CLASSPATH=%SCAPA_CLASSPATH%;%ECLIPSE_PLUGINS_HOME%\org.eclipse.ui.workbench_%ECLIPSE_UI_WORKBENCH_VERSION%\workbench.jar
set SCAPA_CLASSPATH=%SCAPA_CLASSPATH%;%ECLIPSE_PLUGINS_HOME%\org.eclipse.swt.win32_%ECLIPSE_SWT_VERSION%\ws\win32\swt.jar
set SCAPA_CLASSPATH=%SCAPA_CLASSPATH%;%ECLIPSE_PLUGINS_HOME%\org.eclipse.core.runtime_%ECLIPSE_CORE_RUNTIME_VERSION%\runtime.jar
set SCAPA_CLASSPATH=%SCAPA_CLASSPATH%;%ECLIPSE_PLUGINS_HOME%\org.eclipse.osgi_%ECLIPSE_OSGI_VERSION%\osgi.jar
set SCAPA_CLASSPATH=%SCAPA_CLASSPATH%;%ECLIPSE_PLUGINS_HOME%\org.eclipse.hyades.statistical.ui_%ECLIPSE_SUI_VERSION%\statistical_ui.jar

"%JAVA_HOME%\bin\java.exe" -Dscapa.root="%SCAPA_HOME%\com.scapatech.hyades.core%SCAPA_VERSION%" -classpath "%SCAPA_CLASSPATH%" com.scapatech.collator.http_1_1.CertificateBossFrame