/******************************************************************************************************

This file "OracleValueToStringTester1.java" is part of project "pdc-common-database" , which is belong to Michael Pang (It's Me).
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
 * 这是 net.mickarea.tools.models.query.abstracts.impls.OracleValueToString 类的单元测试
 * <p>因为 OracleValueToString 类是继承 ADBValueToString 类，然后重写了部分方法。所以测试重写的部分就行了。ADBValueToString 类已经有独立的单元测试</p>
 * @author Michael Pang (Dongcan Pang)
 * @since 2026年11月23日
 */
public class OracleValueToStringTester1 {

	/**
	 * 这里测试的是 构造函数 OracleValueToString() 
	 * @throws Exception
	 */
	@Test
	void testConstructor1() throws Exception {
		
		// 创建一个对象
		OracleValueToString o1 = new OracleValueToString();
		
		// 检测初始状态
		assertEquals(DBSQLInjectionUtil.DBTYPE_ORACLE, o1.getTargetDbType());
		
	}
	
	/**
	 * 测试函数 valueToString(Object oriValue)
	 * @throws Exception
	 */
	@Test
	void testValueToString() throws Exception {
		
		// ========================================= 这是 oracle 的防注入，只处理单引号 ' 
		OracleValueToString o2 = new OracleValueToString();
		// null 处理
		assertEquals("null", o2.valueToString(null));
		// 字符串类型 + 防注入测试
		assertEquals("'null'", o2.valueToString("null"));
		assertEquals("' '", o2.valueToString(" "));
		assertEquals("' a '", o2.valueToString(" a "));
		assertEquals("'\\ \" % '' _ = ; abcdef ` ...'", o2.valueToString("\\ \" % ' _ = ; abcdef ` ..."));
		// 8 种基本数据类型（byte、short、int、long、float、double、char、boolean）+ 8种对应的引用类型
		assertEquals("1", o2.valueToString((byte)1));
		assertEquals("2", o2.valueToString((short)2));
		assertEquals("3", o2.valueToString(3));
		assertEquals("4", o2.valueToString(4L));
		assertEquals("3.14", o2.valueToString(3.14f));
		assertEquals("2.12356", o2.valueToString(2.12356));
		assertEquals("'a'", o2.valueToString('a'));
		assertEquals("1", o2.valueToString(true));
		assertEquals("0", o2.valueToString(false));
		assertEquals("1", o2.valueToString(new Byte((byte)1)));
		assertEquals("2", o2.valueToString(new Short((short)2)));
		assertEquals("3", o2.valueToString(new Integer(3)));
		assertEquals("4", o2.valueToString(new Long(4)));
		assertEquals("3.14", o2.valueToString(new Float(3.14)));
		assertEquals("2.12356", o2.valueToString(new Double(2.12356)));
		assertEquals("'a'", o2.valueToString(new Character('a')));
		assertEquals("1", o2.valueToString(new Boolean(true)));
		assertEquals("0", o2.valueToString(new Boolean(false)));
		// 大数字 BigDecimal 类型
		assertEquals("-1", o2.valueToString(new BigDecimal("-1")));
		assertEquals("0", o2.valueToString(new BigDecimal("0")));
		assertEquals("1", o2.valueToString(new BigDecimal("1")));
		// 这里超出了 long 的最大值，会截取
		assertEquals("-5670419503621182411", o2.valueToString(new BigDecimal("123456789012345678901")));
		assertEquals("1.2345678901", o2.valueToString(new BigDecimal("1.23456789012345678901")));
		// 日期(java.sql.Date, java.util.Date, LocalDate)
		long dateStamp = LocalDate.parse("2012-12-21").atStartOfDay(ZoneOffset.ofHours(8)).toInstant().toEpochMilli();
		assertEquals("timestamp '2012-12-21 00:00:00.0'", o2.valueToString(new java.sql.Date(dateStamp)));
		assertEquals("timestamp '2012-12-21 00:00:00.0'", o2.valueToString(new java.util.Date(dateStamp)));
		assertEquals("date '2012-12-21'", o2.valueToString(Instant.ofEpochMilli(dateStamp)
																.atZone(ZoneOffset.ofHours(8))
																.toLocalDate()));
		// 时间(java.sql.Timestamp, LocalDateTime, java.util.Date)
		long timeStamp = LocalDateTime.parse("2012-12-21T10:30:00.123").atZone(ZoneOffset.ofHours(8)).toInstant().toEpochMilli();
		assertEquals("timestamp '2012-12-21 10:30:00.123'", o2.valueToString(new java.sql.Timestamp(timeStamp)));
		assertEquals("timestamp '2012-12-21 10:30:00.123'", o2.valueToString(new java.util.Date(timeStamp)));
		assertEquals("timestamp '2012-12-21 10:30:00.123'", o2.valueToString(Instant.ofEpochMilli(timeStamp)
																			.atZone(ZoneOffset.ofHours(8))
																			.toLocalDateTime()));
		
	}
	
}
