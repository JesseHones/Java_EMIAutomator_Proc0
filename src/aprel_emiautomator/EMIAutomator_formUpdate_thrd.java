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

/**
 *
 * @author jhones
 */
public class EMIAutomator_formUpdate_thrd extends Thread {
    
    EMIAutomation_ScanStatus theStatus;
    EMIAutomator_eventLog theEventLog;
    jfrm_EMIAutomationMain theMainForm;
    
    public EMIAutomator_formUpdate_thrd(String name){
        super(name);
    }
    
    public void init( EMIAutomator_eventLog theEventLog, EMIAutomation_ScanStatus theStatus, jfrm_EMIAutomationMain theMainForm)
    {
        this.theStatus = theStatus;
        this.theMainForm = theMainForm;
        this.theEventLog = theEventLog;
    }
      // this thread will manage moving through the area scan process based on the status thread
    // the code in here will run in a thread    
    /**
     * start the communication thread that will do send and query
     * thread will monitor the send queue            
     * 
     */
    @Override
    public void run()
    {
        try{
            do{
                theMainForm.updateScanStatus(theStatus);
                Thread.sleep(250);
            }while(!theStatus.killChildren);
        }catch(Exception eX){
            theEventLog.UpdateStatus("EMIAutomatorFrmUpdate_thread: Exception() " + eX.toString());
        }

    }
    
}
