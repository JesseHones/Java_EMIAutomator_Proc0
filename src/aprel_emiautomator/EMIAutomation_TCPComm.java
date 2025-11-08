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

import java.io.*;
import java.net.*;
import java.lang.*;

    

/**
 *
 * @author JHones
 */
public class EMIAutomation_TCPComm  extends Thread{
    
    boolean killChildren;
    
    Socket theSocket;
    EMIAutomator_eventLog theEventLog;
    String ipAddress;
    int port;
    int timeOut;
    
    String[] sendQueue;
    int sendStart, sendStop;
    String[] queryQueue;
    int queryStart, queryStop;
    
    String[] incomingQueue;
    int incomingStart, incomingStop;
    
    
    public EMIAutomation_TCPComm(String thrdName)
    {
        super(thrdName);               
    }
    
    
    
    public boolean initComm(String ipAddress, int port, EMIAutomator_eventLog theEventLog)
    {       
        try{
            
            this.theEventLog = theEventLog;
            this.ipAddress = ipAddress;            
            this.port = port;
            
            killChildren = false;
            
            sendStart = 0;
            sendStop = 0;            
            sendQueue = new String[20];   
            
            queryStart = 0;
            queryStop = 0;            
            queryQueue = new String[20];  
            
            incomingStart = 0;
            incomingStop = 0;            
            incomingQueue = new String[20]; 
            
            timeOut = 100;        
            
        }catch(Exception eX)
        {
            theEventLog.UpdateStatus("TCPComm.initComm() Exception: " + eX.toString());
            return false;
        }
        
        return true;
    }
    
    
    
    
    //the code in here will run in a thread    
    /**
     * start the communication thread that will do send and query
     * thread will monitor the send queue            
     * 
     */
    
    //sendqueue will be serviced first -> until queue empty
    //then query queue will be serviced -> until empty
    
    @Override
    public void run()
    {
        String tmpMessage;
        ObjectOutputStream theOutputStream; 
        ObjectInputStream theInputStream;
        String incoming;
        char tmpChar;
        
        char[] charBuffer;
        int timeOutCtr;
        
        boolean blnQuery;
        boolean done;
        try{
            
            charBuffer = new char[256];
            
            if(ipAddress.toUpperCase().contains("LOCALHOST")){
                //get the current ipAddress
               try{
                   
                   InetAddress addr = InetAddress.getLocalHost();
                   ipAddress = addr.getHostAddress();
               }catch(Exception eX){
                   theEventLog.UpdateStatus("TCPComm.run: Exception: " + eX.toString());
               }
            }
            
            theEventLog.UpdateStatus("TCPComm.run: connecting to: " + ipAddress);
            //connect to the socket
            theSocket = new Socket(ipAddress, port);
                        
            BufferedReader inputStream =
               new BufferedReader(new InputStreamReader(theSocket.getInputStream()));
            DataOutputStream outputStream = new DataOutputStream(theSocket.getOutputStream()); 
                        
            do{
                tmpMessage = popSendQueue();
                if(tmpMessage.length() < 1){
                    tmpMessage = popQueryQueue();
                
                    blnQuery = true;
                   
                }else{
                    blnQuery = false;
                }
                
                if(tmpMessage.length() > 0)
                {
                    if(blnQuery){
                        theEventLog.UpdateStatus("TCP_thrd: query_send: " + tmpMessage);
                    }else{
                        theEventLog.UpdateStatus("TCP_thrd: sending: " + tmpMessage);
                    }
                    
                    if(!tmpMessage.endsWith("\n")){
                        tmpMessage += "\n";
                    }
                    
                    //figure out if it is a send or a query
                    //asume all query for now        
                     outputStream.write(tmpMessage.getBytes());
                     
                     //force the output stream to send the data
                     outputStream.flush();
                    
                    
                     if(blnQuery)
                     {
                         done = false;
                         timeOutCtr = 0;
                         do{
                            
                           //wait for input stream
                           if( inputStream.ready()){
                                
                              //reads one at a time
                              incoming = inputStream.readLine();

                              //prevent \n and null from being processed
                              if((incoming.trim() != "") && (incoming.length() >= 1)){
                                pushIncomingQueue(incoming);  
                                done = true;
                              }
                           }  
                           
                           timeOutCtr ++;
                           Thread.sleep(25);
                         }while((!done) && timeOutCtr < timeOut);   
                         
                         if(timeOutCtr >= timeOut){
                            theEventLog.UpdateStatus("TCPthrd: timeOut: " + tmpMessage);
                         }
                     } //end query
                }//end if         
                
                Thread.sleep(25);
              
            }while(!killChildren);
            
            inputStream.close();
            outputStream.close();
            theSocket.close();
            
        }catch(Exception eX){
            theEventLog.UpdateStatus("TCPComm.CommRUN() Exception: " + eX.toString());
        }        
    }
    
    
    private String popSendQueue()
    {
        String theMessage;
        try
        {
            if(sendStart!= sendStop){
                theMessage = sendQueue[sendStart];
                sendStart ++;
                
                if(sendStart >= sendQueue.length){
                    sendStart = 0;
                }     
                
                return theMessage;
                
            }else{
                return "";
            }
            
        }catch(Exception eX)
        {
            theEventLog.UpdateStatus("TCPComm.popSend() Exception: " + eX.toString());
        }
    
        return "";
    }
    
    
    public void send(String strSend)
    {    
        //push string onto sendQueue
         try{
             sendQueue[sendStop] = strSend;
             sendStop ++;
             
             if(sendStop >= sendQueue.length)
             {
                 sendStop = 0;
             }             
        }catch(Exception eX)
        {
            theEventLog.UpdateStatus("TCPComm.send() Exception: " + eX.toString());
        }
    }
    
    
    //timeOut -> 100 = 1 second
    public String query(String strQuery, int timeOut){
        
        String incoming;
        this.timeOut = timeOut;
        incoming = "";
        int timeOutCtr;
        //push string onto sendQueue
         try{
             queryQueue[queryStop] = strQuery;
             queryStop ++;
             
             if(queryStop >= queryQueue.length)
             {
                 queryStop = 0;
             }
             
             
        
             //listen for response
             timeOutCtr = 0;
             do{
                 //wait for the listening thread to send feedback
                incoming = popIncomingQueue();
                
                Thread.sleep(15);
                timeOutCtr ++;
             }while(("".equals(incoming))&&(timeOutCtr < timeOut));
             
             if(timeOutCtr >= timeOut){
                 //timeout error
                 theEventLog.UpdateStatus("query() send: " + strQuery.trim() + " timed out error.");
                 return "";
             }else
             {                 
                 theEventLog.UpdateStatus("query() recieved: " + incoming.trim());
                 return incoming;
             }
             
             
        }catch(Exception eX)
        {
            theEventLog.UpdateStatus("TCPComm.Query() Exception: " + eX.toString());
        }
  
        return "";
    }
    
    
    private String popQueryQueue()
    {
        String theMessage;
        try
        {
            if(queryStart!= queryStop){
                theMessage = queryQueue[queryStart];
                queryStart ++;
                
                if(queryStart >= queryQueue.length){
                    queryStart = 0;
                }     
                
                return theMessage;
                
            }else{
                return "";
            }
            
        }catch(Exception eX)
        {
            theEventLog.UpdateStatus("TCPComm.popQuery() Exception: " + eX.toString());
        }
    
        return "";
    }
    
    
    private void pushIncomingQueue(String incoming){
        //push string onto sendQueue
         try{
             incomingQueue[incomingStop] = incoming;
             incomingStop ++;
             
             if(incomingStop >= incomingQueue.length)
             {
                 incomingStop = 0;
             }             
        }catch(Exception eX)
        {
            theEventLog.UpdateStatus("TCPComm.incomingPush() Exception: " + eX.toString());
        }
    }
    
    private String popIncomingQueue(){
        String theMessage;
        try
        {
            if(incomingStart!= incomingStop){
                theMessage = incomingQueue[incomingStart];
                
                incomingStart ++;
                
                if(incomingStart >= incomingQueue.length){
                   incomingStart = 0;
                }     
                
                return theMessage;
                
            }else{
                return "";
            }
            
        }catch(Exception eX)
        {
            theEventLog.UpdateStatus("TCPComm.popIncoming() Exception: " + eX.toString());
        }
    
        return "";
    }
    
    public void close()
    {
        try{
        
            theSocket.close();
        
        }catch(Exception eX)
        {
            theEventLog.UpdateStatus("TCPComm.close() Exception: " + eX.toString());            
        }
        
    }
    
    
}

