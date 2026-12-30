package com.breeze.app.web;

import com.breeze.app.mapper.RecordMapper;
import com.breeze.app.pojo.Record;
import com.breeze.app.utils.GsonUtils;
import com.breeze.app.utils.SqlSessionUtil;
import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.ibatis.session.SqlSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

@WebServlet(value = {"/record"})
public class RecordDatabase extends HttpServlet {


    Gson gson = GsonUtils.getGson();//获取已经规定好格式的gson


    SqlSession sqlSession;
    //auto create dao(it call mapper in the mybatis) Impl class
    RecordMapper recordMapper;

    @Override
    public void init() {
        sqlSession = SqlSessionUtil.openSqlSession();
        recordMapper = sqlSession.getMapper(RecordMapper.class);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {

        response.setContentType("text/text");
        PrintWriter out = response.getWriter();

        Record record = new Record();    //init
        int count = 0;

//        增加连接有效性检测，以确保在使用连接之前进行连接的有效性验证，并重新建立连接（如果需要）
        try {
            if (sqlSession.getConnection().isClosed()) {
                sqlSession = SqlSessionUtil.openSqlSession();
                recordMapper = sqlSession.getMapper(RecordMapper.class);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

//        请删掉 super.doGet(request, response)
        String msg = "{\"result\":\"1\"}";
        String dao = request.getParameter("dao");
        String data = request.getParameter("data");
        if (dao == null) {

        } else if (dao.equals("select")) {
            //http://39.101.69.34:8181/info/record?dao=select&data=?
//            JSONObject str = new JSONObject(data);
            record = recordMapper.selectByPrimaryKey(Integer.parseInt(data));
            if (record == null) {
                out.print("{result:0}");
                return;
            }
            out.print(gson.toJson(record));
            return;

        } else if (dao.equals("insert")) {
            //http://39.101.69.34:8181/info/record?dao=insert&data=imgFlag,cloudSrc,detectUser,result
            String[] str = data.split(",");
            record.setId(0);//使用自动增长的id
            record.setImgflag(Boolean.parseBoolean(str[0]));
            record.setCloudsrc(str[1]);
            record.setDetecttime(new Date());
            record.setDetectuser(str[2]);
            record.setResult(str[3]);
            count = recordMapper.insert(record);
            msg = "{id:" + record.getId() + "}";

        } else if (dao.equals("delete")) {
            //http://39.101.69.34:8181/info/record?dao=delete&data=id?
            // 注销账户
            count = recordMapper.deleteByPrimaryKey((Integer.parseInt(data)));

        } else if (dao.equals("update")) {
            //http://39.101.69.34:8181/info/record?dao=update&data=id,imgFlag,cloudSrc,detectUser,result
            String[] str = data.split(",");
            record = new Record();
            record.setId(Integer.parseInt(str[0]));//id必须有
            for (int i = 0; i < str.length; i++) {
//                约定null为不修改
                if (!str[i].equals("null")) {
                    switch (i) {
                        case 1:
                            record.setImgflag(Boolean.parseBoolean(str[i]));
                            break;
                        case 2:
                            record.setCloudsrc(str[i]);
                            break;
                        case 3:
                            record.setDetectuser(str[i]);
                            break;
                        case 4:
                            record.setResult(str[i]);
                            break;
                    }
                }
            }
            count = recordMapper.updateByPrimaryKey(record);
            msg = "{result:1}";

            //http://39.101.69.34:8181/info/record?dao=update&data=(imgFlag)true
        } else if (dao.equals("selectAll")) {
            List<Record> records = recordMapper.selectAll(Boolean.parseBoolean(data));
            out.print(gson.toJson(records));
            return;
        }
        if (count >= 1) {
            sqlSession.commit();
            out.print(msg);
        } else {
            out.print("{result:0}");
        }


    }

    @Override
    public void destroy() {
        SqlSessionUtil.closeSqlSession(sqlSession);
    }
}
