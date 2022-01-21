package com.scapatech.ui.iui.model.adapter;

import java.util.Hashtable;

import org.w3c.dom.Element;

public abstract class DomNodeNames
{
	public static final String CHOREOGRAPHY_DOM_NODE_NAME = "choreography";
	
	public static final String BPEL_FILE_DOM_NODE_NAME = "bpel_file";
	public static final String PLACEHOLDER_BPEL_FILE_DOM_NODE_NAME = "placeholder";
	public static final String RECONVERGER_BPEL_FILE_DOM_NODE_NAME = "reconverger";
	public static final String LOOP_BPEL_FILE_DOM_NODE_NAME = "loop";
	public static final String ENDLOOP_BPEL_FILE_DOM_NODE_NAME = "endloop";
	public static final String CONCURRENCY_POOL_BPEL_FILE_DOM_NODE_NAME = "concurrency_pool";
	public static final String END_CONCURRENCY_POOL_BPEL_FILE_DOM_NODE_NAME = "end_concurrency_pool";
	public static final String THROUGHPUT_POOL_BPEL_FILE_DOM_NODE_NAME = "throughput_pool";
	public static final String END_THROUGHPUT_POOL_BPEL_FILE_DOM_NODE_NAME = "end_throughput_pool";
	public static final String SCOPE_BPEL_FILE_DOM_NODE_NAME = "scope";
	public static final String ENDSCOPE_BPEL_FILE_DOM_NODE_NAME = "endscope";
	public static final String ROLLBACK_BPEL_FILE_DOM_NODE_NAME = "rollback";
	public static final String CATCHER_BPEL_FILE_DOM_NODE_NAME = "catcher";
	public static final String SHORTCUT_BPEL_FILE_DOM_NODE_NAME = "shortcut";
	public static final String CONNECTION_DOM_NODE_NAME = "connection";
	public static final String PARTNER_LINK_DOM_NODE_NAME = "partner_link";
	public static final String GROUP_DOM_NODE_NAME = "group";

	public static final String RUNTIME_CHOREOGRAPHY_DOM_NODE_NAME = "runtime_choreography";
	public static final String RUNTIME_BPEL_FILE_DOM_NODE_NAME = "runtime_bpel_file";
	public static final String RUNTIME_PARTNER_LINK_DOM_NODE_NAME = "runtime_partner_link";
	
	public static final String NAMEABLE_DOM_NODE_NAME = "name";
	public static final String LOCATEABLE_DOM_NODE_NAME = "location";
	public static final String REFERENCEABLE_DOM_NODE_NAME = "anchor";
	public static final String VARIABLES_DOM_NODE_NAME = "variables";
	public static final String VARIABLE_DOM_NODE_NAME = "variable";
	
	public static final String VISUALISATION_PREFS_DOM_NODE_NAME 	= "visualisation";
	public static final String METRIC_PREFS_DOM_NODE_NAME 			= "metric";
	public static final String YSLIDER_PREFS_DOM_NODE_NAME 			= "vertical_slider";
	public static final String XSLIDER_PREFS_DOM_NODE_NAME 			= "horizontal_slider";
	
	private static final Hashtable dom2Class = new Hashtable();
	
	static
	{
		dom2Class.put(CHOREOGRAPHY_DOM_NODE_NAME, ChoreographyElement.class);
		
		/*
		dom2Class.put(BPEL_FILE_DOM_NODE_NAME, EditableBPELFileElement.class);
		dom2Class.put(PLACEHOLDER_BPEL_FILE_DOM_NODE_NAME, RunnablePlaceholderBPELFileElement.class);
		dom2Class.put(RECONVERGER_BPEL_FILE_DOM_NODE_NAME, ReconvergerBPELFileElement.class);
		dom2Class.put(LOOP_BPEL_FILE_DOM_NODE_NAME, StartScopeBPELFileElement.class);
		dom2Class.put(ENDLOOP_BPEL_FILE_DOM_NODE_NAME, EndScopeBPELFileElement.class);
		dom2Class.put(CONCURRENCY_POOL_BPEL_FILE_DOM_NODE_NAME, StartScopeBPELFileElement.class);
		dom2Class.put(END_CONCURRENCY_POOL_BPEL_FILE_DOM_NODE_NAME, EndScopeBPELFileElement.class);
		dom2Class.put(THROUGHPUT_POOL_BPEL_FILE_DOM_NODE_NAME, StartScopeBPELFileElement.class);
		dom2Class.put(END_THROUGHPUT_POOL_BPEL_FILE_DOM_NODE_NAME, EndScopeBPELFileElement.class);
		dom2Class.put(SCOPE_BPEL_FILE_DOM_NODE_NAME, StartScopeBPELFileElement.class);
		dom2Class.put(ENDSCOPE_BPEL_FILE_DOM_NODE_NAME, EndScopeBPELFileElement.class);
		dom2Class.put(ROLLBACK_BPEL_FILE_DOM_NODE_NAME, RollbackBPELFileElement.class);
		dom2Class.put(CATCHER_BPEL_FILE_DOM_NODE_NAME, CatcherBPELFileElement.class);
		dom2Class.put(SHORTCUT_BPEL_FILE_DOM_NODE_NAME, ShortcutBPELFileElement.class);
		dom2Class.put(CONNECTION_DOM_NODE_NAME, ConnectionElement.class);
		dom2Class.put(PARTNER_LINK_DOM_NODE_NAME, PartnerLinkElement.class);
		
		dom2Class.put(GROUP_DOM_NODE_NAME, GroupElement.class);
		
		dom2Class.put(RUNTIME_CHOREOGRAPHY_DOM_NODE_NAME, RuntimeChoreographyElement.class);
		dom2Class.put(RUNTIME_BPEL_FILE_DOM_NODE_NAME, RuntimeBPELFileElement.class);
		dom2Class.put(RUNTIME_PARTNER_LINK_DOM_NODE_NAME, RuntimePartnerLinkElement.class);
		*/

		dom2Class.put(NAMEABLE_DOM_NODE_NAME, NameableAdapter.class);
		dom2Class.put(LOCATEABLE_DOM_NODE_NAME, LocateableAdapter.class);
		dom2Class.put(REFERENCEABLE_DOM_NODE_NAME, ConnectableAdapter.class);
	}
	
	public static final Object constructFromElement(Element element) throws Exception
	{
		try
		{
			Class clazz = (Class)dom2Class.get(element.getNodeName());
			
			if (clazz != null)
			{
				Object instance = clazz.newInstance();
				
				/*
				if (instance instanceof StartScopeBPELFileElement)
					((StartScopeBPELFileElement)instance).instantiateFromType(element.getNodeName());
				else if (instance instanceof EndScopeBPELFileElement)
					((EndScopeBPELFileElement)instance).instantiateFromType(element.getNodeName());
				*/
				
				if (instance instanceof ChoreographableModelElement)
				{
					((ChoreographableModelElement)instance).setDomElement(element);
				}
				return instance;
			}
		}
		catch (InstantiationException e){}
		catch (IllegalAccessException e){}
		return null;
	}
}