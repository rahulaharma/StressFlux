package org.example.testScripting;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RequestDefinition {
    private String url;
    private String requestType;
    private int thinkTime;
}
