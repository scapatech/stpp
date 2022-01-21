package com.scapatech.sgi.search;

import com.scapatech.sgi.graph.*;


/**
 * <code>NodeConstraint</code> is an interface that has to be implemented by
 * classes that define constraints that have to be satisfied by a pair of
 * <code>MetaDataNode</code>s when searching for subgraph isomorphisms. Classes
 * implementing this interface can be added to <code>Constraints</code> which
 * provides the appropriate interface for <code>Matcher</code> to verify that
 * all constraints collected in <code>Constraints</code> are satisfied.
 *
 * @see com.scapatech.sgi.search.Constraints
 * @see com.scapatech.sgi.search.EdgeConstraint
 * @see com.scapatech.sgi.graph.MetaDataNode
 * @see com.scapatech.sgi.matcher.Matcher
 */
public interface NodeConstraint {
   
   /**
    * An implementation of this method should return true if the given pair of
    * <code>MetaDataNode</code>s satisfies the constraint represented by the 
    * class implementing this interface.
    */
   public boolean isSatisfied(MetaDataNode patternNode, MetaDataNode modelNode); 
}