package Gameserver;

import org.json.JSONObject;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;


public class ClientTest {
    final static String host ="127.0.0.1";
    final static int port = 5555;


    public static void main(String[] args) {
        try (Socket socket = new Socket(host, port);
             InputStream in = socket.getInputStream();

             OutputStream out = socket.getOutputStream();
             PrintWriter writer = new PrintWriter(new OutputStreamWriter(out, "UTF-8"), true);
        ){
//            String move = "A7-A6-1";
//            String jsonStringLiteral = "\"" + move + "\"";  // ergibt: "\"A7-A6-1\""
//            writer.println(jsonStringLiteral);
            System.out.println("ikjsafblzwehvbg");
            System.out.println(readJsonObject(in));;
        }catch (Exception e){

        }
    }

    private static String readJsonObject(InputStream in) throws IOException {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        byte[] tmp = new byte[256];
        int r;
        while ((r = in.read(tmp)) != -1) {
            buf.write(tmp, 0, r);
            String s = buf.toString(StandardCharsets.UTF_8.name()).trim();
            System.out.println("esdiwjbpuewbgwer");
            // sobald das gelesene String mit '}' endet, brechen wir ab

            return s;


        }
        throw new EOFException("Connection closed before full JSON received");
    }


}
