package com.scapatech.sdom;

import java.util.List;
import java.util.ArrayList;

import com.scapatech.sdom.validate.*;

import com.scapatech.sdom.parser.XMLCharacterHandler;


/**
 * <code>Element</code> is the main class in the SDOM representation. Each tag 
 * in an XML file will be represented by an instance of <code>Element</code>. 
 * child tag(s) of an element will be represented by child <code>Element</code>
 * of the associated <code>Element</code>. Tag attributes are represented by 
 * <code>Attribute</code> instances and string content of an element by an 
 * instance of <code>ElmtVal</code> (which extends the <code>Value</code> class).
 * NOTE that <code>Element</code>s in SDOM do not allow mixed content.
 * <BR><BR>
 * An <code>Element</code> is specified by its name which must be a so-called 
 * qualified name (represented by an instance of <code>QName</code>).
 * <BR><BR>
 * <code>Element</code> is an abstract class. Client programmers would have to create 
 * concrete subclasses of <code>Element</code> in order to create instances of it.
 * SDOM was designed with the view that each valid specific tag in XML documents
 * used in the context of Scapa StressTest should be represented by a distinct class.
 * This allows to provide advanced validation routines and implementation of 
 * convenience methods which represent shortcuts in the processing of SDOM 
 * documents. I.e. the class <code>com.scapatech.sdom.task.CalculationElement</code>
 * provides an evaluate method which allows to retrieve the result of an arithmetic
 * operation represented by the calculation tag in the XML.
 * <BR>
 * In the case of these concrete sub-classes the local name part of a QName is 
 * implicit. NOTE however that the namespace associated with a QName may differ even
 * for concrete classes.
 * 
 * @see com.scapatech.sdom.Attribute
 * @see com.scapatech.sdom.Value
 * @see com.scapatech.sdom.QName
 * @see com.scapatech.sdom.ElmtVal
 * @see com.scapatech.sdom.task.CalculationElement
 */
public abstract class Element implements Cloneable { 
   protected Element parent;
   protected ArrayList children;
   protected ArrayList attributes;
   protected QName elementName;
   protected ElmtVal value;
   protected int childCount, 
                 attrCount;
                 
   protected static boolean syntaxValidating = false;
   protected static final StringBuffer baseVersion = new StringBuffer();
   
   private String qnameExceptionMessage = "TaskElement: QName must not be null.";
   
   
    public Object clone() 
    {                
        Element o = null;
        
        try 
        {                        
           o = (Element)super.clone();   
        }
        catch(CloneNotSupportedException ex) 
        {
           ex.printStackTrace(); 
        }
        
        // clone handles                        
        if(o.children != null)
        {                        
           o.children = (ArrayList)o.children.clone();
           
           for(int i = 0; i<o.children.size(); i++) 
           {                              
              o.children.set(i, (Element)((Element)o.children.get(i)).clone());
           }
        }
        
        if(o.attributes != null)
        {                        
           o.attributes = (ArrayList)o.attributes.clone();
           
           for(int i = 0; i<o.attributes.size(); i++)
           {                              
              o.attributes.set(i, (Attribute)((Attribute)o.attributes.get(i)).clone());
           }
        }        
        
        if(o.elementName != null)
        {                        
           o.elementName = (QName)o.elementName.clone();   
        }        
        
        if(o.value != null)
        {            
           o.value = (ElmtVal)o.value.clone();   
        }        
        
        // attrCount, childCount, syntaxValidating are primitives, thus 
        // no need to clone them explicitly        
        
        return o;
    }
   
   /**
    * Creates an instance of <code>Element</code>.
    *
    * @param name a <code>QName</code> object representing the fully qualified 
    *        name of the XML element represented by this object.
    * @param parent a <code>Element</code> object which represents the parent
    *        element of the element represented by this object; null if the 
    *        represented element does not have a parent element (the root
    *        element in an XML file).
    * @exception com.scapatech.SDOMException if the QName is null; inheriting
    *            classes may throw this exception if the supplied QName is not 
    *            correct in the context of the implementing class
    */
   protected Element(QName name, Element parent) throws SDOMException {
      if (name != null) {
         elementName = name;
      } else {
         throw new ElementException(qnameExceptionMessage,
                                    ElementException.INVALID_QNAME);
      }
      
      this.parent = parent;
      children = null;
      attributes = null;
      childCount = 0;
      attrCount = 0;
   }
   
   
  
   /**
    * Returns the <code>QName</code> for this object. The QName represents
    * the fully qualified name of the element which is represented by implementations
    * of this class.
    *
    * @return a QName
    */
   public final QName getQName() {
      return elementName;  
   }
   
   
   public void setNamespace(Namespace ns) throws SDOMException {
       getQName().setNamespace(ns);
   }
   
   
   /**
    * Sets the value for this element. If a TaskElement has a value it must not
    * have children (mixed content is not valid in a task file). I.e. if the 
    * a TaskElement object would represent an element
    *
    * <pre>
    * &lt;foo&gt;123abc&lt;/foo&gt;
    * </pre>
    *
    * the String &quot;123abc&quot; would be the element's value and would be
    * represented by an <code>ElmtVal</code> object. This element must not
    * have children.
    *
    * @param val an <code>ElmtVal</code> object representing this element's 
    *        value
    * @exception com.scapatech.sdom.ElementException if this instance of 
    *            <code>Element</code> already has child elements added 
    *            (mixed content is not valid in a task file)
    */
   public final void setElmtVal(ElmtVal val) throws SDOMException {
      //if (getChildCount() == 0) {
         validateValue(val);
         // will throw a SyntaxException if this value is not valid
         // in the context of a particular element class
         
         value = val; 
      //} else {
      //   throw new ElementException(ElementException.MIXED_CONTENT);  
      //}
   }
   
   public final void setElmtVal(String val) throws SDOMException {
      ElmtVal ev = new ElmtVal();
      ev.setValue(val);
      
      setElmtVal(ev);
   }
   
   
   /**
    * Returns the <code>ElmtVal</code> of this <code>Element</code>,
    * null if this element does not have a value.
    */
   public final ElmtVal getElmtVal() {
      return value;  
   }
   
   
   /**
    * Returns the <code>Element</code> object which represents the parent
    * element of the element represented by this object; null if the 
    * represented element does not have a parent element (the root
    * element in an XML file). 
    */
   public final Element getParent() {
      return parent;
   }
   
   
   /** 
    * Adds an <code>Attribute</code> to this <code>Element</code>. If an
    * attribute with identical name has already been added, it will be replaced
    * by the new attribute.
    * 
    * @param attr an Attribute object
    * @exception com.scapatech.sdom.AttributeException if the argument to this 
    *            is null or not valid in the context of a class inheriting from
    *            this class. Validity is determined through the validateAttribute
    *            method.
    */
   public final void addAttribute(Attribute attr) throws SDOMException {
      //processAttribute(attr);    
      
      if (attr != null) {
         validateAttribute(attr); 
         // will throw a SyntaxException if this attr is not valid
         // in the context of a particular element class
        
         if (attributes == null) {
            attributes = new ArrayList(); 
         }
         
         removeAttributeByName(attr.getQName().getQualifiedName());
         attributes.add(attr);
         attributes.trimToSize();
         attrCount++;
      } else {
         throw new AttributeException(); 
      }
   }
   
   
   public final void setAttribute(String attrName, String attrVal) throws SDOMException {
       Attribute attr = getAttributeByName(attrName);
       if (attr != null) {
          attr.setValue(attrVal);
          validateAttribute(attr);
       } else {
          attr = new Attribute(attrName, attrVal);
          addAttribute(attr);
       }
   }
   
   
   /**
    * Returns a <code>List</code> containing all attributes for
    * this <code>Element</code> object.
    *
    * @return a List containing Attribute objects
    */
   public final List getAttributes() {
      return attributes;  
   }
   
	public final void addChild(int 		index,
							   Element 	child)
											 throws SDOMException 
	{            
		if(child != null) 
		{
			validateElement(child);
     
			if(children == null) 
			{
				children = new ArrayList();  
			}         
     
			children.add(index,
			        	 child);
			children.trimToSize();
			childCount++;
		} 
		else 
		{
			throw new ElementException(); 
		}
	}
   
   /**
    * Adds a child element to this <code>Element</code> object.
    *
    * @param child a Element object
    * @exception com.scapatech.sdom.ElementException if a value has already
    *            been set for this object (mixed content is not valid in a 
    *            task file), the added child is <code>null</code> or invalid
    *            in the context of any class inheriting from this class
    */
   public final void addChild(Element child) throws SDOMException {
      //if (value != null) {
      //   throw new ElementException(ElementException.MIXED_CONTENT); 
      //}
      
      if (child != null) {
         validateElement(child);
         // will throw a SyntaxException if this child is not valid
         // in the context of a particular element class
         
         if (children == null) {
            children = new ArrayList();  
         }
         
         //System.out.println("ADDING CHILD: "+child.getQName().getLocalName());
         
         children.add(child);
         children.trimToSize();
         childCount++;
      } else {
         throw new ElementException(); 
      }
   }
   
   
   public final void insertBefore(Element newChild, Element refChild) throws SDOMException {
       if (refChild == null) {
          addChild(newChild);
       } else {
          if (newChild != null) {
            // will throw a SyntaxException if this child is not valid
            // in the context of a particular element class
            validateElement(newChild);
         
            // if refChild is not null and there are no children yet, this can not
            // be a child of this element
            if ((children == null) || (getChildCount() == 0)) {
               throw new ElementException();  
            }
            
            Element nextChild;
            for (int i = 0; i < getChildCount(); i++) {
               nextChild = (Element)children.get(i);
               if (nextChild == refChild) {
                  children.add(i, newChild);
                  children.trimToSize();
                  childCount++;
                  return;
               }
            }
            // if you got here refChild is not a child of this Element
            throw new ElementException();
          } else {
             throw new ElementException(); 
          }
       }
   }
   
   
   /** 
    * Returns an instance of <code>List</code> which contains 
    * all children of this <code>Element</code> object.
    */
   public final List getChildren() {
      return children;  
   }
   
   
   public final List getElementsByTagName(String name) {
       ArrayList ls = new ArrayList();
       Element next;
       
       if (hasChildren()) {
          for (int i = 0; i < getChildCount(); i++) {
            next = (Element)children.get(i);
            if (next.getQName().getQualifiedName().equals(name)) {
               ls.add(next);   
            }
            ls.addAll( next.getElementsByTagName(name) );
          }
       } 
       
       return ls;
   }
   
   
   /**
    * Returns the value of the Attribute with the given name.
    */
   public final String getAttributeValue(String attrQName) {
       Attribute a = getAttributeByName(attrQName);
       
       if (a == null) {
          return null;
       } else {
          return a.getValue();
       }
   }
   
   
   /**
    * Returns the Attribute with the given name. Convenience method which is 
    * equivalent to <code>getAttributeByName(String)</code>. Introduced to match
    * the method of this name available in DOM Element.
    */
   public final Attribute getAttribute(String attrQName) {
      return getAttributeByName(attrQName);
   }
   
   /**
    * Returns the Attribute with the given name.
    */
   public final Attribute getAttributeByName(String attrQName) {
      Attribute a = null;
      
      for (int i = 0; i < attrCount; i++) {
          a = (Attribute)attributes.get(i);
          if (a.getQName().getQualifiedName().equalsIgnoreCase(attrQName)) {
             return a;
          }
      }
      
      return null;
   }
   
   
   /**
    * Removes the attribute with the provided <code>QName</code> from this instance of
    * <code>Element</code>.
    *
    * @param qName a <code>QName</code> representing attribute
    *        name
    * @return true if an attribute with the given was present and could be 
    *         removed, false otherwise
    */
   public final boolean removeAttributeByQName(QName qName) {
      return removeAttributeByName(qName.getQualifiedName());
   }
   
   
   /**
    * Removes the attribute with the provided name from this instance of
    * <code>Element</code>.
    *
    * @param attrQName a String representing the fully qualified attribute
    *        name
    * @return true if an attribute with the given was present and could be 
    *         removed, false otherwise
    */
   public final boolean removeAttributeByName(String attrQName) {
      Attribute a;
      
      for (int i = 0; i < attrCount; i++) {
          a = (Attribute)attributes.get(i);
          if (a.getQName().getQualifiedName().equalsIgnoreCase(attrQName)) {
             attributes.remove(i);
             attrCount--;
             return true;
          }
      }
      
      return false;
   }
   
   
   /**
    * Removes the child of this <code>Element</code> which is in the 
    * position specified by the provided index. The position corresponds with
    * the order in which children have been added to this object. The higher 
    * the index the more recently it has been added.
    *
    * @param index an integer specifying the child's position
    * @return true if the child in the specified position could be removed,
    *         false if no child in this position exists
    */
   public final boolean removeChildByPosition(int index) {
      if (children == null) {
         return false;
      } else {
         try {
            Object rm = children.remove(index);
            if (rm == null) {
               return false; 
            } else {
               childCount--;
               return true;
            }
         } catch(IndexOutOfBoundsException ex) {
            return false;
         }
      }
   }
   
	public final void removeValue()
	{
	    value = null;
	}
   
   /**
    * Removes all children of this <code>Element</code>.
    */
   public final void removeAllChildren() {
      children = null;
      childCount = 0;
   }
   
   
   /**
    * Removes all attributes of this <code>Element</code>.
    */
   public final void removeAllAttributes() {
      attributes = null;
      attrCount = 0;
   }
   
   
   /**
    * Returns true if this <code>Element</code> has children.
    */
   public final boolean hasChildren() {
      return (childCount != 0);
   }
   
   
   /**
    * Returns true if this <code>Element</code> has attributes.
    */
   public final boolean hasAttributes() {
      return (attrCount != 0);
   }
   
   
   /**
    * Returns true if this <code>Element</code> has a value, in which
    * case it must not have children.
    */
   public boolean hasValue() {
      boolean hasVal = false;
      if (getElmtVal() != null) {
         hasVal = true; 
      }
      return hasVal;
   }
   
   
   /**
    * Returns an integer specifying the number of children of this 
    * <code>Element</code>.
    */
   public final int getChildCount() {
      return childCount;
   }
   
   
   /**
    * Returns an integer specifying the number of attributes of this 
    * <code>TaskElement</code>.
    */
   public final int getAttributeCount() {
      return attrCount;
   }
   
   
   /**
    * Returns a String representation of this <code>TaskElement</code> and
    * all its children.
    */
   public String toString() {
      StringBuffer s = new StringBuffer();
      
      s.append("<");
      s.append(getQName().toString());
      for (int i = 0; i < getAttributeCount(); i++) {
         s.append("  "+((Attribute)getAttributes().get(i)).toString());
      }
      
      if (hasValue()) {
         //System.out.println("has value :::"+this.getQName().getLocalName());
         s.append(">");
         s.append(getElmtVal().toString());
         s.append("</");
         s.append(getQName().toString());
         s.append("> \n");
      } else if (hasChildren()) {
         //System.out.println("has "+getChildCount()+" children :::"+this.getQName().getLocalName());
         s.append("> \n");
         for (int i = 0; i < getChildCount(); i++) {
            s.append("   ");
            s.append(((Element)getChildren().get(i)).toString());
         }
         s.append("</");
         s.append(getQName().toString());
         s.append("> \n");
      } else {
         s.append("/> \n");
      }
      
      return s.toString();
   }
   
   
   /**
    * Returns a String representation of this <code>TaskElement</code> and
    * all its children.
    */
   public String toXMLString(XMLCharacterHandler xch) {
      StringBuffer s = new StringBuffer();
      
      s.append("<");
      s.append(getQName().toString());
      Attribute nextAttribute = null;
      for (int i = 0; i < getAttributeCount(); i++) {
      	 nextAttribute = (Attribute)getAttributes().get(i);
         s.append("  "+ nextAttribute.toXMLString(xch) );
      }
      
      if (hasValue()) {
         s.append(">");
         s.append( 
              xch.encodeElementValue( 
                                getElmtVal().toString() ) );
         s.append("</");
         s.append(getQName().toString());
         s.append("> \n");
      } else if (hasChildren()) {
         s.append("> \n");
         for (int i = 0; i < getChildCount(); i++) {
            s.append("   ");
            s.append(((Element)getChildren().get(i)).toXMLString(xch));
         }
         s.append("</");
         s.append(getQName().toString());
         s.append("> \n");
      } else {
         s.append("/> \n");
      }
      
      return s.toString();
   }
   
   
   /**
    * The implementation of this method ensures that it returns <code>true</code>
    * if the Attribute provided as an argument is not null and it is considered 
    * valid in the context
    * of classes inheriting from TaskElement, <code>false</code> otherwise.
    *
    * @param attr an Attribute 
    *
   protected abstract boolean isValidAttribute(Attribute attr);
   */
   
   /**
    * The implementation of this method ensures that the Attribute provided as 
    * an argument is processed in the context of classes inheriting from 
    * TaskElement. 
    * Inheriting classes must implement this method but must not call it.
    *
    * @param attr an Attribute 
    *
   protected abstract void processAttribute(Attribute attr) throws ElementException;
   */
   
   /**
    * The implementation of this method ensures that it returns <code>true</code>
    * if the TaskElement provided as an argument is not null and it considered 
    * valid in the context
    * of classes inheriting from TaskElement, <code>false</code> otherwise.
    *
    * @param child an TaskElement 
    *
   protected abstract boolean isValidChild(TaskElement child);
   */
   
   /**
    * The implementation of this method ensures that the TaskElement provided as 
    * an argument is processed in the context of classes inheriting from 
    * TaskElement. 
    * Inheriting classes must implement this method but must not call it.
    *
    * @param attr an TaskElement 
    *
   protected abstract void processChild(TaskElement child) throws TaskElementException;
   */
   
   /**
    * The first child of this Element. If there is no such Element, this returns
    * <code>null</code>
    */
   public final Element getFirstChild () {
      Element element = null;
      try {
         element = (Element)children.get(0);
      } catch (IndexOutOfBoundsException e) {}
      return element ;
   }
   
   
   /**
    * The last child of this Element. If there is no such Element, this returns
    * <code>null</code>
    */
   public final Element getLastChild () {
      Element element = null;
      try {
        element = (Element)children.get(childCount - 1);
      } catch (IndexOutOfBoundsException e) {}
      return element ;
   }
    
    
    /*
    protected Element parent = null;
    protected QName qname = null;
    
    protected Value value = null;
    
    protected ArrayList children = null;
    protected ArrayList attributes = null;
            
    protected int childCount,
                  attrCount;
    
    
    public Element(QName name, Element parent) {
        this.qname = name;
        this.parent = parent;   
        childCount = 0;
        attrCount = 0;
    }
    
    public final Element getParent() {
        return this.parent;   
    }
    
    public final QName getQName() {
        return this.qname;   
    }
    
    public final void addAttribute(Attribute attr) throws SDOMException {
        processAttribute(attr);
        if (attributes == null) {
           attributes = new ArrayList();   
        }
        attributes.add(attr);
        attributes.trimToSize();
        attrCount++;
    }
    
    public final List getAttributes() {
        return attributes;   
    }
    
    public final Attribute getAttribute(int index) {
        return (Attribute)attributes.get(index);
    }
    
    //public Attribute getAttribute(String attrName) {
    //    return (Attribute)attrMap.get(attrName);   
    //}
    
    public final int getAttributeCount() {
        return attrCount;   
    }
    
    public final boolean hasAttributes() {
        return (getAttributeCount() > 0);
    }
    
    public final void addChild(Element child) throws SDOMException {
        processChild(child);
        if (children == null) {
           children = new ArrayList();
        }
        children.add(child);
        children.trimToSize();
        childCount++;
    }
    
    public final int getChildCount() {
        return childCount;   
    }
    
    public final List getChildren() {
        return children;   
    }
    
    public final Element getChild(int index) {
        return (Element)children.get(index);   
    }
    
    public final boolean hasChildren() {
        return (getChildCount() > 0);   
    }
    
    
    public final void setValue(ElmtVal val) throws SDOMException {
        processValue(val);
        value = val;
    }
    
    public final ElmtVal getValue() {
        return value;   
    }
    
    public final boolean hasValue() {
        return (this.value != null);   
    }
    */
    
    
    /**
     * Replaces this Element with a new Element given as the argument of this
     * method. 
     */
    public final boolean replaceWith(Element e) throws SDOMException {
        return parent.replaceChild(this, e);   
    }

    public final boolean replaceChild(Element oldChild, ElmtVal newChild) throws SDOMException {
        return false;
    }
    
    public final boolean replaceChild(ElmtVal oldChild, Element newChild) throws SDOMException {
        return false;
    }
    
    public final boolean replaceChild(ElmtVal oldChild, ElmtVal newChild) throws SDOMException {
        return false;
    }
    
    /**
     * Replaces a specified Element which must be a child of this Element with
     * a new Element given as an argument of this method. 
     */
    public final boolean replaceChild(Element oldChild, Element newChild) throws SDOMException {
        validateElement(newChild);
        // will throw a SyntaxException if this child is not valid
        // in the context of a particular element class

        try {
           int oldIndex = children.indexOf(oldChild);   
           if (children.set(oldIndex, newChild) != null) {
              return true;
           } else {
              return false;
           }
        } catch(Exception ex) {
           return false;
        }
    }
    
    
    /**
     * Removes this <code>Element</code> from its parent.
     *
     * @retrun true if this <code>Element</code> could be removed, false otherwise
     */
    public final boolean remove() {
        if (parent != null) {
           return parent.removeChild(this);   
        } else {
           return false;   
        }
    }
    
    
    /**
     * Removes the child <code>Element</code> from this <code>Element</code>.
     *
     * @param child the child <code>Element</code> to be removed
     * @retrun true if this <code>Element</code> could be removed, false otherwise
     *         or if there is no such child
     */
    public final boolean removeChild(Element child) {
        try {
           if (children.contains(child)) {
              children.remove(child);
              childCount--;
              return true;
           } else {
              return false;
           } 
        } catch(Exception ex) {
           return false;   
        }
    }
    
    
    /**
     * Removes the child at the specified position from this <code>Element</code>.
     *
     * @param index the child at the position to be removed
     * @retrun true if this <code>Element</code> could be removed, false otherwise
     *         or if there is no such child
     */
    public final boolean removeChild(int index) {
        try {
           children.remove(index);
           childCount--;
           return true;
        } catch(ArrayIndexOutOfBoundsException ex) {
           return false;   
        }
    }
    
    
    /**
     * Convenience method which allows to determine the validity of an Element
     * in the context of a particular element class. In this implementation this
     * method will return true if the appropriate validateElement method returns
     * without throwing an exception.
     *
     * @param the Element for which validity should be determined
     * @return true if the given Element is valid in the context of this task, 
     *         false otherwise or if validation is switched off
     */
    public boolean isValidElement(Element child) {
        try {
           validateElement(child);
           return true;
        } catch(SyntaxException ex) {
           return false;   
        }
    }
    
    
    /**
     * Convenience method which allows to determine the validity of an Attribute
     * in the context of a particular element class. In this implementation this
     * method will return true if the appropriate validateAttribute method returns
     * without throwing an exception.
     *
     * @param the Attribute for which validity should be determined
     * @return true if the given Attribute is valid in the context of this task, 
     *         false otherwise or if validation is switched off
     */
    public boolean isValidAttribute(Attribute attribute) {
        try {
           validateAttribute(attribute);
           return true;
        } catch(SyntaxException ex) {
           return false;   
        }
    }
    
    /**
     * Convenience method which allows to determine the validity of a Value
     * in the context of a particular element class. In this implementation this
     * method will return true if the appropriate validateValue method returns
     * without throwing an exception.
     *
     * @param the Value for which validity should be determined
     * @return true if the given Value is valid in the context of this task, 
     *         false otherwise or if validation is switched off
     */
    public boolean isValidValue(Value value) {
        try {
           validateValue(value);
           return true;
        } catch(SyntaxException ex) {
           return false;   
        }
    }
    
    
    
    protected final void validateElement(Element child) throws SyntaxException {
        if (this.syntaxValidating) {
           validateSyntax(child);   
        }
    }
    
    protected abstract void validateSyntax(Element child) throws SyntaxException;
    
    protected final void validateAttribute(Attribute attribute) throws SyntaxException {
        if (this.syntaxValidating) {
           validateSyntax(attribute);   
        }
    }
    
    protected abstract void validateSyntax(Attribute attribute) throws SyntaxException;
    
    protected final void validateValue(Value value) throws SyntaxException {
        if (this.syntaxValidating) {
           validateSyntax(value);   
        }
    }
    
    protected abstract void validateSyntax(Value value) throws SyntaxException;
    
    
    /**
     * Determines the syntactic and semantic validity of this Element and - 
     * if the argument is
     * <code>true</code> - of all its children and element values; throws an 
     * Exception otherwise.
     * <BR>
     * NOTE that currently only syntactic validation is implemented in SDOM.
     *
     * @param deep if <code>true</code> a deep validation is requested, otherwise 
     *             only this elements attributes, value and the type of its 
     *             children (not their attributes, values or children) will be validated
     * @exception SDOMException if this is not a valid element
     */
    public final boolean isValid(boolean deep) throws SDOMException {
        return isValidSyntax(deep);   
    }
    
    /**
     * Determines the syntactic validity of this Element and - if the argument is
     * <code>true</code> - of all its children and element values; throws an 
     * Exception otherwise.
     *
     * @param deep if <code>true</code> a deep validation is requested, otherwise 
     *             only this elements attributes, value and the type of its 
     *             children (not their attributes, values or children) will be validated
     * @exception SDOMException if this is not a valid element
     */
    public abstract boolean isValidSyntax(boolean deep) throws SDOMException;
       
    
    /**
     * Sets the syntax validation policy for elements. 
     * 
     * @param valFlag set true to switch validation on, false to switch
     *        validation off
     */
    public final void setSyntacticValidation(boolean valFlag) {
        this.syntaxValidating = valFlag; 
    }
    
    
    /** 
     * Sets the version number of the applicable Task language version.
     *
     * @param baseVersion the Task language version identifier
     */
    protected final void setVersionNumber(String baseVersion) {
        this.baseVersion.delete(0, baseVersion.length());
        this.baseVersion.append(baseVersion);
    }
    
    
    /** 
     * Returns the version number of the applicable Task language version.
     *
     * @return the Task language version identifier
     */
    protected String getVersionNumber() {
        return this.baseVersion.toString();   
    }
    
    
    /**
     * Implement any processing required for new children in this method, i.e. 
     * checks concerning the validity of children in the context of this 
     * element (DTD-like validation).
     * This method is called whenever a new child is added to this Element.
     */
    //protected abstract void processChild(Element e) throws SDOMException;
    
    /**
     * Implement any processing required for new attributes in this method, i.e. 
     * checks concerning the validity of attributes in the context of this 
     * element (DTD-like validation).
     * This method is called whenever a new attributes is added to this Element.
     */
    //protected abstract void processAttribute(Attribute a) throws SDOMException;
    
    /**
     * Implement any processing required for a new value in this method, i.e. 
     * checks concerning the validity of a value in the context of this 
     * element (DTD-like validation).
     * This method is called whenever a new value is set for this Element.
     */
    //protected abstract void processValue(Value e) throws SDOMException;
    
}
    