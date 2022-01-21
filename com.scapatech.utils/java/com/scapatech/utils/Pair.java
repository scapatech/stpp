package com.scapatech.utils;


/**
 * Very small class to hold two objects
 */
public class Pair {
    
    public Object first, last;
    
    public Pair(Object first, Object last) {
        this.first = first;
        this.last = last;
    }//end constructor

    public void setFirst(Object x) {
        first = x;
    }//end method

    public Object getFirst() {
        return first;
    }//end method

    public Object getByIndex(int i) {
        if (i == 0) {
            return first;
        } else if (i == 1) {
            return last;
        }//end if
        System.out.println("***Warning: Pair: getByIndex: invalid index ["+i+"]");
        return null;
    }//end method

    public void setLast(Object x) {
        last = x;
    }//end method

    public Object getLast() {
        return last;
    }//end method

    public boolean hasNulls() {
        if (last == null ||
            first == null) {
            return true;   
        } else {
            return false;
        }//end if
    }//end method

    public String toString() {
        return "("+first+","+last+")";
    }//end method

}//end method