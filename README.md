# Scapa Test And Performance Platform

Scapa Test And Performance Platform (STPP) is a Windows-based, load-testing and automation platform.

## History

All releases of STPP from version 3.5.0.1 in July 2022 to 3.5.0.21 in April 2025, were built from this codebase.

## Contents

STPP comprises source-code for multiple logical 'components', each consisting of multiple assemblies, all of which, once built, are combined into a single STPP Installer for Windows.

| Component | Description | Platform | Projects |
| --- | --- | --- | --- |
| Scapa Engine | A programmable, distributable load-testing engine that is massively-parallel, runtime-interactive, super-efficient, and low-footprint. | C | com.scapatech.engine |
| Scapa Controller | A headless mid-tier/service that provides a managed Workspace and access to the Scapa Engine via a network protocol. | Java | com.scapatech.controller |
| Scapa API | A dynamic-link-library that communicates with the Scapa Controller (via its network protocol) and provides access to it's funtionality as a rich set of easy-to-use functions. | C++ | com.scapatech.api |
| Scapa JAPI | A Java wrapper around the Scapa API allowing it to be invoked from Java programs. | Java | com.scapatech.api |
| Scapa API Connector | Allows STPP to manifest each test-user's runtime activity as an extended Scapa API transaction. | C/C++ and Java | com.scapatech.hyades.core,  <br>com.scapatech.api, <br>com.scapatech.scapapapi |
| ThinClient Connector | Allows STPP to manifest each test-user's runtime activity as the controlled and monitored execution of an arbitrary external Script within a controlled/monitored RDP or ICA session. | C/C++ and Java | com.scapatech.hyades.core,  <br>com.scapatech.generic.ThinClient, <br>com.scapatech.bbextern |
| Web Connector | Allows STPP to capture, mediate and replay each test-users behaviour as an extended HTTPS transaction. | C/C++ and Java | com.scapatech.hyades.core,  <br>com.scapatech.generic.Web |
| CommandLine Connector | Allows STPP to manifest each test-user's runtime activity as a sequence of Windows Command executions. | C/C++ | com.scapatech.hyades.core,  <br>com.scapatech.microsoft.CommandLine |
| Scapa Console | A universal STPP GUI that uses the Scapa JAPI to navigate, present, control, and monitor the contents of the Scapa Controller's Workspace. | Eclipse RCP | com.scapatech.console |
| Scapa Installer | An installer program that installs all the other Components onto a Windows machine. | Wix | com.scapatech.installer, <br>com.scapatech.product |

> Note 1: the projects `com.scapatech.boost`, `com.scapatech.helper`, `com.scapatech.sdom`, `com.scapatech.testeditor`, `com.scapatech.ui`, and `com.scapatech.utils` contain general-purpose/re-usable code. They are used/required by various Components.

> Note 2: the projects `com.scapatech.sgi` and `com.scapatech.testbench` are not currently part of STPP. They are un-used and un-necessary.

## Create an STPP Development Environment

### Overview
The foundation of an STPP develop/build/deploy environment is a Windows 11/10 64-bit machine, with Eclipse IDE for Java Developers 4.8.0, Microsoft Visual Studio 2017, and the Wix Toolset.

All STPP source code is distributed amongst a collection of sibling projects, all of which are _Eclipse_ Projects, meaning they are designed to be opened by the Eclipse IDE for Java Developers.

Some of the projects also contain one or more Visual Studio solutions.

### Create `SCAPA_DEV` Environment
All build and deployment dependencies depend, where necessary, on an environment variable called `SCAPA_DEV`, whose value is the path to the parent directory of the projects.

If using git, then `SCAPA_DEV` corresponds to the root directory of the local git repository.

When the Eclipse IDE is launched, to develop STPP, `SCAPA_DEV` will be its Workspace.

Many projects require 3rd-party software and expect to find it relative to `SCAPA_DEV`, specifically in a folder called `3rdParty` that is a sibling of `SCAPA_DEV`, e.g...

>1. Create Directory: `C:\scapa\dev`  
>2. Create Directory: `C:\scapa\3rdParty`  
>3. Create Environment Variable: `SCAPA_DEV=C:\scapa\dev`  

### Download STPP Source Code

Download and install [Git](https://git-scm.com/downloads) and then use Git Bash to clone the stpp repository into `SCAPA_DEV`, e.g...
>$ cd c:/scapa  
>$ git clone https://github.com/scapatech/stpp dev

If stpp is cloned correctly this path will be valid...

> %SCAPA_DEV%\\com.scapatech.api\\.project

### Download STPP 3rd-Party Helper
A convenient collection of 3rd-party binaries and source code, necessary to fully build STPP.

Download [STPP3PHelper.zip](https://github.com/scppatechnologies/stpp/releases/STPP3PHelper.zip) and extract it into the `3rdParty` directory such that this path is valid...

> %SCAPA_DEV%\\..\3rdParty\abbot\abbot.jar

#### Copy Certain 3rd-Party Binaries to `SCAPA_DEV`
Various 3rd-Party binary files must be copied into specific project folders in the 'SCAPA_DEV' directory.

| Description | Files | From | To |
| --- | --- | --- |  -- |
| Apache <br>Java<br>Client | `commons-codec-1.15.jar`, `commons-logging-1.2.jar`, `httpclient-4.5.13.jar`, `httpclient-cache-4.5.13.jar`, `httpcore-4.4.15.jar`, `httpmime-4.5.13.jar`, `jna-5.12.1.jar`, `jna-platform-5.12.1.jar` | %SCAPA_DEV%\\..\3rdParty\apache | %SCAPA_DEV%\\com.scapatech.hyades.core\runtime |
| Bouncy<br>Castle | `bcpkix-jdk18on-172.jar`, `bcprov-ext-jdk18on-172.jar`, `bcprov-jdk18on-172.jar`, `bctls-jdk18on-172.jar`, and `bcutil-jdk18on-172.jar` |  %SCAPA_DEV%\\..\3rdParty\bouncycastle | %SCAPA_DEV%\\com.scapatech.hyades.core\runtime |
| d3 | `d3.min.js` | %SCAPA_DEV%\\..\3rdParty\d3 | %SCAPA_DEV%\\com.scapatech.hyades.core\runtime |
| NSS | `freebl3.dll`, `nspr4.dll`, `nss3.dll`, `nssckbi.dll`, `nssdbm3.dll`, `nssutil3.dll`, `plc4.dll`, `plds4.dll`, `smime3.dll`, `softokn3.dll`, `sqlite3.dll`, and `ssl3.dll` | %SCAPA_DEV%\\..\3rdParty\nss-3.84\dist\WIN954.0_OPT.OBJ\lib | %SCAPA_DEV%\\com.scapatech.hyades.core\runtime |
| | `certutil.exe` | %SCAPA_DEV%\\..\3rdParty\nss-3.84\dist\WIN954.0_OPT.OBJ\bin | %SCAPA_DEV%\\com.scapatech.hyades.core\runtime |
| Sqlite | `sqlite-jdbc-3.42.0.0.jar` | %SCAPA_DEV%\\..\3rdParty\sqlite-jdbc | %SCAPA_DEV%\\com.scapatech.utils\runtime |
| | `percentile.dll` | %SCAPA_DEV%\\..\3rdParty\sqlite-jdbc | %SCAPA_DEV%\\com.scapatech.hyades.core\runtime |
| Sun XML<br>Parser | `comsunxml.jar` | %SCAPA_DEV%\\..\3rdParty\sun | %SCAPA_DEV%\\com.scapatech.sdom\runtime |

### Download Java Runtime Environment 1.8 (32-bit)
The JRE is used to run the Eclipse IDE for developing STPP and is also distributed in the STPP Installer.

Download [jre-8u162-windows-i586.tar.gz](https://www.oracle.com/uk/java/technologies/javase/javase8-archive-downloads.html#license-lightbox) from oracle.com, extract it into the `3rdParty` directory, and rename its root directory from `jre1.8.0_162` to `jre8`, such that this path is valid...

> %SCAPA_DEV%\\..\3rdParty\jre8\bin\javaw.exe

### Download Eclipse IDE for Java Developers 4.8.0 (32-bit)
The Eclipse IDE for Java Developers is used to develop all STPP source projects. A sub-set of it (enough to support Eclipse RCP) is distributed in the STPP installer..

Download [eclipse-java-photon-R-win32.zip](https://www.eclipse.org/downloads/packages/release/photon/r/eclipse-ide-java-developers) from eclipse.org and extract it into the `3rdParty` directory such that this path is valid...

> %SCAPA_DEV%\\..\3rdParty\eclipse\eclipse.exe

#### Configure Eclipse IDE to use JRE 8
Configure Eclipse to use JRE 8 by modifying it's `eclipse.ini` file; adding in the `-vm` switch, just before the `-vmargs` switch, e.g...

>...  
>--launcher.appendVmargs  
>-vm  
>c:/scapa/3rdParty/jre8/bin/javaw.exe  
>-vmargs  
>-Dosgi.requiredJavaVersion=1.8  
>...

Launch the Eclipse IDE (via `eclipse.exe`), choosing `SCAPA_DEV` as the Workspace when prompted.

#### Install Eclipse Plugin Development Tools
These tools will help the IDE resolve inter-project dependencies when auto-building all the Java projects.

Within the Eclipse IDE, use the `Help -> Install New Software...` menu to install `Eclipse Plugin Development Tools`.

An Eclipse restart will be required on completion.

#### Add all Projects to the Eclipse Workspace
Within the Eclipse IDE, use the `File -> New -> Project` menu to add all the STPP projects to the Workspace, one at a time.

All projects should be added as `Java Projects`, apart from 3 (`com.scapatech.boost`, `com.scapatech.hyades.core`, and `com.scapatech.product`), which should be added as `General Projects`.

Specify the name of each *new* project to match the name of its corresponding directory in `SCAPA_DEV`.

Note: The projects  `com.scapatech.sgi` and `com.scapatech.testbench` are currently un-used and do not need to be added to the Workspace. 

### Install Microsoft Visual Studio 2017
Visual Studio is used to develop and build all of STPP's C/C++ code.  

  *Install Workloads*
  
    * Universal Windows Platform developm# Scapa Test And Performance Platform

Scapa Test And Performance Platform (STPP) is a Windows-based, load-testing and automation platform.

## History

All releases of STPP from version 3.5.0.1 in July 2022 to 3.5.0.21 in April 2025, were built from this codebase.

## Contents

STPP comprises source-code for multiple logical 'components', each consisting of multiple assemblies, all of which, once built, are combined into a single STPP Installer for Windows.

| Component | Description | Platform | Projects |
| --- | --- | --- | --- |
| Scapa Engine | A programmable, distributable load-testing engine that is massively-parallel, runtime-interactive, super-efficient, and low-footprint. | C | com.scapatech.engine |
| Scapa Controller | A headless mid-tier/service that provides a managed Workspace and access to the Scapa Engine via a network protocol. | Java | com.scapatech.controller |
| Scapa API | A dynamic-link-library that communicates with the Scapa Controller (via its network protocol) and provides access to it's funtionality as a rich set of easy-to-use functions. | C++ | com.scapatech.api |
| Scapa JAPI | A Java wrapper around the Scapa API allowing it to be invoked from Java programs. | Java | com.scapatech.api |
| Scapa API Connector | Allows STPP to manifest each test-user's runtime activity as an extended Scapa API transaction. | C/C++ and Java | com.scapatech.hyades.core,  <br>com.scapatech.api, <br>com.scapatech.scapapapi |
| ThinClient Connector | Allows STPP to manifest each test-user's runtime activity as the controlled and monitored execution of an arbitrary external Script within a controlled/monitored RDP or ICA session. | C/C++ and Java | com.scapatech.hyades.core,  <br>com.scapatech.generic.ThinClient, <br>com.scapatech.bbextern |
| Web Connector | Allows STPP to capture, mediate and replay each test-users behaviour as an extended HTTPS transaction. | C/C++ and Java | com.scapatech.hyades.core,  <br>com.scapatech.generic.Web |
| CommandLine Connector | Allows STPP to manifest each test-user's runtime activity as a sequence of Windows Command executions. | C/C++ | com.scapatech.hyades.core,  <br>com.scapatech.microsoft.CommandLine |
| Scapa Console | A universal STPP GUI that uses the Scapa JAPI to navigate, present, control, and monitor the contents of the Scapa Controller's Workspace. | Eclipse RCP | com.scapatech.console |
| Scapa Installer | An installer program that installs all the other Components onto a Windows machine. | Wix | com.scapatech.installer, <br>com.scapatech.product |

> Note 1: the projects `com.scapatech.boost`, `com.scapatech.helper`, `com.scapatech.sdom`, `com.scapatech.testeditor`, `com.scapatech.ui`, and `com.scapatech.utils` contain general-purpose/re-usable code. They are used/required by various Components.

> Note 2: the projects `com.scapatech.sgi` and `com.scapatech.testbench` are not currently part of STPP. They are un-used and un-necessary.

## Create an STPP Development Environment

### Overview
The foundation of an STPP develop/build/deploy environment is a Windows 11/10 64-bit machine, with Eclipse IDE for Java Developers 4.8.0, Microsoft Visual Studio 2017, and the Wix Toolset.

All STPP source code is distributed amongst a collection of sibling projects, all of which are _Eclipse_ Projects, meaning they are designed to be opened by the Eclipse IDE for Java Developers.

Some of the projects also contain one or more Visual Studio solutions.

### Create `SCAPA_DEV` Environment
All build and deployment dependencies depend, where necessary, on an environment variable called `SCAPA_DEV`, whose value is the path to the parent directory of the projects.

If using git, then `SCAPA_DEV` corresponds to the root directory of the local git repository.

When the Eclipse IDE is launched to develop STPP, `SCAPA_DEV` will be its Workspace.

Many projects require 3rd-party software and expect to find it relative to `SCAPA_DEV`, specifically in a folder called `3rdParty` that is a sibling of `SCAPA_DEV`, e.g...

>1. Create Environment Variable: `SCAPA_DEV=C:\scapa\dev`  
>2. Create Directory: `C:\scapa\dev`  
>3. Create Directory: `C:\scapa\3rdParty`  

### Download STPP Source Code

Download and install [Git](https://git-scm.com/downloads) and then use Git Bash to clone the stpp repository into `SCAPA_DEV`, e.g...
>$ cd c:/scapa  
>$ git clone https://github.com/scapatech/stpp dev

If stpp is cloned correctly this path will be valid...

> %SCAPA_DEV%\\com.scapatech.api\\.project

### Download STPP 3rd-Party Helper
A convenient collection of 3rd-party binaries and source code, necessary to fully build STPP.

Download [STPP3P.zip](https://github.com/scppatechnologies/stpp/releases/STPP3P.zip) and extract it into the `3rdParty` directory such that this path is valid...

> %SCAPA_DEV%\\..\3rdParty\abbot\abbot.jar

#### Copy 3rd-Party Binaries to `SCAPA_DEV`
Various 3rd-party binary files must be copied into specific stpp project sub-directories in the `SCAPA_DEV` directory...

| Description | Files | From | To |
| --- | --- | --- |  -- |
| Apache <br>Java<br>Client | `commons-codec-1.15.jar`, `commons-logging-1.2.jar`, `httpclient-4.5.13.jar`, `httpclient-cache-4.5.13.jar`, `httpcore-4.4.15.jar`, `httpmime-4.5.13.jar`, `jna-5.12.1.jar`, `jna-platform-5.12.1.jar` | %SCAPA_DEV%\\..\3rdParty\apache | %SCAPA_DEV%\\com.scapatech.hyades.core\runtime |
| Bouncy<br>Castle | `bcpkix-jdk18on-172.jar`, `bcprov-ext-jdk18on-172.jar`, `bcprov-jdk18on-172.jar`, `bctls-jdk18on-172.jar`, and `bcutil-jdk18on-172.jar` |  %SCAPA_DEV%\\..\3rdParty\bouncycastle | %SCAPA_DEV%\\com.scapatech.hyades.core\runtime |
| d3 | `d3.min.js` | %SCAPA_DEV%\\..\3rdParty\d3 | %SCAPA_DEV%\\com.scapatech.hyades.core\runtime |
| NSS | `freebl3.dll`, `nspr4.dll`, `nss3.dll`, `nssckbi.dll`, `nssdbm3.dll`, `nssutil3.dll`, `plc4.dll`, `plds4.dll`, `smime3.dll`, `softokn3.dll`, `sqlite3.dll`, and `ssl3.dll` | %SCAPA_DEV%\\..\3rdParty\nss-3.84\dist\WIN954.0_OPT.OBJ\lib | %SCAPA_DEV%\\com.scapatech.hyades.core\runtime |
| | `certutil.exe` | %SCAPA_DEV%\\..\3rdParty\nss-3.84\dist\WIN954.0_OPT.OBJ\bin | %SCAPA_DEV%\\com.scapatech.hyades.core\runtime |
| Sqlite | `sqlite-jdbc-3.42.0.0.jar` | %SCAPA_DEV%\\..\3rdParty\sqlite-jdbc | %SCAPA_DEV%\\com.scapatech.utils\runtime |
| | `percentile.dll` | %SCAPA_DEV%\\..\3rdParty\sqlite-jdbc | %SCAPA_DEV%\\com.scapatech.hyades.core\runtime |
| Sun XML<br>Parser | `comsunxml.jar` | %SCAPA_DEV%\\..\3rdParty\sun | %SCAPA_DEV%\\com.scapatech.sdom\runtime |

### Download Java Runtime Environment 1.8 (32-bit)
The JRE is used to run the Eclipse IDE for developing STPP and is also distributed in the STPP Installer.

Download [jre-8u162-windows-i586.tar.gz](https://www.oracle.com/uk/java/technologies/javase/javase8-archive-downloads.html#license-lightbox) from oracle.com, extract it into the `3rdParty` directory, and rename its root directory from `jre1.8.0_162` to `jre8`, such that this path is valid...

> %SCAPA_DEV%\\..\3rdParty\jre8\bin\javaw.exe

### Download Eclipse IDE for Java Developers 4.8.0 (32-bit)
The Eclipse IDE for Java Developers is used to develop all STPP source projects. A sub-set of it (enough to support Eclipse RCP) is distributed in the STPP installer..

Download [eclipse-java-photon-R-win32.zip](https://www.eclipse.org/downloads/packages/release/photon/r/eclipse-ide-java-developers) from eclipse.org and extract it into the `3rdParty` directory such that this path is valid...

> %SCAPA_DEV%\\..\3rdParty\eclipse\eclipse.exe

#### Configure Eclipse IDE to use JRE 8
Configure Eclipse to use JRE 8 by modifying it's `eclipse.ini` file; adding in the `-vm` switch, just before the `-vmargs` switch, e.g...

>...  
>--launcher.appendVmargs  
>-vm  
>c:/scapa/3rdParty/jre8/bin/javaw.exe  
>-vmargs  
>-Dosgi.requiredJavaVersion=1.8  
>...

Launch the Eclipse IDE (via `eclipse.exe`), choosing `SCAPA_DEV` as the Workspace when prompted.

#### Install Eclipse Plugin Development Tools
These tools will help the IDE resolve inter-project dependencies when auto-building all the Java projects.

Within the Eclipse IDE, use the `Help -> Install New Software...` menu to install `Eclipse Plugin Development Tools`.

An Eclipse restart will be required on completion.

#### Add all Projects to the Eclipse Workspace
Within the Eclipse IDE, use the `File -> New -> Project` menu to add all the STPP projects to the Workspace, one at a time.

All projects should be added as `Java Projects`, apart from 3 (`com.scapatech.boost`, `com.scapatech.hyades.core`, and `com.scapatech.product`), which should be added as `General Projects`.

Specify the name of each *new* project to match the name of its corresponding directory in `SCAPA_DEV`.

Note: The projects  `com.scapatech.sgi` and `com.scapatech.testbench` are currently un-used and do not need to be added to the Workspace. 

### Install Microsoft Visual Studio 2017
Visual Studio is used to develop and build all of STPP's C/C++ code.  

  *Install Workloads*
  
    * Universal Windows Platform development
    
    * Game development with C++
    
  *Install Individual Components*
  
    * Visual C++ MFC for x86 and x64

### Install Windows Softare Development Kit 10.0.22000
All STPP Visual Studio solutions/projects are configured to use this Windows SDK.

https://winstall.app/apps/Microsoft.WindowsSDK.10.0.22000

### Install Microsoft .NET Framework 4.8 SDK
The Wix Toolset requires this .NET Framework to be installed.

https://dotnet.microsoft.com/en-us/download/dotnet-framework/net48

### Install WiX Toolset 3.11
The Wix Toolset is used to build the STPP Installer.

https://github.com/wixtoolset/wix3/releases

### Download and Build Boost 1.80.0
Boost provides native regular expression matching, compression and base64 encoding to multiple STPP projects.

Download [zlib-1.2.13.tar.gz](https://github.com/madler/zlib/releases) and extract into the `3rdParty` directory such that this path is valid...

> %SCAPA_DEV%\\..\3rdParty\zlib-1.2.13\zlib.h

Download [boost_1_80_0.zip](https://www.boost.org/releases/1.80.0/) from boost.org and extract it into the `3rdParty` directory such that this path is valid...

> %SCAPA_DEV%\\..\3rdParty\boost_1_80_0\bootstrap.bat

#### Build the Boost Builder
Build the boost builder by running `bootstrap.bat`. This should create the files `b2.exe` and `bjam.exe`.

#### Build Boost Regex, IOStreams and Zlib Libraries
In a Windows command shell, cd to the `boost_1_80_0` directory and execute the commands…

> b2 toolset=msvc --with-regex --build-type=complete stage

and

> b2 toolset=msvc --with-iostreams --build-type=complete stage "-sNO_ZLIB=0" "-sZLIB_SOURCE=..\zlib-1.2.13"

### Build STPP

See file...
> %SCAPA_DEV%\\com.scapatech.installer\BuildInstructions.txtent
    
    * Game development with C++
    
  *Install Individual Components*
  
    * Visual C++ MFC for x86 and x64

### Install Windows Softare Development Kit 10.0.22000
All STPP Visual Studio solutions/projects are configured to use this Windows SDK.

https://winstall.app/apps/Microsoft.WindowsSDK.10.0.22000

### Install Microsoft .NET Framework 4.8 SDK
The Wix Toolset requires this .NET Framework to be installed.

https://dotnet.microsoft.com/en-us/download/dotnet-framework/net48

### Install WiX Toolset 3.11
The Wix Toolset is used to build the STPP Installer.

https://github.com/wixtoolset/wix3/releases

### Download and Build Boost 1.80.0
Boost provides native regular expression matching, compression and base64 encoding to multiple STPP projects.

Download [zlib-1.2.13.tar.gz](https://github.com/madler/zlib/releases) and extract into the `3rdParty` directory such that this path is valid...

> %SCAPA_DEV%\\..\3rdParty\zlib-1.2.13\zlib.h

Download [boost_1_80_0.zip](https://www.boost.org/releases/1.80.0/) from boost.org and extract it into the `3rdParty` directory such that this path is valid...

> %SCAPA_DEV%\\..\3rdParty\boost_1_80_0\bootstrap.bat

#### Build the Boost Builder
Build the boost builder by running `bootstrap.bat`. This should create the files `b2.exe` and `bjam.exe`.

#### Build Boost Regex, IOStreams and Zlib Libraries
In a Windows command shell, cd to the `boost_1_80_0` directory and execute the commands…

> b2 toolset=msvc --with-regex --build-type=complete stage

and

> b2 toolset=msvc --with-iostreams --build-type=complete stage "-sNO_ZLIB=0" "-sZLIB_SOURCE=..\zlib-1.2.13"

### Build STPP

See file...
> %SCAPA_DEV%\\com.scapatech.installer\BuildInstructions.txt