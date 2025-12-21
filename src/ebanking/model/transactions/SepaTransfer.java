package ebanking.model.transactions;

import com.google.gson.Gson;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;

// Concrete Implementor of Bridge Pattern
public class SepaTransfer implements TransferGateway {
    
    // SepaRequest Structure
    static class SepaRequest {
        double amount;
        Creditor creditor;
        CreditorBank creditorBank;
        Execution execution;
    }

    // Json field "creditor"
    static class Creditor {
        String name;
        String iban;
    }
    
    // Json field "creditorBank"
    static class CreditorBank {
        String bic;
        String name;
    }
    
    // Json field "execution"
    static class Execution {
        String requestedDate;
        String charges;
    }

    private final String SEPA_API_URL = "http://147.27.70.44:3020/transfer/sepa";
    private Gson gson;
    private HttpClient httpClient;
    private SepaRequest request;

    public SepaTransfer() {
        this.gson = new Gson();
        this.httpClient = HttpClient.newHttpClient();
        this.request = new SepaRequest();
    }

    @Override
    public boolean transfer(String externalIban, double amount, String description) {
        //  build request payload
        this.request.amount = amount;

        this.request.creditor = new Creditor();
        this.request.creditor.name = description;
        this.request.creditor.iban = externalIban;
        
        this.request.creditorBank = new CreditorBank();
        this.request.creditorBank.bic = "SEPADEMOXXX";
        this.request.creditorBank.name = "Demo Bank";
        
        this.request.execution = new Execution();
        this.request.execution.requestedDate = LocalDate.now().toString();
        this.request.execution.charges = "SHA";

        // convert to json
        String json = gson.toJson(request);
        
        // Send HTTP POST
        // System.out.println("Request Payload: " + json);
        HttpRequest httpRequest = HttpRequest.newBuilder()
            .uri(URI.create(SEPA_API_URL))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .build();
        
        try {
            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            // check response status
            if (response.statusCode() == 400) {
                System.out.println("SEPA Transfer failed: Bad Request");
                return false;
            }
            return true;
        } 
        catch (Exception e) {
            System.out.println("Request failed: " + e.getMessage());
            return false;
        }
    }
    
    // testing api 
    public static void main(String[] args) {
        SepaTransfer sepaTransfer = new SepaTransfer();
        
        String iban = "GR160110125000001";
        double amount = 2500.0;
        String creditorName = "Green Ethics Consortium";
        // send        
        Boolean success = sepaTransfer.transfer(iban, amount, creditorName);
        System.out.println("Transfer " + (success));
    }
}
