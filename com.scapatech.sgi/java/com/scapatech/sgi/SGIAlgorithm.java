package com.scapatech.sgi;


//import org.w3c.dom.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import com.scapatech.sgi.graph.MetaDataEdge;
import com.scapatech.sgi.graph.MetaDataNode;
import com.scapatech.sgi.graph.SGIGraph;
import com.scapatech.sgi.matcher.Matcher;
import com.scapatech.sgi.search.SearchOptionsDataModel;
import com.scapatech.utils.RandomInteger;

/**
 * <code>SGIAlgorithm</code> serves as a blueprint for all subgraph 
 * isomorphism search algorithms. It provides a number of methods and inner
 * classes that are likely to be needed for most search algorithms.
 * In order to extend this class and implement search algorithms the 
 * <code>match</code> and <code>sendMessage</code> methods have to be 
 * implemented. Examples for search algorithms extending this class
 * are <code>DepthFirstSearchAlgorithm</code> and <code>BreadthFirstSearchAlgorithm</code>.
 * The <code>execute</code> method starts a search algorithm and provides 
 * problem description (pattern and model graph data) and further arguments
 * to customise the search.
 * <BR>
 * SGI is an abbreviation for subgraph isomorphism. This is a well known 
 * search problem in which isomorphisms of a graph should be determined.
 * In this special case of this problem the graph for which isomorphisms are 
 * sought (called pattern graph) is a subgraph of the graph in which 
 * isomorphisms of it can be found (called the model graph). 
 * Two graphs are considered isomorph if they are <b>structurally equivalent</b>, 
 * that is, if they have the same pattern of connections. An isomorphism 
 * between two graphs is a mapping of nodes and edges from the pattern graph
 * onto the model graph that preserves this <b>structural equivalence</b>.
 * In addition nodes and edge might be labelled and/or directed. In this case
 * the isomorphism must preserve the labelling as well.
 * <BR>
 *
 */
public abstract class SGIAlgorithm extends Thread {
   private SGIGraph pattern, model;
   private SGIProblemInstance sgiProblem;
   private ArrayList matchSet, abandonedSearch;
   private ArrayList sgiList;
   //private Element start;
   private MetaDataNode start;
   private Matcher matcher;
   private Integer timeBound, resultBound;
   private long startTime;
   private SGISearchResult sgiSearchResult;
   private SearchOptionsDataModel options;
   private String modelNodeSelectionMode, 
                  patternNodeSelectionMode,
                  startNodeIndex;
   
   private boolean running = true;
   private boolean canceled = false;
   private int currentResultCount = 0;
   
   /**
    * Default constructor. Creates an instance of SGIAlgorithm. 
    */
   public SGIAlgorithm() {}
   
   
   /**
    * Provides the configuration for a search to be performed.
    * 
    * @param problem description of the subgraph isomorphism to be solved, provides
    *        access to graph data
    * @param matcher provides methods for customised matching of graph edges/nodes
    * @param options represents a set of settings that have been selected for 
    *        application in the execution of this algorithm; options include 
    *        a time bound, result bound, startegies for selecting nodes for
    *        matching
    * @param index of pattern graph node which will be the starting point of the search
    *
    * @throws com.scapatech.sgi.SGIAlgorithmInterruptException if problem, matcher and/or
    * 			options are invalid (i.e. null)
    */
   public void setConfiguration(
   						SGIProblemInstance problem, Matcher matcher, 
                  	SearchOptionsDataModel options, String startNode) 
                  			throws SGIAlgorithmInterruptException {
                  		
      if ((problem == null) || (matcher == null) || (options == null)) {
         throw new SGIAlgorithmInterruptException("Invalid argument"); 
      }
      
      this.options = options;
      this.matcher = matcher; 
      sgiProblem = problem;

		startNodeIndex = startNode;

      this.startTime = System.currentTimeMillis();
      this.timeBound = options.getTimeBound();
      this.resultBound = options.getResultBound();
      this.patternNodeSelectionMode = options.getPatternNodeSelectionMode();
      this.modelNodeSelectionMode = options.getModelNodeSelectionMode();
                 
      // get pattern and model graph from problem instance
      model = sgiProblem.getModelGraph();
      pattern = sgiProblem.getPatternGraph();
                  		
   }
   
   
   /** 
    * If the algorithm is run in its own thread it will be started using
    * this method.
    */
   public void run() {
   	execute();	
   }
   
   /**
    * Starts the search algorithm using the data provided through
    * <code>SGIProblemInstance</code> and the customised <code>Matcher</code>.
    * Time bound, result bound and other options concerning the search to
    * be performed are provided through an instance of 
    * <code>SearchOptionsDataModel</code>. The search will be stopped when
    * either the time or result bound have been met or a complete search has
    * been performed.
    * <BR>
    * NOTE that the time and/or result bound based abortion of the algorithm
    * has to be implemented in the match method. Methods for testing for these
    * conditions are however available.
    * 
    * @return an instance of <code>SGISearchResult</code> storing the results
    *         of the performed search
    * @see #setConfiguration
    */
   public final SGISearchResult execute() {//throws SGIAlgorithmInterruptException {
      
      setRunning(true);
      
      sgiList = new ArrayList();
      matchSet = new ArrayList();
      abandonedSearch = new ArrayList();
      
      // if the pattern graph is empty we can stop immediately
      if (pattern.getEdgeCount() == 0) {
      	sgiSearchResult = 
      		new SGISearchResult(
      					sgiProblem, 
      					sgiList, 
      					"", 
      					0, 
      					"Pattern graph contains no edges.");
      					
      	setRunning(false);
      	
      	return sgiSearchResult;
      }
          
      //System.out.println("pattern: "+pattern.getEdgeList());
      //System.out.println("\n\nmodel: "+model.getEdgeList());
      //search will be initiated from the center node of the pattern graph
      
      if (startNodeIndex == null) {
         startNodeIndex = pattern.getCenter().getIndex();
      }
      
      String startNodeDegree = ""+pattern.getDegree(startNodeIndex);
      
      // the edges adjacent to this start node build the initial list of
      // edges that have to be matched; the order in which the remaining 
      // pattern edges are searched depends on the implementation of the
      // algorithm
      List patternCurrent = new ArrayList();
      patternCurrent.add( 
         getOrdered( pattern.getAdjacentEdges(startNodeIndex), 
                     pattern, startNodeIndex, patternNodeSelectionMode        ) );
      //System.out.println("pc init is: "+patternCurrent);
      // set current list for model graph to open list for model graph
      // the initial list of model edges the initial pattern edges can be matched 
      // against includes all edges in model graph
      List modelCurrent = new ArrayList();
      
      modelCurrent.add( 
         getOrdered( model.getEdgeList(), model, null, SearchOptionsDataModel.RANDOM_SELECT ) );
      
      //modelCurrent.add( 
      //   getOrdered( model.getEdgeList(), model, null, modelNodeSelectionMode ) );
      //System.out.println("mc init is: "+modelCurrent);
      
      // create an initial instance of SearchMonitor which will be used to 
      // record individual search paths
      SearchMonitor monitor = new SearchMonitor((ArrayList)pattern.getEdgeList());    
      
      //sendMessage("\n\nStarting new search ...");
      //sendMessage("Start node is "+startNodeIndex);
      
      // start the actual matching process using the two initial lists, initial
      // monitor
      String message;
      
      try {
         match(patternCurrent, modelCurrent, true, -1, monitor);
         setRunning(false);
         message = "complete";
      } catch(SGIAlgorithmInterruptException ex) {
         setRunning(false);
         //ex.printStackTrace();
         message = ex.getMessage();
      } catch(java.lang.OutOfMemoryError ex) {
      	setRunning(false);
      	//ex.printStackTrace();
         message = "OutOfMemory";  
      }
      
      //sendMessage("Result count: "+this.getCurrentResultCount());
      //sendMessage("Search time (ms): "+this.getRunTime());
     
      // create the list of complete matches that will be returned
      for (int i = 0; i < matchSet.size(); i++) {
         //sgiList.add( ((PatternMatch)matchSet.get(i)).getMatchElement() ); 
         sgiList.add( (PatternMatch)matchSet.get(i) ); 
      }

      String startNode = startNodeIndex + " ("+startNodeDegree+")";

      sgiSearchResult = new SGISearchResult(sgiProblem, sgiList, startNode, getRunTime(), message);
		
		
		setRunning(false);
		
      return sgiSearchResult;
   }
   
   
   /**
    * Returns the result of the most recent run of this algorithm. Null if the 
    * algorithm has not been executed yet.
    */
   public final SGISearchResult getSGISearchResult() {
   	return this.sgiSearchResult;	
   }
   
   
   /**
    * Implement this method to do the actual matching of two graphs 
    * represented as two lists of lists of edges. This method is intended
    * to be called recursively and has to take care of determining
    * when a search has been completed and storing its results.
    *
    * @param pc a list of lists of edges of the pattern graph
    * @param mc a list of lists of edges of the model graph
    * @param newDepth true if the call to this method represents matching
    *        of elements one level deeper than the previous depth
    * @param prevDepth the depth of the search from which this method
    *        was called
    * @param monitor an instance of <code>SearchMonitor</code> that is
    *        recording the progress of the search
    * @exception com.scapatech.sgi.SGIAlgorithmInterruptException
    *            should be thrown when the the Algorithm is interrupted 
    *            because of the time or result bound
    */
   public abstract void match(List pc, List mc, boolean newDepth, 
                              int prevDepth, SearchMonitor monitor) 
                                    throws SGIAlgorithmInterruptException;
   
   /**
    * Implement this method i.e. send a message to a GUI component.
    */
   protected abstract void sendMessage(Object aMessage);
   

   /**
    * Returns the <code>Matcher</code> object that has been set for the current 
    * run of the algorithm. Use this method to get access to the set 
    * <code>Matcher</code> instance (i.e. when implementing the match method).
    *
    * @see com.scapatech.sgi.matcher.Matcher
    */
   protected final Matcher getMatcher() {
      return this.matcher;
   }
   
   
   /**
    * Returns an instance of <code>SGIGraph</code> representing the pattern
    * graph used in the current run of the algorithm.
    *
    * @see com.scapatech.sgi.graph.SGIGraph
    */
   protected final SGIGraph getPatternGraph() {
      return this.pattern;
   }
   
   
   /**
    * Returns an instance of <code>SGIGraph</code> representing the model
    * graph used in the current run of the algorithm.
    *
    * @see com.scapatech.sgi.graph.SGIGraph
    */
   protected final SGIGraph getModelGraph() {
      return this.model;
   }
   
   
   /**
    * Stores a found match/isomorphism for the pattern graph. Use this method
    * in the implementation of the match method to record a match.
    *
    * @param completeMatch an instance of <code>PatternMatch</code> that records
    *        the mapping of edges/nodes between the pattern graph and one of
    *        its isomorphisms in model graph
    */
   protected final void storeMatch(PatternMatch completeMatch) {
      matchSet.add(completeMatch);
      setCurrentResultCount(matchSet.size());
      //System.out.println("Store match No. "+getCurrentResultCount());
   }
   
   
   /**
    * Stores an imcomplete match/abandoned search path for the pattern graph. 
    * Use this method in the implementation of the match method to record an
    * incomplete match.
    *
    * @param incompleteMatch a List of <code>PathMatch</code> instances 
    */
   protected final void storeIncompleteMatch(List incompleteMatch) {
      abandonedSearch.add(incompleteMatch);
   }
   
   
   /**
    * Returns an Integer representing the time bound (in milli seconds) 
    * set for this search. NOTE that this can be null.
    */
   protected final Integer getTimeBound() {
      return this.timeBound;
   }
   
   
   /**
    * Returns an Integer representing the result bound  
    * set for this search. NOTE that this can be null.
    */
   protected final Integer getResultBound() {
      return this.resultBound;
   }
   
   
   /**
    * Returns a <code>long</code> representing the system time (in milliseconds)
    * at which the search algorithm was started.
    */
   protected final long getStartTime() {
      return this.startTime;
   }
   
   
   /**
    * Returns a <code>long</code> representing the time (in milliseconds)
    * the search algorithm took to run.
    */
   private long getRunTime() {
      long runTime = System.currentTimeMillis()-getStartTime();
      return runTime;
   }
   
   
   /**
    * Returns true if the time (in milliseconds) the algorithm has been 
    * running for exceeds the set time bound. Returns false if the time 
    * bound has not been exceeded or if no time bound has been specified.
    */
   protected final boolean isOutOfTime() {
      if (getTimeBound() == null) {
         return false; 
      } else {
         if (System.currentTimeMillis()-getStartTime() > getTimeBound().longValue()) {
            return true;
         } else {
            return false;  
         }
      }
   }
   
   
   /**
    * Returns true if the number of already found matches/isomorphisms is equal
    * or greater than the specified result bound, false otherwise or if no 
    * result bound has been specified.
    */
   protected final boolean hasFoundResults() {
      if (getResultBound() == null) {
         return false;
      } else {
         if (getCurrentResultCount() >= getResultBound().intValue()) {
            return true;
         } else {
            return false;  
         }
      }
   }
   
   
   /**
    * Returns a list of <code>MetaDataEdge</code> instances that represent 
    * the next layer in
    * the pattern graph that will be used for matching. These are retrieved
    * based on a list of <code>PathMatch</code> objects that store a pair
    * of pattern and model edges that have been matched.
    *
    * @param matchList a List of Lists of <code>PathMatch</code> objects; 
    *        each <code>PathMatch</code> represents a pair of edges that
    *        have been matched;
    *        each list of <code>PathMatch</code>s corresponds to matching 
    *        pairs of edges at the same layer in the search tree. The first 
    *        list corresponds to the first layer in the search tree, the second
    *        to the second layer and so on ...
    * @return a list of <code>MetaDataEdge</code> instances 
    * @see com.scapatech.sgi.SGIAlgorithm.PathMatch
    */
   protected final List getNextPatternLayer(List matchList, SearchMonitor monitor) {
      List lastMatch, nextLayer = new ArrayList();
      int matchCount;
      PathMatch pm;
      String extendNodeIndex = null, 
             edgeIndex = null;
      
      int last = matchList.size()-1;
      lastMatch = (List)matchList.get(last);      
      matchCount = lastMatch.size();
      
      List nextBatch = null;
      
      for (int i = 0; i < matchCount; i++) {
         pm = (PathMatch)lastMatch.get(i);
         if (pm.isExtendSecond()) {
            extendNodeIndex = pm.getPatternPath().getNode2();
         } else {
            extendNodeIndex = pm.getPatternPath().getNode1();
         }
         edgeIndex = pm.getPatternPath().getIndex();
         
         // in case of using a depth-first search the last list in matchList will
         // always only have one element; not so in the case of breadth-first search,
         // which means that the list of edges returned by this method represents the
         // result of extending different nodes; the index of the extended node has to be
         // known to perform the ordering of edges, thus after extending a node we
         // have to order the result list immediately before adding it to the 
         // result list (nextLayer); this will actually lead to a list that has ordered
         // sub-sets, but is not overall ordered; however if matching an edge against
         // these edges in our list only one of these subsets will hold valid matches;
         // there is actually an ineffeciency here in the way breadth-first search works,
         // that should be resolved at some point !!!!!
         //System.out.println("extend node "+extendNodeIndex);
         nextBatch = getOrdered( 
               			pattern.getAdjacentEdges(extendNodeIndex, edgeIndex),
               			getPatternGraph(), 
               			extendNodeIndex, 
               			patternNodeSelectionMode );
               			
         for (int ii = 0; ii < nextBatch.size(); ii++) {
         	if (  !nextLayer.contains(nextBatch.get(ii))
         		&& !monitor.getMatchedPatternEdges().contains( ((MetaDataEdge)nextBatch.get(ii)).getIndex() )) {
         		nextLayer.add( nextBatch.get(ii) );
         	} else {
         		//System.out.println(nextBatch.get(ii) +" is a pattern duplicate");	
         	}
         }

      }
      
      //return getOrdered(nextLayer, getPatternGraph(), 
      //                  extendNodeIndex, patternNodeSelectionMode);
      //System.out.println("NEXT PATTERN LAYER for "+extendNodeIndex+": "+nextLayer);
      return nextLayer;
   }
   
   
   /**
    * Returns a list of <code>MetaDataEdge</code> instances that represent 
    * the next layer in
    * the model graph that will be used for matching. These are retrieved
    * based on a list of <code>PathMatch</code> objects that store a pair
    * of pattern and model edges that have been matched.
    *
    * @param matchList a List of Lists of <code>PathMatch</code> objects; 
    *        each <code>PathMatch</code> represents a pair of edges that
    *        have been matched;
    *        each list of <code>PathMatch</code>s corresponds to matching 
    *        pairs of edges at the same layer in the search tree. The first 
    *        list corresponds to the first layer in the search tree, the second
    *        to the second layer and so on ...
    * @return a list of <code>MetaDataEdge</code> instances 
    * @see com.scapatech.sgi.SGIAlgorithm.PathMatch
    */
   protected final List getNextModelLayer(List matchList, SearchMonitor monitor) {
      List lastMatch, nextLayer = new ArrayList();
      int matchCount;
      PathMatch pm;
      String extendNodeIndex = null, 
             edgeIndex = null;
      
      int last = matchList.size()-1;
      lastMatch = (List)matchList.get(last);      
      matchCount = lastMatch.size();
      
      List nextBatch = null;
      
      for (int i = 0; i < matchCount; i++) {
         pm = (PathMatch)lastMatch.get(i);
         
         if (pm.isExtendSecond() && !pm.isCrossMatch()) {
            extendNodeIndex = pm.getModelPath().getNode2();
         } else if (pm.isExtendSecond() && pm.isCrossMatch()) {
            extendNodeIndex = pm.getModelPath().getNode1();
         } else if (!pm.isExtendSecond() && !pm.isCrossMatch()) {
            extendNodeIndex = pm.getModelPath().getNode1();
         //} else if (!pm.isExtendSecond() && pm.isCrossMatch()) {
         } else {
            extendNodeIndex = pm.getModelPath().getNode2();
         }
         
         edgeIndex = pm.getModelPath().getIndex();
         
         // in case of using a depth-first search the last list in matchList will
         // always only have one element; not so in the case of breadth-first search,
         // which means that the list of edges returned by this method represents the
         // result of extending different nodes; the index of the extended node has to be
         // known to perform the ordering of edges, thus after extending a node we
         // have to order the result list immediately before adding it to the 
         // result list (nextLayer); this will actually lead to a list that has ordered
         // sub-sets, but is not overall ordered; however if matching an edge against
         // these edges in our list only one of these subsets will hold valid matches;
         // there is actually an ineffeciency here in the way breadth-first search works,
         // that should be resolved at some point !!!!!
         nextBatch = getOrdered(
               			model.getAdjacentEdges(extendNodeIndex, edgeIndex, true), 
               			getModelGraph(),
               			extendNodeIndex,
               			modelNodeSelectionMode );
               			
         for (int ii = 0; ii < nextBatch.size(); ii++) {
         	if (  !nextLayer.contains(nextBatch.get(ii)) 
      		    && !monitor.getMatchedModelEdges().contains( ((MetaDataEdge)nextBatch.get(ii)).getIndex() )) {
            		nextLayer.add( nextBatch.get(ii) );
         	} else {
         		//System.out.println(nextBatch.get(ii) +" is a model duplicate");	
         	}
         }
      }
      /////// this would return incorrect results (see above)
      //return getOrdered(nextLayer, getModelGraph(), 
      //                  extendNodeIndex, modelNodeSelectionMode);
      //System.out.println("NEXT MODEL LAYER for "+extendNodeIndex+": "+nextLayer);
      
      return nextLayer;
   }
   
   
   /**
    * Returns a list of <code>MetaDataEdge</code> instances that have been
    * re-ordered in accordance with an ordering strategy that is referenced
    * as the mode argument of this method.
    * <BR> 
    * This method is called when the next pattern or model layer have been 
    * retrieved
    *
    * @param edges an unordered list of <code>MetaDataEdge</code> instances
    * @param graph the graph these edges are part of
    * @param extendNodeIndex index of the node that is the node all of these
    *        edges have in common
    * @param mode the ordering strategythat should be applied
    */
   private List getOrdered(List edges, SGIGraph graph, 
                           String extendNodeIndex, String mode) {
      if (mode.equals(SearchOptionsDataModel.NO_PREFERENCE)) {
         return edges; 
      } else if (mode.equals(SearchOptionsDataModel.LARGEST_DEGREE_FIRST)) {
         return getOrderedByDegree(edges, graph, extendNodeIndex, true);
      } else if (mode.equals(SearchOptionsDataModel.SMALLEST_DEGREE_FIRST)) {
         return getOrderedByDegree(edges, graph, extendNodeIndex, false);
      } else if (mode.equals(SearchOptionsDataModel.RANDOM_SELECT)) {
         return getShuffled(edges);
      } else {
         return edges; 
      } 
   }
   
 
   /**
    * Returns a list of <code>MetaDataEdge</code> instances that have been
    * re-ordered in randomly.
    * <BR> 
    * This method is called when the next pattern or model layer have been 
    * retrieved.
    *
    * @param edges a list of <code>MetaDataEdge</code> instances
    */
   private List getShuffled(List edges) {
      List shuffled = new ArrayList();
      double rand;
      int randIndex, index;
      
      java.util.Random randGen = 
         new java.util.Random(System.currentTimeMillis());
      
      List pointers = new ArrayList();
      Integer pos;
      for (int i = 0; i < edges.size(); i++) {
         pos = new Integer(i);
         pointers.add(pos);
      }
      
      while (pointers.size() != 0) {
         rand = randGen.nextDouble();
         //randIndex = (int)Math.round(rand * (pointers.size()-1)); 
         //randIndex = (int)Math.floor(rand * pointers.size()); 
         randIndex = RandomInteger.nextInteger(pointers.size());
         index = ((Integer)pointers.get(randIndex)).intValue();
         
         shuffled.add(edges.get(index));
         pointers.remove(randIndex);
      }
      
      //for (int i = 0; i < edges.size(); i++) {
         //rand = Math.random();
     //    rand = randGen.nextDouble();
     //    index = (int)Math.round(rand * shuffled.size());
     //    shuffled.add(index, edges.get(i));
     // }
      
      return shuffled;
   }
 
 
   /**
    * Returns a list of <code>MetaDataEdge</code> instances that have been
    * re-ordered according to the degree of the node in these edges that 
    * is not equal to the node whose index is given as extendNodeIndex.
    *
    * @param unsorted an unordered list of <code>MetaDataEdge</code> instances
    * @param graph the graph these edges are part of
    * @param extendNodeIndex index of the node that is the node all of these
    *        edges have in common
    * @param descending true if the edges should be ordered in a descending
    *        fashion, false if they should be ordered ascending
    */
   private List getOrderedByDegree(List unsorted, SGIGraph graph, 
                                   String extendNodeIndex, boolean descending) {        
      List sorted = new ArrayList();
      MetaDataEdge nextForSort, nextForTest1, nextForTest2;
      int sortDegree, sort1, sort2;
      String nodeForSortIndex, nextForTest1Index, 
             nextForTest2Index;
      
      if (descending) {
         for (int i = 0; i < unsorted.size(); i++) {
            nextForSort = (MetaDataEdge)unsorted.get(i);
            if (sorted.size() == 0) {
               sorted.add(nextForSort);
            } else if (sorted.size() == 1) {
               nodeForSortIndex = nextForSort.getNode2();
               if (nodeForSortIndex.equals(extendNodeIndex)) {
                  nodeForSortIndex = nextForSort.getNode1();
               }
               sortDegree = graph.getDegree( nodeForSortIndex );
               nextForTest1 = (MetaDataEdge)sorted.get(0); 
               nextForTest1Index = nextForTest1.getNode2();
               if (nextForTest1Index.equals(extendNodeIndex)) {
                  nextForTest1Index = nextForTest1.getNode1();
               }
               sort1 = graph.getDegree( nextForTest1Index );
               if (sortDegree > sort1) {
                  sorted.add(0, nextForSort);   
               } else {
                  sorted.add(nextForSort);   
               }
            } else {
               sortDegree = graph.getDegree( nextForSort.getNode2() );
            
               for (int ii = 1; ii < sorted.size(); ii++) {
                  nextForTest1 = (MetaDataEdge)sorted.get(ii-1); 
                  nextForTest1Index = nextForTest1.getNode2();
                  if (nextForTest1Index.equals(extendNodeIndex)) {
                     nextForTest1Index = nextForTest1.getNode1();
                  }
                  sort1 = graph.getDegree( nextForTest1Index );
                  nextForTest2 = (MetaDataEdge)sorted.get(ii); 
                  nextForTest2Index = nextForTest2.getNode2();
                  if (nextForTest2Index.equals(extendNodeIndex)) {
                     nextForTest2Index = nextForTest2.getNode1();
                  }                  
                  sort2 = graph.getDegree( nextForTest2Index );
                  if (sortDegree > sort1) {
                     sorted.add(ii-1, nextForSort);
                     break;
                  } else if ((ii == sorted.size()-1) && (sortDegree <= sort2)) {
                     sorted.add(nextForSort);
                     break;
                  } else if ((sortDegree <= sort1) && (sortDegree >= sort2)) {
                     sorted.add(ii, nextForSort);
                     break;
                  }
               }
            }
         }
      } else {
         for (int i = 0; i < unsorted.size(); i++) {
            nextForSort = (MetaDataEdge)unsorted.get(i);
            if (sorted.size() == 0) {
               sorted.add(nextForSort);
            } else if (sorted.size() == 1) {
               nodeForSortIndex = nextForSort.getNode2();
               if (nodeForSortIndex.equals(extendNodeIndex)) {
                  nodeForSortIndex = nextForSort.getNode1();
               }
               sortDegree = graph.getDegree( nodeForSortIndex );
               nextForTest1 = (MetaDataEdge)sorted.get(0); 
               nextForTest1Index = nextForTest1.getNode2();
               if (nextForTest1Index.equals(extendNodeIndex)) {
                  nextForTest1Index = nextForTest1.getNode1();
               }
               sort1 = graph.getDegree( nextForTest1Index );
               if (sortDegree < sort1) {
                  sorted.add(0, nextForSort);   
               } else {
                  sorted.add(nextForSort);   
               }
            } else {
               sortDegree = graph.getDegree( nextForSort.getNode2() );
            
               for (int ii = 1; ii < sorted.size(); ii++) {
                  nextForTest1 = (MetaDataEdge)sorted.get(ii-1); 
                  nextForTest1Index = nextForTest1.getNode2();
                  if (nextForTest1Index.equals(extendNodeIndex)) {
                     nextForTest1Index = nextForTest1.getNode1();
                  }                
                  sort1 = graph.getDegree( nextForTest1Index );
                  nextForTest2 = (MetaDataEdge)sorted.get(ii);
                  nextForTest2Index = nextForTest2.getNode2();
                  if (nextForTest2Index.equals(extendNodeIndex)) {
                     nextForTest2Index = nextForTest2.getNode1();
                  }                  
                  sort2 = graph.getDegree( nextForTest2Index );
                  if (sortDegree < sort1) {
                     sorted.add(ii-1, nextForSort);
                     break;
                  } else if ((ii == sorted.size()-1) && (sortDegree >= sort2)) {
                     sorted.add(nextForSort);
                     break;
                  } else if ((sortDegree >= sort1) && (sortDegree <= sort2)) {
                     sorted.add(ii, nextForSort);
                     break;
                  }
               }
            }
         }
      }  
      
      return sorted;
   }
   
      
   
   /**
    * Inner class used to store a match between two edges in pattern and model
    * graph. An instance of <code>PathMatch</code> records which edge in model
    * graph has been matched against an edge in pattern graph and how the two 
    * edges have been matched (node1/node1 and node2/node2 OR node1/node2 and
    * node2/node1). 
    */
   public final class PathMatch implements Cloneable {
      private MetaDataEdge patternPath, modelPath;
      private boolean cross, extend;
      
      
      /**
       * Creates an instance of <code>PathMatch</code>. 
       * <BR>
       * NOTE that due to the current implementation of <code>SGIGraph</code> and
       * the two sample algorithms the last argument of this class' constructor
       * will always be true, because when adjacent edges of a node are retrieved 
       * the edge is aligned such that the new nodes are always specified in the
       * "node2" attribute of the edge Elements.
       *
       * @param pattern the pattern edge in this match
       * @param model the model edge in this match
       * @param crossMatch false if node1 and node2 in pattern edge have been 
       *        matched against node1 and node2 in model edge, true if have
       *        the nodes of the two edges have been matched crosswise
       * @param extendSecond true if node2 of pattern edge represents the leaf
       *        node in the current state of the search; <code>PathMatch</code>
       *        instances are used to retrieve the next set of edges that have to
       *        be matched during a search, in order to do that it has to be 
       *        known which node in either pattern or model edge represents
       *        the last node matched (or current leaf node)
       */
      public PathMatch(MetaDataEdge pattern, MetaDataEdge model, 
                       boolean crossMatch, boolean extendSecond) {
         patternPath = pattern;
         modelPath = model;
         cross = crossMatch;
         extend = extendSecond;
      }
      
      
      /**
       * Creates a cloned version of this object.
       */
      public Object clone() {
         PathMatch o = null;
         try {
            o = (PathMatch)super.clone();
         } catch(CloneNotSupportedException ex) {
            //ex.printStackTrace();
         }
         o.patternPath = (MetaDataEdge)o.patternPath.clone();
         o.modelPath = (MetaDataEdge)o.modelPath.clone();

         return o;
      }
      
      
      /**
       * Returns an <code>MetaDataEdge</code> representing the pattern edge  
       * recorded in this instance of <code>PathMatch</code>.
       */
      public MetaDataEdge getPatternPath() {
         return patternPath; 
      }
      
      
      /**
       * Returns an <code>MetaDataEdge</code> representing the model edge  
       * recorded in this instance of <code>PathMatch</code>.
       */
      public MetaDataEdge getModelPath() {
         return modelPath; 
      }
      
      
      /**
       * True if the nodes of pattern and model edges recorded in this 
       * instance of <code>PathMatch</code> have been matched crosswise;
       * false otherwise.
       */
      public boolean isCrossMatch() {
         return cross; 
      }
      
      
      /**
       * True if the second node of pattern edge is the leaf node in 
       * the current state of the search, thus its adjacent egdes represent
       * the next set of edges to be matched. Together with the result of
       * <code>isCrossMatch</code> the current leaf node for the model edge
       * can be deternmined.
       */
      public boolean isExtendSecond() {
         return extend; 
      }
      
      
      /**
       * Returns a String representation of this path match.
       */
      public String toString() {
      	 StringBuffer sb = new StringBuffer();
      	 sb.append(patternPath.getNode1());
      	 sb.append("->");
      	 sb.append(patternPath.getNode2());
      	 sb.append("==");
      	 
      	 if (!isCrossMatch()) {
      	 	sb.append(modelPath.getNode1());
      	 	sb.append("->");
      	 	sb.append(modelPath.getNode2());	
      	 } else {
      	 	sb.append(modelPath.getNode2());
      	 	sb.append("->");
      	 	sb.append(modelPath.getNode1());	
      	 }
      	 return sb.toString();
         //return patternPath.getIndex()+"->"+modelPath.getIndex();
      }
   }
   
   
   /**
    * Custom inner class used to record a node match/mapping in 
    * <code>SearchMonitor</code>. <code>SearchMonitor</code> maintains
    * a hash map of matched nodes to check the consistency of further 
    * edge matches. <code>NodeMatch</code> instances are used as values
    * in this hash table. They store the index of the model node (as a String)
    * against which the pattern node (key of the hash map) has been matched.
    * It also provides a count of how often this node has been matched
    * against the node used as the hash map key (a graph can contain multiple
    * edges sharing the same node).
    */
   public final class NodeMatch implements Cloneable {
      private int occurences = 0;
      private String node;
      
      
      /**
       * Creates an instance of <code>NodeMatch</code> and sets the
       * count of occurrences to 1.
       *
       * @param nodeIndex the index of the node this <code>NodeMatch</code>
       *        represents
       */
      public NodeMatch(String nodeIndex) {
         node = nodeIndex;
         increase();
      }
      
      
      /**
       * Creates a cloned version of this object.
       */
      public Object clone() {
         Object o = null;
         try {
            o = super.clone();
         } catch(CloneNotSupportedException ex) {
            //ex.printStackTrace();
         }
         return o;
      }      
      
      
      /**
       * Increases the internal count of occurences by 1.
       */
      public void increase() {
         occurences++; 
      }


      /**
       * Decreases the internal count of occurences by 1.
       */
      public void decrease() {
         occurences--; 
      }
      
      
      /**
       * Returns the count of occurrences for the node represented
       * by this <code>NodeMatch</code> object.
       */
      public int getOccurrences() {
         return occurences; 
      }
      
      
      /**
       * Returns the index of the node represented by this instance of
       * <code>NodeMatch</code> as a String.
       */
      public String getNode() {
         return node; 
      }
      
      
      /**
       * Returns a String representation of this <code>NodeMatch</code>.
       */
      public String toString() {
         return node; 
      }
   }
   
   
   /**
    * <code>PatternMatch</code> stores a complete match/isomorphism between
    * the pattern graph and a subgraph of the model graph. 
    */
   public final class PatternMatch {
      private List edges;
      private HashMap nodes;
      
      
      /**
       * Creates an instance of <code>PatternMatch</code> based on the provided
       * edge and node mappings.
       *
       * @param edgeMatch a List of <code>PathMatch</code> elements which describes
       *        the mapping between graph edges
       * @param nodeMatch a HashMap of node mappings; pattern node indices are the 
       *        map's keys, <code>NodeMatch</code> instances represent the node in
       *        model graph the pattern node was mapped onto
       * @see com.scapatech.sgi.SGIAlgorithm.PathMatch
       * @see com.scapatech.sgi.SGIAlgorithm.NodeMatch
       */
      public PatternMatch(List edgeMatch, HashMap nodeMatch) {
         edges = edgeMatch;
         nodes = nodeMatch;
         //init();
      }
      
      
      /**
       * Initialises this instance of <code>PatternMatch</code>. Creates the
       * XML representation (a "match" <code>Element</code>) of this 
       * isomorphism. The "match" element has two children: "sgi" and "graph"
       * "sgi describes the mappings between nodes in pattern and model graph.
       * "graph" list the actual edges and nodes that make up the subgraph of
       * model graph that has been found to be isomorphic to the pattern graph.
       *
      private void init() {
         //Document doc = sgiProblem.getSGIDocument();
         PathMatch path;
         NodeMatch node;
         List pathList;
         //Element p, m, sgi, graph, mapping;
         //Attr type, from, to;
         // prepares "match" element
         //match = doc.createElement("match");
         //sgi = doc.createElement("sgi");
         //graph = doc.createElement("graph");
         //match.appendChild(sgi);
         //match.appendChild(graph);
         
         // runs through the list of PathMatch objects and creates 
         // appropriate "mapping" elements and adds them to "sgi";
         // clones model edges stored in PathMatch objects and adds
         // them to "graph"
         /*
         for (int i = 0; i < edges.size(); i++) {
            pathList = (List)edges.get(i);
            for (int ii = 0; ii < pathList.size(); ii++) {
              path = (PathMatch)pathList.get(ii);
              p = path.getPatternPath();
              m = path.getModelPath();
              mapping = doc.createElement("mapping");
              sgi.appendChild(mapping);
              mapping.setAttribute("type", "edge");
              mapping.setAttribute("from", p.getAttribute("index"));
              mapping.setAttribute("to", m.getAttribute("index"));
              // NOTE if the actual path m instead of its clone would be
              // appended, the edge would actually be moved within the
              // XML document, thus changing it
              graph.appendChild(m.cloneNode(true));
            }
         }
         
         // runs through the hash Map of NodeMatch objects and creates 
         // appropriate "mapping" elements and adds them to "sgi";
         // clones model nodes referenced by NodeMatch objects and adds
         // them to "graph"
         Set nodeKeys = nodes.keySet();
         Iterator keyIt = nodeKeys.iterator();
         Object nextKey = null;
         while (keyIt.hasNext()) {
            nextKey = keyIt.next();
            node = (NodeMatch)nodes.get(nextKey);
            mapping = doc.createElement("mapping");
            sgi.appendChild(mapping);
            mapping.setAttribute("type", "node");
            mapping.setAttribute("from", (String)nextKey);
            mapping.setAttribute("to", node.getNode());
            graph.appendChild(getModelGraph().getNode(node.getNode()).cloneNode(true));
         }
      }*/
      
      /**
       * Returns a List of Lists each of which can contain multiple PathMatch
       * instances.
       *
       * @see com.scapatech.sgi.SGIAlgorithm.PathMatch
       */
      public List getEdgeMatch() {
         return edges; 
      }
      
      
      /**
       * Returns a HashMap specifying the mappings between pattern and model edges
       * for the sugbgraph isomorphism stored by this instance of 
       * <code>PatternMatch</code>. Pattern edge indices are used as keys in this 
       * HashMap, model edge indices are the corresponding values. Both keys and 
       * values are of type String.
       * <BR>
       * NOTE that this map does not provide information as to how the two edges
       * have been mapped (crosswise or not). This information must be obtained 
       * through the node mappings. With regard to edge values or properties the
       * provided mapping information is however sufficient.
       */
      public HashMap getEdgeIndexMappings() {
         HashMap edgeIndexMap = new HashMap();
         PathMatch nextMatch = null;
         MetaDataEdge pattern, model;
         
         for (int i = 0; i < edges.size(); i++) {
         	nextMatch = (PathMatch)edges.get(i);
         	pattern = nextMatch.getPatternPath();
         	model = nextMatch.getModelPath();
         	
         	edgeIndexMap.put(pattern.getIndex(), model.getIndex());		
         }
         
         return edgeIndexMap; 
      }
      

      /**
       * Returns a HashMap specifying the mappings between pattern egde indices and 
       * model edge values
       * for the sugbgraph isomorphism stored by this instance of 
       * <code>PatternMatch</code>. Pattern edge indices are used as keys in this 
       * HashMap, model edge values are the corresponding values. Both keys and 
       * values are of type String.
       * <BR>
       * NOTE that this map does not provide information as to how the two edges
       * have been mapped (crosswise or not). This information must be obtained 
       * through the node mappings. With regard to edge values or properties the
       * provided mapping information is however sufficient.
       */
      public HashMap getEdgeValueMappings() {
         HashMap edgeValueMap = new HashMap();
         PathMatch nextMatch = null;
         MetaDataEdge pattern, model;
         
         for (int i = 0; i < edges.size(); i++) {
         	nextMatch = (PathMatch)edges.get(i);
         	pattern = nextMatch.getPatternPath();
         	model = nextMatch.getModelPath();
         	
         	edgeValueMap.put(pattern.getIndex(), model.getValue());		
         }
         
         return edgeValueMap; 
      }


      
      /**
       * Returns a HashMap specifying the mappings between pattern and model nodes
       * for the sugbgraph isomorphism stored by this instance of 
       * <code>PatternMatch</code>. Pattern node indices are used as keys in this 
       * HashMap, model node indices are the corresponding values. Both keys and 
       * values are of type String.
       */
      public HashMap getNodeIndexMappings() {
         return nodes; 
      }
      
      
      /**
       * Returns a HashMap specifying the mappings between pattern node indices and 
       * model node values
       * for the sugbgraph isomorphism stored by this instance of 
       * <code>PatternMatch</code>. Pattern node indices are used as keys in this 
       * HashMap, model node values are the corresponding values. Both keys and 
       * values are of type String.
       */      
      public HashMap getNodeValueMappings() {
         HashMap nodeValueMap = new HashMap();
         Iterator patternIndices = nodes.keySet().iterator();
         String nextPatternIndex, nextModelIndex, nextModelValue;
         
         while (patternIndices.hasNext()) {
         	nextPatternIndex = (String)patternIndices.next();
         	nextModelIndex = ((NodeMatch)nodes.get(nextPatternIndex)).getNode();
         	nextModelValue = model.getNode(nextModelIndex).getValue();
         	nodeValueMap.put(nextPatternIndex, nextModelValue);
         }
         
         return nodeValueMap; 
      }
      
      
      /**
       * Returns the XML representation of the isomorphism stored by this
       * <code>PatternMatch</code> (a <code>Element</code>).
       *
      public Element getMatchElement() {
         return match; 
      }*/
   }
   
   
   
   /**
    * <code>SearchMonitor</code> provides the means to store the current state 
    * of a matching process. It keeps a record of the edges and nodes that have
    * been matched so far as well as the edges that are still to be matched 
    * in pattern graph. <code>SearchMonitor</code> provides methods to determine
    * whether a search has been successfully completed as well as if a possible
    * matching of edges and nodes is consistent with the already established 
    * matches. Each instance of <code>SearchMonitor</code> represents one 
    * particular mapping of the pattern graph onto a subgraph of the model graph. 
    * Due to the recursive calls of the match method of itself 
    * <code>SearchMonitor</code> has to be cloned whenever search branches of into
    * multiple choices when matching edges. For each possible choice search
    * continues with a clone of the <code>SearchMonitor</code> which will then 
    * be updated according to the choice that has been made.
    */
   public final class SearchMonitor implements Cloneable {
      private HashMap nodeMatchMap,
                      patternTreewalkMap,
                      modelTreewalkMap;
      private ArrayList matchList, po;
      private ArrayList matchedPatternEdges, matchedModelEdges;
                   
      /**
       * Creates an instance of <code>SearchMonitor</code> and sets the
       * list of pattern edges still to be matched.
       *
       * @param patternOpen a List of <code>MetaDataEdge</code>s representing
       *        all edges in pattern graph still to be matched against model graph
       */
      public SearchMonitor(ArrayList patternOpen) {
         po = patternOpen;
         init(); 
      }
      
      
      /**
       * Initialises the match list (a list of lists containing 
       * instances of <code>PathMatch</code>) and 
       * the node HashMap (used to maintain consistency of nodes
       * matched during search).
       *
       * @see com.scapatech.sgi.SGIAlgorithm.PathMatch
       */
      private void init() {
         nodeMatchMap = new HashMap();
         matchList = new ArrayList();
         matchedPatternEdges = new ArrayList();
         matchedModelEdges = new ArrayList();
      }
      
      
      /**
       * Returns a cloned version of this <code>SearchMonitor</code> object.
       */
      public Object clone() {
         SearchMonitor o = null;
         try {
            o = (SearchMonitor)super.clone();
         } catch(CloneNotSupportedException ex) {
            //ex.printStackTrace();
         }
         
         // this might have to be changed since this does not return a deep
         // copy of the hash map and list
         o.nodeMatchMap = (HashMap)o.nodeMatchMap.clone();
         o.matchList = (ArrayList)o.matchList.clone();
         for (int i = 0; i < o.matchList.size(); i++) {
            o.matchList.set(i, (ArrayList)((ArrayList)o.matchList.get(i)).clone());  
         }
         o.po = (ArrayList)o.po.clone();
         o.matchedModelEdges = (ArrayList)o.matchedModelEdges.clone();
         o.matchedPatternEdges = (ArrayList)o.matchedPatternEdges.clone();
         
         return o;
      }
      
      
      /**
       * Returns the match. This can either be a complete or incomplete one.
       * Use isCompleteMatch to determine whether the match is complete or not.
       *
       * @return a list of lists containing instances of <code>PathMatch</code>
       * @see com.scapatech.sgi.SGIAlgorithm.PathMatch
       */
      public List getMatch() {
         return matchList; 
      }
      
      
      /**
       * Returns the hash map that records matchings between nodes. When a node
       * in pattern is matched against a node in model graph a key/value pair
       * is added to the node match hashmap with pattern node index as key and
       * an instance of <code>NodeMatch</code> representing the model node as
       * value.
       *
       * @return a hashmap with String keys and <code>NodeMatch</code> values
       * @see com.scapatech.sgi.SGIAlgorithm.NodeMatch
       */
      public HashMap getNodeMatch() {
         return nodeMatchMap; 
      }
      
      
      /**
       * False if there are more pattern edges to be matched, true otherwise.
       */
      public boolean hasMoreOpenElements() {
         boolean complete;
         
         if (po.size() == 0) {
           complete = false;  
         } else {
           complete = true;  
         }
         
         return complete;
      }
      
      public List getOpenElements() { return po; }
      
      public List getMatchedPatternEdges() { return matchedPatternEdges; }
      
      public List getMatchedModelEdges() { return matchedModelEdges; }
      
      /**
       * True if the list of matches is empty, false otherwise.
       */ /*
      public boolean hasEmptyMatchList() {
         boolean empty;
         
         if (matchList.size() == 0) {
           empty = true;  
         } else {
           empty = false;  
         }
         
         return empty;
      }
      */
      
      
      /**
       * False if there are pattern edges remaining to be matched, 
       * true otherwise.
       */
      public boolean isCompleteMatch() {
         boolean complete;
         
         if (po.size() == 0) {
           complete = true;  
         } else {
           complete = false;  
         }
         
         return complete;
      }
      
      
      /**
       * Determines whether the matching of node pairs resulting from the
       * matching of two edges is consistent with the node mappings recorded
       * so far. 
       *
       * @param pat <code>MetaDataEdge</code> from pattern graph
       * @param mod <code>MetaDataEdge</code> from model graph
       * @param crossMatch true if the nodes in the two edges are matched crosswise
       *        (node1 pattern/node2 model and node2 pattern/node1 model), false
       *        otherwise
       * @return true if the mapping of nodes between pattern and model graph is 
       *         consistent with the node mappings recorded so far, false otherwise
       */
      public boolean isConsistentNodeMatch(MetaDataEdge pat, MetaDataEdge mod, 
                                           boolean crossMatch) {
         boolean consistent = false;
         String pn1 = pat.getNode1(),
                pn2 = pat.getNode2(),
                mn1,
                mn2;
         NodeMatch pn1mn1, pn2mn2;
      
         // if edges are matched crosswise we have to assign indices of model
         // nodes reversed
         if (crossMatch) {
            mn1 = mod.getNode2();
            mn2 = mod.getNode1(); 
         } else {
            mn1 = mod.getNode1();
            mn2 = mod.getNode2();
         }
      
         // based on the pattern node indices query the hash map
         // for an appropriate recorded mapping for this node
         pn1mn1 = ((NodeMatch)nodeMatchMap.get(pn1));
         pn2mn2 = ((NodeMatch)nodeMatchMap.get(pn2));
      
         // if the returned value is null we have not yet recorded a mapping
         // for this pattern node and can map it against any other node
         if (pn1mn1 == null) {  
            if (pn2mn2 == null) { // same here, if there is no record for pn2 we 
              consistent = true;  // can match against any model node
              //System.out.println("1.1: Consistent("+consistent+") \tP1("+pn1+")->M1("+pn1mn1+") AND P2("+pn2+")->M2("+pn2mn2+") \ntrying:\t\t\t\t\tP1("+pn1+")->M1("+mn1+") AND P2("+pn2+")->M2("+mn2+")");
            } else if (pn2mn2.getNode().equals(mn2)) { // if there is, the new mapping has to
              consistent = true;             // match the mapping found in hash map
              //System.out.println("1.2: Consistent("+consistent+") \tP1("+pn1+")->M1("+pn1mn1+") AND P2("+pn2+")->M2("+pn2mn2+") \ntrying:\t\t\t\t\tP1("+pn1+")->M1("+mn1+") AND P2("+pn2+")->M2("+mn2+")");            
            } else {
              consistent = false;  
              //System.out.println("1.3: Consistent("+consistent+") \tP1("+pn1+")->M1("+pn1mn1+") AND P2("+pn2+")->M2("+pn2mn2+") \ntrying:\t\t\t\t\tP1("+pn1+")->M1("+mn1+") AND P2("+pn2+")->M2("+mn2+")");            
            }
         // if pn1 has already a mapping the model node it has been mapped 
         // against has to be equal to the model we want to match against now
         } else if (pn1mn1.getNode().equals(mn1)) {
            if (pn2mn2 == null) {
              consistent = true;  
              //System.out.println("2.1: Consistent("+consistent+") \tP1("+pn1+")->M1("+pn1mn1+") AND P2("+pn2+")->M2("+pn2mn2+") \ntrying:\t\t\t\t\tP1("+pn1+")->M1("+mn1+") AND P2("+pn2+")->M2("+mn2+")");            
            } else if (pn2mn2.getNode().equals(mn2)) {
              consistent = true;  
              //System.out.println("2.2: Consistent("+consistent+") \tP1("+pn1+")->M1("+pn1mn1+") AND P2("+pn2+")->M2("+pn2mn2+") \ntrying:\t\t\t\t\tP1("+pn1+")->M1("+mn1+") AND P2("+pn2+")->M2("+mn2+")");            
            } else {
              consistent = false;  
              //System.out.println("2.3: Consistent("+consistent+") \tP1("+pn1+")->M1("+pn1mn1+") AND P2("+pn2+")->M2("+pn2mn2+") \ntrying:\t\t\t\t\tP1("+pn1+")->M1("+mn1+") AND P2("+pn2+")->M2("+mn2+")");            
            }
         } else {
            consistent = false; 
              //System.out.println("3: Consistent("+consistent+") \tP1("+pn1+")->M1("+pn1mn1+") AND P2("+pn2+")->M2("+pn2mn2+") \ntrying:\t\t\t\t\tP1("+pn1+")->M1("+mn1+") AND P2("+pn2+")->M2("+mn2+")");            
         }
         
         return consistent;
      }
      
      
      /**
       * Updates the node match map once an edge match has been established.
       *
       * @param path a match between two edges in pattern graph and model graph
       * @param crossMatch true if the nodes in the matched edges have been 
       *        matched crosswise
       */
      private void updateNodeMatch(PathMatch path, boolean crossMatch) {
         MetaDataEdge pat = path.getPatternPath(),  
                      mod = path.getModelPath();   // get the matched edges
         String pn1 = pat.getNode1(),
                pn2 = pat.getNode2(),
                mn1,
                mn2;
         NodeMatch pn1mn1, pn2mn2;

         // if edges are matched crosswise we have to assign indices of model
         // nodes reversed
         if (crossMatch) {
            mn1 = mod.getNode2();
            mn2 = mod.getNode1(); 
         } else {
            mn1 = mod.getNode1();
            mn2 = mod.getNode2();
         }
      
         // retrieve recorded mappings for the pattern nodes
         pn1mn1 = (NodeMatch)nodeMatchMap.get(pn1);
         pn2mn2 = (NodeMatch)nodeMatchMap.get(pn2);
      
      
         // if there already exists a record just increase the count of
         // occurences in it, else create a new NodeMatch instance and add
         // it to the node hash map with the pattern node index as the key
         if (pn1mn1 != null) {
           pn1mn1.increase(); 
         } else {
           nodeMatchMap.put(pn1, new NodeMatch(mn1));
         }
      
         if (pn2mn2 != null) {
           pn2mn2.increase(); 
         } else {
           nodeMatchMap.put(pn2, new NodeMatch(mn2));
         }
      }
      
   
      /**
       * Adds an edge match to the match list for this <code>SearchMonitor</code>
       * object and updates the node match map and the list of open (unmatched)
       * pattern edges.
       *
       * @param depth the depth of the search tree at which the match was recorded;
       *        the match list that stores the found matches is a list of lists 
       *        containing <code>PathMatch</code> objects; each of those lists 
       *        records all matches at a certain depth in the search tree with its
       *        position in the match list being equal to the depth it represents; this
       *        argument therefore allows to access the appropriate list for a 
       *        given depth
       * @param match an established match
       */
      public void addPathMatch(int depth, PathMatch match) {
         // record the match
         if (matchList.size() <= depth) {
           List newList = new ArrayList();
           newList.add(match);
           matchList.add(newList); 
         } else {
           ((List)matchList.get(depth)).add(match);
         }
         // update the open list
         String index = match.getPatternPath().getIndex();
         MetaDataEdge e;
         for (int i = 0; i < po.size(); i++) {
            e = (MetaDataEdge)po.get(i);
            if (e.getIndex().equals(index)) {
              po.remove(i);
              break;
            }
         }

         // update the node match map
         updateNodeMatch(match, match.isCrossMatch());
         
         matchedPatternEdges.add(match.getPatternPath().getIndex());
         matchedModelEdges.add(match.getModelPath().getIndex());
      }   
   }
 
   
   /**
    * Returns the number of matches/isomorphisms found and stored so far.
    */
   protected synchronized final int getCurrentResultCount() {
      return currentResultCount;
   }
   
	/**
 	* Returns the canceled.
 	* @return boolean
 	*/
	public synchronized boolean isCanceled() {
		return canceled;
	}

	/**
	 * Returns the running.
	 * @return boolean
	 */
	public synchronized boolean isRunning() {
		return running;
	}

	/**
	 * Sets the canceled.
	 * @param canceled The canceled to set
	 */
	protected synchronized void setCanceled(boolean canceled) {
		this.canceled = canceled;
	}

	/**
	 * Sets the currentResultCount.
	 * @param currentResultCount The currentResultCount to set
	 */
	protected synchronized void setCurrentResultCount(int currentResultCount) {
		this.currentResultCount = currentResultCount;
	}

	/**
	 * Sets the running.
	 * @param running The running to set
	 */
	protected synchronized void setRunning(boolean running) {
		this.running = running;
	}

}