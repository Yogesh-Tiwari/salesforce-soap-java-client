# Salesforce SOAP API Java Client (OAuth 2.0)

A simple Java application demonstrating how to connect to Salesforce using the **SOAP API (Enterprise WSDL)** secured with the **OAuth 2.0 Client Credentials Flow**.

This project modernizes the traditional SOAP approach by replacing the legacy SOAP `login()` call with a OAuth Client Credentails flow.

## 📺 Video Tutorial
**[Watch the full step-by-step implementation guide on YouTube here] (https://youtu.be/660VeewAjj0)**


## 🏃‍♂️ Quick Start
1.  Clone this repo.
2.  Generate the WSDL file from saleforce instance and then stub jar file using WSC tool.
3.  Download the json jar library to deal with json object in project, download .jar file from the given link: https://repo1.maven.org/maven2/org/json/json/20251224/
4.  Add the generated and downloaded JARs as referenced libraries.
5.  Create External Client app in salesfoce with OAuth enabled and update the generated `CLIENT_ID` and `CLIENT_SECRET` in properties/config.properties file 
6.  Run the sample application to see the SOAP API in action!

---
*Check out the [YouTube video] for detailed setup instructions including WSDL generation, stub generation, connection and performing operations via SOAP API call.

