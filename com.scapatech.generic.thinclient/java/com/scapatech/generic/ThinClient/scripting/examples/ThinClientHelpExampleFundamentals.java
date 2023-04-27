package com.scapatech.generic.ThinClient.scripting.examples;

import java.util.ArrayList;

import com.scapatech.generic.ThinClient.ThinClientHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class ThinClientHelpExampleFundamentals extends ThinClientHelp
{
	public ThinClientHelpExampleFundamentals(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "scripting_example_fundamentals");
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
			
			helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, getExampleWithScapaLoop()));
			
			helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, getExampleWithoutScapaLoop()));
		}
		return helpObjects;
	}

	private String getExampleWithScapaLoop()
	{
		StringBuffer html = new StringBuffer();
		
		html.append("<h3>Basic Synchronisation with a Scapa-Loop</h3>\r\n");
		html.append("<div style=\"background: ghostwhite; margin: 10px; padding: 10px; border: 1px solid lightgray;\">\r\n");
		html.append("<pre class=\"ccode\"><font color=\"gray\">#include</font> <font color=\"red\">&lt;bbexternal.h&gt;</font>\r\n");
		html.append("\r\n");
		html.append("<font color=\"green\">//============================================================================================================================================\r\n");
		html.append("//\r\n");
		html.append("// Using a Scapa-Loop means the 4 synchronisation functions are positioned to split the Script into 3 distinct parts...\r\n");
		html.append("//\r\n");
		html.append("//    1. Script Initialisation - for each Agent this is invoked once, at the start of Test run (during Test Initialisation).\r\n");
		html.append("//    2. Script Main-Loop - for each Agent this is invoked repeately during the main body of the Test run (Test Main-Loop).\r\n");
		html.append("//    3. Script Finalisation - for each Agent this is invoked once, at the end of the Test run (during Test Finalisation).\r\n");
		html.append("//\r\n");
		html.append("// This allows the running Script to remain as a single persistent process for the duration of the Test run, thus avoiding any\r\n");
		html.append("// performance cost of re-starting a new Script process on each Agent Main-Loop Iteration.\r\n");
		html.append("//\r\n");
		html.append("//============================================================================================================================================</font>\r\n");
		html.append("\r\n");
		html.append("<font color=\"gray\">#define</font> <font color=\"purple\">SUCCESS</font> 0\r\n");
		html.append("\r\n");
		html.append("<font color=\"green\">//============================================================================================================================================\r\n");
		html.append("// Note: of the 3 stand-in functions below, only myMainRoutine() could contain General Scripting API functions since it's the only one \r\n");
		html.append("// invoked from within the Script Main-Loop. It's been left empty just to avoid clutter/distraction in the example.\r\n");
		html.append("//============================================================================================================================================</font>\r\n");
		html.append("<font color=\"blue\">int</font> <i>myStartupRoutine</i>(<font color=\"blue\">void</font>){return <font color=\"purple\">SUCCESS</font>;}\t<font color=\"green\">// Stand-in for Script's one-time, startup routine (Script Initialisation).</font>\r\n");
		html.append("<font color=\"blue\">int</font> <i>myMainRoutine</i>(<font color=\"blue\">void</font>){return <font color=\"purple\">SUCCESS</font>;}\t<font color=\"green\">// Stand-in for Script's repeatable, main routine (Script Main-Loop).</font>\r\n");
		html.append("<font color=\"blue\">int</font> <i>myShutdownRoutine</i>(<font color=\"blue\">void</font>){return <font color=\"purple\">SUCCESS</font>;}\t<font color=\"green\">// Stand-in for Script's one-time, shutdown routine (Script Finalisation).</font>\r\n");
		html.append("\r\n");
		html.append("<font color=\"blue\">int</font> main()\r\n");
		html.append("{\r\n");
		html.append("\t<font color=\"green\">//====================================================================================================================================\r\n");
		html.append("\t// Script activity before ScapaStart() is referred to as <b>Script Initialisation</b> - inherently synchronized with Client Initialisation.\r\n");
		html.append("\t// This is where the Script should perform any one-time-only, startup/initialisation activities such as parsing arguments,\r\n");
		html.append("\t// initialising global variables and data-structures, etc.\r\n");
		html.append("\t// General Scripting API functions should NOT be used during Script Initialisation.\r\n");
		html.append("\t//====================================================================================================================================</font>\r\n");
		html.append("\t<font color=\"blue\">int</font> result = <i>myStartupRoutine</i>();\r\n");
		html.append("\r\n");
		html.append("\t<font color=\"blue\">if</font> (result == <font color=\"purple\">SUCCESS</font>)\r\n");
		html.append("\t{\r\n");
		html.append("\t\t<font size=\"+1\"><b>ScapaStart</b></font>();\t<font color=\"green\">// Connect to the Client and signal the end of Script Initialisation.</font>\r\n");
		html.append("\r\n");
		html.append("\t\t<font color=\"green\">//============================================================================================================================\r\n");
		html.append("\t\t// Between ScapaStart() and ScapaAutoBeginLoop() is a 'dead-zone' (where Script and Client activities are NOT synchronized).\r\n");
		html.append("\t\t// Ideally, the Script should do nothing here.\r\n");
		html.append("\t\t// General Scripting API functions should NOT be used in dead-zones.\r\n");
		html.append("\t\t//============================================================================================================================</font>\r\n");
		html.append("\r\n");
		html.append("\t\t<font color=\"blue\">while</font> (<font size=\"+1\"><b>ScapaAutoBeginLoop</b></font>()) <font color=\"green\">// While the Client/Test is running, wait for it to schedule a Script Main-Loop Iteration.</font>\r\n");
		html.append("\t\t{\r\n");
		html.append("\t\t\t<font color=\"green\">//====================================================================================================================\r\n");
		html.append("\t\t\t// Script activity between ScapaAutoBeginLoop() and ScapaAutoEndLoop() is the <b>Script Main-Loop</b> - inherently\r\n");
		html.append("\t\t\t// synchronized with the Client Main-Loop.\r\n");
		html.append("\t\t\t// Here is where the Script should perform it's main activity (it's primary function).\r\n");
		html.append("\t\t\t// General Scripting API functions are intended for use only here, inside the Script Main-Loop.\r\n");
		html.append("\t\t\t//====================================================================================================================</font>\r\n");
		html.append("\t\t\tresult = <i>myMainRoutine</i>();\r\n");
		html.append("\r\n");
		html.append("\t\t\t<font size=\"+1\"><b>ScapaAutoEndLoop</b></font>(result); <font color=\"green\">// Signal the end of a Script Main-Loop Iteration and report the result.</font>\r\n");
		html.append("\r\n");
		html.append("\t\t\t<font color=\"green\">//====================================================================================================================\r\n");
		html.append("\t\t\t// Between ScapaAutoEndLoop() and the end of the main while-loop is another 'dead-zone' (where Script and Client\r\n");
		html.append("\t\t\t// activities are NOT synchronized).\r\n");
		html.append("\t\t\t// Ideally, the Script should do nothing here.\r\n");
		html.append("\t\t\t// General Scripting API functions should NOT be used in dead-zones.\r\n");
		html.append("\t\t\t//====================================================================================================================</font>\r\n");
		html.append("\t\t}\r\n");
		html.append("\r\n");
		html.append("\t\t<font color=\"green\">//============================================================================================================================\r\n");
		html.append("\t\t// Script activity after the main while-loop but before ScapaFinish() is referred to as <b>Script Finalisation</b> - inherently\r\n");
		html.append("\t\t// synchronized with Client Finalisation.\r\n");
		html.append("\t\t// This is where the Script performs any one-time-only, shutdown/finalisation/cleanup activities; typically destroying things\r\n");
		html.append("\t\t// created during Script Initialisation.\r\n");
		html.append("\t\t// General Scripting API functions should NOT be used during Script Finalisation.\r\n");
		html.append("\t\t//============================================================================================================================</font>\r\n");
		html.append("\t\tresult = <i>myShutdownRoutine</i>();\r\n");
		html.append("\r\n");
		html.append("\t\t<font size=\"+1\"><b>ScapaFinish</b></font>(result); <font color=\"green\">// Signal the end of Script Finalisation, report the result, and disconnect from the Client.</font>\r\n");
		html.append("\r\n");
		html.append("\t\t<font color=\"green\">//============================================================================================================================\r\n");
		html.append("\t\t// After ScapaFinish() is another 'dead-zone' (where Script and Client activities are NOT synchronized).\r\n");
		html.append("\t\t// Ideally, the Script should do nothing here.\r\n");
		html.append("\t\t// General Scripting API functions should NOT be used in dead-zones.\r\n");
		html.append("\t\t//============================================================================================================================</font>\r\n");
		html.append("\t}\r\n");
		html.append("\r\n");
	    html.append("\t<font color=\"blue\">return</font> result;\r\n");
		html.append("}\r\n");
		html.append("</pre>\r\n");
		html.append("</div>\r\n");
		
		return html.toString();
	}

	private String getExampleWithoutScapaLoop()
	{
		StringBuffer html = new StringBuffer();
		
		html.append("<h3>Basic Synchronisation without a Scapa-Loop</h3>\r\n");
		html.append("<div style=\"background: ghostwhite; margin: 10px; padding: 10px; border: 1px solid lightgray;\">\r\n");
		html.append("<pre class=\"ccode\"><font color=\"gray\">#include</font> <font color=\"red\">&lt;bbexternal.h&gt;</font>\r\n");
		html.append("\r\n");
		html.append("<font color=\"green\">//============================================================================================================================================\r\n");
		html.append("//\r\n");
		html.append("// Not using a Scapa-Loop means the Script is not involved at all during Test Initialisation or Test Finalisation. During the main body\r\n");
		html.append("// of the Test run (the Test Main-Loop) the Script launch command is executed afresh (creating a new process) on each scheduled Iteration\r\n");
		html.append("// of the Client/Agent's Main-Loop. The Script process runs to completion (process termination) on each Iteration.\r\n");
		html.append("//\r\n");
		html.append("// Only the ScapaStart() and ScapaFinish() functions are required in the Script. They delimit the Script Main-Loop, i.e. the scope within\r\n");
		html.append("// which the Script is synchronised with the Client and General Scripting API functions can be used.\r\n");
		html.append("//\r\n");
		html.append("//============================================================================================================================================</font>\r\n");
		html.append("\r\n");
		html.append("<font color=\"gray\">#define</font> <font color=\"purple\">SUCCESS</font> 0\r\n");
		html.append("\r\n");
		html.append("<font color=\"green\">//============================================================================================================================================\r\n");
		html.append("// Note: all 3 of these stand-in functions could contain General Scripting API functions because, in this particular example, they are all\r\n");
		html.append("// invoked from within the Script Main-Loop. They have been left empty just to avoid clutter/distraction in the example.\r\n");
		html.append("//============================================================================================================================================</font>\r\n");
		html.append("<font color=\"blue\">int</font> <i>myStartupRoutine</i>(<font color=\"blue\">void</font>){return <font color=\"purple\">SUCCESS</font>;}\t<font color=\"green\">// Stand-in for Script's one-time, startup routine.</font>\r\n");
		html.append("<font color=\"blue\">int</font> <i>myMainRoutine</i>(<font color=\"blue\">void</font>){return <font color=\"purple\">SUCCESS</font>;}\t<font color=\"green\">// Stand-in for Script's one-time, main routine.</font>\r\n");
		html.append("<font color=\"blue\">int</font> <i>myShutdownRoutine</i>(<font color=\"blue\">void</font>){return <font color=\"purple\">SUCCESS</font>;}\t<font color=\"green\">// Stand-in for Script's one-time, shutdown routine.</font>\r\n");
		html.append("\r\n");
		html.append("<font color=\"blue\">int</font> main()\r\n");
		html.append("{\r\n");
		html.append("\t<font color=\"blue\">int</font> result = <font color=\"purple\">SUCCESS</font>;\r\n");
		html.append("\r\n");
		html.append("\t<font color=\"green\">//====================================================================================================================================\r\n");
		html.append("\t// Without a Scapa-Loop, there is usually little reason not to place ScapaStart() at the very beginning of the Script since it's\r\n");
		html.append("\t// main function is to begin Script/Client synchronisation and enable the rest of the Scripting API (the General Scripting API).\r\n");
		html.append("\t//====================================================================================================================================</font>\r\n");
		html.append("\r\n");
		html.append("\t<font size=\"+1\"><b>ScapaStart</b></font>();\t<font color=\"green\">// // Connect to the Client and signal the start of the Script Main-Loop.</font>\r\n");
		html.append("\r\n");
		html.append("\t<font color=\"green\">//====================================================================================================================================\r\n");
		html.append("\t// Script activity between ScapaStart() and ScapaFinish() is the <b>Script Main-Loop</b>.\r\n");
		html.append("\t// Here is where the Script should perform it's main activity (it's primary function).\r\n");
		html.append("\t// General Scapa Scripting API functions are intended for use only here, inside the Script Main-Loop.\r\n");
		html.append("\t//====================================================================================================================================</font>\r\n");
		html.append("\t<font color=\"blue\">if</font> ((result = <i>myStartupRoutine</i>()) == <font color=\"purple\">SUCCESS</font>)\r\n");
		html.append("\t{\r\n");
		html.append("\t\tresult = <i>myMainRoutine</i>();\r\n");
		html.append("\r\n");
		html.append("\t\t<i>myShutdownRoutine</i>(); <font color=\"green\">// Ignore the result of myShutdownRoutine() - so we keep (and report) the result of myMainRoutine().</font>\r\n");
		html.append("\t)\r\n");
		html.append("\r\n");
		html.append("\t<font size=\"+1\"><b>ScapaFinish</b></font>(result); <font color=\"green\">// Signal the end of the Script Main-Loop, report the result, and disconnect from the Client.</font>\r\n");
		html.append("\r\n");
		html.append("\t<font color=\"green\">//====================================================================================================================================\r\n");
		html.append("\t// Without a Scapa-Loop there is usually little reason not to place ScapaFinish() at the very end of the Script since it's main\r\n");
		html.append("\t// function is to end Script/Client synchronisation and effectively disable the General Scripting API.\r\n");
		html.append("\t//====================================================================================================================================</font>\r\n");
		html.append("\r\n");
	    html.append("\t<font color=\"blue\">return</font> result;\r\n");
		html.append("}\r\n");
		html.append("</pre>\r\n");
		html.append("</div>\r\n");
		
		return html.toString();
	}
}
