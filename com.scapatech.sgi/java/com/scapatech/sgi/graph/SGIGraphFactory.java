package com.scapatech.sgi.graph;

import com.scapatech.sgi.SGIException;

/**
 * <code>SGIGraphFactory</code> is a factory class for MetaDataNodes, 
 * MetaDataEdges and MetaDataProperty. 
 * Created instances of the first two classes are provided with
 * unique indices, which is one of the main benefits of using this
 * factory.
 * 
 * @see com.scapatech.sgi.graph.MetaDataNode
 * @see com.scapatech.sgi.graph.MetaDataEdge
 * 
 * @author Stefan Daume, Stefan.Daume@scapatech.com
 * @since 2.0
 */
public class SGIGraphFactory {
	public static IndexFactory edgeIndexer = new IndexFactory();
	public static IndexFactory nodeIndexer = new IndexFactory();
	
	
	/**
	 * Resets the index counters for create instances of type MetaDataNode
	 * and MetaDataEdge. The next index for one of those instances will be 
	 * 0.
	 */
	public static void reset() {
		edgeIndexer = new IndexFactory();
		nodeIndexer = new IndexFactory();		
	}
	
	
	/**
	 * Creates an instance of MetaDataNode. The node index will be assigned 
	 * automatically.
	 * 
	 * @param value the value of this node
	 */
	public static MetaDataNode getMetaDataNode(String value) throws SGIException {
		MetaDataNode node = null;
		String index = nodeIndexer.nextIndex();
		if (value == null) {
			node = new MetaDataNode(index, index);	
		} else {
			node = new MetaDataNode(index, value);	
		}
		
		return node;
	}
	
	
	
	/**
	 * Creates an instance of MetaDataNode. The node index will be assigned 
	 * automatically.
	 * 
	 * @param value the value of this node
	 */	
	public static MetaDataNode getMetaDataNode(char[] value) throws SGIException {
		MetaDataNode node = null;
		String val = new String(value);
		
		String index = nodeIndexer.nextIndex();
		if (value == null) {
			node = new MetaDataNode(index, index);	
		} else {
			node = new MetaDataNode(index, val);	
		}
		
		return node;
	}
	
	
	
	/**
	 * Creates an instance of MetaDataNode. The node index will be assigned 
	 * automatically.
	 * 
	 * @param value the value of this node
	 */
	public static MetaDataNode getMetaDataNode(char value) throws SGIException {
		MetaDataNode node = null;
		StringBuffer valBuff = new StringBuffer();
		valBuff.append(value);
		String val = valBuff.toString();
		
		String index = nodeIndexer.nextIndex();
		//if (value == null) {
		//	node = new MetaDataNode(index, index);	
		//} else {
			node = new MetaDataNode(index, val);	
		//}
		
		return node;
	}


	
	/**
	 * Creates an instance of MetaDataEdge. The edge index will be assigned 
	 * automatically.
	 * 
	 * @param node1 the index of the first node incident with this edge
	 * @param node2 the index of the second node incident with this edge
	 * @param value the value of this node
	 * @param direction the direction of this edge relative from node1 to node2;
	 * 		  see MetaDataEdge for valid direction values
	 * 
	 * @throws com.scapatech.sgi.SGIException if node1 or node2 are null or the
	 * 			direction is invalid
	 * 
	 * @see com.scapatech.sgi.graph.MetaDataEdge
	 */
	public static MetaDataEdge getMetaDataEdge(String node1, String node2,
																String value, String direction) throws SGIException {
		MetaDataEdge edge = null;
		if ((node1 == null) || (node2 == null)) {
			throw new SGIException("Must provide 2 non-NULL nodes for edge.");	
		}
		
		String direct;
		if (direction == null) {
			direct = MetaDataEdge.DIRECTION_TYPE_NONE;	
		} else {
			if (	 direction.equals(MetaDataEdge.DIRECTION_TYPE_BACKWARD)	
				 || direction.equals(MetaDataEdge.DIRECTION_TYPE_DOUBLE)	
				 || direction.equals(MetaDataEdge.DIRECTION_TYPE_FORWARD)	) {
				 direct = direction;	
			} else {
				 throw new SGIException("Invalid edge direction type: "+direction);	
			}
		}
		
		String index = edgeIndexer.nextIndex();
		
		if (value == null) {
			edge = new MetaDataEdge(index, node1, node2, direct, index);	
		} else {
			edge = new MetaDataEdge(index, node1, node2, direct, value);	
		}
		
		return edge;
	}
	
	
	/**
	 * Creates an instance of MetaDataEdge. The edge index will be assigned 
	 * automatically.The edge will be directed from node1 to node2.
	 * 
	 * @param node1 the index of the first node incident with this edge
	 * @param node2 the index of the second node incident with this edge
	 * @param value the value of this node
	 * 
	 * @throws com.scapatech.sgi.SGIException if node1 or node2 are null 
	 */	
	public static MetaDataEdge getMetaDataEdgeForward(String node1, String node2, String value) 
												throws SGIException {
		return getMetaDataEdge(node1, node2, value, MetaDataEdge.DIRECTION_TYPE_FORWARD);												
	}


	/**
	 * Creates an instance of MetaDataEdge. The edge index will be assigned 
	 * automatically.The edge will be directed from node2 to node1.
	 * 
	 * @param node1 the index of the first node incident with this edge
	 * @param node2 the index of the second node incident with this edge
	 * @param value the value of this node
	 * 
	 * @throws com.scapatech.sgi.SGIException if node1 or node2 are null 
	 */		
	public static MetaDataEdge getMetaDataEdgeBackward(String node1, String node2, String value) 
												throws SGIException {
		return getMetaDataEdge(node1, node2, value, MetaDataEdge.DIRECTION_TYPE_BACKWARD);												
	}


	/**
	 * Creates an instance of MetaDataEdge. The edge index will be assigned 
	 * automatically.The edge will be directed from both node1 to node2 and back.
	 * 
	 * @param node1 the index of the first node incident with this edge
	 * @param node2 the index of the second node incident with this edge
	 * @param value the value of this node
	 * 
	 * @throws com.scapatech.sgi.SGIException if node1 or node2 are null 
	 */		
	public static MetaDataEdge getMetaDataEdgeDouble(String node1, String node2, String value) 
												throws SGIException {
		return getMetaDataEdge(node1, node2, value, MetaDataEdge.DIRECTION_TYPE_DOUBLE);												
	}


	/**
	 * Creates an instance of MetaDataEdge. The edge index will be assigned 
	 * automatically.The edge will be undirected.
	 * 
	 * @param node1 the index of the first node incident with this edge
	 * @param node2 the index of the second node incident with this edge
	 * @param value the value of this node
	 * 
	 * @throws com.scapatech.sgi.SGIException if node1 or node2 are null 
	 */		
	public static MetaDataEdge getMetaDataEdgeNone(String node1, String node2, String value) 
												throws SGIException {
		return getMetaDataEdge(node1, node2, value, MetaDataEdge.DIRECTION_TYPE_NONE);												
	}

	
	/**
	 * Returns an instance of MetaDataProperty.
	 * 
	 * @param propertyName the identifier for this property
	 * @param propertyValue the value of this property
	 * 
	 * @throws com.scapatech.SGIException if propertyName or propertyValue are null 
	 */
	public static MetaDataProperty getMetaDataProperty(String propertyName, 
																		  String propertyValue ) 
								throws SGIException {
		MetaDataProperty prop;
		
		if ((propertyName == null) || (propertyValue == null)) {
			throw new SGIException("Property name and value most not be NULL.");
		} else {
			prop = new MetaDataProperty(propertyName, propertyValue);	
		}
		
		return prop;								
	} 
	
}

/**
 * <code>IndexFactory</code> provides the means to obtain unique
 * indices for nodes and edges. The class employs the singleton
 * pattern to ensure that only one instance is available at any 
 * time and indices are indeed unique.
 */
final class IndexFactory {
	//private static IndexFactory factory = new IndexFactory();
	private int currIndex = -1;
	
	public IndexFactory() {
		currIndex = -1;	
	}
	
	private int getNextIndex() {
		currIndex++;
		return currIndex;	
	}
	
	/**
	 * Returns a String specifying an integer in the range 0-MAX_INTEGER. Which
	 * represents unique index with regard to this GraphFactory.
	 */
	protected final String nextIndex() {
		String index = ""+getNextIndex();
		return index;	
	}
}