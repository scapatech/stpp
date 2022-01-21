package com.scapatech.sgi.graph;

import java.util.ArrayList;
import java.util.List;


/**
 * <code>MetaDataEdge</code> represents a graph edge in our internal
 * representation of graphs. An edge connects two nodes in a graph. 
 * Each edge has an index which must be a
 * unique identifier for this edge/<code>MetaDataEdge</code>. 
 * Each edge carries references to the indices of the two nodes it connects. 
 * In this implementation nodes are represented as instances of 
 * <code>MetaDataNode</code>s. NOTE that two nodes can be connected by
 * more than one edge. Each of those edges will be considered unique.
 * Each edge can be labelled. We consider an edge to be labelled if it has a 
 * non-empty set of properties. A label is comprised of all properties
 * of an edge. Each property is internally represented as an instance
 * of <code>MetaDataProperty</code>. An edge's label and index are not 
 * the same.
 * <BR>
 * The direction of an edge is a property that is not considered to be part 
 * of the set of properties that an edge label is comprised of. The direction 
 * of an edge is given as the direction from node1 (the node referenced by the 
 * index returned by this classes <code>getNode1()</code> method) to node2. The 
 * possible values for the direction property are <b>forward, backward</b>
 * and <b>double</b>. Use the static <code>DIRECTION_TYPE_X</code> variables
 * to access the valid values. Alternatively the direction value might be set 
 * to <code>null</code> which is equivalent to an undirected edge.
 * <BR>
 * A graph is a collection of instances of <code>MetaDataNode</code>s and
 * <code>MetaDataEdge</code>s and is internally represented as an 
 * <code>SGIGraph</code> object.
 *
 * <BR>
 * Version 1.1 introduced the concept of edge values. Previously, an edge's 
 * index was equivalent to its value which resulted in a restriction that 
 * allowed no duplication of values. The edge value will usually be the 
 * the piece of information which is (or is part of) the variable component
 * in a specific generalisation problem.
 *
 * @see com.scapatech.sgi.graph.MetaDataProperty
 * @see com.scapatech.sgi.graph.MetaDataNode
 * @see com.scapatech.sgi.graph.SGIGraph
 * 
 * @author Stefan Daume, Stefan.Daume@scapatech.com
 * @version 1.1
 */
public class MetaDataEdge implements Cloneable {
   private String 	index, 
   					node1, 
                  	node2, 
                  	direction,
                  	value;
   private ArrayList properties;
   public static final String DIRECTION_TYPE_FORWARD = "forward",
                              DIRECTION_TYPE_BACKWARD = "backward",
                              DIRECTION_TYPE_NONE = "none",
                              DIRECTION_TYPE_DOUBLE = "double";
      
   
   /**
    * Creates an instance of <code>MetaDataEdge</code>.    
    */
   public MetaDataEdge() {
      properties = new ArrayList();
   }
   

   /**
    * Creates an instance of <code>MetaDataEdge</code>. Except for the
    * direction none of these arguments must be null.
    *
    * @param indexName the unique identifier for this edge
    * @param node1Name first of the nodes this edge is incident with
    * @param node2Name second of the nodes this edge is incident with
    * @param directionType the value of the direction property
    */
   public MetaDataEdge(String indexName, String node1Name, 
                        String node2Name, String directionType, String edgeValue) {
      index = indexName;
      node1 = node1Name; 
      node2 = node2Name;
      value = edgeValue;
      setDirection(directionType);
      //direction = directionType;
      properties = new ArrayList();
   }

   
   /**
    * Returns a clone of this instance of <code>MetaDataEdge</code>.
    */
   public Object clone() {
      MetaDataEdge o = null;
      try {
         o = (MetaDataEdge)super.clone();
      } catch(CloneNotSupportedException ex) {
         //ex.printStackTrace();
      }
      
      // create a deep copy of the property list
      o.properties = (ArrayList)o.properties.clone();
      for (int i = 0; i < o.properties.size(); i++) {
         o.properties.set(i, ((MetaDataProperty)o.properties.get(i)).clone() ); 
      }

      return o;
   }
   
   
   /**
    * Sets the index for this instance of <code>MetaDataEdge</code>. The
    * index is supposed to be a unique identifier for this node. The index
    * should preferably be set at the point of construction.
    *
    * @param indexName the index for this node
    */
   public void setIndex(String indexName) {
      this.index = indexName;
   }
   
   
   /**
    * Sets the index of the first of the nodes this edge/<code>MetaDataEdge</code> 
    * is incident with. This refers to a node index which is supposed to be a 
    * unique identifier for the appropriate node. This value 
    * should preferably be set at the point of construction.
    *
    * @param node1Name index of the first of the nodes this edge is incident with
    */
   public void setNode1(String node1Name) {
      this.node1 = node1Name;
   }
   
   
   /**
    * Sets the index of the second of the nodes this edge<code>MetaDataEdge</code> 
    * is incident with. This refers to a node index which is supposed to be a 
    * unique identifier for the appropriate node. This value 
    * should preferably be set at the point of construction.
    *
    * @param node2Name index of the second of the nodes this edge is incident with
    */
   public void setNode2(String node2Name) {
      this.node2 = node2Name;
   }
   
   /**
    * Sets the value of this <code>MetaDataEdge</code>.
    *
    * @param edgeValue value of this edge
    */
   public void setValue(String edgeValue) {
      this.value = edgeValue;
   }

   
   /** 
    * Sets the direction for this instance of <code>MetaDataEdge</code>. 
    * Use the static <code>DIRECTION_TYPE_X</code> variables
    * to access the valid values. Alternatively the direction value might be set 
    * to <code>null</code> which is equivalent to an undirected edge.
    */
   public void setDirection(String directionType) {
      if (directionType == null) {
         //this.direction = DIRECTION_TYPE_NONE;
         this.direction = directionType;
      } else {
         this.direction = directionType;
      }
   }
     
      
   /**
    * Returns the index of this edge.
    */
   public String getIndex() {
      return index;
   }
      
      
   /**
    * Returns the value of this edge.
    */
   public String getValue() {
      return value;
   }
         
      
   /**
    * Returns the index referencing the first node of this edge.
    */
   public String getNode1() {
      return node1; 
   }
      
      
   /**
    * Returns the index referencing the second node of this edge.
    */
   public String getNode2() {
      return node2; 
   }
      
      
   /**
    * Returns the value of the direction property for this edge. NOTE 
    * that this could be <code>null</code>.
    */
   public String getDirection() {
      return direction; 
   }
      
      
   /**
    * Returns <code>true</code> if the value of this edge's direction property is
    * NOT <code>null</code>.
    */
   public boolean isDirected() {
      boolean directed = false;
      if (direction == null) {
         directed = false;  
      } else {
         directed = true;  
      }
         
      return directed;
   }
      
      
   /**
    * Adds a property to this instance of <code>MetaDataEdge</code>. An
    * edge property is represented as an instance of 
    * <code>MetaDataProperty</code>. An edge can have multiple properties,
    * thus multiple calls of this method will not remove or override
    * previously added properties.
    */
   public void addProperty(MetaDataProperty property) {
      properties.add(property); 
   }
      
      
   /**
    * Returns the complete list of properties for this edge. All elements
    * of the returned <code>List</code> are of type <code>MetaDataProperty</code>.
    */
   public List getProperties() {
      return properties; 
   }
      
      
   /**
    * Returns a String representation of this instance of <code>MetaDataEdge</code>.
    */
   public String toString() {
      String s = index + ": " + node1 + "-" + direction + "->" + node2 + " with " + properties.toString() + " and value "+value+"\n";
      return s;
   }
}
