package com.scapatech.sgi.search;


import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

import com.scapatech.sgi.graph.*;


/**
 * <code>RestrictorConstraint</code> implements the <code>NodeConstraint</code>
 * interface intended to describe constraints for the matching of nodes in
 * subgraph isomorphism. It allows to define (for individual nodes) a set of nodes
 * which will be accepted as matching nodes under subgraph isomorphism. See the
 * documentation for <code>Constraints</code> and <code>Matcher</code> to find
 * out more about this subgraph isomorphism implementation.
 * <BR>
 * This class was defined for use with the Essbase specific restrictor. 
 *
 * @see com.scapatech.sgi.search.NodeConstraint
 * @see com.scapatech.sgi.search.EdgeConstraint
 * @see com.scapatech.sgi.matcher.Matcher
 * @see com.scapatech.sgi.search.Constraints
 */
public class RestrictorConstraint implements NodeConstraint {
   private HashMap restrictionsMap;
  
  
   /**
    * Creates an instance of <code>RestrictorConstraint</code> with no
    * restrictions set for any node. Use the <code>addRestriction</code>
    * methods to add restrictions for individual nodes.
    *
    * @see #addRestriction(java.lang.String, java.lang.String)
    * @see #addRestriction(java.lang.String, java.util.List)
    */
   public RestrictorConstraint() {
      restrictionsMap = new HashMap();
   }
  
  
   /**
    * Creates an instance of <code>RestrictorConstraint</code> with a set
    * of restrictions given in form of a <code>HashMap</code>. The keys in
    * this map have to be of type String and each key has to be associated 
    * with a <code>java.util.List</code> of Strings. The key String 
    * corresponds to the index of the node for which the restrictions are
    * set and the Strings in the value List correspond to indices of nodes
    * that are the only allowed replacement for this node when matching 
    * nodes.
    *
    * @param restrictions the restrictions for individual nodes
    */
   public RestrictorConstraint(HashMap restrictions) {
      if (restrictions == null) {
         restrictionsMap = new HashMap(); 
      } else {
         restrictionsMap = restrictions; 
      }
   }
    
   
   /** 
    * Adds a restriction for an individual node to the set of node restrictions
    * stored by this instance of <code>RestrictorConstraint</code>.
    * <BR>
    * NOTE: if this method is called repeatedly with the same patternNodeName
    * previously set restrictions will be replaced
    * 
    * @param patternNodeName index of the node for which this restriction is set;
    * @param allowedMatches List of Strings corresponding to indices of nodes which
    *        are the only accepted replacements for patternNodeName 
    */
   public void addRestriction(String patternNodeName, List allowedMatches) {
      restrictionsMap.put(patternNodeName, allowedMatches);
   }
   
   
   /**
    * Adds/extends the restriction for an individual node. 
    * <BR>
    * NOTE: if this method is called repeatedly with the same patternNodeName
    * previously set restrictions will <b>NOT</b> be replaced; instead 
    * allowedMatch will be added to the existing set of allowed replacements
    * for patternNodeName.
    *
    * @param patternNodeName index of the node for which this restriction is set;
    * @param allowedMatch index of a node which will be accepted as a replacement
    *        for patternNodeName
    */
   public void addRestriction(String patternNodeName, String allowedMatch) {
      List restriction = (List)restrictionsMap.get(patternNodeName);
    
      if (restriction == null) {
         restriction = new ArrayList();
         restriction.add(allowedMatch);
         restrictionsMap.put(patternNodeName, restriction);
      } else {
         restriction.add(allowedMatch);
      }
   }
    
   
   /**
    * Returns <code>true</code> if 1) there are no restrictions set for 
    * patternNode or 2) if modelNode is referenced in the set of nodes that
    * are considered as allowed replacements for patternNode, <code>false</code> 
    * otherwise.
    *
    * @param patternNode the node in pattern graph for which a matching node is
    *        sought in model graph
    * @param modelNode the node in model graph that must satisfy the constraints
    *        to be considered as a match for patternNode in pattern graph
    */
   public boolean isSatisfied(MetaDataNode patternNode, MetaDataNode modelNode) {
      boolean satisfied = false;
      List restrictions = (List)restrictionsMap.get(patternNode.getIndex());
      String modelNodeIndex, allowedNode;
      
      if (restrictions == null) {
         satisfied = true;   
      } else {
         modelNodeIndex = modelNode.getIndex();
         for (int i = 0; i < restrictions.size(); i++) {
            allowedNode = (String)restrictions.get(i); 
            if (allowedNode.equals(modelNodeIndex)) {
               satisfied = true;
               break;
            }
         }
      }
      
      return satisfied;
   }
}