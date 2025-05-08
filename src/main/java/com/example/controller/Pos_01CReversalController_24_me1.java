package com.example.controller;

import com.example.socket.SocketServer;
import com.example.util.LoggerUtil;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

import java.util.logging.*;

@Path("/ppobpos")
public class Pos_01CReversalController_24_me1 {

    // Mendapatkan logger dari LoggerUtil
    private static final Logger logger = LoggerUtil.getLogger(Pos_01BInqueryController_21_me1.class);

    //-----------------------------------------------------------------
    //1. ppob signin
    //-----------------------------------------------------------------
    @POST
    @Path("/post_ppob_reversal_me")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public String addBanklogin(String jsonBody) {
        
        String vstatus = "ERROR";
        String vstatus_msg = "";
        String message = "";
        String serverResponse = "";
        JsonArray serverResponseArrayParsing = new JsonArray();

        // Validasi input JSON kosong atau null
        if (jsonBody == null || jsonBody.trim().isEmpty()) {
            vstatus_msg = "JSON input tidak boleh kosong.";
            return createErrorResponse(vstatus, vstatus_msg);
        }

        JsonArray inputArray;
        try {
            inputArray = JsonParser.parseString(jsonBody).getAsJsonArray();
        } catch (Exception e) {
            vstatus_msg = "Format JSON tidak valid.";
            return createErrorResponse(vstatus, vstatus_msg);
        }

        SocketServer socketServer = new SocketServer();  // Buat objek SocketServer

        for (JsonElement element : inputArray) {
            JsonObject inputObject = element.getAsJsonObject();

            if (!inputObject.has("type_msg")) {
                vstatus_msg = "JSON input Type Message kosong.";
                return createErrorResponse(vstatus, vstatus_msg);
            }

            // Konversi JSON ke message
            message = GetJsonToMsg_2400(jsonBody);
            if (message.isEmpty()) {
                vstatus_msg = "JSON input pembentuk message ada yang kosong.";
                return createErrorResponse(vstatus, vstatus_msg);
            }

            // Kirim pesan melalui socket
            serverResponse = socketServer.sendMessage(message);
            if (serverResponse.isEmpty()) {
                vstatus_msg = "Respon server kosong/Invalid message.";
                return createErrorResponse(vstatus, vstatus_msg);
            } else {
                vstatus     = "OK";
                vstatus_msg = "Respon diterima.";
            } 

            // Parsing respons dari server
            try {
                if (serverResponse.equalsIgnoreCase("Gagal terhubung ke server.")) {
                    vstatus     = "Error";
                    vstatus_msg = serverResponse;
                    JsonObject dummyObj = new JsonObject();
                    serverResponseArrayParsing.add(dummyObj);
                } else {
                    serverResponseArrayParsing = JsonParser.parseString(ResponServerParsing_2410(serverResponse)).getAsJsonArray();
                }
            } catch (Exception e) {
                vstatus = "ERROR";
                vstatus_msg = "Gagal memproses respon server.";
            }

            logger.info("Valid JSON diterima: " + inputObject);
        }

        return createSuccessResponse(vstatus, vstatus_msg, message, serverResponse, serverResponseArrayParsing);
    }

    /**
     * Fungsi untuk membuat JSON response error
     */
    private String createErrorResponse(String status, String message) {
        JsonObject response = new JsonObject();
        response.addProperty("Status", status);
        response.addProperty("Info", message);
        return new GsonBuilder().setPrettyPrinting().create().toJson(response);
    }

    /**
     * Fungsi untuk membuat JSON response sukses
     */
    private String createSuccessResponse(String status, String message, String clientMessage, String serverResponse, JsonArray serverResponseParsing) {
        JsonObject response = new JsonObject();
        response.addProperty("Status", status);
        response.addProperty("Info", message);
        response.addProperty("ClientInquery", clientMessage);
        response.add("ClientInqueryParsing", JsonParser.parseString(ReguestClientParsing_2400(clientMessage)));
        response.addProperty("ServerResponse", serverResponse);
        response.add("serverResponseParsing", serverResponseParsing);

        String formattedJson = new GsonBuilder().setPrettyPrinting().create().toJson(response);
        logger.info("INFO: Response JSON: " + formattedJson);
        return formattedJson;
    }

    public String GetJsonToMsg_2400(String jsonBody) {
        JsonArray jsonArrayResponse = new JsonArray();
        JsonObject jsonObjectResponse = new JsonObject();
        JsonObject responseObject = new JsonObject();

        String message = "";
        logger.info(" - Send Request Body : " + jsonBody);

        JsonArray inputArray = JsonParser.parseString(jsonBody).getAsJsonArray();

        if (inputArray.size() == 0) {
            responseObject.addProperty("status", "ERROR");
            responseObject.addProperty("message", "JSON input tidak boleh kosong.");
            return responseObject.toString();
        }

        for (JsonElement element : inputArray) {
            JsonObject inputObject = element.getAsJsonObject();
            int typeMessage = inputObject.get("type_msg").getAsInt();

            if (typeMessage == 1) {
                if (!inputObject.has("message") || inputObject.get("message").getAsString().isEmpty()) {
                    message = "";
                } else {
                    message = inputObject.get("message").getAsString();
                    String formattedJsonOutput = ReguestClientParsing_2400(message);
                    logger.info(" - Send Request Body Parsing Type 1: " + formattedJsonOutput);
                }
            } else if (typeMessage == 2) {
                StringBuilder sb = new StringBuilder();

                String mti                                                           = inputObject.has("mti")                           ? inputObject.get("mti").getAsString() : "";
                String bit_map                                                       = inputObject.has("bit_map")                           ? inputObject.get("bit_map").getAsString() : "";
                String pan_len                                                       = inputObject.has("pan_len")                           ? inputObject.get("pan_len").getAsString() : "";
                String pan                                                           = inputObject.has("pan")                           ? inputObject.get("pan").getAsString() : "";
                String CurrISOCode                                                   = inputObject.has("CurrISOCode")                           ? inputObject.get("CurrISOCode").getAsString() : "";
                String CurrMinorUnit                                                 = inputObject.has("CurrMinorUnit")                           ? inputObject.get("CurrMinorUnit").getAsString() : "";
                String CurrValueAmount                                               = inputObject.has("CurrValueAmount")                           ? inputObject.get("CurrValueAmount").getAsString() : "";
                String switcher_tan                                                  = inputObject.has("switcher_tan")                           ? inputObject.get("switcher_tan").getAsString() : "";
                String dtl_trans                                                     = inputObject.has("dtl_trans")                           ? inputObject.get("dtl_trans").getAsString() : "";
                String merchant                                                      = inputObject.has("merchant")                           ? inputObject.get("merchant").getAsString() : "";
                String bank_len                                                      = inputObject.has("bank_len")                           ? inputObject.get("bank_len").getAsString() : "";
                String bank_id                                                       = inputObject.has("bank_id")                           ? inputObject.get("bank_id").getAsString() : "";
                String apd_Len                                                       = inputObject.has("apd_Len")                           ? inputObject.get("apd_Len").getAsString() : "";
                String switcher_id                                                   = inputObject.has("switcher_id")                           ? inputObject.get("switcher_id").getAsString() : "";
                String subscriber_id                                                 = inputObject.has("subscriber_id")                           ? inputObject.get("subscriber_id").getAsString() : "";
                String bills_status                                                  = inputObject.has("bills_status")                           ? inputObject.get("bills_status").getAsString() : "";
                String bills_status_payment                                          = inputObject.has("bills_status_payment")                           ? inputObject.get("bills_status_payment").getAsString() : "";
                String bills_outstanding                                             = inputObject.has("bills_outstanding")                           ? inputObject.get("bills_outstanding").getAsString() : "";
                String refnum_srv                                                    = inputObject.has("refnum_srv")                           ? inputObject.get("refnum_srv").getAsString() : "";
                String refnum_switcher                                               = inputObject.has("refnum_switcher")                           ? inputObject.get("refnum_switcher").getAsString() : "";
                String subscriber_name                                               = inputObject.has("subscriber_name")                           ? inputObject.get("subscriber_name").getAsString() : "";
                String service_unitaddress                                           = inputObject.has("service_unitaddress")                           ? inputObject.get("service_unitaddress").getAsString() : "";
                String service_unitphone                                             = inputObject.has("service_unitphone")                           ? inputObject.get("service_unitphone").getAsString() : "";
                String subscriber_segmentation                                       = inputObject.has("subscriber_segmentation")                           ? inputObject.get("subscriber_segmentation").getAsString() : "";
                String subscriber_powerconsuming                                     = inputObject.has("subscriber_powerconsuming")                           ? inputObject.get("subscriber_powerconsuming").getAsString() : "";
                String servbill_chargeadmin                                          = inputObject.has("servbill_chargeadmin")                           ? inputObject.get("servbill_chargeadmin").getAsString() : "";
                String servbill_period_1                                             = inputObject.has("servbill_period_1")                           ? inputObject.get("servbill_period_1").getAsString() : "";
                String servbill_duedate_1                                            = inputObject.has("servbill_duedate_1")                           ? inputObject.get("servbill_duedate_1").getAsString() : "";
                String subscriber_meterreaddate_1                                    = inputObject.has("subscriber_meterreaddate_1")                           ? inputObject.get("subscriber_meterreaddate_1").getAsString() : "";
                String servbil_amount_1                                              = inputObject.has("servbil_amount_1")                           ? inputObject.get("servbil_amount_1").getAsString() : "";
                String servbil_incentive_1                                           = inputObject.has("servbil_incentive_1")                           ? inputObject.get("servbil_incentive_1").getAsString() : "";
                String servbil_tax_inkaso_1                                          = inputObject.has("servbil_tax_inkaso_1")                           ? inputObject.get("servbil_tax_inkaso_1").getAsString() : "";
                String servbill_penaltyfee_1                                         = inputObject.has("servbill_penaltyfee_1")                           ? inputObject.get("servbill_penaltyfee_1").getAsString() : "";
                String servbill_vmeterlast_SLALWBP_1                                 = inputObject.has("servbill_vmeterlast_SLALWBP_1")                           ? inputObject.get("servbill_vmeterlast_SLALWBP_1").getAsString() : "";
                String servbill_vmetercurrent_SAHLWBP_1                              = inputObject.has("servbill_vmetercurrent_SAHLWBP_1")                           ? inputObject.get("servbill_vmetercurrent_SAHLWBP_1").getAsString() : "";
                String servbill_vmeterlast_SLAWBP_1                                  = inputObject.has("servbill_vmeterlast_SLAWBP_1")                           ? inputObject.get("servbill_vmeterlast_SLAWBP_1").getAsString() : "";
                String servbill_vmetercurrent_SAHWBP_1                               = inputObject.has("servbill_vmetercurrent_SAHWBP_1")                           ? inputObject.get("servbill_vmetercurrent_SAHWBP_1").getAsString() : "";
                String servbill_vmeterlast_SLAKVARH_1                                = inputObject.has("servbill_vmeterlast_SLAKVARH_1")                           ? inputObject.get("servbill_vmeterlast_SLAKVARH_1").getAsString() : "";
                String servbill_vmetercurrent_SAHKVARH_1                             = inputObject.has("servbill_vmetercurrent_SAHKVARH_1")                           ? inputObject.get("servbill_vmetercurrent_SAHKVARH_1").getAsString() : "";
                String servbill_period_2                                             = inputObject.has("servbill_period_2")                           ? inputObject.get("servbill_period_2").getAsString() : "";
                String servbill_duedate_2                                            = inputObject.has("servbill_duedate_2")                           ? inputObject.get("servbill_duedate_2").getAsString() : "";
                String subscriber_meterreaddate_2                                    = inputObject.has("subscriber_meterreaddate_2")                           ? inputObject.get("subscriber_meterreaddate_2").getAsString() : "";
                String servbil_amount_2                                              = inputObject.has("servbil_amount_2")                           ? inputObject.get("servbil_amount_2").getAsString() : "";
                String servbil_incentive_2                                           = inputObject.has("servbil_incentive_2")                           ? inputObject.get("servbil_incentive_2").getAsString() : "";
                String servbil_tax_inkaso_2                                          = inputObject.has("servbil_tax_inkaso_2")                           ? inputObject.get("servbil_tax_inkaso_2").getAsString() : "";
                String servbill_penaltyfee_2                                         = inputObject.has("servbill_penaltyfee_2")                           ? inputObject.get("servbill_penaltyfee_2").getAsString() : "";
                String servbill_vmeterlast_SLALWBP_2                                 = inputObject.has("servbill_vmeterlast_SLALWBP_2")                           ? inputObject.get("servbill_vmeterlast_SLALWBP_2").getAsString() : "";
                String servbill_vmetercurrent_SAHLWBP_2                              = inputObject.has("servbill_vmetercurrent_SAHLWBP_2")                           ? inputObject.get("servbill_vmetercurrent_SAHLWBP_2").getAsString() : "";
                String servbill_vmeterlast_SLAWBP_2                                  = inputObject.has("servbill_vmeterlast_SLAWBP_2")                           ? inputObject.get("servbill_vmeterlast_SLAWBP_2").getAsString() : "";
                String servbill_vmetercurrent_SAHWBP_2                               = inputObject.has("servbill_vmetercurrent_SAHWBP_2")                           ? inputObject.get("servbill_vmetercurrent_SAHWBP_2").getAsString() : "";
                String servbill_vmeterlast_SLAKVARH_2                                = inputObject.has("servbill_vmeterlast_SLAKVARH_2")                           ? inputObject.get("servbill_vmeterlast_SLAKVARH_2").getAsString() : "";
                String servbill_vmetercurrent_SAHKVARH_2                             = inputObject.has("servbill_vmetercurrent_SAHKVARH_2")                           ? inputObject.get("servbill_vmetercurrent_SAHKVARH_2").getAsString() : "";
                String servbill_period_3                                             = inputObject.has("servbill_period_3")                           ? inputObject.get("servbill_period_3").getAsString() : "";
                String servbill_duedate_3                                            = inputObject.has("servbill_duedate_3")                           ? inputObject.get("servbill_duedate_3").getAsString() : "";
                String subscriber_meterreaddate_3                                    = inputObject.has("subscriber_meterreaddate_3")                           ? inputObject.get("subscriber_meterreaddate_3").getAsString() : "";
                String servbil_amount_3                                              = inputObject.has("servbil_amount_3")                           ? inputObject.get("servbil_amount_3").getAsString() : "";
                String servbil_incentive_3                                           = inputObject.has("servbil_incentive_3")                           ? inputObject.get("servbil_incentive_3").getAsString() : "";
                String servbil_tax_inkaso_3                                          = inputObject.has("servbil_tax_inkaso_3")                           ? inputObject.get("servbil_tax_inkaso_3").getAsString() : "";
                String servbill_penaltyfee_3                                         = inputObject.has("servbill_penaltyfee_3")                           ? inputObject.get("servbill_penaltyfee_3").getAsString() : "";
                String servbill_vmeterlast_SLALWBP_3                                 = inputObject.has("servbill_vmeterlast_SLALWBP_3")                           ? inputObject.get("servbill_vmeterlast_SLALWBP_3").getAsString() : "";
                String servbill_vmetercurrent_SAHLWBP_3                              = inputObject.has("servbill_vmetercurrent_SAHLWBP_3")                           ? inputObject.get("servbill_vmetercurrent_SAHLWBP_3").getAsString() : "";
                String servbill_vmeterlast_SLAWBP_3                                  = inputObject.has("servbill_vmeterlast_SLAWBP_3")                           ? inputObject.get("servbill_vmeterlast_SLAWBP_3").getAsString() : "";
                String servbill_vmetercurrent_SAHWBP_3                               = inputObject.has("servbill_vmetercurrent_SAHWBP_3")                           ? inputObject.get("servbill_vmetercurrent_SAHWBP_3").getAsString() : "";
                String servbill_vmeterlast_SLAKVARH_3                                = inputObject.has("servbill_vmeterlast_SLAKVARH_3")                           ? inputObject.get("servbill_vmeterlast_SLAKVARH_3").getAsString() : "";
                String servbill_vmetercurrent_SAHKVARH_3                             = inputObject.has("servbill_vmetercurrent_SAHKVARH_3")                           ? inputObject.get("servbill_vmetercurrent_SAHKVARH_3").getAsString() : "";
                String servbill_period_4                                             = inputObject.has("servbill_period_4")                           ? inputObject.get("servbill_period_4").getAsString() : "";
                String servbill_duedate_4                                            = inputObject.has("servbill_duedate_4")                           ? inputObject.get("servbill_duedate_4").getAsString() : "";
                String subscriber_meterreaddate_4                                    = inputObject.has("subscriber_meterreaddate_4")                           ? inputObject.get("subscriber_meterreaddate_4").getAsString() : "";
                String servbil_amount_4                                              = inputObject.has("servbil_amount_4")                           ? inputObject.get("servbil_amount_4").getAsString() : "";
                String servbil_incentive_4                                           = inputObject.has("servbil_incentive_4")                           ? inputObject.get("servbil_incentive_4").getAsString() : "";
                String servbil_tax_inkaso_4                                          = inputObject.has("servbil_tax_inkaso_4")                           ? inputObject.get("servbil_tax_inkaso_4").getAsString() : "";
                String servbill_penaltyfee_4                                         = inputObject.has("servbill_penaltyfee_4")                           ? inputObject.get("servbill_penaltyfee_4").getAsString() : "";
                String servbill_vmeterlast_SLALWBP_4                                 = inputObject.has("servbill_vmeterlast_SLALWBP_4")                           ? inputObject.get("servbill_vmeterlast_SLALWBP_4").getAsString() : "";
                String servbill_vmetercurrent_SAHLWBP_4                              = inputObject.has("servbill_vmetercurrent_SAHLWBP_4")                           ? inputObject.get("servbill_vmetercurrent_SAHLWBP_4").getAsString() : "";
                String servbill_vmeterlast_SLAWBP_4                                  = inputObject.has("servbill_vmeterlast_SLAWBP_4")                           ? inputObject.get("servbill_vmeterlast_SLAWBP_4").getAsString() : "";
                String servbill_vmetercurrent_SAHWBP_4                               = inputObject.has("servbill_vmetercurrent_SAHWBP_4")                           ? inputObject.get("servbill_vmetercurrent_SAHWBP_4").getAsString() : "";
                String servbill_vmeterlast_SLAKVARH_4                                = inputObject.has("servbill_vmeterlast_SLAKVARH_4")                           ? inputObject.get("servbill_vmeterlast_SLAKVARH_4").getAsString() : "";
                String servbill_vmetercurrent_SAHKVARH_4                             = inputObject.has("servbill_vmetercurrent_SAHKVARH_4")                           ? inputObject.get("servbill_vmetercurrent_SAHKVARH_4").getAsString() : "";
                String apd_len_2200                                                  = inputObject.has("apd_len_2200")                           ? inputObject.get("apd_len_2200").getAsString() : "";
                String mti_2200                                                      = inputObject.has("mti_2200")                           ? inputObject.get("mti_2200").getAsString() : "";
                String switcher_tan_2200                                             = inputObject.has("switcher_tan_2200")                           ? inputObject.get("switcher_tan_2200").getAsString() : "";
                String dtl_trans_2200                                                = inputObject.has("dtl_trans_2200")                           ? inputObject.get("dtl_trans_2200").getAsString() : "";
                String bank_id_2200                                                  = inputObject.has("bank_id_2200")                           ? inputObject.get("bank_id_2200").getAsString() : "";


                sb.append(mti).append(bit_map).append(pan_len).append(pan).append(CurrISOCode).append(CurrMinorUnit).
                   append(CurrValueAmount).append(switcher_tan).append(dtl_trans).append(merchant).append(bank_len).
                   append(bank_id).append(apd_Len).append(switcher_id).append(subscriber_id).append(bills_status).
                   append(bills_status_payment).append(bills_outstanding).append(refnum_srv).append(refnum_switcher).
                   append(subscriber_name).append(service_unitaddress).append(service_unitphone).append(subscriber_segmentation).
                   append(subscriber_powerconsuming).append(servbill_chargeadmin).append(servbill_period_1).append(servbill_duedate_1).
                   append(subscriber_meterreaddate_1).append(servbil_amount_1).append(servbil_incentive_1).append(servbil_tax_inkaso_1).
                   append(servbill_penaltyfee_1).append(servbill_vmeterlast_SLALWBP_1).append(servbill_vmetercurrent_SAHLWBP_1).
                   append(servbill_vmeterlast_SLAWBP_1).append(servbill_vmetercurrent_SAHWBP_1).append(servbill_vmeterlast_SLAKVARH_1).
                   append(servbill_vmetercurrent_SAHKVARH_1).append(servbill_period_2).append(servbill_duedate_2).
                   append(subscriber_meterreaddate_2).append(servbil_amount_2). append(servbil_incentive_2).append(servbil_tax_inkaso_2).
                   append(servbill_penaltyfee_2).append(servbill_vmeterlast_SLALWBP_2).append(servbill_vmetercurrent_SAHLWBP_2).
                   append(servbill_vmeterlast_SLAWBP_2).append(servbill_vmetercurrent_SAHWBP_2).append(servbill_vmeterlast_SLAKVARH_2).
                   append(servbill_vmetercurrent_SAHKVARH_2).append(servbill_period_3).append(servbill_duedate_3).
                   append(subscriber_meterreaddate_3).append(servbil_amount_3).append(servbil_incentive_3).
                   append(servbil_tax_inkaso_3).append(servbill_penaltyfee_3).append(servbill_vmeterlast_SLALWBP_3).
                   append(servbill_vmetercurrent_SAHLWBP_3).append(servbill_vmeterlast_SLAWBP_3).append(servbill_vmetercurrent_SAHWBP_3).
                   append(servbill_vmeterlast_SLAKVARH_3).append(servbill_vmetercurrent_SAHKVARH_3).append(servbill_period_4).
                   append(servbill_duedate_4).append(subscriber_meterreaddate_4).append(servbil_amount_4).append(servbil_incentive_4).
                   append(servbil_tax_inkaso_4).append(servbill_penaltyfee_4).append(servbill_vmeterlast_SLALWBP_4).
                   append(servbill_vmetercurrent_SAHLWBP_4).append(servbill_vmeterlast_SLAWBP_4).
                   append(servbill_vmetercurrent_SAHWBP_4).append(servbill_vmeterlast_SLAKVARH_4).
                   append(servbill_vmetercurrent_SAHKVARH_4).
                   append(apd_len_2200).append(mti_2200).
                   append(switcher_tan_2200).append(dtl_trans_2200).append(bank_id_2200);

                message = sb.toString();

                jsonObjectResponse.addProperty("message", message);
                jsonArrayResponse.add(jsonObjectResponse);

                Gson gson = new GsonBuilder().setPrettyPrinting().create();
                String formattedJsonOutput = gson.toJson(jsonArrayResponse);
                logger.info(" - Send Request Body Parsing Type 2: " + formattedJsonOutput);
            }
        }

        return message;
    }
    
    //-----------------------------------------------------------------
    // Parsing Request Client 2400
    //-----------------------------------------------------------------
    public static String ReguestClientParsing_2400(String inputMessage) {
        JsonArray jsonArray = new JsonArray();
        JsonObject parsedObject = new JsonObject();
    
        try {
            // Daftar nama field
            String[] fields = {
                "mti",  "bit_map", "pan_len", "pan", "CurrISOCode", "CurrMinorUnit", "CurrValueAmount", 
                "switcher_tan", "dtl_trans", "merchant", "bank_len", "bank_id", "apd_Len", 
                "switcher_id", "subscriber_id", "bills_status", "bills_status_payment", 
                "bills_outstanding", "refnum_srv", "refnum_switcher", "subscriber_name", 
                "service_unitaddress", "service_unitphone", "subscriber_segmentation", 
                "subscriber_powerconsuming", "servbill_chargeadmin", "servbill_period_1", 
                "servbill_duedate_1", "subscriber_meterreaddate_1", "servbil_amount_1", 
                "servbil_incentive_1", "servbil_tax_inkaso_1", "servbill_penaltyfee_1", 
                "servbill_vmeterlast_SLALWBP_1", "servbill_vmetercurrent_SAHLWBP_1", 
                "servbill_vmeterlast_SLAWBP_1", "servbill_vmetercurrent_SAHWBP_1", 
                "servbill_vmeterlast_SLAKVARH_1", "servbill_vmetercurrent_SAHKVARH_1", 
                "servbill_period_2", "servbill_duedate_2", "subscriber_meterreaddate_2", 
                "servbil_amount_2", "servbil_incentive_2", "servbil_tax_inkaso_2", 
                "servbill_penaltyfee_2", "servbill_vmeterlast_SLALWBP_2", 
                "servbill_vmetercurrent_SAHLWBP_2", "servbill_vmeterlast_SLAWBP_2", 
                "servbill_vmetercurrent_SAHWBP_2", "servbill_vmeterlast_SLAKVARH_2", 
                "servbill_vmetercurrent_SAHKVARH_2", "servbill_period_3", "servbill_duedate_3", 
                "subscriber_meterreaddate_3", "servbil_amount_3", "servbil_incentive_3", 
                "servbil_tax_inkaso_3", "servbill_penaltyfee_3", "servbill_vmeterlast_SLALWBP_3", 
                "servbill_vmetercurrent_SAHLWBP_3", "servbill_vmeterlast_SLAWBP_3", 
                "servbill_vmetercurrent_SAHWBP_3", "servbill_vmeterlast_SLAKVARH_3", 
                "servbill_vmetercurrent_SAHKVARH_3", "servbill_period_4", "servbill_duedate_4", 
                "subscriber_meterreaddate_4", "servbil_amount_4", "servbil_incentive_4", 
                "servbil_tax_inkaso_4", "servbill_penaltyfee_4", "servbill_vmeterlast_SLALWBP_4", 
                "servbill_vmetercurrent_SAHLWBP_4", "servbill_vmeterlast_SLAWBP_4", 
                "servbill_vmetercurrent_SAHWBP_4", "servbill_vmeterlast_SLAKVARH_4", 
                "servbill_vmetercurrent_SAHKVARH_4", "apd_len_2200", "mti_2200", 
                "switcher_tan_2200", "dtl_trans_2200", "bank_id_2200",
            };
    
            // Panjang masing-masing field
            int[] fieldLengths = {
                4, 16, 2, 5, 3, 1, 12, 12, 14, 4, 2, 7, 3, 7, 12, 1, 1, 2, 32, 32, 25, 5, 15, 
                4, 9, 9, 6, 8, 8, 12, 11, 10, 12, 8, 8, 8, 8, 8, 8, 6, 8, 8, 12, 11, 10, 12, 
                8, 8, 8, 8, 8, 8, 6, 8, 8, 12, 11, 10, 12, 8, 8, 8, 8, 8, 8, 6, 8, 8, 12, 
                11, 10, 12, 8, 8, 8, 8, 8, 8, 2, 4, 12, 14, 7,
            };
    
            int currentIndex = 0;
            boolean skipPeriod2 = false;
            boolean skipPeriod3 = false;
            boolean skipPeriod4 = false;
            boolean disablePeriod2 = false;
            boolean disablePeriod3 = false;
            boolean disablePeriod4 = false;
            // String billsStatusValue = "";
    
            for (int i = 0; i < fields.length; i++) {
                // Lewati parsing jika data tidak cukup
                if (inputMessage.length() < currentIndex + fieldLengths[i]) {
                    break;
                }
    
                String value = inputMessage.substring(currentIndex, currentIndex + fieldLengths[i]);
    
                // Ambil nilai bills_status
                if (fields[i].equalsIgnoreCase("bills_status")) {
                    // billsStatusValue = value;
                    if (value.equals("1")) {
                        disablePeriod2 = true;
                    }

                    if (value.equals("2")) {
                        disablePeriod3 = true;
                    }

                    if (value.equals("3")) {
                        disablePeriod4 = true;
                    }
                }
    
                // Deteksi kondisi kosong untuk blok 2-4
                if (fields[i].equals("servbill_period_2") && (value.trim().isEmpty() || value.equals("000000"))) {
                    skipPeriod2 = true;
                }
                if (fields[i].equals("servbill_period_3") && (value.trim().isEmpty() || value.equals("000000"))) {
                    skipPeriod3 = true;
                }
                if (fields[i].equals("servbill_period_4") && (value.trim().isEmpty() || value.equals("000000"))) {
                    skipPeriod4 = true;
                }
    
                // Skipping berdasarkan kondisi period kosong
                if (((skipPeriod2 || disablePeriod2) && fields[i].contains("_2")) ||
                    ((skipPeriod3 || disablePeriod3) && fields[i].contains("_3")) ||
                    ((skipPeriod4 || disablePeriod4) && fields[i].contains("_4"))) {
                    continue;
                }
    
                parsedObject.addProperty(fields[i], value);
                currentIndex += fieldLengths[i];
            }          
    
            jsonArray.add(parsedObject);
    
        } catch (Exception e) {
            JsonObject errorObject = new JsonObject();
            errorObject.addProperty("status", "ERROR");
            errorObject.addProperty("message", "Terjadi kesalahan saat memproses input Message: " + e.getMessage());
            jsonArray.add(errorObject);
        }
    
        return new GsonBuilder().setPrettyPrinting().create().toJson(jsonArray);
    }
    
    //-----------------------------------------------------------------
    // Parsing respon server netman 2410
    //-----------------------------------------------------------------
    public static String ResponServerParsing_2410(String inputMessage) {
        JsonArray jsonArray = new JsonArray();
        JsonObject parsedObject = new JsonObject();
    
        try {
            // Daftar nama field
            String[] fields = {
                "mti",  "bit_map", "pan_len", "pan", "CurrISOCode", "CurrMinorUnit", "CurrValueAmount", "switcher_tan", 
                "dtl_trans", "merchant", "bank_len", "bank_id", "rc", "apd_Len", "switcher_id", "subscriber_id", 
                "bills_status", "bills_status_payment", "bills_outstanding", "refnum_srv", "refnum_switcher", 
                "subscriber_name", "service_unitaddress", "service_unitphone", "subscriber_segmentation", 
                "subscriber_powerconsuming", "servbill_chargeadmin", "servbill_period_1", "servbill_duedate_1", 
                "subscriber_meterreaddate_1", "servbil_amount_1", "servbil_incentive_1", "servbil_tax_inkaso_1", 
                "servbill_penaltyfee_1", "servbill_vmeterlast_SLALWBP_1", "servbill_vmetercurrent_SAHLWBP_1", 
                "servbill_vmeterlast_SLAWBP_1", "servbill_vmetercurrent_SAHWBP_1", "servbill_vmeterlast_SLAKVARH_1", 
                "servbill_vmetercurrent_SAHKVARH_1", "servbill_period_2", "servbill_duedate_2", 
                "subscriber_meterreaddate_2", "servbil_amount_2", "servbil_incentive_2", "servbil_tax_inkaso_2", 
                "servbill_penaltyfee_2", "servbill_vmeterlast_SLALWBP_2", "servbill_vmetercurrent_SAHLWBP_2", 
                "servbill_vmeterlast_SLAWBP_2", "servbill_vmetercurrent_SAHWBP_2", "servbill_vmeterlast_SLAKVARH_2", 
                "servbill_vmetercurrent_SAHKVARH_2", "servbill_period_3", "servbill_duedate_3", 
                "subscriber_meterreaddate_3", "servbil_amount_3", "servbil_incentive_3", "servbil_tax_inkaso_3", 
                "servbill_penaltyfee_3", "servbill_vmeterlast_SLALWBP_3", "servbill_vmetercurrent_SAHLWBP_3", 
                "servbill_vmeterlast_SLAWBP_3", "servbill_vmetercurrent_SAHWBP_3", 
                "servbill_vmeterlast_SLAKVARH_3", "servbill_vmetercurrent_SAHKVARH_3", "servbill_period_4", 
                "servbill_duedate_4", "subscriber_meterreaddate_4", "servbil_amount_4", "servbil_incentive_4", 
                "servbil_tax_inkaso_4", "servbill_penaltyfee_4", "servbill_vmeterlast_SLALWBP_4", 
                "servbill_vmetercurrent_SAHLWBP_4", "servbill_vmeterlast_SLAWBP_4", "servbill_vmetercurrent_SAHWBP_4", 
                "servbill_vmeterlast_SLAKVARH_4", "servbill_vmetercurrent_SAHKVARH_4", "apd_len_2200", "mti_2200", 
                "switcher_tan_2200", "dtl_trans_2200", "bank_id_2200"
            };
    
            // Panjang masing-masing field
            int[] fieldLengths = {
                4, 16, 2, 5, 3, 1, 12, 12, 14, 4, 2, 7, 4, 3, 7, 12, 1, 1, 2, 32, 32, 25, 5, 15, 4, 9, 9, 6, 8, 8, 
                12, 11, 10, 12, 8, 8, 8, 8, 8, 8, 6, 8, 8, 12, 11, 10, 12, 8, 8, 8, 8, 8, 8, 6, 8, 8, 12, 11, 10, 
                12, 8, 8, 8, 8, 8, 8, 6, 8, 8, 12, 11, 10, 12, 8, 8, 8, 8, 8, 8, 2, 4, 12, 14, 7
            };
    
            // Parsing data awal
            int currentIndex = 0;
            boolean skipPeriod2 = false;
            boolean skipPeriod3 = false;
            boolean skipPeriod4 = false;
            boolean disablePeriod2 = false;
            boolean disablePeriod3 = false;
            boolean disablePeriod4 = false;
            String billsStatusValue = "";
    
            for (int i = 0; i < fields.length; i++) {
                // Lewati parsing jika data tidak cukup
                if (inputMessage.length() < currentIndex + fieldLengths[i]) {
                    break;
                }
    
                String value = inputMessage.substring(currentIndex, currentIndex + fieldLengths[i]);
    
                // Ambil nilai bills_status
                if (fields[i].equalsIgnoreCase("bills_status")) {
                    billsStatusValue = value;
                    if (value.equals("1")) {
                        disablePeriod2 = true;
                        disablePeriod3 = true;
                        disablePeriod4 = true;
                    }

                    if (value.equals("2")) {
                        disablePeriod3 = true;
                        disablePeriod4 = true;
                    }

                    if (value.equals("3")) {
                        disablePeriod4 = true;
                    }
                }
    
                // Deteksi kondisi kosong untuk blok 2-4
                if (fields[i].equals("servbill_period_2") && (value.trim().isEmpty() || value.equals("000000"))) {
                    skipPeriod2 = true;
                }
                if (fields[i].equals("servbill_period_3") && (value.trim().isEmpty() || value.equals("000000"))) {
                    skipPeriod3 = true;
                }
                if (fields[i].equals("servbill_period_4") && (value.trim().isEmpty() || value.equals("000000"))) {
                    skipPeriod4 = true;
                }
    
                // Skipping berdasarkan kondisi period kosong
                if (((skipPeriod2 || disablePeriod2) && fields[i].contains("_2")) ||
                    ((skipPeriod3 || disablePeriod3) && fields[i].contains("_3")) ||
                    ((skipPeriod4 || disablePeriod4) && fields[i].contains("_4"))) {
                    continue;
                }
    
                parsedObject.addProperty(fields[i], value);
                currentIndex += fieldLengths[i];
            }
    
            // Parsing data tambahan (jika ada info 2200 di akhir)
            if (currentIndex < inputMessage.length() && billsStatusValue.equals("1")) {
                String sisaMessage = inputMessage.substring(currentIndex);

                // Field dan panjang data tambahan
                String[] extraFields = { "apd_len_2200", "mti_2200", "switcher_tan_2200", "dtl_trans_2200", "bank_id_2200" };
                int[] extraFieldLengths = { 2, 4, 12, 14, 7 };

                int extraIndex = 0;

                for (int i = 0; i < extraFields.length; i++) {
                    // Hindari index out of bound
                    if (sisaMessage.length() < extraIndex + extraFieldLengths[i]) {
                        break;
                    }

                    String value = sisaMessage.substring(extraIndex, extraIndex + extraFieldLengths[i]);
                    parsedObject.addProperty(extraFields[i], value);
                    extraIndex += extraFieldLengths[i];
                }
            }
    
            jsonArray.add(parsedObject);
        } catch (Exception e) {
            JsonObject errorObject = new JsonObject();
            errorObject.addProperty("status", "ERROR");
            errorObject.addProperty("message", "Terjadi kesalahan saat memproses inputMessage: " + e.getMessage());
            jsonArray.add(errorObject);
        }
    
        // return new Gson().toJson(jsonArray);
        return new GsonBuilder().setPrettyPrinting().create().toJson(jsonArray);
    }    


    // Metode main untuk testing parsing message
    public static void main(String[] args) {
        // Contoh input message sesuai format panjang field yang didefinisikan
        // (isi ini harus disesuaikan dengan fieldLengths agar parsing tidak gagal)
        String inputMessage = "2400503000410001010005115013600000006262391000000000001202504300748146017070080061499008CA0111100125285033034B32117F08A24F79B36867F771B23809F0BB3A2EB1B64EDAABB39E2D03333331PRMHN DOKTER RSU -18-    11115                 R20000035000000000002024122024122000000000000001864427D000000000000000000000000001500000000680400007966000000000000000000000000000000002025012025012000000000000001862828D000000000000000000000000001500000000564300006804000000000000000000000000000000002025022025022000000000000002085136D00000000000000000000000000150000000043430000564300000000000000000000000000000000372200000000000001202504300748140080061";

        // Panggil method parsing
        String hasilParsing = ReguestClientParsing_2400(inputMessage);

        // Cetak hasilnya
        System.out.println("Hasil parsing 2400 :\n" + hasilParsing+"\n");

        //--------------------------------------------------------------------------------------------------------------------
        // Contoh input message sesuai format panjang field yang didefinisikan
        // (isi ini harus disesuaikan dengan fieldLengths agar parsing tidak gagal)
        String inputMessage2410 = "24105030004102010100051150136000000022351360000000000012025043010520960170700800610000269008CA01111001252850110144B4190450E34C11BDDA269491C46D79F0BB3A2EB1B64EDAABB39E2D03333331PRMHN DOKTER RSU -18-    11115                 R20000035000000000002025022025022000000000000002085136D00000000000000000000000000150000000043430000564300000000000000000000000000000000372200000000000001202504301052090080061";

        // Panggil method parsing
        String hasilParsing2410 = ResponServerParsing_2410(inputMessage2410);

        // Cetak hasilnya
        System.out.println("Hasil parsing 2410 :\n" + hasilParsing2410);
    }

}
