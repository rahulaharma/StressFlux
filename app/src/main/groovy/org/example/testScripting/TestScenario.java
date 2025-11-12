package org.example.testScripting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TestScenario {
    private final List<RequestDefinition> requests = new ArrayList<>();

    public void addRequest(RequestDefinition request){
        requests.add(request);
    }

    public List<RequestDefinition> getRequests(){
        return Collections.unmodifiableList(requests);
    }
}
