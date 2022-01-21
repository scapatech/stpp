package com.scapatech.sgi.graph;

import java.util.List;
import java.util.ArrayList;


/**
 * <code>MetaDataNode</code> represents a graph node in our internal
 * representation of graphs. Each node has an index which must be a
 * unique identifier for this node/<code>MetaDataNode</code>. Each node
 * can be labelled. We consider a node to be labelled if it has a 
 * non-empty set of properties. A label is comprised of all properties
 * of a node. Each property is internally represented as an instance
 * of <code>MetaDataProperty</code>. A node's label and index are not 
 * the same.
 * <BR>
 * NOTE that an instance of <code>MetaDataNode</code> does not carry any
 * information about its relation/connection to other nodes in a graph.
 * Node connections are represented by instances of <code>MetaDataEdge</code>.
 * <BR>
 * A graph is a collection of instances of <code>MetaDataNode</code>s and
 * <code>MetaDataEdge</code>s and is internally represented as an 
 * <code>SGIGraph</code> object.
 * <BR>
 * Version 1.1 introduced the concept of node values. Previously, a node's 
 * index was equivalent to its value which resulted in a restriction that 
 * allowed no duplication of values. The node value will usually be the 
 * the piece of information which is (or is part of) the variable component
 * in a specific generalisation problem.
 *
 * @see com.scapatech.sgi.graph.MetaDataProperty
 * @see com.scapatech.sgi.graph.MetaDataEdge
 * @see com.scapatech.sgi.graph.SGIGraph
 * 
 * @version 1.1 
 */
public class MetaDataNode implements Cloneable {
   private String 	name,
   					value;

   private ArrayList properties;
      
   
   /**
    * Creates an instance of <code>MetaDataNode</code>.
    */
   public MetaDataNode() {
      properties = new ArrayList();
   }
   
   
   /**
    * Creates an instance of <code>MetaDataNode</code> with the given
    * argument as this node's index.
    *
    * @param nodeName the unique identifier for this node
    */
   public MetaDataNode(String nodeName) {
      name = nodeName;
      properties = new ArrayList();
   }

   /**
    * Creates an instance of <code>MetaDataNode</code> with the first
    * argument as this node's index and the second argument as this 
    * node's value. 
    *
    * @param nodeName the unique identifier for this node
    * @param nodeValue the value of this node
    */
   public MetaDataNode(String nodeName, String nodeValue) {
      name = nodeName;
      value = nodeValue;
      properties = new ArrayList();
   }

   
   
   /**
    * Returns a clone of this instance of <code>MetaDataNode</code>.
    */
   public Object clone() {
      MetaDataNode o = null;
      try {
         o = (MetaDataNode)super.clone();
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
    * Sets the index for this instance of <code>MetaDataNode</code>. The
    * index is supposed to be a unique identifier for this node.
    *
    * @param index the index for this node
    */
   public void setIndex(String index) {
      this.name = index;
   }
   
   
   /**
    * Sets the value for this instance of <code>MetaDataNode</code>.
    * 
    * @param nodeValue the value of this node
    */
   public void setValue(String nodeValue) {
      this.value = nodeValue;
   }
   
   
   /**
    * Returns a String representing this nodes index.
    */
   public String getIndex() {
      return name;
   }
     
 
   /**
    * Returns a String representing this nodes value.
    */
   public String getValue() {
      return value;
   }

      
   /**
    * Adds a property to this instance of <code>MetaDataNode</code>. A
    * node property is represented as an instance of 
    * <code>MetaDataProperty</code>. A node can have multiple properties,
    * thus multiple calls of this method will not remove or override
    * previously added properties.
    */
   public void addProperty(MetaDataProperty property) {
      properties.add(property); 
   }
      
      
   /**
    * Returns the complete list of properties for this node. All elements
    * of the returned <code>List</code> are of type <code>MetaDataProperty</code>.
    */
   public List getProperties() {
      return properties; 
   }
      
      
   /**
    * Returns a String representation of this instance of <code>MetaDataNode</code>.
    */
   public String toString() {
      String s = name + " with " + properties.toString() + " and value "+value+"\n";
      return s;
   }
}
