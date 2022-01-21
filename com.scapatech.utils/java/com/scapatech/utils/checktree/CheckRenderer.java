package com.scapatech.utils.checktree;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;

import javax.swing.Icon;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTree;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreeCellRenderer;

/**
 * A class to render a CheckNode
 */
public class CheckRenderer extends JPanel implements TreeCellRenderer {
    protected JCheckBox check;
    protected TreeLabel label;
    boolean isIconNode = false;
    boolean isCheckNode = false;
    DefaultMutableTreeNode node = null;
  
    public static final int FILLED_BOX = 0;
    public static final int ALPHA_BOX = 1;
    public static final int LINE_BOX = 2;
  
    private int vertical_offset = 0;
    private int selection_type = 0;
  
    public CheckRenderer(int selection_type, int vertical_offset) {
        this();
        this.selection_type = selection_type;
        this.vertical_offset = vertical_offset;
    }//end constructor

    public CheckRenderer() {
        setLayout(null);
        check = new JCheckBox();
        label = new TreeLabel();
        check.setBackground(UIManager.getColor("Tree.textBackground"));
    }//end constructor

    public Component getTreeCellRendererComponent(
                    JTree tree, 
                    Object value,
                    boolean isSelected, 
                    boolean expanded,
                    boolean leaf, 
                    int row, 
                    boolean hasFocus) {
        isIconNode = false;
        isCheckNode = false;
                        
        if (value instanceof IconNode) {
            isIconNode = true;
        }//end if
                        
        if (value instanceof IconCheckNode) {
            isCheckNode = true;
        }//end if

        String  stringValue = tree.convertValueToText(value, isSelected, expanded, leaf, row, hasFocus);
        
        if (isCheckNode) {
            setEnabled(tree.isEnabled());
            check.setSelected(((IconCheckNode)value).isSelected());
        }//end if
        
        label.setFont(tree.getFont());
        label.setText(stringValue);
        label.setSelected(isSelected);
        label.setFocus(hasFocus);
        
        if (isIconNode) {
            Icon label_icon = ((IconNode)value).getIcon();
            label.setIcon(label_icon);    
        }//end if
        
        if (!isIconNode) {
            if (leaf) {
                label.setIcon(UIManager.getIcon("Tree.leafIcon"));
            } else if (expanded) {
                label.setIcon(UIManager.getIcon("Tree.openIcon"));
            } else {
                label.setIcon(UIManager.getIcon("Tree.closedIcon"));
            }//end if
        }//end if

        removeAll();
        
        if (isCheckNode) {
            add(check);
        }//end if

        add(label);
        
        return this;
    }//end method
  
    public Dimension getPreferredSize() {
        Dimension d_check = check.getPreferredSize();
        Dimension d_label = label.getPreferredSize();
        return new Dimension(d_check.width  + d_label.width, (d_check.height < d_label.height ? d_label.height : d_check.height));
    }//end method
  
    public void doLayout() {
        Dimension d_check = check.getPreferredSize();
        Dimension d_label = label.getPreferredSize();
        int y_check = 0;
        int y_label = 0;
        if (d_check.height < d_label.height) {
            y_check = (d_label.height - d_check.height)/2;
        } else {
            y_label = (d_check.height - d_label.height)/2;
        }//end if
        
        if (isCheckNode) {
            check.setLocation(0,y_check);
            check.setBounds(0,y_check,d_check.width,d_check.height);
            label.setLocation(d_check.width,y_label);    
            label.setBounds(d_check.width,y_label,d_label.width,d_label.height-vertical_offset);    
        } else {
            label.setLocation(0,y_label);
            label.setBounds(0,y_label,d_label.width,d_label.height-vertical_offset);    
        }//end if
    }//end method
   
    public void setBackground(Color color) {
        if (color instanceof ColorUIResource) {
            color = null;
        }//end if
        super.setBackground(color);
    }//end method

    class TreeLabel extends JLabel {
        boolean isSelected;
        boolean hasFocus;
    
        public TreeLabel() {}
        
        public void setBackground(Color color) {
	        if(color instanceof ColorUIResource) {
    	        color = null;
    	    }//end if
	        super.setBackground(color);
        }//end method
         
        public void paint(Graphics g) {
            boolean drawAlpha = false;
            int imageOffset = 0;
            Dimension d = getPreferredSize();
            String str;
            if ((str = getText()) != null) {
                if (0 < str.length()) {
                    if (isSelected) {
                        g.setColor(UIManager.getColor("Tree.selectionBackground"));
                        label.setForeground(UIManager.getColor("Tree.selectionForeground"));
                    } else {
                        g.setColor(UIManager.getColor("Tree.textBackground"));
                        label.setForeground(UIManager.getColor("Tree.textForeground"));
                    }//end if
//                    Dimension d = getPreferredSize();
//                    int imageOffset = 0;
                    Icon currentI = getIcon();
                    if (currentI != null) {
                        imageOffset = currentI.getIconWidth() + Math.max(0, getIconTextGap() - 1);
                    }//end if
                    //@@@@@@@@@@
                    if (!isSelected || selection_type == FILLED_BOX) {
                        g.fillRect(imageOffset, 0, d.width -1 -imageOffset, d.height);
                    } else if (selection_type == ALPHA_BOX) {
                        drawAlpha = true;
                    } else if (selection_type == LINE_BOX) {
                        g.drawRect(imageOffset, 0, d.width -1 -imageOffset, d.height);
                    }//end if
//                    if (hasFocus) {
//                        g.setColor(UIManager.getColor("Tree.selectionBorderColor"));
//                        g.drawRect(imageOffset, 0, d.width -1 - imageOffset, d.height -1);     
//                    }//end if
                }//end if
            }//end if
            
            if (drawAlpha) {
                Color old = UIManager.getColor("Tree.textForeground");
                Color x = UIManager.getColor("Tree.selectionBackground");
                g.setColor( new Color( x.getRed(), x.getGreen(), x.getBlue(), 128 ) );
                g.fillRect(imageOffset, 0, d.width -1 -imageOffset, d.height);
                g.setColor(old);
                label.setForeground(old);
            }

            super.paint(g);

        }//end method
  
        public Dimension getPreferredSize() {
            Dimension retDimension = super.getPreferredSize();
            if (retDimension != null) {
                retDimension = new Dimension(retDimension.width + 3, retDimension.height);
            }//end if
      return retDimension;
    }
    
    void setSelected(boolean isSelected) {
      this.isSelected = isSelected;
    }
    
    void setFocus(boolean hasFocus) {
      this.hasFocus = hasFocus;
    }


  }
}    
