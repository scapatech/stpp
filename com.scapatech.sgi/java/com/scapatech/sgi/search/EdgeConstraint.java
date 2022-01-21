package com.scapatech.sgi.search;

import com.scapatech.sgi.graph.*;


/**
 * <code>EdgeConstraint</code> is an interface that has to be implemented by
 * classes that define constraints that have to be satisfied by a pair of
 * <code>MetaDataEdge</code>s when searching for subgraph isomorphisms. Classes
 * implementing this interface can be added to <code>Constraints</code> which
 * provides the appropriate interface for <code>Matcher</code> to verify that
 * all constraints collected in <code>Constraints</code> are satisfied.
 *
 * @see com.scapatech.sgi.search.Constraints
 * @see com.scapatech.sgi.search.NodeConstraint
 * @see com.scapatech.sgi.graph.MetaDataEdge
 * @see com.scapatech.sgi.matcher.Matcher
 */
public interface EdgeConstraint {
   
   /**
    * An implementation of this method should return true if the given pair of
    * <code>MetaDataEdge</code>s satisfies the constraint represented by the 
    * class implementing this interface.
    */
   public boolean isSatisfied(MetaDataEdge patternEdge, MetaDataEdge modelEdge);
}
