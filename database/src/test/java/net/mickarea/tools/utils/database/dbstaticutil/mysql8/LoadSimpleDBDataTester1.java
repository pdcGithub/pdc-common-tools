/******************************************************************************************************

This file "LoadSimpleDBDataTester1.java" is part of project "pdc-common-database" , which is belong to Michael Pang (It's Me).
In my license, all codes can be shared free of charge. 
However, if it is used for commercial purposes, I need to be notified.
Here is my email "pangdongcan@live.com"

Copyright (c) 2022 - 2026 Michael Pang.

*******************************************************************************************************/
package net.mickarea.tools.utils.database.dbstaticutil.mysql8;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.io.WKBReader;
import org.locationtech.jts.io.WKTReader;

import net.mickarea.tools.db.checkers.IDBConnectionChecker;
import net.mickarea.tools.db.checkers.impl.MySQL8ConnectionChecker;
import net.mickarea.tools.models.DatabasePoolManager;
import net.mickarea.tools.models.SimpleDBData;
import net.mickarea.tools.utils.PatternUtil;
import net.mickarea.tools.utils.Stdout;
import net.mickarea.tools.utils.StrUtil;
import net.mickarea.tools.utils.database.DBStaticUtil;

/**
 * 这是 DBStaticUtil 类中的 loadSimpleDBData 方法测试。另外，这里是 MySQL 8 数据库。
 * @author Michael Pang (Dongcan Pang)
 * @since 2026年12月14日
 */
public class LoadSimpleDBDataTester1 {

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
	 * 这里测试的是一些不符合要求的参数
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void testErrParams() throws Exception {
		
		// 因为需要连接数据库，所以要保证连接相关对象的资源能释放
		Connection conn = null;
		Statement stmt = null;
		ResultSet rs = null;
		try {
			// 创建 SimpleDBData
			SimpleDBData sdbNull = null;
			SimpleDBData sdb1 = new SimpleDBData();
			// 创建 ResultSet
			ResultSet rsNull = null;
			// 对于合规的 ResultSet 创建稍微麻烦些。
			conn = DatabasePoolManager.getInstance().getDataPoolByName("unittest_mysql8").getConnection();
			stmt = conn.createStatement();
			boolean queryOk = stmt.execute("select 1 as test_data");
			if(!queryOk) throw new Exception("执行 sql 语句没有返回值。请检查！");
			rs = stmt.getResultSet();
			
			// ========= 首先，测试 null 值。因为入参为 null 会影响后续处理，这里应该跳过不处理。
			DBStaticUtil.loadSimpleDBData(sdbNull, rs);
			DBStaticUtil.loadSimpleDBData(sdb1, rsNull);
			// 检测 sdb1 有没有错误赋值
			assertEquals(null, sdb1.getColumnClassName());
			assertEquals(null, sdb1.getColumnName());
			assertEquals(null, sdb1.getColumnTypeName());
			assertEquals(null, sdb1.getData());
			assertTrue(StrUtil.isEmptyString(sdb1.getResponseInfo()));
			assertEquals(DBStaticUtil.OK, sdb1.getResponseStatus());
			
			// ========= 然后，测试一个正常的参数。这里会识别到结果。返回的列长度为 1
			DBStaticUtil.loadSimpleDBData(sdb1, rs);
			// 检测 sdb 结果
			assertEquals(1, sdb1.getColumnClassName().size());
			assertEquals(1, sdb1.getColumnName().size());
			assertEquals(1, sdb1.getColumnTypeName().size());
			assertEquals(1, sdb1.getData().length);
			assertEquals(1, sdb1.getData()[0].length);
			assertTrue(StrUtil.isEmptyString(sdb1.getResponseInfo()));
			assertEquals(DBStaticUtil.OK, sdb1.getResponseStatus());
			
			// 销毁 sdb1 
			sdb1.destroy();
			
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
	 * 这里测试的是 数值类型的数据
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void test1NumericData() throws Exception {
		
		// 因为需要连接数据库，所以要保证连接相关对象的资源能释放
		Connection conn = null;
		Statement stmt = null;
		ResultSet rs = null;
		try {
			// 创建 SimpleDBData
			SimpleDBData sdb = new SimpleDBData();
			// 创建 ResultSet
			conn = DatabasePoolManager.getInstance().getDataPoolByName("unittest_mysql8").getConnection();
			stmt = conn.createStatement();
			boolean queryOk = stmt.execute("select * from mysql_numeric_data");
			if(!queryOk) throw new Exception("执行 sql 语句没有返回值。请检查！");
			rs = stmt.getResultSet();
			
			// ResultSet 转为 SimpleDBData
			DBStaticUtil.loadSimpleDBData(sdb, rs);
			
			// 结果比对
			assertEquals(17, sdb.getColumnClassName().size());
			assertEquals(17, sdb.getColumnName().size());
			assertEquals(17, sdb.getColumnTypeName().size());
			assertEquals(2, sdb.getData().length); // 就2条测试数据
			assertEquals(17, sdb.getData()[0].length); // 17个字段
			assertTrue(StrUtil.isEmptyString(sdb.getResponseInfo()));
			assertEquals(DBStaticUtil.OK, sdb.getResponseStatus());
			
			// ========= 然后 一个个比对 数据类型 和 数据结果
			Stdout.pl(sdb);
			
			// 这里校验 JDBC 返回的 java 类名。避免有些特殊的返回信息，没有发现并处理。
			assertEquals(0, sdb.getColumnClassName()
								.stream()
								.filter(n->!PatternUtil.matches("[a-z0-9]+(\\.[a-z0-9]+)*", n, Pattern.CASE_INSENSITIVE))
								.count());
			
			// 1 data_sid
			assertEquals(String.class.getTypeName(), sdb.getColumnClassName().get(0));
			assertEquals("data_sid", sdb.getColumnName().get(0).toLowerCase());
			assertEquals("VARCHAR", sdb.getColumnTypeName().get(0).toUpperCase());
			assertTrue(sdb.getData()[0][0] instanceof String);
			assertTrue(sdb.getData()[1][0] instanceof String);
			assertEquals("N0000000001", (String)sdb.getData()[0][0]);
			assertEquals("N0000000002", (String)sdb.getData()[1][0]);
			
			// 2 data_bit, bit(1) 一般JDBC都是映射为 Boolean 的
			assertEquals(Boolean.class.getTypeName(), sdb.getColumnClassName().get(1));
			assertEquals("data_bit", sdb.getColumnName().get(1).toLowerCase());
			assertEquals("BIT", sdb.getColumnTypeName().get(1).toUpperCase());
			assertTrue(sdb.getData()[0][1] instanceof Boolean);
			assertTrue(sdb.getData()[1][1] instanceof Boolean);
			assertEquals(true, (Boolean)sdb.getData()[0][1]);
			assertEquals(false, (Boolean)sdb.getData()[1][1]);
			
			// 3 data_tinyint, 
			assertEquals(Integer.class.getTypeName(), sdb.getColumnClassName().get(2));
			assertEquals("data_tinyint", sdb.getColumnName().get(2).toLowerCase());
			assertEquals("TINYINT", sdb.getColumnTypeName().get(2).toUpperCase());
			assertTrue(sdb.getData()[0][2] instanceof BigDecimal);
			assertTrue(sdb.getData()[1][2] instanceof BigDecimal);
			assertEquals(new BigDecimal("127"), (BigDecimal)sdb.getData()[0][2]); // 数值结果 存储时会转为 BigDecimal，而不是原始的JDBC返回类型
			assertEquals(new BigDecimal("126"), (BigDecimal)sdb.getData()[1][2]);
			
			// 4 data_boolean, 在 Mysql 8 中，boolean 是 tinyint(1) 的同义词
			assertEquals(Boolean.class.getTypeName(), sdb.getColumnClassName().get(3));
			assertEquals("data_boolean", sdb.getColumnName().get(3).toLowerCase());
			assertEquals("BIT", sdb.getColumnTypeName().get(3).toUpperCase());
			assertTrue(sdb.getData()[0][3] instanceof Boolean);
			assertTrue(sdb.getData()[1][3] instanceof Boolean);
			assertEquals(true, (Boolean)sdb.getData()[0][3]);
			assertEquals(false, (Boolean)sdb.getData()[1][3]);
			
			// 5 data_smallint, 
			assertEquals(Integer.class.getTypeName(), sdb.getColumnClassName().get(4));
			assertEquals("data_smallint", sdb.getColumnName().get(4).toLowerCase());
			assertEquals("SMALLINT", sdb.getColumnTypeName().get(4).toUpperCase());
			assertTrue(sdb.getData()[0][4] instanceof BigDecimal);
			assertTrue(sdb.getData()[1][4] instanceof BigDecimal);
			assertEquals(new BigDecimal("32767"), (BigDecimal)sdb.getData()[0][4]); // 数值结果 存储时会转为 BigDecimal，而不是原始的JDBC返回类型
			assertEquals(new BigDecimal("32765"), (BigDecimal)sdb.getData()[1][4]);
			
			// 6 data_mediumint, 
			assertEquals(Integer.class.getTypeName(), sdb.getColumnClassName().get(5));
			assertEquals("data_mediumint", sdb.getColumnName().get(5).toLowerCase());
			assertEquals("MEDIUMINT", sdb.getColumnTypeName().get(5).toUpperCase());
			assertTrue(sdb.getData()[0][5] instanceof BigDecimal);
			assertTrue(sdb.getData()[1][5] instanceof BigDecimal);
			assertEquals(new BigDecimal("8388607"), (BigDecimal)sdb.getData()[0][5]); // 数值结果 存储时会转为 BigDecimal，而不是原始的JDBC返回类型
			assertEquals(new BigDecimal("8388602"), (BigDecimal)sdb.getData()[1][5]);
			
			// 7 data_int, 
			assertEquals(Integer.class.getTypeName(), sdb.getColumnClassName().get(6));
			assertEquals("data_int", sdb.getColumnName().get(6).toLowerCase());
			assertEquals("INT", sdb.getColumnTypeName().get(6).toUpperCase());
			assertTrue(sdb.getData()[0][6] instanceof BigDecimal);
			assertTrue(sdb.getData()[1][6] instanceof BigDecimal);
			assertEquals(new BigDecimal("2147483647"), (BigDecimal)sdb.getData()[0][6]); // 数值结果 存储时会转为 BigDecimal，而不是原始的JDBC返回类型
			assertEquals(new BigDecimal("2147483643"), (BigDecimal)sdb.getData()[1][6]);
			
			// 8 data_integer, 在 mysql 8 中，integer 是 int 的同义词
			assertEquals(Integer.class.getTypeName(), sdb.getColumnClassName().get(7));
			assertEquals("data_integer", sdb.getColumnName().get(7).toLowerCase());
			assertEquals("INT", sdb.getColumnTypeName().get(7).toUpperCase());
			assertTrue(sdb.getData()[0][7] instanceof BigDecimal);
			assertTrue(sdb.getData()[1][7] instanceof BigDecimal);
			assertEquals(new BigDecimal("2147483646"), (BigDecimal)sdb.getData()[0][7]); // 数值结果 存储时会转为 BigDecimal，而不是原始的JDBC返回类型
			assertEquals(new BigDecimal("2147483642"), (BigDecimal)sdb.getData()[1][7]);
			
			// 9 data_bigint, 
			assertEquals(Long.class.getTypeName(), sdb.getColumnClassName().get(8));
			assertEquals("data_bigint", sdb.getColumnName().get(8).toLowerCase());
			assertEquals("BIGINT", sdb.getColumnTypeName().get(8).toUpperCase());
			assertTrue(sdb.getData()[0][8] instanceof BigDecimal);
			assertTrue(sdb.getData()[1][8] instanceof BigDecimal);
			assertEquals(new BigDecimal("9223372036854775807"), (BigDecimal)sdb.getData()[0][8]); // 数值结果 存储时会转为 BigDecimal，而不是原始的JDBC返回类型
			assertEquals(new BigDecimal("9223372036854775802"), (BigDecimal)sdb.getData()[1][8]);
			
			// 10 data_decimal, 精确数字。
			assertEquals(BigDecimal.class.getTypeName(), sdb.getColumnClassName().get(9));
			assertEquals("data_decimal", sdb.getColumnName().get(9).toLowerCase());
			assertEquals("DECIMAL", sdb.getColumnTypeName().get(9).toUpperCase());
			assertTrue(sdb.getData()[0][9] instanceof BigDecimal);
			assertTrue(sdb.getData()[1][9] instanceof BigDecimal);
			assertEquals(new BigDecimal("123456789.111"), (BigDecimal)sdb.getData()[0][9]); // 数值结果 存储时会转为 BigDecimal，而不是原始的JDBC返回类型
			assertEquals(new BigDecimal("523456789.111"), (BigDecimal)sdb.getData()[1][9]);
			
			// 11 data_dec, 在 mysql 8 中，dec 是 decimal 的同义词
			assertEquals(BigDecimal.class.getTypeName(), sdb.getColumnClassName().get(10));
			assertEquals("data_dec", sdb.getColumnName().get(10).toLowerCase());
			assertEquals("DECIMAL", sdb.getColumnTypeName().get(10).toUpperCase());
			assertTrue(sdb.getData()[0][10] instanceof BigDecimal);
			assertTrue(sdb.getData()[1][10] instanceof BigDecimal);
			assertEquals(new BigDecimal("123456789.222"), (BigDecimal)sdb.getData()[0][10]); // 数值结果 存储时会转为 BigDecimal，而不是原始的JDBC返回类型
			assertEquals(new BigDecimal("523456789.222"), (BigDecimal)sdb.getData()[1][10]);
			
			// 12 data_numeric, 在 mysql 8 中，numeric 是 decimal 的同义词
			assertEquals(BigDecimal.class.getTypeName(), sdb.getColumnClassName().get(11));
			assertEquals("data_numeric", sdb.getColumnName().get(11).toLowerCase());
			assertEquals("DECIMAL", sdb.getColumnTypeName().get(11).toUpperCase());
			assertTrue(sdb.getData()[0][11] instanceof BigDecimal);
			assertTrue(sdb.getData()[1][11] instanceof BigDecimal);
			assertEquals(new BigDecimal("123456789.333"), (BigDecimal)sdb.getData()[0][11]); // 数值结果 存储时会转为 BigDecimal，而不是原始的JDBC返回类型
			assertEquals(new BigDecimal("523456789.333"), (BigDecimal)sdb.getData()[1][11]);
			
			// 13 data_fixed, 在 mysql 8 中，fixed 是 decimal 的同义词
			assertEquals(BigDecimal.class.getTypeName(), sdb.getColumnClassName().get(12));
			assertEquals("data_fixed", sdb.getColumnName().get(12).toLowerCase());
			assertEquals("DECIMAL", sdb.getColumnTypeName().get(12).toUpperCase());
			assertTrue(sdb.getData()[0][12] instanceof BigDecimal);
			assertTrue(sdb.getData()[1][12] instanceof BigDecimal);
			assertEquals(new BigDecimal("123456789.444"), (BigDecimal)sdb.getData()[0][12]); // 数值结果 存储时会转为 BigDecimal，而不是原始的JDBC返回类型
			assertEquals(new BigDecimal("523456789.444"), (BigDecimal)sdb.getData()[1][12]); 
			
			// 14 data_float, 
			assertEquals(Float.class.getTypeName(), sdb.getColumnClassName().get(13));
			assertEquals("data_float", sdb.getColumnName().get(13).toLowerCase());
			assertEquals("FLOAT", sdb.getColumnTypeName().get(13).toUpperCase());
			assertTrue(sdb.getData()[0][13] instanceof BigDecimal);
			assertTrue(sdb.getData()[1][13] instanceof BigDecimal);
			assertEquals(new BigDecimal("3.1417"), (BigDecimal)sdb.getData()[0][13]); // 数值结果 存储时会转为 BigDecimal，而不是原始的JDBC返回类型
			assertEquals(new BigDecimal("3.1416"), (BigDecimal)sdb.getData()[1][13]);
			
			// 15 data_double, 
			assertEquals(Double.class.getTypeName(), sdb.getColumnClassName().get(14));
			assertEquals("data_double", sdb.getColumnName().get(14).toLowerCase());
			assertEquals("DOUBLE", sdb.getColumnTypeName().get(14).toUpperCase());
			assertTrue(sdb.getData()[0][14] instanceof BigDecimal);
			assertTrue(sdb.getData()[1][14] instanceof BigDecimal);
			assertEquals(new BigDecimal("9.123456789012"), (BigDecimal)sdb.getData()[0][14]); // 数值结果 存储时会转为 BigDecimal，而不是原始的JDBC返回类型
			assertEquals(new BigDecimal("9.123456789222"), (BigDecimal)sdb.getData()[1][14]);
			
			// 16 data_double_precision, 在 mysql 8 中，double precision 是 double 的同义词
			assertEquals(Double.class.getTypeName(), sdb.getColumnClassName().get(15));
			assertEquals("data_double_precision", sdb.getColumnName().get(15).toLowerCase());
			assertEquals("DOUBLE", sdb.getColumnTypeName().get(15).toUpperCase());
			assertTrue(sdb.getData()[0][15] instanceof BigDecimal);
			assertTrue(sdb.getData()[1][15] instanceof BigDecimal);
			assertEquals(new BigDecimal("9.555456789012"), (BigDecimal)sdb.getData()[0][15]); // 数值结果 存储时会转为 BigDecimal，而不是原始的JDBC返回类型
			assertEquals(new BigDecimal("9.555456789333"), (BigDecimal)sdb.getData()[1][15]);
			
			// 17 data_real, 在 mysql 8 中，real 是 double 的同义词。如果 REAL_AS_FLOAT 模式开启，则为 float 的同义词
			assertEquals(Double.class.getTypeName(), sdb.getColumnClassName().get(16));
			assertEquals("data_real", sdb.getColumnName().get(16).toLowerCase());
			assertEquals("DOUBLE", sdb.getColumnTypeName().get(16).toUpperCase());
			assertTrue(sdb.getData()[0][16] instanceof BigDecimal);
			assertTrue(sdb.getData()[1][16] instanceof BigDecimal);
			assertEquals(new BigDecimal("9.666456789012"), (BigDecimal)sdb.getData()[0][16]); // 数值结果 存储时会转为 BigDecimal，而不是原始的JDBC返回类型
			assertEquals(new BigDecimal("9.666456789555"), (BigDecimal)sdb.getData()[1][16]);
			
			// 回收 sdb 资源
			sdb.destroy();
			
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
	 * 这里测试的是 时间类型的数据
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void test2TimeData() throws Exception {
		
		// 因为需要连接数据库，所以要保证连接相关对象的资源能释放
		Connection conn = null;
		Statement stmt = null;
		ResultSet rs = null;
		try {
			// 创建 SimpleDBData
			SimpleDBData sdb = new SimpleDBData();
			// 创建 ResultSet
			conn = DatabasePoolManager.getInstance().getDataPoolByName("unittest_mysql8").getConnection();
			stmt = conn.createStatement();
			boolean queryOk = stmt.execute("select * from mysql_time_data");
			if(!queryOk) throw new Exception("执行 sql 语句没有返回值。请检查！");
			rs = stmt.getResultSet();
			
			// ResultSet 转为 SimpleDBData
			DBStaticUtil.loadSimpleDBData(sdb, rs);
			
			// 结果比对
			assertEquals(6, sdb.getColumnClassName().size());
			assertEquals(6, sdb.getColumnName().size());
			assertEquals(6, sdb.getColumnTypeName().size());
			assertEquals(2, sdb.getData().length); // 就2条测试数据
			assertEquals(6, sdb.getData()[0].length); // 6个字段
			assertTrue(StrUtil.isEmptyString(sdb.getResponseInfo()));
			assertEquals(DBStaticUtil.OK, sdb.getResponseStatus());
			
			// ========= 然后 一个个比对 数据类型 和 数据结果
			Stdout.pl(sdb);
			
			// 这里校验 JDBC 返回的 java 类名。避免有些特殊的返回信息，没有发现并处理。
			assertEquals(0, sdb.getColumnClassName()
								.stream()
								.filter(n->!PatternUtil.matches("[a-z0-9]+(\\.[a-z0-9]+)*", n, Pattern.CASE_INSENSITIVE))
								.count());
			
			// 1 data_sid
			assertEquals(String.class.getTypeName(), sdb.getColumnClassName().get(0));
			assertEquals("data_sid", sdb.getColumnName().get(0).toLowerCase());
			assertEquals("VARCHAR", sdb.getColumnTypeName().get(0).toUpperCase());
			assertTrue(sdb.getData()[0][0] instanceof String);
			assertTrue(sdb.getData()[1][0] instanceof String);
			assertEquals("T0000000001", (String)sdb.getData()[0][0]);
			assertEquals("T0000000002", (String)sdb.getData()[1][0]);
			
			// 2 data_date,
			assertEquals(java.sql.Date.class.getTypeName(), sdb.getColumnClassName().get(1));
			assertEquals("data_date", sdb.getColumnName().get(1).toLowerCase());
			assertEquals("DATE", sdb.getColumnTypeName().get(1).toUpperCase());
			assertTrue(sdb.getData()[0][1] instanceof Instant); // 时间信息，内部是统一用 Instant 存储的。
			assertTrue(sdb.getData()[1][1] instanceof Instant);
			assertEquals(LocalDate.parse("2012-12-21"), LocalDateTime.ofInstant((Instant)sdb.getData()[0][1], ZoneId.systemDefault())
																	.toLocalDate());
			assertEquals(LocalDate.parse("2012-10-11"), LocalDateTime.ofInstant((Instant)sdb.getData()[1][1], ZoneId.systemDefault())
																	.toLocalDate());
			
		    // 3 data_datetime,
			assertEquals(java.time.LocalDateTime.class.getTypeName(), sdb.getColumnClassName().get(2));
			assertEquals("data_datetime", sdb.getColumnName().get(2).toLowerCase());
			assertEquals("DATETIME", sdb.getColumnTypeName().get(2).toUpperCase());
			assertTrue(sdb.getData()[0][2] instanceof Instant); // 时间信息，内部是统一用 Instant 存储的。
			assertTrue(sdb.getData()[1][2] instanceof Instant);
			assertEquals(LocalDateTime.parse("2000-12-23T22:10:30.123456"), LocalDateTime.ofInstant((Instant)sdb.getData()[0][2], ZoneId.systemDefault()));
			assertEquals(LocalDateTime.parse("2000-10-22T22:10:30.123456"), LocalDateTime.ofInstant((Instant)sdb.getData()[1][2], ZoneId.systemDefault()));
			
		    // 4 data_timestamp,
			assertEquals(java.sql.Timestamp.class.getTypeName(), sdb.getColumnClassName().get(3));
			assertEquals("data_timestamp", sdb.getColumnName().get(3).toLowerCase());
			assertEquals("TIMESTAMP", sdb.getColumnTypeName().get(3).toUpperCase());
			assertTrue(sdb.getData()[0][3] instanceof Instant); // 时间信息，内部是统一用 Instant 存储的。
			assertTrue(sdb.getData()[1][3] instanceof Instant);
			assertEquals(LocalDateTime.parse("2026-01-15T22:10:30.123456"), LocalDateTime.ofInstant((Instant)sdb.getData()[0][3], ZoneId.systemDefault()));
			assertEquals(LocalDateTime.parse("2026-02-10T22:10:30.123456"), LocalDateTime.ofInstant((Instant)sdb.getData()[1][3], ZoneId.systemDefault()));
			
		    // 5 data_time,
			assertEquals(java.sql.Time.class.getTypeName(), sdb.getColumnClassName().get(4));
			assertEquals("data_time", sdb.getColumnName().get(4).toLowerCase());
			assertEquals("TIME", sdb.getColumnTypeName().get(4).toUpperCase());
			assertTrue(sdb.getData()[0][4] instanceof Instant); // 时间信息，内部是统一用 Instant 存储的。
			assertTrue(sdb.getData()[1][4] instanceof Instant);
			assertEquals(LocalTime.parse("23:59:55.123456"), LocalDateTime.ofInstant((Instant)sdb.getData()[0][4], ZoneId.systemDefault())
																		.toLocalTime());
			assertEquals(LocalTime.parse("20:55:03.123456"), LocalDateTime.ofInstant((Instant)sdb.getData()[1][4], ZoneId.systemDefault())
																		.toLocalTime());
			
		    // 6 data_year
			assertEquals(java.sql.Date.class.getTypeName(), sdb.getColumnClassName().get(5));
			assertEquals("data_year", sdb.getColumnName().get(5).toLowerCase());
			assertEquals("YEAR", sdb.getColumnTypeName().get(5).toUpperCase());
			assertTrue(sdb.getData()[0][5] instanceof Instant); // 时间信息，内部是统一用 Instant 存储的。
			assertTrue(sdb.getData()[1][5] instanceof Instant);
			assertEquals(LocalDate.parse("1998-01-01"), LocalDateTime.ofInstant((Instant)sdb.getData()[0][5], ZoneId.systemDefault())
																	.toLocalDate());
			assertEquals(LocalDate.parse("1995-01-01"), LocalDateTime.ofInstant((Instant)sdb.getData()[1][5], ZoneId.systemDefault())
																	.toLocalDate());
			
			// 回收 sdb 资源
			sdb.destroy();
			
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
	 * 这里测试的是 字符串类型的数据
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void test3StringData() throws Exception {
		
		// 因为需要连接数据库，所以要保证连接相关对象的资源能释放
		Connection conn = null;
		Statement stmt = null;
		ResultSet rs = null;
		try {
			// 创建 SimpleDBData
			SimpleDBData sdb = new SimpleDBData();
			// 创建 ResultSet
			conn = DatabasePoolManager.getInstance().getDataPoolByName("unittest_mysql8").getConnection();
			stmt = conn.createStatement();
			boolean queryOk = stmt.execute("select * from mysql_string_data");
			if(!queryOk) throw new Exception("执行 sql 语句没有返回值。请检查！");
			rs = stmt.getResultSet();
			
			// ResultSet 转为 SimpleDBData
			DBStaticUtil.loadSimpleDBData(sdb, rs);
			
			// 结果比对
			assertEquals(15, sdb.getColumnClassName().size());
			assertEquals(15, sdb.getColumnName().size());
			assertEquals(15, sdb.getColumnTypeName().size());
			assertEquals(2, sdb.getData().length); // 就2条测试数据
			assertEquals(15, sdb.getData()[0].length); // 6个字段
			assertTrue(StrUtil.isEmptyString(sdb.getResponseInfo()));
			assertEquals(DBStaticUtil.OK, sdb.getResponseStatus());
			
			// ========= 然后 一个个比对 数据类型 和 数据结果
			Stdout.pl(sdb);
			
			// 这里校验 JDBC 返回的 java 类名。避免有些特殊的返回信息，没有发现并处理。
			assertEquals(0, sdb.getColumnClassName()
								.stream()
								// 对于字节对象，它映射的是 byte 数组
								.filter(n-> !n.equals("byte[]")
										     && !PatternUtil.matches("[a-z0-9]+(\\.[a-z0-9]+)*", n, Pattern.CASE_INSENSITIVE))
								.count());
			
			// 1 data_sid,
			assertEquals(String.class.getTypeName(), sdb.getColumnClassName().get(0));
			assertEquals("data_sid", sdb.getColumnName().get(0).toLowerCase());
			assertEquals("VARCHAR", sdb.getColumnTypeName().get(0).toUpperCase());
			assertTrue(sdb.getData()[0][0] instanceof String);
			assertTrue(sdb.getData()[1][0] instanceof String);
			assertEquals("S0000000001", (String)sdb.getData()[0][0]);
			assertEquals("S0000000002", (String)sdb.getData()[1][0]);
			
			// 2 data_char, CHAR 值存储时会用空格右填充到声明长度，但检索时会移除末尾空格，除非启用了 PAD_CHAR_TO_FULL_LENGTH SQL 模式。
			assertEquals(String.class.getTypeName(), sdb.getColumnClassName().get(1));
			assertEquals("data_char", sdb.getColumnName().get(1).toLowerCase());
			assertEquals("CHAR", sdb.getColumnTypeName().get(1).toUpperCase());
			assertTrue(sdb.getData()[0][1] instanceof String);
			assertTrue(sdb.getData()[1][1] instanceof String);
			assertEquals("A", (String)sdb.getData()[0][1]);
			assertEquals("C", (String)sdb.getData()[1][1]);
			
			// 3 data_varchar,
			assertEquals(String.class.getTypeName(), sdb.getColumnClassName().get(2));
			assertEquals("data_varchar", sdb.getColumnName().get(2).toLowerCase());
			assertEquals("VARCHAR", sdb.getColumnTypeName().get(2).toUpperCase());
			assertTrue(sdb.getData()[0][2] instanceof String);
			assertTrue(sdb.getData()[1][2] instanceof String);
			assertEquals("A1", (String)sdb.getData()[0][2]);
			assertEquals("C1", (String)sdb.getData()[1][2]);
			
			// 4 data_binary,
			assertEquals("byte[]", sdb.getColumnClassName().get(3));
			assertEquals("data_binary", sdb.getColumnName().get(3).toLowerCase());
			assertEquals("BINARY", sdb.getColumnTypeName().get(3).toUpperCase());
			assertTrue(sdb.getData()[0][3] instanceof byte[]); // 对于二进制类型，统一映射为 byte[] 数组。
			assertTrue(sdb.getData()[1][3] instanceof byte[]);
			byte[] exp0 = {0x1, 0x0}; // binary(2) 是会补齐长度的。
			byte[] exp1 = {0x3, 0x0};
			assertArrayEquals(exp0, (byte[])sdb.getData()[0][3]); // 数组比对，用 assertArrayEquals 专用方法
			assertArrayEquals(exp1, (byte[])sdb.getData()[1][3]);
			
			// 5 data_varbinary,
			assertEquals("byte[]", sdb.getColumnClassName().get(4));
			assertEquals("data_varbinary", sdb.getColumnName().get(4).toLowerCase());
			assertEquals("VARBINARY", sdb.getColumnTypeName().get(4).toUpperCase());
			assertTrue(sdb.getData()[0][4] instanceof byte[]); // 对于二进制类型，统一映射为 byte[] 数组。
			assertTrue(sdb.getData()[1][4] instanceof byte[]);
			byte[] exp01 = {0x2}; // varbinary(5) 是动态长度的，不会额外补全。
			byte[] exp11 = {0x4};
			assertArrayEquals(exp01, (byte[])sdb.getData()[0][4]); // 数组比对，用 assertArrayEquals 专用方法
			assertArrayEquals(exp11, (byte[])sdb.getData()[1][4]);
			
			// 6 data_tinyblog,
			assertEquals("byte[]", sdb.getColumnClassName().get(5));
			assertEquals("data_tinyblog", sdb.getColumnName().get(5).toLowerCase());
			assertEquals("TINYBLOB", sdb.getColumnTypeName().get(5).toUpperCase());
			assertTrue(sdb.getData()[0][5] instanceof byte[]); // 对于二进制类型，统一映射为 byte[] 数组。
			assertTrue(sdb.getData()[1][5] instanceof byte[]);
			byte[] exp02 = {(byte)0xFF, (byte)0xFF};
			byte[] exp12 = {(byte)0xEE, (byte)0xEE};
			assertArrayEquals(exp02, (byte[])sdb.getData()[0][5]); // 数组比对，用 assertArrayEquals 专用方法
			assertArrayEquals(exp12, (byte[])sdb.getData()[1][5]); 
			
			// 7 data_tinytext,
			assertEquals(String.class.getTypeName(), sdb.getColumnClassName().get(6));
			assertEquals("data_tinytext", sdb.getColumnName().get(6).toLowerCase());
			assertEquals("TINYTEXT", sdb.getColumnTypeName().get(6).toUpperCase());
			assertTrue(sdb.getData()[0][6] instanceof String);
			assertTrue(sdb.getData()[1][6] instanceof String);
			assertEquals("I am tinytext.", (String)sdb.getData()[0][6]);
			assertEquals("I am tinytext 2.", (String)sdb.getData()[1][6]);
			
			// 8 data_blog,
			assertEquals("byte[]", sdb.getColumnClassName().get(7));
			assertEquals("data_blog", sdb.getColumnName().get(7).toLowerCase());
			assertEquals("BLOB", sdb.getColumnTypeName().get(7).toUpperCase());
			assertTrue(sdb.getData()[0][7] instanceof byte[]); // 对于二进制类型，统一映射为 byte[] 数组。
			assertTrue(sdb.getData()[1][7] instanceof byte[]);
			byte[] exp03 = {(byte)0xAA, (byte)0xAA};
			byte[] exp13 = {(byte)0x33, (byte)0x33};
			assertArrayEquals(exp03, (byte[])sdb.getData()[0][7]); // 数组比对，用 assertArrayEquals 专用方法
			assertArrayEquals(exp13, (byte[])sdb.getData()[1][7]); 
			
			// 9 data_text,
			assertEquals(String.class.getTypeName(), sdb.getColumnClassName().get(8));
			assertEquals("data_text", sdb.getColumnName().get(8).toLowerCase());
			assertEquals("TEXT", sdb.getColumnTypeName().get(8).toUpperCase());
			assertTrue(sdb.getData()[0][8] instanceof String);
			assertTrue(sdb.getData()[1][8] instanceof String);
			assertEquals("I am text.", (String)sdb.getData()[0][8]);
			assertEquals("I am text 2.", (String)sdb.getData()[1][8]);
			
			// 10 data_mediumblob,
			assertEquals("byte[]", sdb.getColumnClassName().get(9));
			assertEquals("data_mediumblob", sdb.getColumnName().get(9).toLowerCase());
			assertEquals("MEDIUMBLOB", sdb.getColumnTypeName().get(9).toUpperCase());
			assertTrue(sdb.getData()[0][9] instanceof byte[]); // 对于二进制类型，统一映射为 byte[] 数组。
			assertTrue(sdb.getData()[1][9] instanceof byte[]);
			byte[] exp04 = {(byte)0xBB, (byte)0xBB};
			byte[] exp14 = {(byte)0x44, (byte)0x44};
			assertArrayEquals(exp04, (byte[])sdb.getData()[0][9]); // 数组比对，用 assertArrayEquals 专用方法
			assertArrayEquals(exp14, (byte[])sdb.getData()[1][9]); 
			
			// 11 data_mediumtext,
			assertEquals(String.class.getTypeName(), sdb.getColumnClassName().get(10));
			assertEquals("data_mediumtext", sdb.getColumnName().get(10).toLowerCase());
			assertEquals("MEDIUMTEXT", sdb.getColumnTypeName().get(10).toUpperCase());
			assertTrue(sdb.getData()[0][10] instanceof String);
			assertTrue(sdb.getData()[1][10] instanceof String);
			assertEquals("I am mediumtext.", (String)sdb.getData()[0][10]);
			assertEquals("I am mediumtext 2.", (String)sdb.getData()[1][10]);
			
			// 12 data_longblob,
			assertEquals("byte[]", sdb.getColumnClassName().get(11));
			assertEquals("data_longblob", sdb.getColumnName().get(11).toLowerCase());
			assertEquals("LONGBLOB", sdb.getColumnTypeName().get(11).toUpperCase());
			assertTrue(sdb.getData()[0][11] instanceof byte[]); // 对于二进制类型，统一映射为 byte[] 数组。
			assertTrue(sdb.getData()[1][11] instanceof byte[]);
			byte[] exp05 = {(byte)0xCC, (byte)0xCC};
			byte[] exp15 = {(byte)0x55, (byte)0x55};
			assertArrayEquals(exp05, (byte[])sdb.getData()[0][11]); // 数组比对，用 assertArrayEquals 专用方法
			assertArrayEquals(exp15, (byte[])sdb.getData()[1][11]); 
			
			// 13 data_longtext,
			assertEquals(String.class.getTypeName(), sdb.getColumnClassName().get(12));
			assertEquals("data_longtext", sdb.getColumnName().get(12).toLowerCase());
			assertEquals("LONGTEXT", sdb.getColumnTypeName().get(12).toUpperCase());
			assertTrue(sdb.getData()[0][12] instanceof String);
			assertTrue(sdb.getData()[1][12] instanceof String);
			assertEquals("I am longtext.", (String)sdb.getData()[0][12]);
			assertEquals("I am longtext 2.", (String)sdb.getData()[1][12]);
			
			// 14 data_enum,
			assertEquals(String.class.getTypeName(), sdb.getColumnClassName().get(13));
			assertEquals("data_enum", sdb.getColumnName().get(13).toLowerCase());
			assertEquals("CHAR", sdb.getColumnTypeName().get(13).toUpperCase());
			assertTrue(sdb.getData()[0][13] instanceof String);
			assertTrue(sdb.getData()[1][13] instanceof String);
			assertEquals("A", (String)sdb.getData()[0][13]);
			assertEquals("B", (String)sdb.getData()[1][13]);
			
			// 15 data_set
			assertEquals(String.class.getTypeName(), sdb.getColumnClassName().get(14));
			assertEquals("data_set", sdb.getColumnName().get(14).toLowerCase());
			assertEquals("CHAR", sdb.getColumnTypeName().get(14).toUpperCase());
			assertTrue(sdb.getData()[0][14] instanceof String);
			assertTrue(sdb.getData()[1][14] instanceof String);
			assertEquals("HELLO,HI", (String)sdb.getData()[0][14]);
			assertEquals("HELLO,HI,THK", (String)sdb.getData()[1][14]);
			
			// 回收 sdb 资源
			sdb.destroy();
			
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
	 * 这里测试的是 空间类型的数据
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void test4SpaceData() throws Exception {
		
		// 因为需要连接数据库，所以要保证连接相关对象的资源能释放
		Connection conn = null;
		Statement stmt = null;
		ResultSet rs = null;
		try {
			// 创建 SimpleDBData
			SimpleDBData sdb = new SimpleDBData();
			// 创建 ResultSet
			conn = DatabasePoolManager.getInstance().getDataPoolByName("unittest_mysql8").getConnection();
			stmt = conn.createStatement();
			boolean queryOk = stmt.execute("select * from mysql_space_data");
			if(!queryOk) throw new Exception("执行 sql 语句没有返回值。请检查！");
			rs = stmt.getResultSet();
			
			// ResultSet 转为 SimpleDBData
			DBStaticUtil.loadSimpleDBData(sdb, rs);
			
			// 结果比对
			assertEquals(9, sdb.getColumnClassName().size());
			assertEquals(9, sdb.getColumnName().size());
			assertEquals(9, sdb.getColumnTypeName().size());
			assertEquals(2, sdb.getData().length); // 就2条测试数据
			assertEquals(9, sdb.getData()[0].length); // 6个字段
			assertTrue(StrUtil.isEmptyString(sdb.getResponseInfo()));
			assertEquals(DBStaticUtil.OK, sdb.getResponseStatus());
			
			// ========= 然后 一个个比对 数据类型 和 数据结果
			Stdout.pl(sdb);
			
			// 这里校验 JDBC 返回的 java 类名。避免有些特殊的返回信息，没有发现并处理。
			assertEquals(0, sdb.getColumnClassName()
								.stream()
								// 对于字节对象，它映射的是 byte 数组
								.filter(n-> !n.equals("byte[]")
										     && !PatternUtil.matches("[a-z0-9]+(\\.[a-z0-9]+)*", n, Pattern.CASE_INSENSITIVE))
								.count());
			
			// 定义一些 关于几何处理用的 对象
			WKTReader txReader = new WKTReader();
			WKBReader byReader = new WKBReader();
			
			// 1 data_sid,
			assertEquals(String.class.getTypeName(), sdb.getColumnClassName().get(0));
			assertEquals("data_sid", sdb.getColumnName().get(0).toLowerCase());
			assertEquals("VARCHAR", sdb.getColumnTypeName().get(0).toUpperCase());
			assertTrue(sdb.getData()[0][0] instanceof String);
			assertTrue(sdb.getData()[1][0] instanceof String);
			assertEquals("P0000000001", (String)sdb.getData()[0][0]);
			assertEquals("P0000000002", (String)sdb.getData()[1][0]);
			
			// 2 data_geometry,
			assertEquals("byte[]", sdb.getColumnClassName().get(1));
			assertEquals("data_geometry", sdb.getColumnName().get(1).toLowerCase());
			assertEquals("GEOMETRY", sdb.getColumnTypeName().get(1).toUpperCase());
			assertTrue(sdb.getData()[0][1] instanceof byte[]); // 对于二进制类型，统一映射为 byte[] 数组。
			assertTrue(sdb.getData()[1][1] instanceof byte[]);
			byte[] data1 = (byte[])sdb.getData()[0][1];
			byte[] data2 = (byte[])sdb.getData()[1][1];
			Geometry exp1 = txReader.read("POINT(0 0)");
			Geometry exp2 = txReader.read("POINT(0 1)");
			Geometry act1 = byReader.read(Arrays.copyOfRange(data1, 4, data1.length)); // 对于 WKB ，mysql 需要切掉开头的 4个字节 。它属于 SRID
			Geometry act2 = byReader.read(Arrays.copyOfRange(data2, 4, data2.length));
			assertEquals(exp1, act1);
			assertEquals(exp2, act2);
			
			// 3 data_point,
			assertEquals("byte[]", sdb.getColumnClassName().get(2));
			assertEquals("data_point", sdb.getColumnName().get(2).toLowerCase());
			assertEquals("GEOMETRY", sdb.getColumnTypeName().get(2).toUpperCase());
			assertTrue(sdb.getData()[0][2] instanceof byte[]); // 对于二进制类型，统一映射为 byte[] 数组。
			assertTrue(sdb.getData()[1][2] instanceof byte[]);
			byte[] data31 = (byte[])sdb.getData()[0][2];
			byte[] data32 = (byte[])sdb.getData()[1][2];
			Geometry exp31 = txReader.read("POINT(1 1)");
			Geometry exp32 = txReader.read("POINT(2 2)");
			Geometry act31 = byReader.read(Arrays.copyOfRange(data31, 4, data31.length)); // 对于 WKB ，mysql 需要切掉开头的 4个字节 。它属于 SRID
			Geometry act32 = byReader.read(Arrays.copyOfRange(data32, 4, data32.length));
			assertEquals(exp31, act31);
			assertEquals(exp32, act32);
			
			// 4 data_linestring,
			assertEquals("byte[]", sdb.getColumnClassName().get(3));
			assertEquals("data_linestring", sdb.getColumnName().get(3).toLowerCase());
			assertEquals("GEOMETRY", sdb.getColumnTypeName().get(3).toUpperCase());
			assertTrue(sdb.getData()[0][3] instanceof byte[]); // 对于二进制类型，统一映射为 byte[] 数组。
			assertTrue(sdb.getData()[1][3] instanceof byte[]);
			byte[] data41 = (byte[])sdb.getData()[0][3];
			byte[] data42 = (byte[])sdb.getData()[1][3];
			Geometry exp41 = txReader.read("LINESTRING(0 0, 1 1, 2 2)");
			Geometry exp42 = txReader.read("LINESTRING(1 1, 2 2, 3 3)");
			Geometry act41 = byReader.read(Arrays.copyOfRange(data41, 4, data41.length)); // 对于 WKB ，mysql 需要切掉开头的 4个字节 。它属于 SRID
			Geometry act42 = byReader.read(Arrays.copyOfRange(data42, 4, data42.length));
			assertEquals(exp41, act41);
			assertEquals(exp42, act42);
			
			// 5 data_polygon,
			assertEquals("byte[]", sdb.getColumnClassName().get(4));
			assertEquals("data_polygon", sdb.getColumnName().get(4).toLowerCase());
			assertEquals("GEOMETRY", sdb.getColumnTypeName().get(4).toUpperCase());
			assertTrue(sdb.getData()[0][4] instanceof byte[]); // 对于二进制类型，统一映射为 byte[] 数组。
			assertTrue(sdb.getData()[1][4] instanceof byte[]);
			byte[] data51 = (byte[])sdb.getData()[0][4];
			byte[] data52 = (byte[])sdb.getData()[1][4];
			Geometry exp51 = txReader.read("POLYGON((0 0, 10 0, 10 10, 0 10, 0 0))");
			Geometry exp52 = txReader.read("POLYGON((1 1, 11 1, 11 11, 1 11, 1 1))");
			Geometry act51 = byReader.read(Arrays.copyOfRange(data51, 4, data51.length)); // 对于 WKB ，mysql 需要切掉开头的 4个字节 。它属于 SRID
			Geometry act52 = byReader.read(Arrays.copyOfRange(data52, 4, data52.length));
			assertEquals(exp51, act51);
			assertEquals(exp52, act52);
			
			// 6 data_multipoint,
			assertEquals("byte[]", sdb.getColumnClassName().get(5));
			assertEquals("data_multipoint", sdb.getColumnName().get(5).toLowerCase());
			assertEquals("GEOMETRY", sdb.getColumnTypeName().get(5).toUpperCase());
			assertTrue(sdb.getData()[0][5] instanceof byte[]); // 对于二进制类型，统一映射为 byte[] 数组。
			assertTrue(sdb.getData()[1][5] instanceof byte[]);
			byte[] data61 = (byte[])sdb.getData()[0][5];
			byte[] data62 = (byte[])sdb.getData()[1][5];
			Geometry exp61 = txReader.read("MULTIPOINT((1 1), (2 2), (3 3))");
			Geometry exp62 = txReader.read("MULTIPOINT((1 1), (2 2), (3 3))");
			Geometry act61 = byReader.read(Arrays.copyOfRange(data61, 4, data61.length)); // 对于 WKB ，mysql 需要切掉开头的 4个字节 。它属于 SRID
			Geometry act62 = byReader.read(Arrays.copyOfRange(data62, 4, data62.length));
			assertEquals(exp61, act61);
			assertEquals(exp62, act62);
			
			// 7 data_multilinestring,
			assertEquals("byte[]", sdb.getColumnClassName().get(6));
			assertEquals("data_multilinestring", sdb.getColumnName().get(6).toLowerCase());
			assertEquals("GEOMETRY", sdb.getColumnTypeName().get(6).toUpperCase());
			assertTrue(sdb.getData()[0][6] instanceof byte[]); // 对于二进制类型，统一映射为 byte[] 数组。
			assertTrue(sdb.getData()[1][6] instanceof byte[]);
			byte[] data71 = (byte[])sdb.getData()[0][6];
			byte[] data72 = (byte[])sdb.getData()[1][6];
			Geometry exp71 = txReader.read("MULTILINESTRING((1 1,2 2,3 3),(4 4,5 5))");
			Geometry exp72 = txReader.read("MULTILINESTRING((1 1,2 2,3 3),(4 4,5 5))");
			Geometry act71 = byReader.read(Arrays.copyOfRange(data71, 4, data71.length)); // 对于 WKB ，mysql 需要切掉开头的 4个字节 。它属于 SRID
			Geometry act72 = byReader.read(Arrays.copyOfRange(data72, 4, data72.length));
			assertEquals(exp71, act71);
			assertEquals(exp72, act72);
			
			// 8 data_multipolygon,
			assertEquals("byte[]", sdb.getColumnClassName().get(7));
			assertEquals("data_multipolygon", sdb.getColumnName().get(7).toLowerCase());
			assertEquals("GEOMETRY", sdb.getColumnTypeName().get(7).toUpperCase());
			assertTrue(sdb.getData()[0][7] instanceof byte[]); // 对于二进制类型，统一映射为 byte[] 数组。
			assertTrue(sdb.getData()[1][7] instanceof byte[]);
			byte[] data81 = (byte[])sdb.getData()[0][7];
			byte[] data82 = (byte[])sdb.getData()[1][7];
			Geometry exp81 = txReader.read("MULTIPOLYGON(((103 35,104 35,104 36,103 36,103 35)),((103 36,104 36,104 37,103 36)))");
			Geometry exp82 = txReader.read("MULTIPOLYGON(((103 35,104 35,104 36,103 36,103 35)),((103 36,104 36,104 37,103 36)))");
			Geometry act81 = byReader.read(Arrays.copyOfRange(data81, 4, data81.length)); // 对于 WKB ，mysql 需要切掉开头的 4个字节 。它属于 SRID
			Geometry act82 = byReader.read(Arrays.copyOfRange(data82, 4, data82.length));
			assertEquals(exp81, act81);
			assertEquals(exp82, act82);
			
			// 9 data_geometrycollection
			assertEquals("byte[]", sdb.getColumnClassName().get(8));
			assertEquals("data_geometrycollection", sdb.getColumnName().get(8).toLowerCase());
			assertEquals("GEOMETRY", sdb.getColumnTypeName().get(8).toUpperCase());
			assertTrue(sdb.getData()[0][8] instanceof byte[]); // 对于二进制类型，统一映射为 byte[] 数组。
			assertTrue(sdb.getData()[1][8] instanceof byte[]);
			byte[] data91 = (byte[])sdb.getData()[0][8];
			byte[] data92 = (byte[])sdb.getData()[1][8];
			Geometry exp91 = txReader.read("GEOMETRYCOLLECTION(POINT(103 35), LINESTRING(103 35, 103 37))");
			Geometry exp92 = txReader.read("GEOMETRYCOLLECTION(POINT(103 35), LINESTRING(103 35, 103 37))");
			Geometry act91 = byReader.read(Arrays.copyOfRange(data91, 4, data91.length)); // 对于 WKB ，mysql 需要切掉开头的 4个字节 。它属于 SRID
			Geometry act92 = byReader.read(Arrays.copyOfRange(data92, 4, data92.length));
			assertEquals(exp91, act91);
			assertEquals(exp92, act92);
			
			// 回收 sdb 资源
			sdb.destroy();
			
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
	 * 这里测试的是 其它特殊类型的数据
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void test5OthersData() throws Exception {
		
		// 因为需要连接数据库，所以要保证连接相关对象的资源能释放
		Connection conn = null;
		Statement stmt = null;
		ResultSet rs = null;
		try {
			// 创建 SimpleDBData
			SimpleDBData sdb = new SimpleDBData();
			// 创建 ResultSet
			conn = DatabasePoolManager.getInstance().getDataPoolByName("unittest_mysql8").getConnection();
			stmt = conn.createStatement();
			boolean queryOk = stmt.execute("select * from mysql_others_data");
			if(!queryOk) throw new Exception("执行 sql 语句没有返回值。请检查！");
			rs = stmt.getResultSet();
			
			// ResultSet 转为 SimpleDBData
			DBStaticUtil.loadSimpleDBData(sdb, rs);
			
			// 结果比对
			assertEquals(2, sdb.getColumnClassName().size());
			assertEquals(2, sdb.getColumnName().size());
			assertEquals(2, sdb.getColumnTypeName().size());
			assertEquals(2, sdb.getData().length); // 就2条测试数据
			assertEquals(2, sdb.getData()[0].length); // 2个字段
			assertTrue(StrUtil.isEmptyString(sdb.getResponseInfo()));
			assertEquals(DBStaticUtil.OK, sdb.getResponseStatus());
			
			// ========= 然后 一个个比对 数据类型 和 数据结果
			Stdout.pl(sdb);
			
			// 这里校验 JDBC 返回的 java 类名。避免有些特殊的返回信息，没有发现并处理。
			assertEquals(0, sdb.getColumnClassName()
								.stream()
								.filter(n->!PatternUtil.matches("[a-z0-9]+(\\.[a-z0-9]+)*", n, Pattern.CASE_INSENSITIVE))
								.count());
			
			// 1 data_sid
			assertEquals(String.class.getTypeName(), sdb.getColumnClassName().get(0));
			assertEquals("data_sid", sdb.getColumnName().get(0).toLowerCase());
			assertEquals("VARCHAR", sdb.getColumnTypeName().get(0).toUpperCase());
			assertTrue(sdb.getData()[0][0] instanceof String);
			assertTrue(sdb.getData()[1][0] instanceof String);
			assertEquals("O0000000001", (String)sdb.getData()[0][0]);
			assertEquals("O0000000002", (String)sdb.getData()[1][0]);
			
			// 2 data_json
			assertEquals(String.class.getTypeName(), sdb.getColumnClassName().get(1));
			assertEquals("data_json", sdb.getColumnName().get(1).toLowerCase());
			assertEquals("JSON", sdb.getColumnTypeName().get(1).toUpperCase());
			assertTrue(sdb.getData()[0][1] instanceof String);
			assertTrue(sdb.getData()[1][1] instanceof String);
			assertEquals("{\"age\": 30, \"name\": \"Tom\", \"tags\": [\"vip\", \"beta\"]}", (String)sdb.getData()[0][1]);
			assertEquals("{\"age\": 44, \"name\": \"Jack\", \"tags\": [\"admin\"]}", (String)sdb.getData()[1][1]);
			
			// 回收 sdb 资源
			sdb.destroy();
			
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
	 * 这里测试的是 SQL语句的字段带有别名的数据。比如：select 1 as ID ; 这里字段名为 ID
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void test6SQLAlias() throws Exception {
		
		// 因为需要连接数据库，所以要保证连接相关对象的资源能释放
		Connection conn = null;
		Statement stmt = null;
		ResultSet rs = null;
		try {
			// 创建 SimpleDBData
			SimpleDBData sdb = new SimpleDBData();
			// 创建 ResultSet
			conn = DatabasePoolManager.getInstance().getDataPoolByName("unittest_mysql8").getConnection();
			stmt = conn.createStatement();
			boolean queryOk = stmt.execute("select 1 as COL_1, 'AAA' as COL_2"); // 这里直接查询 2个虚构字段，看看 COL_1 和 COL_2 能不能获取到
			if(!queryOk) throw new Exception("执行 sql 语句没有返回值。请检查！");
			rs = stmt.getResultSet();
			
			// ResultSet 转为 SimpleDBData
			DBStaticUtil.loadSimpleDBData(sdb, rs);
			
			// 结果比对
			assertEquals(2, sdb.getColumnClassName().size());
			assertEquals(2, sdb.getColumnName().size());
			assertEquals(2, sdb.getColumnTypeName().size());
			assertEquals(1, sdb.getData().length); // 就1条测试数据
			assertEquals(2, sdb.getData()[0].length); // 2个字段
			assertTrue(StrUtil.isEmptyString(sdb.getResponseInfo()));
			assertEquals(DBStaticUtil.OK, sdb.getResponseStatus());
			
			// ========= 然后 一个个比对 数据类型 和 数据结果
			Stdout.pl(sdb);
			
			// ========= 主要检测 COL_1 和 COl_2 这2个别名，有没有获取到。因为，这不是表的字段，是虚构的别名
			List<String> colNames = sdb.getColumnName();
			assertTrue("COL_1".equalsIgnoreCase(colNames.get(0)));
			assertTrue("COL_2".equalsIgnoreCase(colNames.get(1)));

			// 回收 sdb 资源
			sdb.destroy();
			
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
