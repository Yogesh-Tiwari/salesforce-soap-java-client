import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.json.JSONObject;

import com.sforce.soap.enterprise.EnterpriseConnection;
import com.sforce.soap.enterprise.GetUserInfoResult;
import com.sforce.soap.enterprise.QueryResult;
import com.sforce.soap.enterprise.SaveResult;
import com.sforce.soap.enterprise.sobject.Account;
import com.sforce.soap.enterprise.sobject.SObject;
import com.sforce.ws.ConnectionException;
import com.sforce.ws.ConnectorConfig;

public class App {

    //used for getting input from user
    private static BufferedReader reader = new BufferedReader(
        new InputStreamReader(System.in));
        
    EnterpriseConnection connection;

    private final String CLIENT_ID;
    private final String CLIENT_SECRET;
    private static final String AUTH_URL = "https://orgfarm-a562e7a0c7-dev-ed.develop.my.salesforce.com/services/oauth2/token";
    private static final String API_VERSION = "65.0"; // 2026 standard

    public static void main(String[] args) throws Exception{
        App sf_app = new App();
        sf_app.run();
    }

    public void run() throws Exception{
        if (login()) {
            createAccount();
            String shouldFetchAccs = getUserInput("Do you want to fetch Accounts?(y/yes)");
            System.out.println(shouldFetchAccs);
            if(shouldFetchAccs.equals("y")|| shouldFetchAccs.equals("yes")) {
                System.out.println("Fetching Accounts...");
                getAccounts();
            }
            System.out.println("logging out....");
            logout();
        }
    }

    private boolean login() {
        boolean success = false;
        try {
            JSONObject oauthResponse = getOAuthResponse();
            String accessToken = oauthResponse.getString("access_token");
            String instanceUrl = oauthResponse.getString("instance_url");
            String soapEndpoint = instanceUrl + "/services/Soap/c/" + API_VERSION;

            ConnectorConfig config = new ConnectorConfig();
            config.setSessionId(accessToken);
            config.setServiceEndpoint(soapEndpoint);
            connection = new EnterpriseConnection(config);
            printUserInfo(config);
            success = true;
        } catch(ConnectionException ce) {
            ce.printStackTrace();
        } catch(Exception ex) {
            ex.printStackTrace();
        }
        return success;
    }

    public boolean createAccount() {
      String accountName = getUserInput("Provide Account Name: ");
      Account acc = new Account();
      acc.setName(accountName);
      boolean success = false;
      try {
        
         SaveResult[] result = connection.create(new SObject[] { acc });
         if(result.length > 0) {
            success = result[0].isSuccess();
            System.out.println("The account is inserted with ID " + result[0].getId());
         }
      } catch (ConnectionException e) {
         e.printStackTrace();
      }

      return success;
    }

    public void getAccounts() {
        SObject[] records = new SObject[0];
        try {
            QueryResult accRecordsResult = connection.query("SELECT Id,Name FROM Account");
            records = accRecordsResult.getRecords();
        } catch (ConnectionException ce) {
            ce.printStackTrace();
        }
        
        if(records.length>0) {
            for(SObject rec : records) {
                Account acc = (Account) rec;
                System.out.println(acc.getId() + " - " + acc.getName());
            }
        }
    }

    public App() {
      SecretManager manager = new SecretManager();
      this.CLIENT_ID = manager.getSecret("sf.client_id");
      this.CLIENT_SECRET = manager.getSecret("sf.client_secret");
    }



    private JSONObject getOAuthResponse() throws Exception{
        HttpClient client = HttpClient.newHttpClient();
        
        String requestBody = "grant_type=client_credentials" +
                             "&client_id=" + this.CLIENT_ID +
                             "&client_secret=" + this.CLIENT_SECRET;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(AUTH_URL))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            JSONObject json = new JSONObject(response.body());
            return json;
        } else {
            throw new RuntimeException("Auth failed: " + response.body());
        }
   }

   private String getUserInput(String prompt) {
      String result = "";
      try {
         System.out.print(prompt);
         result = reader.readLine();
      } catch (IOException ioe) {
         ioe.printStackTrace();
      }

      return result;
   }

    private void printUserInfo(ConnectorConfig config) {
        try {
            GetUserInfoResult userInfo = connection.getUserInfo();
            System.out.println("\nLogging in ...\n");
            System.out.println("UserID: " + userInfo.getUserId());
            System.out.println("User Full Name: " + userInfo.getUserFullName());
            System.out.println("User Email: " + userInfo.getUserEmail());
            System.out.println();
            System.out.println("SessionID: " + config.getSessionId().substring(5,10));
            System.out.println("Service End Point: " + config.getServiceEndpoint());
            System.out.println();
        } catch (ConnectionException ce) {
            ce.printStackTrace();
      }
   }

    private void logout() {
        try {
            connection.logout();
            System.out.println("Logged out.");
      } catch (ConnectionException ce) {
            ce.printStackTrace();
      }
   }
}