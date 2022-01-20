package com.scapatech.controller.testeditmodel.testcomponent.execute.call;

import org.w3c.dom.Element;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.search.TEMSearchProperty;
import com.scapatech.controller.testeditmodel.search.TEMSearcher;
import com.scapatech.utils.document.DocumentHelperException;

public class TEMStringFragment extends TEMIntent
{
	int index = 0;
		
	public TEMStringFragment(TEMElement parent, Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		super(parent);
		setDomElement(element);
	}
		
	public TEMStringFragment(TEMElement parent, Element element, int index) throws DocumentHelperException, TEMInvalidTestException
	{
		this(parent, element);
		this.index = index;
	}
	
	public TEMStringFragment(TEMElement parent, String value, int index)
	{
		super(parent);
		setValue(value);
		this.index = index;
	}
	
	public String getDomNodeName()
	{
		return DOM_STRING_FRAGMENT_NAME;
	}
	
	public String getDescription()
	{
		return "Fragment " + (index + 1);
	}
	
	public String getType()
	{
		if (type.equals(""))
			return "string";
		else
			return super.getType();
	}
	
	public int getIndex()
	{
		return index;
	}
	
	public void setIndex(int index)
	{
		this.index = index;
	}
	
	public void fragment()
	{
		if (getParent() instanceof TEMIntent)
		{
			((TEMIntent)getParent()).insertChild(new TEMStringFragment((TEMElement)getParent(), "", 0), this);
		}
	}
	
	public void insertNewFragment()
	{
		if (getParent() instanceof TEMIntent)
		{
			((TEMIntent)getParent()).insertChild(new TEMStringFragment((TEMElement)getParent(), "", 0), this);
		}
	}
	
	public TEMSearchProperty constructSearchProperty() throws TEMInvalidTestException
	{
		//return new SearchProperty(this, "value", getValue());
		return new TEMSearchProperty(this, "value", getVariantValue(getTest().getDeclareNavigationIndex(getUsecase())));
	}
	
	public void parameterise(String value) throws TEMInvalidTestException
	{
		if (this.value.indexOf(value) != -1)
		{
			if (this.value.equals(value))
			{
				equivalenceProcess("string", AUTOCREATED);
			}
			else
			{
				String [] fragmentValues = new String[] {this.value.substring(0, index), this.value.substring(index)};				
				
				fragment();
				
				TEMStringFragment insertedFragment = (TEMStringFragment)((TEMIntent)getParent()).getStringFragments().get(((TEMIntent)getParent()).getStringFragments().indexOf(this) - 1);
				
				insertedFragment.setValue(fragmentValues[0]);
				setValue(fragmentValues[1]);
				
				insertedFragment.parameterise(value);
				parameterise(value);
			}
		}
	}
	
	public void parameterise(TEMSearcher searcher, int startIndex, int endIndex) throws TEMInvalidTestException
	{
		if (!parameteriseWholeThing(searcher, startIndex, endIndex))
		{
			int splitIndex = (startIndex == 0) ? endIndex : startIndex;
			String [] fragmentValues = new String[] {value.substring(0, splitIndex), value.substring(splitIndex)};
		
			fragment();
			
			TEMStringFragment insertedFragment = (TEMStringFragment)((TEMIntent)getParent()).getStringFragments().get(((TEMIntent)getParent()).getStringFragments().indexOf(this) - 1);
			
			insertedFragment.setValue(fragmentValues[0]);
			setValue(fragmentValues[1]);
			
			TEMStringFragment parameterisee = (startIndex == 0) ? insertedFragment :  this;
			
			endIndex = (startIndex == 0) ? parameterisee.getValue().length() : endIndex - startIndex; 
			
			parameterisee.parameterise(searcher, 0, endIndex);
		}
	}
}
