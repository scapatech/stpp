del BuildAllC.log
call :redirect >BuildAllC.log 2>&1
exit /b

:redirect

REM ### SETTING UP VISUAL STUDIO CMD-LINE TOOLS
call "c:\Program Files (x86)\Microsoft Visual Studio\2017\Professional\VC\Auxiliary\Build\vcvars32.bat"

REM ### BUILDING THINLAUNCHER DLL ###
REM cd %SCAPA_DEV%\com.scapatech.generic.thinclient\c\thinclient_replay\Launcher
REM MIDL -Oi ThinLaunch.idl
REM nmake ThinLaunch.mk
REM copy ThinLaunch.dll ..\..\..\..\com.scapatech.hyades.core\applications\com.scapatech.generic.ThinClient\ThinLaunch.dll

REM cd %SCAPA_DEV%\com.scapatech.hyades.core

REM ### BUILDING CORE ###
msbuild ..\com.scapatech.installer\C\InstallerUtils.sln /p:Configuration=Release /p:Platform=Win32 /t:CustomActions:Rebuild
msbuild ..\com.scapatech.engine\C\Engine.sln /p:Configuration=Release /p:Platform=Win32 /t:system:Rebuild;statsys:Rebuild;component:Rebuild;statcomp:Rebuild;standard:Rebuild;engine:Rebuild;engineutils:Rebuild
msbuild ..\com.scapatech.utils\C\Utils.sln /p:Configuration=Release /p:Platform=Win32 /t:RegAccess:Rebuild;dllmove:Rebuild;launcher:Rebuild
msbuild ..\com.scapatech.api\C\scapaapi.sln /p:Configuration=Release /p:Platform=Win32 /t:scapaapi:Rebuild
msbuild ..\com.scapatech.utils\C\XenAppTool.sln /p:Configuration=Release /p:Platform=Win32 /t:XenApptool:Rebuild;XenAppToolExe:Rebuild
msbuild ..\com.scapatech.hyades.core\C\collator.sln /p:Configuration=Release /p:Platform=Win32 /t:sniffconfig:Rebuild;sniffreg:Rebuild;sniffservice:Rebuild;sniffshare:Rebuild
msbuild ..\com.scapatech.hyades.core\C\stresser.sln /p:Configuration=Release /p:Platform=Win32 /t:SnapshotLauncher:Rebuild;TaskRunner:Rebuild;TestLauncher:Rebuild
REM msbuild ..\com.scapatech.hyades.core\C\stresser.sln /p:Configuration=Release /p:Platform=Win32 /t:Scapa PO Interface:Rebuild;Scapa Performance Object DLL:Rebuild;Scapa Performance Object Installer:Rebuild
msbuild ..\com.scapatech.hyades.core\C\ServiceInstaller\ServiceInstaller.sln /p:Configuration=Release /p:Platform=Win32 /t:ServiceInstaller:Rebuild
msbuild ..\com.scapatech.boost\scapaboost\scapaboost.sln /p:Configuration=Release /p:Platform=Win32 /t:scapaboost:Rebuild
msbuild ..\com.scapatech.helper\src\cpp\helper.sln /p:Configuration=Release /p:Platform=Win32 /t:scapa_helper:Rebuild

REM ### BUILDING CONNECTORS ###
REM msbuild ..\com.scapatech.generic.thinclient\c\thinclient.sln /p:Configuration=Release /p:Platform=Win32 /t:bbextern:Rebuild;ICAChannel:Rebuild;RDPChannel:Rebuild;repagent:Rebuild;replayer:Rebuild
msbuild ..\com.scapatech.generic.thinclient\c\thinclient.sln /p:Configuration=Release /p:Platform=Win32 /t:bbextern:Rebuild;ICAChannel:Rebuild;RDPChannel:Rebuild;repagent:Rebuild;replayer:Rebuild
REM msbuild ..\com.scapatech.generic.thinclient\c\thinclient.sln /p:Configuration=ReleaseXP /t:repagent
REM msbuild ..\com.scapatech.generic.thinclient\c\thinclient.sln /p:Configuration=Release /p:Platform=x64 /t:bbextern:Rebuild;RDPChannel:Rebuild
msbuild ..\com.scapatech.generic.web\native\web.sln /p:Configuration=Release /p:Platform=Win32 /t:web:Rebuild;sniffservice:Rebuild
msbuild ..\com.scapatech.generic.http_1_1\src\C\http.sln /p:Configuration=Release /p:Platform=Win32 /t:http:Rebuild
msbuild ..\com.scapatech.java\src\cpp\JavaConnector.sln /p:Configuration=Release /p:Platform=Win32 /t:JavaConnector:Rebuild
msbuild ..\com.scapatech.generic.odbc\c\ODBC.sln /p:Configuration=Release /p:Platform=Win32 /t:odbc:Rebuild
msbuild ..\com.scapatech.microsoft.CommandLine\c\CommandLine.sln /p:Configuration=Release /p:Platform=Win32 /t:CommandClient:Rebuild
REM msbuild ..\com.scapatech.scapapapi\c\scapapapi.sln /p:Configuration=Release /p:Platform=Win32 /t:scapapapi:Rebuild

REM ### BUILDING AGENTS ###
REM msbuild ..\com.scapatech.datacollection\native\DataCollection.sln /p:Configuration=Release /p:Platform=Win32 /t:DCProxy:Rebuild;LibraryProxy:Rebuild

REM ### BUILD percentile.dll
cl "%SCAPA_DEV%\..\3rdParty5\sqlite-3.40\sqlite\ext\misc\percentile.c" -I "%SCAPA_DEV%\..\3rdParty5\sqlite-3.40\sqlite-amalgamation-3400000" -link -dll -out:runtime\percentile.dll

REM ### CLEANUP percentile.dll
cd runtime
del percentile.lib
del percentile.exp
cd ..
del percentile.obj


exit /b



