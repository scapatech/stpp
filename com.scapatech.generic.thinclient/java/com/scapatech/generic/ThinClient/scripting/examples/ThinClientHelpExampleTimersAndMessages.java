package com.scapatech.generic.ThinClient.scripting.examples;

import java.util.ArrayList;

import com.scapatech.generic.ThinClient.ThinClientHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class ThinClientHelpExampleTimersAndMessages extends ThinClientHelp
{
	public ThinClientHelpExampleTimersAndMessages(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "scripting_example_timersandmessages");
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
		html.append("<pre class=\"ccode\"><font color=\"gray\">#include</font> <font color=\"red\">&lt;bbexternal.h&gt;</font>\r\n");
		html.append("\r\n");
		html.append("<font color=\"green\">//============================================================================================================================================\r\n");
		html.append("//\r\n");
		html.append("// In this example some arbitrary Script activity is represented by the 2 functions; foo() and bar().\r\n");
		html.append("//\r\n");
		html.append("// The example illustrates how to use the Scapa Scripting API to time the 2 functions, and to record info, warning and error messages.\r\n");
		html.append("// Timers/Timings and messages data are sent to the Client which stores them in Test results-data.\r\n");
		html.append("//\r\n");
		html.append("//============================================================================================================================================</font>\r\n");
		html.append("\r\n");
		html.append("<font color=\"gray\">#define</font> <font color=\"purple\">SUCCESS</font> 0\r\n");
		html.append("<font color=\"gray\">#define</font> <font color=\"purple\">FAILURE</font> 1\r\n");
		html.append("<font color=\"gray\">#define</font> <font color=\"purple\">WARNING</font> 2\r\n");
		html.append("\r\n");
		html.append("<font color=\"gray\">#define</font> <font color=\"purple\">FOO</font> <font color=\"red\">\"Foo\"</font>\r\n");
		html.append("<font color=\"gray\">#define</font> <font color=\"purple\">BAR</font> <font color=\"red\">\"Bar\"</font>\r\n");
		html.append("\r\n");
		html.append("<font color=\"gray\">#define</font> <font color=\"purple\">START</font>\t<font color=\"red\">\"start\"</font>\r\n");
		html.append("<font color=\"gray\">#define</font> <font color=\"purple\">FINISH</font>\t<font color=\"red\">\"finish\"</font>\r\n");
		html.append("<font color=\"gray\">#define</font> <font color=\"purple\">FAIL</font>\t<font color=\"red\">\"fail\"</font>\r\n");
		html.append("\r\n");
		html.append("<font color=\"blue\">int</font> <i>foo</i>(<font color=\"blue\">void</font>) { <font color=\"blue\">return</font> <font color=\"purple\">SUCCESS</font>; }\r\n");
		html.append("<font color=\"blue\">int</font> <i>bar</i>(<font color=\"blue\">void</font>) { <font color=\"blue\">return</font> <font color=\"purple\">SUCCESS</font>; }\r\n");
		html.append("\r\n");
		html.append("<font color=\"blue\">int</font> main()\r\n");
		html.append("{\r\n");
		html.append("\t<font color=\"blue\">int</font> result = <font color=\"purple\">SUCCESS</font>;\r\n");
		html.append("\r\n");
		html.append("\t<b>ScapaStart</b>();\t<font color=\"green\">// Connect to the Client and signal the end of Script Initialisation.</font>\r\n");
		html.append("\r\n");
		html.append("\t<font color=\"blue\">while</font> (<b>ScapaAutoBeginLoop</b>())\t<font color=\"green\">// While the Client/Test is running, wait for it to schedule a Script Main-Loop Iteration.</font>\r\n");
		html.append("\t{\r\n");
		html.append("\t\t<font size=\"+1\"><b>ScapaTimer</b></font>(<font color=\"purple\">FOO</font>, <font color=\"purple\">START</font>); <font color=\"green\">// Signal start of Timer 'Foo'.</font>\r\n");
		html.append("\r\n");
		html.append("\t\t<font color=\"blue\">if</font> ((result = <i>foo</i>()) == <font color=\"purple\">SUCCESS</font>) <font color=\"green\">// Foo.</font>\r\n");
		html.append("\t\t{\r\n");
		html.append("\t\t\t<font size=\"+1\"><b>ScapaTimer</b></font>(<font color=\"purple\">FOO</font>, <font color=\"purple\">FINISH</font>); <font color=\"green\">// Signal successful completion of Timer 'Foo'.</font>\r\n");
		html.append("\r\n");
		html.append("\t\t\t<font size=\"+1\"><b>ScapaTimer</b></font>(<font color=\"purple\">BAR</font>, <font color=\"purple\">START</font>); <font color=\"green\">// Signal start of Timer 'Bar'.</font>\r\n");		
		html.append("\r\n");
		html.append("\t\t\t<font color=\"blue\">if</font> ((result = <i>bar</i>()) == <font color=\"purple\">SUCCESS</font>) <font color=\"green\">// Bar.</font>\r\n");
		html.append("\t\t\t{\r\n");
		html.append("\t\t\t\t<font size=\"+1\"><b>ScapaTimer</b></font>(<font color=\"purple\">BAR</font>, <font color=\"purple\">FINISH</font>); <font color=\"green\">// Signal successful completion of Timer 'Bar'.</font>\r\n");		
		html.append("\t\t\t\t<font size=\"+1\"><b>ScapaMsg</b></font>(<font color=\"red\">\"FooBar Succeeded.\"</font>); <font color=\"green\">// Log info message.</font>\r\n");		
		html.append("\t\t\t}\r\n");
		html.append("\t\t\t<font color=\"blue\">else</font>\r\n");
		html.append("\t\t\t{\r\n");
		html.append("\t\t\t\t<font size=\"+1\"><b>ScapaTimer</b></font>(<font color=\"purple\">BAR</font>, <font color=\"purple\">FAIL</font>); <font color=\"green\">// Signal failed completion of Timer 'Bar'.</font>\r\n");		
		html.append("\t\t\t\t<font size=\"+1\"><b>ScapaMsgStatus</b></font>(<font color=\"red\">\"Bar Failed!\"</font>, <font color=\"purple\">FAILURE</font>); <font color=\"green\">// Log error message.</font>\r\n");		
		html.append("\t\t\t}\r\n");
		html.append("\t\t}\r\n");
		html.append("\t\t<font color=\"blue\">else</font>\r\n");
		html.append("\t\t{\r\n");
		html.append("\t\t\t<font size=\"+1\"><b>ScapaTimer</b></font>(<font color=\"purple\">FOO</font>, <font color=\"purple\">FAIL</font>); <font color=\"green\">// Signal failed completion of Timer 'Foo'.</font>\r\n");		
		html.append("\t\t\t<font size=\"+1\"><b>ScapaMsgStatus</b></font>(<font color=\"red\">\"Foo Failed!\"</font>, <font color=\"purple\">WARNING</font>); <font color=\"green\">// Log warning message.</font>\r\n");		
		html.append("\t\t}\r\n");
		html.append("\r\n");
		html.append("\t\t<b>ScapaAutoEndLoop</b>(result); <font color=\"green\">// Signal the end of a Script Main-Loop Iteration and report the result.</font>\r\n");
		html.append("\t}\r\n");
		html.append("\r\n");
		html.append("\t<b>ScapaFinish</b>(<font color=\"purple\">SUCCESS</font>); <font color=\"green\">// Signal the end of Script Finalisation, report the result, and disconnect from the Client.</font>\r\n");
		html.append("\r\n");
	    html.append("\t<font color=\"blue\">return</font> result;\r\n");
		html.append("}\r\n");
		html.append("</pre>\r\n");
		html.append("</div>\r\n");
		
		return html.toString();
	}
}
