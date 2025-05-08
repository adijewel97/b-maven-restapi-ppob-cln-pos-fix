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
public class Pos_01BInqueryController_21_me1 {

    // Mendapatkan logger dari LoggerUtil
    private static final Logger logger = LoggerUtil.getLogger(Pos_01BInqueryController_21_me1.class);

    //-----------------------------------------------------------------
    //1. ppob signin
    //-----------------------------------------------------------------
    @POST
    @Path("/post_ppob_inquery_me")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public String addBanklogin(String jsonBody) {
        
        String vstatus        = "ERROR";
        String vstatus_msg    = "";
        String message        = "";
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
            message = GetJsonToMsg_2100(jsonBody);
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
                    serverResponseArrayParsing = JsonParser.parseString(ResponServerParsing_2110(serverResponse)).getAsJsonArray();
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
        response.add("ClientInqueryParsing", JsonParser.parseString(ReguestClientParsing_2100(clientMessage)));
        response.addProperty("ServerResponse", serverResponse);
        response.add("serverResponseParsing", serverResponseParsing);

        String formattedJson = new GsonBuilder().setPrettyPrinting().create().toJson(response);
        logger.info("INFO: Response JSON: " + formattedJson);
        return formattedJson;
    }

    public String GetJsonToMsg_2100(String jsonBody) {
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
                // Validasi `message`
                if (!inputObject.has("message") || inputObject.get("message").getAsString().isEmpty()) {
                    message = "";
                } else {
                    message = inputObject.get("message").getAsString();
    
                    // Gunakan ReguestClientParsing_2100 untuk mendapatkan hasil format JSON
                    String formattedJsonOutput = ReguestClientParsing_2100(message);
    
                    // Cetak JSON terformat di log
                    logger.info(" - Send Request Body Parsing Type 1: " + formattedJsonOutput);
                }
            } else if (typeMessage == 2) {
                StringBuilder sb = new StringBuilder();

                // Mengambil setiap field dengan nilai default jika field tidak ada
                String mti            = inputObject.has("mti")           ? inputObject.get("mti").getAsString() : "";
                String bit_map        = inputObject.has("bit_map")       ? inputObject.get("bit_map").getAsString() : "";
                String pan_len        = inputObject.has("pan_len")       ? inputObject.get("pan_len").getAsString() : "";
                String pan            = inputObject.has("pan")           ? inputObject.get("pan").getAsString() : "";
                String switcher_tan   = inputObject.has("switcher_tan")  ? inputObject.get("switcher_tan").getAsString() : "";
                String dtl_trans      = inputObject.has("dtl_trans")     ? inputObject.get("dtl_trans").getAsString() : "";
                String merchant       = inputObject.has("merchant")      ? inputObject.get("merchant").getAsString() : "";
                String bank_len       = inputObject.has("bank_len")      ? inputObject.get("bank_len").getAsString() : "";
                String bank_id        = inputObject.has("bank_id")       ? inputObject.get("bank_id").getAsString() : "";
                String apd_Len        = inputObject.has("apd_Len")       ? inputObject.get("apd_Len").getAsString() : "";
                String switcher_id    = inputObject.has("switcher_id")   ? inputObject.get("switcher_id").getAsString() : "";
                String subscriber_id  = inputObject.has("subscriber_id") ? inputObject.get("subscriber_id").getAsString() : "";
    
                sb.append(mti).
                    append(bit_map).
                    append(pan_len).
                    append(pan).
                    append(switcher_tan).
                    append(dtl_trans).
                    append(merchant).
                    append(bank_len).
                    append(bank_id).
                    append(apd_Len).
                    append(switcher_id).
                    append(subscriber_id);
    
                // Konversi ke format JSON yang rapi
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
    // Parsing Request Client 2100
    //-----------------------------------------------------------------
    public static String ReguestClientParsing_2100(String inputMessage) {
        JsonArray jsonArray = new JsonArray();
        JsonObject parsedObject = new JsonObject();
    
        try {
            // Daftar nama field
            String[] fields = {
                               "mti", "bit_map", "pan_len", "pan", "switcher_tan", "dtl_trans",
                                "merchant", "bank_len", "bank_id", "apd_Len", "switcher_id", "subscriber_id"
                              };
    
            // Panjang masing-masing field
            int[] fieldLengths = {4, 16, 2, 5, 12, 14, 4, 2, 7, 3, 7, 12};
            int currentIndex = 0;
    
            // Parsing data awal
            for (int i = 0; i < fields.length; i++) {
                if (inputMessage.length() >= currentIndex + fieldLengths[i]) {
                    String value = inputMessage.substring(currentIndex, currentIndex + fieldLengths[i]);
                    parsedObject.addProperty(fields[i], value.trim());
                    currentIndex += fieldLengths[i];
                } else {
                    parsedObject.addProperty(fields[i], "");
                    break;
                }
            }
    
            // Tambahkan objek yang telah diparsing ke JsonArray
            jsonArray.add(parsedObject);
    
        } catch (Exception e) {
            // Tangani error dengan menambahkan objek error ke JsonArray
            JsonObject errorObject = new JsonObject();
            errorObject.addProperty("status", "ERROR");
            errorObject.addProperty("message", "Terjadi kesalahan saat memproses inputMessage: " + e.getMessage());
            jsonArray.add(errorObject);
        }
    
        // Kembalikan JSON dalam bentuk String
        return new GsonBuilder().setPrettyPrinting().create().toJson(jsonArray);
    }
    
    //-----------------------------------------------------------------
    // Parsing respon server netman 2110
    //-----------------------------------------------------------------
    public static String ResponServerParsing_2110(String inputMessage) {
        JsonArray jsonArray = new JsonArray();
        JsonObject parsedObject = new JsonObject();
        String rcValue = "0000";
    
        try {
            // Daftar nama field
            String[] fields = {
                "mti", "bit_map", "pan_len", "pan", "CurrISOCode", "CurrMinorUnit", "CurrValueAmount", "switcher_tan",
                "dtl_trans", "merchant", "bank_len", "bank_id", "RC", "apd_Len", "switcher_id", "subscriber_id",
                "bills_status", "bills_outstanding", "refnum_srv", "subscriber_name", "service_unitaddress",
                "service_unitphone", "subscriber_segmentation", "subscriber_powerconsuming", "servbill_chargeadmin",
                "servbill_period_1", "servbill_duedate_1", "subscriber_meterreaddate_1", "servbil_amount_1",
                "servbil_incentive_1", "servbil_tax_inkaso_1", "servbill_penaltyfee_1", "servbill_vmeterlast_SLALWBP_1",
                "servbill_vmetercurrent_SAHLWBP_1", "servbill_vmeterlast_SLAWBP_1", "servbill_vmetercurrent_SAHWBP_1",
                "servbill_vmeterlast_SLAKVARH_1", "servbill_vmetercurrent_SAHKVARH_1",
                "servbill_period_2", "servbill_duedate_2", "subscriber_meterreaddate_2", "servbil_amount_2",
                "servbil_incentive_2", "servbil_tax_inkaso_2", "servbill_penaltyfee_2", "servbill_vmeterlast_SLALWBP_2",
                "servbill_vmetercurrent_SAHLWBP_2", "servbill_vmeterlast_SLAWBP_2", "servbill_vmetercurrent_SAHWBP_2",
                "servbill_vmeterlast_SLAKVARH_2", "servbill_vmetercurrent_SAHKVARH_2", "servbill_period_3",
                "servbill_duedate_3", "subscriber_meterreaddate_3", "servbil_amount_3", "servbil_incentive_3",
                "servbil_tax_inkaso_3", "servbill_penaltyfee_3", "servbill_vmeterlast_SLALWBP_3",
                "servbill_vmetercurrent_SAHLWBP_3", "servbill_vmeterlast_SLAWBP_3", "servbill_vmetercurrent_SAHWBP_3",
                "servbill_vmeterlast_SLAKVARH_3", "servbill_vmetercurrent_SAHKVARH_3",
                "servbill_period_4", "servbill_duedate_4", "subscriber_meterreaddate_4", "servbil_amount_4",
                "servbil_incentive_4", "servbil_tax_inkaso_4", "servbill_penaltyfee_4",
                "servbill_vmeterlast_SLALWBP_4", "servbill_vmetercurrent_SAHLWBP_4", "servbill_vmeterlast_SLAWBP_4",
                "servbill_vmetercurrent_SAHWBP_4", "servbill_vmeterlast_SLAKVARH_4", "servbill_vmetercurrent_SAHKVARH_4"
            };
    
            int[] fieldLengths = {
                4, 16, 2, 5, 3, 1, 12, 12, 14, 4, 2, 7, 4, 3, 7, 12, 1, 2, 32, 25, 5, 15, 4, 9, 9, 6, 8, 8, 12, 11,
                10, 12, 8, 8, 8, 8, 8, 8, 6, 8, 8, 12, 11, 10, 12, 8, 8, 8, 8, 8, 8, 6, 8, 8, 12, 11, 10, 12, 8, 8,
                8, 8, 8, 8, 6, 8, 8, 12, 11, 10, 12, 8, 8, 8, 8, 8, 8
            };
    
            int currentIndex = 0;
            boolean skipPeriod2 = false;
            boolean skipPeriod3 = false;
            boolean skipPeriod4 = false;
    
            for (int i = 0; i < fields.length; i++) {
                if (inputMessage.length() >= currentIndex + fieldLengths[i]) {
                    String value = inputMessage.substring(currentIndex, currentIndex + fieldLengths[i]);
    
                    // Cek apakah perlu skip untuk blok data period_2, _3, _4
                    if (fields[i].equals("servbill_period_2") && (value.trim().isEmpty() || value.equals("000000"))) {
                        skipPeriod2 = true;
                    }
                    if (fields[i].equals("servbill_period_3") && (value.trim().isEmpty() || value.equals("000000"))) {
                        skipPeriod3 = true;
                    }
                    if (fields[i].equals("servbill_period_4") && (value.trim().isEmpty() || value.equals("000000"))) {
                        skipPeriod4 = true;
                    }
    
                    // Skipping field terkait period yang kosong
                    if ((skipPeriod2 && fields[i].contains("_2")) ||
                        (skipPeriod3 && fields[i].contains("_3")) ||
                        (skipPeriod4 && fields[i].contains("_4"))) {
                        continue; // lompat ke field berikutnya
                    }
                    
                    parsedObject.addProperty(fields[i], value);
    
                    if (fields[i].equals("RC")) {
                        rcValue = value;
                    }
    
                    currentIndex += fieldLengths[i];
    
                    if (rcValue.equals("0048") && fields[i].equals("register_expiredate")) {
                        break;
                    }
                    
                    if (rcValue.equals("0088") && fields[i].equals("refnunum_srv")) {
                        String sisaMessage = inputMessage.substring(currentIndex);
                        if (sisaMessage.length() >= 3) {
                            String infoTextLen = sisaMessage.substring(0, 3);
                            String infoText = sisaMessage.substring(3);
                            parsedObject.addProperty("info_text_len", infoTextLen);
                            parsedObject.addProperty("info_text", infoText);
                        }
                        break;
                    }
                } else {
                    break; // Hanya break, tidak addProperty kosong
                }
            }
    
            jsonArray.add(parsedObject);
        } catch (Exception e) {
            JsonObject errorObject = new JsonObject();
            errorObject.addProperty("status", "ERROR");
            errorObject.addProperty("message", "Terjadi kesalahan saat memproses inputMessage: " + e.getMessage());
            jsonArray.add(errorObject);
        }
    
        return new Gson().toJson(jsonArray);
    }    
    
}
