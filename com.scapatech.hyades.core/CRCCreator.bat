cd /d %SCAPA_DEV%
"%SCAPA_DEV%\..\3rdParty\jre8\bin\java.exe" -Dscapa.root="%SCAPA_DEV%\com.scapatech.hyades.core"  -cp "%SCAPA_DEV%\com.scapatech.utils\bin;%SCAPA_DEV%\com.scapatech.sdom\bin" com.scapatech.utils.license.ApplicationCRC
