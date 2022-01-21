package com.scapatech.sgi.graph;


import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Set;
import java.util.Iterator;


/**
 * <code>SGIGraph</code> represents a graph in our implementation of the
 * subgraph isomorphism problem. Under subgraph isomorphism we distinguish 
 * between a pattern and a model graph each of will be represented by an
 * instance of <code>SGIGraph</code>. The pattern graph is the graph for 
 * which we are trying to find isomorphisms in the model graph.
 * <code>SGIGraph</code> provides a number of
 * methods that allow to retrieve properties of the represented graph
 * as well as elements (nodes, edges) of the graph. 
 * <BR>
 * A graph consists of a variable number of nodes and edges which are internally 
 * represented as instances of <code>MetaDataNode</code> and
 * <code>MetaDataEdge</code>.
 *
 * @see com.scapatech.sgi.graph.MetaDataNode
 * @see com.scapatech.sgi.graph.MetaDataEdge
 */
public class SGIGraph {
   private List metaData;
   // a number of Strings required to retrieve graph information
   private String //edgeTag = "edge",
                  //nodeTag = "node",
                  //indexAttr = "index",
                  //node1Attr = "node1",
                  //node2Attr = "node2",
                  //directionTag = "direction",  
                  //propertyTag = "property",
                  //typeAttr = "type",
                  backValue = "backward",
                  forValue = "forward",
                  noneValue = "none",
                  doubleValue = "double",
                  keyDivider = "-";
   private List edgeList, nodeList, 
                edgeIndexList, nodeIndexList;
   private HashMap edgeIndexMap, nodeIndexMap,
                   nodeDegreeMap, nodeAdjacencyMap,
                   edgeAdjacencyMap, nodeIncidenceMap;
                   
   private List edgePropertyList, nodePropertyList;
   private boolean directed;
   
   private String centerNode;
   private Integer graphHeight;
   private List spanningTree, coTree;
   private HashMap nodeDistanceMap;
   
   
   /**
    * Creates an instance of <code>SGIGraph</code>, based on the provided
    * <code>List</code> of <code>MetaDataNode</code> and
    * <code>MetaDataEdge</code> instances.
    *
    * @param metaData a <code>List</code> of <code>MetaDataNode</code> and
    *        <code>MetaDataEdge</code> instances
    * @see com.scapatech.sgi.graph.MetaDataNode
    * @see com.scapatech.sgi.graph.MetaDataEdge
    */
   public SGIGraph(List metaData) {
      this.metaData = metaData;
      init();
   }
      
   
   /** 
    * Initialises this instance of <code>SGIGraph</code>. It basically creates
    * an number of custom hashmaps and lists that store graph elements and 
    * allow an efficient retrieval of graph information.
    */
   private void init() {
      int nodeCount, edgeCount;
      MetaDataNode node;
      MetaDataEdge edge;
      MetaDataProperty prop;
      String n1, n2;
      List l1, l2;
      List nodeProps, edgeProps;

     
      // create simple Lists for the edges and nodes
      this.edgeList = new ArrayList();
      this.nodeList = new ArrayList();
      this.edgeIndexList = new ArrayList();
      this.nodeIndexList = new ArrayList();
      Object nextData;
      for (int i = 0; i < this.metaData.size(); i++) {
         nextData = metaData.get(i);
         
         if (nextData instanceof MetaDataNode) {
            nodeList.add(nextData);
            nodeIndexList.add( ((MetaDataNode)nextData).getIndex() );
         } else if (nextData instanceof MetaDataEdge) {
            edgeList.add(nextData);
            edgeIndexList.add( ((MetaDataEdge)nextData).getIndex() );
         }
      }
      
      nodeCount = nodeList.size();
      edgeCount = edgeList.size();
      
      
      // create node and edge HashMap that allows retrieval of 
      // nodes/edges by their index;
      // this is more efficient then scanning the list of edges or
      // nodes every time we need to retrieve an edge/node by its index,
      // especially since an item might be retrieved multiple times during 
      // graph matching
      this.nodeIndexMap = new HashMap();
      for (int i = 0; i < nodeCount; i++) {
         node = (MetaDataNode)nodeList.get(i); 
         nodeIndexMap.put(node.getIndex(), node);
      }
      
      this.edgeIndexMap = new HashMap();
      for (int i = 0; i < edgeCount; i++) {
         edge = (MetaDataEdge)edgeList.get(i);
         edgeIndexMap.put(edge.getIndex(), edge);
      }
      
      
      // create node adjacency map that allows to retrieve a list of nodes
      // adjacent to a given node; the key for such a list is a String 
      // representing a node/edge index; the value is a list of node/edge
      // index Strings
      this.nodeAdjacencyMap = new HashMap();
      for (int i = 0; i < edgeCount; i++) {
         edge = (MetaDataEdge)edgeList.get(i);
         n1 = edge.getNode1();
         n2 = edge.getNode2();
         l1 = (List)nodeAdjacencyMap.get(n1);
         l2 = (List)nodeAdjacencyMap.get(n2);
         if (l1 != null) { // nothing stored for this node yet
            l1.add(n2);  
         } else {
            l1 = new ArrayList();
            l1.add(n2);
            nodeAdjacencyMap.put(n1, l1);
         }
         
         if (l2 != null) {
            l2.add(n1);  
         } else {
            l2 = new ArrayList();
            l2.add(n1);
            nodeAdjacencyMap.put(n2, l2);
         }
      }
      
      
      // create HashMap that allows to retrieve the degree of a node
      // degree of a node can be determined through the length of the Lists
      // stored in nodeAdjacencyMap;
      this.nodeDegreeMap = new HashMap();
      Integer degree;
      String key;
      Set keys = nodeAdjacencyMap.keySet();
      Iterator it = keys.iterator();
      while(it.hasNext()) {
         key = (String)it.next();
         degree = new Integer( ((List)nodeAdjacencyMap.get(key)).size() ); 
         nodeDegreeMap.put(key, degree);
      }
      
      
      // create edge adjacency map that allows to retrieve a list of edges
      // adjacent to a given node, basically all edges that the node is part of
      this.edgeAdjacencyMap = new HashMap();
      for (int i = 0; i < edgeCount; i++) {
         edge = (MetaDataEdge)edgeList.get(i);
         n1 = edge.getNode1();
         n2 = edge.getNode2();
         l1 = (List)edgeAdjacencyMap.get(n1);
         l2 = (List)edgeAdjacencyMap.get(n2);
         if (l1 != null) {
            l1.add(edge);  
         } else {
            l1 = new ArrayList();
            l1.add(edge);
            edgeAdjacencyMap.put(n1, l1);
         }
         
         if (l2 != null) {
            l2.add(edge);  
         } else {
            l2 = new ArrayList();
            l2.add(edge);
            edgeAdjacencyMap.put(n2, l2);
         }
      }
      
      
      // create a map that will allow to retrieve all edges that join two
      // given nodes
      this.nodeIncidenceMap = new HashMap();
      for (int i = 0; i < edgeCount; i++) {
         edge = (MetaDataEdge)edgeList.get(i);
         n1 = edge.getNode1();
         n2 = edge.getNode2();
         // check if there is already an edge stored for these two nodes
         l1 = (List)nodeIncidenceMap.get(n1+keyDivider+n2);
         l2 = (List)nodeIncidenceMap.get(n2+keyDivider+n1);
         
         if (l1 != null) { // l2 must be null as well
            l1.add(edge);  
            l2.add(edge);
         } else {
            l1 = new ArrayList();
            l1.add(edge);
            l2 = new ArrayList();
            l2.add(edge);
            nodeIncidenceMap.put(n1+keyDivider+n2, l1);
            nodeIncidenceMap.put(n2+keyDivider+n1, l2);
         }
      }  
      
      
      // create lists with edge and node properties and set the directed field
      nodePropertyList = new ArrayList();
      for (int i = 0; i < nodeList.size(); i++) {
        nodeProps = ((MetaDataNode)nodeList.get(i)).getProperties();
        for (int ii = 0; ii < nodeProps.size(); ii++) {
           prop = (MetaDataProperty)nodeProps.get(ii);
           if (!nodePropertyList.contains( prop.getPropertyType() )) {
             nodePropertyList.add( prop.getPropertyType() ); 
           }
        }
      }
      
      edgePropertyList = new ArrayList();
      for (int i = 0; i < edgeList.size(); i++) {
        edgeProps = ((MetaDataEdge)edgeList.get(i)).getProperties();
        for (int ii = 0; ii < edgeProps.size(); ii++) {
           prop = (MetaDataProperty)edgeProps.get(ii);
           if (!edgePropertyList.contains( prop.getPropertyType() )) {
             edgePropertyList.add( prop.getPropertyType() ); 
           }
        }
      }
      
      
      // we assume that if one edge has a direction element all have, thus we 
      // just have to look for the first edge on edgeList and determine whether
      // it has a direction element
      if (edgeList.size() > 0) {
      	edge = (MetaDataEdge)edgeList.get(0);
      	directed = edge.isDirected();
      } else {
      	directed = false;	
      }
   }
   
   
   /**
    * Returns a <code>List</code> of all nodes in this graph. Each node
    * is represented by an instance of <code>MetaDataNode</code>.
    */
   public List getNodeList() {
      List nodes = this.nodeList;
      return nodes;
   }
   
   
   /**
    * Returns an int specifying the number of nodes contained in this graph.
    */
   public int getNodeCount() {
   	return this.nodeList.size();	
   }
   
   /**
    * Returns a <code>List</code> of the indices of all nodes in this graph. 
    */
   public List getNodeIndexList() {
      return this.nodeIndexList;
   }
   
   
   /**
    * Returns a <code>List</code> of all edges in this graph. Each edge
    * is represented by an instance of <code>MetaDataEdge</code>.
    */
   public List getEdgeList() {
      List edges = this.edgeList;
      return edges;
   }
   
   
   /**
    * Returns an int specifying the number of edges contained in this graph.
    */
   public int getEdgeCount() {
   	return this.edgeList.size();	
   }

   
   /**
    * Returns a <code>List</code> of the indices of all edges in this graph. 
    */
   public List getEdgeIndexList() {
      return this.edgeIndexList;
   }
   
   
   /**
    * Convenience method returning the first node in the list
    * of all nodes.
    */
   public MetaDataNode getFirstNode() {
      return (MetaDataNode)nodeList.get(0);
   }
   
   
   /**
    * Returns the node with the provided index or null if no such node exists
    * in this instance of <code>SGIGraph</code>
    * 
    * @param nodeIndex index of the node to be returned
    */
   public MetaDataNode getNode(String nodeIndex) {
      MetaDataNode node = (MetaDataNode)nodeIndexMap.get(nodeIndex);
      return node;
   }
    
    
   /**
    * Returns the edge with the provided index or null if no such edge exists
    * in this instance of <code>SGIGraph</code>
    * 
    * @param edgeIndex index of the edge to be returned
    */
   public MetaDataEdge getEdge(String edgeIndex) {
      MetaDataEdge edge = (MetaDataEdge)edgeIndexMap.get(edgeIndex);
      return edge;
   }
   
   
   /**
    * Returns a <code>List</code> of all nodes that are adjacent to (thus share
    * at least one edge with) the node identified by the given index. Each element
    * in the returned list is a String representing the index of an adjacent node.
    *
    * @param nodeIndex a node index
    */
   public List getAdjacentNodes(String nodeIndex) {
      List nodes = (List)nodeAdjacencyMap.get(nodeIndex);
      return nodes;
   }
   
   
   /**
    * Returns a <code>List</code> of all nodes that are adjacent to (thus share
    * at least one edge with) the node identified by nodeIndex excluding
    * the node with the index given in the second argument. Each element
    * in the returned list is a String representing the index of an adjacent node.
    *
    * @param nodeIndex a node index
    * @param excludedNode index of node not to be included in the returned list
    */
   public List getAdjacentNodes(String nodeIndex, String excludedNode) {
      List allNodes = (List)nodeAdjacencyMap.get(nodeIndex);
      List nodes = new ArrayList();
      
      String s;
      for (int i = 0; i < allNodes.size(); i++) {
         s = (String)allNodes.get(i);
         if (!s.equals(excludedNode)) {
           nodes.add(s);  
         }
      }  
      
      return nodes;
   }
   
   
   
   /**
    * Returns a <code>List</code> of all edges that are adjacent to (thus have as
    * one of their nodes) the node identified by the given index. Each element
    * in the returned list is an instance of <code>MetaDataEdge</code>.
    * NOTE that in the
    * current implementation the edges will be aligned such that all edges in the
    * returned list have the the given node as their first node.
    * 
    * @param nodeIndex a node index
    */
   public List getAdjacentEdges(String nodeIndex) {
      return getAdjacentEdges(nodeIndex, null, false);
   }
   

   /**
    * Returns a <code>List</code> of all edges that are adjacent to (thus have as
    * one of their nodes) the node identified by the given index excluding
    * the edge with the index given in the second argument. Each element
    * in the returned list is an instance of <code>MetaDataEdge</code>.
    * NOTE that in the
    * current implementation the edges will be aligned such that all edges in the
    * returned list have the the given node as their first node.
    *
    * @param nodeIndex a node index
    * @param excludedEdge index of edge not to be included in the returned list
    *        (can be null)
    */
   public List getAdjacentEdges(String nodeIndex, String excludedEdge) {
      return getAdjacentEdges(nodeIndex, excludedEdge, false);
   }
   
   
   /**
    * Returns a <code>List</code> of all edges that are adjacent to (thus have as
    * one of their nodes) the node identified by the given index excluding
    * the edge with the index given in the second argument. Each element
    * in the returned list is an instance of <code>MetaDataEdge</code>.
    * If noSwap is false
    * the edges will be aligned such that all edges in the
    * returned list have the the given node as their first node, if noSwap is true
    * edges will be returned unaligned.
    *
    * @param nodeIndex a node index
    * @param excludedEdge index of edge not to be included in the returned list
    *        (can be null)
    * @param noSwap false if edges should be returned aligned, true otherwise
    */
   public List getAdjacentEdges(String nodeIndex, String excludedEdge, boolean noSwap) {
      List allEdges = (List)edgeAdjacencyMap.get(nodeIndex);
      List edges = new ArrayList();
      MetaDataEdge edge;
      int edgeCount = allEdges.size();
      boolean excluded = false;
      
      for (int i = 0; i < edgeCount; i++) {
         //System.out.println("Got "+allEdges.toString());
         //e = (Element)((Element)allEdges.get(i)).cloneNode(true);
         edge = (MetaDataEdge)allEdges.get(i);
         
         if (excludedEdge == null) {
            excluded = false;  
         } else if (edge.getIndex().equals(excludedEdge)) {
            excluded = true;
         } else {
            excluded = false;  
         }
         
         if (!excluded) {
            if (edge.getNode1().equals(nodeIndex)) {
              edges.add(edge);  
            } else if (edge.getNode2().equals(nodeIndex)) {
              if (!noSwap) {
                swapNodeIndices(edge); 
              }
              edges.add(edge);
            }
         }
      }
      
      return edges;
   }
   
   
   /**
    * Returns a <code>List</code> of the two nodes that are incident with
    * the edge the given edgeIndex.
    *
    * @param edgeIndex index of the edge for which incident nodes should 
    *        be retrieved
    */
   public List getIncidentNodes(String edgeIndex) {
      List nodes = new ArrayList();
      MetaDataEdge edge = (MetaDataEdge)edgeIndexMap.get(edgeIndex);
      String node1 = edge.getNode1(),
             node2 = edge.getNode2();
      nodes.add(nodeIndexMap.get(node1));
      nodes.add(nodeIndexMap.get(node2)); 
      
      return nodes;
   }
   
   
   /**
    * Returns a <code>List</code> of all edges that join the two nodes
    * identified by their node indices. Each element
    * in the returned list is an instance of <code>MetaDataEdge</code>.
    *
    * @param nodeIndex1 index of first node
    * @param nodeIndex2 index of second node
    */
   public List getJoiningEdges(String nodeIndex1, String nodeIndex2) {
      List edges = new ArrayList(), l;
           
      l = (List)nodeIncidenceMap.get(nodeIndex1+keyDivider+nodeIndex2);
      
      if (l != null) {
        edges.addAll(l);
      } /*else {
        l = (List)nodeIncidenceMap.get(nodeIndex2+keyDivider+nodeIndex1);
        if (l != null) {
          edges.addAll(l);
        }
      }
      */
      return edges;
   }
   
   
   /**
    * Returns the number of edges adjacent to the given node, thus the number#
    * of edges the node with the given index is part of.
    *
    * @param nodeIndex index of the node for which the degree is returned
    */
   public int getDegree(String nodeIndex) {
   	  //System.out.println("for node "+nodeIndex);
      int degree = ((Integer)nodeDegreeMap.get(nodeIndex)).intValue();
      return degree;
   }
   
   
   /**
    * Returns the number of all edges that join the two nodes
    * identified by their node indices.
    *
    * @param nodeIndex1 index of first node
    * @param nodeIndex2 index of second node
    */
   public int getEdgeMultiplicity(String nodeIndex1, String nodeIndex2) {
      int edges = getJoiningEdges(nodeIndex1, nodeIndex2).size();
      return edges;
   }
   
   
   /**
    * Returns the value of the direction property
    * for the edge with edgeIndex or an empty String if this edge
    * does not have a direction value.
    *
    * @param edgeIndex index of the edge
    */
   public String getEdgeDirection(String edgeIndex) {
      MetaDataEdge edge = getEdge(edgeIndex);
      String dir = edge.getDirection();
      
      if (dir == null) {
         dir = "";
      }
            
      return dir;
   }

   
   /**
    * Returns the reversed value of the direction property
    * for the edge with edgeIndex or an empty String if this edge
    * does not have a direction value. Only values of type "forward"
    * and "backward" can actually be reversed.
    *
    * @param edgeIndex index of the edge
    */
   public String getReverseEdgeDirection(String edgeIndex) {
      String dir = "";
      
      MetaDataEdge edge = getEdge(edgeIndex);
      
           
      if (edge.getDirection() != null) {
         if (edge.getDirection().equals(forValue)) {
            return backValue; 
         } else if (edge.getDirection().equals(backValue)) {
            return forValue;
         } else {
            //return edge.getDirection();
            return dir;
         }
      } else {
         return dir; 
      }
   }

   
   /**
    * Swaps the values for node1 and node2 for this edge.
    * If necessary the direction element will be changed 
    * as well.
    *
    * @param edge the edge to be changed
    */
   private void swapNodeIndices(MetaDataEdge edge) {
      String node1 = new String( edge.getNode1() );
      String node2 = new String( edge.getNode2() );
      String direction;
       
      edge.setNode1(node2);
      edge.setNode2(node1);
      
      // must change direction as well
      direction = edge.getDirection();
      
      if (direction != null) {
         if (direction.equals(backValue)) {
           edge.setDirection(forValue);
         } else if (direction.equals(forValue)) {
           edge.setDirection(backValue);  
         }
      }
   }
   
   /**
    * Returns a clone of the <code>MetaDataEdge</code> instance provided as 
    * the method's argument with the nodes swapped. NOTE that this does not
    * change the edge with respect to the graph its part of. If necessary the
    * direction of this edge will be reversed as well in order to preserve 
    * the information carried by this edge.
    *
    * @param edge the edge to be cloned and reversed
    */
   public MetaDataEdge getReversedEdge(MetaDataEdge edge) {
      MetaDataEdge reversed = (MetaDataEdge)edge.clone();

      String node1 = new String( edge.getNode1() );
      String node2 = new String( edge.getNode2() );
      String direction;
       
      reversed.setNode1(node2);
      reversed.setNode2(node1);
      
      // must change direction as well
      direction = reversed.getDirection();
      
      if (direction != null) {
         if (direction.equals(backValue)) {
           reversed.setDirection(forValue);
         } else if (direction.equals(forValue)) {
           reversed.setDirection(backValue);  
         }
      }
      
      return reversed;
   }
   
   
   /**
    * Returns the height of this graph.
    */
   public int getHeight() {
      if (this.graphHeight != null) {
         return graphHeight.intValue(); 
      } else {
         getCenter();
         return graphHeight.intValue();
      }
   }
   
   
   /**
    * Returns the <code>MetaDataNode</code> representing 
    * the/a center node of this graph.
    */
   public MetaDataNode getCenter() {
      MetaDataNode center = null;
      if (centerNode != null) {
         center = getNode(centerNode); 
      } else {
         nodeDistanceMap = new HashMap(); 
         List l1 = getNodeList();
         List l2 = getNodeList();
         String n1, n2, key_n1_n2, key_n2_n1, key;
         Integer distance;
         
         for (int i = 0; i < l1.size(); i++) {
           n1 = ((MetaDataNode)l1.get(i)).getIndex();
           for (int ii = i; ii < l2.size(); ii++) {
             n2 = ((MetaDataNode)l2.get(ii)).getIndex();
             distance = getDistance(n1, n2);
             key_n1_n2 = ""+n1+keyDivider+n2;
             key_n2_n1 = ""+n2+keyDivider+n1;
             nodeDistanceMap.put(key_n1_n2, distance);
             nodeDistanceMap.put(key_n2_n1, distance);
           }
         }
         
         HashMap eccentricityMap = new HashMap();
         int eccentricity = 0;
         for (int j = 0; j < l1.size(); j++) {
           eccentricity = 0;
           n1 = ((MetaDataNode)l1.get(j)).getIndex();
           for (int jj = 0; jj < l2.size(); jj++) {
             n2 = ((MetaDataNode)l2.get(jj)).getIndex();
             key = ""+n1+keyDivider+n2;
             distance = (Integer)nodeDistanceMap.get(key);
             if (distance.intValue() > eccentricity) {
               eccentricity = distance.intValue();  
             }
           }
           
           eccentricityMap.put(n1, new Integer(eccentricity));
         }
         
         Iterator eccIterator = eccentricityMap.keySet().iterator();
         int height = edgeList.size();
         String currCenter = null;
         while (eccIterator.hasNext()) {
            key = (String)eccIterator.next();
            distance = (Integer)eccentricityMap.get(key);
            if (distance.intValue() < height) {
              height = distance.intValue();
              currCenter = key;
            }
         }
         
         this.centerNode = currCenter;
         this.graphHeight = new Integer(height);
         
         center = getNode(centerNode);
      }
      
      return center;
   }
   
   
   /**
    * Returns the distance/path length between the two nodes identified
    * by their indices.
    *
    * @param nodeIndex1 index of first node
    * @param nodeIndex2 index of second node
    */
   private Integer getDistance(String startNode, String endNode) {
      Integer distance = null;
      int dist = 0;
      boolean endFound = false;
      List nextLayer, 
           startLayer;
      if (startNode.equals(endNode)) { 
         distance = new Integer(0);
      } else if (getAdjacentEdges(startNode).size() == 0) {
         distance = null;
      } else {
         if (getAdjacentNodes(startNode).contains(endNode)) {
            distance = new Integer(1);
         } else {
            dist = 1;
            startLayer = getAdjacentEdges(startNode);
            MetaDataEdge e1, e2;
            List nextNodeExpansion;
            while (!endFound) {
              dist++;
              nextLayer = new ArrayList();
              for (int i = 0; i < startLayer.size(); i++) {
                 e1 = (MetaDataEdge)startLayer.get(i);
                 nextNodeExpansion = getAdjacentEdges(e1.getNode2(), 
                                                      e1.getIndex() );
                 for (int ii = 0; ii < nextNodeExpansion.size(); ii++) {
                   e2 = (MetaDataEdge)nextNodeExpansion.get(ii);
                   if (e2.getNode2().equals(endNode)) {
                      distance = new Integer(dist);
                      endFound = true;
                      return distance;
                   } else {
                      nextLayer.add(e2.clone()); 
                      //nextLayer.add(e2);
                   }
                 }
              }
              
              if (nextLayer.size() == 0) {
                return null; 
              }
              
              startLayer = new ArrayList();
              startLayer.addAll(nextLayer);
            }
         }
         
      }
      return distance;
   }
   
   /*
   public List getSpanningTree() {
      List cst = null;
      
      return cst;
   }
   
   
   
   public List getCoTree() {
      List ct = null;
      
      return ct;
   }
   */
   
   
   /**
    * Returns a <code>List</code> of Strings containing the names of 
    * properties that occur at least once in the label of edges of this graph. 
    * NOTE that edges in this graph must not have the same set of properties.
    */
   public List getEdgeProperties() {
      //System.out.println("edge props "+this.edgePropertyList.toString());
      return edgePropertyList;
   }
   

   /**
    * Returns a <code>List</code> of Strings containing the names of 
    * properties that occur at least once in the label of nodes of this graph. 
    * NOTE that nodes in this graph must not have the same set of properties. 
    */
   public List getNodeProperties() {
      //System.out.println("node props "+this.nodePropertyList.toString());
      return nodePropertyList;
   }
   
   
   /**
    * Returns true if the graph is directed, false otherwise. A graph is considered
    * to be directed if at least one edge in this graph is directed.
    */
   public boolean isDirected() {
      return directed;
   }
   
   
   public String toString() {
   	StringBuffer sb = new StringBuffer();
   	
		sb.append("NODES: \n");
		for (int i = 0; i < nodeList.size(); i++) {
			sb.append(""+i+": "+nodeList.get(i).toString());
		}
		
		sb.append("\nEDGES: \n");
		for (int i = 0; i < edgeList.size(); i++) {
			sb.append(""+i+": "+edgeList.get(i).toString());
		}

   		
   	return sb.toString();
   }
}