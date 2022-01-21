package com.scapatech.sgi.graph;



/**
 * <code>MetaDataProperty</code> is used to represent the properties of
 * <code>MetaDataNode</code>s and <code>MetaDataEdge</code>s in our 
 * implementation of the subgraph isomorphism problem. Both nodes and 
 * edges can have labels which consist of a variable size set of 
 * <code>MetaDataProperty</code>s. Each <code>MetaDataProperty</code>
 * is identified by its type and is assigned a value.
 * 
 * @see com.scapatech.sgi.graph.MetaDataNode
 * @see com.scapatech.sgi.graph.MetaDataEdge
 */
public class MetaDataProperty implements Cloneable {
   private String propType;
   private String propValue;
      
      
   /**
    * Creates an instance of <code>MetaDataProperty</code> of the given
    * type and value. The type is used to identify properties that can
    * be compared. I.e. in subgraph isomorphism two nodes might match if
    * both nodes have the same set of property types and for each type of 
    * property both nodes have the same value.
    *
    * @param type the type of this property 
    * @param value the value of this property
    */
   public MetaDataProperty(String type, String value) {
      propType = type;
      propValue = value;
   }
    
      
   /**
    * Returns a clone of this instance of <code>MetaDataProperty</code>.
    */
   public Object clone() {
      MetaDataProperty o = null;
      try {
         o = (MetaDataProperty)super.clone();
      } catch(CloneNotSupportedException ex) {
         //ex.printStackTrace(); 
      }
      
      return o;
   }
      
      
   /**
    * Returns a String representing the type of this property.
    */
   public String getPropertyType() {
      return propType; 
   }
    
      
   /**
    * Returns a String representing the value of this property.
    */
   public String getPropertyValue() {
      return propValue; 
   }
      
      
   /**
    * Returns a String representation of this instance of <code>MetaDataProperty</code>.
    */
   public String toString() {
      String s = propType + ": " + propValue;
      return s;
   }
}
