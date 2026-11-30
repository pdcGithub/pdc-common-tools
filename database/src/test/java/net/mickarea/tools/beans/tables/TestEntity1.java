/******************************************************************************************************

The file is generated automatically.
This Class File "Student.java" is part of project <"pdc-common-database"> , which is belong to Michael Pang (It's Me).
In my license, all codes can be shared free of charge. 
However, if it is used for commercial purposes, I need to be notified.
Here is my email "pangdongcan@live.com"

Copyright (c) 2026 Michael Pang.

*******************************************************************************************************/
package net.mickarea.tools.beans.tables;

import java.time.LocalDate;
import java.time.LocalDateTime;

import net.mickarea.tools.annotation.MyColumn;
import net.mickarea.tools.annotation.MyColumnIgnore;
import net.mickarea.tools.annotation.MyIdGroup;
import net.mickarea.tools.annotation.MyTableOrView;
import net.mickarea.tools.utils.StrUtil;

/**
 * 这是 用来测试 实体类 搜索效果的实体类。这并非一个存在的表或者视图的映射
 * @author Michael Pang (Dongcan Pang)
 * @since 2026年11月30日
 */
@MyTableOrView(name="MY_TEST_ENTITY")
public class TestEntity1 {

    @MyIdGroup
    @MyColumn(name="stu_no", displayName="学生编码", extProperty="")
    private String stuNo;

    @MyColumn(name="stu_name", displayName="学生名称", extProperty="")
    private String stuName;

    @MyColumn(name="birth_date", displayName="出生日期", extProperty="")
    private LocalDate birthDate;

    @MyColumn(name="enroll_date", displayName="入学日期", extProperty="")
    private LocalDate enrollDate;

    @MyColumn(name="gender", displayName="性别M男,F女", extProperty="")
    private String gender;

    @MyColumn(name="address", displayName="家庭住址", extProperty="")
    private String address;

    @MyColumnIgnore
    @MyColumn(name="tel", displayName="联系电话", extProperty="")
    private String tel;

    @MyColumn(name="create_user", displayName="创建人", extProperty="")
    private String createUser;

    @MyColumn(name="create_time", displayName="创建时间", extProperty="")
    private LocalDateTime createTime;

    /**
     * 构造函数
     */
    public TestEntity1() {
        // TODO Auto-generated constructor stub
    }
    public TestEntity1(String stuNo, String stuName, LocalDate birthDate, LocalDate enrollDate, String gender, String address, String tel, String createUser, LocalDateTime createTime) {
        this.stuNo=stuNo;
        this.stuName=stuName;
        this.birthDate=birthDate;
        this.enrollDate=enrollDate;
        this.gender=gender;
        this.address=address;
        this.tel=tel;
        this.createUser=createUser;
        this.createTime=createTime;
    }

    // getter and setter
    public String getStuNo() {
        return stuNo;
    }
    public void setStuNo(String stuNo) {
        this.stuNo=stuNo;
    }
    public String getStuName() {
        return stuName;
    }
    public void setStuName(String stuName) {
        this.stuName=stuName;
    }
    public LocalDate getBirthDate() {
        return birthDate;
    }
    public void setBirthDate(LocalDate birthDate) {
        this.birthDate=birthDate;
    }
    public LocalDate getEnrollDate() {
        return enrollDate;
    }
    public void setEnrollDate(LocalDate enrollDate) {
        this.enrollDate=enrollDate;
    }
    public String getGender() {
        return gender;
    }
    public void setGender(String gender) {
        this.gender=gender;
    }
    public String getAddress() {
        return address;
    }
    public void setAddress(String address) {
        this.address=address;
    }
    public String getTel() {
        return tel;
    }
    public void setTel(String tel) {
        this.tel=tel;
    }
    public String getCreateUser() {
        return createUser;
    }
    public void setCreateUser(String createUser) {
        this.createUser=createUser;
    }
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime=createTime;
    }

    @Override
    public String toString() {
        return StrUtil.getJavaBeanFieldsInfo(this);
    }
}
