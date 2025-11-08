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
 * @author XPMUser
 */
public class External_TCPIP_InstrumentDriver {
      EMIAutomation_TCPComm theComm;
     EMIAutomator_eventLog theEventLog;
     
     public int timeOutMax;
    
    public External_TCPIP_InstrumentDriver(EMIAutomator_eventLog theEventLog){
        //this is a communication stream assumed to be opened        
        this.theEventLog = theEventLog;
        
        timeOutMax = 100;
    }     
    
    
    
    //setup the thread and connect to the port
    public void init(String ipAddress, int port)
    {
        try{
            
           //************************
            //NOTE to USER
            //************************
            //
            // add code here to communicate with your test device status
            // -> if you want to use a VISA (NIVisa or AgilentVISA)
            // -> you will need to write your own wrapper class for the visa32.dll
            // then instantiate that wrapper class instead of EMIAutomation_TCPComm class
            //************************
            //END NOTE to USER
            //************************
            
          /*  
          theComm = new EMIAutomation_TCPComm("External_TCPIP_InstrumentDriver_Comms_thrd");
        
          //pass arguments to the object
          theComm.initComm(ipAddress, port, theEventLog);
          //start the thread which will then connect to the server
          //and send/query based on the message queue    
          theComm.start();
         
          Thread.sleep(100);
          */
        }catch(Exception eX){
            theEventLog.UpdateStatus("External_TCPIP_InstrumentDriver.init() Exception: " + eX.toString());
        }
        
        
    }
    
     //push a command onto the driver messagequeue
    public String idn()
    {
        try
        {
            return  theComm.query("*IDN?", timeOutMax);
        }catch(Exception eX){
            theEventLog.UpdateStatus("External_TCPIP_InstrumentDriver.init() Exception: " + eX.toString());
        }
        
        return "";
    }
    
    
    //send the init command to initiate the measurement
    public void initMeas()
    {       
        try{        
            theComm.send("initMeas");        
        }catch(Exception eX){
            theEventLog.UpdateStatus("External_TCPIP_InstrumentDriver.initMeas() Exception: " + eX.toString());
        }
    }
    
    
    //return status register 
    //typically *opc to prime register, followed by *opc?
    public boolean isMeasReady(){
        
        /* EXAMPLE CODE -> UNCOMMENT if using real device
        String strResult;
        int result;
        
        try{
            //timeout should be a long time as it may take up to 3 minutes for analyzer to init
            //100 = 1 second timeOut
            strResult = theComm.query("MEASRDY", 3000).trim();
            
            if(strResult.length() == 1){
                result = Integer.parseInt(strResult.trim());
                
                if(result == 1){
                    return true;
                }else{
                    return false;
                }
                
            }else{
                //query result is not 0 or 1 or has extra characters
                theEventLog.UpdateStatus("External_TCPIP_InstrumentDriver.isMeasReady() unexpected result: " + strResult);
                return false;
            }
        
        }catch(Exception eX){
            theEventLog.UpdateStatus("External_TCPIP_InstrumentDriver.isMeasReady() Exception: " + eX.toString());
        }
        */
        
        return true;
    
    }
    
    
    public double getMeasurementValue(int indexFreq)
    {
        return 0;
    }
    
    public double setFrequency(double startF, double stopF)
    {
    
        return 0;
    }
    
    
    //get trace
    public void close()
    {
        theComm.killChildren = true;
    }
    
    
    //*************************************
    //*************************************
    ///add as many commands as needed
    //*************************************
    //*************************************
    
    
    
}
