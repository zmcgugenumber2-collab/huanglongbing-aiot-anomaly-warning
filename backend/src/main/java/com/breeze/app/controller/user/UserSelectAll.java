package com.breeze.app.controller.user;

import com.breeze.app.mapper.UserMapper;
import com.breeze.app.pojo.User;
import com.breeze.app.utils.SqlSessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.ibatis.session.SqlSession;

import java.io.IOException;
import java.util.List;


@WebServlet("/user/selectAll")
public class UserSelectAll extends HttpServlet {

   // private static final Logger logger = LoggerFactory.getLogger(UserDatabase.class);

    SqlSession sqlSession;
    //auto create dao(it call mapper in the mybatis) Impl class
    UserMapper userMapper;

    /*
   @RequestMapping(value = "/user")
   public void userlist(HttpSession session,HttpServletResponse response,HttpServletRequest request) throws IOException {
        sqlSession = SqlSessionUtil.openSqlSession();
       userMapper = sqlSession.getMapper(UserMapper.class);
       List<User> users = userMapper.selectAll();
       session.setAttribute("userlist",users);
       System.out.println(request.getContextPath()+"/table_data_tables.jsp");
       response.sendRedirect(request.getContextPath()+"/table_data_tables.jsp");
   }
     */

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        sqlSession = SqlSessionUtil.openSqlSession();
        userMapper = sqlSession.getMapper(UserMapper.class);
        List<User> users = userMapper.selectAll();
        HttpSession session = req.getSession();
        session.setAttribute("userlist",users);
        System.out.println(req.getContextPath()+"/table_data_tables.jsp");

        resp.sendRedirect(req.getContextPath()+"/table_data_tables.jsp");
        resp.setContentType("text/text");
        resp.getWriter().write("success");
    }
}
