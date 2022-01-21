package com.scapatech.sgi;


import java.util.List;

import com.scapatech.sgi.graph.*;


/**
 * <code>SGIProblemInstance</code> is an representation of a
 * particular subgraph isomorphism problem instance. It stores and provides 
 * access to the pattern graph for which isomorphisms have to be found and
 * the model graph which represents the search space. Both pattern and 
 * model graph are represented as instances of <code>SGIGraph</code>. It also
 * holds the entity templates associated with the represented SGI problem.
 * 
 * @see com.scapatech.sgi.graph.SGIGraph
 * @see com.scapatech.sgi.SGIEntityTemplate
 * 
 * @author Stefan Daume, Stefan.Daume@scapatech.com
 * @since 1.0
 */
public class SGIProblemInstance {
   private SGIGraph patternGraph, modelGraph; 
   private List patternElements, modelElements;
   private SGIEntityTemplate[] templates;
   
    
   /**
    * Creates an instance of <code>SGIProblemInstance</code>. It is constructed
    * on the basis of two Lists containing instances of <code>MetaDataNode</code>s
    * and <code>MetaDataEdge</code>s. 
    *
    * @param pattern List of <code>MetaDataNode</code>s and <code>MetaDataEdge</code>s 
    *        representing the pattern graph in this subgraph isomorphism problem
    * @param model List of <code>MetaDataNode</code>s and <code>MetaDataEdge</code>s 
    *        representing the model graph in this subgraph isomorphism problem
    * @see com.scapatech.sgi.graph.MetaDataEdge
    * @see com.scapatech.sgi.graph.MetaDataNode
    */
   public SGIProblemInstance(List pattern, List model) {
   	this(pattern, model, null);
   }
   
   
   /**
    * Creates an instance of <code>SGIProblemInstance</code>. It is constructed
    * on the basis of two Lists containing instances of <code>MetaDataNode</code>s
    * and <code>MetaDataEdge</code>s. 
    *
    * @param pattern List of <code>MetaDataNode</code>s and <code>MetaDataEdge</code>s 
    *        representing the pattern graph in this subgraph isomorphism problem
    * @param model List of <code>MetaDataNode</code>s and <code>MetaDataEdge</code>s 
    *        representing the model graph in this subgraph isomorphism problem
    * @param entityMappingTemplates an array of <code>SGIEntityTemplate</code>s 
    * 		  associated with this problem instance
    * @see com.scapatech.sgi.graph.MetaDataEdge
    * @see com.scapatech.sgi.graph.MetaDataNode
    */
   public SGIProblemInstance(List pattern, List model, SGIEntityTemplate[] entityMappingTemplates) {
      this.patternElements = pattern;
      this.modelElements = model;
      this.templates = entityMappingTemplates;
      init();
   }
   
   
   
   /**
    * Creates an instance of <code>SGIProblemInstance</code>. It is constructed
    * on the basis of two <code>SGIGraph</code> instances. 
    *
    * @param pattern an instance of <code>SGIGraph</code> 
    *        representing the pattern graph in this subgraph isomorphism problem
    * @param model an instance of <code>SGIGraph</code>  
    *        representing the model graph in this subgraph isomorphism problem
    */
   public SGIProblemInstance(SGIGraph pattern, SGIGraph model) {
   	this(pattern, model, null);
   }


   /**
    * Creates an instance of <code>SGIProblemInstance</code>. It is constructed
    * on the basis of two <code>SGIGraph</code> instances. 
    *
    * @param pattern an instance of <code>SGIGraph</code> 
    *        representing the pattern graph in this subgraph isomorphism problem
    * @param model an instance of <code>SGIGraph</code>  
    *        representing the model graph in this subgraph isomorphism problem
    * @param entityMappingTemplates an array of <code>SGIEntityTemplate</code>s 
    * 		  associated with this problem instance
    */
   public SGIProblemInstance(SGIGraph pattern, SGIGraph model, SGIEntityTemplate[] entityMappingTemplates) {
      this.patternGraph = pattern;
      this.modelGraph = model;
      this.templates = entityMappingTemplates;
   }
   
   
   
   /**
    * Initialises this instance of <code>SGIProblemInstance</code>. Creates 
    * instances of <code>SGIGraph</code> for pattern and model graph.
    */
   private void init() {
      this.patternGraph = new SGIGraph( this.patternElements );
      this.modelGraph = new SGIGraph( this.modelElements );
   }
      
   
   /**
    * Returns an array of <code>SGIEntityTemplate</code>s associated with 
    * this SGI problem instance.
    */
   protected SGIEntityTemplate[] getSGIEntityTemplates() {
   	return this.templates;	
   }
   
      
   /**
    * Returns an instance of <code>SGIGraph</code> which represents the
    * pattern graph in this problem instance.
    *
    * @return an SGIGraph instance
    */
   public SGIGraph getPatternGraph() {
      return this.patternGraph;
   }
   
   
   /**
    * Returns an instance of <code>SGIGraph</code> which represents the
    * model graph in this problem instance.
    *
    * @return an SGIGraph instance
    */
   public SGIGraph getModelGraph() {
      return this.modelGraph;
   }
}