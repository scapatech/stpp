@echo off

cd c:\abbot-0.12.2
set CP="c:\abbot-0.12.2\lib\abbot.jar"
set ABBOTCLASSPATH="c:\program files\scapa\applications\com.scapatech.generic.thinclient\ScapaJava.jar"
javaw -cp %ABBOTCLASSPATH%;%CP% junit.extensions.abbot.ScriptFixture %1 %2 %3 %4 %5
