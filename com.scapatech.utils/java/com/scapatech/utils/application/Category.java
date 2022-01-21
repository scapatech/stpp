package com.scapatech.utils.application;

import java.util.ArrayList;
import java.util.List;

import com.scapatech.sdom.ElmtVal;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.document.DocumentHelper;

public class Category
{
	String id;
	String name;
	String description;
    Category parent;
    
    Application application;
    
    ArrayList<String> describes;
    
    ArrayList<Category> subCategories = new ArrayList<Category>();
    ArrayList<String> methodNames = new ArrayList<String>();
    
    String deprecated;
    boolean noop;
    
	public Category(Application application)
	{
		id = "";
		name = "";
		description = "";
		describes = new ArrayList<String>();
		deprecated = null;
		noop = false;
		
		this.application = application;
	}
	
	public Category(String id, String name, String description, ArrayList<String> describes, String deprecated, boolean noop)
	{
		this.id = id;
		this.name = name;
		this.description = description;
		this.describes = describes;
		this.deprecated = deprecated;
		this.noop = noop;
	}
	
    public String getID()
    {
    	return id;
    }
    
	public String getName()
    {
        return name;
    }
    
	public String getDescription()
    {
        return description;
    }
	
	public String getDeprecated()
	{
		return deprecated;
	}
	
	public boolean isDeprecated()
	{
		return deprecated != null;
	}
	
	public boolean isNoop()
	{
		return noop;
	}
	
	public Category getParent()
    {
    	return parent;
    }
    
    public void setParent(Category parent)
    {
    	this.parent = parent;
    }
    
    public Object [] getChildren()
    {
    	Object [] children = new Object[subCategories.size() + methodNames.size()];

    	for (int i=0; i<2; i++)
    	{
    		ArrayList someKids = i==0 ? subCategories : methodNames;
    		int offset = i==0 ? 0 : subCategories.size();
    		
    		for (int j=0; j<someKids.size(); j++)
    			children[j + offset] = someKids.get(j);
    	}
    	
    	return children;
    }
    
    public boolean hasChildren()
    {
    	return subCategories.size() > 0 || methodNames.size() > 0;
    }
    
    public void add(Category category)
    {
    	subCategories.add(category);
    	category.setParent(this);
    }
    
    public void add(com.scapatech.sdom.Element element)
    {
    	String categoryID = Application.getAttributeValue(element, "id").trim();
    	String categoryName = Application.getAttributeValue(element, "name").trim();
    	String parentID = Application.getAttributeValue(element, "parent").trim();
    	
    	String description = categoryName;
    	
    	ArrayList<String> describes = new ArrayList<String>();
    	
    	String deprecated = null;
    	boolean noop = false;

    	try
    	{
    		List l = element.getChildren();
    		
    		if (l != null)
    		{
	    		for (int i=0; i<l.size(); i++)
	    		{
	    			if (l.get(i) instanceof com.scapatech.sdom.Element)
	    			{
	    				if (((com.scapatech.sdom.Element)l.get(i)).getQName().getLocalName().equals("describe"))
	    				{
	    					describes.add(((com.scapatech.sdom.Element)l.get(i)).getElmtVal().getValueString());
	    					
	    					if (i==0)
	    						description = describes.get(i);
	    				}
	    				else if (((com.scapatech.sdom.Element)l.get(i)).getQName().getLocalName().equals("deprecated"))
	    				{
	    					deprecated = ((com.scapatech.sdom.Element)l.get(i)).getElmtVal().getValueString();
	    					noop = Boolean.parseBoolean(Application.getAttributeValue((com.scapatech.sdom.Element)l.get(i), "noop"));
	    				}
	    			}
	    		}
    		}
    	}
    	catch (Exception e)
    	{
    		e.printStackTrace();
    	}
    	

    	/*
    	try
    	{
    		description = ((com.scapatech.sdom.Element)element.getElementsByTagName("describe").get(0)).getElmtVal().getValueString();
    	}
    	catch (Exception e){}
    	*/
    	
    	getCreateCategory(parentID).add(new Category(categoryID, categoryName, description, describes, deprecated, noop));
    }
    
    public void addMethod(String methodName, String categoryID)
    {
    	getCreateCategory(categoryID).addMethod(methodName);
    }
    
    private Category getCreateCategory(String categoryID)
    {
    	Category category = this;
    	
    	if (categoryID != null && categoryID.length() > 0)
    	{
    		category = getCategory(categoryID);
    		
    		if (category == null)
    		{
    			String name = "Category: '" + categoryID + "'";
    			category = new Category(categoryID, name, name + " (Category not found in the Connector's application.xml document)", new ArrayList<String>(), null, false);
    			add(category);
    		}
    	}
    	
    	return category;
    }
    
    public void addMethod(String methodName)
    {
    	methodNames.add(methodName);
    }
    
    public Category getCategory(String id)
    {
    	if (this.id.equals(id))
    		return this;
    	else
    	{
    		Category category = null;

    		for (int i=0; i<subCategories.size() && category == null; i++)
    			category = subCategories.get(i).getCategory(id);
    		
    		return category;
    	}
    }
    
    public Application getApplication()
    {
    	return parent == null ? application : parent.getApplication();
    }
    
    public String [] getDescribes()
    {
    	return describes == null ? new String[0] : describes.toArray(new String[describes.size()]);
    }
    
    public String getHtml()
    {
    	StringBuffer html = new StringBuffer();
    	
    	html.append("<html><body>");
    	
    	String img = noop ? "folder_error.png" : deprecated != null ? "folder_warning.png" : "folder.png";
    	String imagePath = Utilities.enginePath(Utilities.stdPath("icons/full/core/" + img));
    	imagePath = imagePath.replaceAll("com.scapatech.hyades.core", "com.scapatech.testeditor");
    	
    	html.append("<div id=\"api_image\" style=\"width:20; float:left\">");
    	html.append("<img src=\"file:///" + imagePath + "\" />");        	
    	html.append("</div>");

    	html.append("<div id=\"header\">");
    	html.append("<h2>" + name + "</h2>");
    	html.append("</div>");
    	
    	//html.append("<h2>" + name + "</h2>");
    	
    	if (describes != null)
    		for (int i=0; i<describes.size(); i++)
    		{
    			html.append("<p>" + DocumentHelper.escapeUnicode(describes.get(i), true) + "</p>");
    			
    			if (i==0 && deprecated != null)
	        	{
	        		if (noop)
	        			html.append("<p><b style=\"color:red\">NB: All API calls in this section are un-supported (they will fail if invoked)." + (deprecated.equals("") ? "" : ("<br><br>" + deprecated)) + "</b></p>");
	        		else
	        			html.append("<p><b style=\"color:darkorange\">NB: All API calls in this section are deprecated. " + (deprecated.equals("") ? "" : ("<br><br>" + deprecated)) + "</b></p>");
	        	}
    		}
    	
    	if (parent != null && parent.parent == null && this == parent.subCategories.get(0))	// Document collators and mediators in the first Category child of the (unshown) root Category, for now...
    	{
    		Application app = getApplication();
    		
    		if (app.collators.size() > 0)
    			html.append(getSubInvokersHtml("Collator", "Collators construct new Tasks from scratch, typically by intercepting some real-user activity and storing it as the Task.", app.collators));
    		
    		if (app.mediators.size() > 0)
    			html.append(getSubInvokersHtml("Mediator", "Mediators transform existing Tasks in some useful way, reducing the need to perform certain common transformations manually.", app.mediators));
    	}
    	
    	html.append("</body></html>");

		return html.toString();
    }
    
    String getSubInvokersHtml(String title, String description, ArrayList subInvokers)
    {
    	StringBuffer html = new StringBuffer("<h3>" + title + "s</h3>");
    	
    	html.append("<p>" + description + "</p>");
    	
		if (subInvokers.size() == 0)
			html.append("<p><i>None</i></p>");
		else
		{
    		html.append("<table style=\"width:100%;border:0\" border=\"0\">");
    		
			html.append("<tr align=\"left\" style=\"color: blue\">");
			html.append("<th nowrap=\"nowrap\" width=\"50%\">" + title + "</th>");
			html.append("<th width=\"50%\" nowrap=\"nowrap\">Default Parameters</th>");
			html.append("</tr>");
			
			for (int i=0; i<subInvokers.size(); i++)
			{
				SubInvoker subInvoker = ((SubInvoker)subInvokers.get(i));
				
				String cls = subInvoker.getInvokeClass();
				String name = subInvoker.getName();
				String id = subInvoker.getId();
				
				if (name == null || name.equals(""))
					name = cls;
				
				if (id == null || id.equals(""))
					id = name;
				
				if (id.equals("com.scapatech.web.mediator.parameter_finder"))
					System.out.println(name);
				
				String [] parameters = subInvoker.getParameters();
				int parametersCount = parameters.length;
				
				String param = parametersCount > 0 ? parameters[0] : "<i>None</i>";
					
				html.append("<tr>");
				html.append("<td nowrap=\"nowrap\" width=\"50%\"><b>" + name + "</b></td>");
				html.append("<td width=\"50%\" nowrap=\"nowrap\">" + param + "</td>");
				html.append("</tr>");
				
				param = parametersCount > 1 ? parameters[1] : "";
				
				html.append("<tr>");
				html.append("<td nowrap=\"nowrap\" width=\"50%\">ID: " + id + "</td>");
				html.append("<td width=\"50%\" nowrap=\"nowrap\">" + param + "</td>");
				html.append("</tr>");

				String subInvokerDescription = subInvoker.getDescription();
				if (subInvokerDescription == null || subInvokerDescription.equals(""))
					subInvokerDescription = "<i>No description available</i>";
				
				param = parametersCount > 2 ? parameters[2] : "";
				
				int rowSpan = parametersCount > 3 ? parametersCount - 2 : 1;
				
				html.append("<tr>");
				html.append("<td width=\"50%\" valign=\"top\" rowspan=\"" + rowSpan + "\">" + subInvokerDescription + "</td>");
				html.append("<td width=\"50%\" valign=\"top\" nowrap=\"nowrap\">" + param + "</td>");
				html.append("</tr>");

				for (int j=3; j<parameters.length; j++)
				{
					html.append("<tr>");
					html.append("<td width=\"50%\" nowrap=\"nowrap\">" + parameters[j] + "</td>");
					html.append("</tr>");
				}
				
				// Add an extra, empty row between subInvokers 
				if (subInvokers.size() > 1 && i < subInvokers.size() - 1)
				{
					html.append("<tr>");
					html.append("<td width=\"50%\" height=\"20px\"> </td>");
					html.append("</tr>");
				}
			}
			
			html.append("</table>");
		}
		
		return html.toString();
    }
}
