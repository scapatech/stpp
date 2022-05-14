/**********************************************************************
 * Copyright (c) 2005 Scapa Technologies Limited and others
 * 
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 * 
 * Contributors: 
 * Scapa Technologies Limited - Initial API and implementation
 **********************************************************************/

package com.scapatech.ui.widgets.treeble;

import java.io.File;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.List;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.action.IMenuListener;
import org.eclipse.jface.action.IMenuManager;
import org.eclipse.jface.action.MenuManager;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.CellEditor;
import org.eclipse.jface.viewers.CheckboxCellEditor;
import org.eclipse.jface.viewers.ColorCellEditor;
import org.eclipse.jface.viewers.ColumnViewer;
import org.eclipse.jface.viewers.ColumnViewerEditorActivationEvent;
import org.eclipse.jface.viewers.ColumnViewerEditorActivationListener;
import org.eclipse.jface.viewers.ColumnViewerEditorDeactivationEvent;
import org.eclipse.jface.viewers.ComboBoxCellEditor;
import org.eclipse.jface.viewers.DialogCellEditor;
import org.eclipse.jface.viewers.ICellModifier;
import org.eclipse.jface.viewers.ILabelProviderListener;
import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.viewers.ITableLabelProvider;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.jface.viewers.TableViewer;
import org.eclipse.jface.viewers.TextCellEditor;
import org.eclipse.jface.viewers.TreeViewer;
import org.eclipse.jface.viewers.Viewer;
import org.eclipse.jface.viewers.ViewerCell;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CCombo;
import org.eclipse.swt.events.ControlEvent;
import org.eclipse.swt.events.ControlListener;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.VerifyEvent;
import org.eclipse.swt.events.VerifyListener;
import org.eclipse.swt.graphics.FontMetrics;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.ImageData;
import org.eclipse.swt.graphics.PaletteData;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Item;
import org.eclipse.swt.widgets.Menu;
import org.eclipse.swt.widgets.ScrollBar;
import org.eclipse.swt.widgets.Text;

import com.scapatech.controller.testeditmodel.TEMUseageException;
import com.scapatech.ui.ScapaUIImageManager;
import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.help.IHelp;
import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.dialogsettings.NullDialogSettings;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.ui.widgets.file.FileSelection;
import com.scapatech.ui.widgets.verifylisteners.DoubleVerifyListener;
import com.scapatech.ui.widgets.verifylisteners.FloatVerifyListener;
import com.scapatech.utils.Utilities;

public abstract class Treeble extends Composite implements ITableLabelProvider, ICellModifier, ControlListener, ISelectionChangedListener, IDialogSettingsProvider, ICrypt
{
	//	NB - a Treeble should be explicitly disposed when it reaches the end of its scope, otherwise it will leak Colour object handles (if it is used to present/edit Colours).
	
	public static final int LABEL = 0;
	public static final int TEXT = 1;
	public static final int SECURE_TEXT = 2;
	public static final int CHOICE = 3;
	public static final int INTEGER = 4;
	public static final int BOOLEAN = 5;
	public static final int FLOAT = 6;
	public static final int DOUBLE = 7;	
	public static final int COLOR = 8;	
	public static final int COLOR_RGB = 9;
	public static final int CUSTOM = 10;
	public static final int FILE = 11;
	public static final int ENC = 12;
	
	protected boolean DEBUG = false;
	
	public static int DEFAULT_SWT_STYLE = SWT.FULL_SELECTION | SWT.SINGLE;
	
	public static int EXTRA_COLUMN_WIDTH = 23;
	
	public static String SELECTED_ITEM = "SelectedItem";
	public static String ITEM_INDEX_PREFIX = "__[";
	public static String ITEM_INDEX_POSTFIX = "]";
	
	protected int [] columnTypes = new int[0];
	
	protected ColumnViewer viewer;
	
	protected MenuManager popupMenuManager;
	
	TreebleLayoutManager layoutManager;
	
	protected ScapaDialogSettings settings;
	
	Hashtable modelSettings;
	
	String uniqueSettingsId;

	Hashtable<Object, Hashtable<Integer, Image>> cachedImages = new Hashtable<Object, Hashtable<Integer, Image>>();
	
	CellEditor cellEditor;
	
	boolean showDecrypted = false;
	
	protected TableAdapterEditorActivationListener activationListener = new TableAdapterEditorActivationListener();
	
	public Treeble(Composite parent, boolean openSettings, String uniqueSettingsId)
	{
		super(parent, SWT.BORDER);
		
		setLayout(new FillLayout());
		setBackground(parent.getBackground());
		
		layoutManager = new TreebleLayoutManager(this);
		
		this.uniqueSettingsId = uniqueSettingsId;
		
		if (openSettings)
			getSettings().open();
	}

	public ColumnViewer getViewer()
	{
		return viewer;
	}
	
	public abstract TreebleColumn [] getColumns();
	
	private void setColumns(TreebleColumn [] columns)
	{
		layoutManager.setColumns(columns);
		
		columnTypes = reconfigureLayoutProperty(columnTypes, LABEL);
		
		disposeCachedImages();
	}
	
	public TreebleColumn getTreebleColumn(int column)
	{
		return layoutManager.getTreebleColumn(column);
	}
	
	public boolean getAutoCompress()
	{
		return layoutManager.getCompress();
	}
	
	public void setAutoCompress(boolean autoCompress)
	{
		layoutManager.setCompress(autoCompress);
	}
	
	protected void configure()
	{
		removeTreebleListeners();
		
		try {
			if (cellEditor != null)
				cellEditor.deactivate();
		} catch (Throwable t) {
		}
		
		setColumns(getColumns());
		
		viewer.setInput("");
	}
	
	public void refresh()
	{
		Display.getDefault().syncExec(new Refresher(null, false));
	}
	
	public void refresh(Object element, boolean updateStructure)
	{
		Display.getDefault().syncExec(new Refresher(element, updateStructure));
	}
	
	class Refresher implements Runnable
	{
		Object element;
		boolean updateStructure;
		
		public Refresher(Object element, boolean updateStructure)
		{
			this.element = element;
			this.updateStructure = updateStructure;
		}
		
		public void run()
		{
			if (element == null)
				configure();
			else
			{
				if (updateStructure)
					getViewer().refresh(element, updateStructure);
				else
					getViewer().update(element, null);
			}
		}
	}

	
	public void layoutTreeble()
	{
		layoutManager.refreshLongestVisibleContent();

		layoutManager.layout();
	}
	
	private int [] reconfigureLayoutProperty(int [] values, int defaultValue)
	{
		int [] result = new int[getColumnNames().length];
		for (int i=0; i<result.length; i++)
			try
			{
				result[i] = values[i];
			}
			catch (Exception e)
			{
				result[i] = defaultValue;
			}
		return result;
	}
	
	public void setUniqueSettingsId(String uniqueSettingsId)
	{
		this.uniqueSettingsId = uniqueSettingsId;
		settings = null;
	}
	
	public String getUniqueSettingsId()
	{
		return uniqueSettingsId;
	}
	
	public ScapaDialogSettings getSettings()
	{
		return settings == null ? (settings = (uniqueSettingsId == null ? new NullDialogSettings() : new ScapaDialogSettings(this, uniqueSettingsId + "\\" + getClass().getSimpleName()))) : settings;
	}

	protected Hashtable getModelSettings()
	{
		if (modelSettings == null)
			modelSettings = new Hashtable();
		
		return modelSettings;
	}
	
	public abstract int getColumnWidth(int columnIndex);
	
	public abstract boolean getColumnHeadersVisible();
	
	public abstract void setColumnWidth(int columnIndex, int width);
	
	public Image getColumnHeaderImage(int columnIndex)
	{
		return null;
	}
	
	public String getColumnToolTipText(int columnIndex)
	{
		return null;
	}
	
	public abstract ScrollBar getVerticalBar();
	
	public abstract ScrollBar getHorizontalBar();
	
	public abstract Rectangle getViewerClientArea();
	
	public abstract Item getColumn(int columnIndex);

	protected abstract void addColumns();
	
	protected abstract void removeColumns();
	
	public abstract int getContentWidth(int column, Object [] elements);
	
	protected abstract String getSelectedElementId();
	
	protected abstract void setSelectedNode();
	
	public Object getSelectedObject()
	{
		SelectionGetter getter = new SelectionGetter(true);
		Display.getDefault().syncExec(getter);
		return getter.getResult();
	}
	
	public List getSelectedObjects()
	{
		SelectionGetter getter = new SelectionGetter(false);
		Display.getDefault().syncExec(getter);
		return (List)getter.getResult();
	}
	
	class SelectionGetter implements Runnable
	{
		boolean firstOnly = true;
		Object result;
		
		public SelectionGetter(boolean first)
		{
			this.firstOnly = first;
		}
		
		public void run()
		{
			try
			{
				if (firstOnly)
					result = ((IStructuredSelection)getViewer().getSelection()).getFirstElement();
				else
				{
					result = new ArrayList();
					result = ((IStructuredSelection)getViewer().getSelection()).toList();
				}
			}
			catch (Exception e){}
		}
			
		public Object getResult()
		{
			return result;
		}
	}
	
	public static IHelp getHelpProvider()
	{
		return new ControlHelpProvider("", "");
	}
	
	protected String getLongestText(Object [] elements, int columnIndex)
	{
		String longestString = "";
		int maxStringLength = 0;
		
		for (int i=0; i<elements.length; i++)
		{
			String columnText = getColumnText(elements[i], columnIndex);
			
			if (columnText != null)
			{
				if (columnText.length() > maxStringLength)
				{
					maxStringLength = columnText.length();
					longestString = columnText;
				}
			}
		}
		
		return longestString;
	}
	
	protected int getMaxImageWidth(Object [] elements, int columnIndex)
	{
		int maxImageWidth = 0;
		
		if (elements != null)
		{
			for (int i=0; i<elements.length; i++)
			{
				Image image = getColumnImage(elements[i], columnIndex);
						
				if (image != null)
				{
					if (image.getImageData().width > maxImageWidth)
					{
						maxImageWidth = image.getImageData().width;
					} 	
				}
			}
		}
		
		return maxImageWidth;
	}
	
	public String [] getColumnNames()
	{
		String [] columnNames = new String[0];
		try
		{
			columnNames = new String[viewer.getColumnProperties().length];
			
			for (int i=0; i<columnNames.length; i++)
				columnNames[i] = (String)viewer.getColumnProperties()[i];
		}
		catch (Exception e){}
		return columnNames;
	}

	public void setColumnEditor(CellEditor editor, int column) {
		CellEditor[] editors = viewer.getCellEditors();
		editors[column] = editor;
		viewer.setCellEditors(editors);
	}
	
	public void setColumnTypes(int [] columnTypes)
	{
		this.columnTypes = columnTypes;
		
		disposeCellEditors();
		
		CellEditor[] editors = new CellEditor[columnTypes.length];

		for (int i=0; i<columnTypes.length; i++)
		{
			switch (columnTypes[i])
			{
				case LABEL:
					editors[i] = new TextCellEditor((Composite)viewer.getControl());
					break;
				
				case TEXT:
					
					editors[i] = new TextCellEditor((Composite)viewer.getControl());
					break;
				
				case CHOICE:
					editors[i] = new MyComboBoxCellEditor((Composite)viewer.getControl(), getComboChoices(null, i), SWT.READ_ONLY);
					((ComboBoxCellEditor)editors[i]).setActivationStyle(ComboBoxCellEditor.DROP_DOWN_ON_MOUSE_ACTIVATION);
					
					((CCombo)editors[i].getControl()).setData(editors[i]);
					((CCombo)editors[i].getControl()).addSelectionListener(
							new SelectionAdapter()
							{
								public void widgetSelected(SelectionEvent e) 
								{
									((MyComboBoxCellEditor)((CCombo)e.getSource()).getData()).apply();
								}
							});
					break;
				
				case INTEGER:
					editors[i] = new TextCellEditor((Composite)viewer.getControl());
					((Text) editors[i].getControl()).addVerifyListener(
						new VerifyListener() 
						{
							public void verifyText(VerifyEvent e)
							{
								if (e.text.length() == 0)
								{
									e.doit = true;
								}
								else
								{
									try
									{
										Integer.parseInt(e.text);
										e.doit = true;
									}
									catch (NumberFormatException ex)
									{
										e.doit = false;
									}
								}
							}
						});
					break;

				case FLOAT:
					editors[i] = new TextCellEditor((Composite)viewer.getControl());
					((Text) editors[i].getControl()).addVerifyListener(new FloatVerifyListener()); 
					break;					
				
				case DOUBLE:
					editors[i] = new TextCellEditor((Composite)viewer.getControl());
					((Text) editors[i].getControl()).addVerifyListener(new DoubleVerifyListener()); 
					break;					
				
				case BOOLEAN:
					editors[i] = new CheckboxCellEditor((Composite)viewer.getControl());
					break;
				
				case COLOR:
				case COLOR_RGB:
					editors[i] = new ColorCellEditor((Composite)viewer.getControl());
					break;
				
				case FILE:
					editors[i] = new FileTextCellEditor((Composite)viewer.getControl());
					cellEditor = editors[i];
					break;
				
				case SECURE_TEXT:
					editors[i] = new TextCellEditor((Composite)viewer.getControl());
					((Text) editors[i].getControl()).setEchoChar('*'); 
					break;
				
				case ENC:
					editors[i] = new PwdCellEditor((Composite)viewer.getControl(), this, showDecrypted);
					break;
			}
		}

		viewer.setCellEditors(editors);
	}
	
	class MyComboBoxCellEditor extends ComboBoxCellEditor
	{
		public MyComboBoxCellEditor(Composite parent, String [] items, int style)
		{
			super(parent, items, style);
		}
		
		public void apply()
		{
			fireApplyEditorValue();
			//focusLost();
		}
	}
	
	public CellEditor getCustomCellEditor(Object element, int columnIndex)
	{
		return new TextCellEditor((Composite)viewer.getControl());
	}
	
	public String [] getComboChoices(Object element, int columnIndex)
	{
		return new String[0];
	}

	public abstract Object[] getElements(Object inputObject);
	
	public void inputChanged(Viewer viewer, Object oldInput, Object newInput){}
	
	public abstract Object[] getVisibleElements();
	
	public Object[] getVisibleElements(Object element, boolean expanded)
	{
		return getVisibleElements();
	}
	
	public abstract Object[] getCachedElements();
	
	public abstract Object[] getCachedVisibleElements();
	
	public abstract int getRow(Object element);
	
	public int getColumn(String property)
	{
		for (int i=0; i<viewer.getColumnProperties().length; i++)
			if (property.equals(viewer.getColumnProperties()[i]))
				return i;

		return -1;
	}
	
	public abstract int getColumn(Point p);
	
	public abstract Object getElement(Point p);
	
	private Image getCachedImage(Object element, int columnIndex, RGB rgb)
	{
		Image img = null;
		
		Hashtable<Integer,Image> images = cachedImages.get(element);
		if (images != null)
		{
			img = images.get(new Integer(columnIndex));
		}
		
		if (img == null)
		{
			ImageData id = createColorImage(rgb);
			img = new Image(getDisplay(), id, id.getTransparencyMask());
			
			//System.out.println("Created new Image for " + element.hashCode() + " (col:" + columnIndex + ")");
			
			if (images == null)
				cachedImages.put(element, images = new Hashtable<Integer, Image>());
			
			images.put(new Integer(columnIndex), img);
		}
		
		return img;
	}
	
	private void disposeCachedImages()
	{
		Enumeration<Object> keys = cachedImages.keys();
		
		Object key;
		Hashtable<Integer, Image> images;
		Enumeration<Integer> columnKeys;
		Integer columnKey;
		Image img;

		while(keys.hasMoreElements())
		{
			images = cachedImages.get(key = keys.nextElement());
			
			columnKeys = images.keys();
			
			while (columnKeys.hasMoreElements())
			{
				img = images.get(columnKey = columnKeys.nextElement());
				img.dispose();
				
				//System.out.println("Disposed Image for " + key.hashCode() + " (col:" + columnKey.intValue() + ")");
			}
			
			images.clear();
		}
		
		cachedImages.clear();
	}
		
	public Image getColumnImage(Object element, int columnIndex)
	{
		int type = getColumnType(element, columnIndex); 
		
		if (type == COLOR || type == COLOR_RGB)
		{
			RGB rgb = getRGBValue(element, columnIndex);
			if (rgb != null)
			{
				return getCachedImage(element, columnIndex, rgb);
				//ImageData id = createColorImage(rgb);
		        //return new Image(viewer.getControl().getDisplay(), id, id.getTransparencyMask());
			}
		}
		else if (type == BOOLEAN)
		{
			Boolean b = getBooleanValue(element, columnIndex);
			
			if (b != null)
			{
				return ScapaUIImageManager.INSTANCE.getImage(b.booleanValue() ? ScapaUIImageManager.IMG_CHECK_ON : ScapaUIImageManager.IMG_CHECK_OFF);
			}
		}
			 

		return null;
	}
		
	public String getColumnText(Object element, int columnIndex)
	{
		switch (getColumnType(element, columnIndex))
		{
			case LABEL:
			case TEXT:
			case FILE:
			case ENC:
			{
				String str = getStringValue(element, columnIndex);
				if (str != null)
					return str;
				break;
			}
			case BOOLEAN:
			case COLOR:
			{
				return "";
			}
			case COLOR_RGB:
			{
				RGB rgb = getRGBValue(element, columnIndex);
				if (rgb != null)
					return "(" + rgb.red + "," + rgb.blue + "," + rgb.green + ")";
				break;
			}
			case CHOICE:
			{
				Integer index = getIntegerValue(element, columnIndex);
				if (index != null)
				{
					try
					{
						return getComboChoices(element, columnIndex)[index.intValue()];
					}
					catch (ArrayIndexOutOfBoundsException e)
					{
						e.printStackTrace();
					}
				}
				break;
			}
			case INTEGER:
			{
				Integer value = getIntegerValue(element, columnIndex);
				if (value != null)
					return value.toString();
				break;
			}
			case FLOAT:
			{
				Float value = getFloatValue(element, columnIndex);
				if (value != null)
					return value.toString();
				break;
			}
			case DOUBLE:
			{
				Double value = getDoubleValue(element, columnIndex);
				if (value != null)
					return value.toString();
				break;
			}
			case SECURE_TEXT:
			{
				String str = getStringValue(element, columnIndex);
				if (str != null)
				{
					char [] chars = new char[str.length()];
					for (int i=0; i<chars.length; i++)
						chars[i] = '*';
					
					return new String(chars);
				}
					
				break;
			}
			case CUSTOM:
			{
				Object value = getCustomValue(element, columnIndex);
				if (value != null)
					return value.toString();
				break;
			}
				
		}
		
		return null;
	}
	
	public String getFileDialogTitle(Object element, int column)
	{
		return ScapaUIPlugin.getString("SELECT_THING", ScapaUIPlugin.getString("FILE"));
	}
	
	public String [] getFileDialogExtensions(Object element, int column)
	{
		return new String[0];
	}
	
	public String getToolTipTitle(Object element, int column)
	{
		return element.getClass().getName().substring(element.getClass().getName().lastIndexOf('.') + 1);
	}

	public String getToolTipName(Object element, int column)
	{
		return getToolTipTitle(element, column) + " [" + getViewer().getColumnProperties()[column] + "]"; 
	}

	public String getToolTipDescription(Object element, int column)
	{
		return ScapaUIPlugin.getString("NO_THING_AVAILABlE", ScapaUIPlugin.getString("DESCRIPTION"));
	}

	public Object getValue(Object element, String property)
	{
		int column = getColumn(property);
		switch (getColumnType(element, column))
		{
			case LABEL:
			case TEXT:
			case FILE:
			case SECURE_TEXT:
			case ENC:	
				return getStringValue(element, column);
			case CHOICE:
				return getIntegerValue(element, column);
			case INTEGER:
				return getIntegerValue(element, column).toString();
			case FLOAT:
				return getFloatValue(element, column).toString();
			case DOUBLE:
				return getDoubleValue(element, column).toString();
			case BOOLEAN:
				return getBooleanValue(element, column);
			case COLOR:
			case COLOR_RGB:
				return getRGBValue(element,column);
			case CUSTOM:
				return getCustomValue(element, column);
			default:
				return null;
		}
	}
		
	public boolean canModify(Object element, String property) 
	{
		int column = getColumn(property);	// Treeble columns must have unique titles for generic element-editing to work (hint: blank strings of different lengths will work). 
		
		int possibleNewType = getColumnType(element, column);
		if (possibleNewType != columnTypes[column])
		{
			columnTypes[column] = possibleNewType;
			setColumnTypes(columnTypes);
		}
		
		if (columnTypes[column] == CUSTOM)
			setColumnEditor(getCustomCellEditor(element, column), column);

		if (columnTypes[column] == CHOICE)
			((ComboBoxCellEditor)viewer.getCellEditors()[column]).setItems(getComboChoices(element, column));
		
		if (columnTypes[column] == FILE)
		{
			try
			{
				((FileTextCellEditor)viewer.getCellEditors()[column]).setFileDialogTitle(getFileDialogTitle(element, column));
				((FileTextCellEditor)viewer.getCellEditors()[column]).setFileDialogExtensions(getFileDialogExtensions(element, column));
			}
			catch (Throwable t)
			{
				t.printStackTrace();
			}
		}
		
		switch (columnTypes[column])
		{
			case LABEL:
				return false;
			case TEXT:
			case FILE:
			case SECURE_TEXT:
			case ENC:
				return getStringValue(element, column) != null;
			case INTEGER:
			case CHOICE:
				return getIntegerValue(element, column) != null;
			case BOOLEAN:
				return getBooleanValue(element, column) != null;				
			case FLOAT:
				return getFloatValue(element, column) != null;
			case DOUBLE:
				return getDoubleValue(element, column) != null;
			case COLOR:
			case COLOR_RGB:		
				return getRGBValue(element, column) != null;
			case CUSTOM:
				return getCustomValue(element, column) != null;
			default:
				return false;
		}			
	}
	
	protected int getColumnType(Object element, int column)
	{
		return columnTypes[column];
	}
	
	public void modify(Object element, String property, Object value)
	{
		int column = getColumn(property);
		
		if (element != null)
		{
			Object modelElement = ((Item)element).getData();
			
			try
			{
				switch (columnTypes[column])
				{
					case LABEL:
					case TEXT:
					case FILE:
					case SECURE_TEXT:
					case ENC:
						setStringValue(modelElement, column, (String)value);
						break;
					case INTEGER:
						try
						{
							setIntegerValue(modelElement, column, new Integer((String)value));
						}
						catch (Exception e){}
						break;
					case CHOICE:
						setIntegerValue(modelElement, column, (Integer)value);
						break;					
					case BOOLEAN:
						setBooleanValue(modelElement, column, (Boolean)value);
						break;					
					case FLOAT:
						try
						{
							setFloatValue(modelElement, column, new Float((String)value));
						}
						catch (Exception e){}
						break;
					case DOUBLE:
						try
						{
							setDoubleValue(modelElement, column, new Double((String)value));
						}
						catch (Exception e){}
						break;
					case COLOR:
					case COLOR_RGB:					
						setRGBValue(modelElement, column, (RGB)value);
						break;					
					case CUSTOM:
						if (value != null)
							setCustomValue(modelElement,column, value);
					default:
						break;
				}
				viewer.update(modelElement, null);
			}
			catch (InvalidTreeTableValueException e)
			{
				MessageDialog.openError(getShell(), "Cannot Update Value", "Could not change " + property + " value.\n\n" + e.getClass().getName() + "\n" + e.getMessage());
			}
		}
	}
	
	public String getStringValue(Object element, int column)
	{
		return null;
	}
	
	public Float getFloatValue(Object element, int column)
	{
		return null;
	}
	
	public Double getDoubleValue(Object element, int column)
	{
		return null;
	}

	public Boolean getBooleanValue(Object element, int column)
	{
		return null;
	}
	
	public Integer getIntegerValue(Object element, int column)
	{
		return null;
	}
	
	public RGB getRGBValue(Object element, int column)
	{
		return null;
	}
	
	public Object getCustomValue(Object element, int column)
	{
		return null;
	}

	public void setStringValue(Object element, int column, String newValue) throws InvalidTreeTableValueException
	{}
	
	public void setFloatValue(Object element, int column, Float newValue) throws InvalidTreeTableValueException
	{}
	
	public void setDoubleValue(Object element, int column, Double newValue) throws InvalidTreeTableValueException
	{}

	public void setBooleanValue(Object element, int column, Boolean newValue) throws InvalidTreeTableValueException
	{}
		
	public void setIntegerValue(Object element, int column, Integer newValue) throws InvalidTreeTableValueException
	{}

	/**
	 * Sub-classes must call this method within their own sub-implementation (to clear the Treeble's image cache and force the next getRGBValue call to create a new image in the cache). 
	 */
	public void setRGBValue(Object element, int column, RGB rgb) throws InvalidTreeTableValueException
	{
		if (cachedImages != null)
		{
			Hashtable<Integer,Image> images = cachedImages.get(element);
			if (images != null)
			{
				Integer columnKey = new Integer(column);
				Image img = images.get(columnKey);
				
				if (img != null)
				{
					img.dispose();
					images.remove(columnKey);
				}
			}
		}
	}

	public void setCustomValue(Object element, int column, Object newValue) throws InvalidTreeTableValueException
	{}
	
	public void addListener(ILabelProviderListener listener){}
	
	public void removeListener(ILabelProviderListener listener){}
		
	public boolean isLabelProperty(Object element, String property){return false;}
		
	protected void addTreebleListeners()
	{
		try
		{
			getViewer().getControl().addControlListener(this);
			//getViewer().getControl().addListener(SWT.MouseHover, new ToolTipMouseListener(this));
		}
		catch (Exception e){}
	}

	protected void removeTreebleListeners()
	{
		try
		{
			getViewer().getControl().removeControlListener(this);
			//getViewer().getControl().removeListener(SWT.MouseHover, new ToolTipMouseListener(this));
		}
		catch (Exception e){}
	}

	public void controlMoved(ControlEvent event){}
	
	public void controlResized(ControlEvent event)
	{
		int userColumn = -1;
		
		if (event.getSource() instanceof Item)
		{
			for (int i=0; i<this.getColumnNames().length && userColumn == -1; i++)
				if (this.getColumn(i) == event.getSource())
					userColumn = i;
		}
		
		layoutManager.layout(userColumn);
	}
	
	class FileDialogCellEditor extends DialogCellEditor
	{
		public FileDialogCellEditor(Composite parent) 
		{
			super(parent, SWT.NONE);
		}
		
		protected Object openDialogBox(Control cellEditorWindow)
		{
			try
			{
				return FileSelection.chooseLocalFile(cellEditorWindow.getShell(), null, "File", new String[0], new File((String)getValue())).getPath();
			}
			catch (Exception e)
			{
				return null;
			}
		}
	}
	
    private ImageData createColorImage(RGB color)
    {
        GC gc = new GC(viewer.getControl());
        FontMetrics fm = gc.getFontMetrics();
        int size = fm.getAscent();
        gc.dispose();

        int indent = 6;
        int extent = 16;
        
        if (getViewer() instanceof TableViewer)
        	extent = (((TableViewer)getViewer()).getTable()).getItemHeight() - 1;
        else if (getViewer() instanceof TreeViewer)
        	extent = (((TreeViewer)getViewer()).getTree()).getItemHeight() - 1;

        if (size > extent)
			size = extent;

        int width = indent + size;
        int height = extent;

        int xoffset = indent;
        int yoffset = (height - size) / 2;

        RGB black = new RGB(0, 0, 0);
        PaletteData dataPalette = new PaletteData(new RGB[] { black, black,
                color });
        ImageData data = new ImageData(width, height, 4, dataPalette);
        data.transparentPixel = 0;

        int end = size - 1;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                if (x == 0 || y == 0 || x == end || y == end) {
					data.setPixel(x + xoffset, y + yoffset, 1);
				} else {
					data.setPixel(x + xoffset, y + yoffset, 2);
				}
            }
        }

        return data;
    }
    
	public void enablePopupMenu()
	{	
		popupMenuManager = new MenuManager();
		IMenuListener listener = new IMenuListener()
		{
			public void menuAboutToShow(IMenuManager menuManager)
			{
				fillContextMenu(menuManager);
			}
		};
		popupMenuManager.addMenuListener(listener);
		popupMenuManager.setRemoveAllWhenShown(true);
		Menu menu = popupMenuManager.createContextMenu(viewer.getControl());
		viewer.getControl().setMenu(menu);
	}
	
	public void fillContextMenu(IMenuManager manager)
	{
		fillContributionManager(manager);
	}
	
	public void fillContributionManager(IContributionManager manager)
	{
		//manager.add(new ExportAction(this));
	}
	
	public void exportCellContentsToFile()
	{
		(new ExportAction(this)).run();
	}

	class ShowAction extends Action
	{
		public ShowAction()
		{
			super("Show plaintext when editing", Action.AS_CHECK_BOX);
			
			setChecked(getShowDecrypted());
		}
		
		public void run()
		{
			setShowDecrypted(isChecked());
		}
	}
	
	public boolean getShowDecrypted()
	{
		return showDecrypted;
	}

	public void setShowDecrypted(boolean showDecrypted)
	{
		CellEditor[] cellEditors = viewer.getCellEditors();
		
		for (int i=0; i<cellEditors.length; i++)
			if (cellEditors[i] instanceof PwdCellEditor)
				cellEditors[i] = new PwdCellEditor((Composite)viewer.getControl(), this, showDecrypted);
		
		this.showDecrypted = showDecrypted;
	}
	
	public void selectionChanged(SelectionChangedEvent event)
	{
		setSelectedNode();
		getSettings().save();
	}
	
	protected String getCurrentModelIdentifier()
	{
		return "default";
	}
	
	public static String getNodeId(String id)
	{
		if (id.indexOf(ITEM_INDEX_PREFIX) >= 0)
			return id.substring(0, id.lastIndexOf(ITEM_INDEX_PREFIX));
		else
			return id;
	}
	
	public static int getNodeIndex(String id)
	{
		if (id.indexOf(ITEM_INDEX_PREFIX) >= 0)
		{
			try
			{
				return Integer.parseInt(id.substring(id.lastIndexOf(ITEM_INDEX_PREFIX) + ITEM_INDEX_PREFIX.length(), id.length() - 1)); 
			}
			catch (Exception ignored){}
		}
		
		return 0;
	}
	
	protected boolean nodeEqualsId(Item item, String id)
	{
		return item.getText().equals(id);
	}
	
	protected Object getModelElementFromID(String id, Item [] items)
	{
		if (items.length > 0)
		{
			String nodeText = getNodeId(id);
			int nodeIndex = getNodeIndex(id);
			
			Item lastCandidate = null;
			
			for (int i=0; i<items.length; i++)
				if (nodeEqualsId(items[i], nodeText) || nodeText.equals("*"))
				{
					lastCandidate = items[i];
					
					if (nodeIndex == 0 || nodeText.equals("*"))
						return items[i].getData();
					else
						nodeIndex--;
				}
			
			if (lastCandidate != null)
				return lastCandidate.getData();
		}
		
		return null;
	}
	
	class TableAdapterEditorActivationListener extends ColumnViewerEditorActivationListener
	{
		// Just before a cell editor is activated, we can block it (or otherwise handle it) here, if there's some decryption issue 
		public void beforeEditorActivated(ColumnViewerEditorActivationEvent event)
		{
			Object src = event.getSource();

			if (src instanceof ViewerCell)
			{
				ViewerCell cell = (ViewerCell)src;
				Object element = cell.getElement();
				int columnIndex = cell.getColumnIndex();
				
				if (getColumnType(element, columnIndex) == ENC)
				{
					String blockingMsg = getEncryptionBlockingMsg();
					
					if (Utilities.isBlank(blockingMsg))
					{
						boolean decryptionFailed = false;
						String decryptionFailureMsg = null;
				
						try
						{
							String enc = (String)getValue(element, viewer.getColumnProperties()[columnIndex].toString());
							
							if (!Utilities.isBlank(scapaDecrypt(enc)) || Utilities.isBlank(enc))	// Note: we still call scapaDecrypt even if enc is the empty-string - just to invoke the appropriate Exceptions
							{
								// Success
								decryptionFailed = false;
								decryptionFailureMsg = null;
							}
							else
							{
								decryptionFailed = true;
								decryptionFailureMsg = "Decrypted text is empty-string";
							}
						}
						catch (Exception e)	// Other exceptions mean that cryptographic functions are not available for whatever reason.
						{
							decryptionFailed = true;
							decryptionFailureMsg = e.getMessage();
						}
						
						if (decryptionFailed)
						{
							// With an actual decryption failure, we offer to overwrite the un-decryptable (i.e. invalid) value with the empty-string
							if (MessageDialog.openConfirm(getShell(), "Cell Editor Activation", "Decryption Failed\n\n" + decryptionFailureMsg + "\n\nContinue with empty-string value?"))
							{
								try
								{
									setStringValue(element, columnIndex, "");
									cell.setText("");
								}
								catch (Exception ee)
								{
									MessageDialog.openError(getShell(), "Cell Editor Activation Blocked", "Unexpected " + ee.getClass().getSimpleName() + " setting value to empty-string on object: " + element.getClass().getSimpleName() + ".\n\n" + ee.getMessage());
									event.cancel = true;
								}
							}
							else
								event.cancel = true;
						}
					}
					else	
					{
						MessageDialog.openError(getShell(), "Cell Editor Activation Blocked", blockingMsg);
						event.cancel = true;
					}
				}
			}
		}

		// No need for us to do anything at the other stages of cell-editor-activation
		public void afterEditorActivated(ColumnViewerEditorActivationEvent event){}
		public void beforeEditorDeactivated(ColumnViewerEditorDeactivationEvent event){}
		public void afterEditorDeactivated(ColumnViewerEditorDeactivationEvent event){}
	}

	
	// Subclasses that use the ENC column-type should override these 3 methods; getEncryptionBlockingMsg, scapaEncrypt and scapaDecrypt.
	public String getEncryptionBlockingMsg()	// Subclasses should return null to indicate that encryption services are available
	{
		return "Access to encryption services is not enabled for this object (" + getClass().getSimpleName() + ")";
	}
	public String scapaEncrypt(String plainText) throws TEMUseageException
	{
		return plainText;
	}
	public String scapaDecrypt(String encrypted) throws TEMUseageException
	{
		return encrypted;
	}
	
	void disposeCellEditors()
	{
		if (viewer != null)
		{
			CellEditor [] editors = viewer.getCellEditors();
			
			if (editors != null)
				for (int i=0; i<editors.length; i++)
					if (editors[i] != null)
						editors[i].dispose();
		}
	}
	
	public void dispose()
	{
		disposeCellEditors();
		
		disposeCachedImages();
		
		super.dispose();
	}
}

