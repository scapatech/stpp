package com.scapatech.sdom;


import java.net.URL;
import java.net.MalformedURLException;


/**
 * <code>Namespace</code> is used to represent the namespace of an element
 * in the context of an XML document. The namespace is defined by a unique
 * URI. A namespace may be associated with a String which will serve as 
 * prefix for an element name, thus associating the element with the 
 * namespace.
 * <BR>
 * <code>Namespace</code> have to be specified for <code>QName</code>
 * objects.
 * 
 * @see com.scapatech.sdom.QName
 */
public class Namespace implements Cloneable{
   private String namespacePrefix;
   private URL namespaceURI; // should be URI (available in JDK 1.4)
   
   
    public Object clone() {
        Namespace o = null;
        
        try {
           o = (Namespace)super.clone();   
        } catch(CloneNotSupportedException ex) {
           ex.printStackTrace(); 
        }
        // clone handles
        if (o.namespacePrefix != null) {
           o.namespacePrefix = new String( o.namespacePrefix );   
        }
        if (o.namespaceURI != null) {
           try {
              o.namespaceURI = new URL(o.namespaceURI.toString());
           } catch(MalformedURLException ex) {
              // this can not happen, otherwise there would be no URL object
              // to clone
              ex.printStackTrace();
              o.namespaceURI = null;
           }
        }
        
        return o;
    }
   
   /**
    * Creates an instance of <code>Namespace</code>.
    *
    * @param prefix a String representing the prefix used with elements that
    *        are part of this namespace, a null prefix is interpreted as the
    *        defualt prefix which is an empty String
    * @param uriString a String representing the URI that defines this namespace
    * @exception com.scapatech.xtal.NamespaceException if the provided uriString
    *            is invalid
    */
   public Namespace(String prefix, String uriString) throws SDOMException {
      try {
         this.namespaceURI = new URL(uriString);
      } catch(MalformedURLException ex) {
         throw new NamespaceException(NamespaceException.INVALID_URI); 
      }
      this.namespacePrefix = prefix;
   }
   
   
   /**
    * Creates an instance of <code>Namespace</code>.
    *
    * @param prefix a String representing the prefix used with elements that
    *        are part of this namespace, a null prefix is interpreted as the
    *        defualt prefix which is an empty String
    * @param uri the URI that defines this namespace
    * @exception com.scapatech.xtal.NamespaceException if the provided uri
    *            is invalid
    */
   public Namespace(String prefix, URL uri) throws SDOMException {
      if (uri != null) {
         this.namespaceURI = uri;
      } else {
         throw new NamespaceException(NamespaceException.INVALID_URI);
      }
      this.namespacePrefix = prefix;
   }
   
   
   /**
    * Returns the namespace prefix.
    */
   public String getPrefix() {
      return this.namespacePrefix;
   }
   
   
   /**
    * Returns the namespace URI.
    */
   public URL getURI() {
      return this.namespaceURI;
   }
   
   
   /**
    * Returns a String representation of the namespace URI.
    */
   public String getURIString() {
      return this.namespaceURI.toString();
   }
   
   
   /**
    * Returns true if the provided <code>Namespace</code> is identical to this
    * <code>Namespace</code>, false otherwise. Two <code>Namespace</code>s are
    * identical if their URIs are identical.
    *
    * @param ns the namespace to be compared
    */
   public boolean isIdenticalNamespace(Namespace ns) {
      return ns.getURI().equals(namespaceURI); // ????
   }
    
}
