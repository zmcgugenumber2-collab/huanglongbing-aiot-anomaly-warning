package com.breeze.app.controller;

import com.jcraft.jsch.ChannelShell;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.log4j.Logger;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

@WebServlet({"/uploadImgShow", "/showOneImg"})
public class ImageFinderController extends HttpServlet {
    private static final String SERVER_IP = "39.101.69.34";
    private static final int PORT = 22;
    private static final String USERNAME = "root";
    private static final String PASSWORD = "Iot123456";
    private static final Logger logger = Logger.getLogger(ImageFinderController.class);

    public List<String> findImages(String directory) {
        List<String> imagePaths = new ArrayList<>();
        File dir = new File(directory);
        if (!dir.exists() || !dir.isDirectory()) {
            return imagePaths;
        }
        findImagesInDirectory(dir, imagePaths);
        return imagePaths;
    }

    private void findImagesInDirectory(File directory, List<String> imagePaths) {
        File[] files = directory.listFiles();
        String str;
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    findImagesInDirectory(file, imagePaths);
                } else {
                    if (isImageFile(file)) {
                        str = file.getAbsolutePath();
                        imagePaths.add(str);
                    }
                }
            }
        }
    }

    private boolean isImageFile(File file) {
        String name = file.getName().toLowerCase();
        return name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png") || name.endsWith(".gif");
    }

    @Override
    public void service(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String servletPath = request.getServletPath();
        if (servletPath.equals("/showOneImg")) {
            String imgPath = request.getParameter("imgPath");
            File file = new File(imgPath);
            if (imgPath.endsWith(".png")) {
                response.setContentType("image/png");
            } else if (imgPath.endsWith(".jpg")) {
                response.setContentType("image/jpg");
            } else if (imgPath.endsWith("jpeg")) {
                response.setContentType("image/jpeg");
            }
//            response.setContentType("application/octet-stream");
            try (InputStream in = new FileInputStream(file);
                 OutputStream out = response.getOutputStream()) {
                byte[] buffer = new byte[1024];
                int length;
                while ((length = in.read(buffer)) != -1) {
                    out.write(buffer, 0, length);
                }
            } catch (Exception e) {
                logger.info(e);
            }
            return;
        }

        // 1. 执行SSH命令，将图片目录整个复制到工程里面
        String command = "cp -rf /home/orange/yolov5-mask-42-master/data/images/phone/ /opt/tomcat-10/webapps/o/";
        ChannelShell channel = null;
        Session session = null;
        try {
            JSch jsch = new JSch();
            session = jsch.getSession(USERNAME, SERVER_IP, PORT);
            session.setPassword(PASSWORD);
            session.setConfig("StrictHostKeyChecking", "no");
            session.setTimeout(30000);
            session.connect();

            channel = (ChannelShell) session.openChannel("shell");
            channel.connect();

            OutputStream outputStream = channel.getOutputStream();
            PrintStream printStream = new PrintStream(outputStream, true, "UTF-8");
            printStream.println(command);
            printStream.flush();

        } catch (Exception e) {
            logger.info(e.toString());
        } finally {
            channel.disconnect();
            session.disconnect();
        }
        // 2. 获取工程中对应目录的所有图片路径
        List<String> imagePaths = null;
        try {
//            imagePaths = findImages("D:\\Desktop\\app_plan\\file_test");
            imagePaths = findImages("/opt/tomcat-10/webapps/o/phone");
        } catch (Exception e) {
            logger.info(e);
        }
        imagePaths = getPathBelow(imagePaths, "phone");
        for (String imgstr :
                imagePaths) {
            logger.info(imgstr);
        }
        // 3. 拿到图片路径交给jsp
        HttpSession httpSession = request.getSession();
        httpSession.setAttribute("imgList", imagePaths);
//        return "redirect:/showUploadImg.jsp";
        response.sendRedirect(request.getContextPath() + "/showUploadImg.jsp");
    }

    private List<String> getPathBelow(List<String> imagePaths, String PathTarget) {
        List<String> val = new ArrayList<>();
        for (String imgStr :
                imagePaths) {
            int lastIndex = imgStr.lastIndexOf("phone");
            String result = imgStr.substring(lastIndex + 1);
            val.add(result);
        }
        return val;
    }

}
