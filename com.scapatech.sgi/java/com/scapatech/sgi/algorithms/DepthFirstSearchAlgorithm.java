package com.scapatech.sgi.algorithms;


//import org.w3c.dom.*;
import java.util.ArrayList;
import java.util.List;

import com.scapatech.sgi.SGIAlgorithm;
import com.scapatech.sgi.SGIAlgorithmInterruptException;
import com.scapatech.sgi.graph.MetaDataEdge;



/**
 * The basis of <code>DepthFirstSearchAlgorithm</code>'s search procedure
 * is the matching of pairs of edges. During search the algorithm retrieves
 * a graph's edges and compares them. In order for a pair of edges to match, 
 * the properties of the two nodes and their connection have to be equivalent.
 * For each pair of edges there exist two ways of matching them: matching
 * the first node in the first edge against the first node in the second edge
 * and (obviously the two second nodes build the other pair to be matched). 
 * The other possibility is to match the nodes across: first node to second 
 * node and second node to first node.
 * <br> <image src="doc-files/edges.gif"> <br>
 * Depending on the properties of the nodes and edges both of these might 
 * represent a valid match of the pair of edges and would therefore represent
 * two <b>isomorphisms</b> (at the level of a single edge) of what we call the
 * pattern edge. For each pair of edges that the algorithm tries to match 
 * these two possible matchings will be tested and if successful will be 
 * pursued as unique searches by the algorithm. The actual matching methods
 * are provided by an instance of <code>Matcher</code>.
 * <br>
 * Although a pattern graph might consist of a single egde it will usually contain
 * multiple edges that have to matched against edges in model graph in order
 * to find an isomorphism of the pattern graph. Thus we actually have to match
 * lists of egdes. In order to carry out an exhaustive search of isomorphisms
 * all possible combinations of two sets of edges have to be tested. Both
 * <code>BreadthFirstSearchAlgorithm</code> and <code>DepthFirstSearchAlgorithm</code>
 * will do this. They differ in the way they select the next edge of the
 * pattern graph to be matched. Presented with a list of pattern graph edges
 * all of which are at the same layer in pattern graph depth-first search will
 * proceed to match edges adjacent to a matched edge and in the next layer
 * before it continues to match edges in the same layer.
 * <br> <br>
 * Search for isomorphisms starts with picking a node in pattern graph.
 * In theory this could be any node. In this implementation the algorithm will
 * use the center node of the pattern graph. In the next step all edges 
 * adjacent to the picked node are determined. These will be the first set of 
 * edges in the pattern graph that will be matched against edges in model
 * graph. Search is started by calling the <code>match</code> method.
 * <BR>
 * Search stops if either the time or result bound has been met or all 
 * possible matching combinations have been tested.
 * <BR>
 * <BR>
 * This algorithm can be used instead of DAGDepthFirstSearchAlgorithm if both
 * pattern and model graphs are known to be trees. In this case 
 * DepthFirstSearchAlgorithm will show a better performance than 
 * DAGDepthFirstSearchAlgorithm.
 * 
 * @see com.scapatech.sgi.matcher.Matcher
 * @see com.scapatech.sgi.algorithms.BreadthFirstSearchAlgorithm
 * @see com.scapatech.sgi.algorithms.DAGDepthFirstSearchAlgorithm
 */
class DepthFirstSearchAlgorithm extends SGIAlgorithm {
   
   /**
    * Tests all possible combinations of elements in pc and mc for a match.
    * Continues to extend matched edges in a depth-first fashion until all 
    * edges in pattern graph have been matched. 
    * The first element (a list) in pc represents the edges that are to be 
    * matched next.
    * For each call to match if pc[0] is not empty and mc[0] has at least as many
    * elements as pc[0] the first element in pc[0] is picked and then compared to 
    * each element in mc[0] reversed and unreversed. If a matching combination is 
    * found this match is stored and match is called with the remaining elements
    * in pc and mc.
    * <br>
    * If pc[0] is empty and there are still egdes in pattern graph that have to
    * be matched, already matched edges have to be tested for adjacent edges that
    * can be matched next. 
    * The following figure illustrates the search process:
    * <br>
    * <image src="doc-files/df.gif">
    * <br>
    * We will assume that the white node in pattern graph has been picked as a
    * start node. In step 1 of the search
    * its only adjacent edge is determined. At this point the model edge this
    * pattern edge can be matched against includes all edges in model graph. pc[0]'s 
    * only element is the edge connecting the white and green node and mc[0] contains
    * all edges in model graph.
    * There are in fact 3 matching edges. In this example we will follow up search for 
    * the first matching edge. The algorithm however will explore each of these 
    * possibilities.
    * <br>
    * In step 2 the first edge in pattern graph has been matched against the first
    * possible match in model graph and search continues with the remaining edges. 
    * At this point pc[0] is actually empty, but there are still three edges unmatched
    * in pattern graph. The next list of edges to be matched is determined by searching
    * all unmatched edges adjacent to all edges that have been matched in the layer of the 
    * graph currently searched (here these are edges connecting the green node with all
    * red nodes in pattern graph). Based on the mapping
    * of nodes between the matched edges we can also determine which edges have to be
    * considered for matching in model graph. There are also two. These pairs of edges 
    * build the next list of edges to be matched. They are added to the beginning of
    * pc and mc respectively and match is called again. There are four possible 
    * ways of matching these two pairs of edges, however only one valid. Depth-first
    * proceed to match edges in the next layer as soon as one match for an edge
    * in pc[0] has been found,
    * which happens in step 3. In the last layer only one edge remains to be matched,
    * the one that was not yet matched in layer two. If
    * a match for this edge has been found a valid isomorphism for pattern graph in
    * model graph has been determined amd will be stored.
    * <br>
    * At this point the algorithm backtracks to search for alternative solutions for
    * matching particular edges in the pattern graph. There is (strictly speaking)
    * no actual backtracking, but as one sequence of calls to match finishes either
    * by storing a successful match or abandoning an unsuccessful search path, previous
    * calls of match that have been queued will now be executed.
    */
   public void match(List pc, List mc, boolean newDepth, 
                        int prevDepth, SearchMonitor monitor) 
                           throws SGIAlgorithmInterruptException {
      int depth;
      MetaDataEdge current, modelElement;
      
      // stop if the search has been canceled
      if (isCanceled()) {
      	System.out.println("canceled");
         throw new SGIAlgorithmInterruptException("canceled");      	
      }
      
      
      // stop immadiately if the time bound has been reached
      if ( isOutOfTime() ) {
        throw new SGIAlgorithmInterruptException("time bound");
      }
      
      // increase the depth count for the current depth of the search, but
      // only if its has been indicated in this match call that we proceed
      // to the next depth
      if (newDepth) {
        depth = (new Integer(prevDepth)).intValue() + 1; 
      } else {
        depth = (new Integer(prevDepth)).intValue(); 
      }


      // pc and mc are lists of lists; matching always continues with the 
      // first element in the list, thus we have to retrieve the first list 
      // from pc and mc; if either is null we have an error condition and will 
      // not continue
      if ((pc.get(0) != null) && (mc.get(0) != null)) {
        
         // IF the list of pattern elements to be matched is larger than
         // the list of model elements available for matching we have to
         // abandon this search path
         if (((List)pc.get(0)).size() > ((List)mc.get(0)).size()) {
            // abandon this search path because there are not enough elements
            // in mc to match all elements in pc; store the abandoned search path
            //////// NOT stored for efficiency reasons
            //storeIncompleteMatch(monitor.getMatch());
            monitor= null;
            
         // IF the next list of pattern elements is empty and all pattern elements
         // have been matched we have found a valid isomorphism and have to store 
         // it; this search path ends here
         } else if ((((List)pc.get(0)).size() == 0) && monitor.isCompleteMatch()) {
            storeMatch(new PatternMatch(monitor.getMatch(), monitor.getNodeMatch()) ); // store match
            monitor = null;
            
            // if the last isomorphism identified brings the total of 
            // found isomorphisms up to the result bound we stop search
            if (hasFoundResults()) {
              throw new SGIAlgorithmInterruptException("result bound");   
            }
            
         // IF the next list of pattern elements is empty and there are still pattern
         // elements to be matched we have to continue matching elements that were not 
         // matched in previous levels of the search; 
         // in depth-first search if the next list of pattern elements is empty that
         // means we have tried to extend a node which is a leaf node in pattern graph,
         // thus we have to go back to previous levels of the search to continue to 
         // match previously unmatched elements; in terms of this implementation this
         // means we have to retrive list from pc until we find a non-empty list which
         // will contain the next element to matched and folowed up/extend
         } else if ((((List)pc.get(0)).size() == 0) && monitor.hasMoreOpenElements()) {
            int j = 0;
            List nl;
            boolean more = true;
            while (more) {
               nl = (List)pc.get(0);
               if (nl.size() == 0) { // nothing to match here, so remove it
                 pc.remove(0);
                 mc.remove(0);
                 j++; // keep a count of the search tree levels we are backtracking over
               } else {
                 break;
               }
               if (pc.size() == 1) { // found something to match stop and continue search
                 more = false;   
               }
            
            }
            // strictly speaking we are in a new depth of the search tree, but up not down
            match(pc, mc, false, depth - j, monitor);
         
         // IF none of the above is true we continue with matching the next pattern
         // element in the first list retrieved from pc (since this is depth first
         // search we try to extend the path if an element has been matched)
         } else {
           current = (MetaDataEdge)((List)pc.get(0)).get(0);
           boolean validMatch;
           int swapped = 0;
           PathMatch matchedPath;
           SearchMonitor monitorCopy;
        
           // in order to explore all possible search path we have to try matching 
           // all possible model elements against the current pattern element to be 
           // matched; furthermore since we are matching edges we have to test both
           // ways of matching these edges 
           for (int i = 0; i < ((List)mc.get(0)).size(); i++) {
             modelElement = (MetaDataEdge)((List)mc.get(0)).get(i);  

             //////////////////////////////// match edges NOT across
             // we have a valid match if both edges match and the node mappings are
             // consistent with the node mappings established during the previous 
             // stages of this search path
             validMatch = (   getMatcher().isEdgeMatch(current, modelElement, false, getPatternGraph(), getModelGraph()) 
                           && monitor.isConsistentNodeMatch(current, modelElement, false) ); 
                          
             // IF the match is valid we record it in the search monitor, get edges
             // adjacent to the matched edges (next layer of the search tree) and
             // try to match those next (add them to the beginning of pc); all 
             // remaining elements in pc(0) will be matched later
             if (validMatch) {
               matchedPath = new PathMatch(current, modelElement, false, true);
               monitorCopy = (SearchMonitor)monitor.clone();
               monitorCopy.addPathMatch(depth, matchedPath);
            
               ///////////DEPTH FIRST 
               ArrayList ml1 = new ArrayList();
               ArrayList ml2 = new ArrayList();
               ml1.add(ml2);
               ml2.add(matchedPath);
               
               List nextPatternLayer = getNextPatternLayer(ml1, monitorCopy);
               List nextModelLayer = new ArrayList();
               if (nextPatternLayer.size() > 0) {
                 nextModelLayer = getNextModelLayer(ml1, monitorCopy);
               }
            
               List pc_all = new ArrayList();
               List mc_all = new ArrayList();
            
               pc_all.add(nextPatternLayer);
               mc_all.add(nextModelLayer);
            
               List pc_rest = new ArrayList();
               if (pc.size() > 0) {
                 pc_rest.addAll( ((List)pc.get(0)).subList(1, ((List)pc.get(0)).size()) );
               }
               pc_all.add(pc_rest);
               pc_all.addAll( pc.subList(1, pc.size()) );
            
             
               List mc_rest = new ArrayList();
               if (mc.size() > 0) {
                 mc_rest.addAll(((List)mc.get(0)).subList(0, i));
                 mc_rest.addAll(((List)mc.get(0)).subList(i+1, ((List)mc.get(0)).size()));
               }
               mc_all.add(mc_rest);
               mc_all.addAll( mc.subList(1, mc.size()) );
             
             
               match(pc_all, mc_all, true, depth, monitorCopy);
             }


             //////////////////////////////// match edges ACROSS
             // we have a valid match if both edges match and the node mappings are
             // consistent with the node mappings established during the previous 
             // stages of this search path
             validMatch = (   getMatcher().isEdgeMatch(current, modelElement, true, getPatternGraph(), getModelGraph()) 
                           && monitor.isConsistentNodeMatch(current, modelElement, true) ); 
      
             // IF the match is valid we record it in the search monitor, get edges
             // adjacent to the matched edges (next layer of the search tree) and
             // try to match those next (add them to the beginning of pc); all 
             // remaining elements in pc(0) will be matched later
             if (validMatch) {
               matchedPath = new PathMatch(current, modelElement, true, true);
               monitorCopy = (SearchMonitor)monitor.clone();
               monitorCopy.addPathMatch(depth, matchedPath);
      
               ///////////DEPTH FIRST 
               ArrayList ml3 = new ArrayList();
               ArrayList ml4 = new ArrayList();
               ml3.add(ml4);
               ml4.add(matchedPath);
            
               List nextPatternLayer = getNextPatternLayer(ml3, monitorCopy);
               List nextModelLayer = new ArrayList();
               if (nextPatternLayer.size() > 0) {
                 nextModelLayer = getNextModelLayer(ml3, monitorCopy);
               }
            
            
            
               List pc_all = new ArrayList();
               List mc_all = new ArrayList();
            
               pc_all.add(nextPatternLayer);
               mc_all.add(nextModelLayer);
            
               List pc_rest = new ArrayList();
               if (pc.size() > 0) {
                 pc_rest.addAll( ((List)pc.get(0)).subList(1, ((List)pc.get(0)).size()) );
               }
               pc_all.add(pc_rest);
               pc_all.addAll( pc.subList(1, pc.size()) );
            
             
               List mc_rest = new ArrayList();
               if (mc.size() > 0) {
                 mc_rest.addAll(((List)mc.get(0)).subList(0, i));
                 mc_rest.addAll(((List)mc.get(0)).subList(i+1, ((List)mc.get(0)).size()));
               }
               mc_all.add(mc_rest);
               mc_all.addAll( mc.subList(1, mc.size()) );
 
               match(pc_all, mc_all, true, depth, monitorCopy);
             } 
           }
         }
      }
      monitor = null;
   }
   
   
   /**
    * Sends a message to the applications message window.
    *
    * @param aMessage an Object that can be cast to a String representing the 
    *        message to be printed
    */
   protected void sendMessage(Object aMessage) {
      //if ((aMessage != null) && (aMessage instanceof String)) {
      //  AppAdmin adm = AppAdmin.getHandle();
      //  adm.getCurrentSessionPane().getMessageWindow().processObject(aMessage);
      //}
   }
}