package com.scapatech.sgi;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import com.scapatech.sgi.graph.MetaDataNode;
import com.scapatech.sgi.graph.SGIGraph;


/**
 * Instances of <code>SGISearchResult</code> are returned by implementations
 * of <code>SGIAlgorithm</code>. Stores and provides access to the results 
 * (found isomorphisms) of the subgraph isomorphism search algorithms.
 *
 * @see com.scapatech.sgi.SGIAlgorithm
 * 
 * @author Stefan Daume, Stefan.Daume@scapatech.com
 * @since 1.0
 */
public class SGISearchResult {
	private SGIProblemInstance spi;
   private List matchList;
   private int matchCount;
   private String startNode, message;
   private long searchTime;
   private SGIEntityTemplate[] templates = null;
   private HashMap templateMap = null;
   
   
   /**
    * Creates an instance of <code>SGISearchResult</code>.
    *
    * @param matches a list containing elements of type 
    *        <code>SGIAlgorithm.PatternMatch</code> each which of represents one 
    *        graph isomorph to the pattern graph
    * @param start index of the node at pattern graph form which the search was 
    *        started
    * @param time search time in milliseconds
    * @param message a message related to the search
    * @see com.scapatech.sgi.SGIAlgorithm.PatternMatch
    */
   public SGISearchResult(SGIProblemInstance spi, List matches, String start, 
   							   long time, String message) {
      this.spi = spi;
      this.matchList = matches;
      this.matchCount = matches.size();
      this.startNode = start;
      this.searchTime = time;
      this.message = message;
      this.templates = spi.getSGIEntityTemplates();
      
      initTemplateLookup();
   }
   
   
   /**
    * Empties the list of isomorphisms stored by this result.
    */
   public void clear() {
   	matchList = new ArrayList();
   	matchCount = 0;	
   }
   

   private void initTemplateLookup() {
   	if (templates == null) {
   		return;	
   	} else {
   		templateMap = new HashMap();
   		for (int i = 0; i < templates.length; i++) {
   			templateMap.put(templates[i].getKey(), templates[i]);	
   		}
   	}	
   }
   
   
   /**
    * Returns a list containing elements of type 
    * <code>SGIAlgorithm.PatternMatch</code> each of which represents one 
    * graph isomorph to the pattern graph.
    *
    * @see com.scapatech.sgi.SGIAlgorithm.PatternMatch
    */
   public List getMatchList() {
      return this.matchList;
   }
   
   
   /**
    * Adds a list of <code>SGIAlgorithm.PatternMatch</code> instances to the
    * list of isomorphisms stored by this result.
    */
   protected void addMatches(List matches) {
   	matchList.addAll(matches);
   	this.matchCount = matchList.size();	
   }
   
   
   /**
    * Returns a String array representing the set of unique identifiers
    * which reference all generalisable entities associated with this 
    * search result.
    */
   public String[] getEntitiesArray() throws SGIException {
   	List ls = getEntitiesList();
   	return (String[])ls.toArray(new String[ls.size()]);
   }
   
   
   /**
    * Returns a List of Strings representing the set of unique identifiers
    * which reference all generalisable entities associated with this 
    * search result. 
    * <BR>
    * If no entity templates are associated with this result and the underlying
    * SGIProblemInstance then the list of entities is identical to the list of
    * all pattern graph node indices.
    */   
   public List getEntitiesList() throws SGIException {
   	ArrayList ls = new ArrayList();
   	
   	if (templates == null) {
   		ls.addAll( spi.getPatternGraph().getNodeIndexList() );
   	} else {
   		for (int i = 0; i < templates.length; i++) {
   			ls.add(templates[i].getKey());	
   		}
   	}
   	
   	ls.trimToSize();
   	return ls;	
   }
   
   
   /**
    * Returns a list containing elements of type <code>HashMap</code> each of
    * which stores the mapping of pattern graph node indices onto model graph nodes 
    * that represents a subgraph isomorphism of the pattern graph in the model
    * graph. The keys in each HashMap are Strings corresponding to node indices
    * in pattern graph, the corresponding value is a String representing the 
    * index of the model graph node the pattern node has been mapped to.
    *
    */
   public List getNodeIndexMappingsList() {
      List mappings = new ArrayList();
      HashMap nodeMap, next;
      SGIAlgorithm.PatternMatch match;
      SGIAlgorithm.NodeMatch nodeMatch;
      String patternNode;
      
      for (int i = 0; i < matchList.size(); i++) {
         //next = new HashMap();
         match = (SGIAlgorithm.PatternMatch)matchList.get(i);
         nodeMap = match.getNodeIndexMappings();
         /*
         Iterator keyIt = nodeMap.keySet().iterator();
         while (keyIt.hasNext()) {
            patternNode = (String)keyIt.next();
            nodeMatch = (SGIAlgorithm.NodeMatch)nodeMap.get(patternNode);
            next.put(patternNode, nodeMatch.getNode());
         }
         
         mappings.add(next);
         */
         mappings.add(nodeMap);
      }
       
      return mappings;
   }
   
   
   /**
    * Convenience method equivalent to getNodeIndexMappingsList(). Returns
    * an array rather than a java.util.List of HashMaps.
    */
   public final HashMap[] getNodeIndexMappingsArray() {
   	List ls = this.getNodeIndexMappingsList();
   	return (HashMap[])ls.toArray(new HashMap[ls.size()]);
   	
   }
   
   /**
    * Returns a list containing elements of type <code>HashMap</code> each of
    * which stores the mapping of pattern graph node indices onto model graph node
    * values. This mapping represents a subgraph isomorphism of the pattern graph 
    * in the model
    * graph. The keys in each HashMap are Strings corresponding to node indices
    * in pattern graph, the corresponding value is a String representing the 
    * value of the model graph node the pattern node has been mapped to.
    *
    */
   public List getNodeValueMappingsList() {
      List mappings = new ArrayList();
      HashMap nodeMap;
      SGIAlgorithm.PatternMatch match;
      SGIAlgorithm.NodeMatch nodeMatch;
      String patternNode;
      
      SGIGraph modelGraph = spi.getModelGraph();
      MetaDataNode nextNode;
      
      for (int i = 0; i < matchList.size(); i++) {
         match = (SGIAlgorithm.PatternMatch)matchList.get(i);
         nodeMap = match.getNodeValueMappings();
         mappings.add(nodeMap);
      }      
      
      return mappings;
   }


   /**
    * Convenience method equivalent to getNodeValueMappingsList(). Returns
    * an array rather than a java.util.List of HashMaps.
    */   
   public final HashMap[] getNodeValueMappingsArray() {
   	List ls = this.getNodeValueMappingsList();
   	return (HashMap[])ls.toArray(new HashMap[ls.size()]);
   	
   }
   
   
   /**
    * Returns a list of mappings from pattern edge indices to model edge indices
    * of the format [ {1=a, 2=b, ...}, {1=c, 2=d, ...}, ...]
    */   
   public List getEdgeIndexMappingsList() {
      List mappings = new ArrayList();
      HashMap edgeMap;
      SGIAlgorithm.PatternMatch match;
      
      for (int i = 0; i < matchList.size(); i++) {
         match = (SGIAlgorithm.PatternMatch)matchList.get(i);
         edgeMap = match.getEdgeIndexMappings();
         mappings.add(edgeMap);
      }
   	
   	return mappings;
   }
   
   
   /**
    * Convenience method equivalent to getEdgeIndexMappingsList(). Returns
    * an array rather than a java.util.List of HashMaps.
    */      
   public final HashMap[] getEdgeIndexMappingsArray() {
   	List ls = this.getEdgeIndexMappingsList();
   	return (HashMap[])ls.toArray(new HashMap[ls.size()]);
   	
   }
   
   
   /**
    * Returns a list of mappings from pattern edge indices to model edge values
    * of the format [ {1=a, 2=b, ...}, {1=c, 2=d, ...}, ...]
    */
   public List getEdgeValueMappingsList() {
      List mappings = new ArrayList();
      HashMap edgeMap;
      SGIAlgorithm.PatternMatch match;
      
      for (int i = 0; i < matchList.size(); i++) {
         match = (SGIAlgorithm.PatternMatch)matchList.get(i);
         edgeMap = match.getEdgeValueMappings();
         mappings.add(edgeMap);
      }
   	
   	return mappings;
   }

   /**
    * Convenience method equivalent to getEdgeValueMappingsList(). Returns
    * an array rather than a java.util.List of HashMaps.
    */      
   public final HashMap[] getEdgeValueMappingsArray() {
   	List ls = this.getEdgeValueMappingsList();
   	return (HashMap[])ls.toArray(new HashMap[ls.size()]);
   	
   }


	/**
	 * Returns a list of HashMaps each of which represents one alternative
	 * mapping for all entities. If no templates are defined all pattern nodes
	 * are considered distinct entities and this call is equivalent to 
	 * getNodeValueMappings().
	 * Format: [{E1=a,E2=b,...}, {E1=c,E2=d,...}]
	 */
	public final List getEntityMappingsList() throws SGIException {
		
		ArrayList entityMappings = null;
		try {
		HashMap entityMap = null;
		
		if (templates == null) {
			entityMappings = (ArrayList)this.getNodeValueMappingsList();	
		} else {
			String[] entities = this.getEntitiesArray();
			String[][] results = this.getResultsArray();
			entityMappings = new ArrayList();
			for (int i = 0; i < this.matchCount; i++) {
				entityMap = new HashMap();
				for (int ii = 0; ii < entities.length; ii++) {
					entityMap.put(entities[ii], results[ii][i]);	
				}	
				entityMappings.add(entityMap);
			}
		}
		
		entityMappings.trimToSize();
		} catch(VerifyError ex) {
			System.out.println("Caught the buggar ... ");
			//ex.printStackTrace();	
		}
		return entityMappings;
	}


   /**
    * Convenience method equivalent to getEntityMappingsList(). Returns
    * an array rather than a java.util.List of HashMaps.
    */      
	public final HashMap[] getEntityMappingsArray() throws SGIException {
   	List ls = getEntityMappingsList();
   	return (HashMap[])ls.toArray(new HashMap[ls.size()]);
	}	
	

   /**
    * Returns a List of Lists each which represents a set of alternative values for 
    * all entities associated with this result.
    * If no entity templates are available each pattern node is considered as a unique 
    * entity. The ordering of the List of values reflect either that of the
    * array returned by getEntityList(). 
    * This call is equivalent to calling getResultsList(String[]) with a null
    * argument. 
    */   
   public final List getResultsList() throws SGIException {
   	return getResultsList(null);	
   }
   
   
   /**
    * Returns a List of Lists each which represents a set of alternative values for 
    * a (given) entity. If entity identifiers are provided only values for those will
    * be contained in the list, otherwise results for all entities are provided.
    * If no templates are available each pattern node is considered as a unique 
    * entity. The ordering of the List of values reflect either that of the
    * provided entities or that of the array returned by getEntityList(). The latter 
    * is the case if the argument was null.
    */
   public final List getResultsList(String[] entities) throws SGIException {
   	ArrayList results = new ArrayList();
   	
   	// if entities is null ALL entities should be returned
   	if (entities == null) {
   		if (templates != null) {
   			SGIEntityTemplate nextTemplate;
   			try {
   				for (int i = 0; i < templates.length; i++) {
   					nextTemplate = templates[i];
   					results.add(nextTemplate.getEntityValuesList(this));			
   				}	
   			} catch(NullPointerException ex) {
   				throw new SGIException(SGIException.ERROR_ENTITY_TEMPLATE_NULL);	
   			}
   		} else {
   			// if there are no templates each node is an entity
   			List eLs = this.getEntitiesList();
   			List mappings = this.getNodeValueMappingsList();
   			HashMap nextMap;
   			List nextColumn;
   			String nextEnt;
   			for (int i = 0; i < eLs.size(); i++) {
   				nextColumn = new ArrayList();
   				nextEnt = (String)eLs.get(i);
   				for (int ii = 0; ii < mappings.size(); ii++) {
   					nextMap = (HashMap)mappings.get(ii);
   					nextColumn.add(nextMap.get(nextEnt));		
   				}
   				results.add(nextColumn);		
   			}
   		}
   	} else {
   		String nextEntity;
   		SGIEntityTemplate nextTemplate;
   		for (int i = 0; i < entities.length; i++) {
   			nextEntity = entities[i];
   			nextTemplate = (SGIEntityTemplate)templateMap.get(nextEntity);
   			try {
   				results.add(nextTemplate.getEntityValuesList(this));
   			} catch(NullPointerException ex) {
   				throw new SGIException(SGIException.ERROR_ENTITY_TEMPLATE_NULL+" "+nextEntity);
   			}
   		}
   	}
   	
   	results.trimToSize();
   	
   	return results;
   }
   
   
   
   /**
    * Returns a 2-dim array each result[i] represents an array of alternative values for 
    * all entities associated with this result. 
    * If no templates are available each pattern node is considered as a unique 
    * entity. The ordering of the array[i] of values reflect either that of the
    * list returned by getEntityList().
    * This call is equivalent to calling getResultsArray(String[]) with a null
    * argument. 
    */      
   public String[][] getResultsArray() throws SGIException {
   	return getResultsArray(null);	
   }


   /**
    * Returns a 2-dim array each result[i] represents an array of alternative values for 
    * a (given) entity. If entity identifiers are provided only values for those will
    * be contained in the array, otherwise results for all entities are provided.
    * If no templates are available each pattern node is considered as a unique 
    * entity. The ordering of the array[i] of values reflect either that of the
    * provided entities or that of the list returned by getEntityList().
    */   
   public String[][] getResultsArray(String[] entities) throws SGIException {
   	String[][] results = null;	
   	try {
   	// if entities is null ALL entities should be returned
   	if (entities == null) {
   		if (templates != null) {
   			SGIEntityTemplate nextTemplate;
   			results = new String[templates.length][this.matchCount];
   			try {
   				for (int i = 0; i < templates.length; i++) {
   						results[i] = (String[])templates[i].getEntityValuesArray(this);	
   				}
   			}catch(NullPointerException ex) {
   				throw new SGIException(SGIException.ERROR_ENTITY_TEMPLATE_NULL);	
   			}
   		} else {
   			// if there are no templates each node is an entity
   			List eLs = this.getEntitiesList();
   			List mappings = this.getNodeValueMappingsList();
   			HashMap nextMap;
   			String[] nextColumn;
   			String nextEnt;
   			results = new String[eLs.size()][this.matchCount];
   			for (int i = 0; i < eLs.size(); i++) {
   				nextColumn = new String[mappings.size()];
   				nextEnt = (String)eLs.get(i);
   				for (int ii = 0; ii < mappings.size(); ii++) {
   					nextMap = (HashMap)mappings.get(ii);
   					nextColumn[ii] = (String)nextMap.get(nextEnt);		
   				}		
   				results[i] = nextColumn;
   			}   			
   		}
   	} else {
   		String nextEntity;
   		SGIEntityTemplate nextTemplate;
   		results = new String[entities.length][this.matchCount];
   		for (int i = 0; i < entities.length; i++) {
   			nextEntity = entities[i];
   			nextTemplate = (SGIEntityTemplate)templateMap.get(nextEntity);
   			try {
   				results[i] = (String[])nextTemplate.getEntityValuesArray(this);
   			} catch(NullPointerException ex) {
   				throw new SGIException(SGIException.ERROR_ENTITY_TEMPLATE_NULL+" "+nextEntity);
   			}
   		}
   		
   	}
		} catch(VerifyError ex) {
			System.out.println("Caught the buggar ... ");
			//ex.printStackTrace();	
		}
   	
		return results;   
   }
   
   
   /*
   public void setMatchList(List matches) {
      this.matchList = matches;
   }
   */
   
   /**
    * Returns the number of isomorphisms stored in this instance of 
    * <code>SGISearchResult</code>.
    */
   public int getMatchCount() {
      return this.matchCount;
   }
   
   
   /**
    * Returns the index of the pattern graph node from which the search
    * producing this result set was started.
    */
   public String getStartNode() {
      return this.startNode;
   }
   
   
   /**
    * Returns the search time in milliseconds for the search producing this
    * result set.
    */
   public long getSearchTime() {
      return this.searchTime;
   }
   
   
   /**
    * Returns the message associated with this search and its result.
    */
   public String getMessage() {
      return this.message;
   }
   
   /**
    * @deprecated
    */
   public int getUniqueResultCount() {
   		int unique = getMatchCount();
   		
   		List uniqueMappings = new ArrayList();
   		Object[] allMaps = getNodeIndexMappingsList().toArray();
   		
   		if (getMatchCount() > 0) {
   			uniqueMappings.add(allMaps[0]);
   		}
   		
   		HashMap nextMap;
   		
   		System.out.println("Doing duplicate check ... ");
   		long t0 = System.currentTimeMillis();
   		for (int i = 1; i < allMaps.length; i++) {
   			nextMap = (HashMap)allMaps[i];
   			for (int ii = 0; ii < i; ii++) {
   				if (nextMap.equals((HashMap)allMaps[ii])) {
   					unique--;
   					break;	
   				} else if (ii == i-1) {
   					uniqueMappings.add(allMaps[i]);
   				}	
   			}	
   		}
   		long t1 = System.currentTimeMillis();
   		System.out.println("took "+(t1-t0)+" ms.");
   		
   		return unique;
   }
}