package com.scapatech.sgi.search;


import java.util.List;
import java.util.ArrayList;


/**
 * An instance of <code>SearchOptionsDataModel</code> represents a possible 
 * configuration for subgraph isomorphism search.
 * It provides access to the configuration settings of a search algorithm as
 * well as settings regarding the number of repeat runs that should be performed
 * for each configuration and the number of settings that should be tested. 
 * <BR>
 * <!--
 * Used in connection with the <code>SearchOptionsDialog</code> which allows 
 * to change the settings for an instance of <code>SearchOptionsDataModel</code>.
 * Argument to implementations of <code>SGIAlgorithm</code> where it provides
 * the algorithms information. In order to have a "cleaner" implementation some
 * SGIAlgorithmConfiguration class should be used to encapsulate the configuration
 * for a search algorithm, since <code>SearchOptionsDataModel</code> actually 
 * carries information (number of repeat runs and start node list) that isn't 
 * actually used by the algorithm itself, but by the class that is starting the
 * algorithm.
 * 
 * see com.scapatech.sgi.gui.SearchOptionsDialog
 * -->
 * @see com.scapatech.sgi.SGIAlgorithm
 */
public class SearchOptionsDataModel {
   private boolean resultBound, timeBound,
                   startNode;
   private Integer minResults;
   private Integer maxTime;
   private Integer runCount;
   private List startNodeIndices;
   private String modelNodeSelection,
                  patternNodeSelection;
   /** 
    * From a list of all possible nodes to be selected the node with the
    * the largest number of neighbours will be selected first.
    */
   public static final String LARGEST_DEGREE_FIRST = "LARGEST_DEGREE_FIRST";
   /** 
    * From a list of all possible nodes to be selected the node with the
    * the smallest number of neighbours will be selected first.
    */
   public static final String SMALLEST_DEGREE_FIRST = "SMALLEST_DEGREE_FIRST";
   /** 
    * From a list of all possible nodes to be selected the next node 
    * will be selected at random.
    */
   public static final String RANDOM_SELECT = "RANDOM_SELECT";
   /** 
    * From a list of all possible nodes to be selected the node being
    * the first in the list will be selected first.
    */
   public static final String NO_PREFERENCE = "NO_PREFERENCE";
                           
   
   
   
   
   /**
    * Creates an instance of <code>SearchOptionsDataModel</code> with no time bound,
    * no result bound, pattern center as start node, number of runs 1 and
    * pattern and model node selection mode set to <code>NO_PREFERENCE</code>. In 
    * fact calling the second constructor with null for all its arguments is
    * equivalent to calling this constructor.
    */
   public SearchOptionsDataModel() {
      this(null, null, null, null, null, null);
   }
   
   
   /**
    * Creates an instance of <code>SearchOptionsDataModel</code> with 
    * the provided result bound, time bound, the list of start nodes the
    * number of times a search with a particular setting should be repeated
    * as well as the strategies that should be applied when selecting 
    * pattern and model nodes for matching.
    *
    * @param results the maximum number of isomorphism that have to be found (if
    *        null, search should continue until either a time bound has been met or 
    *        all isomorphisms have been found)
    * @param time the maximum number of milliseconds that should be spend searching (if
    *        null, search should continue until either a result bound has been met or 
    *        all isomorphisms have been found)
    * @param startNodes a list of pattern node indices that should be tested as start
    *        nodes for search in independent searches (if null, the center node of 
    *        the pattern graph will be used as start node)
    * @param runs the number of times search should be repeated for a given configuration
    *        of the search algorithm (if null, one run will be performed)
    * @param patternSelect a String referring to a strategy to be applied when selecting
    *        the next pattern node for matching (if null, the mode 
    *        <code>NO_PREFERENCE</code> will be used)
    * @param modelSelect a String referring to a strategy to be applied when selecting
    *        the next model node for matching (if null, the mode 
    *        <code>NO_PREFERENCE</code> will be used)
    */
   public SearchOptionsDataModel(Integer results, Integer time, 
                                 List startNodes, Integer runs,
                                 String patternSelect, String modelSelect) {
      setResultBound(results);
      setTimeBound(time);
      setStartNodes(startNodes);
      setNumberOfRuns(runs);
      setModelNodeSelectionMode(modelSelect);
      setPatternNodeSelectionMode(patternSelect);
   }
   
   
   /**
    * Sets the result bound.
    *
    * @param bound the maximum number of isomorphism that have to be found (if
    *        null, search should continue until either a time bound has been met or 
    *        all isomorphisms have been found)
    */
   public void setResultBound(Integer bound) {
      if (bound != null) {
         resultBound = true;
      } else {
         resultBound = false; 
      }
      
      minResults = bound;
   }
   
   
   /**
    * Sets the time bound.
    * @param bound the maximum number of milliseconds that should be spend searching (if
    *        null, search should continue until either a result bound has been met or 
    *        all isomorphisms have been found)
    */
   public void setTimeBound(Integer bound) {
      if (bound != null) {
         timeBound = true;
      } else {
         timeBound = false;
      } 
      
      maxTime = bound;
   }
   
   
   /**
    * Sets the list of pattern nodes that should be tested as start nodes for search.
    *
    * @param startNodes a list of pattern node indices that should be tested as start
    *        nodes for search in independent searches (if null, the center node of 
    *        the pattern graph will be used as start node)
    */
   public void setStartNodes(List startNodes) {
      if ((startNodes != null) && (startNodes.size() != 0)) {
         startNode = true;
         startNodeIndices = startNodes;
      } else {
         startNode = false;
         startNodeIndices = new ArrayList();         
      } 
    
   }
   
   
   /**
    * Sets the numebr of times a search should be repeated for a particular 
    * configuration.
    *
    * @param runs the number of times search should be repeated for a given configuration
    *        of the search algorithm (if null, one run will be performed)
    */
   public void setNumberOfRuns(Integer runs) {
      if (runs != null) {
         runCount = runs; 
      } else {
         runCount = new Integer(1); 
      }
   }
   
   
   /**
    * Sets the code identifying the strategy that should be applied when selecting
    * model node for matching. Valid values are 
    * <UL>
    * <LI>SearchOptionsDataModel.LARGEST_DEGREE_FIRST</LI> 
    * <LI>SearchOptionsDataModel.SMALLEST_DEGREE_FIRST</LI> 
    * <LI>SearchOptionsDataModel.RANDOM_SELECT</LI> 
    * <LI>SearchOptionsDataModel.NO_PREFERENCE</LI>
    * </UL>
    *
    * @param mode a String referring to a strategy to be applied when selecting
    *        the next model node for matching (if null, the mode 
    *        <code>NO_PREFERENCE</code> will be used)
    */
   public void setModelNodeSelectionMode(String mode) {
      if (mode != null) {
         this.modelNodeSelection = mode;
      } else {
         this.modelNodeSelection = NO_PREFERENCE;
      }
   }
   
   
   /**
    * Sets the code identifying the strategy that should be applied when selecting
    * pattern node for matching. Valid values are 
    * <UL>
    * <LI>SearchOptionsDataModel.LARGEST_DEGREE_FIRST</LI> 
    * <LI>SearchOptionsDataModel.SMALLEST_DEGREE_FIRST</LI> 
    * <LI>SearchOptionsDataModel.RANDOM_SELECT</LI> 
    * <LI>SearchOptionsDataModel.NO_PREFERENCE</LI>
    * </UL>
    *
    * @param mode a String referring to a strategy to be applied when selecting
    *        the next pattern node for matching (if null, the mode 
    *        <code>NO_PREFERENCE</code> will be used)
    */
   public void setPatternNodeSelectionMode(String mode) {
      if (mode != null) {
         this.patternNodeSelection = mode;
      } else {
         this.patternNodeSelection = NO_PREFERENCE;
      }
   }
   
   
   /**
    * <code>True</code> if a result bound has been set, <code>false</code> 
    * otherwise.
    */
   public boolean hasResultBound() {
      return resultBound;
   }
   

   /**
    * <code>True</code> if a time bound has been set, <code>false</code> 
    * otherwise.
    */
   public boolean hasTimeBound() {
      return timeBound;
   }


   /**
    * <code>True</code> if a non-empty/non-null set of start nodes has been set, 
    * <code>false</code> otherwise.
    */
   public boolean hasStartNodeSet() {
      return startNode;
   }


   /**
    * Returns the currently set result bound.
    */
   public Integer getResultBound() {
      return minResults;
   }
   
   
   /**
    * Returns the currently set time bound in milliseconds.
    */
   public Integer getTimeBound() {
      return maxTime;
   }
   
   
   /**
    * Returns the currently set List of start nodes. Each element of this list 
    * is a String representing the index of a node in pattern graph.
    */
   public List getStartNodes() {
      return startNodeIndices;
   }
   
   
   /**
    * Returns the currently set number of runs.
    */
   public Integer getNumberOfRuns() {
      return runCount;
   }
   
   
   /**
    * Returns the String code identifying the strategy set for model node
    * selection.
    */
   public String getModelNodeSelectionMode() {
      return modelNodeSelection;
   }
   
   
   /**
    * Returns the String code identifying the strategy set for pattern node
    * selection.
    */
   public String getPatternNodeSelectionMode() {
      return patternNodeSelection;
   }
}