package com.breeze.app.pojo;

import java.util.Date;

public class Record {
    private Integer id;

    private Boolean imgflag;

    private String cloudsrc;

    private Date detecttime;

    private String detectuser;

    private String result;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Boolean getImgflag() {
        return imgflag;
    }

    public void setImgflag(Boolean imgflag) {
        this.imgflag = imgflag;
    }

    public String getCloudsrc() {
        return cloudsrc;
    }

    public void setCloudsrc(String cloudsrc) {
        this.cloudsrc = cloudsrc == null ? null : cloudsrc.trim();
    }

    public Date getDetecttime() {
        return detecttime;
    }

    public void setDetecttime(Date detecttime) {
        this.detecttime = detecttime;
    }

    public String getDetectuser() {
        return detectuser;
    }

    public void setDetectuser(String detectuser) {
        this.detectuser = detectuser == null ? null : detectuser.trim();
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result == null ? null : result.trim();
    }
}