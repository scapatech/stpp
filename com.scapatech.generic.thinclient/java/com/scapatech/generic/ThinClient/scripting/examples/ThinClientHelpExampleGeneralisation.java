package com.scapatech.generic.ThinClient.scripting.examples;

import java.util.ArrayList;

import com.scapatech.generic.ThinClient.ThinClientHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class ThinClientHelpExampleGeneralisation extends ThinClientHelp
{
	public ThinClientHelpExampleGeneralisation(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "scripting_example_generalisation");
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
			
			helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, getCodeHtml()));
			
			helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, getGenFileHtml()));
		}
		return helpObjects;
	}

	private String getCodeHtml()
	{
		StringBuffer html = new StringBuffer();
		
		html.append("<div style=\"background: ghostwhite; margin: 10px; padding: 10px; border: 1px solid lightgray;\">\r\n");
		html.append("<pre class=\"ccode\">\r\n");
		html.append("<font color=\"gray\">#include</font> <font color=\"red\">&lt;bbexternal.h&gt;</font>\r\n");
		html.append("<font color=\"gray\">#include</font> <font color=\"red\">&lt;stdio.h&gt;</font>\r\n");
		html.append("\r\n");
		html.append("<font color=\"green\">//================================================================================================================================\r\n");
		html.append("//\r\n");
		html.append("// The example illustrates how to use the Scapa Scripting API (specifically ScapaGetLocalString) to pick varied data values from\r\n");
		html.append("// a global data-pool. The data-pool (which is created from a Generalisation File) is held locally (by the Scapa Server Agent)\r\n");
		html.append("// but runtime selection of it's Variants (indices of data-rows) is subject to central control by the Client (Test).\r\n");
		html.append("//\r\n");
		html.append("//================================================================================================================================</font>\r\n");
		html.append("\r\n");
		html.append("<font color=\"gray\">#define</font> <font color=\"purple\">SUCCESS</font> 0\r\n");
		html.append("\r\n");
		html.append("<font color=\"gray\">#define</font> <font color=\"purple\">MONKEES</font>  <font color=\"red\">\"Monkees\"</font>  <font color=\"green\">// Group name (in Generalisation File).</font>\r\n");
		html.append("<font color=\"gray\">#define</font> <font color=\"purple\">FORENAME</font> <font color=\"red\">\"Forename\"</font> <font color=\"green\">// Parameter Name (Column 1 in Generalisation File).</font>\r\n");
		html.append("<font color=\"gray\">#define</font> <font color=\"purple\">SURNAME</font>  <font color=\"red\">\"Surname\"</font>  <font color=\"green\">// Parameter Name (Column 2 in Generalisation File).</font>\r\n");
		html.append("<font color=\"gray\">#define</font> <font color=\"purple\">UNKNOWN</font>  <font color=\"red\">\"Unknown\"</font>  <font color=\"green\">// Default picked value.</font>\r\n");
		html.append("\r\n");
		html.append("<font color=\"gray\">#define</font> <font color=\"purple\">FORENAME_CAPACITY</font> 8 <font color=\"green\">// The string-length of the longest Forename Variant (at least), plus 1 (for terminating null).</font>\r\n");
		html.append("<font color=\"gray\">#define</font> <font color=\"purple\">SURNAME_CAPACITY</font>  8 <font color=\"green\">// The string-length of the longest Surname Variant (at least), plus 1 (for terminating null).</font>\r\n");
		html.append("\r\n");
		html.append("<font color=\"blue\">int</font> main()\r\n");
		html.append("{\r\n");
		html.append("\t<font color=\"blue\">char</font> forename[<font color=\"purple\">FORENAME_CAPACITY</font>]; <font color=\"green\">// Create buffer for picked Forename.</font>\r\n");
		html.append("\t<font color=\"blue\">char</font> surname[<font color=\"purple\">SURNAME_CAPACITY</font>];   <font color=\"green\">// Create buffer for picked Surname.</font>\r\n");
		html.append("\r\n");
		html.append("\t<font color=\"blue\">char</font> msg[64]; <font color=\"green\">// Create buffer for log message.</font>\r\n");
		html.append("\r\n");
		html.append("\t<b>ScapaStart</b>(); <font color=\"green\">// Connect to the Client and signal the end of Script Initialisation.</font>\r\n");
		html.append("\r\n");
		html.append("\t<font color=\"blue\">while</font> (<b>ScapaAutoBeginLoop</b>()) <font color=\"green\">// While the Client (Test) is running, wait for it to next schedule the Script Main-Loop.</font>\r\n");
		html.append("\t{\r\n");
		html.append("\t\t<font color=\"green\">//================================================================================================================\r\n");
		html.append("\t\t// ScapaGetLocalString() requires that it's input/output buffer (4th argument) be initialised with an input\r\n");
		html.append("\t\t// value whose string-length is at least as great as that of any possible output value. The output value\r\n");
		html.append("\t\t// will be written-over the input value and will be automatically trimmed (if necessary) to either the\r\n");
		html.append("\t\t// string-length of the input value, or to the specified buffer capacity (5th argument) minus 1 (for the\r\n");
		html.append("\t\t// null-terminator), whichever is less.\r\n");
		html.append("\t\t//================================================================================================================</font>\r\n");
		html.append("\r\n");
		html.append("\t\tmemset(forename, <font color=\"red\">' '</font>, <font color=\"purple\">FORENAME_CAPACITY</font> - 1); <font color=\"green\">// Fill Forename buffer with spaces (or any non-null char),</font>\r\n");
		html.append("\t\tforename[<font color=\"purple\">FORENAME_CAPACITY</font> - 1] = <font color=\"red\">'\\0'</font>;       <font color=\"green\">// and make sure it's null-terminated.</font>\r\n");		
		html.append("\r\n");
		html.append("\t\tmemset(surname, <font color=\"red\">' '</font>, <font color=\"purple\">SURNAME_CAPACITY</font> - 1); <font color=\"green\">// Fill Surname buffer with spaces (or any non-null char),</font>\r\n");
		html.append("\t\tsurname[<font color=\"purple\">SURNAME_CAPACITY</font> - 1] = <font color=\"red\">'\\0'</font>;       <font color=\"green\">// and make sure it's null-terminated.</font>\r\n");		
		html.append("\r\n");
		html.append("\t\t<font size=\"+1\"><b>ScapaGetLocalString</b></font>(<font color=\"purple\">UNKNOWN</font>, <font color=\"purple\">MONKEES</font>, <font color=\"purple\">FORENAME</font>, forename, <font color=\"purple\">FORENAME_CAPACITY</font>); <font color=\"green\">// Generalise Forename.</font>\r\n");
		html.append("\t\t<font size=\"+1\"><b>ScapaGetLocalString</b></font>(<font color=\"purple\">UNKNOWN</font>, <font color=\"purple\">MONKEES</font>, <font color=\"purple\">SURNAME</font>, surname, <font color=\"purple\">SURNAME_CAPACITY</font>);    <font color=\"green\">// Generalise Surname.</font>\r\n");
		html.append("\r\n");
		html.append("\t\tsprintf_s(msg, <font color=\"blue\">sizeof</font>(msg), <font color=\"red\">\"The picked Monkee is %s %s\"</font>, forename, surname);	<font color=\"green\">// Create result message.</font>\r\n");
		html.append("\t\t<b>ScapaMsg</b>(msg); <font color=\"green\">// Log result message.</font>\r\n");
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

	private String getGenFileHtml()
	{
		StringBuffer html = new StringBuffer();
		
		html.append("<h3>Generalisation File Contents</h3>\r\n");
		html.append("<div style=\"background: ghostwhite; margin: 10px; padding: 10px; border: 1px solid lightgray;\">\r\n");
		html.append("<pre class=\"ccode\">\r\n");
		html.append("group	Monkees\r\n");
		html.append("picker	uniform\r\n");
		html.append("wraps	yes\r\n");
		html.append("Forename,Surname\r\n");
		html.append("Mickey,Dolenz\r\n");
		html.append("Michael,Nesmith\r\n");
		html.append("Peter,Tork\r\n");
		html.append("Davy,Jones\r\n");
		html.append("</pre>\r\n");
		html.append("</div>\r\n");
		
		return html.toString();
	}
}
