package com.scapatech.sgi;

/**
 * SGIException should be used in the context of all SGI related processes. 
 * It defines a set of common error messages.
 * 
 * @author Stefan Daume, Stefan.Daume@scapatech.com
 * @since 1.0
 */
public class SGIException extends Exception {
   public static final String	
   	ERROR_ENTITY_KEY_NULL			= "Invalid entity key: key was NULL",
   	ERROR_ENTITY_NODES_NULL			= "Invalid entity node: one or more nodes was NULL",
   	ERROR_ENTITY_EDGES_NULL			= "Invalid entity edge: one or more edges was NULL",
   	ERROR_ENTITY_COMPONENTS_NULL	= "Invalid entity components: none set",
   	ERROR_ENTITY_COMPONENT_NULL	= "Invalid entity components: one or more component was null",
   	ERROR_ENTITY_MAPPING_NULL		= "Error while creating entity mapping: one or more node mappings were NULL",
   	ERROR_ENTITY_TEMPLATE_NULL		= "Missing template for entity",
   	ERROR_EMPTY_RESULT_SET			= "Error no results"; 
   
   /**
    * Creates an instance of <code>SGIAlgorithmInterruptException</code>.
    */
   public SGIException() {
      super();
   }
   
   
   /**
    * Creates an instance of <code>SGIAlgorithmInterruptException</code> with the
    * specified message.
    *
    * @param message a String describing the exception
    */
   public SGIException(String message) {
      super(message);
   }
}