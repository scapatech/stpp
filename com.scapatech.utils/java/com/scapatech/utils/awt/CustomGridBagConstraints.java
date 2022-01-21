package com.scapatech.utils.awt;

import java.awt.Insets;

public class CustomGridBagConstraints extends java.awt.GridBagConstraints {
    
/**
  * A convenience a class that creates a <code>GridBagConstraint</code> 
  * object with the provided settings.
  */

    public CustomGridBagConstraints(int gridx, int gridy, int gridwidth,
                                    int gridheight, double weightx,
                                    double weighty, int anchor,int fill,
                                    Insets insets, int ipadx, int ipady) {
        
        setConstraints(gridx, gridy, gridwidth, gridheight, 
                       weightx, weighty, anchor, fill,
                       insets, ipadx, ipady);
    }
    
    
    private void setConstraints(int gridx, int gridy, int gridwidth,
                                int gridheight, double weightx,
                                double weighty, int anchor,int fill,
                                Insets insets, int ipadx, int ipady) {
      this.gridx = gridx;
      this.gridy = gridy;
      this.gridwidth = gridwidth;
      this.gridheight = gridheight;
      this.weightx = weightx;
      this.weighty = weighty;
      this.anchor = anchor;
      this.fill = fill;
      this.insets = insets;
      this.ipadx = ipadx;
      this.ipady = ipady;                         
    }
}
