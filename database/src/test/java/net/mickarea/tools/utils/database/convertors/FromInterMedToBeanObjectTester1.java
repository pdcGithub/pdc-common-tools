/******************************************************************************************************

This file "FromInterMedToBeanObjectTester1.java" is part of project "pdc-common-database" , which is belong to Michael Pang (It's Me).
In my license, all codes can be shared free of charge. 
However, if it is used for commercial purposes, I need to be notified.
Here is my email "pangdongcan@live.com"

Copyright (c) 2022 - 2026 Michael Pang.

*******************************************************************************************************/
package net.mickarea.tools.utils.database.convertors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDate;
import java.time.MonthDay;
import java.time.Year;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.DoubleAccumulator;
import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAccumulator;
import java.util.concurrent.atomic.LongAdder;

import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.io.WKTReader;

/**
 * 这是关于转换器 FromInterMedToBeanObject 的单元测试。
 * <p>这里只是简单测试下 convert方法 能否顺利转换，以及异常参数是由有处理。完整的测试，交给 loadEntityListBySimpleDBData 这个方法的测试类。</p>
 * @author Michael Pang (Dongcan Pang)
 * @since 2026年12月23日
 */
public class FromInterMedToBeanObjectTester1 {

	/**
	 * 这里 测试的是 异常的入参，看看是否会抛异常。
	 * @throws Exception 一些可能的异常。
	 */
	@Test
	void testErrParam() throws Exception {
		
		// interMedObj 为 null，则返回 null
		Object err1 = FromInterMedToBeanObject.convert(null, String.class);
		assertNull(err1);
		
		// targetType 为 null ，则抛异常 IllegalArgumentException
		IllegalArgumentException exception2 = assertThrows(IllegalArgumentException.class, ()->{
			FromInterMedToBeanObject.convert(new BigDecimal("123"), null);
		});
		assertTrue(exception2.getMessage().contains("Parameter targetType cannot"));
		
	}
	
	/**
	 * 这里测试的是 Boolean 转其它数据
	 * @throws Exception 一些可能的异常。
	 */
	@Test
	void test1BooleanData() throws Exception {
		
		// 定义 2 个 Boolean 数据，用于测试
		Boolean boolData1 = new Boolean(true);
		Boolean boolData2 = new Boolean(false);
		
		// 转 Boolean 类型
		Boolean b1 = (Boolean)FromInterMedToBeanObject.convert(boolData1, Boolean.class);
		Boolean b2 = (Boolean)FromInterMedToBeanObject.convert(boolData2, Boolean.class);
		boolean b3 = (boolean)FromInterMedToBeanObject.convert(boolData1, boolean.class);
		boolean b4 = (boolean)FromInterMedToBeanObject.convert(boolData2, boolean.class);
		assertEquals(new Boolean(true), b1);
		assertEquals(new Boolean(false), b2);
		assertEquals(true, b3);
		assertEquals(false, b4);
		
		// 转 数值 类型（Boolean 在数值映射上，本来就是 1 和 0。所以是可以转 数值的）
		Byte byte1 = (Byte)FromInterMedToBeanObject.convert(boolData1, Byte.class);
		Short short1 = (Short)FromInterMedToBeanObject.convert(boolData1, Short.class);
		Integer integer1 = (Integer)FromInterMedToBeanObject.convert(boolData1, Integer.class);
		Long long1 = (Long)FromInterMedToBeanObject.convert(boolData1, Long.class);
		Float float1 = (Float)FromInterMedToBeanObject.convert(boolData1, Float.class);
		Double double1 = (Double)FromInterMedToBeanObject.convert(boolData1, Double.class);
		// 对于数值，引用类型还有8个不常用的
		BigInteger bigInt1 = (BigInteger)FromInterMedToBeanObject.convert(boolData1, BigInteger.class); 
		BigDecimal bDecimal1 = (BigDecimal)FromInterMedToBeanObject.convert(boolData1, BigDecimal.class);
		AtomicInteger atomInt1 = (AtomicInteger)FromInterMedToBeanObject.convert(boolData1, AtomicInteger.class);
		AtomicLong atomLong1 = (AtomicLong)FromInterMedToBeanObject.convert(boolData1, AtomicLong.class);
		DoubleAccumulator doubleAccl1 = (DoubleAccumulator)FromInterMedToBeanObject.convert(boolData1, DoubleAccumulator.class);
		DoubleAdder doubleAddr1 = (DoubleAdder)FromInterMedToBeanObject.convert(boolData1, DoubleAdder.class);
		LongAccumulator longAccl1 = (LongAccumulator)FromInterMedToBeanObject.convert(boolData1, LongAccumulator.class);
		LongAdder longAddr1 = (LongAdder)FromInterMedToBeanObject.convert(boolData1, LongAdder.class);
		assertEquals(new Byte((byte)1), byte1);
		assertEquals(new Short((short)1), short1);
		assertEquals(new Integer(1), integer1);
		assertEquals(new Long(1L), long1);
		assertEquals(new Float(1.0f), float1);
		assertEquals(new Double(1.0), double1);
		assertEquals(new BigInteger("1"), bigInt1);   
		assertEquals(new BigDecimal("1"), bDecimal1); 
		assertEquals(new AtomicInteger(1).intValue(), atomInt1.intValue()); // 这里不能直接 equals 
		assertEquals(new AtomicLong(1).longValue(), atomLong1.longValue());
		assertEquals(new DoubleAccumulator((x,y)->x+y, 1).get(), doubleAccl1.get()); // 因为是计数器，所以只是比较初始值
		DoubleAdder tmp1DoubAddr = new DoubleAdder();
		tmp1DoubAddr.add(1.0);
		assertEquals(tmp1DoubAddr.sum(), doubleAddr1.sum());
		assertEquals(new LongAccumulator((x,y)->x+y, 1).get(), longAccl1.get());
		LongAdder tmp1LongAddr = new LongAdder();
		tmp1LongAddr.add(1);
		assertEquals(tmp1LongAddr.sum(), longAddr1.sum());
		//
		Byte byte2 = (Byte)FromInterMedToBeanObject.convert(boolData2, Byte.class);
		Short short2 = (Short)FromInterMedToBeanObject.convert(boolData2, Short.class);
		Integer integer2 = (Integer)FromInterMedToBeanObject.convert(boolData2, Integer.class);
		Long long2 = (Long)FromInterMedToBeanObject.convert(boolData2, Long.class);
		Float float2 = (Float)FromInterMedToBeanObject.convert(boolData2, Float.class);
		Double double2 = (Double)FromInterMedToBeanObject.convert(boolData2, Double.class);
		// 对于数值，引用类型还有8个不常用的
		BigInteger bigInt2 = (BigInteger)FromInterMedToBeanObject.convert(boolData2, BigInteger.class); 
		BigDecimal bDecimal2 = (BigDecimal)FromInterMedToBeanObject.convert(boolData2, BigDecimal.class);
		AtomicInteger atomInt2 = (AtomicInteger)FromInterMedToBeanObject.convert(boolData2, AtomicInteger.class);
		AtomicLong atomLong2 = (AtomicLong)FromInterMedToBeanObject.convert(boolData2, AtomicLong.class);
		DoubleAccumulator doubleAccl2 = (DoubleAccumulator)FromInterMedToBeanObject.convert(boolData2, DoubleAccumulator.class);
		DoubleAdder doubleAddr2 = (DoubleAdder)FromInterMedToBeanObject.convert(boolData2, DoubleAdder.class);
		LongAccumulator longAccl2 = (LongAccumulator)FromInterMedToBeanObject.convert(boolData2, LongAccumulator.class);
		LongAdder longAddr2 = (LongAdder)FromInterMedToBeanObject.convert(boolData2, LongAdder.class);
		assertEquals(new Byte((byte)0), byte2);
		assertEquals(new Short((short)0), short2);
		assertEquals(new Integer(0), integer2);
		assertEquals(new Long(0L), long2);
		assertEquals(new Float(0.0f), float2);
		assertEquals(new Double(0.0), double2);
		assertEquals(new BigInteger("0"), bigInt2);   
		assertEquals(new BigDecimal("0"), bDecimal2); 
		assertEquals(new AtomicInteger(0).intValue(), atomInt2.intValue()); // 这里不能直接 equals 
		assertEquals(new AtomicLong(0).longValue(), atomLong2.longValue());
		assertEquals(new DoubleAccumulator((x,y)->x+y, 0).get(), doubleAccl2.get()); // 因为是计数器，所以只是比较初始值
		DoubleAdder tmp2DoubAddr = new DoubleAdder();
		tmp2DoubAddr.add(0.0);
		assertEquals(tmp2DoubAddr.sum(), doubleAddr2.sum());
		assertEquals(new LongAccumulator((x,y)->x+y, 0).get(), longAccl2.get());
		LongAdder tmp2LongAddr = new LongAdder();
		tmp2LongAddr.add(0);
		assertEquals(tmp2LongAddr.sum(), longAddr2.sum());
		//
		byte byte3 = (byte)FromInterMedToBeanObject.convert(boolData1, byte.class);
		short short3 = (short)FromInterMedToBeanObject.convert(boolData1, short.class);
		int int3 = (int)FromInterMedToBeanObject.convert(boolData1, int.class);
		long long3 = (long)FromInterMedToBeanObject.convert(boolData1, long.class);
		float float3 = (float)FromInterMedToBeanObject.convert(boolData1, float.class);
		double double3 = (double)FromInterMedToBeanObject.convert(boolData1, double.class);
		assertEquals((byte)1, byte3);
		assertEquals((short)1, short3);
		assertEquals(1, int3);
		assertEquals(1L, long3);
		assertEquals(1.0f, float3);
		assertEquals(1.0, double3);
		//
		byte byte4 = (byte)FromInterMedToBeanObject.convert(boolData2, byte.class);
		short short4 = (short)FromInterMedToBeanObject.convert(boolData2, short.class);
		int int4 = (int)FromInterMedToBeanObject.convert(boolData2, int.class);
		long long4 = (long)FromInterMedToBeanObject.convert(boolData2, long.class);
		float float4 = (float)FromInterMedToBeanObject.convert(boolData2, float.class);
		double double4 = (double)FromInterMedToBeanObject.convert(boolData2, double.class);
		assertEquals((byte)0, byte4);
		assertEquals((short)0, short4);
		assertEquals(0, int4);
		assertEquals(0L, long4);
		assertEquals(0.0f, float4);
		assertEquals(0.0, double4);
		
		// 转 时间（对于 Boolean 值，是没法转时间的。所以会直接返回 Boolean 值。让 setter 在设置时报错，类型不对）
		Object t1 = FromInterMedToBeanObject.convert(boolData1, java.sql.Date.class);
		Object t2 = FromInterMedToBeanObject.convert(boolData1, java.sql.Time.class);
		Object t3 = FromInterMedToBeanObject.convert(boolData1, java.sql.Timestamp.class);
		Object t4 = FromInterMedToBeanObject.convert(boolData1, java.util.Date.class);
		Object t5 = FromInterMedToBeanObject.convert(boolData1, java.util.Calendar.class);
		Object t6 = FromInterMedToBeanObject.convert(boolData1, java.util.GregorianCalendar.class);
		Object t7 = FromInterMedToBeanObject.convert(boolData1, java.time.LocalDate.class);
		Object t8 = FromInterMedToBeanObject.convert(boolData1, java.time.LocalTime.class);
		Object t9 = FromInterMedToBeanObject.convert(boolData1, java.time.LocalDateTime.class);
		Object t10 = FromInterMedToBeanObject.convert(boolData1, java.time.Year.class);
		Object t11 = FromInterMedToBeanObject.convert(boolData1, java.time.YearMonth.class);
		Object t12 = FromInterMedToBeanObject.convert(boolData1, java.time.MonthDay.class);
		Object t13 = FromInterMedToBeanObject.convert(boolData1, java.time.OffsetTime.class);
		Object t14 = FromInterMedToBeanObject.convert(boolData1, java.time.OffsetDateTime.class);
		Object t15 = FromInterMedToBeanObject.convert(boolData1, java.time.ZonedDateTime.class);
		assertTrue(t1 instanceof Boolean && t1.equals(boolData1));
		assertTrue(t2 instanceof Boolean && t2.equals(boolData1));
		assertTrue(t3 instanceof Boolean && t3.equals(boolData1));
		assertTrue(t4 instanceof Boolean && t4.equals(boolData1));
		assertTrue(t5 instanceof Boolean && t5.equals(boolData1));
		assertTrue(t6 instanceof Boolean && t6.equals(boolData1));
		assertTrue(t7 instanceof Boolean && t7.equals(boolData1));
		assertTrue(t8 instanceof Boolean && t8.equals(boolData1));
		assertTrue(t9 instanceof Boolean && t9.equals(boolData1));
		assertTrue(t10 instanceof Boolean && t10.equals(boolData1));
		assertTrue(t11 instanceof Boolean && t11.equals(boolData1));
		assertTrue(t12 instanceof Boolean && t12.equals(boolData1));
		assertTrue(t13 instanceof Boolean && t13.equals(boolData1));
		assertTrue(t14 instanceof Boolean && t14.equals(boolData1));
		assertTrue(t15 instanceof Boolean && t15.equals(boolData1));
		//
		Object bt1 = FromInterMedToBeanObject.convert(boolData2, java.sql.Date.class);
		Object bt2 = FromInterMedToBeanObject.convert(boolData2, java.sql.Time.class);
		Object bt3 = FromInterMedToBeanObject.convert(boolData2, java.sql.Timestamp.class);
		Object bt4 = FromInterMedToBeanObject.convert(boolData2, java.util.Date.class);
		Object bt5 = FromInterMedToBeanObject.convert(boolData2, java.util.Calendar.class);
		Object bt6 = FromInterMedToBeanObject.convert(boolData2, java.util.GregorianCalendar.class);
		Object bt7 = FromInterMedToBeanObject.convert(boolData2, java.time.LocalDate.class);
		Object bt8 = FromInterMedToBeanObject.convert(boolData2, java.time.LocalTime.class);
		Object bt9 = FromInterMedToBeanObject.convert(boolData2, java.time.LocalDateTime.class);
		Object bt10 = FromInterMedToBeanObject.convert(boolData2, java.time.Year.class);
		Object bt11 = FromInterMedToBeanObject.convert(boolData2, java.time.YearMonth.class);
		Object bt12 = FromInterMedToBeanObject.convert(boolData2, java.time.MonthDay.class);
		Object bt13 = FromInterMedToBeanObject.convert(boolData2, java.time.OffsetTime.class);
		Object bt14 = FromInterMedToBeanObject.convert(boolData2, java.time.OffsetDateTime.class);
		Object bt15 = FromInterMedToBeanObject.convert(boolData2, java.time.ZonedDateTime.class);
		assertTrue(bt1 instanceof Boolean && bt1.equals(boolData2));
		assertTrue(bt2 instanceof Boolean && bt2.equals(boolData2));
		assertTrue(bt3 instanceof Boolean && bt3.equals(boolData2));
		assertTrue(bt4 instanceof Boolean && bt4.equals(boolData2));
		assertTrue(bt5 instanceof Boolean && bt5.equals(boolData2));
		assertTrue(bt6 instanceof Boolean && bt6.equals(boolData2));
		assertTrue(bt7 instanceof Boolean && bt7.equals(boolData2));
		assertTrue(bt8 instanceof Boolean && bt8.equals(boolData2));
		assertTrue(bt9 instanceof Boolean && bt9.equals(boolData2));
		assertTrue(bt10 instanceof Boolean && bt10.equals(boolData2));
		assertTrue(bt11 instanceof Boolean && bt11.equals(boolData2));
		assertTrue(bt12 instanceof Boolean && bt12.equals(boolData2));
		assertTrue(bt13 instanceof Boolean && bt13.equals(boolData2));
		assertTrue(bt14 instanceof Boolean && bt14.equals(boolData2));
		assertTrue(bt15 instanceof Boolean && bt15.equals(boolData2));
		
		// 转 字符串
		String s1 = (String)FromInterMedToBeanObject.convert(boolData1, String.class);
		String s2 = (String)FromInterMedToBeanObject.convert(boolData2, String.class);
		assertEquals("true", s1);
		assertEquals("false", s2);
		
		// 转 字节数组数据。（对于 Boolean 无法转字节数组，所以返回原类型）
		Object bA1 = FromInterMedToBeanObject.convert(boolData1, byte[].class);
		Object bA2 = FromInterMedToBeanObject.convert(boolData2, byte[].class);
		assertTrue(bA1 instanceof Boolean && bA1.equals(boolData1));
		assertTrue(bA2 instanceof Boolean && bA2.equals(boolData2));
		
		// 转 一些其它数据（比如：char、Exception 等等一些其它非指定转换对象的类型）
		Object other1 = FromInterMedToBeanObject.convert(boolData1, Character.class); // 对于 char 和 Character 是从 数值转的。
		Object other2 = FromInterMedToBeanObject.convert(boolData1, char.class);
		Object other3 = FromInterMedToBeanObject.convert(boolData1, Exception.class); // 其它对象，没有配置的话，是返回原类型
		Object other4 = FromInterMedToBeanObject.convert(boolData1, Geometry.class);
		assertTrue(other1.getClass().equals(Character.class) && other1.equals(new Character((char)1))); // char 1
		assertEquals((char)1, other2); // char 1
		assertTrue(other3 instanceof Boolean && other3.equals(boolData1)); 
		assertTrue(other4 instanceof Boolean && other4.equals(boolData1));
		//
		Object other21 = FromInterMedToBeanObject.convert(boolData2, Character.class);
		Object other22 = FromInterMedToBeanObject.convert(boolData2, char.class);
		Object other23 = FromInterMedToBeanObject.convert(boolData2, Exception.class);
		Object other24 = FromInterMedToBeanObject.convert(boolData2, Geometry.class);
		assertTrue(other21.getClass().equals(Character.class) && other21.equals(new Character((char)0))); // char 0
		assertEquals((char)0, other22); // char 0
		assertTrue(other23 instanceof Boolean && other23.equals(boolData2));
		assertTrue(other24 instanceof Boolean && other24.equals(boolData2));
		
	}
	
	/**
	 * 这里测试的是 BigDecimal 转其它数据
	 * @throws Exception 一些可能的异常。
	 */
	@Test
	void test2BigDecimalData() throws Exception {
		
		BigDecimal testData1 = new BigDecimal("123.12345678");
		
		// 本方法对应的类型 BigDecimal
		BigDecimal bDec = (BigDecimal)FromInterMedToBeanObject.convert(testData1, BigDecimal.class);
		assertEquals(testData1, bDec);
		
		// 数值类型（这里区分 基础数据类型 和 引用类型）对于数值，BigDecimal 是可以截断转换的
		// 基础
		byte byte1 = (byte)FromInterMedToBeanObject.convert(testData1, byte.class);
		short short1 = (short)FromInterMedToBeanObject.convert(testData1, short.class);
		int int1 = (int)FromInterMedToBeanObject.convert(testData1, int.class);
		long long1 = (long)FromInterMedToBeanObject.convert(testData1, long.class);
		float float1 = (float)FromInterMedToBeanObject.convert(testData1, float.class);
		double double1 = (double)FromInterMedToBeanObject.convert(testData1, double.class);
		// 引用 
		Byte byte2 = (Byte)FromInterMedToBeanObject.convert(testData1, Byte.class);
		Short short2 = (Short)FromInterMedToBeanObject.convert(testData1, Short.class);
		Integer integer2 = (Integer)FromInterMedToBeanObject.convert(testData1, Integer.class);
		Long long2 = (Long)FromInterMedToBeanObject.convert(testData1, Long.class);
		Float float2 = (Float)FromInterMedToBeanObject.convert(testData1, Float.class);
		Double double2 = (Double)FromInterMedToBeanObject.convert(testData1, Double.class);
		BigInteger bigInt2 = (BigInteger)FromInterMedToBeanObject.convert(testData1, BigInteger.class); 
		BigDecimal bDecimal2 = (BigDecimal)FromInterMedToBeanObject.convert(testData1, BigDecimal.class);
		AtomicInteger atomInt2 = (AtomicInteger)FromInterMedToBeanObject.convert(testData1, AtomicInteger.class);
		AtomicLong atomLong2 = (AtomicLong)FromInterMedToBeanObject.convert(testData1, AtomicLong.class);
		DoubleAccumulator doubleAccl2 = (DoubleAccumulator)FromInterMedToBeanObject.convert(testData1, DoubleAccumulator.class);
		DoubleAdder doubleAddr2 = (DoubleAdder)FromInterMedToBeanObject.convert(testData1, DoubleAdder.class);
		LongAccumulator longAccl2 = (LongAccumulator)FromInterMedToBeanObject.convert(testData1, LongAccumulator.class);
		LongAdder longAddr2 = (LongAdder)FromInterMedToBeanObject.convert(testData1, LongAdder.class);
		assertEquals((byte)123, byte1);
		assertEquals((short)123, short1);
		assertEquals((int)123, int1);
		assertEquals((long)123, long1);
		assertEquals(123.123456f, float1);
		assertEquals((double)123.12345678, double1);
		assertEquals(new Byte((byte)123), byte2);
		assertEquals(new Short((short)123), short2);
		assertEquals(new Integer(123), integer2);
		assertEquals(new Long(123), long2);
		assertEquals(new Float(123.123456f), float2);
		assertEquals(new Double(123.12345678), double2);
		assertEquals(new BigInteger("123"), bigInt2);
		assertEquals(new BigDecimal("123.12345678"), bDecimal2);
		assertEquals(new AtomicInteger(123).intValue(), atomInt2.intValue()); // 这里不能直接 equals 要比对 int 值
		assertEquals(new AtomicLong(123).longValue(), atomLong2.longValue());
		assertEquals(new DoubleAccumulator((x,y)->x+y, 123.12345678).get(), doubleAccl2.get());
		DoubleAdder tmp2DoubAddr = new DoubleAdder();
		tmp2DoubAddr.add(123.12345678);
		assertEquals(tmp2DoubAddr.sum(), doubleAddr2.sum());
		assertEquals(new LongAccumulator((x,y)->x+y, 123).get(), longAccl2.get());
		LongAdder tmp2LongAddr = new LongAdder();
		tmp2LongAddr.add(123);
		assertEquals(tmp2LongAddr.sum(), longAddr2.sum());
		
		// 时间类型（对于时间，BigDecimal 是转不了的。所以保持原类型输出）
		Object t1 = FromInterMedToBeanObject.convert(testData1, java.sql.Date.class);
		Object t2 = FromInterMedToBeanObject.convert(testData1, java.sql.Time.class);
		Object t3 = FromInterMedToBeanObject.convert(testData1, java.sql.Timestamp.class);
		Object t4 = FromInterMedToBeanObject.convert(testData1, java.util.Date.class);
		Object t5 = FromInterMedToBeanObject.convert(testData1, java.util.Calendar.class);
		Object t6 = FromInterMedToBeanObject.convert(testData1, java.util.GregorianCalendar.class);
		Object t7 = FromInterMedToBeanObject.convert(testData1, java.time.LocalDate.class);
		Object t8 = FromInterMedToBeanObject.convert(testData1, java.time.LocalTime.class);
		Object t9 = FromInterMedToBeanObject.convert(testData1, java.time.LocalDateTime.class);
		Object t10 = FromInterMedToBeanObject.convert(testData1, java.time.Year.class);
		Object t11 = FromInterMedToBeanObject.convert(testData1, java.time.YearMonth.class);
		Object t12 = FromInterMedToBeanObject.convert(testData1, java.time.MonthDay.class);
		Object t13 = FromInterMedToBeanObject.convert(testData1, java.time.OffsetTime.class);
		Object t14 = FromInterMedToBeanObject.convert(testData1, java.time.OffsetDateTime.class);
		Object t15 = FromInterMedToBeanObject.convert(testData1, java.time.ZonedDateTime.class);
		assertTrue(t1 instanceof BigDecimal && t1.equals(testData1));
		assertTrue(t2 instanceof BigDecimal && t2.equals(testData1));
		assertTrue(t3 instanceof BigDecimal && t3.equals(testData1));
		assertTrue(t4 instanceof BigDecimal && t4.equals(testData1));
		assertTrue(t5 instanceof BigDecimal && t5.equals(testData1));
		assertTrue(t6 instanceof BigDecimal && t6.equals(testData1));
		assertTrue(t7 instanceof BigDecimal && t7.equals(testData1));
		assertTrue(t8 instanceof BigDecimal && t8.equals(testData1));
		assertTrue(t9 instanceof BigDecimal && t9.equals(testData1));
		assertTrue(t10 instanceof BigDecimal && t10.equals(testData1));
		assertTrue(t11 instanceof BigDecimal && t11.equals(testData1));
		assertTrue(t12 instanceof BigDecimal && t12.equals(testData1));
		assertTrue(t13 instanceof BigDecimal && t13.equals(testData1));
		assertTrue(t14 instanceof BigDecimal && t14.equals(testData1));
		assertTrue(t15 instanceof BigDecimal && t15.equals(testData1));
		
		// 字符串类型（对于字符串，可以返回字符型的数据）
		Object s1 = FromInterMedToBeanObject.convert(testData1, String.class);
		assertTrue(s1 instanceof String);
		assertEquals(s1, "123.12345678");
		
		// 字节类型（对于字节，这里无法转换。保持原类型）
		Object byteArr1 = FromInterMedToBeanObject.convert(testData1, byte[].class);
		assertTrue(byteArr1 instanceof BigDecimal);
		assertEquals(testData1, byteArr1);
		
		// 转 一些其它数据（比如：boolean、char、Exception 等等一些其它非指定转换对象的类型）
		Object others1 = FromInterMedToBeanObject.convert(new BigDecimal("0"), boolean.class); // 数值 转 Boolean 是可以的。
		Object others2 = FromInterMedToBeanObject.convert(new BigDecimal("-1.1234"), boolean.class);
		Object others3 = FromInterMedToBeanObject.convert(new BigDecimal("0"), Boolean.class);
		Object others4 = FromInterMedToBeanObject.convert(new BigDecimal("-1.1234"), Boolean.class);
		Object others5 = FromInterMedToBeanObject.convert(testData1, char.class); // 数值转 char 是可以的
		Object others6 = FromInterMedToBeanObject.convert(testData1, Character.class);
		Object others7 = FromInterMedToBeanObject.convert(testData1, Exception.class); // 数值转 exception 不适配，所以返回原值
		Object others8 = FromInterMedToBeanObject.convert(testData1, Instant.class); // 数值转 Instant 不适配，因为缺少时区。
		assertEquals(false, (boolean)others1);
		assertEquals(false, (boolean)others2);
		assertEquals(new Boolean(false), others3);
		assertEquals(new Boolean(false), others4);
		assertEquals((char)123, others5);
		assertEquals(new Character((char)123), others6);
		assertEquals(testData1, others7);
		assertEquals(testData1, others8);
	}
	
	/**
	 * 这里测试的是 Instant 转其它数据
	 * @throws Exception 一些可能的异常。
	 */
	@Test
	void test3InstantData() throws Exception {
		
		// 这里以 本地时间 2026年12月24日 零点 为测试数据。
		Instant testTime1 = LocalDate.parse("2026-12-24").atStartOfDay().atZone(ZoneId.systemDefault()).toInstant();
		
		// 本方法对应的类型 Instant (同样的类型，直接返回)
		Object instant1 = FromInterMedToBeanObject.convert(testTime1, Instant.class);
		assertEquals(testTime1, instant1);
		
		// 数值类型（这里区分 基础数据类型 和 引用类型）时间转数值，没有明确的时区，无法适配。所以返回原始数据
		// 基础
		Object byte1 = FromInterMedToBeanObject.convert(testTime1, byte.class);
		Object short1 = FromInterMedToBeanObject.convert(testTime1, short.class);
		Object int1 = FromInterMedToBeanObject.convert(testTime1, int.class);
		Object long1 = FromInterMedToBeanObject.convert(testTime1, long.class);
		Object float1 = FromInterMedToBeanObject.convert(testTime1, float.class);
		Object double1 = FromInterMedToBeanObject.convert(testTime1, double.class);
		// 引用 
		Object byte2 = FromInterMedToBeanObject.convert(testTime1, Byte.class);
		Object short2 = FromInterMedToBeanObject.convert(testTime1, Short.class);
		Object integer2 = FromInterMedToBeanObject.convert(testTime1, Integer.class);
		Object long2 = FromInterMedToBeanObject.convert(testTime1, Long.class);
		Object float2 = FromInterMedToBeanObject.convert(testTime1, Float.class);
		Object double2 = FromInterMedToBeanObject.convert(testTime1, Double.class);
		Object bigInt2 = FromInterMedToBeanObject.convert(testTime1, BigInteger.class); 
		Object bDecimal2 = FromInterMedToBeanObject.convert(testTime1, BigDecimal.class);
		Object atomInt2 = FromInterMedToBeanObject.convert(testTime1, AtomicInteger.class);
		Object atomLong2 = FromInterMedToBeanObject.convert(testTime1, AtomicLong.class);
		Object doubleAccl2 = FromInterMedToBeanObject.convert(testTime1, DoubleAccumulator.class);
		Object doubleAddr2 = FromInterMedToBeanObject.convert(testTime1, DoubleAdder.class);
		Object longAccl2 = FromInterMedToBeanObject.convert(testTime1, LongAccumulator.class);
		Object longAddr2 = FromInterMedToBeanObject.convert(testTime1, LongAdder.class);
		assertEquals(testTime1, byte1);
		assertEquals(testTime1, short1);
		assertEquals(testTime1, int1);
		assertEquals(testTime1, long1);
		assertEquals(testTime1, float1);
		assertEquals(testTime1, double1);
		assertEquals(testTime1, byte2);
		assertEquals(testTime1, short2);
		assertEquals(testTime1, integer2);
		assertEquals(testTime1, long2);
		assertEquals(testTime1, float2);
		assertEquals(testTime1, double2);
		assertEquals(testTime1, bigInt2);
		assertEquals(testTime1, bDecimal2);
		assertEquals(testTime1, atomInt2); 
		assertEquals(testTime1, atomLong2);
		assertEquals(testTime1, doubleAccl2);
		assertEquals(testTime1, doubleAddr2);
		assertEquals(testTime1, longAccl2);
		assertEquals(testTime1, longAddr2);
		
		// 时间类型（对于 Instant 类型，它是可以精确转换为其它时间的。前提是时间区正确）
		Object t1 = FromInterMedToBeanObject.convert(testTime1, java.sql.Date.class);
		Object t2 = FromInterMedToBeanObject.convert(testTime1, java.sql.Time.class);
		Object t3 = FromInterMedToBeanObject.convert(testTime1, java.sql.Timestamp.class);
		Object t4 = FromInterMedToBeanObject.convert(testTime1, java.util.Date.class);
		Object t5 = FromInterMedToBeanObject.convert(testTime1, java.util.Calendar.class);
		Object t6 = FromInterMedToBeanObject.convert(testTime1, java.util.GregorianCalendar.class);
		Object t7 = FromInterMedToBeanObject.convert(testTime1, java.time.LocalDate.class);
		Object t8 = FromInterMedToBeanObject.convert(testTime1, java.time.LocalTime.class);
		Object t9 = FromInterMedToBeanObject.convert(testTime1, java.time.LocalDateTime.class);
		Object t10 = FromInterMedToBeanObject.convert(testTime1, java.time.Year.class);
		Object t11 = FromInterMedToBeanObject.convert(testTime1, java.time.YearMonth.class);
		Object t12 = FromInterMedToBeanObject.convert(testTime1, java.time.MonthDay.class);
		Object t13 = FromInterMedToBeanObject.convert(testTime1, java.time.OffsetTime.class);
		Object t14 = FromInterMedToBeanObject.convert(testTime1, java.time.OffsetDateTime.class);
		Object t15 = FromInterMedToBeanObject.convert(testTime1, java.time.ZonedDateTime.class);
		assertEquals(java.sql.Date.valueOf(LocalDate.parse("2026-12-24")), t1);
		assertEquals(java.sql.Time.valueOf(LocalDate.parse("2026-12-24").atStartOfDay().toLocalTime()), t2);
		assertEquals(java.sql.Timestamp.valueOf(LocalDate.parse("2026-12-24").atStartOfDay()), t3);
		assertEquals(java.util.Date.from(testTime1), t4);
		assertEquals((Calendar)GregorianCalendar.from(testTime1.atZone(ZoneId.systemDefault())), t5);
		assertEquals(GregorianCalendar.from(testTime1.atZone(ZoneId.systemDefault())), t6);
		assertEquals(LocalDate.parse("2026-12-24"), t7);
		assertEquals(LocalDate.parse("2026-12-24").atStartOfDay().atZone(ZoneId.systemDefault()).toLocalTime(), t8);
		assertEquals(LocalDate.parse("2026-12-24").atStartOfDay().atZone(ZoneId.systemDefault()).toLocalDateTime(), t9);
		assertEquals(Year.of(LocalDate.parse("2026-12-24").getYear()), t10);
		assertEquals(YearMonth.from(LocalDate.parse("2026-12-24").atStartOfDay(ZoneId.systemDefault()).toLocalDateTime()), t11);
		assertEquals(MonthDay.from(LocalDate.parse("2026-12-24").atStartOfDay(ZoneId.systemDefault()).toLocalDateTime()), t12);
		assertEquals(ZonedDateTime.ofInstant(testTime1, ZoneId.systemDefault()).toOffsetDateTime().toOffsetTime(), t13);
		assertEquals(ZonedDateTime.ofInstant(testTime1, ZoneId.systemDefault()).toOffsetDateTime(), t14);
		assertEquals(ZonedDateTime.ofInstant(testTime1, ZoneId.systemDefault()), t15);
		
		// 字符串类型（对于 Instant 数据，这里不做转换字符串转换处理。因为，使用上 时间转为字符串后，再转回来很麻烦）
		Object str1 = FromInterMedToBeanObject.convert(testTime1, String.class);
		assertTrue(str1 instanceof Instant);
		assertEquals(testTime1, str1);
		
		// 字节数组类型（对于时间，转为 字节数组 也是不合适的。所以保留原类型）
		Object byteArr1 = FromInterMedToBeanObject.convert(testTime1, byte[].class);
		assertTrue(byteArr1 instanceof Instant);
		assertEquals(testTime1, byteArr1);
		
		// 转 一些其它数据（比如：boolean、char、Exception 等等一些其它非指定转换对象的类型）
		Object others1 = FromInterMedToBeanObject.convert(testTime1, boolean.class);
		Object others2 = FromInterMedToBeanObject.convert(testTime1, Boolean.class);
		Object others3 = FromInterMedToBeanObject.convert(testTime1, char.class);
		Object others4 = FromInterMedToBeanObject.convert(testTime1, Character.class);
		Object others5 = FromInterMedToBeanObject.convert(testTime1, Exception.class); 
		assertTrue(others1 instanceof Instant);
		assertEquals(testTime1, others1);
		assertTrue(others2 instanceof Instant);
		assertEquals(testTime1, others2);
		assertTrue(others3 instanceof Instant);
		assertEquals(testTime1, others3);
		assertTrue(others4 instanceof Instant);
		assertEquals(testTime1, others4);
		assertTrue(others5 instanceof Instant);
		assertEquals(testTime1, others5);
		
	}
	
	/**
	 * 这里测试的是 byte[] 转其它数据
	 * @throws Exception 一些可能的异常。
	 */
	@Test
	void test4ByteArrData() throws Exception {
		
		// 测试数据
		byte[] testByteArr1 = {(byte)0xFF, (byte)0x11};
		
		// 本方法对应的类型 byte[] (同样的类型，直接返回)
		Object o1 = FromInterMedToBeanObject.convert(testByteArr1, byte[].class);
		assertEquals(testByteArr1, o1);
		
		// 数值类型（字节数据，不转换为其他类型。如果要转化，留给业务代码处理）
		// 基础
		Object byte1 = FromInterMedToBeanObject.convert(testByteArr1, byte.class);
		Object short1 = FromInterMedToBeanObject.convert(testByteArr1, short.class);
		Object int1 = FromInterMedToBeanObject.convert(testByteArr1, int.class);
		Object long1 = FromInterMedToBeanObject.convert(testByteArr1, long.class);
		Object float1 = FromInterMedToBeanObject.convert(testByteArr1, float.class);
		Object double1 = FromInterMedToBeanObject.convert(testByteArr1, double.class);
		// 引用 
		Object byte2 = FromInterMedToBeanObject.convert(testByteArr1, Byte.class);
		Object short2 = FromInterMedToBeanObject.convert(testByteArr1, Short.class);
		Object integer2 = FromInterMedToBeanObject.convert(testByteArr1, Integer.class);
		Object long2 = FromInterMedToBeanObject.convert(testByteArr1, Long.class);
		Object float2 = FromInterMedToBeanObject.convert(testByteArr1, Float.class);
		Object double2 = FromInterMedToBeanObject.convert(testByteArr1, Double.class);
		Object bigInt2 = FromInterMedToBeanObject.convert(testByteArr1, BigInteger.class); 
		Object bDecimal2 = FromInterMedToBeanObject.convert(testByteArr1, BigDecimal.class);
		Object atomInt2 = FromInterMedToBeanObject.convert(testByteArr1, AtomicInteger.class);
		Object atomLong2 = FromInterMedToBeanObject.convert(testByteArr1, AtomicLong.class);
		Object doubleAccl2 = FromInterMedToBeanObject.convert(testByteArr1, DoubleAccumulator.class);
		Object doubleAddr2 = FromInterMedToBeanObject.convert(testByteArr1, DoubleAdder.class);
		Object longAccl2 = FromInterMedToBeanObject.convert(testByteArr1, LongAccumulator.class);
		Object longAddr2 = FromInterMedToBeanObject.convert(testByteArr1, LongAdder.class);
		assertEquals(testByteArr1, byte1);
		assertEquals(testByteArr1, short1);
		assertEquals(testByteArr1, int1);
		assertEquals(testByteArr1, long1);
		assertEquals(testByteArr1, float1);
		assertEquals(testByteArr1, double1);
		assertEquals(testByteArr1, byte2);
		assertEquals(testByteArr1, short2);
		assertEquals(testByteArr1, integer2);
		assertEquals(testByteArr1, long2);
		assertEquals(testByteArr1, float2);
		assertEquals(testByteArr1, double2);
		assertEquals(testByteArr1, bigInt2);
		assertEquals(testByteArr1, bDecimal2);
		assertEquals(testByteArr1, atomInt2); 
		assertEquals(testByteArr1, atomLong2);
		assertEquals(testByteArr1, doubleAccl2);
		assertEquals(testByteArr1, doubleAddr2);
		assertEquals(testByteArr1, longAccl2);
		assertEquals(testByteArr1, longAddr2);
		
		// 时间类型（字节数据，不转换为其他类型。如果要转化，留给业务代码处理）
		Object t1 = FromInterMedToBeanObject.convert(testByteArr1, java.sql.Date.class);
		Object t2 = FromInterMedToBeanObject.convert(testByteArr1, java.sql.Time.class);
		Object t3 = FromInterMedToBeanObject.convert(testByteArr1, java.sql.Timestamp.class);
		Object t4 = FromInterMedToBeanObject.convert(testByteArr1, java.util.Date.class);
		Object t5 = FromInterMedToBeanObject.convert(testByteArr1, java.util.Calendar.class);
		Object t6 = FromInterMedToBeanObject.convert(testByteArr1, java.util.GregorianCalendar.class);
		Object t7 = FromInterMedToBeanObject.convert(testByteArr1, java.time.LocalDate.class);
		Object t8 = FromInterMedToBeanObject.convert(testByteArr1, java.time.LocalTime.class);
		Object t9 = FromInterMedToBeanObject.convert(testByteArr1, java.time.LocalDateTime.class);
		Object t10 = FromInterMedToBeanObject.convert(testByteArr1, java.time.Year.class);
		Object t11 = FromInterMedToBeanObject.convert(testByteArr1, java.time.YearMonth.class);
		Object t12 = FromInterMedToBeanObject.convert(testByteArr1, java.time.MonthDay.class);
		Object t13 = FromInterMedToBeanObject.convert(testByteArr1, java.time.OffsetTime.class);
		Object t14 = FromInterMedToBeanObject.convert(testByteArr1, java.time.OffsetDateTime.class);
		Object t15 = FromInterMedToBeanObject.convert(testByteArr1, java.time.ZonedDateTime.class);
		assertEquals(testByteArr1, t1);
		assertEquals(testByteArr1, t2);
		assertEquals(testByteArr1, t3);
		assertEquals(testByteArr1, t4);
		assertEquals(testByteArr1, t5);
		assertEquals(testByteArr1, t6);
		assertEquals(testByteArr1, t7);
		assertEquals(testByteArr1, t8);
		assertEquals(testByteArr1, t9);
		assertEquals(testByteArr1, t10);
		assertEquals(testByteArr1, t11);
		assertEquals(testByteArr1, t12);
		assertEquals(testByteArr1, t13);
		assertEquals(testByteArr1, t14);
		assertEquals(testByteArr1, t15);
		
		// 字符串类型（字节数据，不转换为其他类型。如果要转化，留给业务代码处理）
		Object str1 = FromInterMedToBeanObject.convert(testByteArr1, String.class);
		assertEquals(testByteArr1, str1);
		
		// 字节数组类型（本类型，跳过）
		
		// 转 一些其它数据（字节数据，不转换为其他类型。如果要转化，留给业务代码处理）
		Object others1 = FromInterMedToBeanObject.convert(testByteArr1, boolean.class); 
		Object others2 = FromInterMedToBeanObject.convert(testByteArr1, Boolean.class);
		Object others3 = FromInterMedToBeanObject.convert(testByteArr1, char.class); 
		Object others4 = FromInterMedToBeanObject.convert(testByteArr1, Character.class);
		Object others5 = FromInterMedToBeanObject.convert(testByteArr1, Exception.class);
		assertEquals(testByteArr1, others1);
		assertEquals(testByteArr1, others2);
		assertEquals(testByteArr1, others3);
		assertEquals(testByteArr1, others4);
		assertEquals(testByteArr1, others5);
		
	}
	
	/**
	 * 这里测试的是 String 转其它数据
	 * @throws Exception 一些可能的异常。
	 */
	@Test
	void test5StringData() throws Exception {
		
		// 本方法对应的类型 String
		String testStr1 = "abcdefg";
		
		// 本方法对应的类型 byte[] (同样的类型，直接返回)
		Object o1 = FromInterMedToBeanObject.convert(testStr1, String.class);
		assertTrue(o1 instanceof String);
		assertEquals(testStr1, o1);
		
		// 数值类型（对于数据库的字符串数据，还是保留原信息比较好）
		// 基础
		Object byte1 = FromInterMedToBeanObject.convert(testStr1, byte.class);
		Object short1 = FromInterMedToBeanObject.convert(testStr1, short.class);
		Object int1 = FromInterMedToBeanObject.convert(testStr1, int.class);
		Object long1 = FromInterMedToBeanObject.convert(testStr1, long.class);
		Object float1 = FromInterMedToBeanObject.convert(testStr1, float.class);
		Object double1 = FromInterMedToBeanObject.convert(testStr1, double.class);
		// 引用 
		Object byte2 = FromInterMedToBeanObject.convert(testStr1, Byte.class);
		Object short2 = FromInterMedToBeanObject.convert(testStr1, Short.class);
		Object integer2 = FromInterMedToBeanObject.convert(testStr1, Integer.class);
		Object long2 = FromInterMedToBeanObject.convert(testStr1, Long.class);
		Object float2 = FromInterMedToBeanObject.convert(testStr1, Float.class);
		Object double2 = FromInterMedToBeanObject.convert(testStr1, Double.class);
		Object bigInt2 = FromInterMedToBeanObject.convert(testStr1, BigInteger.class); 
		Object bDecimal2 = FromInterMedToBeanObject.convert(testStr1, BigDecimal.class);
		Object atomInt2 = FromInterMedToBeanObject.convert(testStr1, AtomicInteger.class);
		Object atomLong2 = FromInterMedToBeanObject.convert(testStr1, AtomicLong.class);
		Object doubleAccl2 = FromInterMedToBeanObject.convert(testStr1, DoubleAccumulator.class);
		Object doubleAddr2 = FromInterMedToBeanObject.convert(testStr1, DoubleAdder.class);
		Object longAccl2 = FromInterMedToBeanObject.convert(testStr1, LongAccumulator.class);
		Object longAddr2 = FromInterMedToBeanObject.convert(testStr1, LongAdder.class);
		assertEquals(testStr1, byte1);
		assertEquals(testStr1, short1);
		assertEquals(testStr1, int1);
		assertEquals(testStr1, long1);
		assertEquals(testStr1, float1);
		assertEquals(testStr1, double1);
		assertEquals(testStr1, byte2);
		assertEquals(testStr1, short2);
		assertEquals(testStr1, integer2);
		assertEquals(testStr1, long2);
		assertEquals(testStr1, float2);
		assertEquals(testStr1, double2);
		assertEquals(testStr1, bigInt2);
		assertEquals(testStr1, bDecimal2);
		assertEquals(testStr1, atomInt2); 
		assertEquals(testStr1, atomLong2);
		assertEquals(testStr1, doubleAccl2);
		assertEquals(testStr1, doubleAddr2);
		assertEquals(testStr1, longAccl2);
		assertEquals(testStr1, longAddr2);
		
		// 时间类型（对于数据库的字符串数据，还是保留原信息比较好）
		Object t1 = FromInterMedToBeanObject.convert(testStr1, java.sql.Date.class);
		Object t2 = FromInterMedToBeanObject.convert(testStr1, java.sql.Time.class);
		Object t3 = FromInterMedToBeanObject.convert(testStr1, java.sql.Timestamp.class);
		Object t4 = FromInterMedToBeanObject.convert(testStr1, java.util.Date.class);
		Object t5 = FromInterMedToBeanObject.convert(testStr1, java.util.Calendar.class);
		Object t6 = FromInterMedToBeanObject.convert(testStr1, java.util.GregorianCalendar.class);
		Object t7 = FromInterMedToBeanObject.convert(testStr1, java.time.LocalDate.class);
		Object t8 = FromInterMedToBeanObject.convert(testStr1, java.time.LocalTime.class);
		Object t9 = FromInterMedToBeanObject.convert(testStr1, java.time.LocalDateTime.class);
		Object t10 = FromInterMedToBeanObject.convert(testStr1, java.time.Year.class);
		Object t11 = FromInterMedToBeanObject.convert(testStr1, java.time.YearMonth.class);
		Object t12 = FromInterMedToBeanObject.convert(testStr1, java.time.MonthDay.class);
		Object t13 = FromInterMedToBeanObject.convert(testStr1, java.time.OffsetTime.class);
		Object t14 = FromInterMedToBeanObject.convert(testStr1, java.time.OffsetDateTime.class);
		Object t15 = FromInterMedToBeanObject.convert(testStr1, java.time.ZonedDateTime.class);
		assertEquals(testStr1, t1);
		assertEquals(testStr1, t2);
		assertEquals(testStr1, t3);
		assertEquals(testStr1, t4);
		assertEquals(testStr1, t5);
		assertEquals(testStr1, t6);
		assertEquals(testStr1, t7);
		assertEquals(testStr1, t8);
		assertEquals(testStr1, t9);
		assertEquals(testStr1, t10);
		assertEquals(testStr1, t11);
		assertEquals(testStr1, t12);
		assertEquals(testStr1, t13);
		assertEquals(testStr1, t14);
		assertEquals(testStr1, t15);
		
		// 字符串类型（原类型，跳过）
		
		// 字节数组类型（对于数据库的字符串数据，还是保留原信息比较好）
		Object byteArr1 = FromInterMedToBeanObject.convert(testStr1, byte[].class);
		assertTrue(byteArr1 instanceof String);
		assertEquals(testStr1, byteArr1);
		
		// 转 一些其它数据（比如：boolean、char、Exception 等等一些其它非指定转换对象的类型）
		Object others1 = FromInterMedToBeanObject.convert(testStr1, boolean.class); 
		Object others2 = FromInterMedToBeanObject.convert(testStr1, Boolean.class);
		Object others3 = FromInterMedToBeanObject.convert(testStr1, char.class); 
		Object others4 = FromInterMedToBeanObject.convert(testStr1, Character.class);
		Object others5 = FromInterMedToBeanObject.convert(testStr1, Exception.class);
		assertEquals(testStr1, others1);
		assertEquals(testStr1, others2);
		assertEquals(testStr1, others3);
		assertEquals(testStr1, others4);
		assertEquals(testStr1, others5);
		
	}
	
	/**
	 * 这里测试的是 其它非指定的类型 转其它数据
	 * @throws Exception 一些可能的异常。
	 */
	@Test
	void test6OtherData() throws Exception {
		
		// 前面已经测试了 从 Boolean、Instant、BigDecimal、byte[]、String 这5个中间类型转为其它数据。
		// 这里，测试其它非映射类型的转换。正常来说，应该保持原对象引用传递。
		
		Exception testExp1 = new Exception("test ...");
		Geometry geo1 = new WKTReader().read("POINT(0 0)");
		LocalDate date1 = LocalDate.parse("1998-02-13");
		
		// 处理
		Object o1 = FromInterMedToBeanObject.convert(testExp1, Boolean.class);
		Object o2 = FromInterMedToBeanObject.convert(testExp1, boolean.class);
		Object o3 = FromInterMedToBeanObject.convert(testExp1, BigDecimal.class);
		Object o4 = FromInterMedToBeanObject.convert(testExp1, Instant.class);
		Object o5 = FromInterMedToBeanObject.convert(testExp1, byte[].class);
		Object o6 = FromInterMedToBeanObject.convert(testExp1, String.class);
		assertEquals(testExp1, o1);
		assertEquals(testExp1, o2);
		assertEquals(testExp1, o3);
		assertEquals(testExp1, o4);
		assertEquals(testExp1, o5);
		assertEquals(testExp1, o6);
		
		// 
		Object o11 = FromInterMedToBeanObject.convert(geo1, Boolean.class);
		Object o12 = FromInterMedToBeanObject.convert(geo1, boolean.class);
		Object o13 = FromInterMedToBeanObject.convert(geo1, BigDecimal.class);
		Object o14 = FromInterMedToBeanObject.convert(geo1, Instant.class);
		Object o15 = FromInterMedToBeanObject.convert(geo1, byte[].class);
		Object o16 = FromInterMedToBeanObject.convert(geo1, String.class);
		assertEquals(geo1, o11);
		assertEquals(geo1, o12);
		assertEquals(geo1, o13);
		assertEquals(geo1, o14);
		assertEquals(geo1, o15);
		assertEquals(geo1, o16);
		
		// 
		Object o21 = FromInterMedToBeanObject.convert(date1, Boolean.class);
		Object o22 = FromInterMedToBeanObject.convert(date1, boolean.class);
		Object o23 = FromInterMedToBeanObject.convert(date1, BigDecimal.class);
		Object o24 = FromInterMedToBeanObject.convert(date1, Instant.class);
		Object o25 = FromInterMedToBeanObject.convert(date1, byte[].class);
		Object o26 = FromInterMedToBeanObject.convert(date1, String.class);
		assertEquals(date1, o21);
		assertEquals(date1, o22);
		assertEquals(date1, o23);
		assertEquals(date1, o24);
		assertEquals(date1, o25);
		assertEquals(date1, o26);
		
	}
	
}