Project com.scapatech.boost contains c++ code within a VS 2003 project to build the Scapa MFC library - scapaboost.dll.

scapaboost.dll provides a gateway to various functionality in the boost (www.boost.org) libraries (version 1.55.0). At time of writing it is initially being used to provide access to boost's regular expression functionality.

For Scapa distribution, scapaboost.dll should be installed to "%SCAPA_ROOT%runtime/scapaboost.dll".
 
To build scapaboost.dll, scapaboost.vcproj needs boost to be installed to "C:\Program Files\boost\boost_1_55_0". This is where it expects to find header files.

scapaboost.vcproj also needs the compiled boost library ("C:\Program Files\boost\boost_1_55_0\bin.v2\libs\regex\build\msvc-7.1\release\link-static\runtime-link-static\threading-multi\libboost_regex-vc71-mt-s-1_55.lib").

There are various compiled boost libraries available, but the specific one you link to depends on the scapaboost.vcproj options selected. In this case a multi-threaded dynamic library, with MFC statically loaded.

Tip 1 : the compiled boost library can be rebuild by running the boost tool; b2.exe, as in the following command...

	C:\Program Files\boost\boost_1_55_0>b2 toolset=msvc --with-regex --build-type=complete stage

It requires that MS VisualStudio 2003 .Net (or later?) is installed.

Tip 2 : if the boost libraries have been freshly installed, you may need to run "C:\Program Files\boost\boost_1_55_0\bootstrap.bat" to actually create b2.exe (and bjam.exe).


ScapaBoost Update 12 June 2014 (Build 3.3.2.69 onwards).
-----------------------------------------------------------

scapaboost.dll has been extended to also provide gzip/gunzip functionality.

scapaboost.vcproj now also requires additional compiled boost libraries for 'iostreams' and 'zlib'...

	C:\Program Files\boost\boost_1_55_0\bin.v2\libs\iostreams\build\msvc-7.1\release\link-static\runtime-link-static\threading-multi\libboost_iostreams-vc71-mt-s-1_55.lib
	C:\Program Files\boost\boost_1_55_0\bin.v2\standalone\zlib\msvc-7.1\release\link-static\runtime-link-static\threading-multi\libboost_zlib-vc71-mt-s-1_55.lib
	
These libraries can be rebuilt by running the boost tool; b2.exe, as follows...

	C:\Program Files\boost\boost_1_55_0>b2 toolset=msvc --with-iostreams --build-type=complete stage "-sNO_ZLIB=0" "-sZLIB_SOURCE=c:\PROGRA~1\boost\zlib-1.2.8"
	
NB: the zlib source will also have to be available, as referenced by the "-sZLIB_SOURCE=..." command-line arg.
