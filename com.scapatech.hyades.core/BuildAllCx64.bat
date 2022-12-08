del BuildAllCx64.log
call :redirect >BuildAllCx64.log 2>&1
exit /b

:redirect

REM ### SETTING UP VISUAL STUDIO CMD-LINE TOOLS
call "c:\Program Files (x86)\Microsoft Visual Studio\2017\Professional\VC\Auxiliary\Build\vcvars64.bat"

REM ### BUILDING THINLAUNCHER DLL ###
REM cd %SCAPA_DEV%\com.scapatech.generic.thinclient\c\thinclient_replay\Launcher
REM MIDL -Oi ThinLaunch.idl
REM nmake ThinLaunch.mk
REM copy ThinLaunch.dll ..\..\..\..\com.scapatech.hyades.core\applications\com.scapatech.generic.ThinClient\ThinLaunch.dll

REM cd %SCAPA_DEV%\com.scapatech.hyades.core

REM ### BUILDING CORE ###
REM msbuild ..\com.scapatech.installer\C\InstallerUtils.sln /p:Configuration=Release /p:Platform=Win32 /t:CustomActions:Rebuild
REM msbuild ..\com.scapatech.engine\C\Engine.sln /p:Configuration=Release /p:Platform=Win32 /t:system:Rebuild;statsys:Rebuild;component:Rebuild;statcomp:Rebuild;standard:Rebuild;engine:Rebuild;engineutils:Rebuild
msbuild ..\com.scapatech.utils\C\Utils.sln /p:Configuration=Release /p:Platform=x64 /t:RegAccess:Rebuild
REMmsbuild ..\com.scapatech.api\C\scapaapi.sln /p:Configuration=Release /p:Platform=Win32 /t:scapaapi:Rebuild
msbuild ..\com.scapatech.api\C\scapaapi.sln /p:Configuration=Release /p:Platform=x64 /t:scapaapi:Rebuild
REM msbuild ..\com.scapatech.utils\C\XenAppTool.sln /p:Configuration=Release /p:Platform=Win32 /t:XenApptool:Rebuild;XenAppToolExe:Rebuild
msbuild ..\com.scapatech.hyades.core\C\collator.sln /p:Configuration=Release /p:Platform=x64 /t:sniffconfig:Rebuild;sniffreg:Rebuild;sniffservice:Rebuild;sniffshare:Rebuild
REM msbuild ..\com.scapatech.hyades.core\C\stresser.sln /p:Configuration=Release /p:Platform=Win32 /t:SnapshotLauncher:Rebuild;TaskRunner:Rebuild;TestLauncher:Rebuild
REM msbuild ..\com.scapatech.hyades.core\C\ServiceInstaller\ServiceInstaller.sln /p:Configuration=Release /p:Platform=Win32 /t:ServiceInstaller:Rebuild
REM msbuild ..\com.scapatech.boost\scapaboost\scapaboost.sln /p:Configuration=Release /p:Platform=Win32 /t:scapaboost:Rebuild
msbuild ..\com.scapatech.boost\scapaboost\scapaboost.sln /p:Configuration=Release /p:Platform=x64 /t:scapaboost:Rebuild
REM msbuild ..\com.scapatech.helper\src\cpp\helper.sln /p:Configuration=Release /p:Platform=Win32 /t:scapa_helper:Rebuild

REM ### BUILDING CONNECTORS ###
REM msbuild ..\com.scapatech.generic.thinclient\c\thinclient.sln /p:Configuration=Release /p:Platform=Win32 /t:bbextern:Rebuild;ICAChannel:Rebuild;RDPChannel:Rebuild;repagent:Rebuild;replayer:Rebuild
msbuild ..\com.scapatech.generic.thinclient\c\thinclient.sln /p:Configuration=Release /p:Platform=x64 /t:bbextern:Rebuild;RDPChannel:Rebuild
REM msbuild ..\com.scapatech.generic.web\native\web.sln /p:Configuration=Release /p:Platform=Win32 /t:web:Rebuild
msbuild ..\com.scapatech.generic.web\native\web.sln /p:Configuration=Release /p:Platform=x64 /t:sniffservice:Rebuild
REM msbuild ..\com.scapatech.generic.http_1_1\src\C\http.sln /p:Configuration=Release /p:Platform=Win32 /t:http:Rebuild
REM msbuild ..\com.scapatech.java\src\cpp\JavaConnector.sln /p:Configuration=Release /p:Platform=Win32 /t:JavaConnector:Rebuild
REM msbuild ..\com.scapatech.generic.odbc\c\ODBC.sln /p:Configuration=Release /p:Platform=Win32 /t:odbc:Rebuild
REM msbuild ..\com.scapatech.microsoft.CommandLine\c\CommandLine.sln /p:Configuration=Release /p:Platform=Win32 /t:CommandClient:Rebuild

REM ### BUILD percentile.dll
cl "%SCAPA_DEV%\..\3rdParty5\sqlite-3.40\sqlite\ext\misc\percentile.c" -I "%SCAPA_DEV%\..\3rdParty5\sqlite-3.40\sqlite-amalgamation-3400000" -link -dll -out:runtime\percentile.dll

REM ### CLEANUP percentile.dll
cd runtime
del percentile.lib
del percentile.exp
cd ..
del percentile.obj


exit /b


exit /b



