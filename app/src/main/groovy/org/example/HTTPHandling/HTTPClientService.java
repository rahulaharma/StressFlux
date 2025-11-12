package org.example.HTTPHandling;

import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.classic.methods.HttpUriRequestBase;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.example.testScripting.RequestDefinition;

import java.io.IOException;

public class HTTPClientService{

    // This method will take the type of request and return response details
    public HttpRequestResult sendHTTPRequest(RequestDefinition request) throws IOException{
        long startTime=System.currentTimeMillis();
        int statusCode = -1;

        //Create a new HTTP client instance which manage the connection and resources for sending requests.
        try (CloseableHttpClient client = HttpClients.createDefault()){
            HttpUriRequestBase httpRequest;

            //Choose the requestType
            if("GET".equalsIgnoreCase(request.getRequestType())){
                httpRequest=new HttpGet(request.getUrl());
            } else if ("POST".equalsIgnoreCase(request.getRequestType())) {

                httpRequest=new HttpPost(request.getUrl());
            }
            else {
                throw new UnsupportedOperationException("Unsupported request type: " + request.getRequestType());
            }
            //Execute request and measure response time
            try(CloseableHttpResponse response=client.execute(httpRequest)){
                statusCode = response.getCode();
                EntityUtils.consume(response.getEntity());  // Consume response content if necessary
            }
        }
        long responseTime = System.currentTimeMillis() - startTime;
        boolean success = statusCode >= 200 && statusCode < 300;
        return new HttpRequestResult(responseTime, success, statusCode);
    }

}
