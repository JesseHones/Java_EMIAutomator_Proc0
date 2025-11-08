/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package aprel_emiautomator;
import java.io.*;
import java.util.HashSet;
import java.util.Set;

/**
 *
 * @author JHones
 */
public class EMIAutomation_ScanProcessor2_EMISightUserValue_thrd  extends Thread{
    EMIAutomation_EMISight_driver theEMISightDriver;
    EMIAutomator_eventLog theEventLog;
    EMIAutomation_ScanStatus theScanStatus;
    External_TCPIP_InstrumentDriver myExternalDriver;
    EMIAutomation_ScanProcessor theProcessor;
    
    
    public EMIAutomation_ScanProcessor2_EMISightUserValue_thrd(String thrdName)
    {
        super(thrdName);               
    }
    
    public void init(EMIAutomation_ScanProcessor theProcessor, EMIAutomator_eventLog theEventLog)
    {
        this.theProcessor = theProcessor;
        this.theEMISightDriver = theProcessor.theEMISightDriver;
        this.theEventLog = theEventLog;
        this.theScanStatus = theProcessor.theScanStatus;
        myExternalDriver = theProcessor.myExternalInstrument;
        theProcessor.theScanStatus.stopScan = false;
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
        
     String status;
        int numSPLayers;
        int numXpts;
        int numYpts;
        int numTheta;
        
        int i,j,k,l;
        
        boolean blnResult;
        
        try{
        
            // we will assume that the connection has been made in ScanProcessor.init()
            // init communication with emisight
            status = theEMISightDriver.idn();

            theEventLog.UpdateStatus("EMISightPassFail_thrd(): EMISight init = " + status);

            if(status.length() > 1){
                
                theProcessor.stopResetEMIS_Scan();
        
                theProcessor.resetAutomator_scan();
            
                theEventLog.UpdateStatus("PassFail_thrd: loadLast");
                // load profile
                //if profileName == loadLast
                if(theScanStatus.profileName.toUpperCase().startsWith("LASTPROFILE") )
                {
                    //load the last profile if the user does not want to use the xyz points from a previous scan
                    if(!theScanStatus.emiPointsFromFile){
                        theEMISightDriver.loadLast();
                    }
                }else{
                    //load the last profile if the user does not want to use the xyz points from a previous scan
                    if(!theScanStatus.emiPointsFromFile){
                        //load profile name
                        theEMISightDriver.loadProfile(theScanStatus.profileName);
                    }
                }
                
                // set the scan mode 2 = userValue mode
                theEventLog.UpdateStatus("userValue_thrd: SetScanType");
                blnResult = theEMISightDriver.setScanType(2);
                
                //set userValueUnit and frequency in EMIAutomation_ScanStatus class
                theEMISightDriver.setUserUnit(theScanStatus.userUnit);
                theEMISightDriver.setUserFreq(theScanStatus.userFreq);                                
                if(blnResult){
                    
                    //get numSPLayers
                    numSPLayers = theEMISightDriver.getNumSP();
                    
                    theEMISightDriver.startScan();
                    
                    Thread.sleep(2000);
                    
                    for(i=1; i < numSPLayers;i++)
                    {
                        numTheta = theEMISightDriver.getNumTheta(i);
                        numXpts = theEMISightDriver.getNumXpts(i);
                        numYpts = theEMISightDriver.getNumYpts(i);
                        
                        //we subtract 1 because we start counting at 0
                        theScanStatus.totalLayers = numSPLayers - 1;
                        theScanStatus.totalTheta = numTheta;
                        theScanStatus.totalXpoints = numXpts;
                        theScanStatus.totalYpoints = numYpts;
                        theScanStatus.totalScanPointsLayer = numTheta*numXpts*numYpts;
                        for(j=0;j<numTheta;j++){
                        
                            for(k=0;k < numXpts;k++){
                            
                                
                                for(l=0; l<numYpts; l++){
                                    
                                    //**********************************
                                    //if in manualMode wait for move next button to be pressed in GUI
                                    //**********************************
                                    waitManualRobot();
                                    
                                    //tell EMISight to move the robot to the next Point                                     
                                    while(!theEMISightDriver.nextPoint() && !theScanStatus.stopScan){
                                        Thread.sleep(25);
                                    };
                                    
                                    //wait until emisight move robot to the first point
                                    do{
                                        
                                        Thread.sleep(25);  //avoid busy wait to reduce system resource crash
                                    }while(!theEMISightDriver.isRobotReady() && !theScanStatus.stopScan);
                                    
                                    
                                     //**********************************
                                    //if in manualMode wait for initExternal button to be pressed in GUI
                                    //**********************************
                                    waitExternalInst();
                                    
                                    //************************
                                    //NOTE to USER
                                    //************************
                                    
                                    //poll or initiate external instrument
                                    //you must write code to do so...
                                    //example:
                                    
                                     // myExternalDriver.initMeas();
                                    
                                    //  -> send init command -> should be sent in similar way to EMISightDriver class on separate thread
                                    //   -> result will be save in the scanStatus flag
                                    //wait for the flag in theScanStatus to clear indicating that initCommand has finished
                                    
                                    //do{
                                    //  Thread.sleep(25); //avoid busy wait to reduce system resource crash
                                    //}while(!myExternalDriver.isReady());
                                    
                                    //get trace and read data string
                                    
                                    
                                    //*****************************************
                                    //add code here to poll the status of the DUT (PASS or FAIL)
                                    theScanStatus.scanState = 2;                                    
                                    Thread.sleep(250);
                                    //****************************************
                                    
                                    //************************
                                    //END NOTE to USER
                                    //************************
                                    
                                    //**********************************
                                    //if in manualMode wait for init Measure button to be pressed in GUI
                                    //**********************************
                                   waitManualMeasure();
                                                                                                     
                                    //send the userValue result to EMISight                                                                      
                                   theEMISightDriver.setUserValue(theScanStatus.userValue);
                                                                      
                                    //save the userValue result to the measurement log by sending 
                                    //init to the emisight pass/fail spectrum analyzer
                                    while(!theEMISightDriver.initMeas() && !theScanStatus.stopScan){
                                        Thread.sleep(25);
                                    };
                                    
                                    //wait until EMISight spectrum analyzer has finished aquisition
                                    do{
                                        
                                        Thread.sleep(25); //avoid busy wait to reduce system resource crash
                                    }while(!theEMISightDriver.isMeasReady() && !theScanStatus.stopScan);
                                    
                                    
                                    //update the scanStatus object 
                                    theScanStatus.curLayer = i;
                                    theScanStatus.curTheta = j + 1;
                                    theScanStatus.curXpoint = k + 1;
                                    theScanStatus.curYpoint = l + 1;
                                    
                                    theScanStatus.scannedPoints ++;
                                    
                                    if(theScanStatus.stopScan){
                                        break;
                                    }
                                    
                                }//next l -> x pts
                                if(theScanStatus.stopScan){
                                    break;
                                }
                            }//next k -> y pts
                            if(theScanStatus.stopScan){
                                break;
                            }
                        
                        }//next j -> theta
                        
                        if(theScanStatus.stopScan){
                            break;
                        }

                    }//next i -> SPLayers
                  
                    
                }//end setScanType pass/fail test
                else{
                    theEventLog.UpdateStatus("ScanProc_PassFail_thrd(): setScanType failed.");
                }
            }else{
                theEventLog.UpdateStatus("EMISightPassFail_thrd(): EMISight init failed, ending thread");
            }
            
            theEventLog.UpdateStatus("EMISightPassFail_thrd(): Scan Finished.");            
            theScanStatus.reset();
            
        }catch(Exception eX){
            theEventLog.UpdateStatus("EMISightPassFail_thrd() Exception: " + eX.toString());
            
        }
    }
    
    
    
    private void waitManualRobot(){
        try{
            theScanStatus.scanState = 0;
            
            if(theScanStatus.manualScanMode){
                //wait for button
                do{

                    Thread.sleep(25);  //avoid busy loop to reduce system resource crash
                }while(theScanStatus.waitRobot && !theScanStatus.stopScan);
                theScanStatus.waitRobot = true;
            }
            
        }catch(Exception eX){
            theEventLog.UpdateStatus("EMISighPassFail_thrd.waiManualRobot() Exception: " + eX.toString());
        }
    
    }
    
 
    private void waitExternalInst(){
        try{
            theScanStatus.scanState = 1;
            if(theScanStatus.manualScanMode){
                //wait for button
                do{

                    Thread.sleep(25);  //avoid busy loop to reduce system resource crash
                }while(theScanStatus.waitExternal && !theScanStatus.stopScan);
                theScanStatus.waitExternal = true;
            }else{
            
                Thread.sleep(250);
            }
            
        }catch(Exception eX){
            theEventLog.UpdateStatus("EMISighPassFail_thrd.waitExternalInst() Exception: " + eX.toString());
        }
    }
    
       
    private void waitManualMeasure(){
        try{
            theScanStatus.scanState = 3;
            if(theScanStatus.manualScanMode){
                //wait for button
                do{
                    Thread.sleep(25);  //avoid busy loop to reduce system resource crash
                }while(theScanStatus.waitMeasure && !theScanStatus.stopScan);
                theScanStatus.waitMeasure = true;
            }
        }catch(Exception eX){
            theEventLog.UpdateStatus("EMISighPassFail_thrd.waiManualMeasure() Exception: " + eX.toString());
        }    
    }
    
    
}
