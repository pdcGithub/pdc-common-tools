/******************************************************************************************************

This file "SqlserverQueryTester1.java" is part of project "pdc-common-database" , which is belong to Michael Pang (It's Me).
In my license, all codes can be shared free of charge. 
However, if it is used for commercial purposes, I need to be notified.
Here is my email "pangdongcan@live.com"

Copyright (c) 2022 - 2026 Michael Pang.

*******************************************************************************************************/
package net.mickarea.tools.utils.database.impl.query;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.mickarea.tools.annotation.MyTableOrView;
import net.mickarea.tools.beans.tables.Student;
import net.mickarea.tools.beans.tables.TestEntity1;
import net.mickarea.tools.beans.tables.TestEntity2;
import net.mickarea.tools.beans.tables.TestEntity3;
import net.mickarea.tools.beans.views.VStudent;
import net.mickarea.tools.beans.virtualentities.VOStudent;
import net.mickarea.tools.db.checkers.IDBConnectionChecker;
import net.mickarea.tools.db.checkers.impl.MSSQLServerConnectionChecker;
import net.mickarea.tools.models.DatabasePoolManager;
import net.mickarea.tools.models.query.CondiParam;
import net.mickarea.tools.models.query.CondiParamList;
import net.mickarea.tools.models.query.OrderParam;
import net.mickarea.tools.models.query.OrderParamList;
import net.mickarea.tools.models.query.PageInfo;
import net.mickarea.tools.utils.ListUtil;
import net.mickarea.tools.utils.Stdout;
import net.mickarea.tools.utils.database.DBSQLInjectionUtil;

/**
 * 这是 net.mickarea.tools.utils.database.impl.query.SqlserverQuery 类的单元测试
 * @author Michael Pang (Dongcan Pang)
 * @since 2026年12月3日
 */
public class SqlserverQueryTester1 {

	/**
	 * 在执行数据库测试前，先验证下数据库是否可以连接。如果数据库没有配置，则不需要测试这块了
	 * @throws Exception 任何可能的异常
	 */
	@BeforeAll
	public static void beforeAll() throws Exception {
		
		// ms sqlserver 2008+ 连通性测试
		IDBConnectionChecker sqlserverChecker = new MSSQLServerConnectionChecker();
		assertTrue(sqlserverChecker.check(), "MS SQL Server 2008+ 数据库测试不满足条件，无法连接数据库");
		Stdout.mylogger.debug("MS SQL Server 2016 数据库连接测试，通过！");
		
	}
	
	/**
	 * 每次测试前，确保连接池存在。
	 * @throws Exception 一些可能的异常。
	 */
	@BeforeEach
	void beforeEach() throws Exception {
		DatabasePoolManager.getInstance();
	}
	
	/**
	 * 这里 将对每一个入参的异常情况都测试一遍。然后再测试一遍正常参数
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void testQueryEntity1Params() throws Exception {
		
		// 获取一个 Sqlserver 2016 的链接对象
		Connection conn = DatabasePoolManager.getInstance().getDataPoolByName("unittest_sqlserver2016").getConnection();
		
		// 为了避免因为断言处理，导致 conn 不回收，所以加个 try...catch...finally
		try {
			// 异常参数测试 Connection conn 。 抛异常
			Exception ex1 = assertThrows(Exception.class, ()->{
				SqlserverQuery.queryEntity(null, Student.class, new CondiParamList(), new OrderParamList(), new PageInfo());
			});
			assertTrue(ex1.getMessage().contains("the database connection object is null"));
			
			// 异常参数测试 Class<T> cls。抛异常
			Exception ex2 = assertThrows(Exception.class, ()->{
				SqlserverQuery.queryEntity(conn, this.getClass(), new CondiParamList(), new OrderParamList(), new PageInfo());
			});
			assertTrue(ex2.getMessage().contains("the entity object class"));
			
			Exception ex3 = assertThrows(Exception.class, ()->{
				SqlserverQuery.queryEntity(conn, String.class, new CondiParamList(), new OrderParamList(), new PageInfo());
			});
			assertTrue(ex3.getMessage().contains("the entity object class"));
			
			Exception ex4 = assertThrows(Exception.class, ()->{
				SqlserverQuery.queryEntity(conn, null, new CondiParamList(), new OrderParamList(), new PageInfo());
			});
			assertTrue(ex4.getMessage().contains("the entity object class"));
			
			// 对于 ORM 实体查询，必须是 表或者视图才行，那些虚拟实体VO，只是用来映射sql语句的结果的。它们没有任何表或者视图信息，无法从实体转为sql语句。
			Exception ex5 = assertThrows(Exception.class, ()->{
				SqlserverQuery.queryEntity(conn, VOStudent.class, new CondiParamList(), new OrderParamList(), new PageInfo());
			});
			assertTrue(ex5.getMessage().contains("the entity object class"));
			
			// 这里测试 不存在的 实体。正常会直接 抛出 sql 执行异常。异常信息通常带有 表或者视图 信息。
			
			Exception e1 = assertThrows(Exception.class, ()->{
				SqlserverQuery.queryEntity(conn, TestEntity1.class, new CondiParamList(), new OrderParamList(), new PageInfo());
			});
			Stdout.pl(e1.getMessage());
			assertTrue(e1.getMessage()
						.toLowerCase()
						// sqlserver 返回表名所以判断表名。
						.contains(TestEntity1.class.getDeclaredAnnotation(MyTableOrView.class).name().toLowerCase())); 
			
			Exception e2 = assertThrows(Exception.class, ()->{
				SqlserverQuery.queryEntity(conn, TestEntity2.class, new CondiParamList(), new OrderParamList(), new PageInfo());
			});
			Stdout.pl(e2.getMessage());
			assertTrue(e2.getMessage()
						.toLowerCase()
						// 这里 TestEnity2 没有可用字段，但是查询需要第一个字段名。所以抛异常。不同于上面的 表不存在。这里是卡在参数校验
						.contains("the first valid column name of entity")); 
			
			Exception e3 = assertThrows(Exception.class, ()->{
				SqlserverQuery.queryEntity(conn, TestEntity3.class, new CondiParamList(), new OrderParamList(), new PageInfo());
			});
			Stdout.pl(e3.getMessage());
			assertTrue(e3.getMessage()
						.toLowerCase()
						// 这里 TestEnity3 唯一一个字段加了 ignore，但是查询需要第一个字段名。所以抛异常。不同于上面的 表不存在。这里是卡在参数校验
						.contains("the first valid column name of entity")); 
			
			// 异常参数测试 CondiParamList condiList。 相当于没有传入查询条件，查询的是全部内容
			PageInfo p1 = new PageInfo();
			List<Student> errRe1 = SqlserverQuery.queryEntity(conn, Student.class, null, new OrderParamList(), p1);
			assertTrue(!ListUtil.isEmptyList(errRe1));
			assertEquals(5, errRe1.stream().map(s->s.getStuNo()).distinct().count());
			assertEquals("S0000001", errRe1.get(0).getStuNo());
			assertEquals("S0000005", errRe1.get(4).getStuNo());
			assertEquals(1, p1.getPageNum());
			assertEquals(20, p1.getPageSize());
			assertEquals(1, p1.getTotalPage());
			assertEquals(5, p1.getTotalCount());
			
			// 异常参数测试 OrderParamList orderList。 相当于没有传入排序条件，默认第一列，升序
			PageInfo p2 = new PageInfo();
			List<Student> errRe2 = SqlserverQuery.queryEntity(conn, Student.class, new CondiParamList(), null, p2);
			assertTrue(!ListUtil.isEmptyList(errRe2));
			assertEquals(5, errRe2.stream().map(s->s.getStuNo()).distinct().count());
			assertEquals("S0000001", errRe2.get(0).getStuNo());
			assertEquals("S0000005", errRe2.get(4).getStuNo());
			assertEquals(1, p2.getPageNum());
			assertEquals(20, p2.getPageSize());
			assertEquals(1, p2.getTotalPage());
			assertEquals(5, p2.getTotalCount());
			
			// 异常参数测试 PageInfo pageInfo。相当于没有传入分页信息对象，无法获取分页信息。
			PageInfo p3 = null;
			List<Student> errRe3 = SqlserverQuery.queryEntity(conn, Student.class, new CondiParamList(), new OrderParamList(), p3);
			assertTrue(!ListUtil.isEmptyList(errRe3));
			assertEquals(5, errRe3.stream().map(s->s.getStuNo()).distinct().count());
			assertEquals("S0000001", errRe3.get(0).getStuNo());
			assertEquals("S0000005", errRe3.get(4).getStuNo());
			assertNull(p3); // null 无法接收内部数据，所以为null
			
			// 正常的参数
			PageInfo p4 = new PageInfo();
			CondiParamList condiList = new CondiParamList()
											.setDbType(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER) // 不是 mysql 的话，要显示指定数据库类型
											.setEntityClassName(Student.class)
											.addParam(new CondiParam("address", "英国", CondiParam.OPT_LIKE_PRE));
			OrderParamList orderList = new OrderParamList()
											.setEntityClassName(Student.class)
											.addParam(new OrderParam("stuNo", OrderParam.OPT_DESC)); // 学号 降序
			List<Student> okRe1 = SqlserverQuery.queryEntity(conn, Student.class, condiList, orderList, p4);
			assertTrue(!ListUtil.isEmptyList(okRe1));
			assertEquals(2, okRe1.stream().map(s->s.getStuNo()).distinct().count());
			assertEquals("S0000005", okRe1.get(0).getStuNo()); // 降序的话，05 就是第一个了。
			assertEquals("S0000001", okRe1.get(1).getStuNo());
			assertEquals(1, p4.getPageNum());
			assertEquals(20, p4.getPageSize());
			assertEquals(1, p4.getTotalPage());
			assertEquals(2, p4.getTotalCount());
			
		} catch (Exception e) {
			// 把接收到的异常，抛出。
			throw e;
			
		} finally {
			// 回收 conn 对象
			if(conn!=null) conn.close();
		}
		
	}
	
	/**
	 * 这里测试的是 CondiParamList 这个条件参数 执行效果如何。
	 * 因为异常的参数 已经在 testQueryEntity1Params 中测试了；所以这里只需要测试正常的条件参数
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void testQueryEntity2CondiList() throws Exception {
		
		// 获取一个 Sqlserver 2016 的链接对象
		Connection conn = DatabasePoolManager.getInstance().getDataPoolByName("unittest_sqlserver2016").getConnection();
		
		try {
			// ========== 在 条件查询中，有 十多个条件。这里每个都跑一次看看。参考 CondiParam.OPT 常量
			
			// 定义 query 方法用的变量。
			Class<Student> cls = Student.class;
			OrderParamList orderList = new OrderParamList();
			PageInfo pageInfo = new PageInfo();
			
			// 开始测试
			CondiParamList condiList1 = new CondiParamList()
											.setDbType(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER) // 不是 mysql 的话，要显示指定数据库类型
											.setEntityClassName(cls)
											.addParam(new CondiParam("stuNo", "S0000003", CondiParam.OPT_EQ));
			// 结果比对
			List<Student> result1 = SqlserverQuery.queryEntity(conn, cls, condiList1, orderList, pageInfo);
			assertTrue(!ListUtil.isEmptyList(result1));
			assertEquals(1, pageInfo.getTotalCount());
			assertEquals(1, result1.size());
			assertEquals("S0000003", result1.get(0).getStuNo());
			
			CondiParamList condiList2= new CondiParamList()
											.setDbType(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER) // 不是 mysql 的话，要显示指定数据库类型
											.setEntityClassName(cls)
											.addParam(new CondiParam("birthDate", LocalDate.parse("1978-05-02"), CondiParam.OPT_GT));
			// 结果比对
			pageInfo = new PageInfo();
			List<Student> result2 = SqlserverQuery.queryEntity(conn, cls, condiList2, orderList, pageInfo);
			assertTrue(!ListUtil.isEmptyList(result2));
			assertEquals(1, pageInfo.getTotalCount());
			assertEquals(1, result2.size());
			assertEquals("S0000005", result2.get(0).getStuNo());
			
			CondiParamList condiList3= new CondiParamList()
											.setDbType(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER) // 不是 mysql 的话，要显示指定数据库类型
											.setEntityClassName(cls)
											.addParam(new CondiParam("birthDate", LocalDate.parse("1978-05-02"), CondiParam.OPT_GTE));
			// 结果比对
			pageInfo = new PageInfo();
			List<Student> result3 = SqlserverQuery.queryEntity(conn, cls, condiList3, orderList, pageInfo);
			assertTrue(!ListUtil.isEmptyList(result3));
			assertEquals(2, pageInfo.getTotalCount());
			assertEquals(2, result3.size());
			assertEquals("S0000002", result3.get(0).getStuNo());
			assertEquals("S0000005", result3.get(1).getStuNo());
			
			CondiParamList condiList4= new CondiParamList()
											.setDbType(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER) // 不是 mysql 的话，要显示指定数据库类型
											.setEntityClassName(cls)
											.addParam(new CondiParam("stuNo", Arrays.asList("S0000003", "S0000005"), CondiParam.OPT_IN));
			// 结果比对
			pageInfo = new PageInfo();
			List<Student> result4 = SqlserverQuery.queryEntity(conn, cls, condiList4, orderList, pageInfo);
			assertTrue(!ListUtil.isEmptyList(result4));
			assertEquals(2, pageInfo.getTotalCount());
			assertEquals(2, result4.size());
			assertEquals("S0000003", result4.get(0).getStuNo());
			assertEquals("S0000005", result4.get(1).getStuNo());
			
			CondiParamList condiList5= new CondiParamList()
											.setDbType(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER) // 不是 mysql 的话，要显示指定数据库类型
											.setEntityClassName(cls)
											.addParam(new CondiParam("stuNo", null, CondiParam.OPT_IS_NOT_NULL));
			// 结果比对
			pageInfo = new PageInfo();
			List<Student> result5 = SqlserverQuery.queryEntity(conn, cls, condiList5, orderList, pageInfo);
			assertTrue(!ListUtil.isEmptyList(result5));
			assertEquals(5, pageInfo.getTotalCount());
			assertEquals(5, result5.size());
			assertEquals("S0000001", result5.get(0).getStuNo());
			assertEquals("S0000002", result5.get(1).getStuNo());
			assertEquals("S0000003", result5.get(2).getStuNo());
			assertEquals("S0000004", result5.get(3).getStuNo());
			assertEquals("S0000005", result5.get(4).getStuNo());
			
			CondiParamList condiList6= new CondiParamList()
											.setDbType(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER) // 不是 mysql 的话，要显示指定数据库类型
											.setEntityClassName(cls)
											.addParam(new CondiParam("stuNo", null, CondiParam.OPT_IS_NULL));
			// 结果比对
			pageInfo = new PageInfo();
			List<Student> result6 = SqlserverQuery.queryEntity(conn, cls, condiList6, orderList, pageInfo);
			assertTrue(ListUtil.isEmptyList(result6)); // is null 条件，则没有满足，返回 0 条记录。
			assertEquals(0, pageInfo.getTotalCount());
			
			CondiParamList condiList7= new CondiParamList()
											.setDbType(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER) // 不是 mysql 的话，要显示指定数据库类型
											.setEntityClassName(cls)
											.addParam(new CondiParam("stuName", "五", CondiParam.OPT_LIKE));
			// 结果比对
			pageInfo = new PageInfo();
			List<Student> result7 = SqlserverQuery.queryEntity(conn, cls, condiList7, orderList, pageInfo);
			assertTrue(!ListUtil.isEmptyList(result7));
			assertEquals(1, pageInfo.getTotalCount());
			assertEquals(1, result7.size());
			assertEquals("S0000003", result7.get(0).getStuNo());
			
			CondiParamList condiList8= new CondiParamList()
											.setDbType(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER) // 不是 mysql 的话，要显示指定数据库类型
											.setEntityClassName(cls)
											.addParam(new CondiParam("stuName", "赵", CondiParam.OPT_LIKE_PRE));
			// 结果比对
			pageInfo = new PageInfo();
			List<Student> result8 = SqlserverQuery.queryEntity(conn, cls, condiList8, orderList, pageInfo);
			assertTrue(!ListUtil.isEmptyList(result8));
			assertEquals(1, pageInfo.getTotalCount());
			assertEquals(1, result8.size());
			assertEquals("S0000004", result8.get(0).getStuNo());
			
			CondiParamList condiList9= new CondiParamList()
											.setDbType(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER) // 不是 mysql 的话，要显示指定数据库类型
											.setEntityClassName(cls)
											.addParam(new CondiParam("stuName", "三", CondiParam.OPT_LIKE_SUF));
			// 结果比对
			pageInfo = new PageInfo();
			List<Student> result9 = SqlserverQuery.queryEntity(conn, cls, condiList9, orderList, pageInfo);
			assertTrue(!ListUtil.isEmptyList(result9));
			assertEquals(1, pageInfo.getTotalCount());
			assertEquals(1, result9.size());
			assertEquals("S0000001", result9.get(0).getStuNo());
			
			CondiParamList condiList10= new CondiParamList()
											.setDbType(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER) // 不是 mysql 的话，要显示指定数据库类型
											.setEntityClassName(cls)
											.addParam(new CondiParam("birthDate", LocalDate.parse("1976-10-01"), CondiParam.OPT_LT));
			// 结果比对
			pageInfo = new PageInfo();
			List<Student> result10 = SqlserverQuery.queryEntity(conn, cls, condiList10, orderList, pageInfo);
			assertTrue(!ListUtil.isEmptyList(result10));
			assertEquals(1, pageInfo.getTotalCount());
			assertEquals(1, result10.size());
			assertEquals("S0000003", result10.get(0).getStuNo());
			
			CondiParamList condiList11= new CondiParamList()
											.setDbType(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER) // 不是 mysql 的话，要显示指定数据库类型
											.setEntityClassName(cls)
											.addParam(new CondiParam("birthDate", LocalDate.parse("1976-10-01"), CondiParam.OPT_LTE));
			// 结果比对
			pageInfo = new PageInfo();
			List<Student> result11 = SqlserverQuery.queryEntity(conn, cls, condiList11, orderList, pageInfo);
			assertTrue(!ListUtil.isEmptyList(result11));
			assertEquals(2, pageInfo.getTotalCount());
			assertEquals(2, result11.size());
			assertEquals("S0000001", result11.get(0).getStuNo());
			assertEquals("S0000003", result11.get(1).getStuNo());
			
			CondiParamList condiList12= new CondiParamList()
											.setDbType(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER) // 不是 mysql 的话，要显示指定数据库类型
											.setEntityClassName(cls)
											.addParam(new CondiParam("stuNo", "S0000003", CondiParam.OPT_NOT_EQ));
			// 结果比对
			pageInfo = new PageInfo();
			List<Student> result12 = SqlserverQuery.queryEntity(conn, cls, condiList12, orderList, pageInfo);
			assertTrue(!ListUtil.isEmptyList(result12));
			assertEquals(4, pageInfo.getTotalCount());
			assertEquals(4, result12.size());
			assertEquals("S0000001", result12.get(0).getStuNo());
			assertEquals("S0000002", result12.get(1).getStuNo());
			assertEquals("S0000004", result12.get(2).getStuNo());
			assertEquals("S0000005", result12.get(3).getStuNo());
			
			// ================== 数据库正则，有些库可能不支持。不支持的库，则不需要测试。
			//                    这里是 SQL server 2016 不支持 regexp_like 函数。等以后 SQL Server 完全兼容正则匹配了再说。
//			CondiParamList condiList13= new CondiParamList()
//											.setDbType(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER) // 不是 mysql 的话，要显示指定数据库类型
//											.setEntityClassName(cls)
//											.addParam(new CondiParam("stuNo", "S0+4", CondiParam.OPT_REGEXP));
//			// 结果比对
//			pageInfo = new PageInfo();
//			List<Student> result13 = SqlserverQuery.queryEntity(conn, cls, condiList13, orderList, pageInfo);
//			assertTrue(!ListUtil.isEmptyList(result13));
//			assertEquals(1, pageInfo.getTotalCount());
//			assertEquals(1, result13.size());
//			assertEquals("S0000004", result13.get(0).getStuNo());
			
			// 最后，再测试一下，多个条件的 and 连接
			CondiParamList condiList14= new CondiParamList()
											.setDbType(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER) // 不是 mysql 的话，要显示指定数据库类型
											.setEntityClassName(cls)
											.addParam(new CondiParam("birthDate", LocalDate.parse("1976-10-01"), CondiParam.OPT_GTE))
											.addParam(new CondiParam("enrollDate", LocalDate.parse("1985-07-01"), CondiParam.OPT_LTE));
			// 结果比对
			pageInfo = new PageInfo();
			List<Student> result14 = SqlserverQuery.queryEntity(conn, cls, condiList14, orderList, pageInfo);
			assertTrue(!ListUtil.isEmptyList(result14));
			assertEquals(3, pageInfo.getTotalCount());
			assertEquals(3, result14.size());
			assertEquals("S0000001", result14.get(0).getStuNo());
			assertEquals("S0000002", result14.get(1).getStuNo());
			assertEquals("S0000004", result14.get(2).getStuNo());
			
		} catch(Exception e) {
			// 把接收到的异常，抛出。
			throw e;
			
		} finally {
			// 回收 conn 对象
			if(conn!=null) conn.close();
		}
		
	}
	
	/**
	 * 这里测试的是 CondiParamList 这个条件参数 中的 条件模板 执行效果如何。
	 * 因为异常的参数 已经在 testQueryEntity1Params 中测试了；所以这里只需要测试正常的条件参数
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void testQueryEntity2CondiListTemplate() throws Exception {
		
		// 获取一个 Sqlserver 2016 的链接对象
		Connection conn = DatabasePoolManager.getInstance().getDataPoolByName("unittest_sqlserver2016").getConnection();
		
		try {
			// ========== 默认条件处理是 and 连接的。但是，当有 or 或者 括号处理，则需要模板。
			
			// 定义 query 方法用的变量。
			Class<Student> cls = Student.class;
			OrderParamList orderList = new OrderParamList();
			PageInfo pageInfo = new PageInfo();
			
			// 开始测试
			
			CondiParamList condiList1 = new CondiParamList()
											.setDbType(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER) // 不是 mysql 的话，要显示指定数据库类型
											.setSqlTemplate(":stu1 or :stu2") // 设置模板
											.setEntityClassName(cls)
											.addParam(new CondiParam("stuNo", "S0000003").setSqlTemplateParamName("stu1"))
											.addParam(new CondiParam("stuNo", "S0000005").setSqlTemplateParamName("stu2"));
			// 结果比对
			pageInfo = new PageInfo();
			List<Student> result1 = SqlserverQuery.queryEntity(conn, cls, condiList1, orderList, pageInfo);
			assertTrue(!ListUtil.isEmptyList(result1));
			assertEquals(2, pageInfo.getTotalCount());
			assertEquals(2, result1.size());
			assertEquals("S0000003", result1.get(0).getStuNo());
			assertEquals("S0000005", result1.get(1).getStuNo());
			
			CondiParamList condiList2 = new CondiParamList()
											.setDbType(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER) // 不是 mysql 的话，要显示指定数据库类型
											.setSqlTemplate("(:stu1 or :stu2) and :date1") // 设置模板
											.setEntityClassName(cls)
											.addParam(new CondiParam("stuNo", "S0000003").setSqlTemplateParamName("stu1"))
											.addParam(new CondiParam("stuNo", "S0000005").setSqlTemplateParamName("stu2"))
											.addParam(
												new CondiParam("birthDate", LocalDate.parse("1976-08-03"), CondiParam.OPT_GT)
													.setSqlTemplateParamName("date1")
											);
			// 结果比对
			pageInfo = new PageInfo();
			List<Student> result2 = SqlserverQuery.queryEntity(conn, cls, condiList2, orderList, pageInfo);
			assertTrue(!ListUtil.isEmptyList(result2));
			assertEquals(1, pageInfo.getTotalCount());
			assertEquals(1, result2.size());
			assertEquals("S0000005", result2.get(0).getStuNo());
			
		} catch(Exception e) {
			// 把接收到的异常，抛出。
			throw e;
			
		} finally {
			// 回收 conn 对象
			if(conn!=null) conn.close();
		}
		
	}
	
	/**
	 * 这里测试的是 OrderParamList 这个排序参数 执行效果如何。
	 * 因为异常的参数 已经在 testQueryEntity1Params 中测试了；所以这里只需要测试正常的条件参数
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void testQueryEntity3OrderList() throws Exception {
		
		// 获取一个 Sqlserver 2016 的链接对象
		Connection conn = DatabasePoolManager.getInstance().getDataPoolByName("unittest_sqlserver2016").getConnection();
		
		try {
			// 这里主要测试 3个 情况：单字段 升序；单字段 降序；多字段 符合 排序
			
			// 定义 query 方法用的变量。
			Class<Student> cls = Student.class;
			CondiParamList condiList = new CondiParamList()
										.setDbType(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER); // 不是 mysql 的话，要显示指定数据库类型;
			PageInfo pageInfo = new PageInfo();
			
			OrderParamList orderList1 = new OrderParamList()
											.setEntityClassName(cls)
											.addParam(new OrderParam("stuNo", OrderParam.OPT_ASC));
			// 结果比对
			pageInfo = new PageInfo();
			List<Student> result1 = SqlserverQuery.queryEntity(conn, cls, condiList, orderList1, pageInfo);
			assertTrue(!ListUtil.isEmptyList(result1));
			assertEquals(5, pageInfo.getTotalCount());
			assertEquals(5, result1.size());
			assertEquals("S0000001", result1.get(0).getStuNo());
			assertEquals("S0000002", result1.get(1).getStuNo());
			assertEquals("S0000003", result1.get(2).getStuNo());
			assertEquals("S0000004", result1.get(3).getStuNo());
			assertEquals("S0000005", result1.get(4).getStuNo());
			
			OrderParamList orderList2 = new OrderParamList()
											.setEntityClassName(cls)
											.addParam(new OrderParam("stuNo", OrderParam.OPT_DESC));
			// 结果比对
			pageInfo = new PageInfo();
			List<Student> result2 = SqlserverQuery.queryEntity(conn, cls, condiList, orderList2, pageInfo);
			assertTrue(!ListUtil.isEmptyList(result2));
			assertEquals(5, pageInfo.getTotalCount());
			assertEquals(5, result2.size());
			assertEquals("S0000005", result2.get(0).getStuNo());
			assertEquals("S0000004", result2.get(1).getStuNo());
			assertEquals("S0000003", result2.get(2).getStuNo());
			assertEquals("S0000002", result2.get(3).getStuNo());
			assertEquals("S0000001", result2.get(4).getStuNo());
			
			OrderParamList orderList3 = new OrderParamList()
											.setEntityClassName(cls)
											.addParam(new OrderParam("gender", OrderParam.OPT_ASC)) // 按性别升序，并且按学号降序
											.addParam(new OrderParam("stuNo", OrderParam.OPT_DESC));
			// 结果比对
			pageInfo = new PageInfo();
			List<Student> result3 = SqlserverQuery.queryEntity(conn, cls, condiList, orderList3, pageInfo);
			assertTrue(!ListUtil.isEmptyList(result3));
			assertEquals(5, pageInfo.getTotalCount());
			assertEquals(5, result3.size());
			assertEquals("S0000004", result3.get(0).getStuNo());
			assertEquals("S0000002", result3.get(1).getStuNo());
			assertEquals("S0000005", result3.get(2).getStuNo());
			assertEquals("S0000003", result3.get(3).getStuNo());
			assertEquals("S0000001", result3.get(4).getStuNo());
			
		} catch(Exception e) {
			// 把接收到的异常，抛出。
			throw e;
			
		} finally {
			// 回收 conn 对象
			if(conn!=null) conn.close();
		}
		
	}
	
	/**
	 * 这里测试的是 PageInfo 这个分页参数 执行效果如何。
	 * 因为异常的参数 已经在 testQueryEntity1Params 中测试了；所以这里只需要测试正常的条件参数
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void testQueryEntity4PageInfo() throws Exception {
		
		// 获取一个 Sqlserver 2016 的链接对象
		Connection conn = DatabasePoolManager.getInstance().getDataPoolByName("unittest_sqlserver2016").getConnection();
		
		try {
			// 测试不同的 分页大小，看看结果是否正常
			
			// 定义 query 方法用的变量。
			Class<Student> cls = Student.class;
			CondiParamList condiList = new CondiParamList()
										.setDbType(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER); // 不是 mysql 的话，要显示指定数据库类型;
			OrderParamList orderList = new OrderParamList();
			
			// ======================================== 测试 分页数为 -1，观察分页是否正常（如果数值小于1，不会设置进去，等于默认值）
			PageInfo pageInfoErr1 = new PageInfo(1, -1);
			
			// 结果比对
			List<Student> resultErr1P1 = SqlserverQuery.queryEntity(conn, cls, condiList, orderList, pageInfoErr1);
			assertTrue(!ListUtil.isEmptyList(resultErr1P1));
			assertEquals(5, pageInfoErr1.getTotalCount()); // 共有5条记录
			assertEquals(1, pageInfoErr1.getTotalPage());  // 共有1页
			assertEquals(1, pageInfoErr1.getPageNum());    // 页码 1
			assertEquals(20, pageInfoErr1.getPageSize());  // 分页大小 20
			assertEquals(5, resultErr1P1.size());          // 分页后，第1页数据为 5条
			assertEquals("S0000001", resultErr1P1.get(0).getStuNo());
			
			// ======================================== 测试 分页数为 0，观察分页是否正常（如果数值小于1，不会设置进去，等于默认值）
			PageInfo pageInfoErr2 = new PageInfo(1, 0);
			
			// 结果比对
			List<Student> resultErr2P1 = SqlserverQuery.queryEntity(conn, cls, condiList, orderList, pageInfoErr2);
			assertTrue(!ListUtil.isEmptyList(resultErr2P1));
			assertEquals(5, pageInfoErr2.getTotalCount()); // 共有5条记录
			assertEquals(1, pageInfoErr2.getTotalPage());  // 共有1页
			assertEquals(1, pageInfoErr2.getPageNum());    // 页码 1
			assertEquals(20, pageInfoErr2.getPageSize());  // 分页大小 20
			assertEquals(5, resultErr2P1.size());          // 分页后，第1页数据为 5条
			assertEquals("S0000001", resultErr2P1.get(0).getStuNo());
			
			// ======================================== 测试 页码为 -1，观察分页是否正常（如果数值小于1，不会设置进去，等于默认值）
			PageInfo pageInfoErr3 = new PageInfo(-1, 20);
			
			// 结果比对
			List<Student> resultErr3P1 = SqlserverQuery.queryEntity(conn, cls, condiList, orderList, pageInfoErr3);
			assertTrue(!ListUtil.isEmptyList(resultErr3P1));
			assertEquals(5, pageInfoErr3.getTotalCount()); // 共有5条记录
			assertEquals(1, pageInfoErr3.getTotalPage());  // 共有1页
			assertEquals(1, pageInfoErr3.getPageNum());    // 页码 1
			assertEquals(20, pageInfoErr3.getPageSize());  // 分页大小 20
			assertEquals(5, resultErr3P1.size());          // 分页后，第1页数据为 5条
			assertEquals("S0000001", resultErr3P1.get(0).getStuNo());
			
			// ======================================== 测试 页码为 0，观察分页是否正常（如果数值小于1，不会设置进去，等于默认值）
			PageInfo pageInfoErr4 = new PageInfo(0, 20);
			
			// 结果比对
			List<Student> resultErr4P1 = SqlserverQuery.queryEntity(conn, cls, condiList, orderList, pageInfoErr4);
			assertTrue(!ListUtil.isEmptyList(resultErr4P1));
			assertEquals(5, pageInfoErr4.getTotalCount()); // 共有5条记录
			assertEquals(1, pageInfoErr4.getTotalPage());  // 共有1页
			assertEquals(1, pageInfoErr4.getPageNum());    // 页码 1
			assertEquals(20, pageInfoErr4.getPageSize());  // 分页大小 20
			assertEquals(5, resultErr4P1.size());          // 分页后，第1页数据为 5条
			assertEquals("S0000001", resultErr4P1.get(0).getStuNo());
			
			// ======================================== 测试 1条数据一页，观察分页是否正常
			PageInfo pageInfo1 = new PageInfo(1, 1);
			
			// 结果比对
			List<Student> result1P1 = SqlserverQuery.queryEntity(conn, cls, condiList, orderList, pageInfo1);
			assertTrue(!ListUtil.isEmptyList(result1P1));
			assertEquals(5, pageInfo1.getTotalCount()); // 共有5条记录
			assertEquals(5, pageInfo1.getTotalPage());  // 共有5页
			assertEquals(1, result1P1.size());          // 分页后，第1页数据为 1条
			assertEquals("S0000001", result1P1.get(0).getStuNo());
			// 查第2页
			pageInfo1 = new PageInfo(2, 1);
			List<Student> result1P2 = SqlserverQuery.queryEntity(conn, cls, condiList, orderList, pageInfo1);
			assertTrue(!ListUtil.isEmptyList(result1P2));
			assertEquals(5, pageInfo1.getTotalCount()); // 共有5条记录
			assertEquals(5, pageInfo1.getTotalPage());  // 共有5页
			assertEquals(1, result1P2.size());          // 分页后，第2页数据为 1条
			assertEquals("S0000002", result1P2.get(0).getStuNo());
			
			// ======================================== 测试 2条数据一页，观察分页数据是否正常
			PageInfo pageInfo2 = new PageInfo(1, 2);
			
			// 结果比对
			List<Student> result2P1 = SqlserverQuery.queryEntity(conn, cls, condiList, orderList, pageInfo2);
			assertTrue(!ListUtil.isEmptyList(result2P1));
			assertEquals(5, pageInfo2.getTotalCount()); // 共有5条记录
			assertEquals(3, pageInfo2.getTotalPage());  // 共有3页
			assertEquals(2, result2P1.size());          // 分页后，第1页数据为 2条
			assertEquals("S0000001", result2P1.get(0).getStuNo());
			assertEquals("S0000002", result2P1.get(1).getStuNo());
			// 查第2页
			pageInfo2 = new PageInfo(2, 2);
			List<Student> result2P2 = SqlserverQuery.queryEntity(conn, cls, condiList, orderList, pageInfo2);
			assertTrue(!ListUtil.isEmptyList(result2P2));
			assertEquals(5, pageInfo2.getTotalCount()); // 共有5条记录
			assertEquals(3, pageInfo2.getTotalPage());  // 共有5页
			assertEquals(2, result2P2.size());          // 分页后，第2页数据为 2条
			assertEquals("S0000003", result2P2.get(0).getStuNo());
			assertEquals("S0000004", result2P2.get(1).getStuNo());
			
			// ======================================== 测试 3条数据一页，观察分页数据是否正常
			PageInfo pageInfo3 = new PageInfo(1, 3);
			
			// 结果比对
			List<Student> result3P1 = SqlserverQuery.queryEntity(conn, cls, condiList, orderList, pageInfo3);
			assertTrue(!ListUtil.isEmptyList(result3P1));
			assertEquals(5, pageInfo3.getTotalCount()); // 共有5条记录
			assertEquals(2, pageInfo3.getTotalPage());  // 共有2页
			assertEquals(3, result3P1.size());          // 分页后，第1页数据为 3条
			assertEquals("S0000001", result3P1.get(0).getStuNo());
			assertEquals("S0000002", result3P1.get(1).getStuNo());
			assertEquals("S0000003", result3P1.get(2).getStuNo());
			// 查第2页
			pageInfo3 = new PageInfo(2, 3);
			List<Student> result3P2 = SqlserverQuery.queryEntity(conn, cls, condiList, orderList, pageInfo3);
			assertTrue(!ListUtil.isEmptyList(result3P2));
			assertEquals(5, pageInfo3.getTotalCount()); // 共有5条记录
			assertEquals(2, pageInfo3.getTotalPage());  // 共有2页
			assertEquals(2, result3P2.size());          // 分页后，第2页数据为 2条
			assertEquals("S0000004", result3P2.get(0).getStuNo());
			assertEquals("S0000005", result3P2.get(1).getStuNo());
			
			// ======================================== 测试 4条数据一页，观察分页数据是否正常
			PageInfo pageInfo4 = new PageInfo(1, 4);
			
			// 结果比对
			List<Student> result4P1 = SqlserverQuery.queryEntity(conn, cls, condiList, orderList, pageInfo4);
			assertTrue(!ListUtil.isEmptyList(result4P1));
			assertEquals(5, pageInfo4.getTotalCount()); // 共有5条记录
			assertEquals(2, pageInfo4.getTotalPage());  // 共有2页
			assertEquals(4, result4P1.size());          // 分页后，第1页数据为 4条
			assertEquals("S0000001", result4P1.get(0).getStuNo());
			assertEquals("S0000002", result4P1.get(1).getStuNo());
			assertEquals("S0000003", result4P1.get(2).getStuNo());
			assertEquals("S0000004", result4P1.get(3).getStuNo());
			// 查第2页
			pageInfo4 = new PageInfo(2, 4);
			List<Student> result4P2 = SqlserverQuery.queryEntity(conn, cls, condiList, orderList, pageInfo4);
			assertTrue(!ListUtil.isEmptyList(result4P2));
			assertEquals(5, pageInfo4.getTotalCount()); // 共有5条记录
			assertEquals(2, pageInfo4.getTotalPage());  // 共有2页
			assertEquals(1, result4P2.size());          // 分页后，第2页数据为 1条
			assertEquals("S0000005", result4P2.get(0).getStuNo());
			
			// ======================================== 测试 5条数据一页，观察分页数据是否正常（分页大小大于 5，已经超出数据总量，等于默认情况）
			PageInfo pageInfo5 = new PageInfo(1, 5);
			
			// 结果比对
			List<Student> result5P1 = SqlserverQuery.queryEntity(conn, cls, condiList, orderList, pageInfo5);
			assertTrue(!ListUtil.isEmptyList(result5P1));
			assertEquals(5, pageInfo5.getTotalCount()); // 共有5条记录
			assertEquals(1, pageInfo5.getTotalPage());  // 共有2页
			assertEquals(5, result5P1.size());          // 分页后，第1页数据为 5条
			assertEquals("S0000001", result5P1.get(0).getStuNo());
			assertEquals("S0000002", result5P1.get(1).getStuNo());
			assertEquals("S0000003", result5P1.get(2).getStuNo());
			assertEquals("S0000004", result5P1.get(3).getStuNo());
			assertEquals("S0000005", result5P1.get(4).getStuNo());
			// 查第2页
			pageInfo5 = new PageInfo(2, 5);
			List<Student> result5P2 = SqlserverQuery.queryEntity(conn, cls, condiList, orderList, pageInfo5);
			assertTrue(ListUtil.isEmptyList(result5P2)); // 没有第2页
			
			
		} catch(Exception e) {
			// 把接收到的异常，抛出。
			throw e;
			
		} finally {
			// 回收 conn 对象
			if(conn!=null) conn.close();
		}
		
	}
	
	/**
	 * 这里测试的是 不同的返回结果。我们需要校验每一个结果的正确性。测试的是 不同 实体类的 查询结果
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void testQueryEntity5Results() throws Exception {
		
		// 获取一个 Sqlserver 2016 的链接对象
		Connection conn = DatabasePoolManager.getInstance().getDataPoolByName("unittest_sqlserver2016").getConnection();
		
		try {
			// 这里测试的是 不同 实体类的 查询结果
			CondiParamList condiList1 = new CondiParamList()
											.setDbType(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER) // 不是 mysql 的话，要显示指定数据库类型
											.setEntityClassName(Student.class)
											.addParam(new CondiParam("stuNo", "S0000003"));
			OrderParamList orderList1 = new OrderParamList();
			PageInfo pageInfo1 = new PageInfo();
			
			// 查询 Student 表，并进行数据比对
			List<Student> result1 = SqlserverQuery.queryEntity(conn, Student.class, condiList1, orderList1, pageInfo1);
			// 比对结果
			assertTrue(!ListUtil.isEmptyList(result1));
			assertEquals(1, result1.size());
			assertEquals(1, pageInfo1.getTotalCount());
			assertEquals(1, pageInfo1.getTotalPage());
			assertEquals(1, pageInfo1.getPageNum());
			Student s1 = result1.get(0);
			assertEquals("S0000003", s1.getStuNo());
			assertEquals("王五", s1.getStuName());
			assertEquals(LocalDate.parse("1976-08-03"), s1.getBirthDate());
			assertEquals(LocalDate.parse("1983-07-01"), s1.getEnrollDate());
			assertEquals("M", s1.getGender());
			assertEquals("法国巴黎", s1.getAddress());
			assertEquals("54554545544", s1.getTel());
			assertEquals("ADMIN00001", s1.getCreateUser());
			assertNotNull(s1.getCreateTime()); // 创建时间不为空，
			assertTrue(LocalDateTime.now().isAfter(s1.getCreateTime()));  // 创建时间比当前早
			
			// =========================================================
			
			CondiParamList condiList2 = new CondiParamList()
								.setDbType(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER) // 不是 mysql 的话，要显示指定数据库类型
								.setEntityClassName(VStudent.class)
								.addParam(new CondiParam("stuNo", "S0000003"));
			OrderParamList orderList2 = new OrderParamList();
			PageInfo pageInfo2 = new PageInfo();
			
			// 查询 VStudent 视图，并进行数据比对
			List<VStudent> result2 = SqlserverQuery.queryEntity(conn, VStudent.class, condiList2, orderList2, pageInfo2);
			// 比对结果
			assertTrue(!ListUtil.isEmptyList(result2));
			assertEquals(1, result2.size());
			assertEquals(1, pageInfo2.getTotalCount());
			assertEquals(1, pageInfo2.getTotalPage());
			assertEquals(1, pageInfo2.getPageNum());
			VStudent s2 = result2.get(0);
			assertEquals("S0000003", s2.getStuNo());
			assertEquals("王五", s2.getStuName());
			assertEquals(LocalDate.parse("1976-08-03"), s2.getBirthDate());
			assertEquals(ChronoUnit.YEARS.between(s2.getBirthDate(), LocalDate.now()), s2.getAge());   // 年龄是根据出生日期，计算出来的。截取整数
			assertEquals(LocalDate.parse("1983-07-01"), s2.getEnrollDate());
			assertEquals(ChronoUnit.YEARS.between(s2.getEnrollDate(), LocalDate.now()), s2.getGrade()); // 级别是根据入学日期，计算出来的。截取整数
			assertEquals("男", s2.getGender());
			assertEquals("法国巴黎", s2.getAddress());
			assertEquals("54554545544", s2.getTel());
			assertEquals("ADMIN00001", s2.getCreateUser());
			assertNotNull(s2.getCreateTime()); // 创建时间不为空，
			assertTrue(LocalDateTime.now().isAfter(s2.getCreateTime()));  // 创建时间比当前早
			
		} catch(Exception e) {
			// 把接收到的异常，抛出。
			throw e;
			
		} finally {
			// 回收 conn 对象
			if(conn!=null) conn.close();
		}
		
	}
	
}
