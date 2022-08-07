package com.scapatech.ui.widgets.treeble;

import org.eclipse.jface.viewers.DialogCellEditor;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.widgets.ColorDialog;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;

public class RGBCellEditor extends DialogCellEditor 
{
    public RGBCellEditor(Composite parent)
    {
        this(parent, SWT.NONE);
    }

    public RGBCellEditor(Composite parent, int style)
    {
        super(parent, style);
        doSetValue(new RGB(0, 0, 0));
    }

    protected Object openDialogBox(Control cellEditorWindow)
    {
        ColorDialog dialog = new ColorDialog(cellEditorWindow.getShell());
        Object value = getValue();
        
        if (value != null)
			dialog.setRGB((RGB) value);
		
        value = dialog.open();
        
        return dialog.getRGB();
    }
}
