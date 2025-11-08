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
import java.awt.*;
import java.awt.event.*;
import javax.swing.plaf.*;

/**
 *
 * @author JHones
 */
public class APREL_EMIAutomator {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {        
        // TODO code application logic here
        
        try{
            UIManager.setLookAndFeel( "javax.swing.plaf.nimbus.NimbusLookAndFeel");

            jfrm_EMIAutomationMain frmMAIN = new jfrm_EMIAutomationMain();
            // Set Motif L&F on any platform        
            frmMAIN.setVisible(true);

            
        }catch(Exception eX){
        
        }
        
    }
}
