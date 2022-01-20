package com.scapatech.controller.mediator;

import org.w3c.dom.*;


/**
 * The <code>Rewriter</code> interface has to be implemented by the various
 * rewriter classes that can be called by <code>RewriteProcessor</code>. See
 * the documentation for <code>RewriteProcessor</code> to learn how a rewriter
 * is identified, created and called. 
 *
 * @see com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.RewriteProcessor
 */
public interface Rewriter
{    
  // public void Rewriter();
  
  /**
   * This method shoudl provide the functionality for the actual rewrite
   * process. 
   *
   * @param document the usecase containing the element that should be rewritten
   * @param element the element that willbe rewritten
   */
  public void rewrite(Document document, Element element);
}
