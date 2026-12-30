package com.breeze.app.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.log4j.Logger;

import java.io.*;

@WebServlet("/download")
public class DownloadVideoServlet extends HttpServlet {
    private static final Logger logger = Logger.getLogger(DownloadVideoServlet.class);

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) {
        String videoPath = request.getParameter("path");
        // 设置响应类型为视频文件
        response.setContentType("video/mp4");
        File videoFile = new File(videoPath);
        // 设置响应头，告诉浏览器文件的大小和下载方式
        response.setHeader("Content-Length", String.valueOf(videoFile.length()));
        response.setHeader("Content-Disposition", "attachment; filename=" + videoFile.getName());
        // 将视频文件写入响应输出流
        try (InputStream inputStream = new FileInputStream(videoFile);
             OutputStream outputStream = response.getOutputStream()) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
        } catch (Exception e) {
            logger.info("error:" + e.toString());
            return;
        }
        logger.info("successssssssssssfully:");
    }
}
