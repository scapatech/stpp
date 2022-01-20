package com.scapatech.controller.testeditmodel.testcomponent;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.search.TEMSearcher;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMDeclareSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecute;
import com.scapatech.utils.application.Application;

public abstract class TEMTestComponentElement extends TEMElement
{
	public static final String DOM_TEST_NAME					= "test";
	public static final String DOM_TASK_NAME					= "usecase";
	public static final String DOM_DECLARE_NAME					= "declare";
	public static final String DOM_GROUP_NAME					= "group";
	public static final String DOM_PARAMETER_NAME				= "parameter";
	public static final String DOM_SAMPLED_NAME					= "sampled";
	public static final String DOM_VARIANT_NAME					= "variant";
	public static final String DOM_EXECUTE_NAME					= "execute";
	public static final String DOM_INITIALISATION_SECTION_NAME	= "intialisation_section";
	public static final String DOM_MAIN_LOOP_NAME				= "main_loop";
	public static final String DOM_FINALISATION_SECTION_NAME	= "finalisation_section";
	public static final String DOM_CALL_NAME					= "call";
	public static final String DOM_DATA_NAME					= "data";
	public static final String DOM_IN_NAME						= "in";
	public static final String DOM_OUT_NAME						= "out";
	public static final String DOM_STRING_FRAGMENT_NAME			= "string";
	public static final String DOM_MARK_NAME					= "mark";
	public static final String DOM_WAIT_NAME					= "wait";
	public static final String DOM_TIMER_NAME					= "timer";
	
	public TEMTestComponentElement(TEMElement parent)
	{
		super(parent);
	}
	
	public TEMDeclareSection getDeclare() throws TEMInvalidTestException
	{
		if (parent == null)
			throw new TEMInvalidTestException(getElementNotFoundMessage(TEMDeclareSection.class.getSimpleName()));
		
		return ((TEMTestComponentElement)parent).getDeclare();
	}

	public TEMExecute getExecute() throws TEMInvalidTestException
	{
		if (parent == null)
			throw new TEMInvalidTestException(getElementNotFoundMessage(TEMExecute.class.getSimpleName()));

		return ((TEMTestComponentElement)parent).getExecute();
	}
	
	public TEMTestComponent getUsecase() throws TEMInvalidTestException
	{
		if (parent == null)
			throw new TEMInvalidTestException(getElementNotFoundMessage(TEMTestComponent.class.getSimpleName()));
		return ((TEMTestComponentElement)parent).getUsecase();
	}
	
	public TEMTestComponentsContainerTest getTest() throws TEMInvalidTestException
	{
		if (parent == null)
			throw new TEMInvalidTestException(getElementNotFoundMessage(TEMTestComponentsContainerTest.class.getSimpleName()));
		return ((TEMTestComponentElement)parent).getTest();
	}
	
	public Application getConnector() throws TEMInvalidTestException
	{
		return getUsecase().getConnector();
	}
	
	public Application getPresentationConnector() throws TEMInvalidTestException
	{
		return getUsecase().getPresentationConnector();
	}

	public void search(TEMSearcher searcher) throws TEMInvalidTestException{}

	public boolean hasPresentationChildren()
	{
		return hasChildren();
	}
	
	public Object[] getPresentationChildren()
	{
		return getChildren();
	}

}
