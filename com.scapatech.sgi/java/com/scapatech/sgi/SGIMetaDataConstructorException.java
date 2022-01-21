package com.scapatech.sgi;


/**
 * A custom exception thrown if problems occur when retrieving and 
 * converting application specific meta data.
 * 
 * @author Stefan Daume, Stefan.Daume@scapatech.com
 * @since 1.0
 */
public class SGIMetaDataConstructorException extends SGIException {
   
   public SGIMetaDataConstructorException() {
      super();
   }
   
   public SGIMetaDataConstructorException(String message) {
      super(message);
   }
   
}