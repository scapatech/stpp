package com.scapatech.utils.checktree;

import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.tree.DefaultMutableTreeNode;

/**
 * A checkable tree node, to be used in JTrees
 */
public class IconNode extends DefaultMutableTreeNode {

    ImageIcon i = null;
    protected boolean useOwnIcon = false;

    public IconNode() {
        this(null);
    }//end constructor

    public IconNode(Object userObject) {
        this(userObject, true, false);
    }//end constructor

    public IconNode(Object userObject, boolean isSelected) {
        this(userObject,true,isSelected);
    }//end constructor

    public IconNode(Object userObject, boolean allowsChildren, boolean isSelected) {
        super(userObject, allowsChildren);
    }//end constructor

    public void setIcon(ImageIcon newi) {
        this.i = newi;
        useOwnIcon = true;
    }//end method
    
    public Icon getIcon() {
        return i;
    }//end method
    
    public boolean getUseOwnIcon() {
        return useOwnIcon;
    }//end method

    /**
     * This method is used to set whether the IconNode should use its own Icon
     */
    public void setUseOwnIcon(boolean b) {
        useOwnIcon = b;
    }//end method
}//end class


