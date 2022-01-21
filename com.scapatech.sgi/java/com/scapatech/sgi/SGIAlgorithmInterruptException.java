package com.scapatech.sgi;


/**
 * Custom exception. Thrown in <code>SGIAlgorithm</code> implementations 
 * if the search is prematurely interrupted.
 */
public class SGIAlgorithmInterruptException extends Exception {
   /**
    * Creates an instance of <code>SGIAlgorithmInterruptException</code>.
    */
   public SGIAlgorithmInterruptException() {
      super();
   }
   
   
   /**
    * Creates an instance of <code>SGIAlgorithmInterruptException</code> with the
    * specified message.
    *
    * @param message a String describing the exception
    */
   public SGIAlgorithmInterruptException(String message) {
      super(message);
   }
}