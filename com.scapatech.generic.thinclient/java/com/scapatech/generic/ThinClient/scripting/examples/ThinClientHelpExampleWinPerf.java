package com.scapatech.generic.ThinClient.scripting.examples;

import java.util.ArrayList;

import com.scapatech.generic.ThinClient.ThinClientHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class ThinClientHelpExampleWinPerf extends ThinClientHelp
{
	public ThinClientHelpExampleWinPerf(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "scripting_example_winperf");
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
			
			helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, getCodeHtml()));
		}
		return helpObjects;
	}

	private String getCodeHtml()
	{
		StringBuffer html = new StringBuffer();
		
		html.append("<div style=\"background: ghostwhite; margin: 10px; padding: 10px; border: 1px solid lightgray;\">\r\n");
		html.append("<pre class=\"ccode\">\r\n");
		html.append("<font color=\"gray\">#include</font> <font color=\"red\">&lt;bbexternal.h&gt;</font>\r\n");
		html.append("<font color=\"gray\">#include</font> <font color=\"red\">&lt;windows.h&gt;</font>\r\n");
		html.append("\r\n<font color=\"green\">");
		html.append("//================================================================================================================\r\n");
		html.append("//\r\n");
		html.append("// Create 3 Winperf-style Counters and sample/update their values on each Iteration of the Script Main-Loop\r\n");
		html.append("//\r\n");
		html.append("//  Counter 1 = \"Script\\Iterations Count\"\r\n");
		html.append("//  Counter 2 = \"Application(Foo)\\% Random\"\r\n");
		html.append("//  Counter 3 = \"Application(Bar)\\% Random\"\r\n");
		html.append("//\r\n");
		html.append("//================================================================================================================\r\n");
		html.append("</font>\r\n");
		html.append("<font color=\"gray\">#define</font> <font color=\"purple\">SUCCESS</font> 0\r\n");
		html.append("\r\n");
		html.append("<font color=\"gray\">#define</font> <font color=\"purple\">SCRIPT_PERFOBJ_NAME</font>      <font color=\"red\">\"Script\"</font>            <font color=\"green\">// The Script itself is a Performance-Object (PO).</font>\r\n");
		html.append("<font color=\"gray\">#define</font> <font color=\"purple\">APP_PERFOBJ_NAME</font>         <font color=\"red\">\"Application\"</font>       <font color=\"green\">// There are multiple Application POs.</font>\r\n");
		html.append("<font color=\"gray\">#define</font> <font color=\"purple\">FOO_INSTANCE_NAME</font>        <font color=\"red\">\"Foo\"</font>               <font color=\"green\">// Foo is an Instance of an Application PO.</font>\r\n");
		html.append("<font color=\"gray\">#define</font> <font color=\"purple\">BAR_INSTANCE_NAME</font>        <font color=\"red\">\"Bar\"</font>               <font color=\"green\">// Bar is an Instance of an Application PO.</font>\r\n");
		html.append("<font color=\"gray\">#define</font> <font color=\"purple\">ITERATIONS_COUNTER_NAME</font>  <font color=\"red\">\"Iterations Count\"</font>  <font color=\"green\">// The Script PO has an Iterations Counter.</font>\r\n");
		html.append("<font color=\"gray\">#define</font> <font color=\"purple\">RANDOM_PCT_COUNTER_NAME</font>  <font color=\"red\">\"% Random\"</font>          <font color=\"green\">// Each Application PO Instance has a Random Percent Counter.</font>\r\n");
		html.append("\r\n");
		html.append("<font color=\"blue\">const int</font> iterationsDataType = 0x00000400; <font color=\"green\">// PERF_TYPE_COUNTER</font>\r\n");
		html.append("<font color=\"blue\">const int</font> randomPctDataType  = 0x20000000; <font color=\"green\">// PERF_DISPLAY_PERCENT</font>\r\n");
		html.append("\r\n");
		html.append("<font color=\"blue\">int</font> iterationsCounterId; <font color=\"green\">// Reference Id for Iterations Counter.</font>\r\n");
		html.append("<font color=\"blue\">int</font> randomPctCounterId;  <font color=\"green\">// Reference Id for Random Percent Counter.</font>\r\n");
		html.append("<font color=\"blue\">int</font> fooInstanceId;       <font color=\"green\">// Reference Id for Foo Application PO Instance.</font>\r\n");
		html.append("<font color=\"blue\">int</font> barInstanceId;       <font color=\"green\">// Reference Id for Bar Application PO Instance.</font>\r\n");
		html.append("\r\n");
		html.append("<font color=\"blue\">int</font> iterationsCount = 0; <font color=\"green\">// Count Main-Loop Iterations.</font>\r\n");
		html.append("\r\n");
		html.append("<font color=\"blue\">int</font> main()\r\n");
		html.append("{\r\n");
		html.append("\tsrand(GetCurrentProcessId()); <font color=\"green\">// Seed random number generator.</font>\r\n");
		html.append("\r\n");
		html.append("\t<b>ScapaStart</b>(); <font color=\"green\">// Connect to the Client and signal the end of Script Initialisation.</font>\r\n");
		html.append("\r\n");
		html.append("\t<font color=\"blue\">while</font> (<b>ScapaAutoBeginLoop</b>()) <font color=\"green\">// While the Client (Test) is running, wait for it to next schedule the Script Main-Loop.</font>\r\n");
		html.append("\t{\r\n");
		html.append("\t\t<font color=\"blue\">if</font> (iterationsCount == 0) <font color=\"green\">// First iteration only - Create and register the Counters.</font>\r\n");		
		html.append("\t\t{\r\n");
		html.append("\t\t\t<font color=\"green\">// Create local Counters and Instances.</font>\r\n");
		html.append("\t\t\titerationsCounterId = <font size=\"+1\"><b>ScapaWinPerfCreateCounter</b></font>(<font color=\"purple\">SCRIPT_PERFOBJ_NAME</font>, <font color=\"purple\">ITERATIONS_COUNTER_NAME</font>, iterationsDataType);\r\n");
		html.append("\t\t\tfooInstanceId = <font size=\"+1\"><b>ScapaWinPerfCreateInstance</b></font>(<font color=\"purple\">FOO_INSTANCE_NAME</font>);\r\n");
		html.append("\t\t\tbarInstanceId = <font size=\"+1\"><b>ScapaWinPerfCreateInstance</b></font>(<font color=\"purple\">BAR_INSTANCE_NAME</font>);\r\n");
		html.append("\t\t\trandomPctCounterId = <font size=\"+1\"><b>ScapaWinPerfCreateCounter</b></font>(<font color=\"purple\">APP_PERFOBJ_NAME</font>, <font color=\"purple\">RANDOM_PCT_COUNTER_NAME</font>, randomPctDataType);\r\n");
		html.append("\r\n");
		html.append("\t\t\t<font size=\"+1\"><b>ScapaWinPerfUpdateCounters</b></font>(); <font color=\"green\">// Register new Counters and Instances with remote Client.</font>\r\n");
		html.append("\t\t}\r\n");
		html.append("\r\n");
		html.append("\t\t<font color=\"green\">// Update local Counter and Instance values.</font>\r\n");
		html.append("\t\t<font size=\"+1\"><b>ScapaWinPerfSetCounterValue</b></font>(iterationsCounterId, iterationsCount);                          <font color=\"green\">// Iterations Count.</font>\r\n");
		html.append("\t\t<font size=\"+1\"><b>ScapaWinPerfSetInstanceValue</b></font>(randomPctCounterId, fooInstanceId, ((<font color=\"blue\">double</font>)rand() % 100))/10; <font color=\"green\">// Random number between 0 and 100.</font>\r\n");
		html.append("\t\t<font size=\"+1\"><b>ScapaWinPerfSetInstanceValue</b></font>(randomPctCounterId, barInstanceId, rand() % 30 + 20);          <font color=\"green\">// Random integer between 20 and 50.</font>\r\n");
		html.append("\r\n");
		html.append("\t\t<font size=\"+1\"><b>ScapaWinPerfSampleValues</b></font>(); <font color=\"green\">// Send the new Counter and Instance values to remote Client (this is inherently a 'sample-point').</font>\r\n");
		html.append("\r\n");
		html.append("\t\titerationsCount++; <font color=\"green\">// Increment the iterations counter.</font>\r\n");
		html.append("\r\n");
		html.append("\t\t<b>ScapaAutoEndLoop</b>(<font color=\"purple\">SUCCESS</font>); <font color=\"green\">// Signal the end of a Script Main-Loop Iteration and report the result.</font>\r\n");
		html.append("\t}\r\n");
		html.append("\r\n");
		html.append("\t<b>ScapaFinish</b>(<font color=\"purple\">SUCCESS</font>); <font color=\"green\">// Signal the end of Script Finalisation, report the result, and disconnect from the Client.</font>\r\n");
		html.append("\r\n");
	    html.append("\t<font color=\"blue\">return</font> <font color=\"purple\">SUCCESS</font>;\r\n");
		html.append("}\r\n");
		html.append("</pre>\r\n");
		html.append("</div>\r\n");
		
		return html.toString();
	}
}
