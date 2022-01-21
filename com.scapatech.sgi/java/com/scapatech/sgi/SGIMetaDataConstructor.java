package com.scapatech.sgi;


import java.util.List;


/**
 * The <code>SGIMetaDataConstructor</code> interface has to be implemented 
 * by classes that convert application specific meta data into the generic
 * graph representation required buy the subgraph isomorphism search algorithms.
 * How this meta data is retrieved and converted depends on the application 
 * in question. Independent of that the converter has to create two list
 * which must contain instances of <code>MetaDataEdge</code> and 
 * <code>MetaDataNode</code>. One list describes the pattern graph (the 
 * graph representing the pattern for which variations are sought) and one
 * describes the model graph (the search space in which variations of the
 * pattern might be found). 
 * <BR>
 *
 * @see com.scapatech.sgi.graph.MetaDataEdge
 * @see com.scapatech.sgi.graph.MetaDataNode
 */
public interface SGIMetaDataConstructor {
   
    
   /**
    * The implementation of this method must return a list of <code>MetaDataEdge</code>  
    * and <code>MetaDataNode</code> objects, representing the pattern graph.
    */
   public List getPattern() throws SGIException; 
    
    
   /**
    * The implementation of this method must return a list of <code>MetaDataEdge</code>  
    * and <code>MetaDataNode</code> objects, representing the model graph.
    */
   public List getModel() throws SGIException;
   
   /* Something like that will be required if the we want to be able to 
    * retrieve model data at search time. An instance of SGIMetaDataConstructor
    * will then be passed to the algorithms
    */
   //public List getModelSubgraph();
   
   /**
    * The implementation of this method must return an array of objects 
    * implementing the <code>SGIEntityTemplate</code> interface or null
    * if no templates are available.
    */
   public SGIEntityTemplate[] getSGIEntityTemplates() throws SGIException;
   
   /**
    * The implementation of this method must return an instance of 
    * <code>SGIProblemInstance</code> which combines information about
    * pattern graph, model graph and entity templates and is a 
    * representation of an SGI problem that can be passed to the 
    * generalisation framework. 
    */
   public SGIProblemInstance getSGIProblemInstance() throws SGIException;

}