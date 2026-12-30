package com.breeze.app.controller.user;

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

@WebServlet("/user/update")
public class UserUpdate extends HttpServlet {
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



        String id = req.getParameter("id");
        String email = req.getParameter("email");
        String name = req.getParameter("name");
        String signtime = req.getParameter("signtime");
        String password = req.getParameter("password");
        String phone = req.getParameter("phone");
        System.out.println(id);System.out.println(email);System.out.println(name);System.out.println(signtime);System.out.println(password);System.out.println(phone);
        User user = new User(Integer.parseInt(id),phone,email,name,null,null,password);

        /*
        String email = parameterMap.get("email")[0];
        String name = parameterMap.get("name")[0];
        String signtime = parameterMap.get("signtime")[0];
        String password = parameterMap.get("password")[0];
        id=new String(id.getBytes("iso-8859-1"), "utf-8");
        phone=new String(phone.getBytes("iso-8859-1"), "utf-8");
        email=new String(email.getBytes("iso-8859-1"), "utf-8");
        name=new String(name.getBytes("iso-8859-1"), "utf-8");
        signtime=new String(signtime.getBytes("iso-8859-1"), "utf-8");
        password=new String(password.getBytes("iso-8859-1"), "utf-8");
         */
        int i = userMapper.updateByPrimaryKey(user);
       System.out.println(i);
      sqlSession.commit();
        // 2、获取表单中文件数据
        resp.sendRedirect(req.getContextPath()+"/user/selectAll");
    }
}
