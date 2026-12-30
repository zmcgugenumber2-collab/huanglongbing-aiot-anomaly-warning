package com.breeze.app.web;

import com.breeze.app.mapper.UserMapper;
import com.breeze.app.pojo.User;
import com.breeze.app.utils.SqlSessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.ibatis.session.SqlSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet(value = "/user/list")
public class UserController extends HttpServlet {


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

//        增加连接有效性检测，以确保在使用连接之前进行连接的有效性验证，并重新建立连接（如果需要）
        try {
            if (sqlSession.getConnection().isClosed()) {
                sqlSession = SqlSessionUtil.openSqlSession();
                userMapper = sqlSession.getMapper(UserMapper.class);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        List<User> users = userMapper.selectAll();

        request.setAttribute("userList",users);

        request.getRequestDispatcher("/user_list.jsp").forward(request, response);

    }

    @Override
    public void destroy() {
        SqlSessionUtil.closeSqlSession(sqlSession);

    }
}
