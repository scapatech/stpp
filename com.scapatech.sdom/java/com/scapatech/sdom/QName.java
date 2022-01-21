package com.scapatech.sdom;



/**
 * <code>QName</code> represents qualified names of elements and attributes in
 * the context of an XML document. A qualified name consists of a local part (the
 * element or attribute name) and a namespace. The namespace may associate a
 * prefix with the namespace URI. The prefix plus a &quot;:&quot; plus the 
 * local part makes up the qualified name.
 *
 * @see com.scapatech.xtal.Namespace
 */
public class QName implements Cloneable{
   private String localName;
   private Namespace namespace;
   private String qName;
   
   private final String emptyString = "";
   private final String colonString = ":";
   
   
    public Object clone() {
        QName o = null;
        
        try {
           o = (QName)super.clone();   
        } catch(CloneNotSupportedException ex) {
           ex.printStackTrace(); 
        }
        // clone handles
        if (o.localName != null) {
           o.localName = new String( o.localName );   
        }
        if (o.namespace != null) {
           o.namespace = (Namespace)o.namespace.clone();
        }
        if (o.qName != null) {
           o.qName = new String( o.qName );
        }
        
        return o;
    }
   
   public QName(String ln) throws SDOMException {
      this(ln, null);
   }
   
   
   /**
    * Creates an instance of <code>QName</code> with the provided local part
    * and namespace.
    * 
    * @param ln the local part of the qname
    * @param ns the namespace for this qname
    * @exception com.scapatech.xtal.QNameException if either the provided 
    *            local name or namespace are invalid
    */
   public QName(String ln, Namespace ns) throws SDOMException {
      try {
         validateLocalName(ln);
         validateNamespace(ns);
         localName = ln;
         namespace = ns;
         
         if ((ns != null) && (ns.getPrefix() != null) && (!ns.getPrefix().equals(emptyString))) { 
            qName = ns.getPrefix() + colonString + localName;
         } else {
            qName = localName;  
         }
      } catch(QNameException ex) {
         throw ex; 
      }
   }
   
   
   /**
    * Returns the local part of this <code>QName</code>.
    */
   public String getLocalName() {
      return localName;
   }
   
   
   /**
    * Returns the namespace of this <code>QName</code>.
    */
   public Namespace getNamespace() {
      return namespace;
   }
   
   
   /**
    * Returns the String representation of this <code>QName</code>, which is
    * the prefix plus a &quot;:&quot; plus the local part.
    */
   public String getQualifiedName() {
      return qName;
   }
   
   protected void setLocalName(String ln) throws SDOMException {
         validateLocalName(ln);
         localName = ln;
   }
   
   protected void setNamespace(Namespace ns) throws SDOMException {
         validateNamespace(ns);
         namespace = ns;
   }
   
   
   /**
    * Returns a String representation of this <code>QName</code>, which is
    * the prefix plus a &quot;:&quot; plus the local part.
    */
   public String toString() {
      return qName;
   }
   
   
   /**
    * Returns true if the provided QName is identical to this QName, false
    * otherwise. Two QNames are identical if their local part and their 
    * namespace URI are identical. The prefix may differ.
    *
    * @param name the <code>QName</code> to be compared
    */
   public boolean isIdenticalQName(QName name) {
      boolean lnComp, nsComp;
      
      lnComp = localName.equals(name.getLocalName());
      nsComp = namespace.isIdenticalNamespace(name.getNamespace());
      
      return (lnComp && nsComp);
   }
   
   
   /**
    * Returns true if the provided String is identical to this QName's 
    * local part, false otherwise. 
    *
    * @param name the local name to be compared
    */
   public boolean isIdenticalLocalName(String name) {
      boolean comp = localName.equals(name);
      return comp;
   }
     
   
   /**
    * Tests if the provided String is valid as a local name, throws an
    * exception otherwise. A local name is valid if it is not null, not
    * an empty String and ...
    *
    * @param localName the local name
    * @exception com.scapatech.xtal.QNameException if the provided argument
    *            is not a valid local name
    */
   private void validateLocalName(String localName) throws SDOMException {
      if (localName == null) {
         throw new QNameException(QNameException.INVALID_LOCALNAME);
      } else if (localName.equals(emptyString)) {
         throw new QNameException(QNameException.INVALID_LOCALNAME);
      }
      // minimum tests
      // requires more tests to check for valid qname
   }
   
   
   /**
    * Tests if the provided Namespace is valid, throws an
    * exception otherwise. A is valid if it is not null.
    *
    * @param ns the namespace
    * @exception com.scapatech.xtal.QNameException if the provided argument
    *            is not a valid namespace
    */
   private void validateNamespace(Namespace ns) throws QNameException {
      //if (ns == null) {
      //   throw new QNameException(QNameException.INVALID_NAMESPACE);
      //}
   }
}
