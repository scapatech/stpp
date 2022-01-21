package com.scapatech.utils.checktree;

import java.util.Enumeration;

/**
 * A checkable tree node, to be used in JTrees
 */
public class IconCheckNode extends IconNode {

    public final static int SINGLE_SELECTION = 0;
    public final static int CHILD_SELECTION = 1;

    protected int selectionMode;
    protected boolean isSelected;

    public IconCheckNode() {
        this(null);
    }//end constructor

    public IconCheckNode(Object userObject) {
        this(userObject, true, false);
    }//end constructor

    public IconCheckNode(Object userObject, boolean isSelected) {
        this(userObject,true,isSelected);
    }//end constructor

    public IconCheckNode(Object userObject, boolean allowsChildren, boolean isSelected) {
        super(userObject, allowsChildren);
        this.isSelected = isSelected;
        setSelectionMode(CHILD_SELECTION);
    }//end constructor

    /**
     * Set the selection mode of this node (whether it recursively selects
     * all its children when it itself is selected)
     * @param mode SINGLE_SELECTION or CHILD_SELECTION
     */
    public void setSelectionMode(int mode) {
        selectionMode = mode;
    }//end method

    /**
     * Get the selection mode of this node
     */
    public int getSelectionMode() {
        return selectionMode;
    }//end method

    /**
     * set whether this node (and possibly its children) is selected
     * @param isSelected whether this node is selected
     */
    public void setSelected(boolean isSelected) {
        this.isSelected = isSelected;
    
        if ((selectionMode == CHILD_SELECTION)
                && (children != null)) {
            Enumeration enumeration = children.elements();      
            while (enumeration.hasMoreElements()) {
                IconCheckNode node = (IconCheckNode)enumeration.nextElement();
                node.setSelected(isSelected);
            }//end while
        }//end if
    }//end method
  
    /**
     * get whether this node is selected
     * @return whether this node is selected
     */
    public boolean isSelected() {
        return isSelected;
    }//end method

}//end class


