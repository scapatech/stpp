package com.scapatech.sgi;


import java.util.List;


/**
 * <code>SGIEntityTemplate</code> provides the means to map between a generalisable
 * entity graph components. In many cases a generalisable will be represented by one 
 * particular node in pattern graph. Assuming a node represents the concept of a user
 * name and its value in the pattern graph is KIRK. Furthermore we will assume that
 * the generalisable entity is referenced by the unique parameter name P42. 
 * The entity key in this case is P42 and the template would define a mapping 
 * between the entity value KIRK and the node representing it in the pattern graph.
 * Presented with an SGISearchResult containing isomorphic mappings between pattern 
 * and model graph nodes and edges. The template should be able to determine that
 * if the pattern graph node representing KIRK is isomorphic to a model graph
 * node with value PICARD, the alternative entity value defined by this mapping 
 * is PICARD.
 * <BR>
 * In some cases the representation is not as straightforward. Assuming for example
 * that we want to generalise the entity P8 with sampled value KIRK, but each 
 * character has to be represented by a distinct node, i.e. 4 nodes with values
 * K,I, R and K. In this case the isomorphic node mappings have to be processed 
 * using the resolution strategy defined in an entity template in order to about 
 * a composite value for the generalisable entity. The given example would be covered 
 * by the default implementation of SGIEntityTemplate.
 * 
 * @author Stefan Daume, Stefan.Daume@scapatech.com
 * @since 2.0
 * 
 * @see com.scapatech.sgi.DefaultSGIEntityTemplate   
 */
public abstract class SGIEntityTemplate {
	protected String key = null;
	protected Object[] components = null; 
	
	
	/**
	 * Creates an instance of SGIEntityTemplate defining a template for 
	 * a unique generalisable entity.
	 * 
	 * @param entityKey a unique identifier by which this entity is referenced
	 * @param mappedComponents an array of components which provide the information
	 * 		  required to infer an entity value; typically this will be a set of
	 * 		  pattern graph nodes and edges, in more complex setups this set
	 * 		  could however arbitrary user-defined objects that are required to
	 * 		  obtain entity values 
	 * @throws com.scapatech.sgi.SGIException if the entity key is null
	 */
	public SGIEntityTemplate(String entityKey, Object[] mappedComponents) throws SGIException {
		// the template must have a valid key which means non-NULL and valid
		// nodes again non-NULL
		if (entityKey != null)  {
			if (mappedComponents == null) {
				//throw new SGIException(SGIException.ERROR_ENTITY_COMPONENTS_NULL);
			} else {
				if (mappedComponents != null) {
					for (int i = 0; i < mappedComponents.length; i++) {
						if (mappedComponents[i] == null) {
							//throw new SGIException(SGIException.ERROR_ENTITY_COMPONENTS_NULL);	
						}	
					}
				}
				
				// if everything is fine we can set the values
				key = entityKey;
				components = mappedComponents;				
			}
		} else {
			throw new SGIException(SGIException.ERROR_ENTITY_KEY_NULL);
		} 		
	}


	/**
	 * Implement this method to define the mapping for this entity. Given
	 * an SGI search result the node/edge mappings given in the result should
	 * be used to obtain an entity value for each isomorphic graph mapping
	 * and return all values for the given entity as a List of String 
	 * instances. Which graph components are used in the mapping depends 
	 * on the set of mappedComponents defined for this template.
	 * 
	 * @param sgiSearchResult result of an SGI search
	 */
	public abstract List getEntityValuesList(SGISearchResult sgiSearchResult) throws SGIException;
	
	
	/**
	 * Convenience method which returns a set of entity values as a String array.
	 * 
	 * @param sgiSearchResult
	 */
	public final String[] getEntityValuesArray(SGISearchResult sgiSearchResult) throws SGIException {
		List ls = getEntityValuesList(sgiSearchResult);	
		String[] s = (String[])ls.toArray(new String[ls.size()]);
		
		return s;
	}
	
	/**
	 * Returns the unique identifier for the entity referenced by this instance
	 * of SGIEntityTemplate.
	 */
	public String getKey() {
		return key;	
	}
}
