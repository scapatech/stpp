package com.scapatech.utils;

import java.awt.event.*;

import javax.swing.*;

import java.math.*;

/**
 * a class which automatically validates its input and makes sure that the 
 * input always conforms to a certain type (e.g. integer, double)
 */
public class JNumberField extends JTextField {
    
    public static final int DOUBLE = 0;
    public static final int INTEGER = 1;
    public static final int LONG = 2;

    private int precision = 4;
    
    private int type = LONG;
    private String oldValidText = "0";

	private String[] temp_valid = new String[]{
			"",
			"-",
			"."	
	};

    private long min_l_value = Long.MIN_VALUE;
    private long max_l_value = Long.MAX_VALUE;

    private double min_d_value = -Double.MAX_VALUE;
    private double max_d_value = Double.MAX_VALUE;
    
    public JNumberField(int type) {
        this.type = type;
        internalConstructor();
    }//end method

    public JNumberField(int columns, int type) {
        super(columns);
        this.type = type;
        internalConstructor();
    }//end method

    public JNumberField(String initialValue, int type) {
        super(initialValue);
        this.type = type;
        internalConstructor();
    }//end method

    public JNumberField(String initialValue, int columns, int type) {
        super(initialValue,columns);
        this.type = type;
        internalConstructor();
    }//end method

    public void setPrecision(int i) {
        precision = i;
        if (i < 1) precision = 1;
    }//end method
    
    public int getPrecision() {
        return precision;   
    }//end method

    public void setMaximum(double d) {
        max_d_value = d;
        max_l_value = (long)d;
        validateSelf();
    }//end method

    public void setMaximum(long l) {
        max_l_value = l;
        if (l > Double.MAX_VALUE) {
            max_d_value = Double.MAX_VALUE;
        } else {
            max_d_value = (double)l;
        }//end if
        validateSelf();
    }//end method

    public void setMaximum(int l) {
        setMaximum((long)l);
    }//end method

    public void setMinimum(double d) {
        min_d_value = d;
        min_l_value = (long)d;
        validateSelf();
    }//end method

    public void setMinimum(long l) {
        min_l_value = l;
        if (l < Double.MIN_VALUE) {
            min_d_value = Double.MIN_VALUE;
        } else {
            min_d_value = (double)l;
        }//end if
        validateSelf();
    }//end method

    public void setMinimum(int l) {
        setMinimum((long)l);
    }//end method

    public void setAndCheckText(String s) {
        super.setText(s);
        validateSelf();
    }//end method

    private void internalConstructor() {
        validateSelf();
        addFocusListener(new FocusHandler());
        addKeyListener(new KeyHandler());
    }//end method

    private void checkType() {
        if (type == DOUBLE) {
            return;
        }//end if
        if (type == INTEGER) {
            return;
        }//end if
        if (type == LONG) {
            return;
        }//end if
        System.out.println("***Warning: invalid type for JNumberField");
    }//end if

    /**
     * true means the number is within its bounds
     */
    private void validateBounds(double d) {
        if (min_d_value > d) {
            setText(""+min_d_value);
        }//end if
        if (max_d_value < d) {
            setText(""+max_d_value);
        }//end if
    }//end method

    /**
     * true means the number is within its bounds
     */
    private void validateBounds(int i) {
        if (min_l_value > i) {
            setText(""+min_l_value);
        }//end if
        if (max_l_value < i) {
            setText(""+max_l_value);
        }//end if
    }//end method
    
    /**
     * true means the number is within its bounds
     */
    private void validateBounds(long l) {
        if (min_l_value > l) {
            setText(""+min_l_value);
        }//end if
        if (max_l_value < l) {
            setText(""+max_l_value);
        }//end if
    }//end method

    /**
     * true means the number is technically invalid but more keypresses
     * could make it valid e.g. "-" could become "-5"
     */
	private boolean isTempValid() {
		for (int i = 0; i < temp_valid.length; i++) {
			if (temp_valid[i].equals(getText())) return true;
		}//end for
		return false;
	}//end method

    /**
     * Make sure that this textfield is a valid double within its bounds
     */
    private void validateBounds() {
    	if (isTempValid()) return;
        if (type == DOUBLE) {
            validateBounds(Double.parseDouble(getText()));
        } else if (type == LONG) {
            validateBounds(Long.parseLong(getText()));
        } else if (type == INTEGER) {
            validateBounds(Integer.parseInt(getText()));
        }//end if
    }//end method

    /**
     * Make sure that this textfield is a valid double
     */
    private void validateSelf() {
        validateSelfNoPrecision();
        //
        //At this point we have a valid number
        //
        validatePrecision();
    }//end method

    /**
     * Make sure that this textfield is a valid double
     */
    private void validateSelfNoPrecision() {
        if (type == DOUBLE) {
            validateDouble();
        } else if (type == LONG) {
            validateLong();
        } else if (type == INTEGER) {
            validateInteger();
        }//end if
        validateBounds();
    }//end method


    public void validatePrecision() {
        if (type == DOUBLE) {
            try {
                double d = Double.parseDouble(getText());
                setText(rounder(d));
            } catch (Exception e) {
                //do nothing
            }//end try catch
        }//end if
    }//end method

    /**
     * Make sure that this textfield is a valid Integer
     */
    private void validateInteger() {
        String text = getText();

        // a nullstring is valid until focus is lost
    	if (isTempValid()) return;

        // any other entry must be a valid Long
        try {
            Integer.parseInt(text);
            oldValidText = text;
        } catch (NumberFormatException x) {
            setText(oldValidText);
        }//end try catch
                
        repaint();   

    }//end method

    /**
     * Make sure that this textfield is a valid Long
     */
    private void validateLong() {
        String text = getText();

        // a nullstring is valid until focus is lost
    	if (isTempValid()) return;

        // any other entry must be a valid Long
        try {
            Long.parseLong(text);
            oldValidText = text;
        } catch (NumberFormatException x) {
            setText(oldValidText);
        }//end try catch
                
        repaint();   

    }//end method

    /**
     * Make sure that this textfield is a valid double
     */
    private void validateDouble() {
        String text = getText();

        // a nullstring is valid until focus is lost
        // but the valid old text cannot be nullstring
    	if (isTempValid()) return;

        // floats and doubles can have d or f after them, but I dont want this
        if (text.toLowerCase().endsWith("f") ||
            text.toLowerCase().endsWith("d")) {
            text = oldValidText;
            setText(oldValidText);
        }//end if

        // any other entry must be a valid Long
        try {
            //new Double(text);
            Double.parseDouble(text);
            oldValidText = text;
        } catch (NumberFormatException x) {
            setText(oldValidText);
        }//end try catch
                
        repaint();   

    }//end method

    //Listens for keypresses and re-validates the textfield after them
    public class KeyHandler implements KeyListener {
        public void keyReleased(KeyEvent e) {
            validateSelfNoPrecision();
        }//end method
        public void keyPressed(KeyEvent e) {
            validateSelfNoPrecision();
        }//end method
        public void keyTyped(KeyEvent e) {
            validateSelfNoPrecision();
        }//end method
    }//end class

    //Listens for loss of focus and checks for nullstring
    public class FocusHandler implements FocusListener {
        public void focusGained(FocusEvent e) {
            //do nothing            
        }//end method

        public void focusLost(FocusEvent e) {
            String text = getText();
            if (text.equals("")) {
//                setText(oldValidText);
				setText("0");
            }//end if
            setText(trimZeroes(getText()));
            validateSelfNoPrecision();
        }//end method
    }//end class

    /** 
     * Round a double to <code>precision</code> decimal places and return a string
     */
    private String rounder(double d) {
        //the number is 0.0 / 0.0 - which we want to be 0.0, not NaN
        if (Double.isNaN(d)) {
            return "Error";
        }//end if
        
        if (Double.isInfinite(d)) {
            if (d > 0) {
                return "+ Infinity";
            } else {
                return "- Infinity";
            }//end if
        }//end if

        StringBuffer formatString = new StringBuffer("#.");
        for (int i = 0; i < precision; i++) {
            formatString.append("0");
        }//end for

        try {
            java.text.DecimalFormat tmp = new java.text.DecimalFormat(formatString.toString());
            return trimZeroes(tmp.format(((new BigDecimal(d)).setScale(precision, BigDecimal.ROUND_HALF_EVEN)).doubleValue()));
        } catch (NumberFormatException e) {
            return "Error";
        }//end try catch
    }//end method

    public String trimZeroes(String s) {
    	if (s.indexOf('.') != -1) {
        	while (s.endsWith("00")) {
    	        s = s.substring(0,s.length()-1);
	        }//end while
    	}//end if
        while (s.startsWith("0")) {
        	if (s.length() > 1) {
	    	   	if (s.charAt(1) != '.') {
		            s = s.substring(1,s.length());
	        	} else {
	        		break;
	    	   	}//end if
        	} else {
        		break;	
        	}//end if
        }//end while
        return s;
    }//end method

}//end class    
