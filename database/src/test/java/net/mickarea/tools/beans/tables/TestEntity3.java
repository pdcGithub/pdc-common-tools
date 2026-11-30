/******************************************************************************************************

The file is generated automatically.
This Class File "Student.java" is part of project <"pdc-common-database"> , which is belong to Michael Pang (It's Me).
In my license, all codes can be shared free of charge. 
However, if it is used for commercial purposes, I need to be notified.
Here is my email "pangdongcan@live.com"

Copyright (c) 2026 Michael Pang.

*******************************************************************************************************/
package net.mickarea.tools.beans.tables;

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
@MyTableOrView(name="MY_TEST_ENTITY_3")
public class TestEntity3 {

	@MyColumnIgnore
    @MyIdGroup
    @MyColumn(name="stu_no", displayName="学生编码", extProperty="")
    private String stuNo;

    /**
     * 构造函数
     */
    public TestEntity3() {
        // TODO Auto-generated constructor stub
    }
    public TestEntity3(String stuNo) {
        this.stuNo=stuNo;
    }

    // getter and setter
    public String getStuNo() {
        return stuNo;
    }
    public void setStuNo(String stuNo) {
        this.stuNo=stuNo;
    }

    @Override
    public String toString() {
        return StrUtil.getJavaBeanFieldsInfo(this);
    }
}
