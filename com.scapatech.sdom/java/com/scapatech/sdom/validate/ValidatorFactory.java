package com.scapatech.sdom.validate;


import com.scapatech.sdom.Element;

public interface ValidatorFactory {
   
    /**
     * Returns an instance of SyntacticValidator which can be used to validate all
     * syntactic events occuring in the context of the provide element. 
     * The returned SyntacticValidator may be configured such that it validates
     * against a particular version. The syntactic requirements of XML documents 
     * used by an application may change over the course of product development. 
     * The encoding for version information is chosen by the developer implementing 
     * this interface.
     * 
     * <BR>
     * The <code>DefaultSyntacticValidator</code> provides a generic validation routine
     * based on ValidationTemplates which extend the <code>ElementValidationTemplate</code>
     * class.
     * 
     * @param element the <code>Element</code> for which validation of syntatic events
     *        should be performed by the returned SyntacticValidator
     * @param version a String encoding a particular 
     *
     * @see com.scapatech.sdom.validate.DefaultSyntacticValidator
     * @see com.scapatech.sdom.validate.ElementValidationTemplate
     */
    public SyntacticValidator getSyntacticValidatorInstance( Element element, String version ) 
                                                    throws ValidatorException;
}


