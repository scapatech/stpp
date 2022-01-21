package com.scapatech.sgi.matcher;


import java.util.List;
import java.util.ArrayList;


/**
 * <code>MatcherConfigDataModel</code> provides the information to
 * configure a <code>Matcher</code>. A <code>MatcherConfigDataModel</code> 
 * is associated with a particular pattern graph. It stores lists of edge and node
 * label properties as well as information about whether the graph 
 * is directed. For each of these properties a <code>GraphProperty</code>
 * object is created. Through calling the appropriate setIncluded method
 * for this object the associated property can be excluded or included from
 * consideration during the matching process.
 *
 * @see com.scapatech.sgi.matcher.Matcher
 */
public class MatcherConfigDataModel {
   private GraphProperty includeDirection;
   private List edgeProperties, nodeProperties;
   private String directionTag = "direction";
   
   
   /**
    * Creates an instance of <code>MatcherConfigDataModel</code> with no
    * information about edge, node properties or graph direction.
    */
   public MatcherConfigDataModel() {
      this(null, null, null);    
   }
   
   
   /**
    * Creates an instance of <code>MatcherConfigDataModel</code> storing information 
    * about edge properties, node properties and graph direction. 
    * 
    * @param edgeProps a list of Strings each of which represents an edge property;
    *        by default all will be included in the matching process
    * @param nodeProps a list of Strings each of which represents a node property;
    *        by default all will be included in the matching process
    * @param direction null if this is an undirected graph, otherwise the boolean value
    *        value will be used to determine whether this property will be included
    *        in the matching process
    */
   public MatcherConfigDataModel(List edgeProps, List nodeProps, Boolean direction) {
      edgeProperties = new ArrayList();
      if (edgeProps != null) {
        String p;
        for (int i = 0; i < edgeProps.size(); i++) {
           p = (String)edgeProps.get(i);
           edgeProperties.add(new GraphProperty(p, true));
        }
      }
      
      nodeProperties = new ArrayList();
      if (nodeProps != null) {
        String p;
        for (int i = 0; i < nodeProps.size(); i++) {
           p = (String)nodeProps.get(i);
           nodeProperties.add(new GraphProperty(p, true));
        }
      }
      
      if (direction == null) {
         includeDirection = null;
      } else {
         includeDirection = new GraphProperty(directionTag, direction.booleanValue());
      }
   }
   
   
   /**
    * Returns a <code>List</code> of GraphProperty objects each of which 
    * represents an edge label property that has been passed into the 
    * object at construction.
    *
    * @see com.scapatech.sgi.matcher.MatcherConfigDataModel.GraphProperty
    */
   public List getEdgeProperties() {
      return edgeProperties;
   }
   
   
   /**
    * Returns a <code>List</code> of GraphProperty objects each of which 
    * represents a node label property that has been passed into the 
    * object at construction.
    *
    * @see com.scapatech.sgi.matcher.MatcherConfigDataModel.GraphProperty
    */
   public List getNodeProperties() {
      return nodeProperties;
   }
   
   
   /** 
    * Returns an instance of <code>GraphProperty</code> associated with the
    * direction property of a graph. If this is null no direction information 
    * was provided for this graph.
    *
    * @return a GraphProperty instance or null if no direction information
    *         was provided at construction
    * @see com.scapatech.sgi.matcher.MatcherConfigDataModel.GraphProperty
    */
   public GraphProperty getDirection() {
      return includeDirection;
   }
   

   /**
    * Returns a <code>List</code> of GraphProperty objects each of which 
    * represents an edge label property that has been passed into the 
    * object at construction and has been selected for inclusion in the
    * matching process.
    *
    * @see com.scapatech.sgi.matcher.MatcherConfigDataModel.GraphProperty
    */
   public List getIncludedEdgeProperties() {
      List l = new ArrayList();
      
      GraphProperty p;
      for (int i = 0; i < edgeProperties.size(); i++) {
        p = (GraphProperty)edgeProperties.get(i);
        if (p.isIncluded()) {
          l.add(p.getName());   
        }
      }
      
      return l;
   }
   
   
   /**
    * Returns a <code>List</code> of GraphProperty objects each of which 
    * represents a node label property that has been passed into the 
    * object at construction and has been selected for inclusion in the
    * matching process.
    *
    * @see com.scapatech.sgi.matcher.MatcherConfigDataModel.GraphProperty
    */
   public List getIncludedNodeProperties() {
      List l = new ArrayList();
      
      GraphProperty p;
      for (int i = 0; i < nodeProperties.size(); i++) {
        p = (GraphProperty)nodeProperties.get(i);
        if (p.isIncluded()) {
          l.add(p.getName());   
        }
      }
      
      return l;
   }
   
   /*
   public void setDirection(boolean include) {
      if (includeDirection != null) {
         includeDirection.setIncluded(include);
      } else {
         // do nothing 
         // if its null, the setting can't be changed
      }
   }
   */ 
   
   /**
    * <code>GraphProperty</code> is a convenience class to store
    * properties that are associated with labels of edges and nodes 
    * in a graph matching problem.
    */
   public class GraphProperty {
      private boolean included;
      private String property;

      
      /**
       * Creates an instance of <code>GraphProperty</code> for a 
       * property with the given name. The boolean argument signals 
       * whether this property should be considered for the matching 
       * of nodes and labels.
       *
       * @param name the property name which will appear as the value of
       *        the type attribute in a property Element
       * @param include true if the value of property elements with the 
       *        given attribute value should be considered, false 
       *        otherwise
       */
      public GraphProperty(String name, boolean include) {
         property = name;
         included = include;
      }
      
      
      /**
       * Returns a String representing the property name.
       */
      public String getName() {
         return property; 
      }
      
      
      /**
       * <code>True</code> if the property is included <code>false</code>
       * otherwise.
       */
      public boolean isIncluded() {
         return included; 
      }
      
      
      /**
       * Changes the setting for this property such that it is included or
       * excluded from the matching process.
       *
       * @param include true if this property should be considered, false 
       *        otherwise
       */
      public void setIncluded(boolean include) {
         included = include; 
      }
      
      
      /**
       * Returns a String representation of this object.
       */
      public String toString() {
         return getName(); 
      }
   }
}