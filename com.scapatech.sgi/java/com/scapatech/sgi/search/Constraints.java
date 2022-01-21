package com.scapatech.sgi.search;

import java.util.List;
import java.util.ArrayList;

import com.scapatech.sgi.graph.*;


/**
 * <code>Constraints</code> stores and provides access to a collection of
 * constraints that might be applied to pairs of edges or nodes during the
 * search for subgraph isomorphisms. Properties of nodes and edges checked
 * by the <code>Matcher</code> are not to be confused with the constraints
 * the <code>Constraints</code> class represents. <code>Constraints</code>
 * allows to consider constraints during the matching process that are not
 * covered by the definition of subgraph isomorphism for labelled, directed 
 * graphs. <code>Constraints</code>
 * can be provided as an optional argument when creating an instance of
 * <code>Matcher</code>.
 * <BR>
 * We distinguish between two types of constraints: <code>NodeConstraint</code>s
 * and <code>EdgeConstraint</code>s. If a class implements these two interfaces 
 * it can be added to <code>Constraints</code>. Constraints are either applied
 * to a pair of <code>MetaDataNode</code> or <code>MetaDataEdge</code>
 * instances.
 *
 * @see com.scapatech.sgi.search.NodeConstraint
 * @see com.scapatech.sgi.search.EdgeConstraint
 * @see com.scapatech.sgi.graph.MetaDataNode
 * @see com.scapatech.sgi.graph.MetaDataEdge
 * @see com.scapatech.sgi.matcher.Matcher
 */
public class Constraints {
   private List nodeConstraints;
   private List edgeConstraints;
   
   
   /**
    * Creates an instance of <code>Constraints</code> with empty sets
    * of edge and node constraints.
    */
   public Constraints() {
      this.nodeConstraints = new ArrayList();
      this.edgeConstraints = new ArrayList();
   }
   
   
   /**
    * Adds a constraint to the set of node constraints. NOTE that there
    * is nothing to prevent adding duplicates of the same constraint. 
    *
    * @param constraint a node constraint; instance of a class implementing
    *        the <code>NodeConstraint</code> interface
    */
   public void addConstraint(NodeConstraint constraint) {
      storeConstraint(constraint);
   }
   
   
   /**
    * Adds a constraint to the set of edge constraints. NOTE that there
    * is nothing to prevent adding duplicates of the same constraint. 
    *
    * @param constraint a edge constraint; instance of a class implementing
    *        the <code>EdgeConstraint</code> interface
    */
   public void addConstraint(EdgeConstraint constraint) {
      storeConstraint(constraint);
   }
   
   
   /**
    * Adds a constraint to the set of node constraints. If any checking 
    * on the added constraint should be performed (such as checking for 
    * duplicated constraints) this should happen here.
    *
    * @param nodeConstraint a node constraint; instance of a class implementing
    *        the <code>NodeConstraint</code> interface
    */
   private void storeConstraint(NodeConstraint nodeConstraint) {
      nodeConstraints.add(nodeConstraint);
   }
   
   
   /**
    * Adds a constraint to the set of edge constraints. If any checking 
    * on the added constraint should be performed (such as checking for 
    * duplicated constraints) this should happen here.
    *
    * @param edgeConstraint a node constraint; instance of a class implementing
    *        the <code>EdgeConstraint</code> interface
    */
   private void storeConstraint(EdgeConstraint edgeConstraint) {
      edgeConstraints.add(edgeConstraint);
   }
   
   
   /**
    * Returns <code>true</code> if at least one of the constraint sets for
    * edges or nodes is non-empty.
    */
   public boolean hasConstraints() {
      boolean b;
      
      b = (hasNodeConstraints() || hasEdgeConstraints());
      
      return b;
   }
   
   
   /**
    * Returns <code>true</code> if the set of node constraints is non-empty.
    */
   public boolean hasNodeConstraints() {
      boolean b;
      
      if (nodeConstraints.size() > 0) {
         b = true; 
      } else {
         b = false; 
      }
      
      return b;
   }
   
   
   /**
    * Returns <code>true</code> if the set of edge constraints is non-empty.
    */
   public boolean hasEdgeConstraints() {
      boolean b;
      
      if (edgeConstraints.size() > 0) {
         b = true; 
      } else {
         b = false; 
      }
      
      return b;
   }
   
   
   /**
    * Returns <code>true</code> if the given pair of <code>MetaDataNode</code>s
    * satisfies all node constraints stored in this <code>Constraints</code>
    * instance. This method tests all node constraints by calling the 
    * <code>isSatisfied</code> method of each <code>NodeConstraint</code> instance.
    */
   public boolean satisfiesConstraints(MetaDataNode patternNode, MetaDataNode modelNode) {
      NodeConstraint constraint;
      for (int i = 0; i < nodeConstraints.size(); i++) {
         constraint = (NodeConstraint)nodeConstraints.get(i);
         if ( !constraint.isSatisfied(patternNode, modelNode) ) {
            return false;  
         }
      }
      
      return true;
   }
   
   
   /**
    * Returns <code>true</code> if the given pair of <code>MetaDataEdge</code>s
    * satisfies all edge constraints stored in this <code>Constraints</code>
    * instance. This method tests all edge constraints by calling the 
    * <code>isSatisfied</code> method of each <code>EdgeConstraint</code> instance.
    */
   public boolean satisfiesConstraints(MetaDataEdge patternEdge, MetaDataEdge modelEdge) {
      EdgeConstraint constraint;
      for (int i = 0; i < edgeConstraints.size(); i++) {
         constraint = (EdgeConstraint)edgeConstraints.get(i);
         if ( !constraint.isSatisfied(patternEdge, modelEdge) ) {
            return false;  
         }
      }
      
      return true;
   }
}