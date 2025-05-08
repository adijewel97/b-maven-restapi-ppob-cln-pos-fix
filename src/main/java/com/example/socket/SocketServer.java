package com.example.socket; // Ganti dengan nama paket yang sesuai

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.logging.Logger;

import com.example.util.ConfigReader;
import com.example.util.LoggerUtil;



public class SocketServer {
    // private final String host = "10.14.152.104";  // Ganti dengan IP yang sesuai
    // private final int port = 55101;  // Ganti dengan port yang sesuai
    private final String host = ConfigReader.getHost();
    private final int    port = ConfigReader.getPort();

    // Mendapatkan logger dari LoggerUtil
    private static final Logger logger = LoggerUtil.getLogger(SocketServer.class);

    //-----------------------------------------------------------------
    // Fungsi untuk menghubungi server dan mengirim pesan
    //-----------------------------------------------------------------
    public String sendMessage(String message) {
        int maxRetries = 3;
        int retryDelay = 2000; // 2 detik
    
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try (Socket socket = new Socket(host, port);
                 BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                 PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
    
                // Tambahkan karakter EOF
                message += (char) 255;
                out.print(message);
                out.flush();
    
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) {
                    response.append(line).append("\n");
                }
    
                String out_response = response.toString().replace((char) 255, ' ').trim();
                return out_response;
    
            } catch (Exception e) {
                //System.out.println("Percobaan ke-" + attempt + ": Gagal terhubung ke server. " + e.getMessage());
                logger.info("Percobaan ke-" + attempt + ": Gagal terhubung ke server, ip:port : " +host+":"+port+" - " + e.getMessage());
                if (attempt < maxRetries) {
                    try {
                        Thread.sleep(retryDelay);
                    } catch (InterruptedException ignored) {}
                }
            }
        }
    
        return "Gagal terhubung ke server.";
    }
    
}
