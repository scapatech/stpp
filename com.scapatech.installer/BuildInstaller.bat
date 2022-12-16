REM Started

REM Cleaning build directories
del tmp\compiled\*.wixobj

REM Compiling WiX source files
"%WIX%bin\candle.exe" -ext WixUtilExtension wix\Scapa.wxs wix\platform\*.wxs wix\plugins\*.wxs wix\applications\*.wxs -out tmp\compiled\

REM Linking WiX object files
"%WIX%bin\light.exe" -ext WixUIExtension -ext WixUtilExtension tmp\compiled\*.wixobj -cultures:en-us -loc wix\Scapa_en-us.wxl -out "%SCAPA_DEV%\..\builds\3.5.0.101\Scapa_TPP_3-5-0-101_20221215_2341.msi" -pdbout "..\pdbs\ScapaInstaller.wixpdb"

del tmp\compiled\*.wixobj

"%WIX%bin\candle.exe" -ext WixUtilExtension -ext WixBalExtension wix\ScapaBurn.wxs -out tmp\compiled\

"%WIX%bin\light.exe" -ext WixUtilExtension -ext WixBalExtension tmp\compiled\ScapaBurn.wixobj -cultures:en-us -loc wix\Scapa_en-us.wxl -out "%SCAPA_DEV%\..\builds\3.5.0.101\Scapa_TPP_3-5-0-101_20221215_2341.exe"

del tmp\compiled\*.wixobj