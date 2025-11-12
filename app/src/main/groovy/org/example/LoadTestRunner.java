package org.example;

import lombok.AllArgsConstructor;
import org.example.loadGeneration.LoadGenerator;
import org.example.metricsCollection.MetricsCollector;
import org.example.reportGeneration.ReportGenerator;
import org.example.testScripting.RequestDefinition;
import org.example.testScripting.TestScenario;

import java.util.List;
import java.util.Scanner;

@AllArgsConstructor
public class LoadTestRunner{
    TestScenario scenario;
    MetricsCollector collector;
    LoadGenerator generator;
    public void runTest(){
        //Creating request
        Scanner in=new Scanner(System.in);
        System.out.println("Enter the url at which the request is made:");
        String url = in.next();
        while(true) {
            System.out.println("Enter the type of request:");
            String requestType = in.next();
            System.out.println("Enter the amount of think-time:");
            int thinkTime = in.nextInt();

            //adding requests
            scenario.addRequest(new RequestDefinition(url, requestType, thinkTime));
            System.out.println("Do you want to enter more requests? :");
            boolean choice=in.nextBoolean();
            if(!choice){
                break;
            }
        }

        //generating load
        System.out.println("Enter the number of dummy users:");
        int users=in.nextInt();
        List<Thread> workerThreads = generator.generateLoad(scenario,collector,users);
        for (Thread worker : workerThreads) {
            try {
                worker.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Interrupted while waiting for user threads to finish");
                break;
            }
        }

        //generating report
        ReportGenerator reportGenerator=new ReportGenerator();
        reportGenerator.generateReport(collector);
    }

}
