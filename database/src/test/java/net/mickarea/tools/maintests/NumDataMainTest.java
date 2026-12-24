/******************************************************************************************************

This file "NumDataMainTest.java" is part of project "pdc-common-database" , which is belong to Michael Pang (It's Me).
In my license, all codes can be shared free of charge. 
However, if it is used for commercial purposes, I need to be notified.
Here is my email "pangdongcan@live.com"

Copyright (c) 2022 - 2026 Michael Pang.

*******************************************************************************************************/
package net.mickarea.tools.maintests;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import net.mickarea.tools.utils.Stdout;

/**
 * 这里是测试 数值类型代码的使用
 * @author Michael Pang (Dongcan Pang)
 * @since 2026年12月21日
 */
public class NumDataMainTest {

	public static void main(String[] args) {
		
		List<Class<?>> basicList = 
			Arrays.asList(byte.class, short.class, int.class, long.class, float.class, double.class, char.class, boolean.class);
		
		List<Class<?>> referenceList = 
			Arrays.asList(Byte.class, Short.class, Integer.class, Long.class, Float.class, Double.class, Character.class, Boolean.class);
		
		Stdout.pl("测试 基本数据类型 ========= ");
		basicList.stream().map(Class::getTypeName).forEach(Stdout::pl);
		
		Stdout.pl("测试 引用数据类型 ========= ");
		referenceList.stream().map(Class::getTypeName).forEach(Stdout::pl);
		
		Stdout.pl(new BigDecimal("1.23456789").toString());
		
		Stdout.pl(new BigDecimal("123.45678790123").intValue());
		Stdout.pl(new BigDecimal("123.45678790123").floatValue());
		
		Stdout.pl(new BigDecimal("200").floatValue());
		Stdout.pl(new BigDecimal("200").byteValue());
		
		Stdout.pl(Number.class.isAssignableFrom(Integer.class));
		Stdout.pl(Number.class.isAssignableFrom(int.class));
		Stdout.pl((char)new BigDecimal("1").intValue());
		Stdout.pl(new BigDecimal("123.12345678").floatValue());
		Stdout.pl(new BigDecimal("123.12345678").doubleValue());
		Stdout.pl(Instant.now().toString());
	}

}
