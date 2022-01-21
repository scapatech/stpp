cd /d %SCAPA_DEV%
"%SCAPA_INST%eclipse\jre\bin\java.exe" -Dscapa.root="%SCAPA_DEV%\com.scapatech.hyades.core"  -cp "%SCAPA_DEV%\com.scapatech.utils\bin;%SCAPA_DEV%\com.scapatech.sdom\bin;%SCAPA_DEV%\com.scapatech.hyades.core\runtime\xml.jar;%SCAPA_DEV%\com.scapatech.hyades.core\runtime\jaxp.jar;%SCAPA_DEV%\com.scapatech.hyades.core\runtime\crimson.jar" com.scapatech.utils.license.ApplicationCRC
