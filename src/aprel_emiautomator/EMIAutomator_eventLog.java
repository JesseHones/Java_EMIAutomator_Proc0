/*
 * EMIS Scan Automator v. 1.0 for EMISight 4.2.1271
 * Designed, and implimentd by Jesse Hones, October 16, 2012
 * Copyright 2012
 * This code is to be used for educational purposes
 * This code is not authorized for distribution
 * contact the author for authorization if you want to distribute code to third party
 * jessehones@gmail.com
 */


package aprel_emiautomator;

import javax.swing.*;

/**
 *
 * @author JHones
 */
public class EMIAutomator_eventLog {    
    JTextArea theTxtStatus;
    
    public EMIAutomator_eventLog(JTextArea txtStatus){
        this.theTxtStatus = txtStatus;
        txtStatus.setText("APREL EMISight Automator example 1.0 for EMISight 4.2 Automation Server. \r\n\r\n");
    }
    
    public void UpdateStatus(String theStatus)
    {
        //limit the size of the jText for optimal performance
        if(theTxtStatus.getText().length() > 12500)
        {
            theTxtStatus.setText("");
        }
        
        //new java.text.SimpleDateFormat("HH:mm:ss:SSS").format(new java.util.Date()) + " "
        theTxtStatus.append( new java.text.SimpleDateFormat("HH:mm:ss:SSS").format(new java.util.Date()) + " " + theStatus +  "\r" + "\n");  
        theTxtStatus.moveCaretPosition(theTxtStatus.getLineCount());
       
        //make the textArea scroll to the bottom
        theTxtStatus.selectAll();
    }
    
    
}
