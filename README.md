# Scapa-5 (Scapa Test And Performance Platform 3.5)

Scapa Test And Performance Platform (STPP) is a Windows-based, load-testing and automation platform.

The name 'Scapa-5' is really just an internal product code-name referring to a particular collection of STPP releases that provided a particular way to access the Scapa Engine, namely via the Scapa API, as opposed to 'Scapa-3' that provided access to the Scapa Engine via a GUI. 

## History

All releases of STPP from version 3.5.0.1 in July 2022 to 3.5.0.21 in April 2025, were built from this codebase.

## Contents

Scapa-5 comprises source-code for multiple logical 'components', each consisting of multiple assemblies, all of which, once built, are combined into a single STPP Installer for Windows.

| Component | Description | Platform |
| --- | --- | --- |
| Scapa Engine | A programmable, distributable load-testing engine that is massively-parallel, runtime-interactive, super-efficient, and low-footprint. | C |
| Scapa Controller | A headless mid-tier/service that provides a managed Workspace and access to the Scapa Engine via a network protocol. | Java |
| Scapa API | A dynamic-link-library that communicates with the Scapa Controller (via its network protocol) and provides access to it's funtionality as a rich set of easy-to-use functions. | C++ |
| Scapa JAPI | A Java wrapper around the Scapa API allowing it to be invoked from Java programs. | Java |
| Scapa API Connector | Allows STPP to manifest each test-user's runtime activity as an extensive Scapa API transaction. | C/C++ |
| ThinClient Connector | Allows STPP to manifest each test-user's runtime activity as the controlled and monitored execution of an arbitrary external Script within a controlled/monitored RDP or ICA session. | C/C++ and Java |
| Web Connector | Allows STPP to capture, mediate and replay each test-users behaviour as an extensive HTTPS transaction. | C/C++ and Java |
| CommandLine Connector | Allows STPP to manifest each test-user's runtime activity as the simple execution of a Windows Command. | C/C++ |
| Scapa Console | A GUI that uses the Scapa JAPI to navigate, present, control, and monitor the contents of the Scapa Controller's Workspace. | Eclipse RCP |
| Scapa Installer | An installer program that installs all the other Components onto a Windows machine. | Wix |
