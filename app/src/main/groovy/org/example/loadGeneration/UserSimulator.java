package org.example.loadGeneration;

import org.example.HTTPHandling.HTTPClientService;
import org.example.HTTPHandling.HttpRequestResult;
import org.example.metricsCollection.MetricsCollector;
import org.example.testScripting.RequestDefinition;
import org.example.testScripting.TestScenario;

import java.io.IOException;

public class UserSimulator implements Runnable{
    private TestScenario scenario;
    private MetricsCollector collector;
    private HTTPClientService httpClientService;
    private int userId;
    public UserSimulator(TestScenario scenario,
                         MetricsCollector collector,int userId){
        this.scenario=scenario;
        this.collector=collector;
        this.httpClientService=new HTTPClientService();
        this.userId=userId;
    }
    @Override
    public void run() {
        for(RequestDefinition request: scenario.getRequests()){
            try{
                HttpRequestResult result = httpClientService.sendHTTPRequest(request);
                collector.logResponseTime(userId,request.getRequestType(),result.responseTimeMillis());
                if (!result.success()) {
                    collector.logError(userId,request.getRequestType());
                }
                Thread.sleep(request.getThinkTime());
            }
            catch(IOException e){
            // Log any errors in metrics collector
                collector.logError(userId,request.getRequestType());
            }
            catch(InterruptedException e){
                Thread.currentThread().interrupt();
            }
        }
    }
}
