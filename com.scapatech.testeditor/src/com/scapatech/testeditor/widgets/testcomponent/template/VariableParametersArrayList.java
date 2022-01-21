package com.scapatech.testeditor.widgets.testcomponent.template;

import java.util.ArrayList;

import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameterChild;

public class VariableParametersArrayList extends ArrayList<TEMParameter>
{
	public int getMaxVariantCount()
	{
		int max = 0;
		for (int i=0; i<size(); i++)
			if (get(i).getVariants().size() > max)
				max = get(i).getVariants().size();
		
		return max;
	}

	public void addVariant()
	{
		squareParameters(-1);

		for (int i=0; i<size(); i++)
			get(i).addEmptyVariants(1);

	}
	
	public void insertVariant(int index)
	{
		squareParameters(index);

		for (int i=0; i<size(); i++)
			get(i).insertEmptyVariant(index);
	}

	public void removeVariant(Object groupOrUIProperty, int[] indices)
	{
		squareParameters(-1);
		
		for (int i=0; i<size(); i++)
		{
			ArrayList existing = get(i).getVariants();
			ArrayList<TEMParameterChild> removees = new ArrayList<TEMParameterChild>();
			
			for (int j=0; j<indices.length; j++)
				if (indices[j] < existing.size())
					removees.add((TEMParameterChild)existing.get(indices[j]));
			
			existing.removeAll(removees);
			
			get(i).resetVariantIndices(1);
		}
	}
	
	public void squareParameters(int max)
	{
		if (max < 0)
			max = getMaxVariantCount();
		
		for (int i=0; i<size(); i++)
		{
			TEMParameter p = get(i);
			
			if (p != null && p.getVariants().size() < max)
				p.addEmptyVariants(max - p.getVariants().size());
		}
	}
}
