del CleanAllCx64.log
call :redirect >CleanAllCx64.log 2>&1
exit /b

:redirect

REM ### SETTING UP VISUAL STUDIO 2017 CMD-LINE TOOLS
call "c:\Program Files (x86)\Microsoft Visual Studio\2017\Professional\VC\Auxiliary\Build\vcvars64.bat"

REM ### CLEANING CORE ###
REM msbuild ..\com.scapatech.installer\C\InstallerUtils.sln /p:Configuration=Release /p:Platform=Win32 /t:CustomActions:Clean
REM msbuild ..\com.scapatech.engine\C\Engine.sln /p:Configuration=Release /p:Platform=Win32 /t:system:Clean;statsys:Clean;component:Clean;statcomp:Clean;standard:Clean;engine:Clean;engineutils:Clean
REM msbuild ..\com.scapatech.utils\C\Utils.sln /p:Configuration=Release /p:Platform=Win32 /t:RegAccess:Clean;dllmove:Clean;launcher:Clean
REM msbuild ..\com.scapatech.api\C\scapaapi.sln /p:Configuration=Release /p:Platform=Win32 /t:scapaapi:Clean
REM msbuild ..\com.scapatech.utils\C\XenAppTool.sln /p:Configuration=Release /p:Platform=Win32 /t:XenApptool:Clean;XenAppToolExe:Clean
REM msbuild ..\com.scapatech.hyades.core\C\collator.sln /p:Configuration=Release /p:Platform=Win32 /t:sniffconfig:Clean;sniffreg:Clean;sniffservice:Clean;sniffshare:Clean
REM msbuild ..\com.scapatech.hyades.core\C\stresser.sln /p:Configuration=Release /p:Platform=Win32 /t:SnapshotLauncher:Clean;TaskRunner:Clean;TestLauncher:Clean
REM msbuild ..\com.scapatech.hyades.core\C\stresser.sln /p:Configuration=Release /p:Platform=Win32 /t:Scapa PO Interface:Clean;Scapa Performance Object DLL:Clean;Scapa Performance Object Installer:Clean
REM msbuild ..\com.scapatech.hyades.core\C\ServiceInstaller\ServiceInstaller.sln /p:Configuration=Release /p:Platform=Win32 /t:ServiceInstaller:Clean
REM msbuild ..\com.scapatech.boost\scapaboost\scapaboost.sln /p:Configuration=Release /p:Platform=Win32 /t:scapaboost:Clean
REM msbuild ..\com.scapatech.helper\src\cpp\helper.sln /p:Configuration=Release /p:Platform=Win32 /t:scapa_helper:Clean

REM ### CLEANING CONNECTORS ###
REM msbuild ..\com.scapatech.generic.thinclient\c\thinclient.sln /p:Configuration=Release /p:Platform=Win32 /t:bbextern:Clean;ICAChannel:Clean;RDPChannel:Clean;repagent:Clean;replayer:Clean
REM msbuild ..\com.scapatech.generic.thinclient\c\thinclient.sln /p:Configuration=ReleaseXP /t:repagent
msbuild ..\com.scapatech.generic.thinclient\c\thinclient.sln /p:Configuration=Release /p:Platform=x64 /t:bbextern:Clean;RDPChannel:Clean
REM msbuild ..\com.scapatech.generic.web\native\web.sln /p:Configuration=Release /p:Platform=Win32 /t:web:Clean;sniffservice:Clean
REM msbuild ..\com.scapatech.generic.http_1_1\src\C\http.sln /p:Configuration=Release /p:Platform=Win32 /t:http:Clean
REM msbuild ..\com.scapatech.java\src\cpp\JavaConnector.sln /p:Configuration=Release /p:Platform=Win32 /t:JavaConnector:Clean
REM msbuild ..\com.scapatech.generic.odbc\c\ODBC.sln /p:Configuration=Release /p:Platform=Win32 /t:odbc:Clean
REM msbuild ..\com.scapatech.microsoft.CommandLine\c\CommandLine.sln /p:Configuration=Release /p:Platform=Win32 /t:CommandClient:Clean
REM msbuild ..\com.scapatech.scapapapi\c\scapapapi.sln /p:Configuration=Release /p:Platform=Win32 /t:scapapapi:Clean

REM ### CLEANING AGENTS ###
REM msbuild ..\com.scapatech.datacollection\native\DataCollection.sln /p:Configuration=Release /p:Platform=Win32 /t:DCProxy:Clean;LibraryProxy:Clean
exit /b



