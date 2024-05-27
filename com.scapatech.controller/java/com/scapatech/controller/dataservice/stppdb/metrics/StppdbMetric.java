package com.scapatech.controller.dataservice.stppdb.metrics;

import java.util.ArrayList;

public class StppdbMetric
{
	StppdbMetrics parent;
	
	public String id;
	public String name;
	public String description;
	
	public boolean [] selectedAggregations;
	
	public StppdbMetric(StppdbMetrics parent, String id, String name, String description)
	{
		this.parent = parent;
		this.id = id;
		this.name = name;
		this.description = description;
		
		selectedAggregations = new boolean[StppdbMetrics.aggregations.length];
		for (int i=0; i<selectedAggregations.length; i++)
			selectedAggregations[i] = false;
	}
	
	public String [] getCheckedAggregationIds()
	{
		ArrayList<String> ids = new ArrayList<String>();
		
		for (int i=0; i<selectedAggregations.length; i++)
			if (selectedAggregations[i])
				ids.add(StppdbMetrics.aggregations[i].id);
		
		return ids.toArray(new String[ids.size()]);
	}
	
	public void setCheckedAggregationIds(String [] checked)
	{
		if (checked != null)
		{
			for (int i=0; i<selectedAggregations.length; i++)
				selectedAggregations[i] = false;

			for (int i=0; i<checked.length; i++)
			{
				boolean found = false;
			
				for (int j=0; j<StppdbMetrics.aggregations.length && !found; j++)
					if ((found = StppdbMetrics.aggregations[j].id.equalsIgnoreCase(checked[i])))
						selectedAggregations[j] = true;
			}
		}
	}
	
	public void setCheckedAggregationId(String aggregationId, boolean checked)
	{
		if (aggregationId != null)
		{
			for (int i=0; i<StppdbMetrics.aggregations.length; i++)
				if (StppdbMetrics.aggregations[i].id.equalsIgnoreCase(aggregationId))
				{
					selectedAggregations[i] = checked;
					break;
				}
		}
	}
	
	public boolean isChecked(String aggregationId)
	{
		if (aggregationId != null)
			for (int i=0; i<StppdbMetrics.aggregations.length; i++)
				if (StppdbMetrics.aggregations[i].id.equalsIgnoreCase(aggregationId))
					if (selectedAggregations[i])
						return true;
					else
						break;
		return false;
	}
		
	public void clear()
	{
		for (int i=0; i<selectedAggregations.length; i++)
			selectedAggregations[i] = false;
	}
}
