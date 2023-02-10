 /*
 *	This program creates a a table in the preference pages of a eclipse workspace
 *	and populates it with preferences from the web.properties file.  this 
 *	preference Store can be changed by the user while the user is running Scapa 
 *	stress test.  The user can also restore the original preferences that scapa 
 *	comes with.  Extra functionality may be implemented in the future with a 
 *	help button and some of the less relevant properties assigned into an advanced
 * dialog box
 * 
 * Created on 22-Jun-2004
 *
 * William Kane
 *
 */
package com.scapatech.web.prefpage;

import java.util.ArrayList;

import org.eclipse.core.runtime.IAdaptable;
import org.eclipse.jface.preference.PreferencePage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.TabFolder;
import org.eclipse.swt.widgets.TabItem;
import org.eclipse.ui.IWorkbench;
import org.eclipse.ui.IWorkbenchPreferencePage;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.properties.WebPropertyManager;
import com.scapatech.ui.widgets.table.LegacyTableAdapter;

//$$$$$$$$$$$$$$$$$$$$$$$$ Main PrefTest Class $$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$
public class PrefTest extends PreferencePage implements IWorkbenchPreferencePage 
{
	public ArrayList myDataModel = new ArrayList();				//a new arraylist to be populated
	public ArrayList advancedDataModel = new ArrayList();
	String error = "Not a Property";							//Random error message
	BasicPropertiesTable basicPropertiesTable;// Names a new PrefsTable object
	AdvancedPropertiesTable advancedPropertiesTable;
	//attributes	  
	
	
	public Control createContents(Composite parent)
	{		
		for(int a = 0; a < WebPropertyManager.keys.length; a++)
			{
				String key = WebPropertyManager.keys[a];
								
				if (key.equals(WebPropertyManager.GUNZIP_RESPONSES) || key.equals(WebPropertyManager.DEBUG) || key.equals(WebPropertyManager.DEBUG_ERRORS) || key.equals(WebPropertyManager.DEBUG_PROPERTIES) || key.equals(WebPropertyManager.DEBUG_LOG_FILE_PER_CONNECTION) || key.equals(WebPropertyManager.CLIENT_AUTHENTICATION) || key.equalsIgnoreCase(WebPropertyManager.DEBUG_CAPTURE_TO_FILE) || key.equalsIgnoreCase(WebPropertyManager.DEBUG_IMAGES) || key.equalsIgnoreCase(WebPropertyManager.BACKCHANNEL_API) || key.equalsIgnoreCase(WebPropertyManager.AUTO_URLENCODE_GETS) || key.equalsIgnoreCase(WebPropertyManager.AUTO_URLENCODE_POSTS) || key.equalsIgnoreCase(WebPropertyManager.AUTO_URLENCODE_COOKIES) || key.equalsIgnoreCase(WebPropertyManager.AUTO_URLENCODE_MINIMAL))
					{
						myDataModel.add(new BooleanProperty(key));
					}
				
				else 
					{
						myDataModel.add(new TextProperty(key));
					}
				
			}
		
		for(int a = 0; a < WebPropertyManager.advancedKeys.length; a++)
		{
			String adkey = WebPropertyManager.advancedKeys[a];
							
			if (adkey.equals(WebPropertyManager.CLIENT_AUTHENTICATION) || adkey.equalsIgnoreCase(WebPropertyManager.BACKCHANNEL_API) || adkey.equalsIgnoreCase(WebPropertyManager.AUTO_URLENCODE_GETS) || adkey.equalsIgnoreCase(WebPropertyManager.AUTO_URLENCODE_POSTS) || adkey.equalsIgnoreCase(WebPropertyManager.AUTO_URLENCODE_COOKIES) || adkey.equalsIgnoreCase(WebPropertyManager.AUTO_URLENCODE_MINIMAL))
				{
					advancedDataModel.add(new BooleanProperty(adkey));
					
				}
			
			else 
				{
					advancedDataModel.add(new TextProperty(adkey));
						}
			
		}
		
		TabFolder tabFolder = new TabFolder(parent, SWT.NONE);

    	TabItem basicPropertiesTabItem = new TabItem(tabFolder, SWT.NONE);
    	basicPropertiesTabItem.setText(TestEditorPlugin.getString("PREFS_BASIC"));
    	basicPropertiesTable = new BasicPropertiesTable(tabFolder);
    	basicPropertiesTabItem.setControl(basicPropertiesTable);
    	
    	
    	TabItem advancedPropertiesTabItem = new TabItem(tabFolder, SWT.NONE);
    	advancedPropertiesTabItem.setText(TestEditorPlugin.getString("PREFS_ADVANCED"));
    	advancedPropertiesTable = new AdvancedPropertiesTable(tabFolder);
    	advancedPropertiesTabItem.setControl(advancedPropertiesTable);
    	
    	return tabFolder;
	}
	
	protected Point doComputeSize()
	{
		if (getControl().getSize().equals(new Point(0,0)))
			getControl().setSize(new Point(getControl().getParent().getClientArea().width - 10, getControl().getParent().getClientArea().height - 10));
		
		return super.doComputeSize();
	}
	
//-------------------------------------------prefTest class-------------------------------------------------

	
//��������������������Prefs Table Class ������������������������������������������
	/* this class constructs the table seen in the Preferences window when it is opened up in a workspace
	 * @author jim
	 */
	
	public class BasicPropertiesTable extends LegacyTableAdapter
	{
		
		public BasicPropertiesTable(Composite parent)
		{
			super(parent);
			setColumnNames(new String[]{"Preferences", "Settings"});
			setColumnTypes(new int[]{LABEL, TEXT});
			autoSizeOnContents = new boolean[]{true,false};
			columnExpands = new boolean[]{false, true};
			configure();
			
		}
		
		
		public Object[] getElements(Object inputObject) 
		{
			return myDataModel.toArray();
		}
		
		
		protected int getColumnType(Object element, int column)
		{
			if (column == 0)
			{
				return LABEL;
			}
			
			if (column == 1)
			{
				// Column one, check element type;
				if (element instanceof BooleanProperty)
					return BOOLEAN;
				if (element instanceof TextProperty)
					return TEXT;
			}
			// default return below
			return TEXT;
			
		}
		
		public String getColumnText(Object element, int columnIndex)
		{
			if (element instanceof Property)
			{
				Property prop = (Property)element;
				
				switch (columnIndex)
				{
					case 0:
						return TestEditorPlugin.getString(prop.getName());
						//return prop.getName();
					case 1:
						if (element instanceof TextProperty)
						{
							return (String)prop.getValue();
						}
						else if (element instanceof BooleanProperty)
						{
							return 

((Boolean)prop.getValue()).toString();
						}
						return (String) prop.value;
					//default: return null;
						
				}
				return "";
			}
			
			else{
				TestEditorPlugin.DBG.warning("Element is not a Propery");
				return error;
			}//end if
		}
		
		public Object getValue(Object element, String property)
		{
			if (getColumn(property) == 1)
			{
				if (element instanceof BooleanProperty)
				{
					return ((BooleanProperty)element).getValue();
				}
			}
			return super.getValue(element, property);
		}
		
		
		public void valueChanged(Object element, int column, Boolean value)
		{
			//.out.println("Boolean Value Changed col:"+column+"value:"+value);			
			if (element instanceof BooleanProperty)
			{
				((BooleanProperty) element).setValue(value);
			}
		}
		
		public void valueChanged(Object element, int columnIndex, String newValue)
		{
			if (element instanceof TextProperty)
			{
				Property prop = (Property)element;
				
				switch (columnIndex)
				{
					case 1:
						prop.setValue(newValue);
				}
			}
			TestEditorPlugin.DBG.warning("Element is not a Propery");
		}
	}
// ----------------------------preference table class------------------------
	public class AdvancedPropertiesTable extends LegacyTableAdapter{
		public AdvancedPropertiesTable(Composite parent)
		{
			super(parent);
			setColumnNames(new String[]{TestEditorPlugin.getString("PREFS_ADVANCED_PREFS"), TestEditorPlugin.getString("PREFS_ADVANCED_SET")});
			setColumnTypes(new int[]{LABEL, TEXT});
			autoSizeOnContents = new boolean[]{true,false};
			columnExpands = new boolean[]{false, true};
			configure();
			
		}
		
		
		public Object[] getElements(Object inputObject) 
		{
			return advancedDataModel.toArray();
		}
		
		
		protected int getColumnType(Object element, int column)
		{
			if (column == 0)
			{
				return LABEL;
			}
			
			if (column == 1)
			{
				// Column one, check element type;
				if (element instanceof BooleanProperty)
					return BOOLEAN;
				if (element instanceof TextProperty)
					return TEXT;
			}
			// default return below
			return TEXT;
			
		}
		
		public String getColumnText(Object element, int columnIndex)
		{
			if (element instanceof Property)
			{
				Property prop = (Property)element;
				
				switch (columnIndex)
				{
					case 0:
						return TestEditorPlugin.getString(prop.getName());
						//return prop.getName();
					case 1:
						if (element instanceof TextProperty)
						{
							return (String)prop.getValue();
						}
						else if (element instanceof BooleanProperty)
						{
							return 

((Boolean)prop.getValue()).toString();
						}
						return (String) prop.value;
					//default: return null;
						
				}
				return "";
			}
			
			else{
				TestEditorPlugin.DBG.warning("Element is not a Propery");
				return error;
			}//end if
		}
		
		public Object getValue(Object element, String property)
		{
			if (getColumn(property) == 1)
			{
				if (element instanceof BooleanProperty)
				{
					return ((BooleanProperty)element).getValue();
				}
			}
			return super.getValue(element, property);
		}
		
		
		public void valueChanged(Object element, int column, Boolean value)
		{
			//.out.println("Boolean Value Changed col:"+column+"value:"+value);			
			if (element instanceof BooleanProperty)
			{
				((BooleanProperty) element).setValue(value);
			}
		}
		
		public void valueChanged(Object element, int columnIndex, String newValue)
		{
			if (element instanceof TextProperty)
			{
				Property prop = (Property)element;
				
				switch (columnIndex)
				{
					case 1:
						prop.setValue(newValue);
				}
			}
			TestEditorPlugin.DBG.warning("Element is not a Propery");
		}
	}
	
	
//	--------------------Abstract Property class--------------------------	
/*This is the abstract class Property.  My concrete classes for Boolean and Text Property 
 * the class will name attributes for an object name, and objects value and make a new preference store.
 * */
	
	public abstract class Property
	{
		String name;
		Object value;
		
		public Property(String name)
		{
			this.name = name;
		}

		public String getName()
		{
			return name;
		}

		public void setName(String name)
		{
			this.name = name;
		}
		
		public Object getValue()
		{
			return value;
		}
		
		public void setValue(Object value)
		{
			this.value = value;
		}
		
		public void store()
		{
		}
		
		public void load()
		{
		}
		
		public void loadDefaults()
		{
		}

		/**
		 * @return
		 */
		public boolean performOk() 
		{
			return false;
		}
	}
//------------------abstract property class ends------------------------------------------	

	
	
//****************************Boolean class**********************************************
/*This class is a specialisation of the propertys class, the field of this properties class
 * will return a boolean field, it can be true or false and the user will click on it so it becomes
 * one or the other
 * 
 * Jim Kane 05/07/04
 * */
	public class BooleanProperty extends Property
	{
		//Boolean value = TRUE;
		public BooleanProperty(String name)
		{
			super(name);
			load();
		}
		
		public void load()
		{
			value =new Boolean( TestEditorPlugin.getDefault().getPreferenceStore().getBoolean(name));
		}
		
		public void store()
		{
			TestEditorPlugin.getDefault().getPreferenceStore().setValue(name, ((Boolean)value).booleanValue());
		}	
				
		public void loadDefaults()
		{			
			value = new Boolean((TestEditorPlugin.getDefault().getPreferenceStore()).getDefaultBoolean(name));
		}
					
	}
//************************Boolean Property Class ends*********************************

	
//%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%  TextProperty class%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
	/*this is a class of the type Property, it has a key and a data field of the type textField
	 * 
	 * @author jim
	 *
	 */
	
	public class TextProperty extends Property
	{
		public TextProperty(String name)
		{
			super(name);
			load();
		}
		
		public void load()
		{
			value = TestEditorPlugin.getDefault().getPreferenceStore().getString(name);
		}

		public void store()
		{
			TestEditorPlugin.getDefault().getPreferenceStore().setValue(name,((String)value));
		}

		public void loadDefaults()
		{
		value = new String(TestEditorPlugin.getDefault().getPreferenceStore().getDefaultString(name));
		}
	}
	
//%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
	public IAdaptable getElement() 
	{
		return null;
	}

	public void setElement(IAdaptable element) 
	{
	}

	
	public void init(IWorkbench workbench) 
	{
		setPreferenceStore (TestEditorPlugin.getDefault().getPreferenceStore());
	}
	
	protected void performDefaults()
	{
		for(int i = 0; i < myDataModel.size(); i++ )
		{
			Property p = (Property)myDataModel.get(i);
			p.loadDefaults();	
		}
		
		basicPropertiesTable.getViewer().refresh();
		
		for(int i = 0; i < advancedDataModel.size(); i++ )
		{
			Property p = (Property)advancedDataModel.get(i);
			p.loadDefaults();	
		}
		
		advancedPropertiesTable.getViewer().refresh();
	}			
	
	
	public boolean performOk()
	{
		for(int i = 0; i < myDataModel.size(); i++ )
		{
			Property p = (Property)myDataModel.get(i);
			p.store();
		}
		
		for(int i = 0; i < advancedDataModel.size(); i++ )
		{
			Property p = (Property)advancedDataModel.get(i);
			p.store();
		}
		
		return super.performOk();
	}

	public void getStore(String str)
	{
		
		str = (TestEditorPlugin.getDefault().getPreferenceStore()).toString();
		//return str;
	}
	
}

