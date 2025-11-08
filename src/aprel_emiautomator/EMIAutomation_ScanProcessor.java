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
 * @author JHones
 */
public class EMIAutomation_ScanProcessor {
    EMIAutomator_eventLog theEventLog;
    
    
    EMIAutomation_EMISight_driver theEMISightDriver;
    EMIAutomation_ScanStatus theScanStatus;
    
    
    public EMIAutomation_ScanProcessor0_EMISightSpecAn_thrd theSpecAn_scan_thrd;
    public EMIAutomation_ScanProcessor1_EMISightPassFail_thrd thePassFail_scan_thrd;
    public EMIAutomation_ScanProcessor0_EMISightSpecAn_BatchFreq_thrd theSpecAn_BatchFreq_thrd;
    public EMIAutomation_ScanProcessor2_EMISightUserValue_thrd theUserValue_scan_thrd;
    
    private boolean initialized;
    
    
    //***************************************************************
    // external instrument driver pointer
    // change instrument code in the class methods
    //***************************************************************
    External_TCPIP_InstrumentDriver myExternalInstrument;
    
    
    
    //assumed that theEventLog object has been instantiated
    EMIAutomation_ScanProcessor(EMIAutomator_eventLog theEventLog)
    {    
        this.theEventLog = theEventLog;
        this.initialized = false;
        theScanStatus = new EMIAutomation_ScanStatus();
    }
    
    
    
    public void initComm(String ipAddress, int port){
        
        boolean blnResult;
        
        try{
            //initilizing driver
            theEventLog.UpdateStatus("ScanProcessor: Init EMISight driver.");
            theEMISightDriver = new EMIAutomation_EMISight_driver(theEventLog);
            theEMISightDriver.init(ipAddress, port);

            //testing driver
            theEventLog.UpdateStatus("ScanProcessor: testing EMISight driver.");
            theEventLog.UpdateStatus(theEMISightDriver.idn());

            initialized = true;
        }catch(Exception eX){
            theEventLog.UpdateStatus("ScanProcessor.initCom() Exception: " + eX.toString());
        }
                
    }
    
    public void initExternalComm(String ipAddress, int port){
         try{
            //initilizing driver
            theEventLog.UpdateStatus("ScanProcessor: Init initExternalComm driver.");
            myExternalInstrument  = new  External_TCPIP_InstrumentDriver(theEventLog);
            myExternalInstrument.init(ipAddress, port);

            //testing driver
            theEventLog.UpdateStatus("ScanProcessor: testing initExternalComm driver.");
            theEventLog.UpdateStatus(theEMISightDriver.idn());

            initialized = true;
        }catch(Exception eX){
            theEventLog.UpdateStatus("ScanProcessor.initExternalComm() Exception: " + eX.toString());
        }
    }
    
    
    
    //init the scan mode thread, start the threads for the scan mode, 
    public void startAreaScan_EMISightSpecAn()
    {
        try{
            if(initialized){

                 //instantiate the areascan thread
                 theSpecAn_scan_thrd = new EMIAutomation_ScanProcessor0_EMISightSpecAn_thrd("EMISightSpecAn_scan_thrd");
                 
                //initialize the thread by passing the appropriate objects
                theSpecAn_scan_thrd.init(this, theEventLog);
                
                //start the thread
                theSpecAn_scan_thrd.start();
                
            }else{

                //warn user that the scanProcessor must be initialized
                //this will automatically setup the communications between emisight and the drivers
            }
        }catch(Exception eX){
            theEventLog.UpdateStatus("ScanProcessor.startAreaScan_EMISight() Exception: " + eX.toString());
        }
        
    }
    
    public void startAreaScan_EMISightSpecAn_batchFreq(){
        
        try{
            if(initialized){

                 //instantiate the areascan thread
                 theSpecAn_BatchFreq_thrd = new EMIAutomation_ScanProcessor0_EMISightSpecAn_BatchFreq_thrd("EMISightSpecAn_BatchFreq_scan_thrd");
                 
                //initialize the thread by passing the appropriate objects
                theSpecAn_BatchFreq_thrd.init(this, theEventLog);
                
                //start the thread
                theSpecAn_BatchFreq_thrd.start();
                
            }else{

                //warn user that the scanProcessor must be initialized
                //this will automatically setup the communications between emisight and the drivers
            }
        }catch(Exception eX){
            theEventLog.UpdateStatus("ScanProcessor.startAreaScan_EMISightSpecAn_Batch() Exception: " + eX.toString());
        }
    }
    
    public void startAreaScan_EMISightPassFail()
    {
        try{
            if(initialized){
                
                //instantiate the areascan thread
                 thePassFail_scan_thrd = new EMIAutomation_ScanProcessor1_EMISightPassFail_thrd("EMISightPassFail_scan_thrd");
                 
                //initialize the thread by passing the appropriate objects
                thePassFail_scan_thrd.init(this, theEventLog);
                
                //start the thread
                thePassFail_scan_thrd.start();

            }else{

                //warn user that the scanProcessor must be initialized
                //this will automatically setup the communications between emisight and the drivers
            }
        }catch(Exception eX){
            theEventLog.UpdateStatus("ScanProcessor.startAreaScan_EMISightPassFail() Exception: " + eX.toString());
        }
        
    }
    
    public void startAreaScan_EMISightUserValue()
    {
        try{
            if(initialized){
                
                //instantiate the areascan thread
                 theUserValue_scan_thrd = new EMIAutomation_ScanProcessor2_EMISightUserValue_thrd("EMISightUserValue_scan_thrd");
                 
                //initialize the thread by passing the appropriate objects
                theUserValue_scan_thrd.init(this, theEventLog);
                
                //start the thread
                theUserValue_scan_thrd.start();

            }else{

                //warn user that the scanProcessor must be initialized
                //this will automatically setup the communications between emisight and the drivers
            }
        }catch(Exception eX){
            theEventLog.UpdateStatus("ScanProcessor.startAreaScan_EMISightUserValue() Exception: " + eX.toString());
        }
        
    }
    
    
    public void startAreaScan_EMISightRobot(){
        try{
            if(initialized){

            }else{

                //warn user that the scanProcessor must be initialized
                //this will automatically setup the communications between emisight and the drivers
            }
        }catch(Exception eX){
            theEventLog.UpdateStatus("ScanProcessor.startAreaScan_EMISightRobot() Exception: " + eX.toString());
        }

    }
    
    //set stop flag
    //ask EMISight to pres stop button
    //ask emisight to close measurement and data review form
    //set all scan variables to 0
    public void stopResetEMIS_Scan(){
        try{
            if(initialized){ 
                
                //set flag to close any scaning thread
                theScanStatus.stopScan = true;
                
                //press the stop button in the measurement form
                theEMISightDriver.stopScan();
                //close dataReview or measurement form
                theEMISightDriver.resetScan();
                
                theScanStatus.reset();
                
            }else{

                //warn user that the scanProcessor must be initialized
                //this will automatically setup the communications between emisight and the drivers
            }
        }catch(Exception eX){
            theEventLog.UpdateStatus("ScanProcessor.stopResetScan() Exception: " + eX.toString());
        }
    }
    
    //clear stop flag
    //set all variables to 0
    public void resetAutomator_scan()
    {
        theScanStatus.stopScan = false;
        theScanStatus.reset();
        
    }
    
}
