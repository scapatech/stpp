package com.scapatech.sdom;



public class Comment {
    private String content = "";
    
    public Comment(String comment) {
        setComment(comment);   
    }
    
    protected void setComment(String comment) {
        if (comment != null) {
            this.content = comment; 
        }
    }
    
    public String getComment() {
        return content;   
    }
}