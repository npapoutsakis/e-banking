package ebanking.model.transactions;

import com.google.gson.Gson;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

// Concrete Implementor of Bridge Pattern
public class SwiftTransfer implements TransferGateway {
    
    // SwiftRequest Structure
    static class SwiftRequest {
        String currency;
        double amount;
        Beneficiary beneficiary;
        BeneficiaryBank beneficiaryBank;
        Fees fees;
        CorrespondentBank correspondentBank;
    }

    // Json field "beneficiary"
    static class Beneficiary {
        String name;
        String address;
        String account;
    }
    
    // Json field "beneficiaryBank"
    static class BeneficiaryBank {
        String name;
        String swiftCode;
        String country;
    }
    
    // Json field "fees"
    static class Fees {
        String chargingModel;
    }
    
    // Json field "correspondentBank"
    static class CorrespondentBank {
        boolean required;
    }

    private final String SWIFT_API_URL = "http://147.27.70.44:3020/transfer/swift";
    private Gson gson;
    private HttpClient httpClient;
    private SwiftRequest request;

    public SwiftTransfer() {
        this.gson = new Gson();
        this.httpClient = HttpClient.newHttpClient();
        this.request = new SwiftRequest();
    }

    @Override
    public boolean transfer(String externalIban, double amount, String description) {
        //  build request payload
        this.request.currency = "EUR";
        this.request.amount = amount;

        this.request.beneficiary = new Beneficiary();
        this.request.beneficiary.name = description;
        this.request.beneficiary.address = "Unknown Address";
        this.request.beneficiary.account = externalIban;
        
        this.request.beneficiaryBank = new BeneficiaryBank();
        this.request.beneficiaryBank.name = "Demo Bank";
        this.request.beneficiaryBank.swiftCode = "SWIFTDEMOXXX";
        this.request.beneficiaryBank.country = externalIban.substring(0, 2);
        
        this.request.fees = new Fees();
        this.request.fees.chargingModel = "SHA";
        
        this.request.correspondentBank = new CorrespondentBank();
        this.request.correspondentBank.required = false;

        // convert to json
        String json = gson.toJson(request);
        
        // Send HTTP POST
        // System.out.println("Request Payload: " + json);
        HttpRequest httpRequest = HttpRequest.newBuilder()
            .uri(URI.create(SWIFT_API_URL))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .build();
        
        try {
            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            // check response status
            // System.out.println("Response Status Code: " + response.body());
            if (response.statusCode() == 400) {
                System.out.println("Swift Transfer failed: Bad Request");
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
        SwiftTransfer swiftTransfer = new SwiftTransfer();
        
        String account = "GB29BARC20201555555555";
        double amount = 2500.0;
        String beneficiaryName = "Global Digital Learning Ltd";
        // send        
        Boolean success = swiftTransfer.transfer(account, amount, beneficiaryName);
        System.out.println("Transfer " + (success));
    }
}
