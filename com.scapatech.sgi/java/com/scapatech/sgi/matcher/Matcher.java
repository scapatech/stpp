package com.scapatech.sgi.matcher;


//import org.w3c.dom.*;
import java.util.List;

import com.scapatech.sgi.graph.MetaDataEdge;
import com.scapatech.sgi.graph.MetaDataNode;
import com.scapatech.sgi.graph.MetaDataProperty;
import com.scapatech.sgi.graph.SGIGraph;
import com.scapatech.sgi.search.Constraints;


/**
 * <code>Matcher</code> provides a customised matching process for
 * matching graph nodes and edges. A matcher instance can be configured 
 * such that only certain properties of edges/nodes to be matched will
 * be considered. Initial configuration of the <code>Matcher</code>
 * is provided through the constructor's argument - a 
 * <code>MatchConfigDataModel</code>. Changing the settings of this model
 * results in a changed matching process.
 * <BR>
 * The main methods are <code>isEdgeMatch</code> and 
 * <code>isNodeMatch</code>.
 * <BR>
 * If a search algorithm is started an instance of <code>Matcher</code>
 * has to be provided as one of the arguments.
 * <BR>
 * Client programmers may extend this class in order to provide a 
 * customised matching process.
 *
 * @see com.scapatech.sgi.matcher.MatcherConfigDataModel
 * @see com.scapatech.sgi.SGIAlgorithm
 */
public class Matcher {
   private String indexAttr, node1Attr, node2Attr,
                  propertyTag, edgeTag, nodeTag,
                  typeAttr;
   private boolean includeDirection;
   private List includedNodeProperties,
                includedEdgeProperties;
   private MatcherConfigDataModel config;
   private Constraints constraintSet;
    
   /**
    * Creates an instance of <code>Matcher</code> with the settings
    * provided by the <code>MatcherConfigDataModel</code>.
    *
    * @param configDataModel the data model that provides the setting
    *        for this Matcher
    */
   public Matcher(MatcherConfigDataModel configDataModel) {
      this(configDataModel, null);
   }
   
   
   /**
    * Creates an instance of <code>Matcher</code> with the settings
    * provided by the <code>MatcherConfigDataModel</code> and the additional
    * constraints provided through an instance of <code>Constraints</code>.
    *
    * @param configDataModel the data model that provides the setting
    *        for this Matcher
    * @param constraints a set of constraints edge and node matches have to
    *        satisfy
    */
   public Matcher(MatcherConfigDataModel configDataModel, Constraints constraints) {
      config = configDataModel;
      
      if (constraints == null) {
         constraintSet = new Constraints();
      } else {
         constraintSet = constraints;
      }
      
      init();
   }
   
   
   /**
    * Sets the node properties that will be considered for node matching.
    *
    * @param properties a list of Strings corresponding to values of the type
    *        attribute of property elements for a node element's label
    * @exception com.scapatech.sgi.matcher.InvalidPropertyClassException
    *            if properties is null or properties contains elements that are
    *            not of type String
    */
   private void setNodeLabelMatching(List properties) 
                         throws InvalidPropertyClassException {
      for (int i = 0; i < properties.size(); i++) {
        if ((properties.get(i) == null) || !(properties.get(i) instanceof String)) {
          throw new InvalidPropertyClassException("The property list can only contain Strings"); 
        }
      }
      includedNodeProperties = properties;
   }
   
   
   /**
    * Sets the edge properties that will be considered for edge matching.
    *
    * @param properties a list of Strings corresponding to values of the type
    *        attribute of property elements for an edge element's label
    * @exception com.scapatech.sgi.matcher.InvalidPropertyClassException
    *            if properties is null or properties contains elements that are
    *            not of type String
    */
   private void setEdgeLabelMatching(List properties) 
                         throws InvalidPropertyClassException {
      for (int i = 0; i < properties.size(); i++) {
        if ((properties.get(i) == null) || !(properties.get(i) instanceof String)) {
          throw new InvalidPropertyClassException("The property list can only contain Strings"); 
        }
      }
      includedEdgeProperties = properties;
   }
   
   
   /**
    * Sets the matching behaviour for matching the direction of egdes.
    *
    * @param include true if the direction of edge should be considered during
    *        graph matching, false otherwise
    */
   private void setIncludeDirection(boolean include) {
      includeDirection = include;
   }
   
   
   /**
    * Initialises the settings of this <code>Matcher</code>.
    */
   private void init() {
      //stringInit();
      try {
          setEdgeLabelMatching(config.getIncludedEdgeProperties());
          setNodeLabelMatching(config.getIncludedNodeProperties());
          if (config.getDirection() != null) {
             setIncludeDirection(config.getDirection().isIncluded());
          } else {
             setIncludeDirection(false); 
          }
      } catch(InvalidPropertyClassException ex) {
          //System.out.println("Invalid property list in Matcher");
      }
   }
   
   
   /**
    * Initialises String fields.
    *
   private void stringInit() {
      indexAttr = "index";
      node1Attr = "node1";
      node2Attr = "node2";
      propertyTag = "property";
      typeAttr = "type";
      edgeTag = "edge";
      nodeTag = "node";
   }*/
   

   /**
    * Tests if the provided pattern and model nodes match.
    *
    * @param pat the pattern node
    * @param mod the model node 
    * @param pattern an SGIGraph object representing the pattern graph
    * @param model an SGIGraph object representing the model graph
    * @return true if the pattern and model edges match, false otherwise
    */   
   public boolean isNodeMatch(MetaDataNode pat, MetaDataNode mod,
                              SGIGraph pattern, SGIGraph model) {
      boolean match = true;
      
      // all node constraints must be satisfied
      if (!satisfiesConstraints(pat, mod)) {
         match = false;
         return match;
      }
      
      //System.out.println("Match "+haveMatchingNodeLabels(pat, mod, pattern, model)+" : "+pat+" / "+mod);
      
      // compare node labels
      if (includedNodeProperties != null) {
         if (!haveMatchingNodeLabels(pat, mod, pattern, model)) {
           match = false;
           return match;
         }
      }
      
      
      
      return match;
   }
   
   
   
   /**
    * Tests if the provided pattern and model edge match.
    *
    * @param pat the pattern edge
    * @param mod the model edge
    * @param crossMatch true if the first node in pattern should be matched 
    *        with the second node in model, false otherwise
    * @param pattern an SGIGraph object representing the pattern graph
    * @param model an SGIGraph object representing the model graph
    * @return true if the pattern and model edges match, false otherwise
    */
   public boolean isEdgeMatch(MetaDataEdge pat, MetaDataEdge mod, boolean crossMatch,
                              SGIGraph pattern, SGIGraph model) {
      boolean match = true;
          
      // match nodes and then edge
      // if the first node referenced in model edge has a lower degree
      // than the first node in pattern edge the edges do not match;
      // we make the assumption that the second referenced node represents
      // a current end node of the searched graph, thus it could be a leaf 
      // node; therefore only the degree of the first nodes have to be 
      // matched
      /*
      if (!isMatchingDegree(pat, mod, crossMatch, pattern, model)) {
         match = false;
         return match;
      }
      */
      // all constraints must be satisfied
      if (!satisfiesConstraints(pat, mod, crossMatch, pattern, model)) {
      //if (!satisfiesConstraints(pat, mod, crossMatch)) {
         match = false;
         return match;
      }
      
      
      // edges must have the same direction
      if (includeDirection) {
         if (!isMatchingDirection(pat, mod, crossMatch, pattern, model)) {
           match = false;
           return match; 
         }
      }
      
      // compare edge labels
      if (includedEdgeProperties != null) {
         if (!isMatchingEdgeLabel(pat, mod, pattern, model)) {
           match = false;
           return match;
         }
      }
      
      
      // compare pair of nodes (remember to match across if necessary)
      MetaDataNode p1, p2, m1, m2;
      p1 = pattern.getNode( pat.getNode1() );
      p2 = pattern.getNode( pat.getNode2() );
      
      if (crossMatch) {
         m1 = model.getNode( mod.getNode2() );
         m2 = model.getNode( mod.getNode1() );
         //System.out.println("A: m1 = "+mod.getNode2()+" m2 = "+mod.getNode1());
      } else {
         m1 = model.getNode( mod.getNode1() );
         m2 = model.getNode( mod.getNode2() );
         //System.out.println("B: m1 = "+mod.getNode1()+" m2 = "+mod.getNode2());
      }
      
      if (!isNodeMatch(p1, m1, pattern, model)) {
         match = false;
         //System.out.println("Match crossMatch("+crossMatch+") "+match+" : "+pat+" / "+mod);
         return match;
      } else {
         if (!isNodeMatch(p2, m2, pattern, model)) {
            match = false;
            //System.out.println("Match crossMatch("+crossMatch+") "+match+" : "+pat+" / "+mod);
            return match;
         }
      }
      
      /*
      if (includedNodeProperties != null) {
         if (!haveMatchingNodeLabels(pat, mod, crossMatch, pattern, model)) {
           match = false;
           return match;
         }
      }*/


      //System.out.println("Match crossMatch("+crossMatch+") "+match+" : "+pat+" / "+mod);


      return match;
   }
   
   
   /**
    * Tests if a given model node has the same or larger number of
    * adjacent egdes as a given pattern node.
    *
    * @param pat the pattern node 
    * @param mod the model node 
    * @param crossMatch true if the first node in pattern should be matched 
    *        with the second node in model, false otherwise
    * @param pattern an SGIGraph object representing the pattern graph
    * @param model an SGIGraph object representing the model graph
    * @return true if the model node has an equal or larger number of
    *         adjacent edges than the pattern node, false otherwise
    */
   private boolean isMatchingDegree(MetaDataNode pat, MetaDataNode mod, boolean crossMatch,
                                    SGIGraph pattern, SGIGraph model) {
      String pn1 = pat.getIndex(),
             mn1 = mod.getIndex();
             
      if (pattern.getDegree(pn1) > model.getDegree(mn1)) {
         return false;
      } else {
         return true; 
      }
   }
   
   
   /**
    * Tests whether two edges have the same direction.
    *
    * @param pat the pattern edge 
    * @param mod the model edge 
    * @param crossMatch true if the first node in pattern should be matched 
    *        with the second node in model, false otherwise
    * @param pattern an SGIGraph object representing the pattern graph
    * @param model an SGIGraph object representing the model graph
    * @return true if the pattern and model edges have the same 
    *         direction, false otherwise
    */
   private boolean isMatchingDirection(MetaDataEdge pat, MetaDataEdge mod, boolean crossMatch,
                                       SGIGraph pattern, SGIGraph model) {
      String pi = pat.getIndex(),
             mi = mod.getIndex();
      
      if (crossMatch) {
         if (!pattern.getEdgeDirection(pi).equals( model.getReverseEdgeDirection(mi) )) {
            return false;
         } else {
            return true;   
         }
      } else {
         if (!pattern.getEdgeDirection(pi).equals( model.getEdgeDirection(mi) )) {
            return false;
         } else {
            return true;
         }
      }
   }
   
   
   /**
    * Tests whether the nodes incident with two given edges have matching  
    * labels. The first/second node referenced in the pattern edge will be 
    * matched against the first/second node referenced in the model edge.
    *
    * @param pat the pattern edge 
    * @param mod the model edge 
    * @param crossMatch true if the first node in pattern should be matched 
    *        with the second node in model, false otherwise
    * @param pattern an SGIGraph object representing the pattern graph
    * @param model an SGIGraph object representing the model graph
    * @return true if the nodes incident with the pattern and model edges 
    *         match, false otherwise
    */
   private boolean haveMatchingNodeLabels(MetaDataEdge pat, MetaDataEdge mod, boolean crossMatch,
                                          SGIGraph pattern, SGIGraph model) {
      String pi = pat.getIndex(),
             mi = mod.getIndex(),
             pn1 = pat.getNode1(),
             pn2 = pat.getNode2(),
             mn1,
             mn2;
      
      List pattNode1Props, pattNode2Props,
           modNode1Props, modNode2Props;


      if (crossMatch) {       
         mn1 = mod.getNode2();
         mn2 = mod.getNode1();
      } else {
         mn1 = mod.getNode1();
         mn2 = mod.getNode2();
      }   
      
      //System.out.println(""+crossMatch+" Edges "+pi+"/"+mi+", nodes "+pn1+"/"+mn1+" and "+pn2+"/"+mn2);
      
      if (includedNodeProperties.size() == 0) { 
         return true; 
      } else {
         pattNode1Props = pattern.getNode(pn1).getProperties();
         pattNode2Props = pattern.getNode(pn2).getProperties();
         modNode1Props = model.getNode(mn1).getProperties();
         modNode2Props = model.getNode(mn2).getProperties();
         
         
         String testProp = null;
         MetaDataProperty testNodePat, testNodeMod;
         for (int i = 0; i < includedNodeProperties.size(); i++) {
            // get the next property to be tested (this is the value of the type
            // attribute in a property Element)
            testProp = (String)includedNodeProperties.get(i); 
            // search the property Elements until one is found whose 
            // type attribute value matches the current testProp string
            // if none is found matching will fail
            ////////////// FIRST PAIR OF NODES
            testNodePat = null;
            testNodeMod = null;
            for (int ii = 0; ii < pattNode1Props.size(); ii++) {
               if ( ((MetaDataProperty)pattNode1Props.get(ii)).getPropertyType().equals(testProp)) {
                 testNodePat = (MetaDataProperty)pattNode1Props.get(ii);
                 break;
               }
            }
            for (int ii = 0; ii < modNode1Props.size(); ii++) {
               if (((MetaDataProperty)modNode1Props.get(ii)).getPropertyType().equals(testProp)) {
                 testNodeMod = (MetaDataProperty)modNode1Props.get(ii);
                 break;
               }
            }
            
            if (testNodePat == null) {
               // if a property is not available in pattern graph ignore 
               // it and continue
            } else if (testNodeMod == null) {
               return false;   
            } else {
               String patVal = testNodePat.getPropertyValue();
               String modVal = testNodeMod.getPropertyValue();
       
               if (!patVal.equals(modVal)) {
                 return false;      
               }
            }
            
            ////////////// SECOND PAIR OF NODES
            testNodePat = null;
            testNodeMod = null;
            for (int ii = 0; ii < pattNode2Props.size(); ii++) {
               if (((MetaDataProperty)pattNode2Props.get(ii)).getPropertyType().equals(testProp)) {
                 testNodePat = (MetaDataProperty)pattNode2Props.get(ii);
                 break;
               }
            }
            for (int ii = 0; ii < modNode2Props.size(); ii++) {
               if (((MetaDataProperty)modNode2Props.get(ii)).getPropertyType().equals(testProp)) {
                 testNodeMod = (MetaDataProperty)modNode2Props.get(ii);
                 break;
               }
            }
            
            if (testNodePat == null) {
               // if a property is not available in pattern graph ignore 
               // it and continue
            } else if (testNodeMod == null) {
               return false;   
            } else {
               String patVal = testNodePat.getPropertyValue();
               String modVal = testNodeMod.getPropertyValue();
               
               if (!patVal.equals(modVal)) {
                 return false;      
               }
            }
         }
         
         return true;
      }
   }

   
   
   /**
    * Tests whether the nodes incident with two given edges have matching  
    * labels. The first/second node referenced in the pattern edge will be 
    * matched against the first/second node referenced in the model edge.
    *
    * @param pat the pattern edge 
    * @param mod the model edge 
    * @param crossMatch true if the first node in pattern should be matched 
    *        with the second node in model, false otherwise
    * @param pattern an SGIGraph object representing the pattern graph
    * @param model an SGIGraph object representing the model graph
    * @return true if the nodes incident with the pattern and model edges 
    *         match, false otherwise
    */
   private boolean haveMatchingNodeLabels(MetaDataNode pat, MetaDataNode mod,
                                          SGIGraph pattern, SGIGraph model) {
      List pattNodeProps, modNodeProps;

      if (includedNodeProperties.size() == 0) { 
         return true; 
      } else {
         pattNodeProps = pat.getProperties();
         modNodeProps = mod.getProperties();
         
         String testProp = null;
         MetaDataProperty testNodePat, testNodeMod;
         for (int i = 0; i < includedNodeProperties.size(); i++) {
            // get the next property to be tested (this is the value of the type
            // attribute in a property Element)
            testProp = (String)includedNodeProperties.get(i); 
            // search the property Elements until one is found whose 
            // type attribute value matches the current testProp string
            // if none is found matching will fail
            ////////////// FIRST PAIR OF NODES
            testNodePat = null;
            testNodeMod = null;
            for (int ii = 0; ii < pattNodeProps.size(); ii++) {
               if ( ((MetaDataProperty)pattNodeProps.get(ii)).getPropertyType().equals(testProp)) {
                 testNodePat = (MetaDataProperty)pattNodeProps.get(ii);
                 break;
               }
            }
            for (int ii = 0; ii < modNodeProps.size(); ii++) {
               if (((MetaDataProperty)modNodeProps.get(ii)).getPropertyType().equals(testProp)) {
                 testNodeMod = (MetaDataProperty)modNodeProps.get(ii);
                 break;
               }
            }
            
            if (testNodePat == null) {
               // if a property is not available in pattern graph ignore 
               // it and continue
            } else if (testNodeMod == null) {
               return false;   
            } else {
               String patVal = testNodePat.getPropertyValue();
               String modVal = testNodeMod.getPropertyValue();
       
               if (!patVal.equals(modVal)) {
                 return false;      
               }
            }
         }   
         
         return true;
      }
   }


   // since this is only called when edges are matched and part of edge 
   // matching is matching of nodes (isNodeMatch) it is guaranteed that 
   // node constraints wil be satisfied as well
   private boolean satisfiesConstraints(MetaDataEdge pat, MetaDataEdge mod, 
                                        boolean crossMatch,
                                        SGIGraph pattern, SGIGraph model) {     
     boolean satisfied = false;
     
     if (!crossMatch) {
        satisfied = satisfiesConstraints(pat, mod);
     } else {
        // some node swapping has to happen here; that way the fact that we have
        // cross matched the nodes of the two edges has not be passed on when
        // calling the satisfiesConstraints method
        MetaDataEdge swappedModelEdge;
        swappedModelEdge = model.getReversedEdge(mod);
        satisfied = satisfiesConstraints(pat, swappedModelEdge);
     }
     
     return satisfied;
   }
   
   /*
   // not really required, basically added for completion
   private boolean satisfiesConstraints(MetaDataNode pat, MetaDataNode mod, 
                                        boolean crossMatch,
                                        SGIGraph pattern, SGIGraph model) {     
      return satisfiesConstraints(pat, mod); 
   }*/

   
   
   private boolean satisfiesConstraints(MetaDataEdge pat, MetaDataEdge mod) {
      return constraintSet.satisfiesConstraints(pat, mod);
   }
   
   private boolean satisfiesConstraints(MetaDataNode pat, MetaDataNode mod) {
      return constraintSet.satisfiesConstraints(pat, mod);
   }
   /*
   private boolean satisfiesConstraints(Element pat, Element mod, boolean crossMatch,
                                        SGIGraph pattern, SGIGraph model) {
      boolean satisfied;
      
      if (pat.getTagName().equals("node") && mod.getTagName().equals("node")) {
         satisfied = constraintSet.satisfiesNodeConstraints(pat, mod);
      } else if (pat.getTagName().equals("edge") && mod.getTagName().equals("edge")) {
         Element modNode1, modNode2,
                 patNode1 = pattern.getNode(pat.getAttribute("node1")),
                 patNode2 = pattern.getNode(pat.getAttribute("node2"));
         if (crossMatch) {
            modNode1 = model.getNode(mod.getAttribute("node2"));
            modNode2 = model.getNode(mod.getAttribute("node1"));
         } else {
            modNode1 = model.getNode(mod.getAttribute("node1"));
            modNode2 = model.getNode(mod.getAttribute("node2"));
         }
         satisfied = (   constraintSet.satisfiesEdgeConstraints(pat, mod)
                      && constraintSet.satisfiesNodeConstraints(patNode1, modNode1)
                      && constraintSet.satisfiesNodeConstraints(patNode2, modNode2));
      } else {
         satisfied = false;
      }
      
      return satisfied;
   }
   */

   /**
    * Test whether two given edges have matching labels.
    *
    * @param pat the pattern edge 
    * @param mod the model edge 
    * @param pattern an SGIGraph object representing the pattern graph
    * @param model an SGIGraph object representing the model graph
    * @return true if the pattern and model edge labels match, false otherwise
    */
   private boolean isMatchingEdgeLabel(MetaDataEdge pat, MetaDataEdge mod, 
                                       SGIGraph pattern, SGIGraph model) {
      List patEdgeProps, modEdgeProps;
      
      if (includedEdgeProperties.size() == 0) { 
         return true; 
      } else {
         patEdgeProps = pat.getProperties();
         modEdgeProps = mod.getProperties();
         
         String testProp = null;
         MetaDataProperty testPat, testMod;
         for (int i = 0; i < includedEdgeProperties.size(); i++) {
            // get the next property to be tested (this is the value of the type
            // attribute in a property Element)
            testProp = (String)includedEdgeProperties.get(i); 
            // search the property Elements until one is found whose 
            // type attribute value matches the current testProp string
            // if none is found matching will fail
            testPat = null;
            testMod = null;
            for (int ii = 0; ii < patEdgeProps.size(); ii++) {
               if (((MetaDataProperty)patEdgeProps.get(ii)).getPropertyType().equals(testProp)) {
                 testPat = (MetaDataProperty)patEdgeProps.get(ii);
                 break;
               }
            }
            for (int ii = 0; ii < modEdgeProps.size(); ii++) {
               if (((MetaDataProperty)modEdgeProps.get(ii)).getPropertyType().equals(testProp)) {
                 testMod = (MetaDataProperty)modEdgeProps.get(ii);
                 break;
               }
            }
            
            if (testPat == null) {
               // if a property is not available in pattern graph ignore 
               // it and continue
            } else if (testMod == null) {
               return false;   
            } else {
               String patVal = testPat.getPropertyValue();
               String modVal = testMod.getPropertyValue();
               if (!patVal.equals(modVal)) {
                 return false;      
               }
            }
         }   
         
         return true;
      }
   }
}