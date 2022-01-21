package com.scapatech.sdom.task;


import com.scapatech.sdom.Element;
import com.scapatech.sdom.QName;
import com.scapatech.sdom.SDOMException;



/** 
 * <code>TaskElement</code> represents XML elements in the context of a 
 * task/usecase. A number of classes inherit from this class, which further 
 * specify the type of element. Those specific classes take care of context
 * specific method implementations and processing. They might also implement
 * further methods based on the knowledge of the specific element. 
 * <BR>
 * Each <code>TaskElement</code> contains references to its parent, its 
 * children and attributes. Appropriate methods allow to traverse the tree
 * of <code>TaskElement</code>s in any direction.
 */
public abstract class TaskElement extends Element {
    
    public TaskElement(QName name, Element parent) throws SDOMException {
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