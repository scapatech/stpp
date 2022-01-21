package com.scapatech.ui.iui.model.adapter;

import org.eclipse.draw2d.geometry.Point;

import com.scapatech.utils.iui.properties.UIIntegerProperty;

public class LocateableAdapter extends ChoreographableModelElementExtensibilityAdapter
{
	public static final String X_PROP = "x";
	public static final String Y_PROP = "y";
	
	public LocateableAdapter(ChoreographableModelElement choreographable)
	{
		super(choreographable);
	
		properties.add(new UIIntegerProperty("X", 0, 0, "x-coordinate", X_PROP));
		getUIProperty(X_PROP).setVisible(false);
		
		properties.add(new UIIntegerProperty("Y", 0, 0, "y-coordinate", Y_PROP));
		getUIProperty(Y_PROP).setVisible(false);
	}
	
	public Point getLocation()
	{
		return new Point(((UIIntegerProperty)getUIProperty(X_PROP)).getValue(), ((UIIntegerProperty)getUIProperty(Y_PROP)).getValue());
	}
	
	public void setLocation(Point p)
	{
		((UIIntegerProperty)getUIProperty(X_PROP)).setValue(p.x);
		((UIIntegerProperty)getUIProperty(Y_PROP)).setValue(p.y);
		
		/*
		if (choreographable != null)
			choreographable.getPropertyChangeSupport().firePropertyChange(X_PROP, null, p);
		*/
	}
	
	public String getDomNodeName()
	{
		return DomNodeNames.LOCATEABLE_DOM_NODE_NAME;
	}
}