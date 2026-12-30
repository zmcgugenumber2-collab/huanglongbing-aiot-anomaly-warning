package com.breeze.app.pojo;

import java.util.Date;

public class User {
    private Integer id;

    private String phone;

    private String email;

    private String name;

    private String userimg;

    private Date signtime;

    private String password;

    public User(Integer id, String phone, String email, String name, String userimg, Date signtime, String password) {
        this.id = id;
        this.phone = phone;
        this.email = email;
        this.name = name;
        this.userimg = userimg;
        this.signtime = signtime;
        this.password = password;
    }

    @Override
    public String toString() {
        return "{" +
                "id:" + id +
                ",phone:" + phone +
                ",email:" + email  +
                ",name:" + name  +
                ",userImg:" + userimg +
                ",signTime:" + signtime +
                ",password:" + password  +
                '}';
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone == null ? null : phone.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email == null ? null : email.trim();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name == null ? null : name.trim();
    }

    public String getUserimg() {
        return userimg;
    }

    public void setUserimg(String userimg) {
        this.userimg = userimg == null ? null : userimg.trim();
    }

    public Date getSigntime() {
        return signtime;
    }

    public void setSigntime(Date signtime) {
        this.signtime = signtime;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password == null ? null : password.trim();
    }
}