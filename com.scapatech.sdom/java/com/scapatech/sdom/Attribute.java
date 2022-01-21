package com.scapatech.sdom;



import com.scapatech.sdom.type.*;
import com.scapatech.sdom.parser.XMLCharacterHandler;

/**
 * <code>Attribute</code>s represent attributes of elements read from
 * a task file. An attribute has a QName and a value. The value has to 
 * be interpreted in the context of the TaskElement it has been added 
 * to. The following element has an attribute, which has a localName
 * of &quot;doddle&quot; and a value of &quot;myValue&quot;. It is assumed
 * that the attribute belongs to the same namespace as its enclosing 
 * element. Thus, the attribute's QName would be constructed from the
 * elements namespace (prefix + URI) and the attribute local name. Since
 * the namespace is implied by the enclosing element, the attribute does 
 * not need to carry the prefix.
 *
 * <pre>
 * &lt;foo doddle=&quot;myValue&quot; &gt;123abc&lt;/foo&gt;
 * </pre>
 *
 * @see com.scapatech.sdom.TaskElement
 */
public class Attribute implements Cloneable{
   private QName attrName;
   private String attrValue;
   private Element parent;
   //private Expr expression;
   private String type;
   
   private boolean _exprAttr = false;
   
   private static final String emptyString = "";
   
   
    public Object clone() {
        Attribute o = null;
        
        try {
           o = (Attribute)super.clone();   
        } catch(CloneNotSupportedException ex) {
           ex.printStackTrace(); 
        }
        // clone handles
        if (o.attrName != null) {
           o.attrName = (QName)o.attrName.clone();
        }
        if (o.attrValue != null) {
           o.attrValue = new String( o.attrValue );
        }        
        if (o.type != null) {
           o.type = new String( o.type );   
        }
        
        return o;
   }
   
   
   /**
    * Creates an instance of <code>Attribute</code> with the provided
    * name and value. If the value is null an empty String will be set
    * as the attribute's value.
    *
    * @param name the attributes name from which a QName with empty
    *        namespace will be created
    * @param value a String representing the attribute value
    * @exception com.scapatech.xtal.AttributeException if the provided
    *            name is invalid (i.e null)
    */
   public Attribute(String name, String value) throws SDOMException {
      if (name != null) {
         attrName = new QName(name);
         attrValue = value;
      } else {
         throw new AttributeException(AttributeException.INVALID_QNAME);
      }
   }
   
   
   /**
    * Creates an instance of <code>Attribute</code> with the provided
    * QName and value. If the value is null an empty String will be set
    * as the attribute's value.
    *
    * @param name the attributes QName
    * @param value a String representing the attribute value
    * @exception com.scapatech.xtal.AttributeException if the provided
    *            QName or TaskElement is invalid (i.e null)
    */
   public Attribute(QName name, String value) throws SDOMException {
      if (name != null) {
         attrName = name;
         parent = null;
      } else {
         if (name == null) {
            throw new AttributeException(AttributeException.INVALID_QNAME);
         //} else if (parentElement == null) {
         //   throw new AttributeException(AttributeException.INVALID_ELEMENT);
         } else {
            throw new AttributeException();
         }
      }
      
      attrValue = value;
      //expression = null;
   }
   
   
   /**
    * Creates an instance of <code>Attribute</code> with the provided
    * QName and an empty value. 
    *
    * @param name the attributes QName
    * @param parentElement the parent element of this attribute
    * @exception com.scapatech.sdom.AttributeException if the provided
    *            QName or TaskElement is invalid (i.e null)
    */
   public Attribute(QName name, Element parentElement) throws SDOMException {
      this(name, (String)null, parentElement);   
   }
   
   
   /**
    * Creates an instance of <code>Attribute</code> with the provided
    * QName and value. If the value is null an empty String will be set
    * as the attribute's value.
    *
    * @param name the attributes QName
    * @param value a String representing the attribute value
    * @param parentElement the parent element of this attribute
    * @exception com.scapatech.xtal.AttributeException if the provided
    *            QName or TaskElement is invalid (i.e null)
    */
   public Attribute(QName name, String value, Element parentElement) throws SDOMException {
      if ((name != null) && (parentElement != null)) {
         attrName = name;
         parent = parentElement;
      } else {
         if (name == null) {
            throw new AttributeException(AttributeException.INVALID_QNAME);
         } else if (parentElement == null) {
            throw new AttributeException(AttributeException.INVALID_ELEMENT);
         } else {
            throw new AttributeException();
         }
      }
      
      attrValue = value;
      //expression = null;
   }
   
   
   public void setAttributeType(String typeAlias) throws SDOMException {
       this.type = typeAlias;
       validateValueType();
   }
   
   
   /**
    * Validates whether this <code>Attribute</code>s value is of the correct
    * type. If no type is set, the default type String should be assumed and
    * this method should return. If the value is of the type provided for this
    * <code>Attribute</code> this method should return as well. If the value 
    * does not match an exception will be thrown.
    * <BR><BR>
    * This method must be called whenever a new type or a new value is set.
    *
    * @exception com.scapatech.sdom.SDOMException if this <code>Attribute</code>s
    *            value is not of the correct type.
    */
   protected final void validateValueType() throws SDOMException {
       if (type == null) {
          return;
       } else if (TypeFactory.getPrimitiveType( type ).isOfType( attrValue )) {
          return;
       } else {
          throw new TypeException("value is not of correct type");
       }
   }
   
   
   /**
    * Creates an instance of <code>Attribute</code> with the provided
    * QName and value. Here the attribute value is an expression. In fact
    * all attributes values should be provided as expressions. It is the
    * responsibility of the Attribute class and the relevant TaskElement
    * classes to determine if an attribute has to be interpreted as an
    * expression or a simple String value. If the value is null an empty 
    * String will be set as the attribute's value.
    * <BR>
    * In the context of our task language only select and test attributes 
    * of certain elements may contain expressions. If the values of these
    * expressions are enclosed in single quotes they will be interpreted as 
    * String values. 
    * <BR>
    *
    * @param name the attributes QName
    * @param value an Expr object representing the attribute value
    * @param parentElement the parent element of this attribute
    * @exception com.scapatech.xtal.AttributeException if the provided
    *            QName or TaskElement is invalid (i.e null)
    *
   public Attribute(QName name, Expr value, TaskElement parentElement) throws AttributeException {
      if ((name != null) && (parentElement != null)) {
         attrName = name;
         parent = parentElement;
      } else {
         if (name == null) {
            throw new AttributeException(AttributeException.INVALID_QNAME);
         } else if (parentElement == null) {
            throw new AttributeException(AttributeException.INVALID_ELEMENT);
         } else {
            throw new AttributeException();
         }
      }
      
      attrValue = value.toString();
      expression = value;
   }*/
   
   
   /**
    * Sets the value of this attribute. Use this method to set a String
    * value of an attribute if the attribute value is NOT an expression.
    */
   public void setValue(String value) {
      attrValue = value;
      //expression = null;
   }
   
   
   /**
    * Sets the value of this attribute. Use this method to set an Expr
    * value of an attribute if the attribute value IS or MAYBE an expression.
    *
   public void setValue(Expr value) {
      attrValue = value.toString();
      expression = value;
   }*/
   
   
   /**
    * Retuns true if this attribute is interpreted as an expression 
    * attribute.
    *
   public boolean isExpressionAttribute() {
      return _exprAttr;
   } */
   
   
   /**
    * Returns true if this attributes value has to be interpreted as an expression,
    * false otherwise.
    */
   private boolean isExpression() {
      return false;
      //return (_exprAttr && !hasSingleQuotes(attrValue));
   }
   
   
   /**
    * Sets the expression flag. Must be set to true if this attribute
    * could be interpreted as an expression in the context of a specific 
    * TaskElement, false otherwise.
    *
   public void setExpressionAttribute(boolean exprAttr) {
      this._exprAttr = exprAttr;
   }*/
      
   
   /**
    * Returns the <code>Attribute</code>s QName. 
    */
   public QName getQName() {
      return attrName;
   }
   
   
   /**
    * Returns a String representation of this <code>Attribute</code>'s 
    * value. If this attribute could be interpreted as an expression attribute,
    * but is not an expression, but a literal value, this value will be enclosed
    * in single quotes. These will be stripped for the returned value. If this
    * attribute value is an expression, this method will return its String
    * representation. In all other cases the String representing the attribute
    * value will be returned.
    */
   public String getValue() {
      if (attrValue == null) {
         return emptyString; 
      } else {
         if (!_exprAttr) {
            return attrValue; 
         } else {
            if (isExpression()) {
               return attrValue;    
            } else {
               return unquotedString(attrValue);   
            }
         }
      }
   }
   
   
   /**
    * Returns the expression object representing the expression which is
    * this attributes value, null if the attribute value is not an expression.
    *
   public Expr getExpression() {
      return expression;
   }*/
   
   
   /**
    * Returns the parent element of this <code>Attribute</code>.
    */
   public Element getParentElement() {
      return parent;
   }
   
   
   /**
    * Returns a String representation of this object.
    */
   public String toString() {
      return (getQName().getLocalName() + "=\"" + getValue() +"\"");  
   }
   
   /**
    * Returns a String representation of this <code>Attribute</code>.
    */
   public String toXMLString(XMLCharacterHandler xch) {
      return (getQName().getLocalName() + "=\"" + xch.encodeAttributeValue(getValue()) +"\"");		
   }

   
   /**
    * Returns true if the given String is enclosed by single quotes (i.e. '56'),
    * false otherwise.
    */
   private boolean hasSingleQuotes(String expr) {
      if (   (expr != null) 
          && (expr.length() > 1) 
          && expr.startsWith("'") 
          && expr.endsWith("'")  ) {
         return true; 
      } else {
         return false;
      } 
   }
   
   
   /**
    * Removes single quotes at the beginning and end of the given String.
    */
   private String unquotedString(String s) {
      String uqs;
      
      if (s == null) {
         uqs = null;
      } else {
         int qsl = s.length();
         uqs = s.substring(1, qsl-1);
      }
      
      return uqs;
   }
   
}
