package com.scapatech.utils.checktree;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JTree;
import javax.swing.UIManager;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;

public class CheckNodeSelectionListener extends MouseAdapter {
    protected JTree tree;
    
    public CheckNodeSelectionListener(JTree tree) {
        this.tree = tree;
    }//end constructor
    
    protected JTree getTree() {
        return tree;
    }//end method
    
    public void mouseReleased(MouseEvent e) {
        int x = e.getX();
        int y = e.getY();
        int row = tree.getRowForLocation(x, y);
        TreePath  path = tree.getPathForRow(row);

        if (path != null && 
            path.getLastPathComponent() instanceof IconCheckNode) {
            
            IconCheckNode node = (IconCheckNode)path.getLastPathComponent();

            int indent = UIManager.getInt("Tree.leftChildIndent");
            indent += UIManager.getInt("Tree.rightChildIndent");
            int pathCount = path.getPathCount()-1;

            if (x < (indent*pathCount) ||
                x > (indent*pathCount)+10) {
                return;
            }//end if
            
            boolean isSelected = ! (node.isSelected());
            node.setSelected(isSelected);
            
//                    tree.expandPath(path);
//                    tree.collapsePath(path);
            
            ((DefaultTreeModel)tree.getModel()).nodeChanged(node);
            
            // I need revalidate if node is root.  but why?
            if (row == 0) {
                tree.revalidate();
                tree.repaint();
            }//end if
        }//end if

    }//end method

}//end class
