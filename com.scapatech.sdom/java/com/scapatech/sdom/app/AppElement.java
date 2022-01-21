package com.scapatech.sdom.app;


import com.scapatech.sdom.Element;
import com.scapatech.sdom.QName;
import com.scapatech.sdom.SDOMException;



/** 
 * <code>AppElement</code> represents XML elements in the context of an 
 * application document. A number of classes inherit from this class, which further 
 * specify the type of element. Those specific classes take care of context
 * specific method implementations and processing. They might also implement
 * further methods based on the knowledge of the specific element. 
 * <BR>
 * Each <code>AppElement</code> contains references to its parent, its 
 * children and attributes. Appropriate methods allow to traverse the tree
 * of <code>TaskElement</code>s in any direction.
 *
 * @see com.scapatech.sdom.Element
 */
public abstract class AppElement extends Element {
                                    
   /**
    * Creates an instance of <code>AppElement</code>.
    *
    * @param name a <code>QName</code> object representing the fully qualified 
    *        name of the XML element represented by this object.
    * @param parent a <code>Element</code> object which represents the parent
    *        element of the element represented by this object; null if the 
    *        represented element does not have a parent element (the document
    *        element in an XML file).
    * @exception com.scapatech.SDOMException if the QName is null; inheriting
    *            classes may throw this exception if the supplied QName is not 
    *            correct in the context of the implementing class
    */
    public AppElement(QName name, Element parent) throws SDOMException {
        super(name, parent);  
    }

    /*
     * Use super class documentation.
     */
    public boolean isValidSyntax(boolean deep) throws SDOMException {
        return true;   
    }

    protected final int getChildCountOfClassType(Class c) {
        int classCount = 0;
        java.util.List children = this.getChildren();
        for (int i = 0; i < childCount; i++) {
            if (c.isInstance( children.get(i) )) {
               classCount++; 
            }
        }
        return classCount;
    }
}
