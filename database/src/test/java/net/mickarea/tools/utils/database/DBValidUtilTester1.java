/******************************************************************************************************

This file "DBValidUtilTester1.java" is part of project "pdc-common-database" , which is belong to Michael Pang (It's Me).
In my license, all codes can be shared free of charge. 
However, if it is used for commercial purposes, I need to be notified.
Here is my email "pangdongcan@live.com"

Copyright (c) 2022 - 2026 Michael Pang.

*******************************************************************************************************/
package net.mickarea.tools.utils.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import net.mickarea.tools.annotation.MyColumn;
import net.mickarea.tools.annotation.MyIdGroup;
import net.mickarea.tools.annotation.MyTableOrView;
import net.mickarea.tools.beans.tables.Student;
import net.mickarea.tools.beans.views.VStudent;
import net.mickarea.tools.beans.virtualentities.VOStudent;
import net.mickarea.tools.models.DatabasePoolManager;
import net.mickarea.tools.models.SimpleDBData;
import net.mickarea.tools.utils.StrUtil;

/**
 * 这是 net.mickarea.tools.utils.database.DBValidUtil 类的 单元测试
 * @author Michael Pang (Dongcan Pang)
 * @since 2026年11月24日
 */
public class DBValidUtilTester1 {
	
	/**
	 * 这里测试的是 validateParams(String preSql, List<?> params, String sqlType) 函数
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void testValidateParams1() throws Exception {
		
		// ======================================== 异常参数的遍历 String preSql
		// 包含 preSql 和 params 数量不匹配测试 
		// 包含 preSql 有  DDL 或者 DML 处理。本应为 insert,update,delete,select
		String re1 = DBValidUtil.validateParams((String)null, Arrays.asList("1"), DBStaticUtil.SQL_TYPE_UPDATE);
		String re2 = DBValidUtil.validateParams("", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_UPDATE);
		String re3 = DBValidUtil.validateParams(" ", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_UPDATE);
		String re4 = DBValidUtil.validateParams("null", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_UPDATE);
		// (create、alter、drop、truncate、comment、grant、revoke) 这些是不允许写的
		String re501 = DBValidUtil.validateParams(" create ? ", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_SELECT);
		String re502 = DBValidUtil.validateParams(" alter ? ", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_SELECT);
		String re503 = DBValidUtil.validateParams(" drop ? ", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_SELECT);
		String re504 = DBValidUtil.validateParams(" truncate ? ", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_SELECT);
		String re505 = DBValidUtil.validateParams(" comment ? ", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_SELECT);
		String re506 = DBValidUtil.validateParams(" grant ? ", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_SELECT);
		String re507 = DBValidUtil.validateParams(" revoke ? ", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_SELECT);
		// (select、update、delete、insert、merge) 这些。比如 select 则不能有 insert,update,delete 等等。
		String re508 = DBValidUtil.validateParams(" insert ? ", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_SELECT);
		String re509 = DBValidUtil.validateParams(" update ? ", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_SELECT);
		String re510 = DBValidUtil.validateParams(" delete ? ", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_SELECT);
		String re511 = DBValidUtil.validateParams(" merge ? ", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_SELECT);
		//
		String re512 = DBValidUtil.validateParams(" select ? ", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_UPDATE);
		String re513 = DBValidUtil.validateParams(" insert ? ", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_UPDATE);
		String re514 = DBValidUtil.validateParams(" delete ? ", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_UPDATE);
		String re515 = DBValidUtil.validateParams(" merge ? ", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_UPDATE);
		//
		String re516 = DBValidUtil.validateParams(" select ? ", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_INSERT);
		String re517 = DBValidUtil.validateParams(" update ? ", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_INSERT);
		String re518 = DBValidUtil.validateParams(" delete ? ", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_INSERT);
		String re519 = DBValidUtil.validateParams(" merge ? ", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_INSERT);
		//
		String re520 = DBValidUtil.validateParams(" select ? ", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_DELETE);
		String re521 = DBValidUtil.validateParams(" update ? ", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_DELETE);
		String re522 = DBValidUtil.validateParams(" insert ? ", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_DELETE);
		String re523 = DBValidUtil.validateParams(" merge ? ", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_DELETE);
		
		// 比对结果
		assertTrue(!StrUtil.isEmptyString(re1) && re1.contains("'preSql' is empty"));
		assertTrue(!StrUtil.isEmptyString(re2) && re2.contains("'preSql' is empty"));
		assertTrue(!StrUtil.isEmptyString(re3) && re3.contains("'preSql' is empty"));
		assertTrue(!StrUtil.isEmptyString(re4) && re4.contains("'preSql' is empty"));
		// 
		assertTrue(!StrUtil.isEmptyString(re501) && re501.contains("DDL operations"));
		assertTrue(!StrUtil.isEmptyString(re502) && re502.contains("DDL operations"));
		assertTrue(!StrUtil.isEmptyString(re503) && re503.contains("DDL operations"));
		assertTrue(!StrUtil.isEmptyString(re504) && re504.contains("DDL operations"));
		assertTrue(!StrUtil.isEmptyString(re505) && re505.contains("DDL operations"));
		assertTrue(!StrUtil.isEmptyString(re506) && re506.contains("DDL operations"));
		assertTrue(!StrUtil.isEmptyString(re507) && re507.contains("DDL operations"));
		assertTrue(!StrUtil.isEmptyString(re508) && re508.contains("DDL operations"));
		assertTrue(!StrUtil.isEmptyString(re509) && re509.contains("DDL operations"));
		assertTrue(!StrUtil.isEmptyString(re510) && re510.contains("DDL operations"));
		assertTrue(!StrUtil.isEmptyString(re511) && re511.contains("DDL operations"));
		assertTrue(!StrUtil.isEmptyString(re512) && re512.contains("DDL operations"));
		assertTrue(!StrUtil.isEmptyString(re513) && re513.contains("DDL operations"));
		assertTrue(!StrUtil.isEmptyString(re514) && re514.contains("DDL operations"));
		assertTrue(!StrUtil.isEmptyString(re515) && re515.contains("DDL operations"));
		assertTrue(!StrUtil.isEmptyString(re516) && re516.contains("DDL operations"));
		assertTrue(!StrUtil.isEmptyString(re517) && re517.contains("DDL operations"));
		assertTrue(!StrUtil.isEmptyString(re518) && re518.contains("DDL operations"));
		assertTrue(!StrUtil.isEmptyString(re519) && re519.contains("DDL operations"));
		assertTrue(!StrUtil.isEmptyString(re520) && re520.contains("DDL operations"));
		assertTrue(!StrUtil.isEmptyString(re521) && re521.contains("DDL operations"));
		assertTrue(!StrUtil.isEmptyString(re522) && re522.contains("DDL operations"));
		assertTrue(!StrUtil.isEmptyString(re523) && re523.contains("DDL operations"));
		
		// ======================================== 异常参数的遍历 List<?> params
		// 包含 insert 时，参数应该为 二维列表的测试
		String re6 = DBValidUtil.validateParams(" ? ", (List<?>)null, DBStaticUtil.SQL_TYPE_UPDATE);
		String re7 = DBValidUtil.validateParams(" ? ", new ArrayList<String>(), DBStaticUtil.SQL_TYPE_UPDATE);
		// 预处理符号数量 和 参数数量不匹配
		String re801 = DBValidUtil.validateParams(" ?, ?", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_UPDATE); 
		// insert 处理时，List 参数中，不是 嵌套列表，是其它值。
		String re802 = DBValidUtil.validateParams(" ?, ?", Arrays.asList("1", "2"), DBStaticUtil.SQL_TYPE_INSERT);
		// insert 处理时，List 参数中，嵌套的列表对象，参数数量不匹配
		String re803 = DBValidUtil.validateParams(" ?, ?", 
			Arrays.asList(Arrays.asList("1", "2"), Arrays.asList("3")), DBStaticUtil.SQL_TYPE_INSERT);
		
		// 比对结果
		assertTrue(re6.contains("the parameter list is empty"));
		assertTrue(re7.contains("the parameter list is empty"));
		assertTrue(re801.contains("does not match the number of placeholders '?'"));
		assertTrue(re802.contains("type like List<List<Object>>"));
		assertTrue(re803.contains("does not match the number of placeholders '?'"));
		
		// ======================================== 异常参数的遍历 String sqlType
		String re9 = DBValidUtil.validateParams(" ? ", Arrays.asList("1"), (String)null);
		String re10 = DBValidUtil.validateParams(" ? ", Arrays.asList("1"), "");
		String re11 = DBValidUtil.validateParams(" ? ", Arrays.asList("1"), " ");
		String re12 = DBValidUtil.validateParams(" ? ", Arrays.asList("1"), "   ");
		String re13 = DBValidUtil.validateParams(" ? ", Arrays.asList("1"), "null");
		String re14 = DBValidUtil.validateParams(" ? ", Arrays.asList("1"), "aaaa");
		String re15 = DBValidUtil.validateParams(" ? ", Arrays.asList("1"), "bbbb");
		
		// 比对结果
		assertTrue(re9.contains("is not within the specified range"));
		assertTrue(re10.contains("is not within the specified range"));
		assertTrue(re11.contains("is not within the specified range"));
		assertTrue(re12.contains("is not within the specified range"));
		assertTrue(re13.contains("is not within the specified range"));
		assertTrue(re14.contains("is not within the specified range"));
		assertTrue(re15.contains("is not within the specified range"));
		
		// ======================================== 正常参数的测试（增\删\改\查）
		String re16 = DBValidUtil.validateParams("select ?", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_SELECT);
		String re17 = DBValidUtil.validateParams("insert into test_a values(?)", Arrays.asList(Arrays.asList("1")), DBStaticUtil.SQL_TYPE_INSERT);
		String re18 = DBValidUtil.validateParams("update test_a set name = ?", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_UPDATE);
		String re19 = DBValidUtil.validateParams("delete test_a where name = ?", Arrays.asList("1"), DBStaticUtil.SQL_TYPE_DELETE);
		
		// 比对结果。正常的参数是可以通过校验的。返回空字符
		assertEquals("", re16);
		assertEquals("", re17);
		assertEquals("", re18);
		assertEquals("", re19);
	}
	
	/**
	 * 这里测试的是 validateParams(Class<?> virtualEntityClass)
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void testValidateParams2() throws Exception {
		
		// ======================================== 异常参数的遍历 Class<?> virtualEntityClass
		String errRe1 = DBValidUtil.validateParams((Class<?>)null);
		String errRe2 = DBValidUtil.validateParams((this.getClass()));
		String errRe3 = DBValidUtil.validateParams(java.lang.String.class);
		
		// 比对结果
		assertTrue(errRe1.contains("object class cannot be null"));
		assertTrue(errRe2.contains("@MyVirtualEntity or @MyTableOrView"));
		assertTrue(errRe3.contains("@MyVirtualEntity or @MyTableOrView"));
		
		// ======================================== 正常参数的测试
		String okRe1 = DBValidUtil.validateParams(Student.class);
		String okRe2 = DBValidUtil.validateParams(VStudent.class);
		String okRe3 = DBValidUtil.validateParams(VOStudent.class);
		
		// 比对结果
		assertEquals("", okRe1);
		assertEquals("", okRe2);
		assertEquals("", okRe3);
		
	}
	
	/**
	 * 这里测试的是 validateParams(String funcOrProcName, String type)
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void testValidateParams3() throws Exception {
		
		// ======================================== 异常参数的遍历 String funcOrProcName
		String err1 = DBValidUtil.validateParams((String)null, DBStaticUtil.OBJ_TYPE_FUNC);
		String err2 = DBValidUtil.validateParams("", DBStaticUtil.OBJ_TYPE_FUNC);
		String err3 = DBValidUtil.validateParams("   ", DBStaticUtil.OBJ_TYPE_FUNC);
		String err4 = DBValidUtil.validateParams("null", DBStaticUtil.OBJ_TYPE_FUNC);
		
		// 比对结果
		assertTrue(err1.contains("cannot be empty"));
		assertTrue(err2.contains("cannot be empty"));
		assertTrue(err3.contains("cannot be empty"));
		assertTrue(err4.contains("cannot be empty"));
		
		// ======================================== 异常参数的遍历 String type
		String err5 = DBValidUtil.validateParams("aaaaaaaaa", (String)null);
		String err6 = DBValidUtil.validateParams("aaaaaaaaa", "");
		String err7 = DBValidUtil.validateParams("aaaaaaaaa", "    ");
		String err8 = DBValidUtil.validateParams("aaaaaaaaa", "xxxxxxxx");
		
		// 比对结果
		assertTrue(err5.contains("'type' is not within the specified range"));
		assertTrue(err6.contains("'type' is not within the specified range"));
		assertTrue(err7.contains("'type' is not within the specified range"));
		assertTrue(err8.contains("'type' is not within the specified range"));
		
		// ======================================== 正常参数的测试
		String ok1 = DBValidUtil.validateParams("aaaaaaaaa", DBStaticUtil.OBJ_TYPE_FUNC);
		String ok2 = DBValidUtil.validateParams("aaaaaaaaa", DBStaticUtil.OBJ_TYPE_PROC);
		
		// 比对结果
		assertEquals("", ok1);
		assertEquals("", ok2);
	}
	
	/**
	 * 这里测试的是 validateParams(Connection conn)
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void testValidateParams4() throws Exception {
		
		// 启动数据库连接池。主要用于获取数据库连接
		DatabasePoolManager.getInstance();
		
		// ======================================== 异常参数的遍历 Connection conn
		String err1 = DBValidUtil.validateParams((Connection)null);
		
		// 比对结果
		assertTrue(err1.contains("the database connection object is null"));
		
		// ======================================== 正常参数的测试
		DatabasePoolManager mana = DatabasePoolManager.getInstance();
		// 
		Connection mysqlConn = mana.getDataPoolByName("unittest_mysql8").getConnection();
		Connection oracleConn = mana.getDataPoolByName("unittest_oracle11").getConnection();
		Connection sqlserverConn = mana.getDataPoolByName("unittest_sqlserver2016").getConnection();
		
		String ok1 = DBValidUtil.validateParams(mysqlConn);
		String ok2 = DBValidUtil.validateParams(oracleConn);
		String ok3 = DBValidUtil.validateParams(sqlserverConn);
		
		// 归还连接
		mysqlConn.close();
		oracleConn.close();
		sqlserverConn.close();
		
		// 比对结果
		assertEquals("", ok1);
		assertEquals("", ok2);
		assertEquals("", ok3);
		
	}
	
	/**
	 * 这里测试的是 validateParams(SimpleDBData sdb)
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void testValidateParams5() throws Exception {
		
		// ======================================== 异常参数的遍历 SimpleDBData sdb
		String err1 = DBValidUtil.validateParams((SimpleDBData)null);
		
		// 比对结果
		assertTrue(err1.contains("the SimpleDBData object cannot be null"));
		
		// ======================================== 正常参数的测试
		String ok1 = DBValidUtil.validateParams(new SimpleDBData());
		
		// 比对结果
		assertEquals("", ok1);
		
	}
	
	/**
	 * 这里测试的是 validateEntityList(List<?> entityList)
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void testValidateEntityList1() throws Exception {
		
		// =============== 异常 1、list 容器检查：实体列表是否为空？列表中的每个对象类型是否一致？每个对象是否为实体对象？有注解，且表信息齐全）？
		String err1 = DBValidUtil.validateEntityList((List<?>)null);
		String err2 = DBValidUtil.validateEntityList(new ArrayList<Student>());
		// 为了避免 判断类型时 检查到唯一列的问题。要设置下 唯一列
		Student s1 = new Student("1", null, null, null, null, null, null, null, null);
		VStudent vs1 = new VStudent("2", null, null, null, null, null, null, null, null, null, null);
		String err201 = DBValidUtil.validateEntityList(Arrays.asList(s1, vs1, null)); // 类型不一致
		String err3 =   DBValidUtil.validateEntityList(Arrays.asList(s1, vs1)); // 类型不一致
		String err4 = DBValidUtil.validateEntityList(Arrays.asList(new VOStudent(), new VOStudent())); // 不是实体
		String err5 = DBValidUtil.validateEntityList(Arrays.asList(new ErrTestStu(), new ErrTestStu())); // 是实体，但是表信息不齐全
		
		// 比对结果
		assertTrue(err1.contains("the entity list is empty"));
		assertTrue(err2.contains("the entity list is empty"));
		assertTrue(err201.contains("have inconsistent types"));
		assertTrue(err3.contains("have inconsistent types"));
		assertTrue(err4.contains("lack the MyTableOrView annotation"));
		assertTrue(err5.contains("may have no table information"));
		
		// =============== 异常 2、list 中对象的信息检查：实体对象是否有属性信息？有些人工写的实体，可能没有属性信息。
		String err6 = DBValidUtil.validateEntityList(Arrays.asList(new ErrTestStu2(), new ErrTestStu2()));
		
		// 比对结果
		assertTrue(err6.contains("has no attribute information"));
		
		// =============== 异常 3、list 中对象的信息检查：实体对象是否有设置唯一字段组 @MyIdGroup注解？唯一字段组的值是否为空？
		String err7 = DBValidUtil.validateEntityList(Arrays.asList(new ErrTestStu3("aaa", LocalDate.now()), new ErrTestStu3()));
		//                      list 中的对象，有唯一字段组，但是 部分唯一字段的值为空
		String err8 = DBValidUtil.validateEntityList(Arrays.asList(new ErrTestStu4(1, "aaa", LocalDate.now()), new ErrTestStu4(2, "bbb", null)));
		String err9 = DBValidUtil.validateEntityList(Arrays.asList(new ErrTestStu4(1, "aaa", LocalDate.now()), new ErrTestStu4(2, null, LocalDate.now())));
		String err10 = DBValidUtil.validateEntityList(Arrays.asList(new ErrTestStu4(1, "aaa", LocalDate.now()), new ErrTestStu4(2, "", LocalDate.now())));
		String err11 = DBValidUtil.validateEntityList(Arrays.asList(new ErrTestStu4(1, "aaa", LocalDate.now()), new ErrTestStu4(null, "bbb", LocalDate.now())));
		
		// 比对结果
		assertTrue(err7.contains("MyIdGroup annotation not found in the entity object"));
		assertTrue(err8.contains("Some values in the unique field group may be empty"));
		assertTrue(err9.contains("Some values in the unique field group may be empty"));
		assertTrue(err10.contains("Some values in the unique field group may be empty"));
		assertTrue(err11.contains("Some values in the unique field group may be empty"));
		
		// ======================================== 正常参数的测试（Student 类，唯一属性是 stuno）
		String ok1 = DBValidUtil.validateEntityList(Arrays.asList(
				new Student("1", null, null, null, null, null, null, null, null), 
				new Student("3", null, null, null, null, null, null, null, null), 
				new Student("4", null, null, null, null, null, null, null, null), 
				new Student("5", null, null, null, null, null, null, null, null), 
				new Student("6", null, null, null, null, null, null, null, null)));
		
		// 比对结果
		assertEquals("", ok1);
	}
	
	/**
	 * 这里测试的是 validateSQL(String preSql, String type) 这其实就是 DDL + DML 的一个整合校验。
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void testValidateSQL1() throws Exception {
		
		// ==================================== 测试 DML 部分。
		
		// 进行参数检测 空字符串，直接就作为 通过。
		assertTrue(DBValidUtil.validateSQL(null, DBStaticUtil.SQL_TYPE_SELECT));
		assertTrue(DBValidUtil.validateSQL("", DBStaticUtil.SQL_TYPE_SELECT));
		assertTrue(DBValidUtil.validateSQL(" ", DBStaticUtil.SQL_TYPE_SELECT));
		assertTrue(DBValidUtil.validateSQL("null", DBStaticUtil.SQL_TYPE_SELECT));
		
		// 对于 非4个类型中的 类型，不予通过。
		assertFalse(DBValidUtil.validateSQL("select 1 from dual", null));
		assertFalse(DBValidUtil.validateSQL("select 1 from dual", ""));
		assertFalse(DBValidUtil.validateSQL("select 1 from dual", " "));
		assertFalse(DBValidUtil.validateSQL("select 1 from dual", "null"));
		
		// 对于 select 排除 update、delete、insert、merge 语句关键字
		assertFalse(DBValidUtil.validateSQL("update xxx", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ;update xxx", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ; update xxx", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("delete xxx", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ;delete xxx", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ; delete xxx", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("insert xxx", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ;insert xxx", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ; insert xxx", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("merge xxx", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ;merge xxx", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ; merge xxx", DBStaticUtil.SQL_TYPE_SELECT));
		// 
		assertFalse(DBValidUtil.validateSQL("UPDATE XXX", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ;UPDATE XXX", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ; UPDATE XXX", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("DELETE XXX", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ;DELETE XXX", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ; DELETE XXX", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("INSERT XXX", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ;INSERT XXX", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ; INSERT XXX", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("MERGE XXX", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ;MERGE XXX", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ; MERGE XXX", DBStaticUtil.SQL_TYPE_SELECT));
		
		// 对于 insert 排除 update、delete、select、merge 语句关键字
		assertFalse(DBValidUtil.validateSQL("update xxx", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ;update xxx", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ; update xxx", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQL("delete xxx", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ;delete xxx", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ; delete xxx", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQL("select xxx", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ;select xxx", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ; select xxx", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQL("merge xxx", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ;merge xxx", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ; merge xxx", DBStaticUtil.SQL_TYPE_INSERT));
		// 
		assertFalse(DBValidUtil.validateSQL("UPDATE XXX", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ;UPDATE XXX", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ; UPDATE XXX", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQL("DELETE XXX", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ;DELETE XXX", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ; DELETE XXX", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQL("SELECT XXX", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ;SELECT XXX", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ; SELECT XXX", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQL("MERGE XXX", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ;MERGE XXX", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ; MERGE XXX", DBStaticUtil.SQL_TYPE_INSERT));
		
		// 对于 update 排除 select、delete、insert、merge 语句关键字
		assertFalse(DBValidUtil.validateSQL("insert xxx", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ;insert xxx", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ; insert xxx", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQL("delete xxx", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ;delete xxx", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ; delete xxx", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQL("select xxx", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ;select xxx", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ; select xxx", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQL("merge xxx", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ;merge xxx", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ; merge xxx", DBStaticUtil.SQL_TYPE_UPDATE));
		// 
		assertFalse(DBValidUtil.validateSQL("INSERT XXX", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ;INSERT XXX", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ; INSERT XXX", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQL("DELETE XXX", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ;DELETE XXX", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ; DELETE XXX", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQL("SELECT XXX", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ;SELECT XXX", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ; SELECT XXX", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQL("MERGE XXX", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ;MERGE XXX", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ; MERGE XXX", DBStaticUtil.SQL_TYPE_UPDATE));
		
		// 对于 delete 排除 update、select、insert、merge 语句关键字
		assertFalse(DBValidUtil.validateSQL("insert xxx", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ;insert xxx", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ; insert xxx", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQL("update xxx", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ;update xxx", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ; update xxx", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQL("select xxx", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ;select xxx", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ; select xxx", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQL("merge xxx", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ;merge xxx", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQL("where 1=1 ; merge xxx", DBStaticUtil.SQL_TYPE_DELETE));
		// 
		assertFalse(DBValidUtil.validateSQL("INSERT XXX", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ;INSERT XXX", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ; INSERT XXX", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQL("UPDATE XXX", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ;UPDATE XXX", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ; UPDATE XXX", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQL("SELECT XXX", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ;SELECT XXX", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ; SELECT XXX", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQL("MERGE XXX", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ;MERGE XXX", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQL("WHERE 1=1 ; MERGE XXX", DBStaticUtil.SQL_TYPE_DELETE));
		
		// 正常的语句校验
		assertTrue(DBValidUtil.validateSQL("select 1 from dual", DBStaticUtil.SQL_TYPE_SELECT));
		assertTrue(DBValidUtil.validateSQL("insert into student values(1,2);", DBStaticUtil.SQL_TYPE_INSERT));
		assertTrue(DBValidUtil.validateSQL("update student where stu_no = 1;", DBStaticUtil.SQL_TYPE_UPDATE));
		assertTrue(DBValidUtil.validateSQL("delete from student where stu_no = 1;", DBStaticUtil.SQL_TYPE_DELETE));
		
		// ==================================== 测试 DDL 部分。（因为 DDL 判断不分 type，所以随便写一个就行了。）
		
		// ============ create、alter、drop、truncate、comment、grant、revoke
		
		// 首先是有 DDL 的
		assertFalse(DBValidUtil.validateSQL("create table stu_no();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("select 1 ;create table stu_no();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("select 1 ; create table stu_no();", DBStaticUtil.SQL_TYPE_SELECT));
		// 
		assertFalse(DBValidUtil.validateSQL("CREATE TABLE STU_NO();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("SELECT 1 ;CREATE TABLE STU_NO();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("SELECT 1 ; CREATE TABLE STU_NO();", DBStaticUtil.SQL_TYPE_SELECT));
		
		assertFalse(DBValidUtil.validateSQL("alter table stu_no();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("select 1 ;alter table stu_no();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("select 1 ; alter table stu_no();", DBStaticUtil.SQL_TYPE_SELECT));
		// 
		assertFalse(DBValidUtil.validateSQL("ALTER TABLE STU_NO();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("SELECT 1 ;ALTER TABLE STU_NO();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("SELECT 1 ; ALTER TABLE STU_NO();", DBStaticUtil.SQL_TYPE_SELECT));
		
		assertFalse(DBValidUtil.validateSQL("drop table stu_no();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("select 1 ;drop table stu_no();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("select 1 ; drop table stu_no();", DBStaticUtil.SQL_TYPE_SELECT));
		//
		assertFalse(DBValidUtil.validateSQL("DROP TABLE STU_NO();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("SELECT 1 ;DROP TABLE STU_NO();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("SELECT 1 ; DROP TABLE STU_NO();", DBStaticUtil.SQL_TYPE_SELECT));
		
		assertFalse(DBValidUtil.validateSQL("truncate table stu_no();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("select 1 ;truncate table stu_no();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("select 1 ; truncate table stu_no();", DBStaticUtil.SQL_TYPE_SELECT));
		//
		assertFalse(DBValidUtil.validateSQL("TRUNCATE TABLE STU_NO();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("SELECT 1 ;TRUNCATE TABLE STU_NO();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("SELECT 1 ; TRUNCATE TABLE STU_NO();", DBStaticUtil.SQL_TYPE_SELECT));
		
		assertFalse(DBValidUtil.validateSQL("comment table stu_no();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("select 1 ;comment table stu_no();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("select 1 ; comment table stu_no();", DBStaticUtil.SQL_TYPE_SELECT));
		// 
		assertFalse(DBValidUtil.validateSQL("COMMENT TABLE STU_NO();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("SELECT 1 ;COMMENT TABLE STU_NO();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("SELECT 1 ; COMMENT TABLE STU_NO();", DBStaticUtil.SQL_TYPE_SELECT));
		
		assertFalse(DBValidUtil.validateSQL("grant table stu_no();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("select 1 ;grant table stu_no();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("select 1 ; grant table stu_no();", DBStaticUtil.SQL_TYPE_SELECT));
		// 
		assertFalse(DBValidUtil.validateSQL("GRANT TABLE STU_NO();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("SELECT 1 ;GRANT TABLE STU_NO();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("SELECT 1 ; GRANT TABLE STU_NO();", DBStaticUtil.SQL_TYPE_SELECT));
		
		assertFalse(DBValidUtil.validateSQL("revoke table stu_no();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("select 1 ;revoke table stu_no();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("select 1 ; revoke table stu_no();", DBStaticUtil.SQL_TYPE_SELECT));
		// 
		assertFalse(DBValidUtil.validateSQL("REVOKE TABLE STU_NO();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("SELECT 1 ;REVOKE TABLE STU_NO();", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQL("SELECT 1 ; REVOKE TABLE STU_NO();", DBStaticUtil.SQL_TYPE_SELECT));
		
		// 然后是正常的
		assertTrue(DBValidUtil.validateSQL("select 1 from createaaaa;", DBStaticUtil.SQL_TYPE_SELECT));
		assertTrue(DBValidUtil.validateSQL("select 1 from alteraaaa;", DBStaticUtil.SQL_TYPE_SELECT));
		assertTrue(DBValidUtil.validateSQL("select 1 from dropaaaa;", DBStaticUtil.SQL_TYPE_SELECT));
		assertTrue(DBValidUtil.validateSQL("select 1 from truncateaaaa;", DBStaticUtil.SQL_TYPE_SELECT));
		assertTrue(DBValidUtil.validateSQL("select 1 from commentaaaa;", DBStaticUtil.SQL_TYPE_SELECT));
		assertTrue(DBValidUtil.validateSQL("select 1 from grantaaaa;", DBStaticUtil.SQL_TYPE_SELECT));
		assertTrue(DBValidUtil.validateSQL("select 1 from revokeaaaa;", DBStaticUtil.SQL_TYPE_SELECT));
		
	}
	
	/**
	 * 这里测试的是 validateSQLDML(String preSql, String type)
	 * 检查 sql语句 是否 包含DML关键字。比如包含(select、update、delete、insert、merge)这些，原则上是不允许包含的。
	 * 如果是select语句，则不能包含 update、delete、insert、merge 这些。如此类推
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void testValidateSQLDML1() throws Exception {
		
		// 进行参数检测 空字符串，直接就作为 通过。
		assertTrue(DBValidUtil.validateSQLDML(null, DBStaticUtil.SQL_TYPE_SELECT));
		assertTrue(DBValidUtil.validateSQLDML("", DBStaticUtil.SQL_TYPE_SELECT));
		assertTrue(DBValidUtil.validateSQLDML(" ", DBStaticUtil.SQL_TYPE_SELECT));
		assertTrue(DBValidUtil.validateSQLDML("null", DBStaticUtil.SQL_TYPE_SELECT));
		
		// 对于 非4个类型中的 类型，不予通过。
		assertFalse(DBValidUtil.validateSQLDML("select 1 from dual", null));
		assertFalse(DBValidUtil.validateSQLDML("select 1 from dual", ""));
		assertFalse(DBValidUtil.validateSQLDML("select 1 from dual", " "));
		assertFalse(DBValidUtil.validateSQLDML("select 1 from dual", "null"));
		
		// 对于 select 排除 update、delete、insert、merge 语句关键字
		assertFalse(DBValidUtil.validateSQLDML("update xxx", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ;update xxx", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ; update xxx", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQLDML("delete xxx", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ;delete xxx", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ; delete xxx", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQLDML("insert xxx", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ;insert xxx", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ; insert xxx", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQLDML("merge xxx", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ;merge xxx", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ; merge xxx", DBStaticUtil.SQL_TYPE_SELECT));
		// 
		assertFalse(DBValidUtil.validateSQLDML("UPDATE XXX", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ;UPDATE XXX", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ; UPDATE XXX", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQLDML("DELETE XXX", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ;DELETE XXX", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ; DELETE XXX", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQLDML("INSERT XXX", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ;INSERT XXX", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ; INSERT XXX", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQLDML("MERGE XXX", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ;MERGE XXX", DBStaticUtil.SQL_TYPE_SELECT));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ; MERGE XXX", DBStaticUtil.SQL_TYPE_SELECT));
		
		// 对于 insert 排除 update、delete、select、merge 语句关键字
		assertFalse(DBValidUtil.validateSQLDML("update xxx", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ;update xxx", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ; update xxx", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQLDML("delete xxx", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ;delete xxx", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ; delete xxx", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQLDML("select xxx", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ;select xxx", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ; select xxx", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQLDML("merge xxx", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ;merge xxx", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ; merge xxx", DBStaticUtil.SQL_TYPE_INSERT));
		// 
		assertFalse(DBValidUtil.validateSQLDML("UPDATE XXX", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ;UPDATE XXX", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ; UPDATE XXX", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQLDML("DELETE XXX", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ;DELETE XXX", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ; DELETE XXX", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQLDML("SELECT XXX", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ;SELECT XXX", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ; SELECT XXX", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQLDML("MERGE XXX", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ;MERGE XXX", DBStaticUtil.SQL_TYPE_INSERT));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ; MERGE XXX", DBStaticUtil.SQL_TYPE_INSERT));
		
		// 对于 update 排除 select、delete、insert、merge 语句关键字
		assertFalse(DBValidUtil.validateSQLDML("insert xxx", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ;insert xxx", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ; insert xxx", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQLDML("delete xxx", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ;delete xxx", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ; delete xxx", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQLDML("select xxx", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ;select xxx", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ; select xxx", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQLDML("merge xxx", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ;merge xxx", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ; merge xxx", DBStaticUtil.SQL_TYPE_UPDATE));
		// 
		assertFalse(DBValidUtil.validateSQLDML("INSERT XXX", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ;INSERT XXX", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ; INSERT XXX", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQLDML("DELETE XXX", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ;DELETE XXX", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ; DELETE XXX", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQLDML("SELECT XXX", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ;SELECT XXX", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ; SELECT XXX", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQLDML("MERGE XXX", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ;MERGE XXX", DBStaticUtil.SQL_TYPE_UPDATE));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ; MERGE XXX", DBStaticUtil.SQL_TYPE_UPDATE));
		
		// 对于 delete 排除 update、select、insert、merge 语句关键字
		assertFalse(DBValidUtil.validateSQLDML("insert xxx", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ;insert xxx", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ; insert xxx", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQLDML("update xxx", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ;update xxx", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ; update xxx", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQLDML("select xxx", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ;select xxx", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ; select xxx", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQLDML("merge xxx", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ;merge xxx", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQLDML("where 1=1 ; merge xxx", DBStaticUtil.SQL_TYPE_DELETE));
		// 
		assertFalse(DBValidUtil.validateSQLDML("INSERT XXX", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ;INSERT XXX", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ; INSERT XXX", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQLDML("UPDATE XXX", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ;UPDATE XXX", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ; UPDATE XXX", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQLDML("SELECT XXX", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ;SELECT XXX", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ; SELECT XXX", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQLDML("MERGE XXX", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ;MERGE XXX", DBStaticUtil.SQL_TYPE_DELETE));
		assertFalse(DBValidUtil.validateSQLDML("WHERE 1=1 ; MERGE XXX", DBStaticUtil.SQL_TYPE_DELETE));
		
		// 正常的语句校验
		assertTrue(DBValidUtil.validateSQLDML("select 1 from dual", DBStaticUtil.SQL_TYPE_SELECT));
		assertTrue(DBValidUtil.validateSQLDML("insert into student values(1,2);", DBStaticUtil.SQL_TYPE_INSERT));
		assertTrue(DBValidUtil.validateSQLDML("update student where stu_no = 1;", DBStaticUtil.SQL_TYPE_UPDATE));
		assertTrue(DBValidUtil.validateSQLDML("delete from student where stu_no = 1;", DBStaticUtil.SQL_TYPE_DELETE));
		
	}
	
	/**
	 * 这里测试的是 validateSQLDDL(String preSql) 如果有包含 DDL 关键字，则为false ； 否则校验通过，返回true
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void testValidateSQLDDL1() throws Exception {
		
		// 进行参数检测 空字符串，直接就作为 通过。
		assertTrue(DBValidUtil.validateSQLDDL((String)null));
		assertTrue(DBValidUtil.validateSQLDDL(""));
		assertTrue(DBValidUtil.validateSQLDDL("    "));
		
		// ============ create、alter、drop、truncate、comment、grant、revoke
		
		// 首先是有 DDL 的
		
		assertFalse(DBValidUtil.validateSQLDDL("create table stu_no();"));
		assertFalse(DBValidUtil.validateSQLDDL("select 1 ;create table stu_no();"));
		assertFalse(DBValidUtil.validateSQLDDL("select 1 ; create table stu_no();"));
		// 
		assertFalse(DBValidUtil.validateSQLDDL("CREATE TABLE STU_NO();"));
		assertFalse(DBValidUtil.validateSQLDDL("SELECT 1 ;CREATE TABLE STU_NO();"));
		assertFalse(DBValidUtil.validateSQLDDL("SELECT 1 ; CREATE TABLE STU_NO();"));
		
		assertFalse(DBValidUtil.validateSQLDDL("alter table stu_no();"));
		assertFalse(DBValidUtil.validateSQLDDL("select 1 ;alter table stu_no();"));
		assertFalse(DBValidUtil.validateSQLDDL("select 1 ; alter table stu_no();"));
		// 
		assertFalse(DBValidUtil.validateSQLDDL("ALTER TABLE STU_NO();"));
		assertFalse(DBValidUtil.validateSQLDDL("SELECT 1 ;ALTER TABLE STU_NO();"));
		assertFalse(DBValidUtil.validateSQLDDL("SELECT 1 ; ALTER TABLE STU_NO();"));
		
		assertFalse(DBValidUtil.validateSQLDDL("drop table stu_no();"));
		assertFalse(DBValidUtil.validateSQLDDL("select 1 ;drop table stu_no();"));
		assertFalse(DBValidUtil.validateSQLDDL("select 1 ; drop table stu_no();"));
		//
		assertFalse(DBValidUtil.validateSQLDDL("DROP TABLE STU_NO();"));
		assertFalse(DBValidUtil.validateSQLDDL("SELECT 1 ;DROP TABLE STU_NO();"));
		assertFalse(DBValidUtil.validateSQLDDL("SELECT 1 ; DROP TABLE STU_NO();"));
		
		assertFalse(DBValidUtil.validateSQLDDL("truncate table stu_no();"));
		assertFalse(DBValidUtil.validateSQLDDL("select 1 ;truncate table stu_no();"));
		assertFalse(DBValidUtil.validateSQLDDL("select 1 ; truncate table stu_no();"));
		//
		assertFalse(DBValidUtil.validateSQLDDL("TRUNCATE TABLE STU_NO();"));
		assertFalse(DBValidUtil.validateSQLDDL("SELECT 1 ;TRUNCATE TABLE STU_NO();"));
		assertFalse(DBValidUtil.validateSQLDDL("SELECT 1 ; TRUNCATE TABLE STU_NO();"));
		
		assertFalse(DBValidUtil.validateSQLDDL("comment table stu_no();"));
		assertFalse(DBValidUtil.validateSQLDDL("select 1 ;comment table stu_no();"));
		assertFalse(DBValidUtil.validateSQLDDL("select 1 ; comment table stu_no();"));
		// 
		assertFalse(DBValidUtil.validateSQLDDL("COMMENT TABLE STU_NO();"));
		assertFalse(DBValidUtil.validateSQLDDL("SELECT 1 ;COMMENT TABLE STU_NO();"));
		assertFalse(DBValidUtil.validateSQLDDL("SELECT 1 ; COMMENT TABLE STU_NO();"));
		
		assertFalse(DBValidUtil.validateSQLDDL("grant table stu_no();"));
		assertFalse(DBValidUtil.validateSQLDDL("select 1 ;grant table stu_no();"));
		assertFalse(DBValidUtil.validateSQLDDL("select 1 ; grant table stu_no();"));
		// 
		assertFalse(DBValidUtil.validateSQLDDL("GRANT TABLE STU_NO();"));
		assertFalse(DBValidUtil.validateSQLDDL("SELECT 1 ;GRANT TABLE STU_NO();"));
		assertFalse(DBValidUtil.validateSQLDDL("SELECT 1 ; GRANT TABLE STU_NO();"));
		
		assertFalse(DBValidUtil.validateSQLDDL("revoke table stu_no();"));
		assertFalse(DBValidUtil.validateSQLDDL("select 1 ;revoke table stu_no();"));
		assertFalse(DBValidUtil.validateSQLDDL("select 1 ; revoke table stu_no();"));
		// 
		assertFalse(DBValidUtil.validateSQLDDL("REVOKE TABLE STU_NO();"));
		assertFalse(DBValidUtil.validateSQLDDL("SELECT 1 ;REVOKE TABLE STU_NO();"));
		assertFalse(DBValidUtil.validateSQLDDL("SELECT 1 ; REVOKE TABLE STU_NO();"));
		
		// 然后是正常的
		assertTrue(DBValidUtil.validateSQLDDL("select 1 from createaaaa;"));
		assertTrue(DBValidUtil.validateSQLDDL("select 1 from alteraaaa;"));
		assertTrue(DBValidUtil.validateSQLDDL("select 1 from dropaaaa;"));
		assertTrue(DBValidUtil.validateSQLDDL("select 1 from truncateaaaa;"));
		assertTrue(DBValidUtil.validateSQLDDL("select 1 from commentaaaa;"));
		assertTrue(DBValidUtil.validateSQLDDL("select 1 from grantaaaa;"));
		assertTrue(DBValidUtil.validateSQLDDL("select 1 from revokeaaaa;"));
		
	}
	
}

/**
 * 这是一个测试用的类。用于创建一些信息不齐全的实体类。
 * @author Michael Pang (Dongcan Pang)
 * @since 2026年11月25日
 */
@MyTableOrView
class ErrTestStu {
	
}

/**
 * 这是一个测试用的类。用于创建一些信息不齐全的实体类。有表注解和表名，但是没有属性。
 * @author Michael Pang (Dongcan Pang)
 * @since 2026年11月25日
 */
@MyTableOrView(name = "err_test_stu2")
class ErrTestStu2 {
	
}

/**
 * 这是一个测试用的类。用于创建一些信息不齐全的实体类。有表注解和表名，有属性，但是没有唯一字段组。
 * @author Michael Pang (Dongcan Pang)
 * @since 2026年11月25日
 */
@MyTableOrView(name = "err_test_stu3")
class ErrTestStu3 {
	
	@MyColumn(name = "name")
	String name ;

	@MyColumn(name = "birth_date")
	LocalDate birthDate ;
	
	/**
	 * 获取 ...
	 * @return the name
	 */
	public String getName() {
		return name;
	}

	/**
	 * 设置 ...
	 * @param name the name to set
	 */
	public void setName(String name) {
		this.name = name;
	}

	/**
	 * 获取 ...
	 * @return the birthDate
	 */
	public LocalDate getBirthDate() {
		return birthDate;
	}

	/**
	 * 设置 ...
	 * @param birthDate the birthDate to set
	 */
	public void setBirthDate(LocalDate birthDate) {
		this.birthDate = birthDate;
	}

	/**
	 * 构造函数 无参
	 */
	public ErrTestStu3() {
	}
	
	/**
	 * 构造函数 有参
	 */
	public ErrTestStu3(String name, LocalDate birthDate) {
		this.name = name;
		this.birthDate = birthDate;
	}
}

/**
 * 这是一个测试用的类。用于创建一些信息不齐全的实体类。有表注解和表名，有属性，有唯一字段组。但是，设置时，唯一字段内容为空
 * @author Michael Pang (Dongcan Pang)
 * @since 2026年11月25日
 */
@MyTableOrView(name = "err_test_stu3")
class ErrTestStu4 {
	
	@MyIdGroup
	@MyColumn(name = "sid")
	Integer sid ;
	
	@MyIdGroup
	@MyColumn(name = "name")
	String name ;

	@MyIdGroup
	@MyColumn(name = "birth_date")
	LocalDate birthDate ;
	
	/**
	 * 获取 ...
	 * @return the sid
	 */
	public Integer getSid() {
		return sid;
	}

	/**
	 * 设置 ...
	 * @param sid the sid to set
	 */
	public void setSid(Integer sid) {
		this.sid = sid;
	}

	/**
	 * 获取 ...
	 * @return the name
	 */
	public String getName() {
		return name;
	}

	/**
	 * 设置 ...
	 * @param name the name to set
	 */
	public void setName(String name) {
		this.name = name;
	}

	/**
	 * 获取 ...
	 * @return the birthDate
	 */
	public LocalDate getBirthDate() {
		return birthDate;
	}

	/**
	 * 设置 ...
	 * @param birthDate the birthDate to set
	 */
	public void setBirthDate(LocalDate birthDate) {
		this.birthDate = birthDate;
	}

	/**
	 * 构造函数 无参
	 */
	public ErrTestStu4() {
	}
	
	/**
	 * 构造函数 有参
	 */
	public ErrTestStu4(Integer sid, String name, LocalDate birthDate) {
		this.sid = sid;
		this.name = name;
		this.birthDate = birthDate;
	}
}