REM Started

REM Cleaning build directories
del tmp\heated\*.wxs

REM Generating WiX source file for Sample Scripts directory
REM "%WIX%bin\heat.exe" dir ..\com.scapatech.generic.thinclient\scripts\SampleScripts\ -gg -g1 -ke -cg ThinClientSampleScripts -dr SAMPLES -srd -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.SamplesSource -out tmp\heated\ThinClientSampleScripts.wxs

REM Generating WiX sources files for Scapa plugins
REM "%WIX%bin\heat.exe" dir ..\com.scapatech.sgi -gg -g1 -ke -cg SGI -dr SCAPATOOLS_ECLIPSE_PLUGINS -srd -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.SGISource -out wix\plugins\com.scapatech.sgi.wxs
REM "%WIX%bin\heat.exe" dir ..\com.scapatech.sdom -gg -g1 -ke -cg SDOM -dr SCAPATOOLS_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.SDOMSource -out wix\plugins\com.scapatech.sdom.wxs
REM "%WIX%bin\heat.exe" dir ..\com.scapatech.help -gg -g1 -ke -cg CompGrp__Help -dr SCAPATOOLS_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.HelpSource -out wix\plugins\com.scapatech.help.wxs
REM "%WIX%bin\heat.exe" dir ..\com.scapatech.ui -gg -g1 -ke -cg CompGrp__ScapaUI -dr SCAPATOOLS_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaUISource -out wix\plugins\com.scapatech.ui.wxs
REM "%WIX%bin\heat.exe" dir ..\com.scapatech.testeditor -gg -g1 -ke -cg CompGrp__ScapaTestEditor -dr SCAPATOOLS_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaTestEditorSource -out wix\plugins\com.scapatech.testeditor.wxs
REM "%WIX%bin\heat.exe" dir ..\com.scapatech.product -gg -g1 -ke -cg CompGrp__ScapaProduct_Application -dr SCAPATOOLS_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaProductSource -out wix\plugins\com.scapatech.product.wxs
REM "%WIX%bin\heat.exe" dir ..\com.scapatech.controller" -gg -g1 -ke -cg CompGrp__ScapaController_Application -dr SCAPATOOLS_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaControllerSource -out wix\plugins\com.scapatech.controller.wxs
REM "%WIX%bin\heat.exe" dir ..\com.scapatech.testbench" -gg -g1 -ke -cg CompGrp__ScapaTestBench -dr SCAPATOOLS_SCAPA5_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaTestBenchSource -out wix\plugins\com.scapatech.testbench.wxs

REM Generating WiX sources files Scapa connectors
REM "%WIX%bin\heat.exe" dir ..\com.scapatech.hyades.core\applications\com.scapatech.generic.http_1_1 -gg -g1 -ke -cg CompGrp__HTTP_1_1_Core -dr Dir__PLUGIN_CORE_APPLICATIONS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaHTTP_1_1CoreSource -out wix\applications\com.scapatech.generic.http_1_1.core.wxs
REM "%WIX%bin\heat.exe" dir ..\com.scapatech.hyades.core\applications\com.scapatech.generic.web -gg -g1 -ke -cg CompGrp__Web_Core -dr Dir__PLUGIN_CORE_APPLICATIONS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaWebCoreSource -out tmp\heated\com.scapatech.generic.web.wxs
REM "%WIX%bin\heat.exe" dir "c:\ssl_tmp" -gg -g1 -ke -cg CompGrp__SSL -dr Dir__PLUGIN_CORE_RUNTIME -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaSSLSource -out tmp\heated\com.scapatech.ssl.wxs
REM "%WIX%bin\heat.exe" dir ..\com.scapatech.hyades.core\applications\com.eu.panacea.peregrine.arsystem -gg -g1 -ke -cg CompGrp__RemedyAPI_Core -dr Dir__PLUGIN_CORE_APPLICATIONS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaRemedyCoreSource -out tmp\heated\com.eu.panacea.peregrine.arsystem.wxs
REM "%WIX%bin\heat.exe" dir ..\com.scapatech.hyades.core\applications\com.scapatech.java -gg -g1 -ke -cg CompGrp__Java_Core -dr Dir__PLUGIN_CORE_APPLICATIONS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaJavaCoreSource -out tmp\heated\com.scapatech.java.wxs

REM Generating WiX source file for Eclipse JRE directory
REM "%WIX%bin\heat.exe" dir ..\..\3rdParty\jre -sreg -gg -g1 -ke -cg EclipseJRE -dr ECLIPSE_JRE -srd -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.EclipseJRESource -out tmp\heated\EclipseJRE.wxs

REM Generating WiX source file for JRE8 directory
REM "%WIX%bin\heat.exe" dir ..\..\3rdParty\jre8 -sreg -gg -g1 -ke -cg CompGrp__Java_JRE8 -dr Dir__APPLICATIONS_JAVA_JRE -srd -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.JRE8Source -out tmp\heated\EclipseJRE8.wxs

REM Generating WiX source file for JRE17 directory
REM "%WIX%bin\heat.exe" dir ..\..\3rdPartyX64\eclipse\plugins\org.eclipse.justj.openjdk.hotspot.jre.full.win32.x86_64_17.0.4.v20220903-1038\jre -sreg -gg -g1 -ke -cg CompGrp__Java_JRE17 -dr Dir__APPLICATIONS_JAVA_JRE -srd -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.JRE17Source -out tmp\heated\EclipseJRE17.wxs

REM Generating WiX source file for Eclipse directory
REM "%WIX%bin\heat.exe" dir ..\..\3rdParty5\eclipse\ -gg -g1 -ke -cg Eclipse -dr ECLIPSE -srd -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.EclipseSource -out tmp\heated\Eclipse.wxs
REM "%WIX%bin\heat.exe" dir ..\..\3rdParty5\eclipse\features -gg -g1 -ke -cg CompGrp__EclipseFeatures -dr Dir__EclipseFeatures -srd -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.EclipseFeaturesSource -out tmp\heated\EclipseFeatures.wxs
REM "%WIX%bin\heat.exe" dir ..\..\3rdPartyX64\eclipse\console_plugins -gg -g1 -ke -cg CompGrp__EclipsePlugins -dr Dir__EclipsePlugins -srd -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.EclipsePluginsSource -out tmp\heated\EclipsePlugins.wxs
REM "%WIX%bin\heat.exe" dir ..\..\3rdParty5\eclipse\p2 -gg -g1 -ke -cg CompGrp__EclipseP2 -dr Dir__EclipseP2 -srd -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.EclipseP2Source -out tmp\heated\EclipseP2.wxs
REM "%WIX%bin\heat.exe" dir ..\..\3rdParty5\eclipse\readme -gg -g1 -ke -cg CompGrp__EclipseReadme -dr Dir__EclipseReadme -srd -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.EclipseReadmeSource -out tmp\heated\EclipseReadme.wxs
REM "%WIX%bin\heat.exe" dir ..\..\3rdParty\eclipse_3ptools -gg -g1 -ke -cg CompGrp__Eclipse3PTools -dr Dir__Eclipse3PTools -srd -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.Eclipse3PToolsSource -out tmp\heated\Eclipse3PTools.wxs
REM "%WIX%bin\heat.exe" dir ..\..\3rdParty\hyades_3.2.1 -gg -g1 -ke -cg CompGrp__Hyades -dr SCAPATOOLS_ECLIPSE_PLUGINS -srd -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.HyadesSource -out tmp\heated\Hyades.wxs

REM Generating WiX source files for COM components
REM "%WIX%bin\heat.exe" file "%SCAPA_ROOT%applications\com.scapatech.generic.thinclient\ThinLaunch.dll" -out tmp\heated\ThinLaunch.wxs
REM "%WIX%bin\heat.exe" file "c:\Windows\SysWOW64\msrdp.ocx" -out tmp\heated\ms.wxs
