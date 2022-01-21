package com.scapatech.sdom.utils.version;


import com.scapatech.sdom.SDOMException;


public class UnsupportedVersionException extends SDOMException {
    
    public UnsupportedVersionException() {
    }
    
    
    public UnsupportedVersionException(String message) {
        super(message);   
    }
}
