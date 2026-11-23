/******************************************************************************************************

This file "MySQLValueToStringTester1.java" is part of project "pdc-common-database" , which is belong to Michael Pang (It's Me).
In my license, all codes can be shared free of charge. 
However, if it is used for commercial purposes, I need to be notified.
Here is my email "pangdongcan@live.com"

Copyright (c) 2022 - 2026 Michael Pang.

*******************************************************************************************************/
package net.mickarea.tools.models.query.abstracts.impls;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import net.mickarea.tools.utils.database.DBSQLInjectionUtil;

/**
 * 这是 net.mickarea.tools.models.query.abstracts.impls.MySQLValueToString 类的单元测试
 * <p>因为 MySQLValueToString 类是继承 ADBValueToString 类，然后重写了部分方法。所以测试重写的部分就行了。ADBValueToString 类已经有独立的单元测试</p>
 * @author Michael Pang (Dongcan Pang)
 * @since 2026年11月23日
 */
public class MySQLValueToStringTester1 {

	/**
	 * 构造函数测试 MySQLValueToString()
	 */
	@Test
	void testConstructor1() throws Exception {
		
		// 创建对象
		MySQLValueToString mysql1 = new MySQLValueToString();
		
		// 检查初始状态
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, mysql1.getTargetDbType()); // 默认是 mysql
		
		// setter 测试。异常值
		mysql1.setTargetDbType(null);
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, mysql1.getTargetDbType());
		mysql1.setTargetDbType("");
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, mysql1.getTargetDbType());
		mysql1.setTargetDbType(" ");
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, mysql1.getTargetDbType());
		mysql1.setTargetDbType("    ");
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, mysql1.getTargetDbType());
		mysql1.setTargetDbType("aaaa");
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, mysql1.getTargetDbType());
		// 正常值 
		mysql1.setTargetDbType(DBSQLInjectionUtil.DBTYPE_DB2);
		assertEquals(DBSQLInjectionUtil.DBTYPE_DB2, mysql1.getTargetDbType());
		mysql1.setTargetDbType(DBSQLInjectionUtil.DBTYPE_DEFAULT);
		assertEquals(DBSQLInjectionUtil.DBTYPE_DEFAULT, mysql1.getTargetDbType());
		mysql1.setTargetDbType(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER);
		assertEquals(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER, mysql1.getTargetDbType());
		mysql1.setTargetDbType(DBSQLInjectionUtil.DBTYPE_MYSQL_ANSI);
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL_ANSI, mysql1.getTargetDbType());
		mysql1.setTargetDbType(DBSQLInjectionUtil.DBTYPE_MYSQL);
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, mysql1.getTargetDbType());
		mysql1.setTargetDbType(DBSQLInjectionUtil.DBTYPE_ORACLE);
		assertEquals(DBSQLInjectionUtil.DBTYPE_ORACLE, mysql1.getTargetDbType());
		
	}
	
	/**
	 * 构造函数测试 MySQLValueToString(String dbType)
	 */
	@Test
	void testConstructor2() throws Exception {
		
		// 构建一个对象
		MySQLValueToString m1 = new MySQLValueToString(null);
		MySQLValueToString m2 = new MySQLValueToString("");
		MySQLValueToString m3 = new MySQLValueToString(" ");
		MySQLValueToString m4 = new MySQLValueToString("     ");
		MySQLValueToString m5 = new MySQLValueToString("aaaaaa");
		// 
		MySQLValueToString m6 = new MySQLValueToString(DBSQLInjectionUtil.DBTYPE_DB2);
		MySQLValueToString m7 = new MySQLValueToString(DBSQLInjectionUtil.DBTYPE_DEFAULT);
		MySQLValueToString m8 = new MySQLValueToString(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER);
		MySQLValueToString m9 = new MySQLValueToString(DBSQLInjectionUtil.DBTYPE_MYSQL_ANSI);
		MySQLValueToString m10 = new MySQLValueToString(DBSQLInjectionUtil.DBTYPE_MYSQL);
		MySQLValueToString m11 = new MySQLValueToString(DBSQLInjectionUtil.DBTYPE_ORACLE);
		
		// 结果比对
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, m1.getTargetDbType());
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, m2.getTargetDbType());
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, m3.getTargetDbType());
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, m4.getTargetDbType());
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, m5.getTargetDbType());
		// 
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, m6.getTargetDbType());
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, m7.getTargetDbType());
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, m8.getTargetDbType());
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL_ANSI, m9.getTargetDbType()); // 只有 mysql 和 mysql_ansi 可以设置
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, m10.getTargetDbType()); // 只有 mysql 和 mysql_ansi 可以设置
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, m11.getTargetDbType());
		
	}
	
	/**
	 * 测试 valueToString(Object oriValue) 方法。这里对于 数字、日期、布尔 等等类型信息，进行了重写实现代码。
	 * <p>主要是对于一些类型的数据，进行针对性处理，不简单加 单引号。</p>
	 * @throws Exception
	 */
	@Test
	void testValueToString_mysql() throws Exception {
		
		// ========================================= 默认是 mysql 的防注入
		MySQLValueToString test1 = new MySQLValueToString();
		// null 处理
		assertEquals("null", test1.valueToString(null));
		// 字符串类型 + 防注入测试
		assertEquals("'null'", test1.valueToString("null"));
		assertEquals("' '", test1.valueToString(" "));
		assertEquals("' a '", test1.valueToString(" a "));
		assertEquals("'\\\\ \\\" \\% \\' \\_ \\= \\; abcdef ` ...'", test1.valueToString("\\ \" % ' _ = ; abcdef ` ..."));
		// 8 种基本数据类型（byte、short、int、long、float、double、char、boolean）+ 8种对应的引用类型
		assertEquals("1", test1.valueToString((byte)1));
		assertEquals("2", test1.valueToString((short)2));
		assertEquals("3", test1.valueToString(3));
		assertEquals("4", test1.valueToString(4L));
		assertEquals("3.14", test1.valueToString(3.14f));
		assertEquals("2.12356", test1.valueToString(2.12356));
		assertEquals("'a'", test1.valueToString('a'));
		assertEquals("1", test1.valueToString(true));
		assertEquals("0", test1.valueToString(false));
		assertEquals("1", test1.valueToString(new Byte((byte)1)));
		assertEquals("2", test1.valueToString(new Short((short)2)));
		assertEquals("3", test1.valueToString(new Integer(3)));
		assertEquals("4", test1.valueToString(new Long(4)));
		assertEquals("3.14", test1.valueToString(new Float(3.14)));
		assertEquals("2.12356", test1.valueToString(new Double(2.12356)));
		assertEquals("'a'", test1.valueToString(new Character('a')));
		assertEquals("1", test1.valueToString(new Boolean(true)));
		assertEquals("0", test1.valueToString(new Boolean(false)));
		// 大数字 BigDecimal 类型
		assertEquals("-1", test1.valueToString(new BigDecimal("-1")));
		assertEquals("0", test1.valueToString(new BigDecimal("0")));
		assertEquals("1", test1.valueToString(new BigDecimal("1")));
		// 这里超出了 long 的最大值，会截取
		assertEquals("-5670419503621182411", test1.valueToString(new BigDecimal("123456789012345678901")));
		assertEquals("1.2345678901", test1.valueToString(new BigDecimal("1.23456789012345678901")));
		// 日期(java.sql.Date, java.util.Date, LocalDate)
		long dateStamp = LocalDate.parse("2012-12-21").atStartOfDay(ZoneOffset.ofHours(8)).toInstant().toEpochMilli();
		assertEquals("'2012-12-21 00:00:00.0'", test1.valueToString(new java.sql.Date(dateStamp)));
		assertEquals("'2012-12-21 00:00:00.0'", test1.valueToString(new java.util.Date(dateStamp)));
		assertEquals("'2012-12-21'", test1.valueToString(Instant.ofEpochMilli(dateStamp)
																.atZone(ZoneOffset.ofHours(8))
																.toLocalDate()));
		// 时间(java.sql.Timestamp, LocalDateTime, java.util.Date)
		long timeStamp = LocalDateTime.parse("2012-12-21T10:30:00.123").atZone(ZoneOffset.ofHours(8)).toInstant().toEpochMilli();
		assertEquals("'2012-12-21 10:30:00.123'", test1.valueToString(new java.sql.Timestamp(timeStamp)));
		assertEquals("'2012-12-21 10:30:00.123'", test1.valueToString(new java.util.Date(timeStamp)));
		assertEquals("'2012-12-21T10:30:00.123'", test1.valueToString(Instant.ofEpochMilli(timeStamp)
																			.atZone(ZoneOffset.ofHours(8))
																			.toLocalDateTime()));
		
	}
	
	/**
	 * 测试 valueToString(Object oriValue) 方法。这里对于 数字、日期、布尔 等等类型信息，进行了重写实现代码。
	 * @throws Exception
	 */
	@Test
	void testValueToString_mysqlansi() throws Exception {
		
		// ========================================= 这是 mysql_ansi 的防注入，只处理单引号 ' 
		MySQLValueToString test2 = new MySQLValueToString(DBSQLInjectionUtil.DBTYPE_MYSQL_ANSI);
		// null 处理
		assertEquals("null", test2.valueToString(null));
		// 字符串类型 + 防注入测试
		assertEquals("'null'", test2.valueToString("null"));
		assertEquals("' '", test2.valueToString(" "));
		assertEquals("' a '", test2.valueToString(" a "));
		assertEquals("'\\ \" % '' _ = ; abcdef ` ...'", test2.valueToString("\\ \" % ' _ = ; abcdef ` ..."));
		// 8 种基本数据类型（byte、short、int、long、float、double、char、boolean）+ 8种对应的引用类型
		assertEquals("1", test2.valueToString((byte)1));
		assertEquals("2", test2.valueToString((short)2));
		assertEquals("3", test2.valueToString(3));
		assertEquals("4", test2.valueToString(4L));
		assertEquals("3.14", test2.valueToString(3.14f));
		assertEquals("2.12356", test2.valueToString(2.12356));
		assertEquals("'a'", test2.valueToString('a'));
		assertEquals("1", test2.valueToString(true));
		assertEquals("0", test2.valueToString(false));
		assertEquals("1", test2.valueToString(new Byte((byte)1)));
		assertEquals("2", test2.valueToString(new Short((short)2)));
		assertEquals("3", test2.valueToString(new Integer(3)));
		assertEquals("4", test2.valueToString(new Long(4)));
		assertEquals("3.14", test2.valueToString(new Float(3.14)));
		assertEquals("2.12356", test2.valueToString(new Double(2.12356)));
		assertEquals("'a'", test2.valueToString(new Character('a')));
		assertEquals("1", test2.valueToString(new Boolean(true)));
		assertEquals("0", test2.valueToString(new Boolean(false)));
		// 大数字 BigDecimal 类型
		assertEquals("-1", test2.valueToString(new BigDecimal("-1")));
		assertEquals("0", test2.valueToString(new BigDecimal("0")));
		assertEquals("1", test2.valueToString(new BigDecimal("1")));
		// 这里超出了 long 的最大值，会截取
		assertEquals("-5670419503621182411", test2.valueToString(new BigDecimal("123456789012345678901")));
		assertEquals("1.2345678901", test2.valueToString(new BigDecimal("1.23456789012345678901")));
		// 日期(java.sql.Date, java.util.Date, LocalDate)
		long dateStamp = LocalDate.parse("2012-12-21").atStartOfDay(ZoneOffset.ofHours(8)).toInstant().toEpochMilli();
		assertEquals("'2012-12-21 00:00:00.0'", test2.valueToString(new java.sql.Date(dateStamp)));
		assertEquals("'2012-12-21 00:00:00.0'", test2.valueToString(new java.util.Date(dateStamp)));
		assertEquals("'2012-12-21'", test2.valueToString(Instant.ofEpochMilli(dateStamp)
																.atZone(ZoneOffset.ofHours(8))
																.toLocalDate()));
		// 时间(java.sql.Timestamp, LocalDateTime, java.util.Date)
		long timeStamp = LocalDateTime.parse("2012-12-21T10:30:00.123").atZone(ZoneOffset.ofHours(8)).toInstant().toEpochMilli();
		assertEquals("'2012-12-21 10:30:00.123'", test2.valueToString(new java.sql.Timestamp(timeStamp)));
		assertEquals("'2012-12-21 10:30:00.123'", test2.valueToString(new java.util.Date(timeStamp)));
		assertEquals("'2012-12-21T10:30:00.123'", test2.valueToString(Instant.ofEpochMilli(timeStamp)
																			.atZone(ZoneOffset.ofHours(8))
																			.toLocalDateTime()));
		
	}
	
}
