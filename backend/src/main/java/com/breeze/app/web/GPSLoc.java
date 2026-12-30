package com.breeze.app.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(value = {"/loc_map"})
public class GPSLoc extends HttpServlet {
    /*

$GPRMC,075157.00,A,2516.89709,N,11022.15141,E,4.110,92.54,121123,,,A*5C
$GPVTG,92.54,T,,M,4.110,N,7.612,K,A*01
$GPGGA,075157.00,2516.89709,N,11022.15141,E,1,04,5.50,177.7,M,-17.6,M,,*7D
$GPGSA,A,3,32,29,28,31,,,,,,,,,8.24,5.50,6.14*0D
$GPGSV,2,1,05,16,63,236,21,28,40,049,33,29,16,052,36,31,51,016,18*7C
$GPGSV,2,2,05,32,34,130,30*4B
$GPGLL,2516.89709,N,11022.15141,E,075157.00,A,A*67

    * */

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String message = "";
//        try {
//            int port = 8183;
//            ServerSocket serverSocket = new ServerSocket(port);
//            System.out.println("Server is listening on port " + port);
//
//            Socket socket = serverSocket.accept();
//            System.out.println("Client connected: " + socket.getInetAddress());
//
//            BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
//            message = input.readLine();
//            System.out.println("Received message: " + message);
//
//            serverSocket.close();
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
        message = "ugfffjf,2016.89709,N,11122.15141,E";
        String[] enterSplit = message.split("\r");
        String[] commaSplit = enterSplit[enterSplit.length - 1].split(",");
        String loc = commaSplit[1] + "," + commaSplit[2] + "," + commaSplit[3] + "," + commaSplit[4];
        request.setAttribute("loc", loc);
        request.getRequestDispatcher("/loc_map.jsp").forward(request, response);

    }


}
