package com.breeze.app.controller.user;

import com.breeze.app.mapper.UserMapper;
import com.breeze.app.utils.SqlSessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.ibatis.session.SqlSession;

import java.io.IOException;

@WebServlet("/user/delete")
public class UserDelete extends HttpServlet {

    SqlSession sqlSession;
    //auto create dao(it call mapper in the mybatis) Impl class
    UserMapper userMapper;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        sqlSession = SqlSessionUtil.openSqlSession();
        userMapper = sqlSession.getMapper(UserMapper.class);
        String id = req.getParameter("id");
        int i = userMapper.deleteByPrimaryKey(Integer.parseInt(id));
        resp.setContentType("text/text");
        //System.out.println(req.getContextPath()+"/table_data_tables.jsp");
        if(i==1) {
            sqlSession.commit();
            resp.getWriter().write("success");
        }
        else
            resp.getWriter().write("error");

    }
}
