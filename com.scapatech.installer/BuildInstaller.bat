REM Started

REM Cleaning build directories
del tmp\compiled\*.wixobj

REM Compiling WiX source files
"%WIX%bin\candle.exe" -ext WixUtilExtension wix\Scapa.wxs wix\platform\*.wxs wix\plugins\*.wxs wix\applications\*.wxs -out tmp\compiled\

REM Linking WiX object files
"%WIX%bin\light.exe" -ext WixUIExtension -ext WixUtilExtension tmp\compiled\*.wixobj -cultures:en-us -loc wix\Scapa_en-us.wxl -out "%SCAPA_DEV%\..\builds\3.3.2.136\Scapa_TPP_3-3-2-136_20220121_1638.msi" -pdbout "..\pdbs\ScapaInstaller.wixpdb"

del tmp\compiled\*.wixobj

"%WIX%bin\candle.exe" -ext WixUtilExtension -ext WixBalExtension wix\ScapaBurn.wxs -out tmp\compiled\

"%WIX%bin\light.exe" -ext WixUtilExtension -ext WixBalExtension tmp\compiled\ScapaBurn.wixobj -cultures:en-us -loc wix\Scapa_en-us.wxl -out "%SCAPA_DEV%\..\builds\3.3.2.136\Scapa_TPP_3-3-2-136_20220121_1638.exe"

del tmp\compiled\*.wixobj