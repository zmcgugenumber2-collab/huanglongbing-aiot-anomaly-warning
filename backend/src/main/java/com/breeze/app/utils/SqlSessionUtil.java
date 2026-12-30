package com.breeze.app.utils;

import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import java.io.IOException;

public class SqlSessionUtil {

    private SqlSessionUtil() {
    }

    // one database one SqlSessionFactory Object
    private static SqlSessionFactory sqlSessionFactory = null;

    private static ThreadLocal<SqlSession> local = new ThreadLocal<>();

    //made sqlSessionFactory
    static {//only run one time,but it exits in the whole time
        try {
            sqlSessionFactory = new SqlSessionFactoryBuilder().build(Resources.getResourceAsStream("mybatis-config.xml"));
            //direction a not default database
//            sqlSessionFactory = new SqlSessionFactoryBuilder().build(Resources.getResourceAsStream("mybatis-config.xml"),"app");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * get sqlSession
     *
     * @return sqlSession object
     */
    public static SqlSession openSqlSession() {
        //get from local Thread first
        // a thread a sqlSession object
        SqlSession sqlSession = local.get();
        if (sqlSession == null) {
            sqlSession = sqlSessionFactory.openSession();//is not exit, create a new one
            local.set(sqlSession);
        }
        return sqlSession;
    }

    /**
     * release resource and remove the local sqlSession
     * @param sqlSession
     */
    public static void closeSqlSession(SqlSession sqlSession) {
        if (sqlSession != null) {
            local.remove();
            sqlSession.close();
        }
    }
}
