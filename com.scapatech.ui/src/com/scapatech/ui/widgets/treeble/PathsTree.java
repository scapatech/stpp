package com.scapatech.ui.widgets.treeble;

import java.util.ArrayList;

/**
 * A PathsTree is basically a simple tree-node (it has a parent, and children).
 * 
 * It's parent (if any) and children (if any) are all PathsTrees too, so
 * there is no real distinction between a tree-node and a tree.
 * 
 * The node is the tree and the tree is the node. 
 * 
 * It was originally designed to be created from a list of absolute path string and
 * to then represent that list in a more structured, efficient and modifiable form.
 * 
 * @author NeilS
 *
 */
public class PathsTree
{
	String name;
	PathsTree parent;
	ArrayList<PathsTree> children = new ArrayList<PathsTree>();
	boolean isLeaf = false;	// Keeps track of whether the node was specified explicitly in the list of paths, i.e. is the leaf node in one of those paths   
	
	public PathsTree(PathsTree parent, String path)
	{
		this.parent = parent;
		
		String [] bits = TreeAdapter.splitPath(path);
		
		name = bits[0];
		
		if (bits[1].equals(""))
			isLeaf = true;
		else
			children.add(new PathsTree(this, bits[1]));
	}
	
	public void add(String path)
	{
		boolean found = false;
		String [] bits = TreeAdapter.splitPath(path);
		PathsTree child;
		
		for (int i=0; !found && i<children.size(); i++)
		{
			child = children.get(i);
			
			if (found = child.getName().equals("*") || bits[0].equals("*") || child.getName().equals(bits[0]))
				if (bits[1].equals(""))
					child.isLeaf = true;
				else
					child.add(bits[1]);
		}
		
		if (!found)
			children.add(new PathsTree(this, path));
	}
	
	public String getName()
	{
		return name;
	}
	
	public PathsTree getParent()
	{
		return parent;
	}
	
	public PathsTree [] getChidren()
	{
		return children.toArray(new PathsTree[children.size()]);
	}
	
	public boolean isLeaf()
	{
		return isLeaf;
	}
	
	private String describe()
	{
		return name + (parent != null && isLeaf ? "    (leaf)" : "");
	}
	
	public PathsTree find(String path)
	{
		boolean found = false;
		String [] bits = TreeAdapter.splitPath(path);
		PathsTree child = null;
		
		for (int i=0; !found && i<children.size(); i++)
		{
			child = children.get(i);
			
			if (found = child.getName().equals(bits[0]))
			{
				if (!bits[1].equals(""))
					child = child.find(bits[1]);
			}
			else
				child = null;
		}
		
		return child;
	}
	
	public String toString()
	{
		StringBuffer buffer = new StringBuffer(describe() + "\n");
		for (int i=0; i<children.size(); i++)
			children.get(i).toString(buffer, 1);
		
		return buffer.toString();
	}
	
	private void toString(StringBuffer buffer, int indent)
	{
		for (int i=0; i<indent; i++)
			buffer.append("\t");
		
		buffer.append(describe() + "\n");

		for (int i=0; i<children.size(); i++)
			children.get(i).toString(buffer, indent + 1);
	}
}
