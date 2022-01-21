package com.scapatech.sgi;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import com.scapatech.sgi.graph.MetaDataNode;

/**
 * The default implementation of <code>SGIEntityTemplate</code>. In this case
 * the entity value is a composite of an ordered set of nodes mapped to the 
 * entity. 
 * <BR>
 * The default implementation is equivalent to 
 * <code>SGINodeCompositeEntityTemplate</code>.
 * 
 * @author Stefan Daume, Stefan.Daume@scapatech.com
 * @since 1.0 
 * 
 * @see com.scapatech.sgi.SGINodeCompositeEntityTemplate
 */
public class DefaultSGIEntityTemplate extends SGIEntityTemplate {

	/**
	 * Constructor for DefaultSGIEntityTemplate.
	 * @param entityKey the unique identifier by which this entity is referenced
	 * @param mappedComponents the components to which this entity is mapped in the
	 * 		  context of a pattern graph and which
	 * 		  resolve to an entity value if the mapping rules are applied 
	 * @throws SGIException thrown if one of the mapped components is not an instance
	 * 			of com.scapatech.sgi.graph.MetaDataNode
	 */
	public DefaultSGIEntityTemplate(String entityKey, Object[] mappedComponents)
		throws SGIException {
		super(entityKey, mappedComponents);
		try {
			MetaDataNode nextNode;
			for (int i = 0; i < components.length; i++) {
				nextNode = (MetaDataNode)components[i];	
			}
		} catch(ClassCastException ex) {
			throw new SGIException("SGINodeCompositeEntityTemplate: expected MetaDataNode");	
		}
	}

	/**
	 * Returns a List of <code>String</code> instances each of which represents a
	 * valid alternative value for the entity defined by this template. 
	 * 
	 * @param sgiSearchResult a result of an SGI search; it contains mappings between
	 * 		  pattern nodes/edges and model nodes/edges and provides thus the information
	 * 		  obtain entity values 
	 * 
	 * @see com.scapatech.sgi.SGIEntityTemplate#getEntityValuesList(SGISearchResult)
	 */
	public final List getEntityValuesList(SGISearchResult sgiSearchResult)
		throws SGIException {
			
		List entityList = new ArrayList(sgiSearchResult.getMatchCount());
		
		List nodeMappings = sgiSearchResult.getNodeValueMappingsList();
		
		HashMap nextMap = null;
		StringBuffer nextEntityValue = new StringBuffer();
		String nextNodeIndex;
		
		try {
			for (int i = 0; i < nodeMappings.size(); i++) {
				nextEntityValue.delete(0,nextEntityValue.length());
				nextMap = (HashMap)nodeMappings.get(i);
				
				// components must be a list of MetaDataNode instances
				for (int ii = 0; ii < components.length; ii++) {
					nextNodeIndex = ((MetaDataNode)components[ii]).getIndex();
					nextEntityValue.append( nextMap.get(nextNodeIndex) );	
				}
			
				entityList.add( nextEntityValue.toString() );
			}
		} catch(NullPointerException ex) {
			throw new SGIException(SGIException.ERROR_ENTITY_MAPPING_NULL);	
		}
		
		return entityList;
	}

}
