package com.scapatech.sgi;


import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;

import com.scapatech.sgi.algorithms.*;
import com.scapatech.sgi.graph.*;
import com.scapatech.sgi.gui.*;
import com.scapatech.sgi.matcher.*;
import com.scapatech.sgi.search.*;

import org.eclipse.swt.widgets.Shell;



/**
 * <code>SGISolver</code> configures and runs an implementation of  
 * SGIAlgorithm. It is a convenience class that allows to use a 
 * default algorithm and configuration. 
 * <BR>
 * <code>SGISolver</code> attempts to make  
 * some "intelligent" choices concerning the best possible 
 * algorithm and its configuration.
 * <BR>
 */

/* 
 * The current configuration
 * uses depth-first search, starts with a leaf node, considers all
 * label properties for matching. 
 * Another option would be to test different configurations at run-time
 * with a very low time bound (i.e. 50 ms) and select the best 
 * configuration on the basis of these settings.
 */
public class SGISolver implements Runnable {
   private SGIProblemInstance problem;
   private List members;
   private HashMap restrictions, aliasMap;
   private int variants, maxTime;
   private Shell shell;
   private SGISearchResult results; // result of one search
   private List nodeMappings; // the list that stores the results generated
   private GeneralisationProgressIndicator progressMonitor;
   private boolean abandon = false;
   private boolean keepResults = true;
   private String progressIndicatorTitle = null;
   
   private short searchType = SGIAlgorithmFactory.DAG_DEPTH_FIRST_SEARCH_ALGORITHM;
   
   private String customStartNode = null;
   
   private Constraints matcherConstraints = null;
   
   /**
    * This constructor is a remnant of the initial SGI package addressing
    * an Essbase specific problem. It expects a list of Essbase member names
    * in order to map the generalisation results to the sampled value. With 
    * the introduction of SGIEntityTemplate which addresses much more 
    * complex mappings between a generalisable entities and their graph
    * representation this has become obsolete.
    * In conjunction with this the method getResultsList() has been deprecated
    * as well.
    * 
    * @deprecated 
    */
   public SGISolver(SGIProblemInstance sgiProblem, List membersToMap, HashMap aliasMapping) {
      this.problem = sgiProblem;
      this.members = membersToMap;
      if (aliasMapping == null) {
         this.aliasMap = new HashMap();
      } else {
         this.aliasMap = aliasMapping;
      }
   }
   
   
   /**
    * Creates an instance of <code>SGISolver</code> with the given 
    * <code>SGIProblemInstance</code> as the SGI problem to be solved.
    * 
    * @param sgiProblem the SGI problem instance this solver should work on
    */
   public SGISolver(SGIProblemInstance sgiProblem) {
      this.problem = sgiProblem;
      this.members = null;
      this.aliasMap = null;
   }
   

	/**
	 * Returns the result of a completed SGI search performed by this class,
	 * or null if the search has not been performed yet.	
	 */
	public SGISearchResult getSGISearchResult() {
		return results;	
	}



   public void run() {
   	if (members != null) {
   		essbaseRun();	
   	} else {
   		genericSolverRun();	
   	}
   }
   
   
   /**
    * Sets the start node index, that is the pattern node from which the 
    * search should for isomorphisms should be started. NOTE that the search
    * will fail if an invalid node index has been provided. It is advisable
    * to leave the choice of the start node to the solver.
    */
   public void setStartNode(String index) {
   	this.customStartNode = index;	
   }
   
   
   /**
    * Starts a generic solver run, that is one not referring to Essbase
    * specific implementations.
    */
   private void genericSolverRun() {
      SGIGraph patternGraph;
      SearchOptionsDataModel options;
      Matcher matcher;
      String startNode = null;
      int randomIndex;
            
      System.out.println("generic run ");      
      try {
         patternGraph = problem.getPatternGraph();
         // create and configure the search options
         options = 
         	new SearchOptionsDataModel(
							new Integer(variants), 
							new Integer(maxTime), 
                     null, //patternGraph.getNodeIndexList(), 
                     new Integer(1),
                     SearchOptionsDataModel.LARGEST_DEGREE_FIRST, 
                     //SearchOptionsDataModel.LARGEST_DEGREE_FIRST     );
                     //SearchOptionsDataModel.RANDOM_SELECT            );
                     SearchOptionsDataModel.LARGEST_DEGREE_FIRST              ); 
      
         // set up the Matcher's config data model
         Boolean directed;
         if (patternGraph.isDirected()) {
            directed = new Boolean(true);
         } else {
            directed = null; 
         }
         List edgeProperties = patternGraph.getEdgeProperties();
         List nodeProperties = patternGraph.getNodeProperties();
         
         MatcherConfigDataModel matcherConfig =
            	new MatcherConfigDataModel(
            				edgeProperties, 
            				nodeProperties, 
            				directed			);

         // create the Matcher
         matcher = new Matcher(matcherConfig, matcherConstraints);
         
         List patternNodes = patternGraph.getNodeIndexList();

         SGISearchResult result;
         boolean search = true;
         long startTime = System.currentTimeMillis(),
              	searchTime = 0;
         
         if (progressIndicatorTitle == null) 
         {
            progressMonitor = new GeneralisationProgressIndicator(shell, this, maxTime, variants);
         }
         else
         {
            progressMonitor = new GeneralisationProgressIndicator(shell, this, maxTime, variants, progressIndicatorTitle);
         }
         

         // pick a node in pattern graph at random and set as start node
         if (customStartNode != null) {
         	startNode = customStartNode;
         } else {
         	randomIndex = com.scapatech.utils.RandomInteger.nextInteger(patternNodes.size());
         	startNode = (String)patternNodes.get(randomIndex); 
         }
         
          
         //System.out.println("Starting with: "+startNode);
            
            
         SGIAlgorithm alg = SGIAlgorithmFactory.getSGIAlgorithm( searchType );
         alg.setConfiguration(problem, matcher, options, startNode);
            
         alg.start();   
            
         boolean algRunning = alg.isRunning(); 
         long jjj = 0;
         while (algRunning) {            
            jjj++;
         	// determine the amount of time spent searching so far
         	searchTime = System.currentTimeMillis() - startTime;
            
            algRunning = alg.isRunning();
            
         	final int currResultCount = alg.getCurrentResultCount();
         	//System.out.println("Curr result ("+jjj+") = "+currResultCount);
         	final long remainingTime;
            
            if (maxTime >= searchTime) {
               remainingTime = maxTime - searchTime;
            } else {
               remainingTime = 0;   
            }
            
            // update the progress monitor
            final GeneralisationProgressIndicator finMonitor = progressMonitor;
            doUpdate(new Runnable() {
               public void run() {
                    finMonitor.update((int)remainingTime, currResultCount);
               }
            });
            
            if (abandon) {
               alg.setCanceled(true);  
            }
            
            /*
            try {
            	Thread.currentThread().sleep(200);	
            } catch(InterruptedException ex) {
            	
            }*/
         }
         
         alg.join();
         
         this.results = alg.getSGISearchResult();
      } catch(SGIAlgorithmInterruptException ex) {
         //ex.printStackTrace();
      } catch(InterruptedException ex) {
      	//ex.printStackTrace();	
      }
      
      progressMonitor.stop();
      
      if (!keepResults) {
         results.clear(); 
      }   		
   }
   
   	
   private void essbaseRun() {
      SGIGraph patternGraph;
      SearchOptionsDataModel options;
      Matcher matcher;
      String startNode = null;
      int varsPerRun = 1, 
          maxTimePerSearch,
          randomIndex;
      
      // since we start a new search for each variant we want to generate,
      // we have to distribute the maxTime equally among those
      //maxTimePerSearch = maxTime;
      maxTimePerSearch = (int)(maxTime * 0.1);
      System.out.println("Max time first search: "+maxTimePerSearch);
      
      try {
         patternGraph = problem.getPatternGraph();
         // create and configure the search options
         options = new SearchOptionsDataModel(
                           new Integer(varsPerRun), new Integer(maxTimePerSearch), 
                           patternGraph.getNodeIndexList(), new Integer(1),
                           SearchOptionsDataModel.LARGEST_DEGREE_FIRST, 
                           SearchOptionsDataModel.RANDOM_SELECT            ); 
      							//SearchOptionsDataModel.LARGEST_DEGREE_FIRST       );
         // set up the Matcher's config data model
         Boolean directed;
         if (patternGraph.isDirected()) {
            directed = new Boolean(true);
         } else {
            directed = null; 
         }
         List edgeProperties = patternGraph.getEdgeProperties();
         List nodeProperties = patternGraph.getNodeProperties();
         MatcherConfigDataModel matcherConfig =
            new MatcherConfigDataModel(edgeProperties, nodeProperties, directed);

         // create constraints set
         /*
         Constraints constraints = new Constraints();
         if (restrictions != null) {
            constraints.addConstraint(new RestrictorConstraint(restrictions));
         }
      	*/
         // create the Matcher
         matcher = new Matcher(matcherConfig, matcherConstraints);
         
         List patternNodes = patternGraph.getNodeIndexList();
         //List allPatternNodes = patternGraph.getNodeIndexList();
         //List patternNodes = new ArrayList();
         //String nextLeaf;
         //for (int i = 0; i < allPatternNodes.size(); i++) {
         //   nextLeaf = (String)allPatternNodes.get(i);
         //   if (patternGraph.getDegree(nextLeaf) == 1) {
         //      patternNodes.add(nextLeaf);   
         //   }
         //}
         

         //System.out.println("\n\n leaf nodes: "+patternNodes);
         
         nodeMappings = new ArrayList();
         SGISearchResult result;
         boolean search = true;
         long startTime = System.currentTimeMillis(),
              searchTime = 0;
         
         if (progressIndicatorTitle == null) 
         {
            progressMonitor = new GeneralisationProgressIndicator(shell, this, maxTime, variants);
         }
         else
         {
            progressMonitor = new GeneralisationProgressIndicator(shell, this, maxTime, variants, progressIndicatorTitle);
         }
         
         int averageSearchTime = 0;
         int maxSearchTime = 0;
         
         int successiveFails = 0;
         
         while (search) {
            // pick a node in pattern graph at random and set as start node
            randomIndex = com.scapatech.utils.RandomInteger.nextInteger(patternNodes.size());
            startNode = (String)patternNodes.get(randomIndex); 
            //System.out.println("Starting with: ("+randomIndex+"/"+patternNodes.size()+") = "+startNode);
            
            //System.out.println("Starting with: "+startNode);
            
            if (averageSearchTime != 0) {
               options.setTimeBound(new Integer(averageSearchTime)); 
            //if ((maxSearchTime != 0) && (maxSearchTime < maxTimePerSearch)) {
            //   options.setTimeBound(new Integer(maxSearchTime)); 
               //System.out.println("Time bound: "+averageSearchTime);
            } else {
               options.setTimeBound(new Integer(maxTimePerSearch));
               //System.out.println("Time bound: "+maxTimePerSearch);
            }
            
            SGIAlgorithm alg = SGIAlgorithmFactory.getSGIAlgorithm(SGIAlgorithmFactory.DAG_DEPTH_FIRST_SEARCH_ALGORITHM);
            //SGIAlgorithm alg = new BreadthFirstSearchAlgorithm();
            
            alg.setConfiguration(problem, matcher, options, startNode);
            
            result = alg.execute();
            
            if (results == null) {
            	results = result;
            } else {
            	results.addMatches(result.getMatchList());
            }
            
            //System.out.println("time searched: "+result.getSearchTime());
            //System.out.println("results found: "+result.getMatchCount());
            
            if (results.getMatchCount() > 0) {
               averageSearchTime = 
                 Math.round(
                   ((nodeMappings.size() * averageSearchTime) + results.getSearchTime())
                    / (nodeMappings.size() + results.getMatchCount()) );
               
               if (result.getMatchCount() == 0) {
               	successiveFails++;
               	averageSearchTime	= (int)(averageSearchTime * Math.pow(1.1, (double)successiveFails));
               } else {
               	successiveFails = 0;	
               }
                    
               if (maxSearchTime < result.getSearchTime()) {
                  maxSearchTime = (int)result.getSearchTime();
               }
            } else {
               //averageSearchTime = (int)Math.round(averageSearchTime * 1.1); 
               averageSearchTime = (int)Math.round(maxTimePerSearch * 1.1);
            }
            
            for (int i = 0; i < result.getMatchCount(); i++) {
               if (nodeMappings.size() < variants) {
                  nodeMappings.add( result.getNodeIndexMappingsList().get(i) );
               } else {
                  break;
               }
            }
            
            // determine the amount of time spent searching so far
            searchTime = System.currentTimeMillis() - startTime;
            
            final int currResultCount = nodeMappings.size();
            final long remainingTime;
            
            if (maxTime >= searchTime) {
               remainingTime = maxTime - searchTime;
            } else {
               remainingTime = 0;   
            }
            
            //maxTimePerSearch = (int)remainingTime;
            
            // update the progress monitor
            final GeneralisationProgressIndicator finMonitor = progressMonitor;
            doUpdate(new Runnable() {
               public void run() {
                    finMonitor.update((int)remainingTime, currResultCount);
               }
            });
            
            if (abandon || (nodeMappings.size() == variants) || (searchTime > maxTime)) {
               search = false;   
            }
         }
      }
      catch(SGIAlgorithmInterruptException ex)
      {
      		System.out.println("Caught " + ex);
      }
      
      progressMonitor.stop();
      
      if (!keepResults) {
         this.nodeMappings = new ArrayList(); 
      }
   }
   
   
   /**
    * Should cause the generalisation process to stop once the current
    * search has finished.
    * 
    * @param keepResults true if results found so far should be retained, false
    * 		  if they should be discarded
    */
   public void cancel(boolean keepResults) {
      this.keepResults = keepResults;
      this.abandon = true;
   }
   
   
   /**
    * Sets the search flavor. Valid arguments for this method can be found in 
    * <code>SGIAlgorithmFactory</code>. It is advisable to leave the choice of
    * search type to the solver.
    * 
    * @param type a short specifying a search flavor
    * @see com.scapatech.sgi.algorithms.SGIAlgorithmFactory
    */
   public void setSearchType(short type) {
   	this.searchType = type;	
   }
   
   
   /**
    * Sets the essential parameter required to configure a search algorithm.
    * 
    * @param variants the number of isomorphism that should be identified
    * @param maxTime the time bound for the search
    * @param frame the Container relative to which SGI related GUI components
    * 		  (i.e. dialogs) should be displayed.
    */
   public void setSolverSettings(int variants, int maxTime, Shell shell) {
      this.variants = variants;
      this.maxTime = maxTime;
      this.shell = shell;
   }
   
   
   /**
    * Sets the additional constraints used by the Matcher create for this search.
    * 
    * @param additional constraints to be considered when running a search
    */
	public void setMatcherConstraints(Constraints constraints) {
		this.matcherConstraints = constraints;	
	}   
   
   /**
    * Sets the essential parameter required to configure a search algorithm.
    * 
    * @param variants the number of isomorphism that should be identified
    * @param maxTime the time bound for the search
    * @param restrictions a HashMap containing mappings between pattern node
    * 		  indices and java.util.Lists containing model node indices that
    * 		  represent the only allowed mappings for the pattern node; these
    * 		  model node indices represent a subset of all possible isomorphisms
    * 		  for a given pattern node; this is part of the Essbase specific 
    * 		  implementation; instead use setMatcherConstraints to specify constraints
    * @param frame the Container relative to which SGI related GUI components
    * 		  (i.e. dialogs) should be displayed.
    */
   public void setSolverSettings(int variants, int maxTime, HashMap restrictions, Shell shell) 
   {
      this.variants = variants;
      this.maxTime = maxTime;
      
      this.restrictions = restrictions;
      this.matcherConstraints = new Constraints();
      if (restrictions != null) {
         matcherConstraints.addConstraint(new RestrictorConstraint(restrictions));
      }
      
      this.shell = shell;
   }
   
   
   /**
    * Sets the essential parameter required to configure a search algorithm.
    * 
    * @param variants the number of isomorphism that should be identified
    * @param maxTime the time bound for the search
    * @param restrictions a HashMap containing mappings between pattern node
    * 		  indices and java.util.Lists containing model node indices that
    * 		  represent the only allowed mappings for the pattern node; these
    * 		  model node indices represent a subset of all possible isomorphisms
    * 		  for a given pattern node; this is part of the Essbase specific 
    * 		  implementation; instead use setMatcherConstraints to specify constraints
    * @param frame the Container relative to which SGI related GUI components
    * 		  (i.e. dialogs) should be displayed.
    * @param runTitle the dialog title used by the generalisation progress indicator
    */
   public void setSolverSettings(int variants, int maxTime, HashMap restrictions, Shell shell, String runTitle) {
      this.variants = variants;
      this.maxTime = maxTime;
      
      this.restrictions = restrictions;
      this.matcherConstraints = new Constraints();
      if (restrictions != null) {
         matcherConstraints.addConstraint(new RestrictorConstraint(restrictions));
      }
      
      this.shell = shell;
      this.progressIndicatorTitle = runTitle;
   }

  
   /**
    * Returns a List of Lists each of which contains the mappings for the members
    * supplied as List in the constructor of this class. Remnant of Essbase 
    * specific implementation.
    * 
    * @deprecated
    */
   public List getResultsList() {
      List mappings = null;
      List variants = new ArrayList();
      
      try {
         mappings = this.nodeMappings;
      } catch(Exception ex) {
         //ex.printStackTrace(); 
      }
      
      //System.out.println("Results ... "+mappings.size());
      
      HashMap mapping;
      String nextMember;
      List variantsForMember;
      
      for (int i = 0; i < members.size(); i++) {
         nextMember = ((String)members.get(i)).trim();
         variantsForMember = new ArrayList();
         
         for (int ii = 0; ii < mappings.size(); ii++) {
            mapping = (HashMap)mappings.get(ii);
            if (aliasMap.get(nextMember) == null) {
               variantsForMember.add( ((SGIAlgorithm.NodeMatch)mapping.get(nextMember)).getNode() );  
            } else {
                variantsForMember.add( ((SGIAlgorithm.NodeMatch)mapping.get( aliasMap.get(nextMember) )).getNode() );           	
               //variantsForMember.add( 
               //    (String)mapping.get( (String)aliasMap.get(nextMember) ) );  
            }
         }
         
         variants.add( variantsForMember );
      }
   
      return variants;
   }
   
   
   /** 
    * Calls invokeLater in SwingUtilities with a Runnable as its argument
    * which in this implementation updates the GeneralisationProgressIndicator.
    *
    * @param r a Runnable that implements the run method with an action that 
    *        results in a change to a GUI component
    */
   private void doUpdate(Runnable r) {
      try {
         javax.swing.SwingUtilities.invokeLater(r);
      } catch (Exception ex) {
         //ex.printStackTrace();
      }   
   }
   
   /*
   
   public void runSGISolverDefault(int variants, int maxTime, HashMap restrictions) 
                              throws EssbaseGeneratorException, MediatorAbandonException {
      SGIGraph patternGraph;
      SearchOptionsDataModel options;
      Matcher matcher;
      String startNode = null;
      
      try {
         //sgiDoc = sgiDocHandler.getSGIDocument();
         //problem = new SGIProblemInstance(sgiDoc);
         patternGraph = problem.getPatternGraph();
      // create and configure the search options
      options = new SearchOptionsDataModel(new Integer(variants), new Integer(maxTime), 
                                           patternGraph.getNodeIndexList(), new Integer(1),
                                           SearchOptionsDataModel.RANDOM_SELECT, 
                                           SearchOptionsDataModel.RANDOM_SELECT); 
      // set up the Matcher's config data model
      Boolean directed;
      if (patternGraph.isDirected()) {
         directed = new Boolean(true);
      } else {
         directed = null; 
      }
      List edgeProperties = patternGraph.getEdgeProperties();
      List nodeProperties = patternGraph.getNodeProperties();
      MatcherConfigDataModel matcherConfig =
         new MatcherConfigDataModel(edgeProperties, nodeProperties, directed);
      // create constraints set
      Constraints constraints = new Constraints();
      if (restrictions != null) {
         constraints.addConstraint(new RestrictorConstraint(restrictions));
      }
      
      matcher = new Matcher(matcherConfig, constraints);
      // find a leaf node in pattern graph and set as start node
      List patternNodes = patternGraph.getNodeIndexList();
      String nextNode; 
      for (int i = 0; i < patternNodes.size(); i++) {
         nextNode = (String)patternNodes.get(i); 
         //if (patternGraph.getDegree(nextNode) == 1) {
         //   startNode = nextNode;
         //   break;
         //}
         if (nextNode.equals("root")) {
            startNode = nextNode;
            break;
         }
      }

      SGIAlgorithm alg = new DepthFirstSearchAlgorithm();
      //SGIAlgorithm alg = new BreadthFirstSearchAlgorithm();
      results = alg.execute(problem, matcher, options, startNode);
      
      nodeMappings = results.getNodeMappingsList();
      //} catch(SGIException ex) {
         //throw new 
      } catch(SGIAlgorithmInterruptException ex) {
         
      }
   }
   
   
   public String[][] getResults() {
      List mappings = null;
      
      try {
         mappings = this.nodeMappings;
      } catch(Exception ex) {
         ex.printStackTrace(); 
      }
      
      System.out.println("Results ... "+mappings.size());
      String[][] variants = new String[members.size()][mappings.size()];
      HashMap mapping;
      
      for (int i = 0; i < mappings.size(); i++) {
         mapping = (HashMap)mappings.get(i); 
         for (int ii = 0; ii < members.size(); ii++) {
            variants[ii][i] = (String)mapping.get(((String)members.get(ii)).trim());  
         }
      }
      
      return variants;
   }
   
   */
}