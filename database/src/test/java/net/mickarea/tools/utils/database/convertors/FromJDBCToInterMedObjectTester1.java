/******************************************************************************************************

This file "FromJDBCToInterMedObjectTester1.java" is part of project "pdc-common-database" , which is belong to Michael Pang (It's Me).
In my license, all codes can be shared free of charge. 
However, if it is used for commercial purposes, I need to be notified.
Here is my email "pangdongcan@live.com"

Copyright (c) 2022 - 2026 Michael Pang.

*******************************************************************************************************/
package net.mickarea.tools.utils.database.convertors;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.regex.Pattern;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.mickarea.tools.db.checkers.IDBConnectionChecker;
import net.mickarea.tools.db.checkers.impl.MSSQLServerConnectionChecker;
import net.mickarea.tools.db.checkers.impl.MySQL8ConnectionChecker;
import net.mickarea.tools.db.checkers.impl.Oracle11ConnectionChecker;
import net.mickarea.tools.models.DatabasePoolManager;
import net.mickarea.tools.utils.PatternUtil;
import net.mickarea.tools.utils.Stdout;

/**
 * 这是关于转换器 FromJDBCToInterMedObject 的单元测试。
 * <p>这里只是简单测试下 convert方法 能否顺利转换，以及异常参数是由有处理。完整的测试，交给 LoadSimpleDBData 这个方法的测试类。</p>
 * @author Michael Pang (Dongcan Pang)
 * @since 2026年12月18日
 */
public class FromJDBCToInterMedObjectTester1 {

	/**
	 * 在执行数据库测试前，先验证下数据库是否可以连接。如果数据库没有配置，则不需要测试这块了
	 * @throws Exception 任何可能的异常
	 */
	@BeforeAll
	public static void beforeAll() throws Exception {
		
		// mysql 8 连通性测试
		IDBConnectionChecker mysql8Checker = new MySQL8ConnectionChecker();
		assertTrue(mysql8Checker.check(), "MySQL 8 数据库测试不满足条件，无法连接数据库");
		Stdout.mylogger.debug("MySQL 8 数据库连接测试，通过！");
		
		// oracle 11 连通性测试
		IDBConnectionChecker oracle11Checker = new Oracle11ConnectionChecker();
		assertTrue(oracle11Checker.check(), "Oracle 11 数据库测试不满足条件，无法连接数据库");
		Stdout.mylogger.debug("Oracle 11 数据库连接测试，通过！");
		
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
	 * 这里测试的是 异常的入参
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void test1ErrParam() throws Exception {
		
		// 因为需要连接数据库，所以要保证连接相关对象的资源能释放
		Connection conn = null;
		Statement stmt = null;
		ResultSet rs = null;
		try {
			// 对于合规的 ResultSet 创建稍微麻烦些。
			conn = DatabasePoolManager.getInstance().getDataPoolByName("unittest_mysql8").getConnection();
			stmt = conn.createStatement();
			boolean queryOk = stmt.execute("select 1 as test_data");
			if(!queryOk) throw new Exception("执行 sql 语句没有返回值。请检查！");
			rs = stmt.getResultSet();
			
			// 这里要确保 rs 不为 null，也没有关闭
			assertNotNull(rs);
			assertTrue(!rs.isClosed());
			
			// 指针移动，然后才能获取数据
			assertTrue(rs.next());
			
			// 测试用的 rs
			final ResultSet testRs = rs;
			
			// 首先是 colIndex 异常
			
			Exception err1 = assertThrows(Exception.class, ()->{ FromJDBCToInterMedObject.convert(testRs, 0); });
			Stdout.pl(err1.getMessage());
			assertTrue(err1.getMessage().contains("colIndex should"));
			
			Exception err2 = assertThrows(Exception.class, ()->{ FromJDBCToInterMedObject.convert(testRs, -1); });
			Stdout.pl(err2.getMessage());
			assertTrue(err2.getMessage().contains("colIndex should"));
			
			Exception err3 = assertThrows(Exception.class, ()->{ FromJDBCToInterMedObject.convert(testRs, 100); });
			Stdout.pl(err3.getMessage());
			assertTrue(err3.getMessage().contains("colIndex should"));
			
			// 然后是 ResultSet 异常
			Exception err4 = assertThrows(Exception.class, ()->{ FromJDBCToInterMedObject.convert(null, 1); });
			Stdout.pl(err4.getMessage());
			assertTrue(err4.getMessage().contains("rs may be null or closed"));
			
			testRs.close(); // 关闭 ResultSet，再测试
			
			Exception err5 = assertThrows(Exception.class, ()->{ FromJDBCToInterMedObject.convert(testRs, 1); });
			Stdout.pl(err5.getMessage());
			assertTrue(err5.getMessage().contains("rs may be null or closed"));
			
			// ================== 这里再做一次 正确的测试
			if(rs!=null) rs.close();
			boolean queryOk2 = stmt.execute("select 1 as test_data");
			if(!queryOk2) throw new Exception("执行 sql 语句没有返回值。请检查！");
			rs = stmt.getResultSet();
			
			// 这里要确保 rs 不为 null，也没有关闭
			assertNotNull(rs);
			assertTrue(!rs.isClosed());
			
			// 指针移动，然后才能获取数据
			assertTrue(rs.next());
			
			// 提取测试用的数据：1
			Object testData = FromJDBCToInterMedObject.convert(rs, 1);
			// 中间存储数据，对于数字信息，使用 BigDecimal
			assertEquals(BigDecimal.class, testData.getClass());
			// 数据转成 int ，再判断是否为 1
			assertEquals(1, ((BigDecimal)testData).intValue());
			
		} catch(Exception e) {
			// 把接收到的异常全部抛出，方便外部知道 发生了什么异常。
			throw e;
			
		} finally {
			// 资源回收
			if(rs!=null) { try { rs.close(); } catch (Exception e) {} rs = null; }
			if(stmt!=null) { try { stmt.close(); } catch (Exception e) {} stmt = null; }
			if(conn!=null) { try { conn.close(); } catch (Exception e) {} conn = null; }
		}
		
	}
	
	/**
	 * 这里测试的是 mysql 的数据
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void test2Mysql8() throws Exception {
		
		// 因为需要连接数据库，所以要保证连接相关对象的资源能释放
		Connection conn = null;
		Statement stmt = null;
		ResultSet rs = null;
		try {
			// 对于合规的 ResultSet 创建稍微麻烦些。
			conn = DatabasePoolManager.getInstance().getDataPoolByName("unittest_mysql8").getConnection();
			stmt = conn.createStatement();
			boolean queryOk = stmt.execute(
				"select 1 as num_1, 'AAA' as str_1, date '2012-10-23' as date_1, null as null_1, 0xFFFF as blob_1");
			if(!queryOk) throw new Exception("执行 sql 语句没有返回值。请检查！");
			rs = stmt.getResultSet();
			
			// 这里要确保 rs 不为 null，也没有关闭
			assertNotNull(rs);
			assertTrue(!rs.isClosed());
			
			// 指针移动，然后才能获取数据
			assertTrue(rs.next());
			
			// 开始检测 中间结果 是否与预想一致
			Object testData1 = FromJDBCToInterMedObject.convert(rs, 1); // num_1 数字 中间存储为 BigDecimal
			assertEquals(BigDecimal.class, testData1.getClass());
			assertEquals(1, ((BigDecimal)testData1).intValue());
			
			Object testData2 = FromJDBCToInterMedObject.convert(rs, 2); // str_1 字符串 中间存储为 String
			assertEquals(String.class, testData2.getClass());
			assertEquals("AAA", ((String)testData2));
			
			Object testData3 = FromJDBCToInterMedObject.convert(rs, 3); // date_1 时间 中间存储为 Instant
			assertEquals(Instant.class, testData3.getClass());
			assertEquals(LocalDate.parse("2012-10-23"), LocalDateTime.ofInstant((Instant)testData3, ZoneId.systemDefault())
																	.toLocalDate());
			
			Object testData4 = FromJDBCToInterMedObject.convert(rs, 4); // null_1 null值
			assertNull(testData4);
			
			Object testData5 = FromJDBCToInterMedObject.convert(rs, 5); // blob_1 大字段 中间存储为 byte[] 数组
			assertEquals(byte[].class, testData5.getClass());
			byte[] expByteArr = {(byte)0xFF, (byte)0xFF};
			assertArrayEquals(expByteArr, (byte[])testData5);
			
		} catch(Exception e) {
			// 把接收到的异常全部抛出，方便外部知道 发生了什么异常。
			throw e;
			
		} finally {
			// 资源回收
			if(rs!=null) { try { rs.close(); } catch (Exception e) {} rs = null; }
			if(stmt!=null) { try { stmt.close(); } catch (Exception e) {} stmt = null; }
			if(conn!=null) { try { conn.close(); } catch (Exception e) {} conn = null; }
		}
		
	}
	
	/**
	 * 这里测试的是 oracle 的数据
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void test3Oracle11() throws Exception {
		
		// 因为需要连接数据库，所以要保证连接相关对象的资源能释放
		Connection conn = null;
		Statement stmt = null;
		ResultSet rs = null;
		try {
			// 对于合规的 ResultSet 创建稍微麻烦些。
			conn = DatabasePoolManager.getInstance().getDataPoolByName("unittest_oracle11").getConnection();
			stmt = conn.createStatement();
			boolean queryOk = stmt.execute(
			"select 1 as num_1, 'AAA' as str_1, date '2012-10-23' as date_1, "
			+ "timestamp '2022-05-13 12:45:22.123456' as time_1 , null as null_1, HEXTORAW('FFFF') as blob_1, "
			+ "to_clob('aaa') as clob_1, to_nclob('测试1') nclob_1, rowid as rowid_1 from dual");
			if(!queryOk) throw new Exception("执行 sql 语句没有返回值。请检查！");
			rs = stmt.getResultSet();
			
			// 这里要确保 rs 不为 null，也没有关闭
			assertNotNull(rs);
			assertTrue(!rs.isClosed());
			
			// 指针移动，然后才能获取数据
			assertTrue(rs.next());
			
			// 开始检测 中间结果 是否与预想一致
			Object testData1 = FromJDBCToInterMedObject.convert(rs, 1); // num_1 数字 中间存储为 BigDecimal
			assertEquals(BigDecimal.class, testData1.getClass());
			assertEquals(1, ((BigDecimal)testData1).intValue());
			
			Object testData2 = FromJDBCToInterMedObject.convert(rs, 2); // str_1 字符串 存储为 String
			assertEquals(String.class, testData2.getClass());
			assertEquals("AAA", ((String)testData2));
			
			Object testData3 = FromJDBCToInterMedObject.convert(rs, 3); // date_1 存储为 Instant
			assertEquals(Instant.class, testData3.getClass());
			assertEquals(LocalDate.parse("2012-10-23"), LocalDateTime.ofInstant((Instant)testData3, ZoneId.systemDefault())
																	.toLocalDate());
			
			Object testData4 = FromJDBCToInterMedObject.convert(rs, 4); // time_1 存储为 Instant
			assertEquals(Instant.class, testData4.getClass());
			assertEquals(LocalDateTime.parse("2022-05-13T12:45:22.123456"), LocalDateTime.ofInstant((Instant)testData4, ZoneId.systemDefault()));
			
			Object testData5 = FromJDBCToInterMedObject.convert(rs, 5); // null_1 存储为 null
			assertNull(testData5);
			
			Object testData6 = FromJDBCToInterMedObject.convert(rs, 6); // blob_1 存储为 byte[]
			assertEquals(byte[].class, testData6.getClass());
			byte[] expByteArr = {(byte)0xFF, (byte)0xFF};
			assertArrayEquals(expByteArr, (byte[])testData6);
			
			Object testData7 = FromJDBCToInterMedObject.convert(rs, 7); // clob_1 存储为 String
			assertEquals(String.class, testData7.getClass());
			assertEquals("aaa", ((String)testData7));
			
			Object testData8 = FromJDBCToInterMedObject.convert(rs, 8); // nclob_1 存储为 String
			assertEquals(String.class, testData8.getClass());
			assertEquals("测试1", ((String)testData8));
			
			Object testData9 = FromJDBCToInterMedObject.convert(rs, 9); // rowid_1 存储为 String
			assertEquals(String.class, testData9.getClass());
			assertTrue(PatternUtil.matches("[a-z0-9]+", (String)testData9, Pattern.CASE_INSENSITIVE)); // rowid 不是一个固定值，只能判断组成规则
			
		} catch(Exception e) {
			// 把接收到的异常全部抛出，方便外部知道 发生了什么异常。
			throw e;
			
		} finally {
			// 资源回收
			if(rs!=null) { try { rs.close(); } catch (Exception e) {} rs = null; }
			if(stmt!=null) { try { stmt.close(); } catch (Exception e) {} stmt = null; }
			if(conn!=null) { try { conn.close(); } catch (Exception e) {} conn = null; }
		}
		
	}
	
	/**
	 * 这里测试的是 sql server 的数据
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void test4SQLServer2016() throws Exception {
		
		// 因为需要连接数据库，所以要保证连接相关对象的资源能释放
		Connection conn = null;
		Statement stmt = null;
		ResultSet rs = null;
		try {
			// 对于合规的 ResultSet 创建稍微麻烦些。
			conn = DatabasePoolManager.getInstance().getDataPoolByName("unittest_sqlserver2016").getConnection();
			stmt = conn.createStatement();
			boolean queryOk = stmt.execute(
			"select 1 as num_1, 'AAA' as str_1, "
			+ "CONVERT(date,'2012-10-23') as date_1, convert(datetime2(6), '2025-5-6T15:45:22.123456') as time_1, "
			+ "null as null_1, CONVERT(varbinary(2),'FFFF', 2) as blob_1");
			if(!queryOk) throw new Exception("执行 sql 语句没有返回值。请检查！");
			rs = stmt.getResultSet();
			
			// 这里要确保 rs 不为 null，也没有关闭
			assertNotNull(rs);
			assertTrue(!rs.isClosed());
			
			// 指针移动，然后才能获取数据
			assertTrue(rs.next());
			
			// 开始检测 中间结果 是否与预想一致
			Object testData1 = FromJDBCToInterMedObject.convert(rs, 1); // num_1 数字 中间存储为 BigDecimal
			assertEquals(BigDecimal.class, testData1.getClass());
			assertEquals(1, ((BigDecimal)testData1).intValue());
			
			Object testData2 = FromJDBCToInterMedObject.convert(rs, 2); // str_1 存储为 String
			assertEquals(String.class, testData2.getClass());
			assertEquals("AAA", ((String)testData2));
			
			Object testData3 = FromJDBCToInterMedObject.convert(rs, 3); // date_1 存储为 Instant
			assertEquals(Instant.class, testData3.getClass());
			assertEquals(LocalDate.parse("2012-10-23"), LocalDateTime.ofInstant((Instant)testData3, ZoneId.systemDefault())
																	.toLocalDate());
			
			Object testData4 = FromJDBCToInterMedObject.convert(rs, 4); // time_1 存储为 Instant
			assertEquals(Instant.class, testData4.getClass());
			assertEquals(LocalDateTime.parse("2025-05-06T15:45:22.123456"), LocalDateTime.ofInstant((Instant)testData4, ZoneId.systemDefault()));
			
			Object testData5 = FromJDBCToInterMedObject.convert(rs, 5); // null_1 存储为 null
			assertNull(testData5);
			
			Object testData6 = FromJDBCToInterMedObject.convert(rs, 6); // blob_1 存储为 byte[]
			assertEquals(byte[].class, testData6.getClass());
			byte[] expByteArr = {(byte)0xFF, (byte)0xFF};
			assertArrayEquals(expByteArr, (byte[])testData6);
			
		} catch(Exception e) {
			// 把接收到的异常全部抛出，方便外部知道 发生了什么异常。
			throw e;
			
		} finally {
			// 资源回收
			if(rs!=null) { try { rs.close(); } catch (Exception e) {} rs = null; }
			if(stmt!=null) { try { stmt.close(); } catch (Exception e) {} stmt = null; }
			if(conn!=null) { try { conn.close(); } catch (Exception e) {} conn = null; }
		}
		
	}
}
