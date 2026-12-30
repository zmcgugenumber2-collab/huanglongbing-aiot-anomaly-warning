package com.breeze.app.web;

import com.breeze.app.mapper.UserMapper;
import com.breeze.app.utils.SqlSessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.ibatis.session.SqlSession;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet(value = "/dtu")
public class ServerDtu extends HttpServlet {


    SqlSession sqlSession;
    //auto create dao(it call mapper in the mybatis) Impl class
    UserMapper userMapper;

    @Override
    public void init() {
        sqlSession = SqlSessionUtil.openSqlSession();
        userMapper = sqlSession.getMapper(UserMapper.class);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {


        response.setContentType("text/text");
        PrintWriter out = response.getWriter();

        System.out.println("{connect_state:success}");
        out.print("{connect_state:success}");

    }

    @Override
    public void destroy() {
        SqlSessionUtil.closeSqlSession(sqlSession);

    }
}
