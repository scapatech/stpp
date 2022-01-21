package com.scapatech.sgi.algorithms;

import com.scapatech.sgi.SGIAlgorithm;

/**
 * A factory for the various search algorithms implemented in Scapa 
 * Technologies generalisation framework. 
 * 
 *  
 */
public class SGIAlgorithmFactory {
	public static final short 
		/** 
		 * Identifier for a breadth first search algorithm able to deal with graphs that are trees.
		 */
		TREE_BREADTH_FIRST_SEARCH_ALGORITHM 	= 0,
		/** 
		 * Identifier for a depth first search algorithm able to deal with graphs that are trees.
		 */
		TREE_DEPTH_FIRST_SEARCH_ALGORITHM		= 1,
		/** 
		 * Identifier for a breadth first search algorithm able to deal with graphs that are DAGs.
		 */
		DAG_BREADTH_FIRST_SEARCH_ALGORITHM		= 2,
		/** 
		 * Identifier for a depth first search algorithm able to deal with graphs that are DAGs.
		 */
		DAG_DEPTH_FIRST_SEARCH_ALGORITHM			= 3;
		
	
	/**
	 * Constructor for SGIAlgorithmFactory.
	 */
	private SGIAlgorithmFactory() {
		super();
	}
	
	
	/**
	 * Returns an instance of SGIAlgorithm conforming to the specified type,
	 * null if the type is not known.
	 * 
	 * @param algType the type of algorithm to be retrieved
	 */
	public static SGIAlgorithm getSGIAlgorithm(short algType) {
		switch (algType) {
			case TREE_BREADTH_FIRST_SEARCH_ALGORITHM	: 
				return new BreadthFirstSearchAlgorithm();
			case TREE_DEPTH_FIRST_SEARCH_ALGORITHM	:
				return new DepthFirstSearchAlgorithm();
			case DAG_BREADTH_FIRST_SEARCH_ALGORITHM	:
				return new DAGBreadthFirstSearchAlgorithm();
			case DAG_DEPTH_FIRST_SEARCH_ALGORITHM		:
				return new DAGDepthFirstSearchAlgorithm();
			default	:
				return null;
		}	
	}

}
