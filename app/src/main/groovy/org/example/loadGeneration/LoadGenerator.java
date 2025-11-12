package org.example.loadGeneration;

import org.example.metricsCollection.MetricsCollector;
import org.example.testScripting.TestScenario;

import java.util.ArrayList;
import java.util.List;

public class LoadGenerator {
    public List<Thread> generateLoad(TestScenario scenario,
                                     MetricsCollector collector,
                                     int users){
        List<Thread> workers = new ArrayList<>(users);
        for(int i=0;i<users;i++){
            Thread userThread = new Thread(new UserSimulator(scenario,collector,i), "load-user-" + i);
            userThread.start();
            workers.add(userThread);
        }
        return workers;
    }
}
