package com.scapatech.sgi.test;

import com.scapatech.sgi.SGIProblemInstance;
import com.scapatech.sgi.graph.SGIGraph;

/**
 * @author stefan
 *
 * To change this generated comment edit the template variable "typecomment":
 * Window>Preferences>Java>Templates.
 * To enable and disable the creation of type comments go to
 * Window>Preferences>Java>Code Generation.
 */
public class GraphReaderTest {

	public static void main(String[] args) {
		String graphSource = args[0];
		
		System.out.println("Reading "+graphSource);
		
		GraphReader gr = new GraphReader();
		
		SGIProblemInstance sgi = gr.readGraph(graphSource);
		
		SGIGraph pattern = sgi.getPatternGraph();
		SGIGraph model = sgi.getModelGraph();
		
		    	
    	System.out.println("pattern = \n" + pattern.toString());
    	System.out.println("model = \n" + model.toString());		
	}
}
