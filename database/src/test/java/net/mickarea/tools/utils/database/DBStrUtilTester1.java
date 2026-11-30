/******************************************************************************************************

This file "DBStrUtilTester1.java" is part of project "pdc-common-database" , which is belong to Michael Pang (It's Me).
In my license, all codes can be shared free of charge. 
However, if it is used for commercial purposes, I need to be notified.
Here is my email "pangdongcan@live.com"

Copyright (c) 2022 - 2026 Michael Pang.

*******************************************************************************************************/
package net.mickarea.tools.utils.database;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import net.mickarea.tools.beans.tables.Student;
import net.mickarea.tools.beans.tables.TestEntity1;
import net.mickarea.tools.beans.tables.TestEntity2;
import net.mickarea.tools.beans.tables.TestEntity3;
import net.mickarea.tools.beans.views.VStudent;
import net.mickarea.tools.beans.virtualentities.VOStudent;

/**
 * 这是 net.mickarea.tools.utils.database.DBStrUtil 类的单元测试。
 * @author Michael Pang (Dongcan Pang)
 * @since 2026年11月26日
 */
public class DBStrUtilTester1 {
	
	/**
	 * 这里测试的是 genNameFromTableOrView(String tabOrViewName)
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void test1GenNameFromTableOrView() throws Exception {
		
		// 异常参数测试
		assertEquals("", DBStrUtil.genNameFromTableOrView(null));
		assertEquals("", DBStrUtil.genNameFromTableOrView(""));
		assertEquals("", DBStrUtil.genNameFromTableOrView(" "));
		assertEquals("", DBStrUtil.genNameFromTableOrView("     "));
		assertEquals("", DBStrUtil.genNameFromTableOrView("null"));
		assertEquals("", DBStrUtil.genNameFromTableOrView(" _ _ _ ")); // 下划线，是要去掉的
		// 
		assertEquals("", DBStrUtil.genNameFromTableOrView("2k.aaaa")); // 带点号，则不处理，返回空字符串。
		assertEquals("", DBStrUtil.genNameFromTableOrView("2k.a.b.c.aaaa"));
		assertEquals("", DBStrUtil.genNameFromTableOrView("2k.")); 
		assertEquals("", DBStrUtil.genNameFromTableOrView("2k.  "));
		
		// 正常参数测试
		assertEquals("Aaa", DBStrUtil.genNameFromTableOrView(" a a a "));
		assertEquals("Abc", DBStrUtil.genNameFromTableOrView("abc"));
		assertEquals("AbcDefGhi", DBStrUtil.genNameFromTableOrView("abc_def_ghi"));
		assertEquals("VStudentInfo", DBStrUtil.genNameFromTableOrView("v_student_info"));
		assertEquals("VStudentInfo", DBStrUtil.genNameFromTableOrView("  v_ student_ info "));
		assertEquals("V$dbaUsers", DBStrUtil.genNameFromTableOrView("v$dba_users"));
		
	}
	
	/**
	 * 这里测试的是 genNameFromTableOrView(String tabOrViewName, String pkgName)
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void test2GenNameFromTableOrView() throws Exception {
		
		// 异常参数测试 tabOrViewName 如果表名构造不了，则包名不应该拼接上去
		assertEquals("", DBStrUtil.genNameFromTableOrView(null, "net.mickarea"));
		assertEquals("", DBStrUtil.genNameFromTableOrView("", "net.mickarea"));
		assertEquals("", DBStrUtil.genNameFromTableOrView(" ", "net.mickarea"));
		assertEquals("", DBStrUtil.genNameFromTableOrView("    ", "net.mickarea"));
		assertEquals("", DBStrUtil.genNameFromTableOrView("null", "net.mickarea"));
		assertEquals("", DBStrUtil.genNameFromTableOrView(" a a a ", "net.mickarea"));
		assertEquals("", DBStrUtil.genNameFromTableOrView(" _ _ _ ", "net.mickarea"));
		assertEquals("", DBStrUtil.genNameFromTableOrView("2k.aaaa", "net.mickarea")); // 带点号的表名，直接返回空
		assertEquals("", DBStrUtil.genNameFromTableOrView("2k.a.b.c.aaaa", "net.mickarea"));
		assertEquals("", DBStrUtil.genNameFromTableOrView("2k.", "net.mickarea"));
		assertEquals("", DBStrUtil.genNameFromTableOrView("2k.  ", "net.mickarea"));
		
		// 异常参数测试 pkgName 如果包名构造出来为空，则表名继续处理。
		assertEquals("", DBStrUtil.genNameFromTableOrView("aaa", null));
		assertEquals("", DBStrUtil.genNameFromTableOrView("aaa", ""));
		assertEquals("", DBStrUtil.genNameFromTableOrView("aaa", " "));
		assertEquals("", DBStrUtil.genNameFromTableOrView("aaa", "     "));
		assertEquals("", DBStrUtil.genNameFromTableOrView("aaa", "null"));
		assertEquals("", DBStrUtil.genNameFromTableOrView("aaa", ".mick    area."));
		assertEquals("", DBStrUtil.genNameFromTableOrView("aaa", "...net...mickarea...tools..."));
		
		// 异常参数测试 这些包中的类，不是存在的实体类（这里是能通过校验的包名和表名，但是没有对应的实体类。）
		assertEquals("", DBStrUtil.genNameFromTableOrView("student", "net.MickArea.test"));
		assertEquals("", DBStrUtil.genNameFromTableOrView("v_student", "net.MickArea.test"));
		assertEquals("", DBStrUtil.genNameFromTableOrView("v_student_infos", "net.MickArea.test"));
		assertEquals("", DBStrUtil.genNameFromTableOrView("v$dba_users", "net.MickArea.test"));
		assertEquals("", 
			DBStrUtil.genNameFromTableOrView("v_o_student", "net.mickarea.tools.beans.virtualentities")); // 这是 VO，不是实体类
		
		// 正常参数测试
		assertEquals("net.mickarea.tools.beans.tables.Student",
			DBStrUtil.genNameFromTableOrView("student", "net.mickarea.tools.beans.tables"));
		assertEquals("net.mickarea.tools.beans.views.VStudent", 
			DBStrUtil.genNameFromTableOrView("v_student", "net.mickarea.tools.beans.views"));
		// 这里搜索的是一个 表名 和 类名不完全一致的类。
		// 主要是看实现代码，到底有没有实现类的搜索 和 表名匹配
		assertEquals("net.mickarea.tools.beans.tables.TestEntity1", 
			DBStrUtil.genNameFromTableOrView(" my_test_entity ", "  ... ..net... ...mickarea........tools......beans......tables.....  "));
	}
	
	/**
	 * 这里测试的是 genNameFromColumn(String columnName)
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void test3GenNameFromColumn() throws Exception {
		
		// 异常参数测试 
		assertEquals("", DBStrUtil.genNameFromColumn(null));
		assertEquals("", DBStrUtil.genNameFromColumn(""));
		assertEquals("", DBStrUtil.genNameFromColumn(" "));
		assertEquals("", DBStrUtil.genNameFromColumn("     "));
		assertEquals("", DBStrUtil.genNameFromColumn("null"));
		assertEquals("", DBStrUtil.genNameFromColumn("2k.name")); // 如果带有点号，则返回空字符串
		
		// 正常参数测试
		assertEquals("aaaa", DBStrUtil.genNameFromColumn(" a a a a "));
		assertEquals("aAAA", DBStrUtil.genNameFromColumn(" a _ a _ a _ a _ ")); // 下划线是标准的分隔符
		assertEquals("stuNo", DBStrUtil.genNameFromColumn(" s t u _ n o "));
		
	}
	
	/**
	 * 这里测试的是 genNameFromColumn(String columnName, Class<?> clsName)
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void test4GenNameFromColumn() throws Exception {
		
		// 异常参数测试 String columnName 。如果列名异常，则不需要后续处理，直接返回 空字符
		assertEquals("", DBStrUtil.genNameFromColumn(null, Student.class));
		assertEquals("", DBStrUtil.genNameFromColumn("", Student.class));
		assertEquals("", DBStrUtil.genNameFromColumn(" ", Student.class));
		assertEquals("", DBStrUtil.genNameFromColumn("     ", Student.class));
		assertEquals("", DBStrUtil.genNameFromColumn("null", Student.class));
		assertEquals("", DBStrUtil.genNameFromColumn("2k.name", Student.class));
		
		// 异常参数测试 Class<?> clsName
		assertEquals("", DBStrUtil.genNameFromColumn("stu_no", null));
		assertEquals("", DBStrUtil.genNameFromColumn("stu_no", String.class));
		assertEquals("", DBStrUtil.genNameFromColumn("stu_no", this.getClass()));
		
		// 正常参数测试
		assertEquals("stuNo", DBStrUtil.genNameFromColumn(" s t u _ n o ", Student.class));
		assertEquals("createTime", DBStrUtil.genNameFromColumn(" c r e a t e _ t i m e ", Student.class));
		assertEquals("stuNo", DBStrUtil.genNameFromColumn(" s t u _ n o ", VStudent.class));
		assertEquals("createTime", DBStrUtil.genNameFromColumn(" c r e a t e _ t i m e ", VStudent.class));
		assertEquals("stuNo", DBStrUtil.genNameFromColumn(" s t u _ n o ", VOStudent.class));
		assertEquals("country", DBStrUtil.genNameFromColumn(" c o u n t  r y  ", VOStudent.class));
		assertEquals("address", DBStrUtil.genNameFromColumn("address", TestEntity1.class));
		// 测试一个 带 @MyColumnIngnore 的字段
		assertEquals("", DBStrUtil.genNameFromColumn("tel", TestEntity1.class)); // 这是 ignore 属性，不会进行匹配
	}
	
	/**
	 * 这里测试的是 genGetterNameFromColumn(String columnName)
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void test5GenGetterNameFromColumn() throws Exception {
		
		// 异常参数测试 String columnName
		assertEquals("", DBStrUtil.genGetterNameFromColumn(null));
		assertEquals("", DBStrUtil.genGetterNameFromColumn(""));
		assertEquals("", DBStrUtil.genGetterNameFromColumn(" "));
		assertEquals("", DBStrUtil.genGetterNameFromColumn("     "));
		assertEquals("", DBStrUtil.genGetterNameFromColumn("null"));
		assertEquals("", DBStrUtil.genGetterNameFromColumn("2k.name")); // 有点号，不处理
		
		// 正常参数测试
		assertEquals("getTest1aaa", DBStrUtil.genGetterNameFromColumn(" t e s t 1 a a a "));
		assertEquals("getTest2a", DBStrUtil.genGetterNameFromColumn(" t e s t _  2 a "));
		assertEquals("getAge", DBStrUtil.genGetterNameFromColumn(" a g e "));
		assertEquals("getCreateTime", DBStrUtil.genGetterNameFromColumn(" c r e a t e _ t i m  e "));
		
	}
	
	/**
	 * 这里测试的是 genGetterNameFromColumn(String columnName, Class<?> clsName)
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void test6GenGetterNameFromColumn() throws Exception {
		
		// 异常参数测试 String columnName
		assertEquals("", DBStrUtil.genGetterNameFromColumn(null, Student.class));
		assertEquals("", DBStrUtil.genGetterNameFromColumn("", Student.class));
		assertEquals("", DBStrUtil.genGetterNameFromColumn(" ", Student.class));
		assertEquals("", DBStrUtil.genGetterNameFromColumn("     ", Student.class));
		assertEquals("", DBStrUtil.genGetterNameFromColumn("null", Student.class));
		assertEquals("", DBStrUtil.genGetterNameFromColumn("2k.name", Student.class)); // 带点号，不处理
		
		// 异常参数测试 Class<?> clsName
		assertEquals("", DBStrUtil.genGetterNameFromColumn("stu_no", null));
		assertEquals("", DBStrUtil.genGetterNameFromColumn("stu_no", this.getClass()));
		assertEquals("", DBStrUtil.genGetterNameFromColumn("stu_no", String.class));
		
		// 正常参数测试
		assertEquals("getStuNo", DBStrUtil.genGetterNameFromColumn(" s t u _ n o ", Student.class));
		assertEquals("getCreateTime", DBStrUtil.genGetterNameFromColumn(" c r e a t e _ t i m e ", Student.class));
		assertEquals("getStuNo", DBStrUtil.genGetterNameFromColumn(" s t u _ n o ", VStudent.class));
		assertEquals("getCreateTime", DBStrUtil.genGetterNameFromColumn(" c r e a t e _ t i m e ", VStudent.class));
		assertEquals("getStuNo", DBStrUtil.genGetterNameFromColumn(" s t u _ n o ", VOStudent.class));
		assertEquals("getCountry", DBStrUtil.genGetterNameFromColumn(" c o u n t  r y  ", VOStudent.class));
		assertEquals("getAddress", DBStrUtil.genGetterNameFromColumn("address", TestEntity1.class));
		// 测试一个 带 @MyColumnIngnore 的字段
		assertEquals("", DBStrUtil.genGetterNameFromColumn("tel", TestEntity1.class)); // 这是 ignore 属性，不会进行匹配
		
	}
	
	/**
	 * 这里测试的是 genSetterNameFromColumn(String columnName)
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void test7GenSetterNameFromColumn() throws Exception {
		
		// 异常参数测试 
		assertEquals("", DBStrUtil.genSetterNameFromColumn(null));
		assertEquals("", DBStrUtil.genSetterNameFromColumn(""));
		assertEquals("", DBStrUtil.genSetterNameFromColumn(" "));
		assertEquals("", DBStrUtil.genSetterNameFromColumn("     "));
		assertEquals("", DBStrUtil.genSetterNameFromColumn("null"));
		assertEquals("", DBStrUtil.genSetterNameFromColumn("2k.name")); // 有点号，不处理
		
		// 正常参数测试
		assertEquals("setTest1aaa", DBStrUtil.genSetterNameFromColumn(" t e s t 1 a a a "));
		assertEquals("setTest2a", DBStrUtil.genSetterNameFromColumn(" t e s t _  2 a "));
		assertEquals("setAge", DBStrUtil.genSetterNameFromColumn(" a g e "));
		assertEquals("setCreateTime", DBStrUtil.genSetterNameFromColumn(" c r e a t e _ t i m  e "));
		
	}
	
	/**
	 * 这里测试的是 genSetterNameFromColumn(String columnName, Class<?> clsName)
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void test8GenSetterNameFromColumn() throws Exception {
		
		// 异常参数测试 String columnName
		assertEquals("", DBStrUtil.genSetterNameFromColumn(null, Student.class));
		assertEquals("", DBStrUtil.genSetterNameFromColumn("", Student.class));
		assertEquals("", DBStrUtil.genSetterNameFromColumn(" ", Student.class));
		assertEquals("", DBStrUtil.genSetterNameFromColumn("     ", Student.class));
		assertEquals("", DBStrUtil.genSetterNameFromColumn("null", Student.class));
		assertEquals("", DBStrUtil.genSetterNameFromColumn("2k.name", Student.class)); // 带点号，不处理
		
		// 异常参数测试 Class<?> clsName
		assertEquals("", DBStrUtil.genSetterNameFromColumn("stu_no", null));
		assertEquals("", DBStrUtil.genSetterNameFromColumn("stu_no", this.getClass()));
		assertEquals("", DBStrUtil.genSetterNameFromColumn("stu_no", String.class));
		
		// 正常参数测试
		assertEquals("setStuNo", DBStrUtil.genSetterNameFromColumn(" s t u _ n o ", Student.class));
		assertEquals("setCreateTime", DBStrUtil.genSetterNameFromColumn(" c r e a t e _ t i m e ", Student.class));
		assertEquals("setStuNo", DBStrUtil.genSetterNameFromColumn(" s t u _ n o ", VStudent.class));
		assertEquals("setCreateTime", DBStrUtil.genSetterNameFromColumn(" c r e a t e _ t i m e ", VStudent.class));
		assertEquals("setStuNo", DBStrUtil.genSetterNameFromColumn(" s t u _ n o ", VOStudent.class));
		assertEquals("setCountry", DBStrUtil.genSetterNameFromColumn(" c o u n t  r y  ", VOStudent.class));
		assertEquals("setAddress", DBStrUtil.genSetterNameFromColumn("address", TestEntity1.class));
		// 测试一个 带 @MyColumnIngnore 的字段
		assertEquals("", DBStrUtil.genSetterNameFromColumn("tel", TestEntity1.class)); // 这是 ignore 属性，不会进行匹配
		
	}
	
	/**
	 * 这里测试的是 parseClassNameToTableOrViewName(Class<?> cls)
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void test9ParseClassNameToTableOrViewName() throws Exception {
		
		// 异常参数测试
		assertEquals("", DBStrUtil.parseClassNameToTableOrViewName((Class<?>)null));
		assertEquals("", DBStrUtil.parseClassNameToTableOrViewName(this.getClass()));
		assertEquals("", DBStrUtil.parseClassNameToTableOrViewName(String.class));
		assertEquals("", DBStrUtil.parseClassNameToTableOrViewName(VOStudent.class)); // 虚拟实体，是没有表或视图名的
		
		// 正常参数测试（内部可能大写，比对时先转小写）
		assertEquals("student", DBStrUtil.parseClassNameToTableOrViewName(Student.class).toLowerCase());
		assertEquals("v_student", DBStrUtil.parseClassNameToTableOrViewName(VStudent.class).toLowerCase());
		assertEquals("my_test_entity", DBStrUtil.parseClassNameToTableOrViewName(TestEntity1.class).toLowerCase());
		
	}
	
	/**
	 * 这里测试的是 parseClassNameToTableOrViewName(String clsName)
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void test10ParseClassNameToTableOrViewName() throws Exception {
		
		// 异常参数
		assertEquals("", DBStrUtil.parseClassNameToTableOrViewName((String)null));
		assertEquals("", DBStrUtil.parseClassNameToTableOrViewName(""));
		assertEquals("", DBStrUtil.parseClassNameToTableOrViewName(" "));
		assertEquals("", DBStrUtil.parseClassNameToTableOrViewName("    "));
		assertEquals("", DBStrUtil.parseClassNameToTableOrViewName("null"));
		assertEquals("", DBStrUtil.parseClassNameToTableOrViewName("aaaa.aaaa.aaaa"));
		assertEquals("", DBStrUtil.parseClassNameToTableOrViewName("java.lang.String"));
		
		// 正确参数
		assertEquals("student", 
			DBStrUtil.parseClassNameToTableOrViewName("net.mickarea.tools.beans.tables.Student").toLowerCase());
		assertEquals("v_student", 
			DBStrUtil.parseClassNameToTableOrViewName("net.mickarea.tools.beans.views.VStudent").toLowerCase());
		assertEquals("my_test_entity", 
			DBStrUtil.parseClassNameToTableOrViewName("net.mickarea.tools.beans.tables.TestEntity1").toLowerCase());
	}
	
	/**
	 * 这里测试的是 parsePropertyNameToColumnName(Class<?> cls, String propertyName)
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void test11ParsePropertyNameToColumnName() throws Exception {
		
		// 异常参数 Class<?> cls
		assertEquals("", DBStrUtil.parsePropertyNameToColumnName((Class<?>)null, "stuNo")); // 不是 实体类 也不是 虚拟实体类
		assertEquals("", DBStrUtil.parsePropertyNameToColumnName(this.getClass(), "stuNo"));
		assertEquals("", DBStrUtil.parsePropertyNameToColumnName(String.class, "stuNo"));
		
		// 异常参数 String propertyName
		assertEquals("", DBStrUtil.parsePropertyNameToColumnName(Student.class, null));
		assertEquals("", DBStrUtil.parsePropertyNameToColumnName(Student.class, ""));
		assertEquals("", DBStrUtil.parsePropertyNameToColumnName(Student.class, " "));
		assertEquals("", DBStrUtil.parsePropertyNameToColumnName(Student.class, "    "));
		assertEquals("", DBStrUtil.parsePropertyNameToColumnName(Student.class, "null"));
		assertEquals("", DBStrUtil.parsePropertyNameToColumnName(Student.class, "aaaa")); // 实体类中，不存在的属性
		
		// 正确参数(建议比对时转小写，因为库表信息，可能为大写)
		assertEquals("stu_no", DBStrUtil.parsePropertyNameToColumnName(Student.class, " s t u N o ").toLowerCase());
		assertEquals("address", DBStrUtil.parsePropertyNameToColumnName(VStudent.class, " a d d r e s s ").toLowerCase());
		assertEquals("country", DBStrUtil.parsePropertyNameToColumnName(VOStudent.class, " c o u n t r y ").toLowerCase()); // 虚拟实体，也是可以查找的
		assertEquals("enroll_date", DBStrUtil.parsePropertyNameToColumnName(TestEntity1.class, " e n r o l l D a t e ").toLowerCase());
		assertEquals("", DBStrUtil.parsePropertyNameToColumnName(TestEntity1.class, "tel")); // tel 是 ignore 的，不应该找出来。
	}
	
	/**
	 * 这里测试的是 parsePropertyNameToColumnName(String clsName, String propertyName)
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void test12ParsePropertyNameToColumnName() throws Exception {
		
		// 异常参数 String clsName
		assertEquals("", DBStrUtil.parsePropertyNameToColumnName((String)null, "stuNo"));
		assertEquals("", DBStrUtil.parsePropertyNameToColumnName("", "stuNo"));
		assertEquals("", DBStrUtil.parsePropertyNameToColumnName(" ", "stuNo"));
		assertEquals("", DBStrUtil.parsePropertyNameToColumnName("     ", "stuNo"));
		assertEquals("", DBStrUtil.parsePropertyNameToColumnName("null", "stuNo"));
		assertEquals("", DBStrUtil.parsePropertyNameToColumnName("aaa.aaa.aaa", "stuNo"));
		assertEquals("", DBStrUtil.parsePropertyNameToColumnName("java.lang.String", "stuNo"));
		
		// 异常参数 String propertyName
		assertEquals("", DBStrUtil.parsePropertyNameToColumnName("net.mickarea.tools.beans.tables.Student", null));
		assertEquals("", DBStrUtil.parsePropertyNameToColumnName("net.mickarea.tools.beans.tables.Student", ""));
		assertEquals("", DBStrUtil.parsePropertyNameToColumnName("net.mickarea.tools.beans.tables.Student", " "));
		assertEquals("", DBStrUtil.parsePropertyNameToColumnName("net.mickarea.tools.beans.tables.Student", "     "));
		assertEquals("", DBStrUtil.parsePropertyNameToColumnName("net.mickarea.tools.beans.tables.Student", "null"));
		assertEquals("", DBStrUtil.parsePropertyNameToColumnName("net.mickarea.tools.beans.tables.Student", "aaaa")); // 实体类中，不存在的属性
		
		// 正确参数(建议比对时转小写，因为库表信息，可能为大写)
		assertEquals("stu_no", DBStrUtil.parsePropertyNameToColumnName("net.mickarea.tools.beans.tables.Student", " s t u N o ").toLowerCase());
		assertEquals("address", DBStrUtil.parsePropertyNameToColumnName("net.mickarea.tools.beans.views.VStudent", " a d d r e s s ").toLowerCase());
		assertEquals("country", DBStrUtil.parsePropertyNameToColumnName("net.mickarea.tools.beans.virtualentities.VOStudent", " c o u n t r y ").toLowerCase()); // 虚拟实体，也是可以查找的
		assertEquals("enroll_date", DBStrUtil.parsePropertyNameToColumnName("net.mickarea.tools.beans.tables.TestEntity1", " e n r o l l D a t e ").toLowerCase());
		assertEquals("", DBStrUtil.parsePropertyNameToColumnName("net.mickarea.tools.beans.tables.TestEntity1", "tel")); // tel 是 ignore 的，不应该找出来。
		
	}
	
	/**
	 * 这里测试的是 parseGetterNameToColumnName(Class<?> cls, String getterName)
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void test13ParseGetterNameToColumnName() throws Exception {
		
		// 异常参数 Class<?> cls
		assertEquals("", DBStrUtil.parseGetterNameToColumnName((Class<?>)null, "getStuNo")); // 不是 实体类 也不是 虚拟实体类
		assertEquals("", DBStrUtil.parseGetterNameToColumnName(this.getClass(), "getStuNo"));
		assertEquals("", DBStrUtil.parseGetterNameToColumnName(String.class, "getStuNo"));
		
		// 异常参数 String getterName
		assertEquals("", DBStrUtil.parseGetterNameToColumnName(Student.class, null));
		assertEquals("", DBStrUtil.parseGetterNameToColumnName(Student.class, ""));
		assertEquals("", DBStrUtil.parseGetterNameToColumnName(Student.class, " "));
		assertEquals("", DBStrUtil.parseGetterNameToColumnName(Student.class, "    "));
		assertEquals("", DBStrUtil.parseGetterNameToColumnName(Student.class, "null"));
		assertEquals("", DBStrUtil.parseGetterNameToColumnName(Student.class, "getStuNo111")); // 实体类中，不存在的属性
		
		// 正确参数(建议比对时转小写，因为库表信息，可能为大写)
		assertEquals("stu_no", DBStrUtil.parseGetterNameToColumnName(Student.class, " g e t S t u N o ").toLowerCase());
		assertEquals("address", DBStrUtil.parseGetterNameToColumnName(VStudent.class, " g e t A d d r e s s ").toLowerCase());
		assertEquals("country", DBStrUtil.parseGetterNameToColumnName(VOStudent.class, " g e t C o u n t r y ").toLowerCase()); // 虚拟实体，也是可以查找的
		assertEquals("enroll_date", DBStrUtil.parseGetterNameToColumnName(TestEntity1.class, " g e t E n r o l l D a t e ").toLowerCase());
		assertEquals("", DBStrUtil.parseGetterNameToColumnName(TestEntity1.class, "getTel")); // tel 是 ignore 的，不应该找出来。
		
	}
	
	/**
	 * 这里测试的是 parseGetterNameToColumnName(String clsName, String getterName)
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void test14ParseGetterNameToColumnName() throws Exception {
		
		// 异常参数 String clsName
		assertEquals("", DBStrUtil.parseGetterNameToColumnName((String)null, "getStuNo"));
		assertEquals("", DBStrUtil.parseGetterNameToColumnName("", "getStuNo"));
		assertEquals("", DBStrUtil.parseGetterNameToColumnName(" ", "getStuNo"));
		assertEquals("", DBStrUtil.parseGetterNameToColumnName("     ", "getStuNo"));
		assertEquals("", DBStrUtil.parseGetterNameToColumnName("null", "getStuNo"));
		assertEquals("", DBStrUtil.parseGetterNameToColumnName("aaa.aaa.aaa", "getStuNo"));
		assertEquals("", DBStrUtil.parseGetterNameToColumnName("java.lang.String", "getStuNo"));
		
		// 异常参数 String getterName
		assertEquals("", DBStrUtil.parseGetterNameToColumnName("net.mickarea.tools.beans.tables.Student", null));
		assertEquals("", DBStrUtil.parseGetterNameToColumnName("net.mickarea.tools.beans.tables.Student", ""));
		assertEquals("", DBStrUtil.parseGetterNameToColumnName("net.mickarea.tools.beans.tables.Student", " "));
		assertEquals("", DBStrUtil.parseGetterNameToColumnName("net.mickarea.tools.beans.tables.Student", "     "));
		assertEquals("", DBStrUtil.parseGetterNameToColumnName("net.mickarea.tools.beans.tables.Student", "null"));
		assertEquals("", DBStrUtil.parseGetterNameToColumnName("net.mickarea.tools.beans.tables.Student", "getStuNo111")); // 实体类中，不存在的属性
		
		// 正确参数(建议比对时转小写，因为库表信息，可能为大写)
		assertEquals("stu_no", DBStrUtil.parseGetterNameToColumnName("net.mickarea.tools.beans.tables.Student", " g e t S t u N o ").toLowerCase());
		assertEquals("address", DBStrUtil.parseGetterNameToColumnName("net.mickarea.tools.beans.views.VStudent", " g e t A d d r e s s ").toLowerCase());
		assertEquals("country", DBStrUtil.parseGetterNameToColumnName("net.mickarea.tools.beans.virtualentities.VOStudent", " g e t C o u n t r y ").toLowerCase()); // 虚拟实体，也是可以查找的
		assertEquals("enroll_date", DBStrUtil.parseGetterNameToColumnName("net.mickarea.tools.beans.tables.TestEntity1", " g e t E n r o l l D a t e ").toLowerCase());
		assertEquals("", DBStrUtil.parseGetterNameToColumnName("net.mickarea.tools.beans.tables.TestEntity1", "getTel")); // tel 是 ignore 的，不应该找出来。
		
	}
	
	/**
	 * 这里测试的是 parseSetterNameToColumnName(Class<?> cls, String setterName)
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void test15ParseSetterNameToColumnName() throws Exception {
		
		// 异常参数 Class<?> cls
		assertEquals("", DBStrUtil.parseSetterNameToColumnName((Class<?>)null, "setStuNo")); // 不是 实体类 也不是 虚拟实体类
		assertEquals("", DBStrUtil.parseSetterNameToColumnName(this.getClass(), "setStuNo"));
		assertEquals("", DBStrUtil.parseSetterNameToColumnName(String.class, "setStuNo"));
		
		// 异常参数 String setterName
		assertEquals("", DBStrUtil.parseSetterNameToColumnName(Student.class, null));
		assertEquals("", DBStrUtil.parseSetterNameToColumnName(Student.class, ""));
		assertEquals("", DBStrUtil.parseSetterNameToColumnName(Student.class, " "));
		assertEquals("", DBStrUtil.parseSetterNameToColumnName(Student.class, "    "));
		assertEquals("", DBStrUtil.parseSetterNameToColumnName(Student.class, "null"));
		assertEquals("", DBStrUtil.parseSetterNameToColumnName(Student.class, "setStuNo111")); // 实体类中，不存在的属性
		
		// 正确参数(建议比对时转小写，因为库表信息，可能为大写)
		assertEquals("stu_no", DBStrUtil.parseSetterNameToColumnName(Student.class, " s e t S t u N o ").toLowerCase());
		assertEquals("address", DBStrUtil.parseSetterNameToColumnName(VStudent.class, " s e t A d d r e s s ").toLowerCase());
		assertEquals("country", DBStrUtil.parseSetterNameToColumnName(VOStudent.class, " s e t C o u n t r y ").toLowerCase()); // 虚拟实体，也是可以查找的
		assertEquals("enroll_date", DBStrUtil.parseSetterNameToColumnName(TestEntity1.class, " s e t E n r o l l D a t e ").toLowerCase());
		assertEquals("", DBStrUtil.parseSetterNameToColumnName(TestEntity1.class, "setTel")); // tel 是 ignore 的，不应该找出来。
		
	}
	
	/**
	 * 这里测试的是 parseSetterNameToColumnName(String clsName, String setterName)
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void test16ParseSetterNameToColumnName() throws Exception {
		
		// 异常参数 String clsName
		assertEquals("", DBStrUtil.parseSetterNameToColumnName((String)null, "setStuNo"));
		assertEquals("", DBStrUtil.parseSetterNameToColumnName("", "setStuNo"));
		assertEquals("", DBStrUtil.parseSetterNameToColumnName(" ", "setStuNo"));
		assertEquals("", DBStrUtil.parseSetterNameToColumnName("     ", "setStuNo"));
		assertEquals("", DBStrUtil.parseSetterNameToColumnName("null", "setStuNo"));
		assertEquals("", DBStrUtil.parseSetterNameToColumnName("aaa.aaa.aa", "setStuNo"));
		assertEquals("", DBStrUtil.parseSetterNameToColumnName("java.lang.String", "setStuNo"));
		
		// 异常参数 String setterName
		assertEquals("", DBStrUtil.parseSetterNameToColumnName("net.mickarea.tools.beans.tables.Student", null));
		assertEquals("", DBStrUtil.parseSetterNameToColumnName("net.mickarea.tools.beans.tables.Student", ""));
		assertEquals("", DBStrUtil.parseSetterNameToColumnName("net.mickarea.tools.beans.tables.Student", " "));
		assertEquals("", DBStrUtil.parseSetterNameToColumnName("net.mickarea.tools.beans.tables.Student", "     "));
		assertEquals("", DBStrUtil.parseSetterNameToColumnName("net.mickarea.tools.beans.tables.Student", "null"));
		assertEquals("", DBStrUtil.parseSetterNameToColumnName("net.mickarea.tools.beans.tables.Student", "setStuNo111")); // 实体类中，不存在的属性
		
		// 正确参数(建议比对时转小写，因为库表信息，可能为大写)
		assertEquals("stu_no", DBStrUtil.parseSetterNameToColumnName("net.mickarea.tools.beans.tables.Student", " s e t S t u N o ").toLowerCase());
		assertEquals("address", DBStrUtil.parseSetterNameToColumnName("net.mickarea.tools.beans.views.VStudent", " s e t A d d r e s s ").toLowerCase());
		assertEquals("country", DBStrUtil.parseSetterNameToColumnName("net.mickarea.tools.beans.virtualentities.VOStudent", " s e t C o u n t r y ").toLowerCase()); // 虚拟实体，也是可以查找的
		assertEquals("enroll_date", DBStrUtil.parseSetterNameToColumnName("net.mickarea.tools.beans.tables.TestEntity1", " s e t E n r o l l D a t e ").toLowerCase());
		assertEquals("", DBStrUtil.parseSetterNameToColumnName("net.mickarea.tools.beans.tables.TestEntity1", "setTel")); // tel 是 ignore 的，不应该找出来。
		
	}
	
	/**
	 * 这里测试的是 getFirstColumnFromBeanClass(Class<?> cls)
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void test17GetFirstColumnFromBeanClass() throws Exception {
		
		// 异常参数
		assertEquals("exec_error", DBStrUtil.getFirstColumnFromBeanClass(null));
		assertEquals("exec_error", DBStrUtil.getFirstColumnFromBeanClass(this.getClass()));
		assertEquals("exec_error", DBStrUtil.getFirstColumnFromBeanClass(String.class));
		
		// 正常参数
		assertEquals("stu_no", DBStrUtil.getFirstColumnFromBeanClass(Student.class));
		assertEquals("stu_no", DBStrUtil.getFirstColumnFromBeanClass(VStudent.class));
		assertEquals("stu_no", DBStrUtil.getFirstColumnFromBeanClass(VOStudent.class));
		assertEquals("stu_no", DBStrUtil.getFirstColumnFromBeanClass(TestEntity1.class));
		
		// 没有属性，或者没有合适的 @MyColumn 注解
		assertEquals("exec_error", DBStrUtil.getFirstColumnFromBeanClass(TestEntity2.class));
		assertEquals("exec_error", DBStrUtil.getFirstColumnFromBeanClass(TestEntity3.class));
	}
	
}
