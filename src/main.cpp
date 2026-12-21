#include <Arduino.h>
#include <WiFi.h>
#include <Firebase_ESP_Client.h> 
#include "secrets.h"
#include "HX711.h"

// Firebase objects
FirebaseData fbdo;
FirebaseAuth auth;
FirebaseConfig config;

// HX711 wiring
const int LOADCELL_DOUT_PIN = 16;
const int LOADCELL_SCK_PIN = 4;
HX711 scale;

void setup() {
  Serial.begin(115200);

  // --- TEMPORARILY COMMENTED OUT FOR SENSOR TESTING ---
  
  // Connect to Wi-Fi
  WiFi.begin(WIFI_SSID, WIFI_PASSWORD);
  Serial.print("Connecting to Wi-Fi");
  while (WiFi.status() != WL_CONNECTED) {
    Serial.print(".");
    delay(300);
  }
  Serial.println("\nWiFi connected");

  // --- Firebase Firestore Configuration ---
  config.api_key = API_KEY;
  auth.user.email = FIREBASE_USER_EMAIL;     // temporary email for testing
  auth.user.password = FIREBASE_USER_PASSWORD;      // temporary password for testing

  // Initialize Firebase with the config and auth objects.
  Firebase.begin(&config, &auth);
  Firebase.reconnectWiFi(true);
  Serial.println("Firebase initialized for Firestore");
  
  // ----------------------------------------------------

  /*
  // --- HX711 SETUP ---
  Serial.println("HX711 Initializing...");
  scale.begin(LOADCELL_DOUT_PIN, LOADCELL_SCK_PIN);
  
  while (!scale.is_ready()) {
    Serial.println("HX711 not found. Check wiring.");
    delay(1000);
  }
  
  Serial.println("HX711 Ready!");
  Serial.println("Remove all weight from the scale.");
  delay(5000); 
  */

  // Set the scale to a known calibration factor (this is a placeholder value, will need to calibrate it with a known weight)
  scale.set_scale(); 
  
  scale.tare();      
  Serial.println("Tare complete. Place a known weight on the scale.");
}

void loop() {
  // --- HX711 TESTING ---
  if (scale.is_ready()) {
    // Print raw reading to determine the calibration factor
    long reading = scale.read();
    Serial.print("Raw ADC reading: ");
    Serial.println(reading);
  } else {
    Serial.println("HX711 not found.");
  }
  delay(1000);

  // --- TEMPORARILY COMMENTED OUT ---
  
  if (Firebase.ready()) {
    float testWeight = random(100, 900) / 100.0;
    
    FirebaseJson content;
    content.set("fields/current_weight/doubleValue", testWeight);
    content.set("fields/status/stringValue", "active");

    String documentPath = "bins/paper_bin_01";
    String projectId = PROJECT_ID;

    if (Firebase.Firestore.patchDocument(&fbdo, projectId.c_str(), "", 
                                          documentPath.c_str(), 
                                          content.raw(), 
                                          "current_weight,status")) {
      Serial.printf("Data written: %.2f kg\n", testWeight);
    } else {
      Serial.printf("Error: %s\n", fbdo.errorReason().c_str());
    }
  }
  
  // ----------------------------------------------------
}