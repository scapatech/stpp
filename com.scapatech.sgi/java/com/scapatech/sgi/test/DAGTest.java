package com.scapatech.sgi.test;

import java.util.List;

import com.scapatech.sgi.SGIAlgorithm;
import com.scapatech.sgi.SGIAlgorithmInterruptException;
import com.scapatech.sgi.SGIProblemInstance;
import com.scapatech.sgi.SGISearchResult;
import com.scapatech.sgi.algorithms.SGIAlgorithmFactory;
import com.scapatech.sgi.graph.MetaDataNode;
import com.scapatech.sgi.graph.SGIGraph;
import com.scapatech.sgi.matcher.Matcher;
import com.scapatech.sgi.matcher.MatcherConfigDataModel;
import com.scapatech.sgi.search.SearchOptionsDataModel;



public class DAGTest {
 
    
    public static void main(String[] args) {
    	/*
        SGIMetaDataConstructor mdc = 
            new DAGTestMetaDataConstructor(2);
        System.out.println("Pattern: "+mdc.getPattern());
        System.out.println("Model: "+mdc.getModel());
        
        SGIProblemInstance spi = 
            new SGIProblemInstance(mdc.getPattern(), mdc.getModel());
        */    
        GraphReader gr = new GraphReader();
        
        String file = args[0];
        
        Integer time;
        try {
        	time = new Integer(args[1]);
        } catch(NumberFormatException ex) {
        	//ex.printStackTrace();
        	time = null;	
        }
        
        Integer result;
        try {
        	result = new Integer(args[2]);
        } catch(NumberFormatException ex) {
        	//ex.printStackTrace();
        	result = null;	
        }
        
        String startNode = args[3];
        
        SGIProblemInstance spi = gr.readGraph(file);

		SGIGraph mgr = spi.getPatternGraph();
		List indLs = mgr.getNodeList();
		MetaDataNode nextNode;
		String value, index;
        for (int i = 0; i < indLs.size(); i++) {
        	nextNode = (MetaDataNode)indLs.get(i);	
        	value = nextNode.getValue();
        	index = nextNode.getIndex();
        	
        	List adjNodes = mgr.getAdjacentNodes(index);
        	System.out.print(index+":"+value+" >> ");
        	for (int ii = 0; ii < adjNodes.size(); ii++) {
        		System.out.print(" "+(mgr.getNode((String)adjNodes.get(ii))).getIndex());	
        	}
        	System.out.println("");
        }
        
        MatcherConfigDataModel mcdm = 
            new MatcherConfigDataModel( 
                    spi.getPatternGraph().getEdgeProperties(),
                    spi.getPatternGraph().getNodeProperties(), 
                    Boolean.FALSE                               );
        Matcher m = new Matcher(mcdm);
        SearchOptionsDataModel opt = new SearchOptionsDataModel();
        opt.setTimeBound( time );
        opt.setResultBound( result );
        
        SGIAlgorithm alg = 
				SGIAlgorithmFactory.getSGIAlgorithm(SGIAlgorithmFactory.DAG_DEPTH_FIRST_SEARCH_ALGORITHM);
        
        String searchType = args[4];
        
        if (searchType == null) {
        	System.out.println("No search type selected.");	
        } else if (searchType.equals("DF")) {
        	SGISearchResult rs2;
        	rs2 = df(spi, m, opt, startNode);
        	System.out.println("DEPTH FIRST SEARCH");
        	System.out.println("Mappings: \n");
            for (int i = 0; i < rs2.getNodeIndexMappingsList().size(); i++) {
            	System.out.println(rs2.getNodeIndexMappingsList().get(i));
            }
        } else if (searchType.equals("BF")) {
        	SGISearchResult rs1;
        	rs1 = bf(spi, m, opt, startNode);
        	System.out.println("BREADTH FIRST SEARCH");
            System.out.println("Mappings: \n");
            for (int i = 0; i < rs1.getNodeIndexMappingsList().size(); i++) {
            	System.out.println(rs1.getNodeIndexMappingsList().get(i));
            }
        } else if (   searchType.equals("DF+BF")
        			|| searchType.equals("BF+DF")
        			|| searchType.equals("DFBF")
        			|| searchType.equals("BFDF")) {
        	SGISearchResult rs1, rs2;
        	rs1 = bf(spi, m, opt, startNode);
        	rs2 = df(spi, m, opt, startNode);
        	System.out.println("BREADTH FIRST SEARCH");
            System.out.println("Mappings: \n");
            for (int i = 0; i < rs1.getNodeIndexMappingsList().size(); i++) {
            	System.out.println(rs1.getNodeIndexMappingsList().get(i));
            }
        	System.out.println("DEPTH FIRST SEARCH");
        	System.out.println("Mappings: \n");
            for (int i = 0; i < rs2.getNodeIndexMappingsList().size(); i++) {
            	System.out.println(rs2.getNodeIndexMappingsList().get(i));
            }        	
        } else {
        	System.out.println("No search type selected.");	
        }
    }
    
    private static SGISearchResult bf(SGIProblemInstance spi, Matcher m, SearchOptionsDataModel opt, String startNode) {
        SGISearchResult rs1 = null;
        
        SGIAlgorithm alg1 = 				
        		SGIAlgorithmFactory.getSGIAlgorithm(SGIAlgorithmFactory.DAG_BREADTH_FIRST_SEARCH_ALGORITHM);
		  try {
        	System.out.println("BREADTH FIRST SEARCH");
        		alg1.setConfiguration(spi, m, opt, startNode);
            rs1 = alg1.execute();
            System.out.println("Mappings: \n");
            for (int i = 0; i < rs1.getNodeIndexMappingsList().size(); i++) {
            	System.out.println(rs1.getNodeIndexMappingsList().get(i));
            }
            System.out.println("Mappings: \n"+rs1.getNodeIndexMappingsList());
        } catch(SGIAlgorithmInterruptException ex) {
            //ex.printStackTrace();   
        } catch(OutOfMemoryError ex) {
        	//ex.printStackTrace();	
        } catch(Exception ex) {
        	//ex.printStackTrace();	
        }
    	/*
        	System.out.println("BREADTH FIRST SEARCH");
            System.out.println("Mappings: \n");
            for (int i = 0; i < rs1.getNodeMappingsList().size(); i++) {
            	System.out.println(rs1.getNodeMappingsList().get(i));
            }
        */
    	return rs1;
    }
    
    private static SGISearchResult df(SGIProblemInstance spi, Matcher m, SearchOptionsDataModel opt, String startNode) {
        SGISearchResult rs2 = null;        
        
        SGIAlgorithm alg2 = 
        	SGIAlgorithmFactory.getSGIAlgorithm(SGIAlgorithmFactory.DAG_DEPTH_FIRST_SEARCH_ALGORITHM);

        try {
        	System.out.println("DEPTH FIRST SEARCH");
        		alg2.setConfiguration(spi, m, opt, startNode);
            rs2 = alg2.execute();
            System.out.println("Mappings: \n");
            for (int i = 0; i < rs2.getNodeIndexMappingsList().size(); i++) {
            	System.out.println(rs2.getNodeIndexMappingsList().get(i));
            }
            System.out.println("Mappings: \n"+rs2.getNodeIndexMappingsList());
        } catch(SGIAlgorithmInterruptException ex) {
            //ex.printStackTrace();   
        } catch(OutOfMemoryError ex) {
        	//ex.printStackTrace();	
        } catch(Exception ex) {
        	//ex.printStackTrace();	
        }
		/*
        	System.out.println("DEPTH FIRST SEARCH");
        	System.out.println("Mappings: \n");
            for (int i = 0; i < rs2.getNodeMappingsList().size(); i++) {
            	System.out.println(rs2.getNodeMappingsList().get(i));
            }
        */
    	return rs2;
    }
}