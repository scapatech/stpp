REM Started

REM Cleaning build directories
del tmp\heated\*.wxs

REM Generating WiX source file for Sample Scripts directory
REM heat.exe dir ..\com.scapatech.generic.thinclient\scripts\SampleScripts\ -gg -g1 -ke -cg ThinClientSampleScripts -dr SAMPLES -srd -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.SamplesSource -out tmp\heated\ThinClientSampleScripts.wxs

REM Generating WiX sources files for Scapa plugins
REM heat.exe dir ..\com.scapatech.sgi\ -gg -g1 -ke -cg SGI -dr SCAPATOOLS_ECLIPSE_PLUGINS -srd -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.SGISource -out wix\plugins\com.scapatech.sgi.wxs
REM heat.exe dir ..\com.scapatech.sdom\ -gg -g1 -ke -cg SDOM -dr SCAPATOOLS_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.SDOMSource -out wix\plugins\com.scapatech.sdom.wxs
REM heat.exe dir ..\com.scapatech.help\ -gg -g1 -ke -cg CompGrp__Help -dr SCAPATOOLS_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.HelpSource -out wix\plugins\com.scapatech.help.wxs
REM heat.exe dir "%SCAPA_INST%scapatools\eclipse\plugins\com.scapatech.hyades.core_3.3.2\icons" -gg -g1 -ke -cg CompGrp__ScapaCoreIcons -dr Dir__PluginCoreIcons -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaCoreIconsSource -out wix\plugins\com.scapatech.hyades.core.icons.wxs
REM heat.exe dir "%SCAPA_INST%scapatools\eclipse\plugins\com.scapatech.hyades.core_3.3.2\etc\sounds" -gg -g1 -ke -cg CompGrp__ScapaCoreSounds -dr Dir__PLUGIN_CORE_ETC -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaCoreSoundsSource -out wix\plugins\com.scapatech.hyades.core.sounds.wxs
REM heat.exe dir "%SCAPA_INST%scapatools\eclipse\plugins\com.scapatech.datacollection.ui_3.3.2" -gg -g1 -ke -cg CompGrp__DataCollectionUI -dr SCAPATOOLS_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.DataCollectionUISource -out wix\plugins\com.scapatech.datacollection.ui.wxs
REM heat.exe dir "%SCAPA_INST%scapatools\eclipse\plugins\com.scapatech.datacollection_3.3.2" -gg -g1 -ke -cg CompGrp__DataCollection -dr SCAPATOOLS_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.DataCollectionSource -out wix\plugins\com.scapatech.datacollection.wxs
REM heat.exe dir "%SCAPA_INST%scapatools\eclipse\plugins\com.scapatech.emf.cbe_3.3.2" -gg -g1 -ke -cg CompGrp__EmfCbe -dr SCAPATOOLS_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.EmfCbeSource -out wix\plugins\com.scapatech.emf.cbe.wxs
REM heat.exe dir "%SCAPA_INST%scapatools\eclipse\plugins\com.scapatech.emf.filepager_3.3.2" -gg -g1 -ke -cg CompGrp__EmfFilePager -dr SCAPATOOLS_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.EmfFilePagerSource -out wix\plugins\com.scapatech.emf.filepager.wxs
REM heat.exe dir "%SCAPA_INST%scapatools\eclipse\plugins\com.scapatech.hyades.loader_3.3.2" -gg -g1 -ke -cg CompGrp__HyadesLoader -dr SCAPATOOLS_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.HyadesLoaderSource -out wix\plugins\com.scapatech.hyades.loader.wxs
REM heat.exe dir "%SCAPA_INST%scapatools\eclipse\plugins\com.scapatech.logging.remedy_3.3.2" -gg -g1 -ke -cg CompGrp__LoggingRemedy -dr SCAPATOOLS_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.LoggingRemedySource -out wix\plugins\com.scapatech.logging.remedy.wxs
REM heat.exe dir "%SCAPA_INST%scapatools\eclipse\plugins\com.scapatech.reporting_3.3.2" -gg -g1 -ke -cg CompGrp__Reporting -dr SCAPATOOLS_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ReportingSource -out wix\plugins\com.scapatech.reporting.wxs
REM heat.exe dir "%SCAPA_INST%scapatools\eclipse\plugins\com.scapatech.ui_3.3.2" -gg -g1 -ke -cg CompGrp__ScapaUI -dr SCAPATOOLS_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaUISource -out wix\plugins\com.scapatech.ui.wxs
REM "%WIX%bin\heat.exe" dir ..\com.scapatech.testeditor_ -gg -g1 -ke -cg CompGrp__ScapaTestEditor -dr SCAPATOOLS_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaTestEditorSource -out wix\plugins\com.scapatech.testeditor.wxs
REM heat.exe dir "%SCAPA_INST%scapatools\eclipse\plugins\com.scapatech.product_3.3.2" -gg -g1 -ke -cg CompGrp__ScapaProduct_Application -dr SCAPATOOLS_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaProductSource -out wix\plugins\com.scapatech.product.wxs
REM heat.exe dir "%SCAPA_INST%scapatools\eclipse\plugins\com.scapatech.controller_3.3.2" -gg -g1 -ke -cg CompGrp__ScapaController_Application -dr SCAPATOOLS_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaControllerSource -out wix\plugins\com.scapatech.controller.wxs
REM heat.exe dir "%SCAPA_INST%scapatools\eclipse\plugins\org.eclipse.birt.chart.engine.extension_2.0.2" -gg -g1 -ke -cg CompGrp__ScapaBirtChartEngineExtension -dr SCAPATOOLS_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaBirtChartEngineExtensionSource -out wix\plugins\org.eclipse.birt.chart.engine.extension.wxs
REM heat.exe dir "%SCAPA_INST%scapatools\eclipse\plugins\org.eclipse.birt.chart.engine_2.0.2" -gg -g1 -ke -cg CompGrp__ScapaBirtChartEngine -dr SCAPATOOLS_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaBirtChartEngineSource -out wix\plugins\org.eclipse.birt.chart.engine.wxs
REM heat.exe dir "%SCAPA_INST%scapatools\eclipse\plugins\org.eclipse.hyades.execution.local_3.2.1" -gg -g1 -ke -cg CompGrp__ScapaHyadesExecutionLocal -dr SCAPATOOLS_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaHyadesExecutionLocalSource -out wix\plugins\org.eclipse.hyades.execution.local.wxs
REM heat.exe dir "%SCAPA_INST%scapatools\eclipse\plugins\org.eclipse.hyades.models.hierarchy_3.2.1" -gg -g1 -ke -cg CompGrp__ScapaHyadesModelsHierarchy -dr SCAPATOOLS_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaHyadesModelsHierarchySource -out wix\plugins\org.eclipse.hyades.models.hierarchy.wxs
REM heat.exe dir "%SCAPA_INST%scapatools\eclipse\plugins\org.eclipse.hyades.models.statistical_3.2.1" -gg -g1 -ke -cg CompGrp__ScapaHyadesModelsStatistical -dr SCAPATOOLS_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaHyadesModelsStatisticalSource -out wix\plugins\org.eclipse.hyades.models.statistical.wxs
REM heat.exe dir "%SCAPA_INST%scapatools\eclipse\plugins\org.eclipse.hyades.statistical.ui_3.2.1" -gg -g1 -ke -cg CompGrp__ScapaHyadesStatisticalUI -dr SCAPATOOLS_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaHyadesStatisticalUISource -out wix\plugins\org.eclipse.hyades.statistical.ui.wxs
REM heat.exe dir "%SCAPA_INST%scapatools\eclipse\plugins\org.eclipse.hyades.perfmon_3.2.1" -gg -g1 -ke -cg CompGrp__ScapaHyadesPerfmon -dr SCAPATOOLS_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaHyadesPerfmonSource -out wix\plugins\org.eclipse.hyades.perfmon.wxs
REM heat.exe dir "%SCAPA_INST%scapatools\Scapa5\eclipse\plugins\com.scapatech.testbench_1.0.0" -gg -g1 -ke -cg CompGrp__ScapaTestBench -dr SCAPATOOLS_SCAPA5_ECLIPSE_PLUGINS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaTestBenchSource -out wix\plugins\com.scapatech.testbench.wxs

REM Generating WiX sources files Scapa connectors
REM heat.exe dir "%SCAPA_INST%scapatools\eclipse\plugins\com.scapatech.hyades.core_3.3.2\applications\com.scapatech.generic.http_1_1" -gg -g1 -ke -cg CompGrp__HTTP_1_1_Core -dr Dir__PLUGIN_CORE_APPLICATIONS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaHTTP_1_1CoreSource -out wix\applications\com.scapatech.generic.http_1_1.core.wxs
REM heat.exe dir "%SCAPA_INST%scapatools\eclipse\plugins\com.scapatech.hyades.core_3.3.2\applications\com.scapatech.generic.web" -gg -g1 -ke -cg CompGrp__Web_Core -dr Dir__PLUGIN_CORE_APPLICATIONS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaWebCoreSource -out tmp\heated\com.scapatech.generic.web.wxs
REM heat.exe dir "c:\ssl_tmp" -gg -g1 -ke -cg CompGrp__SSL -dr Dir__PLUGIN_CORE_RUNTIME -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaSSLSource -out tmp\heated\com.scapatech.ssl.wxs
REM heat.exe dir "%SCAPA_INST%scapatools\eclipse\plugins\com.scapatech.hyades.core_3.3.2\applications\com.eu.panacea.peregrine.arsystem" -gg -g1 -ke -cg CompGrp__RemedyAPI_Core -dr Dir__PLUGIN_CORE_APPLICATIONS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaRemedyCoreSource -out tmp\heated\com.eu.panacea.peregrine.arsystem.wxs
REM heat.exe dir "%SCAPA_INST%scapatools\eclipse\plugins\com.scapatech.hyades.core_3.3.2\applications\com.scapatech.java" -gg -g1 -ke -cg CompGrp__Java_Core -dr Dir__PLUGIN_CORE_APPLICATIONS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.ScapaJavaCoreSource -out tmp\heated\com.scapatech.java.wxs

REM Generating WiX source file for Eclipse JRE directory
REM heat.exe dir ..\..\3rdParty\jre -sreg -gg -g1 -ke -cg EclipseJRE -dr ECLIPSE_JRE -srd -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.EclipseJRESource -out tmp\heated\EclipseJRE.wxs

REM Generating WiX source file for JRE8 directory
heat.exe dir ..\..\3rdParty\jre8 -sreg -gg -g1 -ke -cg CompGrp__Java_JRE8 -dr Dir__APPLICATIONS_JAVA_JRE -srd -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.JRE8Source -out tmp\heated\EclipseJRE8.wxs

REM Generating WiX source file for Eclipse directory
REM REM heat.exe dir ..\..\3rdParty\eclipse\ -gg -g1 -ke -cg Eclipse -dr ECLIPSE -srd -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.EclipseSource -out tmp\heated\Eclipse.wxs
REM heat.exe dir ..\..\3rdParty\eclipse\features -gg -g1 -ke -cg CompGrp__EclipseFeatures -dr Dir__EclipseFeatures -srd -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.EclipseFeaturesSource -out tmp\heated\EclipseFeatures.wxs
REM "%WIX%bin\heat.exe" dir ..\..\3rdParty\eclipse\console_plugins -gg -g1 -ke -cg CompGrp__EclipsePlugins -dr Dir__EclipsePlugins -srd -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.EclipsePluginsSource -out tmp\heated\EclipsePlugins.wxs
REM heat.exe dir ..\..\3rdParty\eclipse\p2 -gg -g1 -ke -cg CompGrp__EclipseP2 -dr Dir__EclipseP2 -srd -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.EclipseP2Source -out tmp\heated\EclipseP2.wxs
REM heat.exe dir ..\..\3rdParty\eclipse\readme -gg -g1 -ke -cg CompGrp__EclipseReadme -dr Dir__EclipseReadme -srd -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.EclipseReadmeSource -out tmp\heated\EclipseReadme.wxs
REM heat.exe dir ..\..\3rdParty\eclipse_3ptools -gg -g1 -ke -cg CompGrp__Eclipse3PTools -dr Dir__Eclipse3PTools -srd -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.Eclipse3PToolsSource -out tmp\heated\Eclipse3PTools.wxs
REM heat.exe dir ..\..\3rdParty\hyades_3.2.1 -gg -g1 -ke -cg CompGrp__Hyades -dr SCAPATOOLS_ECLIPSE_PLUGINS -srd -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.HyadesSource -out tmp\heated\Hyades.wxs

REM Generating WiX source files for COM components
REM heat.exe file "%SCAPA_ROOT%applications\com.scapatech.generic.thinclient\ThinLaunch.dll" -out tmp\heated\ThinLaunch.wxs
REM heat.exe file "c:\Windows\SysWOW64\msrdp.ocx" -out tmp\heated\ms.wxs

REM Generating WiX source files for BirtExporter
REM heat.exe dir "%SCAPA_INST%scapatools\BirtExporter" -gg -g1 -ke -cg CompGrp__BirtExporter -dr SCAPATOOLS -nologo -template fragment -t xsl\CleanWXS.xsl -var wix.BirtExporterSource -out tmp\heated\BirtExporter.wxs
