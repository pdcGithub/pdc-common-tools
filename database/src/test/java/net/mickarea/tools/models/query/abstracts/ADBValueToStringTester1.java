/******************************************************************************************************

This file "ADBValueToStringTester1.java" is part of project "pdc-common-database" , which is belong to Michael Pang (It's Me).
In my license, all codes can be shared free of charge. 
However, if it is used for commercial purposes, I need to be notified.
Here is my email "pangdongcan@live.com"

Copyright (c) 2022 - 2026 Michael Pang.

*******************************************************************************************************/
package net.mickarea.tools.models.query.abstracts;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import net.mickarea.tools.utils.Stdout;
import net.mickarea.tools.utils.database.DBSQLInjectionUtil;

/**
 * 这是关于 net.mickarea.tools.models.query.abstracts.ADBValueToString 类的单元测试
 * @author Michael Pang (Dongcan Pang)
 * @since 2026年11月20日
 */
public class ADBValueToStringTester1 {

	/**
	 * 这里测试的是 构造函数 ADBValueToString()
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void testConstructor1() throws Exception {
		
		// 构建一个对象
		MyValueToString m1 = new MyValueToString();
		
		// 检查初始状态
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, m1.getTargetDbType()); // 默认是 mysql
		
		// setter 测试。异常值
		m1.setTargetDbType(null);
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, m1.getTargetDbType());
		m1.setTargetDbType("");
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, m1.getTargetDbType());
		m1.setTargetDbType(" ");
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, m1.getTargetDbType());
		m1.setTargetDbType("    ");
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, m1.getTargetDbType());
		m1.setTargetDbType("aaaa");
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, m1.getTargetDbType());
		// 正常值
		m1.setTargetDbType(DBSQLInjectionUtil.DBTYPE_DB2);
		assertEquals(DBSQLInjectionUtil.DBTYPE_DB2, m1.getTargetDbType());
		m1.setTargetDbType(DBSQLInjectionUtil.DBTYPE_DEFAULT);
		assertEquals(DBSQLInjectionUtil.DBTYPE_DEFAULT, m1.getTargetDbType());
		m1.setTargetDbType(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER);
		assertEquals(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER, m1.getTargetDbType());
		m1.setTargetDbType(DBSQLInjectionUtil.DBTYPE_MYSQL_ANSI);
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL_ANSI, m1.getTargetDbType());
		m1.setTargetDbType(DBSQLInjectionUtil.DBTYPE_MYSQL);
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, m1.getTargetDbType());
		m1.setTargetDbType(DBSQLInjectionUtil.DBTYPE_ORACLE);
		assertEquals(DBSQLInjectionUtil.DBTYPE_ORACLE, m1.getTargetDbType());
		
	}
	
	/**
	 * 这里测试的是 构造函数 ADBValueToString(String targetDbType)
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void testConstructor2() throws Exception {
		
		// 构建一个对象
		MyValueToString m1 = new MyValueToString(null);
		MyValueToString m2 = new MyValueToString("");
		MyValueToString m3 = new MyValueToString(" ");
		MyValueToString m4 = new MyValueToString("     ");
		MyValueToString m5 = new MyValueToString("aaaaaa");
		// 
		MyValueToString m6 = new MyValueToString(DBSQLInjectionUtil.DBTYPE_DB2);
		MyValueToString m7 = new MyValueToString(DBSQLInjectionUtil.DBTYPE_DEFAULT);
		MyValueToString m8 = new MyValueToString(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER);
		MyValueToString m9 = new MyValueToString(DBSQLInjectionUtil.DBTYPE_MYSQL_ANSI);
		MyValueToString m10 = new MyValueToString(DBSQLInjectionUtil.DBTYPE_MYSQL);
		MyValueToString m11 = new MyValueToString(DBSQLInjectionUtil.DBTYPE_ORACLE);
		
		// 结果比对
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, m1.getTargetDbType());
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, m2.getTargetDbType());
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, m3.getTargetDbType());
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, m4.getTargetDbType());
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, m5.getTargetDbType());
		// 
		assertEquals(DBSQLInjectionUtil.DBTYPE_DB2, m6.getTargetDbType());
		assertEquals(DBSQLInjectionUtil.DBTYPE_DEFAULT, m7.getTargetDbType());
		assertEquals(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER, m8.getTargetDbType());
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL_ANSI, m9.getTargetDbType());
		assertEquals(DBSQLInjectionUtil.DBTYPE_MYSQL, m10.getTargetDbType());
		assertEquals(DBSQLInjectionUtil.DBTYPE_ORACLE, m11.getTargetDbType());
		
	}
	
	/**
	 * 这里测试的是 valueToString 方法
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void testValueToString_mysql() throws Exception {
		
		// 对于默认的 valueToString 方法，他全都是按照字符串处理。比如：3.14 会 处理为 '3.14' 这样的形式。
		//                               同时还会根据 dbtype 进行防注入处理
		
		// =========================================   默认是 mysql 的防注入
		MyValueToString test1 = new MyValueToString();
		// null 处理
		assertEquals("'null'", test1.valueToString(null));
		// 字符串类型 + 防注入测试
		assertEquals("'null'", test1.valueToString("null"));
		assertEquals("' '", test1.valueToString(" "));
		assertEquals("' a '", test1.valueToString(" a "));
		assertEquals("'\\\\ \\\" \\% \\' \\_ \\= \\; abcdef ` ...'", test1.valueToString("\\ \" % ' _ = ; abcdef ` ..."));
		// 8 种基本数据类型（byte、short、int、long、float、double、char、boolean）+ 8种对应的引用类型
		assertEquals("'1'", test1.valueToString((byte)1));
		assertEquals("'2'", test1.valueToString((short)2));
		assertEquals("'3'", test1.valueToString(3));
		assertEquals("'4'", test1.valueToString(4L));
		assertEquals("'3.14'", test1.valueToString(3.14f));
		assertEquals("'2.12356'", test1.valueToString(2.12356));
		assertEquals("'a'", test1.valueToString('a'));
		assertEquals("'true'", test1.valueToString(true));
		assertEquals("'false'", test1.valueToString(false));
		assertEquals("'1'", test1.valueToString(new Byte((byte)1)));
		assertEquals("'2'", test1.valueToString(new Short((short)2)));
		assertEquals("'3'", test1.valueToString(new Integer(3)));
		assertEquals("'4'", test1.valueToString(new Long(4)));
		assertEquals("'3.14'", test1.valueToString(new Float(3.14)));
		assertEquals("'2.12356'", test1.valueToString(new Double(2.12356)));
		assertEquals("'a'", test1.valueToString(new Character('a')));
		assertEquals("'true'", test1.valueToString(new Boolean(true)));
		assertEquals("'false'", test1.valueToString(new Boolean(false)));
		// 大数字 BigDecimal 类型
		assertEquals("'-1'", test1.valueToString(new BigDecimal("-1")));
		assertEquals("'0'", test1.valueToString(new BigDecimal("0")));
		assertEquals("'1'", test1.valueToString(new BigDecimal("1")));
		assertEquals("'123456789012345678901'", test1.valueToString(new BigDecimal("123456789012345678901")));
		assertEquals("'1.23456789012345678901'", test1.valueToString(new BigDecimal("1.23456789012345678901")));
		// 日期(java.sql.Date, java.util.Date, LocalDate)
		long dateStamp = LocalDate.parse("2012-12-21").atStartOfDay(ZoneOffset.ofHours(8)).toInstant().toEpochMilli();
		assertEquals("'2012-12-21'", test1.valueToString(new java.sql.Date(dateStamp)));
		assertEquals("'Fri Dec 21 00:00:00 CST 2012'", test1.valueToString(new java.util.Date(dateStamp)));
		assertEquals("'2012-12-21'", test1.valueToString(Instant.ofEpochMilli(dateStamp)
																.atZone(ZoneOffset.ofHours(8))
																.toLocalDate()));
		// 时间(java.sql.Timestamp, LocalDateTime, java.util.Date)
		long timeStamp = LocalDateTime.parse("2012-12-21T10:30:00.123").atZone(ZoneOffset.ofHours(8)).toInstant().toEpochMilli();
		assertEquals("'2012-12-21 10:30:00.123'", test1.valueToString(new java.sql.Timestamp(timeStamp)));
		assertEquals("'Fri Dec 21 10:30:00 CST 2012'", test1.valueToString(new java.util.Date(timeStamp)));
		assertEquals("'2012-12-21T10:30:00.123'", test1.valueToString(Instant.ofEpochMilli(timeStamp)
																			.atZone(ZoneOffset.ofHours(8))
																			.toLocalDateTime()));
		
	}
	
	/**
	 * 这里测试的是 valueToString 方法
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void testValueToString_mysqlansi() throws Exception {
		
		// 对于默认的 valueToString 方法，他全都是按照字符串处理。比如：3.14 会 处理为 '3.14' 这样的形式。
		//                               同时还会根据 dbtype 进行防注入处理
		
		// =========================================   这里是 mysql_ansi 方式，只处理 单引号 '
		MyValueToString test2 = new MyValueToString(DBSQLInjectionUtil.DBTYPE_MYSQL_ANSI);
		// null 处理
		assertEquals("'null'", test2.valueToString(null));
		// 字符串类型 + 防注入测试
		assertEquals("'null'", test2.valueToString("null"));
		assertEquals("' '", test2.valueToString(" "));
		assertEquals("' a '", test2.valueToString(" a "));
		assertEquals("'\\ \" % '' _ = ; abcdef ` ...'", test2.valueToString("\\ \" % ' _ = ; abcdef ` ..."));
		// 8 种基本数据类型（byte、short、int、long、float、double、char、boolean）+ 8种对应的引用类型
		assertEquals("'1'", test2.valueToString((byte)1));
		assertEquals("'2'", test2.valueToString((short)2));
		assertEquals("'3'", test2.valueToString(3));
		assertEquals("'4'", test2.valueToString(4L));
		assertEquals("'3.14'", test2.valueToString(3.14f));
		assertEquals("'2.12356'", test2.valueToString(2.12356));
		assertEquals("'a'", test2.valueToString('a'));
		assertEquals("'true'", test2.valueToString(true));
		assertEquals("'false'", test2.valueToString(false));
		assertEquals("'1'", test2.valueToString(new Byte((byte)1)));
		assertEquals("'2'", test2.valueToString(new Short((short)2)));
		assertEquals("'3'", test2.valueToString(new Integer(3)));
		assertEquals("'4'", test2.valueToString(new Long(4)));
		assertEquals("'3.14'", test2.valueToString(new Float(3.14)));
		assertEquals("'2.12356'", test2.valueToString(new Double(2.12356)));
		assertEquals("'a'", test2.valueToString(new Character('a')));
		assertEquals("'true'", test2.valueToString(new Boolean(true)));
		assertEquals("'false'", test2.valueToString(new Boolean(false)));
		// 大数字 BigDecimal 类型
		assertEquals("'-1'", test2.valueToString(new BigDecimal("-1")));
		assertEquals("'0'", test2.valueToString(new BigDecimal("0")));
		assertEquals("'1'", test2.valueToString(new BigDecimal("1")));
		assertEquals("'123456789012345678901'", test2.valueToString(new BigDecimal("123456789012345678901")));
		assertEquals("'1.23456789012345678901'", test2.valueToString(new BigDecimal("1.23456789012345678901")));
		// 日期(java.sql.Date, java.util.Date, LocalDate)
		long dateStamp = LocalDate.parse("2012-12-21").atStartOfDay(ZoneOffset.ofHours(8)).toInstant().toEpochMilli();
		assertEquals("'2012-12-21'", test2.valueToString(new java.sql.Date(dateStamp)));
		assertEquals("'Fri Dec 21 00:00:00 CST 2012'", test2.valueToString(new java.util.Date(dateStamp)));
		assertEquals("'2012-12-21'", test2.valueToString(Instant.ofEpochMilli(dateStamp)
																.atZone(ZoneOffset.ofHours(8))
																.toLocalDate()));
		// 时间(java.sql.Timestamp, LocalDateTime, java.util.Date)
		long timeStamp = LocalDateTime.parse("2012-12-21T10:30:00.123").atZone(ZoneOffset.ofHours(8)).toInstant().toEpochMilli();
		assertEquals("'2012-12-21 10:30:00.123'", test2.valueToString(new java.sql.Timestamp(timeStamp)));
		assertEquals("'Fri Dec 21 10:30:00 CST 2012'", test2.valueToString(new java.util.Date(timeStamp)));
		assertEquals("'2012-12-21T10:30:00.123'", test2.valueToString(Instant.ofEpochMilli(timeStamp)
																			.atZone(ZoneOffset.ofHours(8))
																			.toLocalDateTime()));
		
	}
	
	/**
	 * 这里测试的是 valueToString 方法
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void testValueToString_oracle() throws Exception {
		
		// 对于默认的 valueToString 方法，他全都是按照字符串处理。比如：3.14 会 处理为 '3.14' 这样的形式。
		//                               同时还会根据 dbtype 进行防注入处理
		
		// =========================================   这里是 oracle 方式，只处理 单引号 '
		MyValueToString test3 = new MyValueToString(DBSQLInjectionUtil.DBTYPE_ORACLE);
		// null 处理
		assertEquals("'null'", test3.valueToString(null));
		// 字符串类型 + 防注入测试
		assertEquals("'null'", test3.valueToString("null"));
		assertEquals("' '", test3.valueToString(" "));
		assertEquals("' a '", test3.valueToString(" a "));
		assertEquals("'\\ \" % '' _ = ; abcdef ` ...'", test3.valueToString("\\ \" % ' _ = ; abcdef ` ..."));
		// 8 种基本数据类型（byte、short、int、long、float、double、char、boolean）+ 8种对应的引用类型
		assertEquals("'1'", test3.valueToString((byte)1));
		assertEquals("'2'", test3.valueToString((short)2));
		assertEquals("'3'", test3.valueToString(3));
		assertEquals("'4'", test3.valueToString(4L));
		assertEquals("'3.14'", test3.valueToString(3.14f));
		assertEquals("'2.12356'", test3.valueToString(2.12356));
		assertEquals("'a'", test3.valueToString('a'));
		assertEquals("'true'", test3.valueToString(true));
		assertEquals("'false'", test3.valueToString(false));
		assertEquals("'1'", test3.valueToString(new Byte((byte)1)));
		assertEquals("'2'", test3.valueToString(new Short((short)2)));
		assertEquals("'3'", test3.valueToString(new Integer(3)));
		assertEquals("'4'", test3.valueToString(new Long(4)));
		assertEquals("'3.14'", test3.valueToString(new Float(3.14)));
		assertEquals("'2.12356'", test3.valueToString(new Double(2.12356)));
		assertEquals("'a'", test3.valueToString(new Character('a')));
		assertEquals("'true'", test3.valueToString(new Boolean(true)));
		assertEquals("'false'", test3.valueToString(new Boolean(false)));
		// 大数字 BigDecimal 类型
		assertEquals("'-1'", test3.valueToString(new BigDecimal("-1")));
		assertEquals("'0'", test3.valueToString(new BigDecimal("0")));
		assertEquals("'1'", test3.valueToString(new BigDecimal("1")));
		assertEquals("'123456789012345678901'", test3.valueToString(new BigDecimal("123456789012345678901")));
		assertEquals("'1.23456789012345678901'", test3.valueToString(new BigDecimal("1.23456789012345678901")));
		// 日期(java.sql.Date, java.util.Date, LocalDate)
		long dateStamp = LocalDate.parse("2012-12-21").atStartOfDay(ZoneOffset.ofHours(8)).toInstant().toEpochMilli();
		assertEquals("'2012-12-21'", test3.valueToString(new java.sql.Date(dateStamp)));
		assertEquals("'Fri Dec 21 00:00:00 CST 2012'", test3.valueToString(new java.util.Date(dateStamp)));
		assertEquals("'2012-12-21'", test3.valueToString(Instant.ofEpochMilli(dateStamp)
																.atZone(ZoneOffset.ofHours(8))
																.toLocalDate()));
		// 时间(java.sql.Timestamp, LocalDateTime, java.util.Date)
		long timeStamp = LocalDateTime.parse("2012-12-21T10:30:00.123").atZone(ZoneOffset.ofHours(8)).toInstant().toEpochMilli();
		assertEquals("'2012-12-21 10:30:00.123'", test3.valueToString(new java.sql.Timestamp(timeStamp)));
		assertEquals("'Fri Dec 21 10:30:00 CST 2012'", test3.valueToString(new java.util.Date(timeStamp)));
		assertEquals("'2012-12-21T10:30:00.123'", test3.valueToString(Instant.ofEpochMilli(timeStamp)
																			.atZone(ZoneOffset.ofHours(8))
																			.toLocalDateTime()));
		
	}
	
	/**
	 * 这里测试的是 valueToString 方法
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void testValueToString_sqlserver() throws Exception {
		
		// 对于默认的 valueToString 方法，他全都是按照字符串处理。比如：3.14 会 处理为 '3.14' 这样的形式。
		//                               同时还会根据 dbtype 进行防注入处理
		
		// =========================================   这里是 sql server 方式，只处理 单引号 '
		MyValueToString test4 = new MyValueToString(DBSQLInjectionUtil.DBTYPE_MS_SQLSERVER);
		// null 处理
		assertEquals("'null'", test4.valueToString(null));
		// 字符串类型 + 防注入测试
		assertEquals("'null'", test4.valueToString("null"));
		assertEquals("' '", test4.valueToString(" "));
		assertEquals("' a '", test4.valueToString(" a "));
		assertEquals("'\\ \" % '' _ = ; abcdef ` ...'", test4.valueToString("\\ \" % ' _ = ; abcdef ` ..."));
		// 8 种基本数据类型（byte、short、int、long、float、double、char、boolean）+ 8种对应的引用类型
		assertEquals("'1'", test4.valueToString((byte)1));
		assertEquals("'2'", test4.valueToString((short)2));
		assertEquals("'3'", test4.valueToString(3));
		assertEquals("'4'", test4.valueToString(4L));
		assertEquals("'3.14'", test4.valueToString(3.14f));
		assertEquals("'2.12356'", test4.valueToString(2.12356));
		assertEquals("'a'", test4.valueToString('a'));
		assertEquals("'true'", test4.valueToString(true));
		assertEquals("'false'", test4.valueToString(false));
		assertEquals("'1'", test4.valueToString(new Byte((byte)1)));
		assertEquals("'2'", test4.valueToString(new Short((short)2)));
		assertEquals("'3'", test4.valueToString(new Integer(3)));
		assertEquals("'4'", test4.valueToString(new Long(4)));
		assertEquals("'3.14'", test4.valueToString(new Float(3.14)));
		assertEquals("'2.12356'", test4.valueToString(new Double(2.12356)));
		assertEquals("'a'", test4.valueToString(new Character('a')));
		assertEquals("'true'", test4.valueToString(new Boolean(true)));
		assertEquals("'false'", test4.valueToString(new Boolean(false)));
		// 大数字 BigDecimal 类型
		assertEquals("'-1'", test4.valueToString(new BigDecimal("-1")));
		assertEquals("'0'", test4.valueToString(new BigDecimal("0")));
		assertEquals("'1'", test4.valueToString(new BigDecimal("1")));
		assertEquals("'123456789012345678901'", test4.valueToString(new BigDecimal("123456789012345678901")));
		assertEquals("'1.23456789012345678901'", test4.valueToString(new BigDecimal("1.23456789012345678901")));
		// 日期(java.sql.Date, java.util.Date, LocalDate)
		long dateStamp = LocalDate.parse("2012-12-21").atStartOfDay(ZoneOffset.ofHours(8)).toInstant().toEpochMilli();
		assertEquals("'2012-12-21'", test4.valueToString(new java.sql.Date(dateStamp)));
		assertEquals("'Fri Dec 21 00:00:00 CST 2012'", test4.valueToString(new java.util.Date(dateStamp)));
		assertEquals("'2012-12-21'", test4.valueToString(Instant.ofEpochMilli(dateStamp)
																.atZone(ZoneOffset.ofHours(8))
																.toLocalDate()));
		// 时间(java.sql.Timestamp, LocalDateTime, java.util.Date)
		long timeStamp = LocalDateTime.parse("2012-12-21T10:30:00.123").atZone(ZoneOffset.ofHours(8)).toInstant().toEpochMilli();
		assertEquals("'2012-12-21 10:30:00.123'", test4.valueToString(new java.sql.Timestamp(timeStamp)));
		assertEquals("'Fri Dec 21 10:30:00 CST 2012'", test4.valueToString(new java.util.Date(timeStamp)));
		assertEquals("'2012-12-21T10:30:00.123'", test4.valueToString(Instant.ofEpochMilli(timeStamp)
																			.atZone(ZoneOffset.ofHours(8))
																			.toLocalDateTime()));
		
	}
	
	/**
	 * 这里测试的是 toString 方法（这里没有改造 toString 的必要。所以，保留原始的 toString 处理）
	 * @throws Exception 一些可能的异常
	 */
	@Test
	void testToString() throws Exception {
		
		// 创建一个对象
		MyValueToString test1 = new MyValueToString();
		
		// 观察输出
		Stdout.pl(test1.toString());
		
	}
	
}

/**
 * 因为抽象类不能直接 new 初始化，所以构建一个类来测试
 * @author Michael Pang (Dongcan Pang)
 * @since 2026年11月23日
 */
class MyValueToString extends ADBValueToString {
	
	/**
	 * 无参构造函数，和父类保持一致
	 */
	public MyValueToString() {
		// 构造函数，构建一个 Java 对象 转换为 SQL语句字符串信息 的 抽象类。默认情况下，它的数据库类型 是 DBTYPE_MYSQL
		super();
	}

	/**
	 * 有参构造函数，和父类保持一致
	 * @param targetDbType 一个数据类型 的字符串，参考 DBSQLInjectionUtil 的字符串常量
	 */
	public MyValueToString(String targetDbType) {
		// 构造函数，构建一个 Java 对象 转换为 SQL语句字符串信息 的 抽象类
		super(targetDbType);
	}
	
}
