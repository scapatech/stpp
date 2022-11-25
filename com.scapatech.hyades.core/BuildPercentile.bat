del BuildPercentile.log
call :redirect >BuildPercentile.log 2>&1
exit /b

:redirect

REM ### SETTING UP VISUAL STUDIO CMD-LINE TOOLS
call "c:\Program Files (x86)\Microsoft Visual Studio\2017\Professional\VC\Auxiliary\Build\vcvars32.bat"

REM ### BUILD percentile.dll
cl "%SCAPA_DEV%\..\3rdParty5\sqlite-3.40\sqlite\ext\misc\percentile.c" -I "%SCAPA_DEV%\..\3rdParty5\sqlite-3.40\sqlite-amalgamation-3400000" -link -dll -out:runtime\percentile.dll

REM ### CLEANUP
cd runtime
del percentile.lib
del percentile.exp
cd ..
del percentile.obj

exit /b



