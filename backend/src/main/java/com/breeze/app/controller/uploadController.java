package com.breeze.app.controller;

import com.jcraft.jsch.ChannelShell;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import org.apache.log4j.Logger;

import java.io.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@MultipartConfig
@WebServlet("/upload")
public class uploadController extends HttpServlet {
    private static final String SERVER_IP = "39.101.69.34";
    private static final int PORT = 22;
    private static final String USERNAME = "root";
    private static final String PASSWORD = "Iot123456";
    private static final Logger logger = Logger.getLogger(uploadController.class);
    private String outputFileDir = null;
    private boolean haveResult = false;

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Process process = null;
        String savePath = "/home/orange/yolov5-mask-42-master/data/images/phone/";
        String detectedPath = "/home/orange/yolov5-mask-42-master/runs/detect/";

        // 处理文件上传
        Part filePart = request.getPart("file");
        String filename = getFileName(filePart);
        filename = "leaf" + filename.substring(filename.lastIndexOf("."), filename.length());
        savePath = savePath + filename;
        // save file
        try {
            try (InputStream input = filePart.getInputStream();
                 OutputStream output = new FileOutputStream(savePath)) {
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = input.read(buffer)) != -1) {
                    output.write(buffer, 0, bytesRead);
                }
            }

            // run command
            //             执行命令并获取输出
            String[] commands = {"cd /home/orange/yolov5-mask-42-master/", "python detect.py --weights runs/train/exp42/weights/best.pt --source data/images/phone/"};
            String finalFilename = filename;
            Runnable sshExecution = () -> {
                try {
                    JSch jsch = new JSch();
                    Session session = jsch.getSession(USERNAME, SERVER_IP, PORT);
                    session.setPassword(PASSWORD);
                    session.setConfig("StrictHostKeyChecking", "no");
                    session.setTimeout(30000);
                    session.connect();

                    ChannelShell channel = (ChannelShell) session.openChannel("shell");
                    channel.connect();

                    String command = buildCommandString(finalFilename, commands);
                    executeSSHCommand(channel, command);
                    outputFileDir = processOutput(channel);
//                    showName = "show_leaf" + finalFilename.substring(finalFilename.lastIndexOf("."), finalFilename.length());

                    logger.info(outputFileDir);

                    channel.disconnect();
                    session.disconnect();

                } catch (Exception e) {
                    logger.info(e.toString());
                } finally {
                    haveResult = true;
                }
            };

            Thread sshThread = new Thread(sshExecution);
            sshThread.start();

            long time = 0;
            // 一直等到检测结束
            while (!haveResult) {
                Thread.sleep(500);
                logger.info("tine="+(time += 0.5));
            }
            haveResult = false;//复原，用于下次检测
            if (outputFileDir == null) {
                outputFileDir = getMaxDirForExp(detectedPath);
            }

            // video
            if (filename.indexOf("mp") != -1) {
                response.setContentType("text/text");
                String resultDir = detectedPath + outputFileDir + "/" + filename;
                response.getWriter().print(resultDir);
                logger.info("检测成功" + resultDir);
            } else {
                //拿结果
                //根据文件类型设置响应类型(视频直接以流形式传回前端会有206错误)
                String mimeType = getServletContext().getMimeType(filename);
                response.setContentType(mimeType != null ? mimeType : "application/octet-stream"); // 如果获取到文件类型，则设置对应的文件类型，否则设置为默认的二进制流类型
                File file = new File(detectedPath + outputFileDir + "/" + filename);
                try (InputStream in = new FileInputStream(file);
                     OutputStream out = response.getOutputStream()) {
                    byte[] buffer = new byte[1024];
                    int length;
                    while ((length = in.read(buffer)) != -1) {
                        out.write(buffer, 0, length);
                    }
                }
            }
        } catch (Exception e) {
            // 输出日志信息
            logger.info(e.toString());
        } finally {
            if (process != null) {
                process.destroy();
            }
        }
    }

    private String buildCommandString(String filename, String[] commands) {
        StringBuilder commandBuilder = new StringBuilder();
        for (int i = 0; i < commands.length; i++) {
            commandBuilder.append(commands[i]);
            if (i != commands.length - 1) {
                commandBuilder.append(" && ");
            }
            if (i == commands.length - 1) {
                commandBuilder.append(filename);
            }
        }
        return commandBuilder.toString();
    }

    private void executeSSHCommand(ChannelShell channel, String command) throws Exception {
        OutputStream outputStream = channel.getOutputStream();
        PrintStream printStream = new PrintStream(outputStream, true, "UTF-8");
        printStream.println(command);
        printStream.flush();
    }

    private String processOutput(ChannelShell channel) throws Exception {
        InputStream inputStream = channel.getInputStream();
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
        String line;
        while ((line = bufferedReader.readLine()) != null) {
            System.out.println(line);
            if (line.contains("/detect/")) {
                String pattern = "exp\\d+";
                Pattern regex = Pattern.compile(pattern);
                Matcher matcher = regex.matcher(line);
                if (matcher.find()) {
                    return matcher.group();
                }
            }
        }
        return "";
    }

    private String getFileName(Part part) {
        String contentDisposition = part.getHeader("content-disposition");
        String[] tokens = contentDisposition.split(";");
        for (String token : tokens) {
            if (token.trim().startsWith("filename")) {
                return token.substring(token.indexOf('=') + 2, token.length() - 1);
            }
        }
        return "";
    }

    public static String getMaxDirForExp(String directory) {
        String maxDir = null;
        String dirName;
        File dir = new File(directory);
        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {//find first dir(exp)
                dirName = file.getName();
                if (file.isDirectory() && dirName.indexOf("exp") != -1) {
                    maxDir = dirName;
                    break;
                }
            }
            for (File file : files) {//find max dir(exp)
                if (file.isDirectory()) {
//                    System.out.println("Directory: " + file.getName());
//                    listFilesAndSubDirectories(file); // 递归调用，遍历子目录
                    dirName = file.getName();
                    if (dirName.indexOf("exp") != -1) {
//                        It returns a negative integer if the first string is lexicographically less than the second string,
//                        a positive integer if the first string is lexicographically greater than the second string,
//                        and zero if the strings are equal.
                        if (maxDir.compareTo(dirName) < 0) {
                            maxDir = dirName;
                        }
                    }
                } else {
//                    it's a file,do nothing
                }
            }
        }
        return maxDir;
    }

}

