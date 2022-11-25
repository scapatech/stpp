@ECHO OFF
set SCAPA_VERSION = "5.0.1"
set SCAPA_DEV = "c:\working\tpp"
"%SCAPA_INST%eclipse\jre\bin\java.exe" -cp "%SCAPA_DEV%\com.scapatech.hyades.core\runtime\commons-codec-1.15.jar;%SCAPA_DEV%\com.scapatech.utils\bin;%SCAPA_INST%scapatools\eclipse\plugins\com.scapatech.hyades.core_%SCAPA_VERSION%\runtime\commons-codec-1.15.jar;%SCAPA_INST%scapatools\eclipse\plugins\com.scapatech.utils_%SCAPA_VERSION%\runtime\utils.jar" com.scapatech.utils.crypto.CryptoUtility %*